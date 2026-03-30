package com.mywifi.feature.report.domain.model

enum class SeverityLevel {
    INFO, 
    WARNING, 
    IMPROVEMENT
}

data class WifiRecommendation(
    val title: String,
    val description: String,
    val severityLevel: SeverityLevel
)
