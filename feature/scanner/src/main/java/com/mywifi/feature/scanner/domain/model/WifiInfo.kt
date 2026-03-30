package com.mywifi.feature.scanner.domain.model

data class WifiInfo(
    val ssid: String,
    val bssid: String,
    val ipAddress: String,
    val rssi: Int,
    val signalQualityLabel: String,
    val linkSpeedMbps: Int,
    val frequencyMHz: Int,
    val wifiStandard: Int,
    val band: String,
    val securityType: String,
    val gatewayIp: String,
    val dnsServers: List<String>
)
