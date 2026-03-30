package com.mywifi.feature.scanner.presentation.screens.generation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mywifi.feature.scanner.domain.model.WifiGenerationReport
import com.mywifi.feature.scanner.domain.usecase.generation.GetWifiGenerationReportUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GenerationUiState {
    object Loading : GenerationUiState()
    data class Success(val report: WifiGenerationReport) : GenerationUiState()
    data class Error(val message: String) : GenerationUiState()
}

class GenerationViewModel(
    private val getGenerationReportUseCase: GetWifiGenerationReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<GenerationUiState>(GenerationUiState.Loading)
    val uiState: StateFlow<GenerationUiState> = _uiState.asStateFlow()

    init {
        analyzeGeneration()
    }

    fun analyzeGeneration() {
        viewModelScope.launch {
            _uiState.value = GenerationUiState.Loading
            try {
                val report = getGenerationReportUseCase()
                _uiState.value = GenerationUiState.Success(report)
            } catch (e: Exception) {
                _uiState.value = GenerationUiState.Error(e.message ?: "Analysis failed")
            }
        }
    }
}
