package com.example.vishield.ui.navigation

import android.content.Context
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.vishield.ui.screens.AdminSettingsScreen
import com.example.vishield.ui.screens.ConsentScreen
import com.example.vishield.ui.screens.DashboardScreen
import com.example.vishield.ui.screens.DashboardViewModel
import com.example.vishield.ui.screens.ServerConfigScreen
import com.example.vishield.ui.screens.ThreatDetailsScreen
import com.example.vishield.ui.screens.ThreatsScreen
import com.example.vishield.ui.theme.AppColors

@Composable
fun ViShieldNavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val hasConsented = remember {
        context.getSharedPreferences("vishield_prefs", Context.MODE_PRIVATE)
            .getBoolean("consent_given", false)
    }
    val startDestination = if (hasConsented) Screen.Dashboard.route else Screen.Consent.route

    val sharedViewModel: DashboardViewModel = viewModel()

    val iosEasing = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
    val duration = 500

    // Reordered route list to handle logical tab/push navigation
    val routeOrder = listOf(
        Screen.Consent.route,
        Screen.Dashboard.route,
        Screen.Threats.route,
        Screen.AdminSettings.route,
        Screen.ServerConfig.route, // ServerConfig is now logically "after" Settings
        Screen.ThreatDetails.route
    )

    fun getRouteIndex(route: String?): Int {
        if (route == null) return 0
        // Extract base route from paths with arguments
        val baseRoute = route.split("/").first()
        return routeOrder.indexOfFirst { it.startsWith(baseRoute) }.coerceAtLeast(0)
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.background(AppColors.Background),
        enterTransition = {
            val initialIndex = getRouteIndex(initialState.destination.route)
            val targetIndex = getRouteIndex(targetState.destination.route)
            val isGoingRight = targetIndex > initialIndex
            
            slideInHorizontally(
                initialOffsetX = { if (isGoingRight) it else -it }, 
                animationSpec = tween(duration, easing = iosEasing)
            ) + fadeIn(animationSpec = tween(duration))
        },
        exitTransition = {
            val initialIndex = getRouteIndex(initialState.destination.route)
            val targetIndex = getRouteIndex(targetState.destination.route)
            val isGoingRight = targetIndex > initialIndex
            
            slideOutHorizontally(
                targetOffsetX = { if (isGoingRight) -it / 4 else it / 4 }, 
                animationSpec = tween(duration, easing = iosEasing)
            ) + fadeOut(animationSpec = tween(duration))
        },
        popEnterTransition = {
            val initialIndex = getRouteIndex(initialState.destination.route)
            val targetIndex = getRouteIndex(targetState.destination.route)
            val isBackToLeft = targetIndex < initialIndex
            
            slideInHorizontally(
                initialOffsetX = { if (isBackToLeft) -it / 4 else it / 4 }, 
                animationSpec = tween(duration, easing = iosEasing)
            ) + fadeIn(animationSpec = tween(duration))
        },
        popExitTransition = {
            val initialIndex = getRouteIndex(initialState.destination.route)
            val targetIndex = getRouteIndex(targetState.destination.route)
            val isBackToLeft = targetIndex < initialIndex
            
            slideOutHorizontally(
                targetOffsetX = { if (isBackToLeft) it else -it }, 
                animationSpec = tween(duration, easing = iosEasing)
            ) + fadeOut(animationSpec = tween(duration))
        }
    ) {
        composable(Screen.Consent.route) {
            ConsentScreen(
                onAccept = {
                    navController.navigate(Screen.ServerConfig.route + "/true") {
                        popUpTo(Screen.Consent.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.ServerConfig.route + "/{isFirstRun}") { backStackEntry ->
            val isFirstRun = backStackEntry.arguments?.getString("isFirstRun")?.toBoolean() ?: false
            ServerConfigScreen(
                onComplete = {
                    if (isFirstRun) {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.ServerConfig.route + "/true") { inclusive = true }
                        }
                    } else {
                        navController.popBackStack()
                    }
                },
                isFirstRun = isFirstRun,
                viewModel = sharedViewModel
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToThreats = { navController.navigate(Screen.Threats.route) },
                onNavigateToSettings = { navController.navigate(Screen.AdminSettings.route) },
                onNavigateToThreatDetails = { navController.navigate(Screen.ThreatDetails.route) },
                viewModel = sharedViewModel
            )
        }
        composable(Screen.Threats.route) {
            ThreatsScreen(
                onNavigateToDashboard = { navController.navigate(Screen.Dashboard.route) },
                onNavigateToSettings = { navController.navigate(Screen.AdminSettings.route) },
                onNavigateToThreatDetails = { navController.navigate(Screen.ThreatDetails.route) },
                viewModel = sharedViewModel
            )
        }
        composable(Screen.ThreatDetails.route) {
            val lastSuspiciousCall by sharedViewModel.lastSuspiciousCall.collectAsState()
            val selectedCall by sharedViewModel.selectedCall.collectAsState()
            val callToShow = selectedCall ?: lastSuspiciousCall

            ThreatDetailsScreen(
                call = callToShow,
                onBack = { navController.popBackStack() },
                onNavigateToSettings = { navController.navigate(Screen.AdminSettings.route) }
            )
        }
        composable(Screen.AdminSettings.route) {
            AdminSettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToServerConfig = {
                    navController.navigate(Screen.ServerConfig.route + "/false")
                }
            )
        }
    }
}
