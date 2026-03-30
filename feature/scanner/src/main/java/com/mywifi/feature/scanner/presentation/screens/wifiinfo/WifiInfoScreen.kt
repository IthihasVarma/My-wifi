package com.mywifi.feature.scanner.presentation.screens.wifiinfo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mywifi.feature.scanner.domain.model.WifiInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiInfoScreen(viewModel: WifiInfoViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Know Your WiFi", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = { viewModel.scanWifi() }) {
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
                is WifiInfoState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.padding(top = 32.dp))
                }
                is WifiInfoState.Error -> {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.scanWifi() }) {
                            Text("Retry")
                        }
                    }
                }
                is WifiInfoState.Success -> {
                    WifiInfoContent(info = state.wifiInfo)
                }
            }
        }
    }
}

@Composable
fun WifiInfoContent(info: WifiInfo) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        item {
            InfoCard(title = "Network Details") {
                InfoRow("SSID", info.ssid)
                InfoRow("BSSID", info.bssid)
                InfoRow("IP Address", info.ipAddress)
            }
        }
        item {
            InfoCard(title = "Signal Quality") {
                InfoRow("Strength (RSSI)", "${info.rssi} dBm")
                InfoRow("Quality", info.signalQualityLabel)
            }
        }
        item {
            InfoCard(title = "Security") {
                InfoRow("Type", info.securityType)
            }
        }
        item {
            InfoCard(title = "Technical Details") {
                InfoRow("Link Speed", "${info.linkSpeedMbps} Mbps")
                InfoRow("Frequency", "${info.frequencyMHz} MHz")
                InfoRow("Band", info.band)
                InfoRow("Gateway IP", info.gatewayIp)
                InfoRow("DNS Servers", info.dnsServers.joinToString(", "))
            }
        }
    }
}

@Composable
fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(left = 16.dp) // Provide spacing if value is long
        )
    }
}
