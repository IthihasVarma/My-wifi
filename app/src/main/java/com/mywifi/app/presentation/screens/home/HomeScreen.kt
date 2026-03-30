package com.mywifi.app.presentation.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mywifi.app.presentation.screens.home.components.HomeCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSpeedTest: () -> Unit,
    onNavigateToTroubleshoot: () -> Unit,
    onNavigateToWifiInfo: () -> Unit,
    onNavigateToReport: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "My Wifi", 
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
        ) {
            item {
                Text(
                    text = "What would you like to do?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            item {
                HomeCard(
                    title = "Speed Test",
                    description = "Check your current download and upload speeds.",
                    icon = Icons.Default.NetworkCheck,
                    onClick = onNavigateToSpeedTest
                )
            }
            
            item {
                HomeCard(
                    title = "Know Your WiFi",
                    description = "Detailed scan of your active network and generation.",
                    icon = Icons.Default.Info,
                    onClick = onNavigateToWifiInfo
                )
            }
            
            item {
                HomeCard(
                    title = "Troubleshoot WiFi",
                    description = "Offline guide to fix common connection issues.",
                    icon = Icons.Default.Build,
                    onClick = onNavigateToTroubleshoot
                )
            }
            
            item {
                HomeCard(
                    title = "WiFi Report",
                    description = "Smart recommendations and final health status.",
                    icon = Icons.Default.PieChart,
                    onClick = onNavigateToReport
                )
            }
        }
    }
}
