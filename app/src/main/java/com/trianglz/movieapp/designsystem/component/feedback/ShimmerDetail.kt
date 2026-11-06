package com.trianglz.movieapp.designsystem.component.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.trianglz.movieapp.designsystem.modifier.rememberShimmerBrush
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews
import com.trianglz.movieapp.designsystem.theme.MovieShape
import com.trianglz.movieapp.designsystem.theme.MovieSize
import com.trianglz.movieapp.designsystem.theme.MovieTheme

private const val TITLE_WIDTH_FRACTION = 0.7f
private const val META_WIDTH_FRACTION = 0.4f
private const val BODY_LINES = 4
private const val LAST_LINE_FRACTION = 0.6f

@Composable
fun ShimmerDetail(modifier: Modifier = Modifier) {
    val brush = rememberShimmerBrush()
    val spacing = MovieTheme.spacing
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            Modifier
                .shimmerModifier(brush, MovieShape.xs)
                .fillMaxWidth()
                .height(MovieSize.detailBackdropHeight),
        ) {}
        Row(
            modifier =
                Modifier
                    .padding(horizontal = spacing.screenHorizontal)
                    .padding(top = spacing.s16),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                Modifier
                    .shimmerModifier(brush, MovieShape.lg)
                    .size(MovieSize.detailPosterWidth, MovieSize.detailPosterHeight),
            ) {}
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.s10),
                modifier = Modifier.padding(top = 24.dp),
            ) {
                Column(
                    Modifier
                        .shimmerModifier(brush, MovieShape.xs)
                        .fillMaxWidth(TITLE_WIDTH_FRACTION)
                        .height(24.dp),
                ) {}
                Column(
                    Modifier
                        .shimmerModifier(brush, MovieShape.xs)
                        .fillMaxWidth(META_WIDTH_FRACTION)
                        .height(14.dp),
                ) {}
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.s12),
            modifier = Modifier.padding(spacing.screenHorizontal),
        ) {
            Column(
                Modifier
                    .shimmerModifier(brush, MovieShape.xl)
                    .fillMaxWidth()
                    .height(56.dp),
            ) {}
            repeat(BODY_LINES) { index ->
                val width = if (index == BODY_LINES - 1) LAST_LINE_FRACTION else 1f
                Column(
                    Modifier
                        .shimmerModifier(brush, MovieShape.xs)
                        .fillMaxWidth(width)
                        .height(14.dp),
                ) {}
            }
            Spacer(Modifier.width(1.dp))
        }
    }
}

private fun Modifier.shimmerModifier(
    brush: Brush,
    shape: Shape,
): Modifier =
    this
        .clip(shape)
        .background(brush)

@MoviePreviews
@Composable
private fun ShimmerDetailPreview() = MoviePreview { ShimmerDetail() }
