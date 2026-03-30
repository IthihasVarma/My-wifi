package com.mywifi.feature.report.domain.repository

import com.mywifi.feature.report.domain.model.WifiHealthReport

interface ReportRepository {
    suspend fun generateHealthReport(): WifiHealthReport?
}
