package com.mywifi.feature.scanner.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import com.mywifi.feature.scanner.domain.model.WifiInfo
import com.mywifi.feature.scanner.domain.repository.WifiInfoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WifiInfoRepositoryImpl(
    private val context: Context
) : WifiInfoRepository {

    override suspend fun getWifiInfo(): WifiInfo? = withContext(Dispatchers.IO) {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return@withContext null
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return@withContext null

        val androidWifiInfo = wifiManager.connectionInfo ?: return@withContext null
        val network = connectivityManager.activeNetwork ?: return@withContext null
        val linkProperties = connectivityManager.getLinkProperties(network) ?: return@withContext null
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return@withContext null

        if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            return@withContext null // Device isn't actively using Wi-Fi for its primary data connection
        }

        // IP Address
        val ipAddress = intToIp(androidWifiInfo.ipAddress)
        
        // Gateways
        val gateway = wifiManager.dhcpInfo?.gateway?.let { intToIp(it) } ?: "Unknown"
        
        // DNS Servers
        val dnsServers = linkProperties.dnsServers.map { it.hostAddress ?: "Unknown" }

        // Security Type (API 31+)
        val securityType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            when (androidWifiInfo.currentSecurityType) {
                android.net.wifi.WifiInfo.SECURITY_TYPE_OPEN -> "Open"
                android.net.wifi.WifiInfo.SECURITY_TYPE_WEP -> "WEP"
                android.net.wifi.WifiInfo.SECURITY_TYPE_PSK -> "WPA/WPA2-Personal"
                android.net.wifi.WifiInfo.SECURITY_TYPE_EAP -> "WPA/WPA2-Enterprise"
                android.net.wifi.WifiInfo.SECURITY_TYPE_SAE -> "WPA3-Personal"
                android.net.wifi.WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE -> "WPA3-Enterprise"
                android.net.wifi.WifiInfo.SECURITY_TYPE_OWE -> "Enhanced Open"
                android.net.wifi.WifiInfo.SECURITY_TYPE_WAPI_PSK -> "WAPI-PSK"
                android.net.wifi.WifiInfo.SECURITY_TYPE_WAPI_CERT -> "WAPI-CERT"
                else -> "Unknown"
            }
        } else {
            "Unknown (Requires Android 12+)"
        }

        // Frequency & Band Logic
        val freq = androidWifiInfo.frequency
        val band = when {
            freq in 2400..2500 -> "2.4 GHz"
            freq in 4900..5900 -> "5 GHz"
            freq in 5925..7125 -> "6 GHz"
            else -> "Unknown Band"
        }

        // Signal Quality
        val rssi = androidWifiInfo.rssi
        val quality = WifiManager.calculateSignalLevel(rssi, 5)
        val signalLabel = when (quality) {
            4 -> "Excellent"
            3 -> "Good"
            2 -> "Fair"
            1 -> "Poor"
            else -> "Weak/No Signal"
        }

        // Wi-Fi Standard Generation (API 30+)
        val standard = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            androidWifiInfo.wifiStandard
        } else {
            -1 // Unknown
        }

        WifiInfo(
            ssid = androidWifiInfo.ssid?.removeSurrounding("\"") ?: "Unknown SSID",
            bssid = androidWifiInfo.bssid ?: "Unknown BSSID",
            ipAddress = ipAddress,
            rssi = rssi,
            signalQualityLabel = signalLabel,
            linkSpeedMbps = androidWifiInfo.linkSpeed,
            frequencyMHz = freq,
            wifiStandard = standard,
            band = band,
            securityType = securityType,
            gatewayIp = gateway,
            dnsServers = dnsServers
        )
    }

    private fun intToIp(ipInt: Int): String {
        return "${ipInt and 0xFF}.${(ipInt shr 8) and 0xFF}.${(ipInt shr 16) and 0xFF}.${(ipInt shr 24) and 0xFF}"
    }
}
