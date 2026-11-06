package com.trianglz.movieapp.designsystem.component.movie

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.component.common.previewMovies
import com.trianglz.movieapp.designsystem.model.MovieUi
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews
import com.trianglz.movieapp.designsystem.theme.MovieShape
import com.trianglz.movieapp.designsystem.theme.MovieSize
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.designsystem.theme.toPosterPlaceholderColor

private const val SCRIM_ALPHA = 0.65f
private const val CROSSFADE_MS = 250

@Composable
fun FeaturedCarousel(
    items: List<MovieUi>,
    onClick: (movieId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { items.size }
    val spacing = MovieTheme.spacing
    Column(modifier = modifier) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = spacing.screenHorizontal),
            pageSpacing = spacing.carouselGap,
            pageSize = PageSize.Fixed(MovieSize.carouselCardWidth),
            key = { items[it].id },
        ) { page ->
            CarouselCard(
                movie = items[page],
                rank = page + 1,
                onClick = { onClick(items[page].id) },
            )
        }
        Spacer(Modifier.height(spacing.s12))
        PagerIndicator(
            pageCount = items.size,
            currentPage = pagerState.currentPage,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun CarouselCard(
    movie: MovieUi,
    rank: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MovieTheme.extended
    Box(
        modifier =
            modifier
                .size(MovieSize.carouselCardWidth, MovieSize.carouselCardHeight)
                .clip(MovieShape.xxl)
                .background(movie.placeholderColorIndex.toPosterPlaceholderColor())
                .clickable(onClick = onClick)
                .semantics(mergeDescendants = true) {},
    ) {
        if (movie.backdropUrl != null) {
            AsyncImage(
                modifier = Modifier.fillMaxSize(),
                model =
                    ImageRequest
                        .Builder(
                            LocalContext.current,
                        ).data(movie.backdropUrl)
                        .crossfade(CROSSFADE_MS)
                        .build(),
                contentScale = ContentScale.Crop,
                contentDescription = null,
            )
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = SCRIM_ALPHA)))),
        )
        Text(
            text = stringResource(R.string.trending_rank, "#$rank"),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onImage,
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(MovieShape.md)
                    .background(colors.overlayScrim)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
        )
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
        ) {
            Text(
                text = movie.title,
                style = MovieTheme.extendedTypography.carouselTitle,
                color = colors.onImage,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = movie.rateInfoText,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onImageSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun PagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(if (selected) 18.dp else 6.dp, label = "dotWidth")
            Box(
                Modifier
                    .size(width = width, height = 6.dp)
                    .clip(MovieShape.full)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary else MovieTheme.extended.carouselDotInactive,
                    ),
            )
        }
    }
}

@MoviePreviews
@Composable
private fun FeaturedCarouselPreview() =
    MoviePreview {
        FeaturedCarousel(previewMovies, onClick = {}, Modifier.padding(vertical = 16.dp))
    }
