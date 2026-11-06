package com.trianglz.movieapp.common.extensions

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.provider.Settings
import com.trianglz.movieapp.domain.model.ThemeMode

fun Context.withThemeMode(mode: ThemeMode): Context {
    val night =
        when (mode) {
            ThemeMode.System -> return this
            ThemeMode.Light -> Configuration.UI_MODE_NIGHT_NO
            ThemeMode.Dark -> Configuration.UI_MODE_NIGHT_YES
        }
    val config = Configuration(resources.configuration)
    config.uiMode = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or night
    return createConfigurationContext(config)
}

fun Context.applyApplicationNightMode(mode: ThemeMode) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val nightMode =
        when (mode) {
            ThemeMode.System -> UiModeManager.MODE_NIGHT_AUTO
            ThemeMode.Light -> UiModeManager.MODE_NIGHT_NO
            ThemeMode.Dark -> UiModeManager.MODE_NIGHT_YES
        }
    getSystemService(UiModeManager::class.java).setApplicationNightMode(nightMode)
}

fun Context.areAnimationsEnabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
