package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.local.datasource.contracts.SettingsLocalDataSource
import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.model.AppSettings
import com.trianglz.movieapp.domain.model.ThemeMode
import com.trianglz.movieapp.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.runBlocking

internal class SettingsRepositoryImpl(
    private val local: SettingsLocalDataSource,
    scope: CoroutineScope,
) : SettingsRepository {
    override val settings: StateFlow<AppSettings> =
        local.observeSettings().stateIn(scope, SharingStarted.Eagerly, runBlocking { local.readSettings() })

    override suspend fun setThemeMode(mode: ThemeMode) = local.writeThemeMode(mode)

    override suspend fun setLanguage(language: AppLanguage) = local.writeLanguage(language)
}
