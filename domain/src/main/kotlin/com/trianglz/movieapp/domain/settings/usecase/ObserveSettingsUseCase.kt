package com.trianglz.movieapp.domain.settings.usecase

import com.trianglz.movieapp.domain.settings.AppSettings
import com.trianglz.movieapp.domain.settings.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveSettingsUseCase(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): StateFlow<AppSettings> = repository.settings
}
