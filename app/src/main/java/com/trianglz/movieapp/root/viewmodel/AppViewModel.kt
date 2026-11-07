package com.trianglz.movieapp.root.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trianglz.movieapp.domain.usecase.settings.ObserveSettingsUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetLanguageUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetThemeModeUseCase
import com.trianglz.movieapp.root.contract.AppUiAction
import com.trianglz.movieapp.root.contract.AppUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(
    private val observeSettings: ObserveSettingsUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setLanguage: SetLanguageUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        startObserveSettings()
    }

    fun onAction(action: AppUiAction) {
        viewModelScope.launch {
            when (action) {
                AppUiAction.ToggleTheme -> setThemeMode(uiState.value.themeMode.next())
                AppUiAction.ToggleLanguage -> setLanguage(uiState.value.language.other())
            }
        }
    }

    private fun startObserveSettings() {
        viewModelScope.launch {
            observeSettings().collect { settings ->
                _uiState.update {
                    it.copy(language = settings.language, themeMode = settings.themeMode, isLoading = false)
                }
            }
        }
    }
}
