package com.codelabs.platform.billing.play

import java.security.KeyPairGenerator
import java.security.Signature
import kotlin.io.encoding.Base64
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GooglePlayPurchaseSignatureVerifierTest {
    @Test
    fun validatesOriginalPayloadAndRejectsModifiedPurchaseOrWrongKey() {
        val generator = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }
        val configuredKey = generator.generateKeyPair()
        val unrelatedKey = generator.generateKeyPair()
        val payload = """{"packageName":"fixture.app","productId":"fixture_item","purchaseToken":"fixture_token"}"""
        val signature = Signature.getInstance("SHA1withRSA").run {
            initSign(configuredKey.private)
            update(payload.toByteArray(Charsets.UTF_8))
            Base64.encode(sign())
        }
        val verifier = requireNotNull(
            GooglePlayPurchaseSignatureVerifier.fromBase64(Base64.encode(configuredKey.public.encoded))
        )
        val wrongVerifier = requireNotNull(
            GooglePlayPurchaseSignatureVerifier.fromBase64(Base64.encode(unrelatedKey.public.encoded))
        )
        assertTrue(verifier.verifies(payload, signature))
        assertFalse(verifier.verifies(payload.replace("fixture_item", "different_item"), signature))
        assertFalse(verifier.verifies(payload, "invalid signature"))
        assertFalse(wrongVerifier.verifies(payload, signature))
        assertNull(GooglePlayPurchaseSignatureVerifier.fromBase64("not a public key"))
        assertNotNull(GooglePlayPurchaseSignatureVerifier.fromBase64(Base64.encode(configuredKey.public.encoded).chunked(64).joinToString("\n")))
    }
}
