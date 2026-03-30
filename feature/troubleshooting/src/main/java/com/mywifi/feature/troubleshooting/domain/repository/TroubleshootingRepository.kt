package com.mywifi.feature.troubleshooting.domain.repository

import com.mywifi.feature.troubleshooting.domain.model.TroubleshootingCategory
import com.mywifi.feature.troubleshooting.domain.model.TroubleshootingQuestion

interface TroubleshootingRepository {
    suspend fun getCategories(): List<TroubleshootingCategory>
    suspend fun getQuestionsForCategory(categoryId: String): List<TroubleshootingQuestion>
    suspend fun getQuestionDetails(categoryId: String, questionId: String): TroubleshootingQuestion?
}
