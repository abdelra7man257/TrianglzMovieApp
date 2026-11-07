package com.trianglz.movieapp.feature.search.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.trianglz.movieapp.common.event.EventChannel
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.usecase.search.ObserveOfflineSearchUseCase
import com.trianglz.movieapp.domain.usecase.search.ObserveRecentSearchesUseCase
import com.trianglz.movieapp.domain.usecase.search.ObserveSearchTotalResultsUseCase
import com.trianglz.movieapp.domain.usecase.search.SaveRecentSearchUseCase
import com.trianglz.movieapp.domain.usecase.search.SearchMoviesUseCase
import com.trianglz.movieapp.feature.search.contract.SearchUiAction
import com.trianglz.movieapp.feature.search.contract.SearchUiEvent
import com.trianglz.movieapp.feature.search.contract.SearchUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val QUERY_KEY = "query"
private const val SEARCH_DEBOUNCE_MS = 350L

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val savedStateHandle: SavedStateHandle,
    searchMovies: SearchMoviesUseCase,
    private val observeOfflineSearch: ObserveOfflineSearchUseCase,
    private val observeTotalResults: ObserveSearchTotalResultsUseCase,
    private val observeRecentSearches: ObserveRecentSearchesUseCase,
    private val saveRecentSearch: SaveRecentSearchUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState(query = savedStateHandle[QUERY_KEY] ?: ""))
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val eventChannel = EventChannel<SearchUiEvent>()
    val events: Flow<SearchUiEvent> = eventChannel.events

    val movies: Flow<PagingData<Movie>> =
        _uiState
            .map { it.query.trim() }
            .distinctUntilChanged()
            .debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }
            .distinctUntilChanged()
            .flatMapLatest { if (it.isEmpty()) flowOf(PagingData.empty()) else searchMovies(it) }
            .cachedIn(viewModelScope)

    init {
        startObserveSearchMoviesResults()
    }

    fun onAction(action: SearchUiAction) {
        when (action) {
            is SearchUiAction.QueryChanged -> {
                updateQuery(action.query)
            }

            SearchUiAction.ClearQuery -> {
                updateQuery("")
            }

            is SearchUiAction.PickRecent -> {
                updateQuery(action.query)
            }

            SearchUiAction.Submit -> {
                saveCurrentQuery()
            }

            is SearchUiAction.MovieClicked -> {
                saveCurrentQuery()
                eventChannel.send(SearchUiEvent.NavigateToDetail(action.id))
            }

            SearchUiAction.BackClicked -> {
                eventChannel.send(SearchUiEvent.NavigateBack)
            }
        }
    }

    private fun updateQuery(query: String) {
        savedStateHandle[QUERY_KEY] = query
        _uiState.update { it.copy(query = query) }
    }

    private fun saveCurrentQuery() {
        val query = _uiState.value.query
        viewModelScope.launch { saveRecentSearch(query) }
    }

    private fun startObserveSearchMoviesResults() {
        combine(observeOfflineSearch(), observeTotalResults(), observeRecentSearches()) { offline, total, recent ->
            Triple(offline, total, recent)
        }.onEach { (offline, total, recent) ->
            _uiState.update { it.copy(isOfflineResults = offline, totalResults = total, recentSearches = recent) }
        }.launchIn(viewModelScope)
    }
}
