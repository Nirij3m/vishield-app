package com.example.vishield.ui.navigation

sealed class Screen(val route: String) {
    data object Consent : Screen("consent")
    data object ServerConfig : Screen("server_config")
    data object Dashboard : Screen("dashboard")
    data object Threats : Screen("threats")
    data object ThreatDetails : Screen("threat_details")
    data object AdminSettings : Screen("admin_settings")
}
