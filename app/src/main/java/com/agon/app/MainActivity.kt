package com.agon.app

import android.Manifest
import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.agon.app.data.BrowserPreferences
import com.agon.app.data.MarketRepository
import com.agon.app.data.WeatherRepository
import com.agon.app.ui.screens.BrowserViewScreen
import com.agon.app.ui.screens.HomeScreen
import com.agon.app.ui.screens.SearchScreen
import com.agon.app.ui.screens.SettingsScreen
import com.agon.app.ui.theme.AgonAppTheme
import com.agon.app.ui.theme.ThemeMode
import com.agon.app.viewmodel.BrowserViewModel
import com.agon.app.viewmodel.BrowserViewModelFactory
import com.agon.app.widgets.BeeCalendarWidget
import com.agon.app.widgets.BeeClockWidget
import com.agon.app.widgets.BeeWeatherWidget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Repositories are created once here and shared by the ViewModel.
        val preferences = BrowserPreferences(applicationContext)
        val marketRepository = MarketRepository(preferences)
        val weatherRepository = WeatherRepository(preferences)
        val factory = BrowserViewModelFactory(
            application = application,
            preferences = preferences,
            marketRepository = marketRepository,
            weatherRepository = weatherRepository
        )

        // Keep the home-screen Glance widgets fresh on every app start.
        lifecycleScope.launch {
            runCatching {
                BeeClockWidget().updateAll(this@MainActivity)
                BeeWeatherWidget().updateAll(this@MainActivity)
                BeeCalendarWidget().updateAll(this@MainActivity)
            }
        }

        setContent {
            val browserViewModel: BrowserViewModel = viewModel(factory = factory)
            val themeMode by browserViewModel.themeMode.collectAsState()
            val systemDark = isSystemInDarkTheme()

            // Voice Search needs the microphone, the Calendar widget needs
            // calendar access — ask once on first launch.
            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { /* result is best-effort; features degrade gracefully */ }
            LaunchedEffect(Unit) {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.READ_CALENDAR
                    )
                )
            }

            val view = LocalView.current
            val window = (view.context as? Activity)?.window

            val isDarkTheme = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }

            if (window != null && !view.isInEditMode) {
                LaunchedEffect(isDarkTheme) {
                    WindowCompat.setDecorFitsSystemWindows(window, false)
                    val controller = WindowInsetsControllerCompat(window, view)
                    controller.isAppearanceLightStatusBars = !isDarkTheme
                    controller.isAppearanceLightNavigationBars = !isDarkTheme
                }
            }

            AgonAppTheme(themeMode = themeMode) {
                MainApp(browserViewModel = browserViewModel)
            }
        }
    }
}

@Composable
fun MainApp(browserViewModel: BrowserViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = Modifier.fillMaxSize()
    ) {
        composable("home") {
            HomeScreen(
                viewModel = browserViewModel,
                onNavigateBrowserView = {
                    navController.navigate("browserView")
                },
                onNavigateSearchScreen = {
                    navController.navigate("search")
                },
                onNavigateSettingsScreen = {
                    navController.navigate("settings")
                }
            )
        }
        composable("search") {
            SearchScreen(
                viewModel = browserViewModel,
                onNavigateBrowserView = {
                    navController.navigate("browserView") {
                        popUpTo("home") { inclusive = false }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("browserView") {
            BrowserViewScreen(
                viewModel = browserViewModel,
                onGoHome = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        composable("settings") {
            SettingsScreen(
                viewModel = browserViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
