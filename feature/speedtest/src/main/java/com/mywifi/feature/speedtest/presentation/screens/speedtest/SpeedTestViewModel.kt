package com.mywifi.feature.speedtest.presentation.screens.speedtest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mywifi.feature.speedtest.domain.repository.SpeedTestStatus
import com.mywifi.feature.speedtest.domain.usecase.speedtest.RunSpeedTestUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SpeedTestViewModel(
    private val runSpeedTestUseCase: RunSpeedTestUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SpeedTestStatus>(SpeedTestStatus.Idle)
    val uiState: StateFlow<SpeedTestStatus> = _uiState.asStateFlow()

    fun startSpeedTest() {
        viewModelScope.launch {
            runSpeedTestUseCase().collect { status ->
                _uiState.value = status
            }
        }
    }

    fun resetTest() {
        _uiState.value = SpeedTestStatus.Idle
    }
}
