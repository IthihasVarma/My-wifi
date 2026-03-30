package com.mywifi.feature.speedtest.presentation.screens.speedtest

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mywifi.feature.speedtest.domain.model.SpeedTestResult
import com.mywifi.feature.speedtest.domain.repository.SpeedTestStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedTestScreen(viewModel: SpeedTestViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Speed Test", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is SpeedTestStatus.Idle -> StartTestView(onStart = { viewModel.startSpeedTest() })
                
                is SpeedTestStatus.TestingPing -> TestingProgressView(step = "Testing Ping...")
                
                is SpeedTestStatus.TestingDownload -> TestingProgressView(
                    step = "Testing Download Speed...",
                    details = "Ping: ${state.pingResult} ms"
                )
                
                is SpeedTestStatus.TestingUpload -> TestingProgressView(
                    step = "Testing Upload Speed...",
                    details = "Ping: ${state.pingResult} ms | DL: ${String.format("%.1f", state.downloadResult)} Mbps"
                )
                
                is SpeedTestStatus.Completed -> FinalResultView(state.result, onRetest = { viewModel.startSpeedTest() })
                
                is SpeedTestStatus.Error -> ErrorView(message = state.message, onRetry = { viewModel.resetTest() })
            }
        }
    }
}

@Composable
fun StartTestView(onStart: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FloatingActionButton(
            onClick = onStart,
            shape = CircleShape,
            modifier = Modifier.size(120.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Start Test",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Start Speed Test",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TestingProgressView(step: String, details: String? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(
            modifier = Modifier.size(80.dp),
            strokeWidth = 6.dp,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = step,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Medium
        )
        if (details != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = details,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FinalResultView(result: SpeedTestResult, onRetest: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Connection Quality", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = result.speedRating,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ResultItem("Ping", "${result.pingMs} ms")
            ResultItem("Download", "${String.format("%.1f", result.downloadMbps)} Mbps")
            ResultItem("Upload", "${String.format("%.1f", result.uploadMbps)} Mbps")
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = onRetest, 
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Text("Test Again")
        }
    }
}

@Composable
fun ResultItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Error", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = message, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onRetry) {
            Text("Go Back")
        }
    }
}
