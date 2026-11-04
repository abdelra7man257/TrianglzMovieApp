package com.trianglz.movieapp.feature.movielist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.trianglz.movieapp.domain.movie.Movie
import com.trianglz.movieapp.domain.movie.usecase.ObserveOfflineSearchUseCase
import com.trianglz.movieapp.domain.movie.usecase.SearchMoviesUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

private const val QUERY_KEY = "query"
private const val SEARCH_DEBOUNCE_MS = 300L

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class MovieListViewModel(
    private val savedStateHandle: SavedStateHandle,
    searchMovies: SearchMoviesUseCase,
    observeOfflineSearch: ObserveOfflineSearchUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MovieListUiState(query = savedStateHandle[QUERY_KEY] ?: ""))
    val uiState: StateFlow<MovieListUiState> = _uiState.asStateFlow()

    private val eventChannel = Channel<MovieListUiEvent>(Channel.BUFFERED)
    val events: Flow<MovieListUiEvent> = eventChannel.receiveAsFlow()

    val movies: Flow<PagingData<Movie>> =
        _uiState
            .map { it.query.trim() }
            .distinctUntilChanged()
            .debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }
            .distinctUntilChanged()
            .flatMapLatest { searchMovies(it) }
            .cachedIn(viewModelScope)

    init {
        observeOfflineSearch()
            .onEach { isOffline -> _uiState.update { it.copy(isOfflineResults = isOffline) } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: MovieListUiAction) {
        when (action) {
            is MovieListUiAction.QueryChanged -> updateQuery(action.query)
            MovieListUiAction.ClearQuery -> updateQuery("")
            is MovieListUiAction.MovieClicked -> eventChannel.trySend(MovieListUiEvent.NavigateToDetail(action.id))
        }
    }

    private fun updateQuery(query: String) {
        savedStateHandle[QUERY_KEY] = query
        _uiState.update { it.copy(query = query) }
    }
}
