package com.trianglz.movieapp.domain.usecase.settings

import com.trianglz.movieapp.domain.model.ThemeMode
import com.trianglz.movieapp.domain.repository.SettingsRepository

class SetThemeModeUseCase(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}
