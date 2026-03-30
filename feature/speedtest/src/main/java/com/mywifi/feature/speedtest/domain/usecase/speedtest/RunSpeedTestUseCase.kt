package com.mywifi.feature.speedtest.domain.usecase.speedtest

import com.mywifi.feature.speedtest.domain.repository.SpeedTestRepository
import com.mywifi.feature.speedtest.domain.repository.SpeedTestStatus
import kotlinx.coroutines.flow.Flow

class RunSpeedTestUseCase(
    private val repository: SpeedTestRepository
) {
    operator fun invoke(): Flow<SpeedTestStatus> {
        return repository.runSpeedTest()
    }
}
