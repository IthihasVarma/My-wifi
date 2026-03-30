package com.mywifi.feature.report.domain.model

import com.mywifi.feature.scanner.domain.model.WifiGenerationReport
import com.mywifi.feature.scanner.domain.model.WifiInfo
import com.mywifi.feature.speedtest.domain.model.SpeedTestResult

enum class OverallRating {
    EXCELLENT,
    VERY_GOOD,
    GOOD,
    NEEDS_IMPROVEMENT
}

data class WifiReport(
    val wifiInfo: WifiInfo?,
    val speedTestResult: SpeedTestResult?,
    val generationReport: WifiGenerationReport?,
    val recommendations: List<WifiRecommendation>,
    val overallRating: OverallRating
)
