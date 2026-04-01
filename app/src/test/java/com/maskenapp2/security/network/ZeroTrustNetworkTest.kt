package com.maskenapp2.security.network

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

class ZeroTrustNetworkTest {
    @Test
    fun createPinnedClient_returnsConfiguredClient() {
        val client = ZeroTrustNetwork.createPinnedClient(debug = false)
        assertNotNull(client)
        assertFalse(client.retryOnConnectionFailure)
    }
}
