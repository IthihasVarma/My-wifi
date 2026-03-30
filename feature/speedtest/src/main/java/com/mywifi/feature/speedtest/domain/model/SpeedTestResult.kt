package com.mywifi.feature.speedtest.domain.model

data class SpeedTestResult(
    val pingMs: Int,
    val downloadMbps: Double,
    val uploadMbps: Double,
    val speedRating: String // "Slow", "Good", "Very Good", "Excellent"
)
