package com.maskenapp2.security.storage

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class SecureStorageManager(
    private val context: Context
) {
    private val secureRandom = SecureRandom()
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            "masken_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun writeSecret(alias: String, secret: ByteArray) {
        prefs.edit().putString(alias, secret.toHex()).apply()
    }

    fun readSecret(alias: String): ByteArray? {
        val value = prefs.getString(alias, null) ?: return null
        return value.hexToBytes()
    }

    fun deriveSqlCipherFactory(userScopedMaterial: ByteArray): SupportFactory {
        val salt = ByteArray(16).also(secureRandom::nextBytes)
        val passphrase = pbkdf2(
            password = userScopedMaterial.toHex().toCharArray(),
            salt = salt,
            iterations = 1_000_000,
            keyLengthBits = 256
        )
        return SupportFactory(SQLiteDatabase.getBytes(passphrase.toHex().toCharArray()))
    }

    private fun pbkdf2(password: CharArray, salt: ByteArray, iterations: Int, keyLengthBits: Int): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, keyLengthBits)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun ByteArray.toHex(): String = joinToString(separator = "") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray {
        val clean = trim()
        if (clean.length % 2 != 0) return ByteArray(0)
        return clean.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
