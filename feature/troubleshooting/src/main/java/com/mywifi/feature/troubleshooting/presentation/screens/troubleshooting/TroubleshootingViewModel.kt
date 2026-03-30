package com.mywifi.feature.troubleshooting.presentation.screens.troubleshooting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mywifi.feature.troubleshooting.domain.model.TroubleshootingCategory
import com.mywifi.feature.troubleshooting.domain.model.TroubleshootingQuestion
import com.mywifi.feature.troubleshooting.domain.repository.TroubleshootingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TroubleshootingViewModel(
    private val repository: TroubleshootingRepository
) : ViewModel() {

    private val _categories = MutableStateFlow<List<TroubleshootingCategory>>(emptyList())
    val categories: StateFlow<List<TroubleshootingCategory>> = _categories.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _categories.value = repository.getCategories()
        }
    }

    suspend fun getCategory(categoryId: String): TroubleshootingCategory? {
        if (categories.value.isEmpty()) {
            _categories.value = repository.getCategories()
        }
        return categories.value.find { it.id == categoryId }
    }

    suspend fun getQuestion(categoryId: String, questionId: String): TroubleshootingQuestion? {
        return getCategory(categoryId)?.questions?.find { it.id == questionId }
    }
}
