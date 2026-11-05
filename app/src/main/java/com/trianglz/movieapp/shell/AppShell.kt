package com.trianglz.movieapp.shell

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.settings.ThemeMode
import com.trianglz.movieapp.navigation.AppNavHost
import org.koin.compose.viewmodel.koinViewModel
import java.util.Locale

private val LightScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DarkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

/**
 * Root of the UI. Theme and language come from the saved settings, so they change for every screen
 * without recreating the activity.
 */
@Composable
fun AppShell(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val darkTheme =
        when (state.themeMode) {
            ThemeMode.System -> isSystemInDarkTheme()
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
        }
    SystemBarsEffect(darkTheme)
    ProvideLocale(Locale.forLanguageTag(state.language.tag)) {
        MovieTheme(darkTheme = darkTheme) {
            Box(modifier = modifier.fillMaxSize()) {
                AppNavHost()
                AppControls(
                    state = state,
                    onAction = viewModel::onAction,
                    modifier = Modifier.align(Alignment.TopEnd),
                )
            }
        }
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
