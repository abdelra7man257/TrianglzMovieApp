package com.trianglz.movieapp.domain.settings.usecase

import com.trianglz.movieapp.domain.settings.SettingsRepository
import com.trianglz.movieapp.domain.settings.ThemeMode

class SetThemeModeUseCase(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}
