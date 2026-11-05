package com.trianglz.movieapp.domain.settings.usecase

import com.trianglz.movieapp.domain.settings.AppLanguage
import com.trianglz.movieapp.domain.settings.SettingsRepository

class SetLanguageUseCase(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(language: AppLanguage) = repository.setLanguage(language)
}
