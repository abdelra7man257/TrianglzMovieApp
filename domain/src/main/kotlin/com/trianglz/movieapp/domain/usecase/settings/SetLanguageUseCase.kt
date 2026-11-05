package com.trianglz.movieapp.domain.usecase.settings

import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.repository.SettingsRepository

class SetLanguageUseCase(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(language: AppLanguage) = repository.setLanguage(language)
}
