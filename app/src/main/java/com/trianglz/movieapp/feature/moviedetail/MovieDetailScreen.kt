package com.trianglz.movieapp.feature.moviedetail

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
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.trianglz.movieapp.designsystem.component.common.HeaderIconButton
import com.trianglz.movieapp.designsystem.component.detail.DetailHeader
import com.trianglz.movieapp.designsystem.component.detail.GenreChips
import com.trianglz.movieapp.designsystem.component.detail.InfoGrid
import com.trianglz.movieapp.designsystem.component.detail.RatingCard
import com.trianglz.movieapp.designsystem.component.feedback.FullScreenError
import com.trianglz.movieapp.designsystem.component.feedback.MovieSnackbar
import com.trianglz.movieapp.designsystem.component.feedback.ShimmerDetail
import com.trianglz.movieapp.designsystem.theme.MovieSize
import com.trianglz.movieapp.designsystem.theme.MovieTheme

private const val OVERVIEW_LINE_HEIGHT = 1.6f
private val TOP_BAR_FADE_LEAD = 110.dp
private val TOP_BAR_FADE_RANGE = 60.dp
private val TOP_BAR_CONTROLS_INSET = 112.dp

@Composable
fun MovieDetailScreen(
    state: MovieDetailUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (MovieDetailUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(snackbarHostState, modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars)) {
                MovieSnackbar(it)
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when (state) {
                MovieDetailUiState.Loading -> {
                    ShimmerDetail()
                    BackButton(onBack = { onAction(MovieDetailUiAction.BackClicked) })
                }

                is MovieDetailUiState.Error -> {
                    FullScreenError(message = stringResource(state.messageRes), onRetry = {
                        onAction(MovieDetailUiAction.Retry)
                    })
                    BackButton(onBack = { onAction(MovieDetailUiAction.BackClicked) })
                }

                is MovieDetailUiState.Content -> {
                    DetailContent(state, onBack = { onAction(MovieDetailUiAction.BackClicked) })
                }
            }
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    HeaderIconButton(
        icon = Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = stringResource(R.string.cd_back),
        onClick = onBack,
        modifier =
            Modifier
                .statusBarsPadding()
                .padding(MovieTheme.spacing.s12),
    )
}

@Composable
private fun DetailContent(
    state: MovieDetailUiState.Content,
    onBack: () -> Unit,
) {
    val display = rememberMovieDetailDisplay(state.detail)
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
                    movieId = state.detail.id,
                    title = display.title,
                    posterUrl = display.posterUrl,
                    backdropUrl = display.backdropUrl,
                    metaText = display.metaText,
                    onBack = onBack,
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
                onBack = onBack,
                modifier = Modifier.graphicsLayer { alpha = topBarAlpha },
            )
        }
        if (state.isRefreshing) {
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
    onBack: () -> Unit,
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
        HeaderIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBack,
        )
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
