package com.codelabs.platform.ai

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class InferenceRequestTest {
    @Test fun keepsPrivatePromptsAndModelPathsOutOfRequestStrings() {
        val value = InferenceRequest("private/location", "private prompt", "private instruction", Accelerator.CPU, false)
        assertFalse(value.toString().contains("private"))
    }

    @Test fun rejectsGrammarExpressionsAsOutputChoices() {
        assertThrows(IllegalArgumentException::class.java) {
            InferenceRequest("model", "query", "system", Accelerator.CPU, false, allowedOutputTokens = setOf(".*"))
        }
    }

    @Test fun rejectsUnboundedTokenRequests() {
        assertThrows(IllegalArgumentException::class.java) {
            InferenceRequest("model", "query", "system", Accelerator.CPU, false, maxTokens = Int.MAX_VALUE)
        }
    }
}
