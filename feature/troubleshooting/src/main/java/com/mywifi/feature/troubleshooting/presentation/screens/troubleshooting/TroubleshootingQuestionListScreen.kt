package com.mywifi.feature.troubleshooting.presentation.screens.troubleshooting

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mywifi.feature.troubleshooting.domain.model.TroubleshootingCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TroubleshootingQuestionListScreen(
    categoryId: String,
    viewModel: TroubleshootingViewModel,
    onQuestionClick: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var category by remember { mutableStateOf<TroubleshootingCategory?>(null) }
    
    LaunchedEffect(categoryId) {
        category = viewModel.getCategory(categoryId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category?.title ?: "Questions", fontWeight = FontWeight.Medium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (category == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
            ) {
                items(category!!.questions) { question ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onQuestionClick(categoryId, question.id) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
