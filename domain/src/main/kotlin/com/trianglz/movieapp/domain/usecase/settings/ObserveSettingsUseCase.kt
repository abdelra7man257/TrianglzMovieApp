package com.trianglz.movieapp.domain.usecase.settings

import com.trianglz.movieapp.domain.model.AppSettings
import com.trianglz.movieapp.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveSettingsUseCase(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): StateFlow<AppSettings> = repository.settings
}
