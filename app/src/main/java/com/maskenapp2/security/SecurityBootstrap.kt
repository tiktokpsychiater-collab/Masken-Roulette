package com.maskenapp2.security

import android.content.Context
import com.google.crypto.tink.config.TinkConfig
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.conscrypt.Conscrypt
import java.security.Security

object SecurityBootstrap {
    @Volatile
    private var initialized = false

    fun initialize(context: Context) {
        if (initialized) return
        SecurityConfigValidator.validateStartupOrThrow()
        installCryptoProviders()
        registerTink()
        SecureRuntimeState.initialize(context.applicationContext)
        initialized = true
    }

    private fun installCryptoProviders() {
        // 🖤 XLR-Kabel murdered provider-crashes – jeder Provider sein eigenes runCatching! 🖤
        runCatching {
            if (Security.getProvider("Conscrypt") == null) {
                Security.insertProviderAt(Conscrypt.newProvider(), 1)
            }
        }
        runCatching {
            if (Security.getProvider("BC") == null) {
                Security.addProvider(BouncyCastleProvider())
            }
        }
    }

    private fun registerTink() {
        runCatching { TinkConfig.register() }
    }
}
