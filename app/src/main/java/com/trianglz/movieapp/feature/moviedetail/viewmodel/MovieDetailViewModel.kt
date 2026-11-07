package com.trianglz.movieapp.feature.moviedetail.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.trianglz.movieapp.common.event.EventChannel
import com.trianglz.movieapp.common.extensions.toErrorMessageRes
import com.trianglz.movieapp.common.extensions.toSnackbarType
import com.trianglz.movieapp.common.snackbar.SnackbarController
import com.trianglz.movieapp.common.snackbar.SnackbarMessage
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
    private val snackbarController: SnackbarController,
) : ViewModel() {
    private val movieId = savedStateHandle.toRoute<MovieDetailRoute>().id

    private val _uiState = MutableStateFlow(MovieDetailUiState())
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    private val eventChannel = EventChannel<MovieDetailUiEvent>()
    val events: Flow<MovieDetailUiEvent> = eventChannel.events

    private var refreshJob: Job? = null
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
        _uiState.update {
            it.copy(
                detail = detail,
                isLoading = false,
                isRefreshing = refreshJob?.isActive == true,
                errorMessageRes = null,
            )
        }
        pendingRefreshError?.let { error ->
            pendingRefreshError = null
            showRefreshError(error)
        }
    }

    private fun retry() {
        pendingRefreshError = null
        _uiState.update { if (it.errorMessageRes != null) it.copy(isLoading = true, errorMessageRes = null) else it }
        refresh()
    }

    private fun refresh() {
        refreshJob?.cancel()
        refreshJob =
            viewModelScope.launch {
                showRefreshing(true)
                refreshMovieDetail(movieId).onFailure(::onRefreshFailed)
                showRefreshing(false)
            }
    }

    private fun showRefreshing(isRefreshing: Boolean) {
        _uiState.update { if (it.detail != null) it.copy(isRefreshing = isRefreshing) else it }
    }

    private fun onRefreshFailed(error: Throwable) {
        if (_uiState.value.detail != null) {
            showRefreshError(error)
        } else {
            pendingRefreshError = error
            _uiState.update { it.copy(isLoading = false, errorMessageRes = error.toErrorMessageRes()) }
        }
    }

    private fun showRefreshError(error: Throwable) {
        snackbarController.show(SnackbarMessage(error.toErrorMessageRes(), error.toSnackbarType()))
    }
}
