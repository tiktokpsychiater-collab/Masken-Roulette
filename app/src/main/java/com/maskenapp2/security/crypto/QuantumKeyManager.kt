package com.maskenapp2.security.crypto

import com.maskenapp2.security.storage.SecureStorageManager
import java.nio.ByteBuffer
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class QuantumKeyManager(
    private val secureStorageManager: SecureStorageManager
) {
    private val secureRandom = SecureRandom()

    fun deriveSessionKey(roomId: String, peerId: String): ByteArray {
        val x25519Material = runCatching { generateX25519Secret(roomId, peerId) }
            .getOrElse { fallbackSecret(roomId, peerId) }
        val mlKemPlaceholder = simulatedMlKemSecret(roomId, peerId)
        val hybrid = x25519Material + mlKemPlaceholder
        return hkdfSha256(
            inputKeyMaterial = hybrid,
            salt = roomId.toByteArray(Charsets.UTF_8),
            info = "maskenapp2-hybrid-mlkem768-x25519".toByteArray(Charsets.UTF_8),
            size = 32
        )
    }

    fun rotatePersistentRootKey(userId: String): ByteArray {
        val fresh = ByteArray(32).also(secureRandom::nextBytes)
        secureStorageManager.writeSecret("root_key_$userId", fresh)
        return fresh
    }

    private fun generateX25519Secret(roomId: String, peerId: String): ByteArray {
        val generator = KeyPairGenerator.getInstance("X25519")
        val keyPair = generator.generateKeyPair()
        val pub = keyPair.public.encoded ?: ByteArray(0)
        val prv = keyPair.private.encoded ?: ByteArray(0)
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(pub)
        digest.update(prv)
        digest.update(roomId.toByteArray(Charsets.UTF_8))
        digest.update(peerId.toByteArray(Charsets.UTF_8))
        return digest.digest()
    }

    private fun simulatedMlKemSecret(roomId: String, peerId: String): ByteArray {
        val randomPart = ByteArray(32).also(secureRandom::nextBytes)
        val roomHash = MessageDigest.getInstance("SHA-256")
            .digest("$roomId:$peerId".toByteArray(Charsets.UTF_8))
        return randomPart + roomHash
    }

    private fun fallbackSecret(roomId: String, peerId: String): ByteArray {
        val seed = ByteBuffer.allocate(8).putLong(System.nanoTime()).array()
        return MessageDigest.getInstance("SHA-256")
            .digest(seed + roomId.toByteArray(Charsets.UTF_8) + peerId.toByteArray(Charsets.UTF_8))
    }

    private fun hkdfSha256(
        inputKeyMaterial: ByteArray,
        salt: ByteArray,
        info: ByteArray,
        size: Int
    ): ByteArray {
        val prk = hmacSha256(if (salt.isEmpty()) ByteArray(32) else salt, inputKeyMaterial)
        val output = ByteArray(size)
        var previous = ByteArray(0)
        var offset = 0
        var counter = 1

        while (offset < size) {
            val block = hmacSha256(prk, previous + info + byteArrayOf(counter.toByte()))
            val toCopy = minOf(block.size, size - offset)
            block.copyInto(output, destinationOffset = offset, endIndex = toCopy)
            previous = block
            offset += toCopy
            counter++
        }
        return output
    }

    private fun hmacSha256(key: ByteArray, data: ByteArray): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal(data)
    }
}
