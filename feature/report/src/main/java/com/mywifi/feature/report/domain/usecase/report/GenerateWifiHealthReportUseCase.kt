package com.mywifi.feature.report.domain.usecase.report

import com.mywifi.feature.report.domain.model.WifiHealthReport
import com.mywifi.feature.report.domain.repository.ReportRepository

class GenerateWifiHealthReportUseCase(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(): WifiHealthReport? {
        return repository.generateHealthReport()
    }
}
