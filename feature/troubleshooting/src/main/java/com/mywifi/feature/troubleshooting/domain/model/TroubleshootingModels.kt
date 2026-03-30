package com.mywifi.feature.troubleshooting.domain.model

data class TroubleshootingCategory(
    val id: String,
    val title: String,
    val questions: List<TroubleshootingQuestion>
)

data class TroubleshootingQuestion(
    val id: String,
    val question: String,
    val answer: String
)
