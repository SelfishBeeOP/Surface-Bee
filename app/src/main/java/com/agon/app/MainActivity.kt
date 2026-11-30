package com.agon.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.agon.app.ui.screens.BrowserViewScreen
import com.agon.app.ui.screens.HomeScreen
import com.agon.app.ui.screens.SettingsScreen
import com.agon.app.ui.theme.AgonAppTheme
import com.agon.app.viewmodel.BrowserViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val browserViewModel: BrowserViewModel = viewModel()
            val themeMode by browserViewModel.themeMode.collectAsState()

            val view = LocalView.current
            val window = (view.context as? Activity)?.window

            // আপনার ThemeMode enum অনুযায়ী ডার্ক মোড চেক করুন (যেমন: themeMode.name.contains("DARK", ignoreCase = true))
            val isDarkTheme = themeMode.toString().contains("DARK", ignoreCase = true)

            if (window != null && !view.isInEditMode) {
                LaunchedEffect(isDarkTheme) {
                    WindowCompat.setDecorFitsSystemWindows(window, false)
                    val controller = WindowInsetsControllerCompat(window, view)
                    // ডার্ক মোডে isAppearanceLightStatusBars = false হলে স্ট্যাটাস বারের লেখা/আইকন হালকা/সাদা দেখাবে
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
                onNavigateSettingsScreen = {
                    navController.navigate("settings")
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
