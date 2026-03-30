package com.mywifi.feature.report.presentation.screens.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mywifi.feature.report.domain.model.WifiRecommendation
import com.mywifi.feature.report.domain.model.WifiReport
import com.mywifi.feature.report.domain.usecase.report.GenerateWifiReportUseCase
import com.mywifi.feature.scanner.domain.model.WifiGenerationReport
import com.mywifi.feature.scanner.domain.model.WifiInfo
import com.mywifi.feature.speedtest.domain.model.SpeedTestResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReportViewModel(
    private val generateWifiReportUseCase: GenerateWifiReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<WifiReport?>(null)
    val uiState: StateFlow<WifiReport?> = _uiState.asStateFlow()

    fun buildFinalReport(
        wifiInfo: WifiInfo?,
        speedTestResult: SpeedTestResult?,
        generationReport: WifiGenerationReport?,
        recommendations: List<WifiRecommendation>
    ) {
        viewModelScope.launch {
            val report = generateWifiReportUseCase(
                wifiInfo = wifiInfo,
                speedTestResult = speedTestResult,
                generationReport = generationReport,
                recommendations = recommendations
            )
            _uiState.value = report
        }
    }
}
