package com.mywifi.feature.report.domain.usecase.report

import com.mywifi.feature.report.domain.model.OverallRating
import com.mywifi.feature.report.domain.model.WifiRecommendation
import com.mywifi.feature.report.domain.model.WifiReport
import com.mywifi.feature.scanner.domain.model.WifiGenerationReport
import com.mywifi.feature.scanner.domain.model.WifiInfo
import com.mywifi.feature.speedtest.domain.model.SpeedTestResult

class GenerateWifiReportUseCase {

    operator fun invoke(
        wifiInfo: WifiInfo?,
        speedTestResult: SpeedTestResult?,
        generationReport: WifiGenerationReport?,
        recommendations: List<WifiRecommendation>
    ): WifiReport {
        
        var healthScore = 100
        
        // Dynamically deduct algorithmic points based directly on engine severity hits
        recommendations.forEach { recommendation ->
            when (recommendation.severityLevel.name) {
                "WARNING" -> healthScore -= 25
                "IMPROVEMENT" -> healthScore -= 10
                "INFO" -> healthScore -= 0
            }
        }

        // Apply final rating schema thresholds precisely requested
        val finalRating = when {
            healthScore >= 90 -> OverallRating.EXCELLENT
            healthScore >= 75 -> OverallRating.VERY_GOOD
            healthScore >= 50 -> OverallRating.GOOD
            else -> OverallRating.NEEDS_IMPROVEMENT
        }

        return WifiReport(
            wifiInfo = wifiInfo,
            speedTestResult = speedTestResult,
            generationReport = generationReport,
            recommendations = recommendations,
            overallRating = finalRating
        )
    }
}
