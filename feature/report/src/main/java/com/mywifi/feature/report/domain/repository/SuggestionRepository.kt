package com.mywifi.feature.report.domain.repository

import com.mywifi.feature.report.domain.usecase.recommendation.NetworkMetrics

interface SuggestionRepository {
    suspend fun getCurrentNetworkMetrics(): NetworkMetrics?
}
