package com.mywifi.feature.report.domain.usecase.recommendation

import com.mywifi.feature.report.domain.model.SeverityLevel
import com.mywifi.feature.report.domain.model.WifiRecommendation

data class NetworkMetrics(
    val rssi: Int,
    val is24GHz: Boolean,
    val wifiStandard: Int, // e.g., 4 for WiFi 4
    val downloadSpeedMbps: Double?,
    val isOpenNetwork: Boolean
)

class GenerateWifiRecommendationsUseCase {
    
    operator fun invoke(metrics: NetworkMetrics): List<WifiRecommendation> {
        val suggestions = mutableListOf<WifiRecommendation>()

        // 1. RSSI Rule
        if (metrics.rssi < -80) {
            suggestions.add(
                WifiRecommendation(
                    title = "Improve Signal Strength",
                    description = "Your signal is extremely weak (${metrics.rssi} dBm). Consider moving closer to your router or removing physical obstructions.",
                    severityLevel = SeverityLevel.WARNING
                )
            )
        }

        // 2. Frequency Rule
        if (metrics.is24GHz) {
            suggestions.add(
                WifiRecommendation(
                    title = "Switch to 5 GHz Band",
                    description = "You are currently connected to the slower 2.4 GHz band. Switching to your router's 5 GHz band will provide much faster speeds.",
                    severityLevel = SeverityLevel.IMPROVEMENT
                )
            )
        }

        // 3. Generation Rule
        if (metrics.wifiStandard in 1..4) {
            suggestions.add(
                WifiRecommendation(
                    title = "Upgrade Your Router",
                    description = "Your network is using the outdated WiFi 4 (802.11n) standard or older. Upgrading to a modern WiFi 6 router will drastically improve reliability.",
                    severityLevel = SeverityLevel.IMPROVEMENT
                )
            )
        }

        // 4. Download Speed Rule
        metrics.downloadSpeedMbps?.let { speed ->
            if (speed < 10.0) {
                suggestions.add(
                    WifiRecommendation(
                        title = "Check ISP Speeds",
                        description = "Your recent download speed curve was very slow (${String.format("%.1f", speed)} Mbps). Verify your service plan with your Internet Service Provider.",
                        severityLevel = SeverityLevel.WARNING
                    )
                )
            } else {
                suggestions.add(
                    WifiRecommendation(
                        title = "Speed is Optimal",
                        description = "Your internet download speed bandwidth (${String.format("%.1f", speed)} Mbps) is performing excellently.",
                        severityLevel = SeverityLevel.INFO
                    )
                )
            }
        }

        // 5. Security Rule
        if (metrics.isOpenNetwork) {
            suggestions.add(
                WifiRecommendation(
                    title = "Security Warning",
                    description = "Your WiFi network is completely open and unencrypted. Enable WPA2 or WPA3 security in your router settings to prevent snooping.",
                    severityLevel = SeverityLevel.WARNING
                )
            )
        }

        // Fallback Rule for perfect networks
        if (suggestions.isEmpty()) {
            suggestions.add(
                WifiRecommendation(
                    title = "Everything Looks Great!",
                    description = "Your network is fast, secure, and actively utilizing modern standards.",
                    severityLevel = SeverityLevel.INFO
                )
            )
        }

        return suggestions
    }
}
