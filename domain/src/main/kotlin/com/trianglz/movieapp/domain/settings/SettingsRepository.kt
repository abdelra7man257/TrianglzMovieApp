package com.trianglz.movieapp.domain.settings

import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    /** Backed by the persisted settings, so every write is emitted here. */
    val settings: StateFlow<AppSettings>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setLanguage(language: AppLanguage)
}
