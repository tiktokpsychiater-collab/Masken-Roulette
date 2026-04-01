package com.maskenapp2.security.crypto

import android.util.Base64
import java.nio.ByteBuffer
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

data class EncryptedPayload(
    val cipherTextB64: String,
    val ivB64: String,
    val aadB64: String,
    val algorithm: String = "AES-256-GCM"
)

class DmE2eeService(
    private val keyManager: QuantumKeyManager
) {
    private val secureRandom = SecureRandom()

    fun encryptMessage(
        roomId: String,
        peerId: String,
        message: String,
        timestampMs: Long = System.currentTimeMillis()
    ): EncryptedPayload {
        val key = keyManager.deriveSessionKey(roomId, peerId)
        val iv = ByteArray(12).also(secureRandom::nextBytes)
        val aad = buildAad(roomId, timestampMs)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
        cipher.updateAAD(aad)
        val encrypted = cipher.doFinal(message.toByteArray(Charsets.UTF_8))
        return EncryptedPayload(
            cipherTextB64 = Base64.encodeToString(encrypted, Base64.NO_WRAP),
            ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP),
            aadB64 = Base64.encodeToString(aad, Base64.NO_WRAP)
        )
    }

    fun decryptMessage(roomId: String, peerId: String, payload: EncryptedPayload): String {
        val key = keyManager.deriveSessionKey(roomId, peerId)
        val iv = Base64.decode(payload.ivB64, Base64.NO_WRAP)
        val aad = Base64.decode(payload.aadB64, Base64.NO_WRAP)
        val cipherBytes = Base64.decode(payload.cipherTextB64, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
        cipher.updateAAD(aad)
        return cipher.doFinal(cipherBytes).toString(Charsets.UTF_8)
    }

    private fun buildAad(roomId: String, timestampMs: Long): ByteArray {
        val roomBytes = roomId.toByteArray(Charsets.UTF_8)
        val timestampBytes = ByteBuffer.allocate(Long.SIZE_BYTES).putLong(timestampMs).array()
        return roomBytes + timestampBytes
    }
}
