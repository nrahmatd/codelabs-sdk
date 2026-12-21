package com.codelabs.platform.ai

import kotlinx.coroutines.flow.Flow

enum class Accelerator { AUTO, CPU, GPU }

enum class InferenceBackend { CPU, GPU }

data class InferenceRequest(
    val modelPath: String,
    val prompt: String,
    val systemInstruction: String,
    val accelerator: Accelerator,
    val gpuRecommended: Boolean,
    val maxTokens: Int = 2048,
    val allowedOutputTokens: Set<String> = emptySet()
) {
    init {
        require(modelPath.isNotBlank())
        require(maxTokens in 1..8192)
        require(allowedOutputTokens.size <= 16 && allowedOutputTokens.all(OUTPUT_TOKEN::matches))
    }

    override fun toString(): String = "InferenceRequest(accelerator=$accelerator, maxTokens=$maxTokens)"

    private companion object {
        val OUTPUT_TOKEN = Regex("[A-Z0-9_]{1,32}")
    }
}

sealed interface InferenceEvent {
    data class Started(val backend: InferenceBackend) : InferenceEvent
    data class Text(val accumulated: String) : InferenceEvent
    data class Completed(val text: String, val backend: InferenceBackend) : InferenceEvent
}

interface LocalInferenceEngine {
    val activeBackend: InferenceBackend?
    fun generate(request: InferenceRequest): Flow<InferenceEvent>
    suspend fun cancel()
    suspend fun unload()
}
