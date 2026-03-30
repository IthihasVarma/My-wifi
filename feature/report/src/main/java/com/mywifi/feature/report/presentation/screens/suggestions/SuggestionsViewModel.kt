package com.mywifi.feature.report.presentation.screens.suggestions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mywifi.feature.report.domain.model.WifiRecommendation
import com.mywifi.feature.report.domain.repository.SuggestionRepository
import com.mywifi.feature.report.domain.usecase.recommendation.GenerateWifiRecommendationsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SuggestionsUiState {
    object Loading : SuggestionsUiState()
    data class Success(val recommendations: List<WifiRecommendation>) : SuggestionsUiState()
    data class Error(val message: String) : SuggestionsUiState()
}

class SuggestionsViewModel(
    private val generateUseCase: GenerateWifiRecommendationsUseCase,
    private val repository: SuggestionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SuggestionsUiState>(SuggestionsUiState.Loading)
    val uiState: StateFlow<SuggestionsUiState> = _uiState.asStateFlow()

    init {
        fetchSuggestions()
    }

    fun fetchSuggestions() {
        viewModelScope.launch {
            _uiState.value = SuggestionsUiState.Loading
            try {
                val metrics = repository.getCurrentNetworkMetrics()
                if (metrics != null) {
                    val recommendations = generateUseCase(metrics)
                    _uiState.value = SuggestionsUiState.Success(recommendations)
                } else {
                    _uiState.value = SuggestionsUiState.Error("Please ensure you are connected to a WiFi network to generate smart recommendations.")
                }
            } catch (e: Exception) {
                _uiState.value = SuggestionsUiState.Error(e.message ?: "Failed to critically generate local recommendations.")
            }
        }
    }
}
