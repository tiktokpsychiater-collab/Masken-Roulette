package com.maskenapp2.security.live

import android.util.Base64
import com.maskenapp2.security.crypto.QuantumKeyManager
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class LiveSecurityEnvelope(
    val roomId: String,
    val dtlsPolicy: String,
    val pqHybridEnabled: Boolean,
    val insertableStreamsE2ee: Boolean,
    val signedSdpB64: String
)

class LiveSecurityPolicy(
    private val keyManager: QuantumKeyManager
) {
    fun createOfferEnvelope(roomId: String, peerId: String, sdp: String): LiveSecurityEnvelope {
        val sessionKey = keyManager.deriveSessionKey(roomId, peerId)
        val signed = signSdp(sdp, sessionKey)
        return LiveSecurityEnvelope(
            roomId = roomId,
            dtlsPolicy = "DTLS-1.3-HYBRID",
            pqHybridEnabled = true,
            insertableStreamsE2ee = true,
            signedSdpB64 = signed
        )
    }

    fun verifySignedSdp(roomId: String, peerId: String, sdp: String, signatureB64: String): Boolean {
        val sessionKey = keyManager.deriveSessionKey(roomId, peerId)
        return signSdp(sdp, sessionKey) == signatureB64
    }

    private fun signSdp(sdp: String, key: ByteArray): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        val signature = mac.doFinal(sdp.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(signature, Base64.NO_WRAP)
    }
}
