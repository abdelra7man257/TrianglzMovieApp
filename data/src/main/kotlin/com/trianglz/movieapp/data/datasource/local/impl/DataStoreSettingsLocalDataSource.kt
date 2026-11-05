package com.trianglz.movieapp.data.datasource.local.impl

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.trianglz.movieapp.data.datasource.local.contracts.SettingsLocalDataSource
import com.trianglz.movieapp.domain.settings.AppLanguage
import com.trianglz.movieapp.domain.settings.AppSettings
import com.trianglz.movieapp.domain.settings.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Locale

private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
private val LANGUAGE_KEY = stringPreferencesKey("language")

internal class DataStoreSettingsLocalDataSource(
    private val dataStore: DataStore<Preferences>,
) : SettingsLocalDataSource {
    override fun observeSettings(): Flow<AppSettings> = dataStore.data.map { it.toSettings() }

    override suspend fun readSettings(): AppSettings = observeSettings().first()

    override suspend fun writeThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE_KEY] = mode.name }
    }

    override suspend fun writeLanguage(language: AppLanguage) {
        dataStore.edit { it[LANGUAGE_KEY] = language.tag }
    }

    private fun Preferences.toSettings() =
        AppSettings(
            themeMode =
                this[THEME_MODE_KEY]?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
                    ?: ThemeMode.System,
            language = AppLanguage.fromTag(this[LANGUAGE_KEY] ?: Locale.getDefault().language),
        )
}
