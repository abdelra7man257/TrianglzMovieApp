package com.trianglz.movieapp.designsystem.modifier

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import com.trianglz.movieapp.designsystem.theme.MovieTheme

private const val SHIMMER_DURATION_MS = 1200
private const val SHIMMER_TRAVEL = 1000f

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
            Offset(offset, 0f),
        end =
            Offset(offset + SHIMMER_TRAVEL, SHIMMER_TRAVEL),
    )
}

fun Modifier.shimmer(
    brush: Brush,
    shape: Shape,
): Modifier = clip(shape).background(brush)
