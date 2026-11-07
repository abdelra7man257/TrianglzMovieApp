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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.extensions.isRefreshingWithCachedItems
import com.trianglz.movieapp.common.extensions.toListContent
import com.trianglz.movieapp.common.paging.AppendFooter
import com.trianglz.movieapp.common.paging.ListContent
import com.trianglz.movieapp.designsystem.component.common.SectionHeader
import com.trianglz.movieapp.designsystem.component.feedback.CacheStatus
import com.trianglz.movieapp.designsystem.component.feedback.CacheStatusChip
import com.trianglz.movieapp.designsystem.component.feedback.EmptyState
import com.trianglz.movieapp.designsystem.component.feedback.FullScreenError
import com.trianglz.movieapp.designsystem.component.feedback.ShimmerCarouselCard
import com.trianglz.movieapp.designsystem.component.feedback.ShimmerPosterGrid
import com.trianglz.movieapp.designsystem.component.movie.FeaturedCarousel
import com.trianglz.movieapp.designsystem.component.movie.PosterCard
import com.trianglz.movieapp.designsystem.component.search.SearchBarButton
import com.trianglz.movieapp.designsystem.modifier.bleed
import com.trianglz.movieapp.designsystem.theme.MovieSize
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.TrendingMovie
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiAction
import com.trianglz.movieapp.feature.movielist.mapper.toUi

private const val FULL_SPAN_CONTENT = "full"
private val ERROR_HEIGHT = 320.dp

@Composable
fun MovieListScreen(
    trending: List<TrendingMovie>,
    isTrendingLoading: Boolean,
    movies: LazyPagingItems<Movie>,
    onAction: (MovieListUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = movies.loadState.refresh is LoadState.Loading && movies.itemCount > 0,
            onRefresh = {
                movies.refresh()
                onAction(MovieListUiAction.Refresh)
            },
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        ) {
            MovieGrid(
                trending = trending,
                isTrendingLoading = isTrendingLoading,
                movies = movies,
                isRefreshingWithCachedItems = movies.isRefreshingWithCachedItems,
                onSearchClick = { onAction(MovieListUiAction.SearchClicked) },
                onMovieClick = { movieId -> onAction(MovieListUiAction.MovieClicked(movieId)) },
            )
        }
    }
}

@Composable
private fun MovieGrid(
    trending: List<TrendingMovie>,
    isTrendingLoading: Boolean,
    movies: LazyPagingItems<Movie>,
    isRefreshingWithCachedItems: Boolean,
    onSearchClick: () -> Unit,
    onMovieClick: (movieId: Int) -> Unit,
) {
    val spacing = MovieTheme.spacing
    LazyVerticalGrid(
        modifier =
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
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
    ) {
        fullWidthItem("header") { HomeHeader() }
        fullWidthItem("search") { SearchBarButton(onClick = onSearchClick) }
        if (trending.isNotEmpty() || isTrendingLoading) {
            fullWidthItem("trending") { TrendingSection(trending, onMovieClick) }
        }
        fullWidthItem("cache") {
            CacheStatusChip(if (isRefreshingWithCachedItems) CacheStatus.Refreshing else CacheStatus.Hidden)
        }
        fullWidthItem("section") {
            SectionHeader(
                title = stringResource(R.string.home_popular_title),
                trailing = stringResource(R.string.home_rating_filter_hint),
            )
        }
        movieGridItems(movies, onMovieClick)
    }
}

@Composable
private fun TrendingSection(
    trending: List<TrendingMovie>,
    onMovieClick: (movieId: Int) -> Unit,
) {
    val items = remember(trending) { trending.map { it.toUi() } }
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
                onClick = onMovieClick,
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
    onMovieClick: (movieId: Int) -> Unit,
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
                        onClick = { onMovieClick(movie.id) },
                    )
                }
            }
            fullWidthItem("footer") { AppendFooter(movies) }
        }
    }
}
