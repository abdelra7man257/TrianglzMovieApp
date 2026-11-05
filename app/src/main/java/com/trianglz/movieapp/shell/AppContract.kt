package com.trianglz.movieapp.shell

import androidx.compose.runtime.Stable
import com.trianglz.movieapp.domain.settings.AppLanguage
import com.trianglz.movieapp.domain.settings.ThemeMode

@Stable
data class AppUiState(
    val themeMode: ThemeMode,
    val language: AppLanguage,
)

sealed interface AppUiAction {
    data object ToggleTheme : AppUiAction

    data object ToggleLanguage : AppUiAction
}
