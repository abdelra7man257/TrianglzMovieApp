package com.trianglz.movieapp.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trianglz.movieapp.domain.settings.AppSettings
import com.trianglz.movieapp.domain.settings.usecase.ObserveSettingsUseCase
import com.trianglz.movieapp.domain.settings.usecase.SetLanguageUseCase
import com.trianglz.movieapp.domain.settings.usecase.SetThemeModeUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val SUBSCRIPTION_TIMEOUT_MS = 5_000L

/**
 * Activity-scoped. A button only writes the new setting; the saved value comes back through
 * [uiState] and the UI re-themes and re-localizes from it.
 */
class AppViewModel(
    observeSettings: ObserveSettingsUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setLanguage: SetLanguageUseCase,
) : ViewModel() {
    val uiState: StateFlow<AppUiState> =
        observeSettings()
            .map { it.toUiState() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MS),
                initialValue = observeSettings().value.toUiState(),
            )

    fun onAction(action: AppUiAction) {
        viewModelScope.launch {
            when (action) {
                AppUiAction.ToggleTheme -> setThemeMode(uiState.value.themeMode.next())
                AppUiAction.ToggleLanguage -> setLanguage(uiState.value.language.other())
            }
        }
    }

    private fun AppSettings.toUiState() = AppUiState(themeMode = themeMode, language = language)
}
