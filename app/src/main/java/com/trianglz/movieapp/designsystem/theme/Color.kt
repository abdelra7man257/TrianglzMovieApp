package com.trianglz.movieapp.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val Amber = Color(0xFFF5C451)
private val OnAmber = Color(0xFF1A1300)

internal val DarkColors =
    darkColorScheme(
        primary = Amber,
        onPrimary = OnAmber,
        background = Color(0xFF0F1115),
        onBackground = Color(0xFFF2F3F5),
        surface = Color(0xFF0F1115),
        onSurface = Color(0xFFF2F3F5),
        onSurfaceVariant = Color(0xFFA3A8B5),
        surfaceContainer = Color(0xFF1C1F27),
        surfaceContainerHigh = Color(0xFF23272F),
        outlineVariant = Color(0xFF2A2E39),
        outline = Color(0xFF5A5F6B),
        error = Color(0xFFFF8A65),
        inverseSurface = Color(0xFFF2F3F5),
        inverseOnSurface = Color(0xFF15171D),
        inversePrimary = Color(0xFF7A5A00),
    )

internal val LightColors =
    lightColorScheme(
        primary = Amber,
        onPrimary = OnAmber,
        background = Color(0xFFF7F7F9),
        onBackground = Color(0xFF15171D),
        surface = Color(0xFFF7F7F9),
        onSurface = Color(0xFF15171D),
        onSurfaceVariant = Color(0xFF5B606C),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFECEDF1),
        outlineVariant = Color(0xFFDCDEE4),
        outline = Color(0xFF8A8F9B),
        error = Color(0xFFC2410C),
        inverseSurface = Color(0xFF2A2D35),
        inverseOnSurface = Color(0xFFFFFFFF),
        inversePrimary = Amber,
    )

@Immutable
data class ExtendedColors(
    val accentText: Color,
    val bodyText: Color,
    val posterScrim: Color,
    val overlayScrim: Color,
    val skeleton: Color,
    val skeletonHighlight: Color,
    val carouselDotInactive: Color,
    val success: Color,
    val warning: Color,
    val errorOnInverse: Color,
    val onImage: Color,
    val onImageSecondary: Color,
)

internal val DarkExtended =
    ExtendedColors(
        accentText = Color(0xFFF5C451),
        bodyText = Color(0xFFC9CDD6),
        posterScrim = Color(0xB80A0B0E),
        overlayScrim = Color(0x990A0B0E),
        skeleton = Color(0xFF22262F),
        skeletonHighlight = Color(0xFF1D2028),
        carouselDotInactive = Color(0xFF3A3F4B),
        success = Color(0xFF1E7A46),
        warning = Color(0xFF9A5B00),
        errorOnInverse = Color(0xFFC2410C),
        onImage = Color(0xFFFFFFFF),
        onImageSecondary = Color(0xFFE4E6EB),
    )

internal val LightExtended =
    ExtendedColors(
        accentText = Color(0xFF8A6200),
        bodyText = Color(0xFF3A3F4B),
        posterScrim = Color(0xB80A0B0E),
        overlayScrim = Color(0x990A0B0E),
        skeleton = Color(0xFFE4E6EB),
        skeletonHighlight = Color(0xFFEEF0F3),
        carouselDotInactive = Color(0xFFC9CCD3),
        success = Color(0xFF7CD49B),
        warning = Color(0xFFFFC857),
        errorOnInverse = Color(0xFFFF8A65),
        onImage = Color(0xFFFFFFFF),
        onImageSecondary = Color(0xFFE4E6EB),
    )

internal val LocalExtendedColors = staticCompositionLocalOf { DarkExtended }

private val PosterPlaceholderColors =
    listOf(
        Color(0xFF2F4F5D),
        Color(0xFF3B4A6B),
        Color(0xFF6B3B3B),
        Color(0xFF2F5D50),
        Color(0xFF6B5A2F),
        Color(0xFF4A3B6B),
    )

fun posterPlaceholderColor(movieId: Int): Color =
    PosterPlaceholderColors[Math.floorMod(movieId, PosterPlaceholderColors.size)]
