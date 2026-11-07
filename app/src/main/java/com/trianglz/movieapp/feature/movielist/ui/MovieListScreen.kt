package com.trianglz.movieapp.feature.movielist.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.extensions.toErrorMessageRes
import com.trianglz.movieapp.common.extensions.toListContent
import com.trianglz.movieapp.common.extensions.toSnackbarType
import com.trianglz.movieapp.common.paging.AppendFooter
import com.trianglz.movieapp.common.paging.ListContent
import com.trianglz.movieapp.designsystem.component.common.SectionHeader
import com.trianglz.movieapp.designsystem.component.feedback.CacheStatus
import com.trianglz.movieapp.designsystem.component.feedback.CacheStatusChip
import com.trianglz.movieapp.designsystem.component.feedback.EmptyState
import com.trianglz.movieapp.designsystem.component.feedback.FullScreenError
import com.trianglz.movieapp.designsystem.component.feedback.MovieSnackbar
import com.trianglz.movieapp.designsystem.component.feedback.MovieSnackbarHost
import com.trianglz.movieapp.designsystem.component.feedback.PagingFooter
import com.trianglz.movieapp.designsystem.component.feedback.ShimmerCarouselCard
import com.trianglz.movieapp.designsystem.component.feedback.ShimmerPosterGrid
import com.trianglz.movieapp.designsystem.component.feedback.SnackbarType
import com.trianglz.movieapp.designsystem.component.feedback.showAutoDismissing
import com.trianglz.movieapp.designsystem.component.feedback.showMovieSnackbar
import com.trianglz.movieapp.designsystem.component.movie.FeaturedCarousel
import com.trianglz.movieapp.designsystem.component.movie.PosterCard
import com.trianglz.movieapp.designsystem.component.search.SearchBarButton
import com.trianglz.movieapp.designsystem.modifier.bleed
import com.trianglz.movieapp.designsystem.theme.MovieSize
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiAction
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiState
import com.trianglz.movieapp.feature.movielist.mapper.toUi

private const val FULL_SPAN_CONTENT = "full"
private val ERROR_HEIGHT = 320.dp

@Composable
fun MovieListScreen(
    state: MovieListUiState,
    movies: LazyPagingItems<Movie>,
    onAction: (MovieListUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val refresh = movies.loadState.refresh
    val isRefreshingWithItems = movies.itemCount > 0 && movies.loadState.mediator?.refresh is LoadState.Loading
    RefreshFeedback(movies, isRefreshingWithItems, snackbarHostState)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { MovieSnackbarHost(snackbarHostState) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = refresh is LoadState.Loading && movies.itemCount > 0,
            onRefresh = {
                movies.refresh()
                onAction(MovieListUiAction.Refresh)
            },
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        ) {
            MovieGrid(state, movies, isRefreshingWithItems, onAction)
        }
    }
}

@Composable
private fun MovieGrid(
    state: MovieListUiState,
    movies: LazyPagingItems<Movie>,
    isRefreshingWithItems: Boolean,
    onAction: (MovieListUiAction) -> Unit,
) {
    val spacing = MovieTheme.spacing
    LazyVerticalGrid(
        columns = GridCells.Fixed(MovieSize.gridColumns),
        contentPadding =
            PaddingValues(
                start = spacing.screenHorizontal,
                end = spacing.screenHorizontal,
                top = spacing.s16,
                bottom = spacing.s24,
            ),
        horizontalArrangement = Arrangement.spacedBy(spacing.gridHorizontalGap),
        verticalArrangement = Arrangement.spacedBy(spacing.gridVerticalGap),
        modifier =
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                ),
    ) {
        fullWidthItem("header") { HomeHeader() }
        fullWidthItem("search") { SearchBarButton(onClick = { onAction(MovieListUiAction.SearchClicked) }) }
        if (state.trending.isNotEmpty() || state.isTrendingLoading) {
            fullWidthItem("trending") { TrendingSection(state, onAction) }
        }
        fullWidthItem("cache") {
            CacheStatusChip(if (isRefreshingWithItems) CacheStatus.Refreshing else CacheStatus.Hidden)
        }
        fullWidthItem("section") {
            SectionHeader(
                title = stringResource(R.string.home_popular_title),
                trailing = stringResource(R.string.home_rating_filter_hint),
            )
        }
        movieGridItems(movies, onAction)
    }
}

@Composable
private fun TrendingSection(
    state: MovieListUiState,
    onAction: (MovieListUiAction) -> Unit,
) {
    val items = remember(state.trending) { state.trending.map { it.toUi() } }
    Column(verticalArrangement = Arrangement.spacedBy(MovieTheme.spacing.s10)) {
        SectionHeader(
            title = stringResource(R.string.home_trending_title),
            trailing = stringResource(R.string.home_trending_swipe_hint),
        )
        if (items.isEmpty()) {
            ShimmerCarouselCard(Modifier.bleed(MovieTheme.spacing.screenHorizontal))
        } else {
            FeaturedCarousel(
                items = items,
                onClick = { onAction(MovieListUiAction.MovieClicked(it)) },
                modifier = Modifier.bleed(MovieTheme.spacing.screenHorizontal),
            )
        }
    }
}

@Composable
private fun HomeHeader() {
    Column {
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

private fun LazyGridScope.fullWidthItem(
    key: String,
    content: @Composable () -> Unit,
) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = FULL_SPAN_CONTENT) { content() }
}

private fun LazyGridScope.movieGridItems(
    movies: LazyPagingItems<Movie>,
    onAction: (MovieListUiAction) -> Unit,
) {
    when (val content = movies.loadState.toListContent(movies.itemCount)) {
        ListContent.Loading -> {
            fullWidthItem("loading") { ShimmerPosterGrid() }
        }

        is ListContent.Error -> {
            fullWidthItem("error") {
                FullScreenError(
                    message = stringResource(content.messageRes),
                    onRetry = movies::refresh,
                    modifier = Modifier.height(ERROR_HEIGHT),
                )
            }
        }

        ListContent.Empty -> {
            fullWidthItem("empty") {
                EmptyState(
                    icon = Icons.Rounded.SearchOff,
                    title = stringResource(R.string.list_empty_title),
                    modifier = Modifier.height(ERROR_HEIGHT),
                )
            }
        }

        ListContent.Success -> {
            items(count = movies.itemCount, key = movies.itemKey { it.id }) { index ->
                movies[index]?.let { movie ->
                    PosterCard(
                        movie = movie.toUi(),
                        onClick = { onAction(MovieListUiAction.MovieClicked(movie.id)) },
                    )
                }
            }
            fullWidthItem("footer") { AppendFooter(movies) }
        }
    }
}

@Composable
private fun RefreshFeedback(
    movies: LazyPagingItems<Movie>,
    isRefreshingWithItems: Boolean,
    snackbarHostState: SnackbarHostState,
) {
    val refresh = movies.loadState.refresh
    var wasRefreshing by remember { mutableStateOf(false) }
    val updatedMessage = stringResource(R.string.cache_updated_now)
    val retryLabel = stringResource(R.string.action_retry)
    val refreshError = (refresh as? LoadState.Error)?.error
    val errorMessage = refreshError?.let { stringResource(it.toErrorMessageRes()) }

    LaunchedEffect(isRefreshingWithItems, refresh) {
        if (wasRefreshing && !isRefreshingWithItems && refresh is LoadState.NotLoading) {
            snackbarHostState.showAutoDismissing(updatedMessage)
        }
        wasRefreshing = isRefreshingWithItems
    }
    LaunchedEffect(errorMessage, movies.itemCount > 0) {
        if (errorMessage != null && movies.itemCount > 0) {
            val kind = refreshError.toSnackbarType()
            val result = snackbarHostState.showMovieSnackbar(errorMessage, kind, retryLabel)
            if (result == SnackbarResult.ActionPerformed) movies.retry()
        }
    }
}
