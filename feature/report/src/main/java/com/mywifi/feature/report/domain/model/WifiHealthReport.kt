package com.mywifi.feature.report.domain.model

data class WifiHealthReport(
    val healthScoreMax100: Int,
    val healthStatus: String, // e.g., "Excellent", "Good", "Needs Improvement"
    val recommendations: List<String>,
    val positiveFindings: List<String>
)
