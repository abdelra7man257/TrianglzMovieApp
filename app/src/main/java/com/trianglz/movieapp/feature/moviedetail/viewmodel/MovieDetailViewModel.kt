package com.trianglz.movieapp.feature.moviedetail.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.trianglz.movieapp.common.event.EventChannel
import com.trianglz.movieapp.common.extensions.toErrorMessageRes
import com.trianglz.movieapp.common.extensions.toSnackbarType
import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.domain.usecase.movie.ObserveMovieDetailUseCase
import com.trianglz.movieapp.domain.usecase.movie.RefreshMovieDetailUseCase
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiAction
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiEvent
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiState
import com.trianglz.movieapp.navigation.route.MovieDetailRoute
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MovieDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val observeMovieDetail: ObserveMovieDetailUseCase,
    private val refreshMovieDetail: RefreshMovieDetailUseCase,
) : ViewModel() {
    private val movieId = savedStateHandle.toRoute<MovieDetailRoute>().id

    private val _uiState = MutableStateFlow<MovieDetailUiState>(MovieDetailUiState.Loading)
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    private val eventChannel = EventChannel<MovieDetailUiEvent>()
    val events: Flow<MovieDetailUiEvent> = eventChannel.events

    private var refreshJob: Job? = null
    private var isRefreshing = false
    private var pendingRefreshError: Throwable? = null

    init {
        startObserveDetail()
        refresh()
    }

    fun onAction(action: MovieDetailUiAction) {
        when (action) {
            MovieDetailUiAction.Retry -> retry()
            MovieDetailUiAction.BackClicked -> eventChannel.send(MovieDetailUiEvent.NavigateBack)
        }
    }

    private fun startObserveDetail() {
        observeMovieDetail(movieId)
            .onEach { detail -> if (detail != null) showContent(detail) }
            .launchIn(viewModelScope)
    }

    private fun showContent(detail: MovieDetail) {
        _uiState.value = MovieDetailUiState.Content(detail = detail, isRefreshing = isRefreshing)
        pendingRefreshError?.let { error ->
            pendingRefreshError = null
            sendRefreshError(error)
        }
    }

    private fun retry() {
        pendingRefreshError = null
        _uiState.update { if (it is MovieDetailUiState.Error) MovieDetailUiState.Loading else it }
        refresh()
    }

    private fun refresh() {
        refreshJob?.cancel()
        refreshJob =
            viewModelScope.launch {
                setRefreshing(true)
                refreshMovieDetail(movieId).onFailure(::onRefreshFailed)
                setRefreshing(false)
            }
    }

    private fun setRefreshing(value: Boolean) {
        isRefreshing = value
        _uiState.update { if (it is MovieDetailUiState.Content) it.copy(isRefreshing = value) else it }
    }

    private fun onRefreshFailed(error: Throwable) {
        if (_uiState.value is MovieDetailUiState.Content) {
            sendRefreshError(error)
        } else {
            pendingRefreshError = error
            _uiState.value = MovieDetailUiState.Error(error.toErrorMessageRes())
        }
    }

    private fun sendRefreshError(error: Throwable) {
        eventChannel.send(MovieDetailUiEvent.ShowError(error.toErrorMessageRes(), error.toSnackbarType()))
    }
}
