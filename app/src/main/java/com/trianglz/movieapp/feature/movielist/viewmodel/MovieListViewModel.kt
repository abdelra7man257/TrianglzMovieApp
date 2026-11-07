package com.trianglz.movieapp.feature.movielist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.trianglz.movieapp.common.event.EventChannel
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.usecase.movie.GetMoviesUseCase
import com.trianglz.movieapp.domain.usecase.trending.ObserveTrendingUseCase
import com.trianglz.movieapp.domain.usecase.trending.RefreshTrendingUseCase
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiAction
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiEvent
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MovieListViewModel(
    getMoviesUseCase: GetMoviesUseCase,
    private val observeTrendingUseCase: ObserveTrendingUseCase,
    private val refreshTrendingUseCase: RefreshTrendingUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MovieListUiState())
    val uiState: StateFlow<MovieListUiState> = _uiState.asStateFlow()

    private val eventChannel = EventChannel<MovieListUiEvent>()
    val events: Flow<MovieListUiEvent> = eventChannel.events

    val movies: Flow<PagingData<Movie>> = getMoviesUseCase().cachedIn(viewModelScope)

    init {
        startObserveTrendingMovies()
        refresh()
    }

    fun onAction(action: MovieListUiAction) {
        when (action) {
            is MovieListUiAction.MovieClicked -> eventChannel.send(MovieListUiEvent.NavigateToDetail(action.id))
            MovieListUiAction.SearchClicked -> eventChannel.send(MovieListUiEvent.NavigateToSearch)
            MovieListUiAction.Refresh -> refresh()
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            refreshTrendingUseCase()
            _uiState.update { it.copy(isTrendingLoading = false) }
        }
    }

    private fun startObserveTrendingMovies() {
        observeTrendingUseCase()
            .onEach { trending -> _uiState.update { it.copy(trending = trending) } }
            .launchIn(viewModelScope)
    }
}
