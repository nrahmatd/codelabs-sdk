package com.codelabs.platform.ai.litertlm

import android.content.Context
import com.codelabs.platform.ai.Accelerator
import com.codelabs.platform.ai.InferenceBackend
import com.codelabs.platform.ai.InferenceEvent
import com.codelabs.platform.ai.InferenceRequest
import com.codelabs.platform.ai.LocalInferenceEngine
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.ResponseFormat
import com.google.ai.edge.litertlm.ToolProvider
import java.io.File
import java.util.concurrent.Executors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** LiteRT-LM engine lifecycle for on-demand delivery. */
class LiteRtLmEngine(context: Context) : LocalInferenceEngine {
    private val cacheDir = File(context.applicationContext.cacheDir, "litert_lm_cache")
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "codelabs-litertlm").apply { isDaemon = true }
    }.asCoroutineDispatcher()
    private val engineMutex = Mutex()
    private val conversationLock = Any()
    private var conversation: Conversation? = null
    private var loaded: Loaded? = null

    @Volatile
    override var activeBackend: InferenceBackend? = null
        private set

    override fun generate(request: InferenceRequest): Flow<InferenceEvent> = generate(request, emptyList())

    /**
     * A host may bridge its own approved tools. Base inference uses no tool providers.
     * Input validation and authorization for each provider remain the host's responsibility.
     */
    fun generate(request: InferenceRequest, tools: List<ToolProvider>): Flow<InferenceEvent> = channelFlow {
        withContext(executor) {
            engineMutex.withLock {
                val file = File(request.modelPath)
                require(file.isFile && file.length() > MINIMUM_MODEL_BYTES) { "Local model is missing or incomplete" }
                val preferred = request.accelerator == Accelerator.GPU ||
                    (request.accelerator == Accelerator.AUTO && request.gpuRecommended)
                val key = Key(file.absolutePath, file.lastModified(), file.length(), preferred, request.maxTokens)
                val sessionEngine = ensureLoaded(key)
                send(InferenceEvent.Started(sessionEngine.backend))
                val session = sessionEngine.engine.createConversation(
                    ConversationConfig(
                        systemInstruction = Contents.of(request.systemInstruction),
                        tools = tools,
                        automaticToolCalling = tools.isNotEmpty(),
                        enableResponseFormat = request.allowedOutputTokens.isNotEmpty()
                    )
                )
                synchronized(conversationLock) { conversation = session }
                val buffer = StringBuilder()
                try {
                    val responseFormat = request.allowedOutputTokens.takeIf { it.isNotEmpty() }?.let { tokens ->
                        ResponseFormat.regex(tokens.sorted().joinToString("|", prefix = "(", postfix = ")"))
                    }
                    session.streamFromCallbacks(request.prompt, responseFormat).collect { message ->
                        val chunk = message.contents.contents
                            .filterIsInstance<Content.Text>()
                            .joinToString("") { it.text }
                        if (chunk.isNotEmpty()) {
                            buffer.append(chunk)
                            send(InferenceEvent.Text(buffer.toString()))
                        }
                    }
                } finally {
                    synchronized(conversationLock) {
                        conversation = null
                        runCatching { session.close() }
                    }
                }
                send(InferenceEvent.Completed(buffer.toString().trim(), sessionEngine.backend))
            }
        }
    }

    override suspend fun cancel() {
        synchronized(conversationLock) { runCatching { conversation?.cancelProcess() } }
    }

    override suspend fun unload() {
        cancel()
        withContext(executor) { engineMutex.withLock { closeEngine() } }
    }

    private fun ensureLoaded(key: Key): Loaded {
        loaded?.takeIf { it.key == key }?.let { return it }
        closeEngine()
        val gpu = if (key.preferGpu) {
            try {
                createEngine(key, InferenceBackend.GPU)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            } catch (_: LinkageError) {
                null
            }
        } else null
        val result = gpu ?: createEngine(key, InferenceBackend.CPU)
        loaded = result
        activeBackend = result.backend
        return result
    }

    private fun createEngine(key: Key, backend: InferenceBackend): Loaded {
        val engine = Engine(
            EngineConfig(
                modelPath = key.path,
                backend = if (backend == InferenceBackend.GPU) Backend.GPU() else Backend.CPU(),
                maxNumTokens = key.maxTokens,
                cacheDir = cacheDir.apply { mkdirs() }.absolutePath
            )
        )
        try {
            engine.initialize()
            return Loaded(key, engine, backend)
        } catch (failure: Throwable) {
            runCatching { engine.close() }
            throw failure
        }
    }

    private fun closeEngine() {
        runCatching { loaded?.engine?.close() }
        loaded = null
        activeBackend = null
    }

    private data class Key(
        val path: String,
        val modifiedAt: Long,
        val bytes: Long,
        val preferGpu: Boolean,
        val maxTokens: Int
    )

    private data class Loaded(val key: Key, val engine: Engine, val backend: InferenceBackend)

    private companion object {
        const val MINIMUM_MODEL_BYTES = 1024L * 1024L
    }
}
