package com.mywifi.feature.troubleshooting.data.repository

import android.content.Context
import com.mywifi.feature.troubleshooting.domain.model.TroubleshootingCategory
import com.mywifi.feature.troubleshooting.domain.model.TroubleshootingQuestion
import com.mywifi.feature.troubleshooting.domain.repository.TroubleshootingRepository
import org.json.JSONArray
import java.io.InputStreamReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TroubleshootingRepositoryImpl(
    private val context: Context
) : TroubleshootingRepository {
    
    // Memory cache to prevent repeated disk I/O parsing
    private var cachedCategories: List<TroubleshootingCategory>? = null

    override suspend fun getCategories(): List<TroubleshootingCategory> = withContext(Dispatchers.IO) {
        if (cachedCategories == null) {
            cachedCategories = loadCategoriesFromAssets()
        }
        return@withContext cachedCategories ?: emptyList()
    }

    override suspend fun getQuestionsForCategory(categoryId: String): List<TroubleshootingQuestion> {
        return getCategories().find { it.id == categoryId }?.questions ?: emptyList()
    }

    override suspend fun getQuestionDetails(categoryId: String, questionId: String): TroubleshootingQuestion? {
        return getQuestionsForCategory(categoryId).find { it.id == questionId }
    }

    private fun loadCategoriesFromAssets(): List<TroubleshootingCategory> {
        return try {
            val inputStream = context.assets.open("troubleshooting.json")
            val jsonString = InputStreamReader(inputStream).readText()
            
            // Map flat JSON array into categorized structures
            val jsonArray = JSONArray(jsonString)
            val categoryMap = mutableMapOf<String, MutableList<TroubleshootingQuestion>>()
            
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val categoryName = item.getString("category")
                val questionText = item.getString("question")
                val answerText = item.getString("answer")
                
                if (!categoryMap.containsKey(categoryName)) {
                    categoryMap[categoryName] = mutableListOf()
                }
                categoryMap[categoryName]?.add(
                    TroubleshootingQuestion(
                        id = "q_${categoryName.hashCode()}_$i",
                        question = questionText,
                        answer = answerText
                    )
                )
            }
            
            // Convert to immutable data class list
            categoryMap.map { (catName, qList) ->
                TroubleshootingCategory(
                    id = "c_${catName.hashCode()}",
                    title = catName,
                    questions = qList
                )
            }.toList()
            
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
