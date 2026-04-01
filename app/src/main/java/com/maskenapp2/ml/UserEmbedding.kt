package com.maskenapp2.ml

// =============================================
// Masken-App ML-Integration - Semis XLR-Kabel Edition
// =============================================
data class UserEmbedding(
    val userId: String,
    val vector: FloatArray,
    val likedTags: List<String> = emptyList(),
    val watchTimeSeconds: Int = 0,
    val followsCount: Int = 0
)
