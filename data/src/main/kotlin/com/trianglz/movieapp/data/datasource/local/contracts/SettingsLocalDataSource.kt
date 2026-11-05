package com.trianglz.movieapp.data.datasource.local.contracts

import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.model.AppSettings
import com.trianglz.movieapp.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

internal interface SettingsLocalDataSource {
    fun observeSettings(): Flow<AppSettings>

    suspend fun readSettings(): AppSettings

    suspend fun writeThemeMode(mode: ThemeMode)

    suspend fun writeLanguage(language: AppLanguage)
}
