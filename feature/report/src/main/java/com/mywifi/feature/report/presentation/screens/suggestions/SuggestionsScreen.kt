package com.mywifi.feature.report.presentation.screens.suggestions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mywifi.feature.report.domain.model.SeverityLevel
import com.mywifi.feature.report.domain.model.WifiRecommendation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuggestionsScreen(viewModel: SuggestionsViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Recommendations", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = { viewModel.fetchSuggestions() }) {
                        Text("Refresh", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val state = uiState) {
                is SuggestionsUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.padding(top = 48.dp))
                }
                is SuggestionsUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                is SuggestionsUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(state.recommendations) { rec ->
                            RecommendationCard(recommendation = rec)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendationCard(recommendation: WifiRecommendation) {
    val (icon, color, containerColor) = when (recommendation.severityLevel) {
        SeverityLevel.INFO -> Triple(
            Icons.Default.Info, 
            MaterialTheme.colorScheme.primary, 
            MaterialTheme.colorScheme.primaryContainer
        )
        SeverityLevel.WARNING -> Triple(
            Icons.Default.Warning, 
            MaterialTheme.colorScheme.error, 
            MaterialTheme.colorScheme.errorContainer
        )
        SeverityLevel.IMPROVEMENT -> Triple(
            Icons.Default.Star, 
            Color(0xFFE65100), // Actionable Orange
            Color(0xFFFFF3E0)  
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = recommendation.severityLevel.name,
                tint = color,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = recommendation.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = recommendation.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
