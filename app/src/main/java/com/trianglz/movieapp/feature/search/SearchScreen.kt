package com.trianglz.movieapp.feature.search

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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.error.toErrorMessageRes
import com.trianglz.movieapp.common.paging.ListContent
import com.trianglz.movieapp.common.paging.toListContent
import com.trianglz.movieapp.designsystem.component.common.HeaderIconButton
import com.trianglz.movieapp.designsystem.component.feedback.EmptyState
import com.trianglz.movieapp.designsystem.component.feedback.FullScreenError
import com.trianglz.movieapp.designsystem.component.feedback.PagingFooter
import com.trianglz.movieapp.designsystem.component.feedback.ShimmerResultRows
import com.trianglz.movieapp.designsystem.component.movie.SearchResultRow
import com.trianglz.movieapp.designsystem.component.search.FocusedSearchField
import com.trianglz.movieapp.designsystem.component.search.RecentSearchResults
import com.trianglz.movieapp.designsystem.theme.MovieSize
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.feature.movielist.toUi

@Composable
fun SearchScreen(
    state: SearchUiState,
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
            modifier = Modifier.padding(end = MovieSize.floatingControlsWidth),
        ) {
            HeaderIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                onClick = { onAction(SearchUiAction.BackClicked) },
            )
            FocusedSearchField(
                query = state.query,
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
            if (state.query.isBlank()) {
                Idle(state.recent, onAction)
            } else {
                Results(state, movies, onAction)
            }
        }
    }
}

@Composable
private fun Idle(
    recent: List<String>,
    onAction: (SearchUiAction) -> Unit,
) {
    if (recent.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.Search,
            title = stringResource(R.string.search_idle_title),
            body = stringResource(R.string.search_idle_body),
        )
    } else {
        RecentSearchResults(searches = recent, onSearchClick = { onAction(SearchUiAction.PickRecent(it)) })
    }
}

@Composable
private fun Results(
    state: SearchUiState,
    movies: LazyPagingItems<Movie>,
    onAction: (SearchUiAction) -> Unit,
) {
    val query = state.query.trim()
    when (val content = movies.loadState.toListContent(movies.itemCount)) {
        ListContent.Loading -> {
            ShimmerResultRows()
        }

        is ListContent.Error -> {
            FullScreenError(message = stringResource(content.messageRes), onRetry = movies::refresh)
        }

        ListContent.Empty -> {
            EmptyState(
                icon = Icons.Rounded.SearchOff,
                title = stringResource(R.string.search_empty_title, query),
                body = stringResource(R.string.search_empty_body),
            )
        }

        ListContent.Success -> {
            ResultsHeader(query = query, total = state.totalResults, isOffline = state.isOfflineResults)
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(MovieTheme.spacing.s4),
            ) {
                items(count = movies.itemCount, key = movies.itemKey { it.id }) { index ->
                    movies[index]?.let { movie ->
                        SearchResultRow(
                            movie = movie.toUi(),
                            onClick = { onAction(SearchUiAction.MovieClicked(movie.id)) },
                        )
                    }
                }
                item {
                    PagingFooter(
                        loadState = movies.loadState.append,
                        errorMessage = { stringResource(it.toErrorMessageRes()) },
                        onRetry = movies::retry,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultsHeader(
    query: String,
    total: Int?,
    isOffline: Boolean,
) {
    val full = stringResource(R.string.search_results_for, query)
    val emphasis = SpanStyle(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    val text =
        buildAnnotatedString {
            val start = full.lastIndexOf(query)
            if (start < 0) {
                append(full)
            } else {
                append(full.substring(0, start))
                withStyle(emphasis) { append(query) }
                append(full.substring(start + query.length))
            }
        }
    Column(
        verticalArrangement = Arrangement.spacedBy(MovieTheme.spacing.s4),
        modifier = Modifier.padding(bottom = 6.dp),
    ) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (total != null) {
                Text(
                    text = pluralStringResource(R.plurals.search_results_count, total, total.toString()),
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
