package com.trianglz.movieapp.common.extensions

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.provider.Settings
import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.model.ThemeMode
import java.util.Locale

fun Context.applyApplicationNightMode(mode: ThemeMode) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val nightMode =
        when (mode) {
            ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
            ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
            ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
        }
    getSystemService(UiModeManager::class.java).setApplicationNightMode(nightMode)
}

fun Context.applyApplicationLocale(language: AppLanguage) {
    val locale = Locale.forLanguageTag(language.tag)
    Locale.setDefault(locale)
    val configuration =
        Configuration(resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    @Suppress("DEPRECATION")
    resources.updateConfiguration(configuration, resources.displayMetrics)
}

fun Context.areAnimationsEnabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
