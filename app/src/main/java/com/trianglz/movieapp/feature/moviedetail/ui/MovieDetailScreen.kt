package com.trianglz.movieapp.feature.moviedetail.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.component.common.BackIconButton
import com.trianglz.movieapp.designsystem.component.detail.DetailHeader
import com.trianglz.movieapp.designsystem.component.detail.GenreChips
import com.trianglz.movieapp.designsystem.component.detail.InfoGrid
import com.trianglz.movieapp.designsystem.component.detail.RatingCard
import com.trianglz.movieapp.designsystem.component.feedback.FullScreenError
import com.trianglz.movieapp.designsystem.component.feedback.ShimmerDetail
import com.trianglz.movieapp.designsystem.theme.MovieSize
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiAction

private const val OVERVIEW_LINE_HEIGHT = 1.6f
private val TOP_BAR_FADE_LEAD = 110.dp
private val TOP_BAR_FADE_RANGE = 60.dp
private val TOP_BAR_CONTROLS_INSET = 112.dp

@Composable
fun MovieDetailScreen(
    detail: MovieDetail?,
    isRefreshing: Boolean,
    @StringRes errorMessageRes: Int?,
    onAction: (MovieDetailUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                detail != null -> {
                    DetailContent(
                        detail = detail,
                        isRefreshing = isRefreshing,
                        onBackClick = { onAction(MovieDetailUiAction.BackClicked) },
                    )
                }

                errorMessageRes != null -> {
                    FullScreenError(
                        message = stringResource(errorMessageRes),
                        onRetry = { onAction(MovieDetailUiAction.Retry) },
                    )
                    BackButton(onBackClick = { onAction(MovieDetailUiAction.BackClicked) })
                }

                else -> {
                    ShimmerDetail()
                    BackButton(onBackClick = { onAction(MovieDetailUiAction.BackClicked) })
                }
            }
        }
    }
}

@Composable
private fun BackButton(onBackClick: () -> Unit) {
    BackIconButton(
        onClick = onBackClick,
        modifier =
            Modifier
                .statusBarsPadding()
                .padding(MovieTheme.spacing.s12),
    )
}

@Composable
private fun DetailContent(
    detail: MovieDetail,
    isRefreshing: Boolean,
    onBackClick: () -> Unit,
) {
    val display = rememberMovieDetailDisplay(detail)
    val listState = rememberLazyListState()
    val spacing = MovieTheme.spacing
    val density = LocalDensity.current
    val fadeStartPx = with(density) { (MovieSize.detailBackdropHeight - TOP_BAR_FADE_LEAD).toPx() }
    val fadeRangePx = with(density) { TOP_BAR_FADE_RANGE.toPx() }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = spacing.s24),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "header") {
                DetailHeader(
                    movieId = detail.id,
                    title = display.title,
                    posterUrl = display.posterUrl,
                    backdropUrl = display.backdropUrl,
                    metaText = display.metaText,
                    onBack = onBackClick,
                    certification = display.certification,
                    scrollOffsetPx = { listState.headerScrollOffset() },
                )
            }
            item(key = "rating") {
                RatingCard(
                    rating = display.rating,
                    votesText = display.votesText,
                    modifier = Modifier.padding(horizontal = spacing.screenHorizontal).padding(top = spacing.s16),
                )
            }
            display.tagline?.let { tagline ->
                item(key = "tagline") {
                    Text(
                        text = tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = spacing.screenHorizontal).padding(top = spacing.s16),
                    )
                }
            }
            if (display.genres.isNotEmpty()) {
                item(key = "genres") {
                    GenreChips(
                        genres = display.genres,
                        modifier = Modifier.padding(horizontal = spacing.screenHorizontal).padding(top = spacing.s16),
                    )
                }
            }
            item(key = "overview") {
                Overview(display.overview, Modifier.padding(horizontal = spacing.screenHorizontal))
            }
            if (display.infoItems.isNotEmpty()) {
                item(key = "info") {
                    InfoGrid(
                        items = display.infoItems,
                        modifier = Modifier.padding(horizontal = spacing.screenHorizontal).padding(top = spacing.s24),
                    )
                }
            }
        }
        val topBarAlpha by remember {
            derivedStateOf { listState.topBarAlpha(fadeStartPx, fadeRangePx) }
        }
        if (topBarAlpha > 0f) {
            DetailTopBar(
                title = display.title,
                onBackClick = onBackClick,
                modifier = Modifier.graphicsLayer { alpha = topBarAlpha },
            )
        }
        if (isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().statusBarsPadding(),
                color = MovieTheme.extended.accentText,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

@Composable
private fun DetailTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(MovieTheme.spacing.s12),
    ) {
        BackIconButton(onClick = onBackClick)
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = MovieTheme.spacing.s12, end = TOP_BAR_CONTROLS_INSET),
        )
    }
}

@Composable
private fun Overview(
    overview: String,
    modifier: Modifier = Modifier,
) {
    val bodyStyle = MaterialTheme.typography.bodyMedium
    Column(modifier = modifier.padding(top = MovieTheme.spacing.s24)) {
        Text(
            text = stringResource(R.string.detail_overview),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = overview,
            style = bodyStyle.copy(lineHeight = bodyStyle.fontSize * OVERVIEW_LINE_HEIGHT),
            color = MovieTheme.extended.bodyText,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

private fun LazyListState.topBarAlpha(
    startPx: Float,
    rangePx: Float,
): Float =
    when {
        firstVisibleItemIndex > 0 -> 1f
        else -> ((firstVisibleItemScrollOffset - startPx) / rangePx).coerceIn(0f, 1f)
    }

private fun LazyListState.headerScrollOffset(): Float =
    if (firstVisibleItemIndex == 0) firstVisibleItemScrollOffset.toFloat() else 0f
