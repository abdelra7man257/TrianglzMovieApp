package com.trianglz.movieapp.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.extensions.toListContent
import com.trianglz.movieapp.common.extensions.withEmphasis
import com.trianglz.movieapp.common.paging.AppendFooter
import com.trianglz.movieapp.common.paging.ListContent
import com.trianglz.movieapp.designsystem.component.common.BackIconButton
import com.trianglz.movieapp.designsystem.component.feedback.EmptyState
import com.trianglz.movieapp.designsystem.component.feedback.FullScreenError
import com.trianglz.movieapp.designsystem.component.feedback.ShimmerResultRows
import com.trianglz.movieapp.designsystem.component.movie.SearchResultRow
import com.trianglz.movieapp.designsystem.component.search.FocusedSearchField
import com.trianglz.movieapp.designsystem.component.search.RecentSearchResults
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.feature.movielist.mapper.toUi
import com.trianglz.movieapp.feature.search.contract.SearchUiAction

@Composable
fun SearchScreen(
    query: String,
    recentSearches: List<String>,
    totalResults: Int?,
    isOfflineResults: Boolean,
    movies: LazyPagingItems<Movie>,
    onAction: (SearchUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = MovieTheme.spacing.screenHorizontal)
                .padding(top = MovieTheme.spacing.s12),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BackIconButton(onClick = { onAction(SearchUiAction.BackClicked) })
            FocusedSearchField(
                query = query,
                onQueryChange = { onAction(SearchUiAction.QueryChanged(it)) },
                onClear = { onAction(SearchUiAction.ClearQuery) },
                onSearch = {
                    focusManager.clearFocus()
                    onAction(SearchUiAction.Submit)
                },
                modifier = Modifier.weight(1f),
            )
        }
        Column(
            modifier =
                Modifier
                    .padding(top = MovieTheme.spacing.s18)
                    .fillMaxSize(),
        ) {
            if (query.isBlank()) {
                SearchIdleContent(
                    recentSearches = recentSearches,
                    onRecentSearchClick = { recentQuery -> onAction(SearchUiAction.PickRecent(recentQuery)) },
                )
            } else {
                SearchResultsContent(
                    query = query,
                    totalResults = totalResults,
                    isOfflineResults = isOfflineResults,
                    movies = movies,
                    onMovieClick = { movieId -> onAction(SearchUiAction.MovieClicked(movieId)) },
                )
            }
        }
    }
}

@Composable
private fun SearchIdleContent(
    recentSearches: List<String>,
    onRecentSearchClick: (recentQuery: String) -> Unit,
) {
    if (recentSearches.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.Search,
            title = stringResource(R.string.search_idle_title),
            body = stringResource(R.string.search_idle_body),
        )
    } else {
        RecentSearchResults(searches = recentSearches, onSearchClick = onRecentSearchClick)
    }
}

@Composable
private fun SearchResultsContent(
    query: String,
    totalResults: Int?,
    isOfflineResults: Boolean,
    movies: LazyPagingItems<Movie>,
    onMovieClick: (movieId: Int) -> Unit,
) {
    val trimmedQuery = query.trim()
    when (val listContent = movies.loadState.toListContent(movies.itemCount)) {
        ListContent.Loading -> {
            ShimmerResultRows()
        }

        is ListContent.Error -> {
            FullScreenError(message = stringResource(listContent.messageRes), onRetry = movies::refresh)
        }

        ListContent.Empty -> {
            EmptyState(
                icon = Icons.Rounded.SearchOff,
                title = stringResource(R.string.search_empty_title, trimmedQuery),
                body = stringResource(R.string.search_empty_body),
            )
        }

        ListContent.Success -> {
            ResultsHeader(query = trimmedQuery, totalResults = totalResults, isOffline = isOfflineResults)
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(MovieTheme.spacing.s4),
            ) {
                items(count = movies.itemCount, key = movies.itemKey { it.id }) { index ->
                    movies[index]?.let { movie ->
                        SearchResultRow(
                            movie = movie.toUi(),
                            onClick = { onMovieClick(movie.id) },
                        )
                    }
                }
                item { AppendFooter(movies) }
            }
        }
    }
}

@Composable
private fun ResultsHeader(
    query: String,
    totalResults: Int?,
    isOffline: Boolean,
) {
    val emphasis = SpanStyle(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    val text = stringResource(R.string.search_results_for, query).withEmphasis(query, emphasis)
    Column(
        verticalArrangement = Arrangement.spacedBy(MovieTheme.spacing.s4),
        modifier = Modifier.padding(bottom = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (totalResults != null) {
                Text(
                    text = pluralStringResource(R.plurals.search_results_count, totalResults, totalResults.toString()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (isOffline) {
            Text(
                text = stringResource(R.string.search_offline_results),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
