package com.mywifi.feature.scanner.presentation.screens.wifiinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mywifi.feature.scanner.domain.model.WifiInfo
import com.mywifi.feature.scanner.domain.usecase.wifiinfo.GetWifiInfoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WifiInfoState {
    object Loading : WifiInfoState()
    data class Success(val wifiInfo: WifiInfo) : WifiInfoState()
    data class Error(val message: String) : WifiInfoState()
}

class WifiInfoViewModel(
    private val getWifiInfoUseCase: GetWifiInfoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<WifiInfoState>(WifiInfoState.Loading)
    val uiState: StateFlow<WifiInfoState> = _uiState.asStateFlow()

    init {
        scanWifi()
    }

    fun scanWifi() {
        viewModelScope.launch {
            _uiState.value = WifiInfoState.Loading
            try {
                val info = getWifiInfoUseCase()
                if (info != null) {
                    _uiState.value = WifiInfoState.Success(info)
                } else {
                    _uiState.value = WifiInfoState.Error("Not connected to Wi-Fi or permissions missing.")
                }
            } catch (e: Exception) {
                _uiState.value = WifiInfoState.Error(e.message ?: "An unknown error occurred")
            }
        }
    }
}
