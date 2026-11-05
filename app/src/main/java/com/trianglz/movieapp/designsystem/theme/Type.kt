package com.trianglz.movieapp.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.trianglz.movieapp.R

private fun variableFont(
    resId: Int,
    weight: FontWeight,
): Font = Font(resId, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))

private val PlusJakartaSans =
    FontFamily(
        listOf(
            FontWeight.Normal,
            FontWeight.Medium,
            FontWeight.SemiBold,
            FontWeight.Bold,
            FontWeight.ExtraBold,
        ).map { variableFont(R.font.plus_jakarta_sans, it) },
    )

private val Fraunces = FontFamily(variableFont(R.font.fraunces, FontWeight.SemiBold))

private val IbmPlexSansArabic =
    FontFamily(
        Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
        Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
        Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
        Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
    )

/** Styles that are not part of the Material 3 [Typography] slots. */
@Immutable
data class ExtendedTypography(
    val posterTitle: TextStyle,
    val carouselTitle: TextStyle,
)

private const val UI_LINE_HEIGHT = 1.25f
private const val BODY_LINE_HEIGHT_EN = 1.6f
private const val BODY_LINE_HEIGHT_AR = 1.8f

private fun textStyle(
    family: FontFamily,
    weight: FontWeight,
    sizeSp: Int,
    lineHeightFactor: Float = UI_LINE_HEIGHT,
    letterSpacing: TextUnit = TextUnit.Unspecified,
): TextStyle =
    TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = sizeSp.sp,
        lineHeight = (sizeSp * lineHeightFactor).sp,
        letterSpacing = letterSpacing,
    )

/** Negative letter spacing breaks Arabic letter joining, so Arabic always uses zero. */
internal fun movieTypography(isArabic: Boolean): Typography {
    val family = if (isArabic) IbmPlexSansArabic else PlusJakartaSans
    val extraBold = if (isArabic) FontWeight.Bold else FontWeight.ExtraBold
    val bodyFactor = if (isArabic) BODY_LINE_HEIGHT_AR else BODY_LINE_HEIGHT_EN
    return Typography(
        displaySmall = textStyle(family, extraBold, sizeSp = 30, letterSpacing = if (isArabic) 0.sp else (-0.5).sp),
        headlineSmall = textStyle(family, extraBold, sizeSp = 24),
        titleLarge = textStyle(family, FontWeight.Bold, sizeSp = 18),
        titleMedium = textStyle(family, FontWeight.Bold, sizeSp = 17),
        bodyLarge = textStyle(family, FontWeight.Medium, sizeSp = 16),
        bodyMedium = textStyle(family, FontWeight.Normal, sizeSp = 14, lineHeightFactor = bodyFactor),
        bodySmall = textStyle(family, FontWeight.Normal, sizeSp = 13),
        labelMedium = textStyle(family, FontWeight.Medium, sizeSp = 12),
        labelSmall = textStyle(family, FontWeight.Bold, sizeSp = 11),
    )
}

/** Fraunces has no Arabic glyphs, so poster titles use IBM Plex Sans Arabic Bold in Arabic. */
internal fun movieExtendedTypography(isArabic: Boolean): ExtendedTypography {
    val family = if (isArabic) IbmPlexSansArabic else Fraunces
    val weight = if (isArabic) FontWeight.Bold else FontWeight.SemiBold
    return ExtendedTypography(
        posterTitle = textStyle(family, weight, sizeSp = 15),
        carouselTitle = textStyle(family, weight, sizeSp = 24),
    )
}

internal val LocalExtendedTypography = staticCompositionLocalOf { movieExtendedTypography(isArabic = false) }
