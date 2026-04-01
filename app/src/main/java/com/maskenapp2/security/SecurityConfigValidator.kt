package com.maskenapp2.security

import com.maskenapp2.BuildConfig

object SecurityConfigValidator {
    private const val PLACEHOLDER_HOST = "api.maskenapp2.example"
    private const val PLACEHOLDER_PIN_A = "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
    private const val PLACEHOLDER_PIN_B = "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="

    data class NetworkSecurityConfig(
        val host: String,
        val primaryPin: String,
        val backupPin: String
    )

    fun resolveNetworkConfig(): NetworkSecurityConfig {
        val host = BuildConfig.API_HOST.ifBlank { PLACEHOLDER_HOST }
        val primaryPin = BuildConfig.TLS_PIN_PRIMARY.ifBlank { PLACEHOLDER_PIN_A }
        val backupPin = BuildConfig.TLS_PIN_BACKUP.ifBlank { PLACEHOLDER_PIN_B }
        return NetworkSecurityConfig(host = host, primaryPin = primaryPin, backupPin = backupPin)
    }

    fun validateStartupOrThrow() {
        if (BuildConfig.DEBUG) return
        validateNetworkConfigOrThrow(resolveNetworkConfig())
    }

    fun validateNetworkConfigOrThrow(config: NetworkSecurityConfig) {
        require(config.host.isNotBlank()) { "API_HOST fehlt." }
        require(config.host != PLACEHOLDER_HOST) { "API_HOST ist noch Platzhalter." }
        require(config.primaryPin.startsWith("sha256/")) { "TLS_PIN_PRIMARY muss mit sha256/ starten." }
        require(config.backupPin.startsWith("sha256/")) { "TLS_PIN_BACKUP muss mit sha256/ starten." }
        require(config.primaryPin != PLACEHOLDER_PIN_A) { "TLS_PIN_PRIMARY ist noch Platzhalter." }
        require(config.backupPin != PLACEHOLDER_PIN_B) { "TLS_PIN_BACKUP ist noch Platzhalter." }
        require(config.primaryPin != config.backupPin) { "TLS Pins duerfen nicht identisch sein." }
    }
}
