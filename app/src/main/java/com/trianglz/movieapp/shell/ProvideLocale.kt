package com.trianglz.movieapp.shell

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.text.TextUtils
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.text.layoutDirection
import java.util.Locale

/** Makes resources, configuration and layout direction follow [locale] for everything below it. */
@Composable
fun ProvideLocale(
    locale: Locale,
    content: @Composable () -> Unit,
) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val localized =
        remember(baseContext, baseConfiguration, locale) {
            LocalizedContext(baseContext, baseConfiguration, locale)
        }
    val layoutDirection =
        if (locale.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        }
    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides localized.configuration,
        LocalResources provides localized.resources,
        LocalLayoutDirection provides layoutDirection,
        content = content,
    )
}

/** A [ContextWrapper] keeps the Activity reachable, unlike a plain configuration context. */
private class LocalizedContext(
    base: Context,
    baseConfiguration: Configuration,
    locale: Locale,
) : ContextWrapper(base) {
    val configuration =
        Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    private val localizedResources: Resources = base.createConfigurationContext(configuration).resources

    override fun getResources(): Resources = localizedResources
}
