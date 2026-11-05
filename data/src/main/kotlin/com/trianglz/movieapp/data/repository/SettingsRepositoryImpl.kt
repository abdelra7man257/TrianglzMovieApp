package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.datasource.local.contracts.SettingsLocalDataSource
import com.trianglz.movieapp.domain.settings.AppLanguage
import com.trianglz.movieapp.domain.settings.AppSettings
import com.trianglz.movieapp.domain.settings.SettingsRepository
import com.trianglz.movieapp.domain.settings.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.runBlocking

internal class SettingsRepositoryImpl(
    private val local: SettingsLocalDataSource,
    scope: CoroutineScope,
) : SettingsRepository {
    // One small blocking read so the first frame already uses the saved theme and language.
    override val settings: StateFlow<AppSettings> =
        local.observeSettings().stateIn(scope, SharingStarted.Eagerly, runBlocking { local.readSettings() })

    override suspend fun setThemeMode(mode: ThemeMode) = local.writeThemeMode(mode)

    override suspend fun setLanguage(language: AppLanguage) = local.writeLanguage(language)
}
