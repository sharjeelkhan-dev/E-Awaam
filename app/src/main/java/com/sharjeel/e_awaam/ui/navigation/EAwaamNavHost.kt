package com.sharjeel.e_awaam.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object EntitlementFinder : Screen("entitlement_finder")
    data object OfflineComplaints : Screen("offline_complaints")
    data object AgriSubsidies : Screen("agri_subsidies")
    data object WeatherAdvisory : Screen("weather_advisory")
    data object MandiPrices : Screen("mandi_prices")
    data object CropDoctor : Screen("crop_doctor")
    data object BiometricVault : Screen("biometric_vault")
    data object ScamShield : Screen("scam_shield")
    data object EvidenceEngine : Screen("evidence_engine")
    data object ServiceRegistry : Screen("service_registry")
    data object SettingsPrivacy : Screen("settings_privacy")
}

@Composable
fun EAwaamNavHost(
    navController: NavHostController,
    onOpenVoiceAssistant: () -> Unit,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Home.route,
    onNavigateTo: (String) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            onNavigateTo(Screen.Home.route)
        }
    }
}
