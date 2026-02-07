package com.babytracker.app.ui.navigation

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
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.babytracker.app.ui.diaper.DiaperScreen
import com.babytracker.app.ui.feeding.FeedingScreen
import com.babytracker.app.ui.growth.GrowthScreen
import com.babytracker.app.ui.health.HealthScreen
import com.babytracker.app.ui.home.HomeScreen
import com.babytracker.app.ui.milestones.MilestonesScreen
import com.babytracker.app.ui.onboarding.OnboardingScreen
import com.babytracker.app.ui.paywall.PaywallScreen
import com.babytracker.app.ui.settings.SettingsScreen
import com.babytracker.app.ui.sleep.SleepScreen
import com.babytracker.app.ui.statistics.StatisticsScreen

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Paywall : Screen("paywall?source={source}") {
        fun createRoute(source: String = "onboarding") = "paywall?source=$source"
    }
    data object Home : Screen("home")
    data object Feeding : Screen("feeding?editId={editId}") {
        fun createRoute(editId: Long = -1L) = "feeding?editId=$editId"
    }
    data object Sleep : Screen("sleep?editId={editId}") {
        fun createRoute(editId: Long = -1L) = "sleep?editId=$editId"
    }
    data object Diaper : Screen("diaper?editId={editId}") {
        fun createRoute(editId: Long = -1L) = "diaper?editId=$editId"
    }
    data object Growth : Screen("growth")
    data object Health : Screen("health")
    data object Milestones : Screen("milestones")
    data object Statistics : Screen("statistics")
    data object Settings : Screen("settings")
}

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : BottomNavItem("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    data object Stats : BottomNavItem("statistics", "Stats", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    data object Milestones : BottomNavItem("milestones", "Milestones", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents)
    data object Settings : BottomNavItem("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Stats,
    BottomNavItem.Milestones,
    BottomNavItem.Settings
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    startDestination: String,
    isDarkMode: Boolean,
    isPremium: Boolean,
    onToggleDarkMode: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = { Text(item.title) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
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
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues),
            enterTransition = { slideInHorizontally(tween(300)) { it } + fadeIn(tween(300)) },
            exitTransition = { slideOutHorizontally(tween(300)) { -it } + fadeOut(tween(300)) },
            popEnterTransition = { slideInHorizontally(tween(300)) { -it } + fadeIn(tween(300)) },
            popExitTransition = { slideOutHorizontally(tween(300)) { it } + fadeOut(tween(300)) }
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        navController.navigate(Screen.Paywall.createRoute("onboarding")) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.Paywall.route,
                arguments = listOf(navArgument("source") { defaultValue = "onboarding" })
            ) { backStackEntry ->
                val source = backStackEntry.arguments?.getString("source") ?: "onboarding"
                PaywallScreen(
                    source = source,
                    onSubscribe = {
                        navigateToHome(navController, source)
                    },
                    onSkip = {
                        navigateToHome(navController, source)
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    isPremium = isPremium,
                    onNavigateToFeeding = { navController.navigate(Screen.Feeding.createRoute()) },
                    onNavigateToSleep = { navController.navigate(Screen.Sleep.createRoute()) },
                    onNavigateToDiaper = { navController.navigate(Screen.Diaper.createRoute()) },
                    onNavigateToGrowth = { navController.navigate(Screen.Growth.route) },
                    onNavigateToHealth = { navController.navigate(Screen.Health.route) },
                    onNavigateToPaywall = { navController.navigate(Screen.Paywall.createRoute("home")) }
                )
            }

            composable(
                route = Screen.Feeding.route,
                arguments = listOf(navArgument("editId") { type = NavType.LongType; defaultValue = -1L })
            ) {
                FeedingScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Sleep.route,
                arguments = listOf(navArgument("editId") { type = NavType.LongType; defaultValue = -1L })
            ) {
                SleepScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Diaper.route,
                arguments = listOf(navArgument("editId") { type = NavType.LongType; defaultValue = -1L })
            ) {
                DiaperScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable(Screen.Growth.route) {
                GrowthScreen(
                    onBack = { navController.popBackStack() },
                    isPremium = isPremium,
                    onNavigateToPaywall = { navController.navigate(Screen.Paywall.createRoute("growth")) }
                )
            }

            composable(Screen.Health.route) {
                HealthScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Milestones.route) {
                MilestonesScreen(
                    isPremium = isPremium,
                    onNavigateToPaywall = { navController.navigate(Screen.Paywall.createRoute("milestones")) }
                )
            }

            composable(Screen.Statistics.route) {
                StatisticsScreen(
                    isPremium = isPremium,
                    onNavigateToPaywall = { navController.navigate(Screen.Paywall.createRoute("statistics")) }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    isDarkMode = isDarkMode,
                    isPremium = isPremium,
                    onToggleDarkMode = onToggleDarkMode,
                    onNavigateToPaywall = { navController.navigate(Screen.Paywall.createRoute("settings")) }
                )
            }
        }
    }
}

private fun navigateToHome(navController: NavHostController, source: String) {
    if (source == "onboarding") {
        navController.navigate(Screen.Home.route) {
            popUpTo(0) { inclusive = true }
        }
    } else {
        navController.popBackStack()
    }
}
