package com.maskenapp2.security

import android.content.Context
import com.maskenapp2.security.crypto.QuantumKeyManager
import com.maskenapp2.security.storage.SecureStorageManager

object SecureRuntimeState {
    private var _storageManager: SecureStorageManager? = null
    val storageManager: SecureStorageManager
        get() = checkNotNull(_storageManager) { "SecureRuntimeState not initialized: storageManager missing" }

    private var _quantumKeyManager: QuantumKeyManager? = null
    val quantumKeyManager: QuantumKeyManager
        get() = checkNotNull(_quantumKeyManager) { "SecureRuntimeState not initialized: quantumKeyManager missing" }

    fun initialize(context: Context) {
        val storage = SecureStorageManager(context)
        _storageManager = storage
        _quantumKeyManager = QuantumKeyManager(storage)
    }
}
