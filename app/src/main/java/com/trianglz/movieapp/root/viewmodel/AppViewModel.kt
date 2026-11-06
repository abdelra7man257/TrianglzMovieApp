package com.trianglz.movieapp.root.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trianglz.movieapp.domain.model.AppSettings
import com.trianglz.movieapp.domain.usecase.settings.ObserveSettingsUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetLanguageUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetThemeModeUseCase
import com.trianglz.movieapp.root.contract.AppUiAction
import com.trianglz.movieapp.root.contract.AppUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val SUBSCRIPTION_TIMEOUT_MS = 5_000L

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
