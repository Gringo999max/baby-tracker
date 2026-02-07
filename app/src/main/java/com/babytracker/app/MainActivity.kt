package com.babytracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.billing.BillingManager
import com.babytracker.app.ui.navigation.AppNavigation
import com.babytracker.app.ui.navigation.Screen
import com.babytracker.app.ui.theme.BabyTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var preferences: AppPreferences
    @Inject lateinit var billingManager: BillingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize billing
        billingManager.initialize()

        // Increment app open count
        runBlocking { preferences.incrementAppOpenCount() }

        // Determine start destination
        val onboardingCompleted = runBlocking { preferences.isOnboardingCompleted.first() }
        val startDestination = if (onboardingCompleted) Screen.Home.route else Screen.Onboarding.route

        setContent {
            val isDarkMode by preferences.isDarkMode.collectAsStateWithLifecycle(initialValue = false)
            val isPremium by preferences.isPremium.collectAsStateWithLifecycle(initialValue = false)

            BabyTrackerTheme(darkTheme = isDarkMode) {
                AppNavigation(
                    startDestination = startDestination,
                    isDarkMode = isDarkMode,
                    isPremium = isPremium,
                    onToggleDarkMode = {
                        runBlocking { preferences.setDarkMode(!isDarkMode) }
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        billingManager.destroy()
    }
}
