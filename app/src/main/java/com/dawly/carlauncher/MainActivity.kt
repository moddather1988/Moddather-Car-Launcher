package com.dawly.carlauncher

import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dawly.carlauncher.ui.dashboard.DashboardScreen
import com.dawly.carlauncher.ui.drawer.AppDrawerScreen
import com.dawly.carlauncher.ui.onboarding.OnboardingScreen
import com.dawly.carlauncher.ui.settings.*
import com.dawly.carlauncher.ui.theme.BgDeepTeal
import com.dawly.carlauncher.ui.theme.CarLauncherTheme
import com.dawly.carlauncher.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveCarMode()

        setContent {
            val isLoaded by viewModel.isPrefsLoaded.collectAsState()
            val settings by viewModel.settings.collectAsState()

            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            LaunchedEffect(isLoaded, settings.onboardingCompleted) {
                if (isLoaded && settings.onboardingCompleted) {
                    viewModel.startGps()
                }
            }

            CarLauncherTheme {
                if (!isLoaded) {
                    Box(modifier = Modifier.fillMaxSize().background(BgDeepTeal))
                } else {
                    val navController = rememberNavController()
                    val startRoute = remember {
                        if (settings.onboardingCompleted) "dashboard" else "onboarding"
                    }

                    NavHost(navController = navController, startDestination = startRoute) {
                        composable("onboarding") {
                            OnboardingScreen(
                                viewModel = viewModel,
                                onFinish = {
                                    navController.navigate("dashboard") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = viewModel,
                                onOpenSettings = { navController.navigate("settings_hub") },
                                onOpenMaintenance = { navController.navigate("settings_maintenance") },
                                onOpenAppDrawer = { navController.navigate("app_drawer") }
                            )
                        }
                        composable("app_drawer") {
                            AppDrawerScreen(
                                viewModel = viewModel,
                                onBackHome = { navController.popBackStack("dashboard", false) }
                            )
                        }
                        composable("settings_hub") {
                            SettingsHubScreen(
                                onNavigateToSub = { route -> navController.navigate(route) },
                                onBackHome = { navController.popBackStack("dashboard", false) }
                            )
                        }
                        composable("settings_interface") {
                            InterfaceSettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onHome = { navController.popBackStack("dashboard", false) }
                            )
                        }
                        composable("settings_audio") {
                            AudioSettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onHome = { navController.popBackStack("dashboard", false) }
                            )
                        }
                        composable("settings_location") {
                            LocationSettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onHome = { navController.popBackStack("dashboard", false) }
                            )
                        }
                        composable("settings_maintenance") {
                            AlertsAndMaintenanceScreen(
                                viewModel = viewModel,
                                initialTab = 0,
                                onBack = { navController.popBackStack() },
                                onHome = { navController.popBackStack("dashboard", false) }
                            )
                        }
                        composable("settings_alerts") {
                            AlertsAndMaintenanceScreen(
                                viewModel = viewModel,
                                initialTab = 1,
                                onBack = { navController.popBackStack() },
                                onHome = { navController.popBackStack("dashboard", false) }
                            )
                        }
                        composable("settings_system") {
                            SystemSettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onHome = { navController.popBackStack("dashboard", false) }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_MEDIA_NEXT -> {
                viewModel.nextMedia()
                true
            }
            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                viewModel.previousMedia()
                true
            }
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                viewModel.togglePlayPause()
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    private fun enableImmersiveCarMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
