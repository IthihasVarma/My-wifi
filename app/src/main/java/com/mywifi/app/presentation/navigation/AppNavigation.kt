package com.mywifi.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mywifi.app.presentation.screens.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val SPEED_TEST = "speed_test"
    const val WIFI_INFO = "wifi_info"
    const val TROUBLESHOOT = "troubleshoot"
    const val REPORT = "report"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(route = Routes.HOME) {
            HomeScreen(
                onNavigateToSpeedTest = { navController.navigate(Routes.SPEED_TEST) },
                onNavigateToWifiInfo = { navController.navigate(Routes.WIFI_INFO) },
                onNavigateToTroubleshoot = { navController.navigate(Routes.TROUBLESHOOT) },
                onNavigateToReport = { navController.navigate(Routes.REPORT) }
            )
        }
        
        // Feature Module Destinations (Placeholders for now)
        composable(route = Routes.SPEED_TEST) {
            // TODO: Call SpeedTestScreen from :feature:speedtest
        }
        
        composable(route = Routes.WIFI_INFO) {
            // TODO: Call ScannerScreen from :feature:scanner
        }
        
        composable(route = Routes.TROUBLESHOOT) {
            // TODO: Call TroubleshootScreen from :feature:troubleshoot
        }
        
        composable(route = Routes.REPORT) {
            // TODO: Call ReportScreen from :feature:report
        }
    }
}
