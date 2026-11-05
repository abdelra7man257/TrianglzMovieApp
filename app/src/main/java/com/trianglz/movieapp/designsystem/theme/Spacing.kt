package com.trianglz.movieapp.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Spacing(
    val s4: Dp = 4.dp,
    val s6: Dp = 6.dp,
    val s8: Dp = 8.dp,
    val s10: Dp = 10.dp,
    val s12: Dp = 12.dp,
    val s14: Dp = 14.dp,
    val s16: Dp = 16.dp,
    val s18: Dp = 18.dp,
    val s20: Dp = 20.dp,
    val s24: Dp = 24.dp,
    val screenHorizontal: Dp = 16.dp,
    val sectionGap: Dp = 16.dp,
    val gridHorizontalGap: Dp = 10.dp,
    val gridVerticalGap: Dp = 18.dp,
    val carouselGap: Dp = 12.dp,
)

internal val LocalSpacing = staticCompositionLocalOf { Spacing() }

object MovieSize {
    val minTouchTarget = 48.dp
    val floatingControlsClearance = 72.dp
    val iconButton = 44.dp
    val searchBarHeight = 52.dp
    val clearButton = 36.dp
    const val gridColumns = 3
    val carouselCardWidth = 280.dp
    val carouselCardHeight = 184.dp
    val resultThumbWidth = 60.dp
    val resultThumbHeight = 90.dp
    val detailBackdropHeight = 250.dp
    val detailPosterWidth = 112.dp
    val detailPosterHeight = 168.dp
    val detailPosterOverlap = 84.dp
    val detailPosterBorder = 3.dp
}
