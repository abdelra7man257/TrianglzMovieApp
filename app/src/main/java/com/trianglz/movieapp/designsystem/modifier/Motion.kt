package com.trianglz.movieapp.designsystem.modifier

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import com.trianglz.movieapp.designsystem.theme.MovieTheme

private const val PRESSED_SCALE = 0.97f
private const val SHIMMER_DURATION_MS = 1200
private const val SHIMMER_TRAVEL = 1000f

/** False when the user turned animations off in the system settings (reduced motion). */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
}

@Composable
fun rememberShimmerBrush(): Brush {
    val colors = MovieTheme.extended
    val animate = rememberAnimationsEnabled()
    val offset =
        if (animate) {
            val transition = rememberInfiniteTransition(label = "shimmer")
            val value by transition.animateFloat(
                initialValue = -SHIMMER_TRAVEL,
                targetValue = SHIMMER_TRAVEL,
                animationSpec =
                    infiniteRepeatable(
                        tween(SHIMMER_DURATION_MS, easing = LinearEasing),
                        RepeatMode.Restart,
                    ),
                label = "shimmerOffset",
            )
            value
        } else {
            0f
        }
    return Brush.linearGradient(
        colors = listOf(colors.skeleton, colors.skeletonHighlight, colors.skeleton),
        start =
            androidx.compose.ui.geometry
                .Offset(offset, 0f),
        end =
            androidx.compose.ui.geometry
                .Offset(offset + SHIMMER_TRAVEL, SHIMMER_TRAVEL),
    )
}
