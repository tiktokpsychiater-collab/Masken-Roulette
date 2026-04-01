package com.maskenapp2.ml

// =============================================
// Masken-App ML-Integration - Semis XLR-Kabel Edition
// =============================================
data class MaskenPostEmbedding(
    val postId: String,
    val vector: FloatArray,
    val hashtags: List<String> = emptyList(),
    val captionTokens: List<String> = emptyList(),
    val videoSignals: FloatArray = floatArrayOf()
)
