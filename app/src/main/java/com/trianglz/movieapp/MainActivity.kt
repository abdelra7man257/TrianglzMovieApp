package com.trianglz.movieapp

import android.content.Context
import android.os.Bundle
import android.view.animation.AccelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.trianglz.movieapp.common.extensions.applyApplicationNightMode
import com.trianglz.movieapp.common.extensions.withThemeMode
import com.trianglz.movieapp.domain.usecase.settings.ObserveSettingsUseCase
import com.trianglz.movieapp.root.ui.AppRoot
import com.trianglz.movieapp.root.viewmodel.AppViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.context.GlobalContext

private const val SPLASH_EXIT_MS = 200L
private const val SPLASH_EXIT_SCALE = 1.1f

class MainActivity : ComponentActivity() {
    private val appViewModel: AppViewModel by viewModel()

    override fun attachBaseContext(newBase: Context) {
        val settings = GlobalContext.get().get<ObserveSettingsUseCase>()().value
        super.attachBaseContext(newBase.withThemeMode(settings.themeMode))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setOnExitAnimationListener { provider ->
            provider.view
                .animate()
                .alpha(0f)
                .scaleX(SPLASH_EXIT_SCALE)
                .scaleY(SPLASH_EXIT_SCALE)
                .setDuration(SPLASH_EXIT_MS)
                .setInterpolator(AccelerateInterpolator())
                .withEndAction(provider::remove)
                .start()
        }
        lifecycleScope.launch {
            appViewModel.uiState
                .map { it.themeMode }
                .distinctUntilChanged()
                .collect { applicationContext.applyApplicationNightMode(it) }
        }
        enableEdgeToEdge()
        setContent { AppRoot() }
    }
}
