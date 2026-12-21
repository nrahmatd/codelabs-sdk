package com.codelabs.platform.ai.litertlm

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.codelabs.platform.ai.Accelerator
import com.codelabs.platform.ai.InferenceBackend
import com.codelabs.platform.ai.InferenceEvent
import com.codelabs.platform.ai.InferenceRequest
import java.io.File
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LiteRtLmInferenceSmokeTest {
    @Test
    fun pinnedGraniteRunsAnActualCpuConversation(): Unit = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val external = instrumentation.targetContext.getExternalFilesDir(null)
        val model = File(external, "granite-4.0-350m_q8_ekv1280.litertlm")
        assumeTrue("Provide the verified Granite model in the test app's external files directory.", model.length() == 468_209_584L)

        val engine = LiteRtLmEngine(instrumentation.targetContext)
        try {
            val request = InferenceRequest(
                modelPath = model.absolutePath,
                prompt = "What is 2 + 2?",
                systemInstruction = "Give only the answer.",
                accelerator = Accelerator.CPU,
                gpuRecommended = false,
                maxTokens = 256
            )
            val result = withTimeout(90_000) {
                engine.generate(request).filterIsInstance<InferenceEvent.Completed>().last()
            }
            assertEquals(InferenceBackend.CPU, result.backend)
            assertTrue(result.text.contains("4") || result.text.contains("four", ignoreCase = true))
            val choices = setOf("IPV4_COUNT", "IPV6_COUNT")
            val constrained = request.copy(
                prompt = "Select one existing ID from these observations: IPV4_COUNT: one address; IPV6_COUNT: zero addresses.",
                allowedOutputTokens = choices
            )
            val selection = withTimeout(90_000) {
                engine.generate(constrained).filterIsInstance<InferenceEvent.Completed>().last()
            }
            assertTrue("Expected a recorded ID: ${selection.text.take(40)}", selection.text in choices)
        } finally {
            engine.unload()
            assertNull(engine.activeBackend)
        }
    }
}
