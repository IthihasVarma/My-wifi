package com.mywifi.feature.speedtest.domain.repository

import com.mywifi.feature.speedtest.domain.model.SpeedTestResult
import kotlinx.coroutines.flow.Flow

sealed class SpeedTestStatus {
    object Idle : SpeedTestStatus()
    object TestingPing : SpeedTestStatus()
    data class TestingDownload(val pingResult: Int) : SpeedTestStatus()
    data class TestingUpload(val pingResult: Int, val downloadResult: Double) : SpeedTestStatus()
    data class Completed(val result: SpeedTestResult) : SpeedTestStatus()
    data class Error(val message: String) : SpeedTestStatus()
}

interface SpeedTestRepository {
    fun runSpeedTest(): Flow<SpeedTestStatus>
}
