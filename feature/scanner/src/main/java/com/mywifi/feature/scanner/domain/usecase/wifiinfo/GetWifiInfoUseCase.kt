package com.mywifi.feature.scanner.domain.usecase.wifiinfo

import com.mywifi.feature.scanner.domain.model.WifiInfo
import com.mywifi.feature.scanner.domain.repository.WifiInfoRepository

class GetWifiInfoUseCase(
    private val repository: WifiInfoRepository
) {
    suspend operator fun invoke(): WifiInfo? {
        return repository.getWifiInfo()
    }
}
