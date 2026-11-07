package com.trianglz.movieapp.feature.movielist.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.trianglz.movieapp.common.event.CollectEvents
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiEvent
import com.trianglz.movieapp.feature.movielist.viewmodel.MovieListViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MovieListRoot(
    onMovieClick: (movieId: Int) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MovieListViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val movies = viewModel.movies.collectAsLazyPagingItems()

    CollectEvents(viewModel.events) { event ->
        when (event) {
            is MovieListUiEvent.NavigateToDetail -> onMovieClick(event.id)
            MovieListUiEvent.NavigateToSearch -> onSearchClick()
        }
    }
    RefreshFeedbackEffect(movies = movies, snackbarController = koinInject())

    MovieListScreen(
        trending = state.trending,
        isTrendingLoading = state.isTrendingLoading,
        movies = movies,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}
