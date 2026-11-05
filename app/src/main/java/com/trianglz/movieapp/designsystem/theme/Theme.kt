package com.trianglz.movieapp.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration

private const val ARABIC = "ar"

/** Dynamic color is off on purpose: the brand palette is always used. */
@Composable
fun MovieTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val isArabic = LocalConfiguration.current.locales[0].language == ARABIC
    val typography = remember(isArabic) { movieTypography(isArabic) }
    val extendedTypography = remember(isArabic) { movieExtendedTypography(isArabic) }
    CompositionLocalProvider(
        LocalExtendedColors provides if (darkTheme) DarkExtended else LightExtended,
        LocalExtendedTypography provides extendedTypography,
        LocalSpacing provides Spacing(),
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = typography,
            shapes = MovieMaterialShapes,
            content = content,
        )
    }
}

object MovieTheme {
    val extended: ExtendedColors
        @Composable get() = LocalExtendedColors.current

    val extendedTypography: ExtendedTypography
        @Composable get() = LocalExtendedTypography.current

    val spacing: Spacing
        @Composable get() = LocalSpacing.current
}
