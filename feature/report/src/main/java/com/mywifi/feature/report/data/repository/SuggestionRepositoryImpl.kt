package com.mywifi.feature.report.data.repository

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import com.mywifi.feature.report.domain.repository.SuggestionRepository
import com.mywifi.feature.report.domain.usecase.recommendation.NetworkMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SuggestionRepositoryImpl(
    private val context: Context
) : SuggestionRepository {
    override suspend fun getCurrentNetworkMetrics(): NetworkMetrics? = withContext(Dispatchers.IO) {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return@withContext null
        val info = wifiManager.connectionInfo ?: return@withContext null
        
        if (info.networkId == -1) return@withContext null

        val is24GHz = info.frequency in 2400..2500
        val standard = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) info.wifiStandard else -1
        
        val isOpen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val sec = info.currentSecurityType
            sec == android.net.wifi.WifiInfo.SECURITY_TYPE_OPEN || sec == android.net.wifi.WifiInfo.SECURITY_TYPE_WEP
        } else {
            false
        }

        // Simulating the retrieval of a recent SpeedTest download value.
        val latestSpeedMbps: Double? = 8.5 

        NetworkMetrics(
            rssi = info.rssi,
            is24GHz = is24GHz,
            wifiStandard = standard,
            downloadSpeedMbps = latestSpeedMbps,
            isOpenNetwork = isOpen
        )
    }
}
