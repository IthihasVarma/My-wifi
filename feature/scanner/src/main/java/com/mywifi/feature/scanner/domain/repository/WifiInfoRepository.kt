package com.mywifi.feature.scanner.domain.repository

import com.mywifi.feature.scanner.domain.model.WifiInfo

interface WifiInfoRepository {
    suspend fun getWifiInfo(): WifiInfo?
}
