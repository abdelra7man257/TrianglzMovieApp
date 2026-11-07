package com.trianglz.movieapp.root.contract

import androidx.compose.runtime.Stable
import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.model.ThemeMode

@Stable
data class AppUiState(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val language: AppLanguage = AppLanguage.ARABIC,
    val isLoading: Boolean = true,
)

sealed interface AppUiAction {
    data object ToggleTheme : AppUiAction

    data object ToggleLanguage : AppUiAction
}
