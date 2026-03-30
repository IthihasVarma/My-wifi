package com.mywifi.feature.report.presentation.screens.report

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mywifi.feature.report.domain.model.OverallRating
import com.mywifi.feature.report.domain.model.WifiReport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(viewModel: ReportViewModel) {
    val report by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Final WiFi Report", fontWeight = FontWeight.Bold) })
        }
    ) { paddingValues ->
        if (report == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues), 
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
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
                // Section 1: Overall Rating
                item {
                    OverallRatingCard(report!!.overallRating)
                }

                // Section 2: Network Summary
                item {
                    SectionHeader("Network Summary")
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            report!!.wifiInfo?.let { info ->
                                Text("SSID: ${info.ssid ?: "Unknown"}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text("Security Type: ${info.securityType}", style = MaterialTheme.typography.bodyMedium)
                                Text("Frequency Band: ${info.band} (${info.frequency} MHz)", style = MaterialTheme.typography.bodyMedium)
                            } ?: Text("Network summary data missing.")
                            
                            report!!.generationReport?.let { gen ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Generation: ${gen.generationName}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                                Text(gen.description, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Section 3: Signal Quality
                item {
                    SectionHeader("Signal Quality")
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            report!!.wifiInfo?.let { info ->
                                Text("Signal Strength: ${info.rssi} dBm", style = MaterialTheme.typography.bodyLarge)
                                Text("Quality Rating: ${info.signalQuality}", style = MaterialTheme.typography.bodyMedium)
                                Text("Max Link Speed: ${info.linkSpeed} Mbps", style = MaterialTheme.typography.bodyMedium)
                            } ?: Text("Signal metrics unavailable.")
                        }
                    }
                }

                // Section 4: Performance Results
                item {
                    SectionHeader("Performance Results")
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            report!!.speedTestResult?.let { speed ->
                                Text("Speed Rating: ${speed.speedRating}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Download: ${String.format("%.1f", speed.downloadMbps)} Mbps", style = MaterialTheme.typography.bodyMedium)
                                Text("Upload: ${String.format("%.1f", speed.uploadMbps)} Mbps", style = MaterialTheme.typography.bodyMedium)
                                Text("Latency (Ping): ${String.format("%.0f", speed.pingMs)} ms", style = MaterialTheme.typography.bodyMedium)
                            } ?: Text("Perform a reliable speed test to see results.")
                        }
                    }
                }

                // Section 5: Top Recommendations
                if (report!!.recommendations.isNotEmpty()) {
                    item {
                        SectionHeader("Top Recommendations")
                    }
                    items(report!!.recommendations) { rec ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = rec.title, 
                                    style = MaterialTheme.typography.titleMedium, 
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = rec.description, 
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OverallRatingCard(rating: OverallRating) {
    val (statusString, color) = when(rating) {
        OverallRating.EXCELLENT -> "Excellent" to MaterialTheme.colorScheme.primary
        OverallRating.VERY_GOOD -> "Very Good" to MaterialTheme.colorScheme.primary
        OverallRating.GOOD -> "Good" to MaterialTheme.colorScheme.secondary
        OverallRating.NEEDS_IMPROVEMENT -> "Needs Improvement" to MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Overall Network Health", style = MaterialTheme.typography.titleMedium)
            Text(
                text = statusString,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        color = MaterialTheme.colorScheme.onSurface
    )
}
