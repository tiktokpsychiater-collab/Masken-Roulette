package com.maskenapp2.security

import org.junit.Assert.assertEquals
import org.junit.Test

class SecurityConfigValidatorTest {
    @Test(expected = IllegalArgumentException::class)
    fun validateNetworkConfigOrThrow_rejectsPlaceholderHost() {
        SecurityConfigValidator.validateNetworkConfigOrThrow(
            SecurityConfigValidator.NetworkSecurityConfig(
                host = "api.maskenapp2.example",
                primaryPin = "sha256/validPrimaryPinValue0000000000000000000000000=",
                backupPin = "sha256/validBackupPinValue111111111111111111111111111="
            )
        )
    }

    @Test
    fun validateNetworkConfigOrThrow_acceptsDistinctPins() {
        val config = SecurityConfigValidator.NetworkSecurityConfig(
            host = "api.maskenapp2.com",
            primaryPin = "sha256/primaryPinAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
            backupPin = "sha256/backupPinBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="
        )
        SecurityConfigValidator.validateNetworkConfigOrThrow(config)
        assertEquals("api.maskenapp2.com", config.host)
    }
}
