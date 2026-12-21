package com.codelabs.platform.billing.play

import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.interfaces.RSAPublicKey
import java.security.spec.X509EncodedKeySpec
import kotlin.io.encoding.Base64

/** Verifies the unmodified Play purchase JSON with the app's Play Console licensing key. */
class GooglePlayPurchaseSignatureVerifier private constructor(private val publicKey: PublicKey) {
    internal fun verifies(originalJson: String, signature: String): Boolean {
        if (originalJson.isBlank() || signature.isBlank()) return false
        return try {
            Signature.getInstance("SHA1withRSA").run {
                initVerify(publicKey)
                update(originalJson.toByteArray(Charsets.UTF_8))
                verify(Base64.decode(signature))
            }
        } catch (_: GeneralSecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    companion object {
        fun fromBase64(licensingPublicKey: String): GooglePlayPurchaseSignatureVerifier? {
            if (licensingPublicKey.isBlank()) return null
            return try {
                val bytes = Base64.decode(licensingPublicKey.filterNot(Char::isWhitespace))
                val key = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(bytes))
                (key as? RSAPublicKey)?.takeIf { it.modulus.bitLength() >= 2048 }
                    ?.let(::GooglePlayPurchaseSignatureVerifier)
            } catch (_: GeneralSecurityException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
}
