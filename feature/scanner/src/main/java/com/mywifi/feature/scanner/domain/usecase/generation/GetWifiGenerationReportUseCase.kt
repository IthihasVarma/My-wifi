package com.mywifi.feature.scanner.domain.usecase.generation

import com.mywifi.feature.scanner.domain.model.WifiGenerationReport
import com.mywifi.feature.scanner.domain.repository.WifiInfoRepository

class GetWifiGenerationReportUseCase(
    private val repository: WifiInfoRepository
) {
    suspend operator fun invoke(): WifiGenerationReport {
        val info = repository.getWifiInfo() ?: return WifiGenerationReport(
            generationName = "Unknown",
            standardName = "Unknown",
            explanation = "Not connected to WiFi or unable to access detailed generation metrics."
        )

        val freq = info.frequencyMHz
        val is6GHz = freq in 5925..7125

        return when (info.wifiStandard) {
            4 -> WifiGenerationReport(
                generationName = "WiFi 4",
                standardName = "802.11n",
                explanation = "Older generation WiFi.\nUpgrading to WiFi 6 improves speed and reliability."
            )
            5 -> WifiGenerationReport(
                generationName = "WiFi 5",
                standardName = "802.11ac",
                explanation = "Good performance for streaming and gaming."
            )
            6 -> {
                if (is6GHz) {
                    WifiGenerationReport(
                        generationName = "WiFi 6E",
                        standardName = "802.11ax (6GHz)",
                        explanation = "Modern WiFi with exclusive 6GHz band for ultra-low latency."
                    )
                } else {
                    WifiGenerationReport(
                        generationName = "WiFi 6",
                        standardName = "802.11ax",
                        explanation = "Modern and efficient WiFi technology."
                    )
                }
            }
            8 -> WifiGenerationReport( // API 33+
                generationName = "WiFi 7",
                standardName = "802.11be",
                explanation = "Latest WiFi technology with very high speed."
            )
            else -> WifiGenerationReport(
                generationName = "Unknown Generation",
                standardName = "Pre-WiFi 4 or Unsupported API",
                explanation = "Your device or network does not report a recognizable modern Wi-Fi standard."
            )
        }
    }
}
