package com.trianglz.movieapp.feature.search.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.trianglz.movieapp.common.event.CollectEvents
import com.trianglz.movieapp.feature.search.contract.SearchUiEvent
import com.trianglz.movieapp.feature.search.viewmodel.SearchViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SearchRoot(
    onBack: () -> Unit,
    onMovieClick: (movieId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val movies = viewModel.movies.collectAsLazyPagingItems()

    CollectEvents(viewModel.events) { event ->
        when (event) {
            is SearchUiEvent.NavigateToDetail -> onMovieClick(event.id)
            SearchUiEvent.NavigateBack -> onBack()
        }
    }

    SearchScreen(
        query = state.query,
        recentSearches = state.recentSearches,
        totalResults = state.totalResults,
        isOfflineResults = state.isOfflineResults,
        movies = movies,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}
