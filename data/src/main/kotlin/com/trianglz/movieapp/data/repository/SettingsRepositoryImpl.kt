package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.local.datasource.contracts.SettingsLocalDataSource
import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.model.AppSettings
import com.trianglz.movieapp.domain.model.ThemeMode
import com.trianglz.movieapp.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

internal class SettingsRepositoryImpl(
    private val local: SettingsLocalDataSource,
) : SettingsRepository {
    override val settings: Flow<AppSettings> = local.observeSettings()

    override suspend fun setThemeMode(mode: ThemeMode) = local.writeThemeMode(mode)

    override suspend fun setLanguage(language: AppLanguage) = local.writeLanguage(language)
}
