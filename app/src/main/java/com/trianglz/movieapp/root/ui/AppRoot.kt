package com.trianglz.movieapp.root.ui

import android.content.Intent
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.util.Consumer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.trianglz.movieapp.common.permission.AppPermissions
import com.trianglz.movieapp.common.snackbar.CollectSnackbarMessages
import com.trianglz.movieapp.designsystem.component.feedback.MovieSnackbarHost
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.model.ThemeMode
import com.trianglz.movieapp.navigation.AppNavHost
import com.trianglz.movieapp.navigation.route.SearchRoute
import com.trianglz.movieapp.root.contract.AppUiAction
import com.trianglz.movieapp.root.viewmodel.AppViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import java.util.Locale

private val LightScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DarkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

@Composable
fun AppRoot(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val isSearchScreen = backStackEntry?.destination?.hasRoute<SearchRoute>() == true
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var arePermissionsGranted by remember { mutableStateOf(AppPermissions.missingRequired(context).isEmpty()) }
    val darkTheme =
        when (state.themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    SystemBarsEffect(darkTheme)
    if (arePermissionsGranted) DeepLinkEffect(navController)
    ProvideLocale(Locale.forLanguageTag(state.language.tag)) {
        MovieTheme(darkTheme = darkTheme) {
            Scaffold(
                modifier =
                    modifier
                        .fillMaxSize()
                        .imePadding(),
                topBar = {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .statusBarsPadding(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        AnimatedVisibility(
                            visible = !isSearchScreen,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            AppControls(
                                themeMode = state.themeMode,
                                onLanguageToggleClick = { viewModel.onAction(AppUiAction.ToggleLanguage) },
                                onThemeToggleClick = { viewModel.onAction(AppUiAction.ToggleTheme) },
                            )
                        }
                    }
                },
                snackbarHost = { MovieSnackbarHost(snackbarHostState) },
            ) {
                CollectSnackbarMessages(controller = koinInject(), snackbarHostState = snackbarHostState)
                if (arePermissionsGranted) AppNavHost(navController)
                RequestAppPermissions(onGranted = { arePermissionsGranted = true })
            }
        }
    }
}

@Composable
private fun DeepLinkEffect(navController: NavHostController) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    DisposableEffect(activity, navController) {
        val listener = Consumer<Intent> { navController.handleDeepLink(it) }
        activity.addOnNewIntentListener(listener)
        onDispose { activity.removeOnNewIntentListener(listener) }
    }
}

@Composable
private fun SystemBarsEffect(darkTheme: Boolean) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    DisposableEffect(activity, darkTheme) {
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            navigationBarStyle = SystemBarStyle.auto(LightScrim, DarkScrim) { darkTheme },
        )
        onDispose {}
    }
}
