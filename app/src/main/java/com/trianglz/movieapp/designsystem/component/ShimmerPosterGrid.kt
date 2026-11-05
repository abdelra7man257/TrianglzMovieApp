package com.trianglz.movieapp.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

private const val SKELETON_ROWS = 3
private const val RESULT_ROWS = 5
private const val RATING_WIDTH_FRACTION = 0.2f
private const val POSTER_ASPECT_RATIO = 2f / 3f
private const val TITLE_WIDTH_FRACTION = 0.8f
private const val YEAR_WIDTH_FRACTION = 0.4f

/** Only for the first load when nothing is cached. */
@Composable
fun ShimmerPosterGrid(
    modifier: Modifier = Modifier,
    rows: Int = SKELETON_ROWS,
) {
    val brush = rememberShimmerBrush()
    val spacing = MovieTheme.spacing
    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.gridVerticalGap),
        modifier = modifier.fillMaxWidth(),
    ) {
        repeat(rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.gridHorizontalGap)) {
                repeat(MovieSize.gridColumns) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(spacing.s8),
                    ) {
                        MoviePosterShimmerBox(
                            brush,
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(POSTER_ASPECT_RATIO),
                            MovieShape.poster,
                        )
                        MoviePosterShimmerBox(
                            brush,
                            Modifier
                                .fillMaxWidth(TITLE_WIDTH_FRACTION)
                                .height(12.dp),
                            MovieShape.xs,
                        )
                        MoviePosterShimmerBox(
                            brush,
                            Modifier
                                .fillMaxWidth(YEAR_WIDTH_FRACTION)
                                .height(10.dp),
                            MovieShape.xs,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoviePosterShimmerBox(
    brush: Brush,
    modifier: Modifier,
    shape: Shape,
) = Box(
    modifier
        .clip(shape)
        .background(brush),
)

/** Skeleton for the first trending card, drawn at the same size and inset as the real carousel. */
@Composable
fun ShimmerCarouselCard(modifier: Modifier = Modifier) {
    val brush = rememberShimmerBrush()
    MoviePosterShimmerBox(
        brush,
        modifier
            .padding(
                horizontal = MovieTheme.spacing.screenHorizontal,
            ).size(MovieSize.carouselCardWidth, MovieSize.carouselCardHeight),
        MovieShape.xxl,
    )
}

/** Skeleton for the search results list. */
@Composable
fun ShimmerResultRows(
    modifier: Modifier = Modifier,
    count: Int = RESULT_ROWS,
) {
    val brush = rememberShimmerBrush()
    Column(verticalArrangement = Arrangement.spacedBy(MovieTheme.spacing.s12), modifier = modifier.fillMaxWidth()) {
        repeat(count) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MovieTheme.spacing.s14),
                modifier = Modifier.padding(vertical = 8.dp),
            ) {
                MoviePosterShimmerBox(
                    brush,
                    Modifier.size(MovieSize.resultThumbWidth, MovieSize.resultThumbHeight),
                    MovieShape.md,
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(MovieTheme.spacing.s8),
                    modifier = Modifier.weight(1f),
                ) {
                    MoviePosterShimmerBox(
                        brush,
                        Modifier
                            .fillMaxWidth(TITLE_WIDTH_FRACTION)
                            .height(14.dp),
                        MovieShape.xs,
                    )
                    MoviePosterShimmerBox(
                        brush,
                        Modifier
                            .fillMaxWidth(YEAR_WIDTH_FRACTION)
                            .height(10.dp),
                        MovieShape.xs,
                    )
                    MoviePosterShimmerBox(
                        brush,
                        Modifier
                            .fillMaxWidth(RATING_WIDTH_FRACTION)
                            .height(10.dp),
                        MovieShape.xs,
                    )
                }
            }
        }
    }
}

@MoviePreviews
@Composable
private fun ShimmerPosterGridPreview() = MoviePreview { ShimmerPosterGrid(Modifier.padding(16.dp)) }
