package com.maskenapp2.security.network

import com.maskenapp2.BuildConfig
import com.maskenapp2.security.SecurityConfigValidator
import okhttp3.CertificatePinner
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.TlsVersion
import okhttp3.logging.HttpLoggingInterceptor
import java.io.InputStream
import java.security.KeyStore
import java.security.cert.X509Certificate
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager
import java.util.concurrent.TimeUnit

object ZeroTrustNetwork {
    data class MtlsConfig(
        val pkcs12StreamProvider: (() -> InputStream)? = null,
        val keyPassword: CharArray = charArrayOf(),
        val enabled: Boolean = false
    )

    fun createPinnedClient(debug: Boolean = false, mtlsConfig: MtlsConfig = MtlsConfig()): OkHttpClient {
        val logger = HttpLoggingInterceptor().apply {
            level = if (debug) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }

        val config = SecurityConfigValidator.resolveNetworkConfig()
        if (!BuildConfig.DEBUG) {
            SecurityConfigValidator.validateNetworkConfigOrThrow(config)
        }

        val certPinner = CertificatePinner.Builder()
            .add(config.host, config.primaryPin)
            .add(config.host, config.backupPin)
            .build()

        val strictTls = ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
            .tlsVersions(TlsVersion.TLS_1_3)
            .allEnabledCipherSuites()
            .build()

        val builder = OkHttpClient.Builder()
            .certificatePinner(certPinner)
            .connectionSpecs(listOf(strictTls, ConnectionSpec.RESTRICTED_TLS))
            .addInterceptor(logger)
            .retryOnConnectionFailure(false)
            .callTimeout(20, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
        configureMutualTls(builder, mtlsConfig)
        return builder.build()
    }

    private fun configureMutualTls(builder: OkHttpClient.Builder, mtlsConfig: MtlsConfig) {
        if (!mtlsConfig.enabled || mtlsConfig.pkcs12StreamProvider == null) return

        runCatching {
            val keyStore = KeyStore.getInstance("PKCS12")
            mtlsConfig.pkcs12StreamProvider.invoke().use { input ->
                keyStore.load(input, mtlsConfig.keyPassword)
            }

            val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
            kmf.init(keyStore, mtlsConfig.keyPassword)

            val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
            tmf.init(null as KeyStore?)
            val trustManager = tmf.trustManagers.first { it is X509TrustManager } as X509TrustManager

            val sslContext = SSLContext.getInstance("TLSv1.3")
            sslContext.init(kmf.keyManagers, arrayOf(trustManager), null)
            builder.sslSocketFactory(sslContext.socketFactory, trustManager)
        }
    }
}
