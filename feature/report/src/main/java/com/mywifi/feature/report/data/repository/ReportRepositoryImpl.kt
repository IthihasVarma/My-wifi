package com.mywifi.feature.report.data.repository

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import com.mywifi.feature.report.domain.model.WifiHealthReport
import com.mywifi.feature.report.domain.repository.ReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReportRepositoryImpl(
    private val context: Context
) : ReportRepository {

    override suspend fun generateHealthReport(): WifiHealthReport? = withContext(Dispatchers.IO) {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return@withContext null
        val info = wifiManager.connectionInfo ?: return@withContext null

        if (info.networkId == -1) {
            return@withContext null // Not successfully connected to a Wi-Fi network
        }

        val rssi = info.rssi
        val linkSpeed = info.linkSpeed
        val frequency = info.frequency
        
        var score = 100
        val recommendations = mutableListOf<String>()
        val positives = mutableListOf<String>()

        // 1. Analyze Signal Strength (RSSI)
        if (rssi > -60) {
            positives.add("Excellent signal strength. Router is close by.")
        } else if (rssi > -75) {
            score -= 15
            recommendations.add("Signal is fair. Consider moving closer to your router for better stability.")
        } else {
            score -= 30
            recommendations.add("Weak signal (-${-rssi} dBm). You are likely experiencing dropped connections. Move closer or consider a WiFi Extender.")
        }

        // 2. Analyze Frequency Band
        if (frequency in 4900..7125) {
            positives.add("Using fast 5GHz/6GHz band, which reduces interference.")
        } else {
            score -= 10
            recommendations.add("You are on the slower 2.4GHz band. Switch to 5GHz on your router if you are physically close to it for much faster speeds.")
        }

        // 3. Analyze Link Capacity
        if (linkSpeed > 300) {
            positives.add("High maximum link speed capacity (${linkSpeed} Mbps).")
        } else if (linkSpeed in 1..50) {
            score -= 20
            recommendations.add("Your router/device link capacity is very low (${linkSpeed} Mbps). An older router standard or heavy interference may be bottlenecking you.")
        }

        // 4. Analyze Network Security
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val sec = info.currentSecurityType
            if (sec == android.net.wifi.WifiInfo.SECURITY_TYPE_OPEN || sec == android.net.wifi.WifiInfo.SECURITY_TYPE_WEP) {
                score -= 40
                recommendations.add("Critical: Your network uses weak or NO security. Change your router settings to WPA2 or WPA3 immediately to protect your data.")
            } else {
                positives.add("Network is securely encrypted.")
            }
        }

        // Ensure score bounds
        score = score.coerceIn(0, 100)

        // Generate final status label
        val finalStatus = when {
            score >= 90 -> "Excellent"
            score >= 70 -> "Good"
            score >= 50 -> "Needs Improvement"
            else -> "Critical Action Required"
        }

        WifiHealthReport(
            healthScoreMax100 = score,
            healthStatus = finalStatus,
            recommendations = recommendations,
            positiveFindings = positives
        )
    }
}
