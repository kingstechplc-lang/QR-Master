package com.qrmaster.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.qrmaster.app.ui.theme.*
import com.qrmaster.app.ui.screens.dashboard.DashboardScreen
import com.qrmaster.app.ui.screens.generate.GenerateScreen
import com.qrmaster.app.ui.screens.scan.ScanScreen
import com.qrmaster.app.ui.screens.history.HistoryScreen
import com.qrmaster.app.ui.screens.templates.TemplatesScreen
import com.qrmaster.app.ui.screens.batch.BatchGenerateScreen
import com.qrmaster.app.ui.screens.importqr.ImportGalleryScreen
import com.qrmaster.app.ui.screens.settings.SettingsScreen
import com.qrmaster.app.ui.screens.splash.SplashScreen
import com.qrmaster.app.ui.screens.onboarding.OnboardingScreen
import com.qrmaster.app.ui.screens.analytics.AnalyticsScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    data object Splash : Screen("splash", "Splash", Icons.Filled.QrCode2, Icons.Filled.QrCode2)
    data object Onboarding : Screen("onboarding", "Onboarding", Icons.Filled.TouchApp, Icons.Filled.TouchApp)
    data object Dashboard : Screen("dashboard", "Home", Icons.Outlined.Home, Icons.Filled.Home)
    data object Generate : Screen("generate", "Generate", Icons.Outlined.QrCode2, Icons.Filled.QrCode2)
    data object Scan : Screen("scan", "Scan", Icons.Outlined.QrCodeScanner, Icons.Filled.QrCodeScanner)
    data object History : Screen("history", "History", Icons.Outlined.History, Icons.Filled.History)
    data object Templates : Screen("templates", "Templates", Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome)
    data object Batch : Screen("batch", "Batch", Icons.Outlined.DynamicFeed, Icons.Filled.DynamicFeed)
    data object Import : Screen("import", "Import", Icons.Outlined.FileUpload, Icons.Filled.FileUpload)
    data object Settings : Screen("settings", "Settings", Icons.Outlined.Settings, Icons.Filled.Settings)
    data object Analytics : Screen("analytics", "Analytics", Icons.Outlined.BarChart, Icons.Filled.BarChart)
    data object GenerateWithTemplate : Screen("generate_from_template/{templateId}", "Generate", Icons.Outlined.QrCode2, Icons.Filled.QrCode2)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Generate,
    Screen.Scan,
    Screen.History
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRMasterNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        containerColor = GradientStart,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = DarkSurface,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true

                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selected = selected,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentGradient1,
                                selectedTextColor = AccentGradient1,
                                unselectedIconColor = Color(0xFF888899),
                                unselectedTextColor = Color(0xFF888899),
                                indicatorColor = AccentGradient1.copy(alpha = 0.15f)
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 3 } },
            exitTransition = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { -it / 3 } },
            popExitTransition = { fadeOut(tween(200)) }
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onSplashComplete = {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToGenerate = { navController.navigate(Screen.Generate.route) },
                    onNavigateToScan = { navController.navigate(Screen.Scan.route) },
                    onNavigateToTemplates = { navController.navigate(Screen.Templates.route) },
                    onNavigateToBatch = { navController.navigate(Screen.Batch.route) },
                    onNavigateToImport = { navController.navigate(Screen.Import.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) }
                )
            }
            composable(Screen.Generate.route) {
                GenerateScreen()
            }
            composable(Screen.Scan.route) {
                ScanScreen()
            }
            composable(Screen.History.route) {
                HistoryScreen()
            }
            composable(Screen.Templates.route) {
                TemplatesScreen(
                    onTemplateSelected = { template ->
                        navController.navigate("generate_from_template/${template.id}")
                    }
                )
            }
            composable(Screen.Batch.route) {
                BatchGenerateScreen()
            }
            composable(Screen.Import.route) {
                ImportGalleryScreen()
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
            composable(Screen.Analytics.route) {
                AnalyticsScreen()
            }
            composable(
                route = Screen.GenerateWithTemplate.route,
                arguments = listOf(navArgument("templateId") { type = NavType.StringType })
            ) { backStackEntry ->
                val templateId = backStackEntry.arguments?.getString("templateId") ?: ""
                GenerateScreen(preselectedTemplateId = templateId)
            }
        }
    }
}
