package com.trianglz.movieapp.feature.moviedetail.contract

import androidx.annotation.StringRes
import androidx.compose.runtime.Stable
import com.trianglz.movieapp.designsystem.component.feedback.SnackbarType
import com.trianglz.movieapp.domain.model.MovieDetail

sealed interface MovieDetailUiState {
    data object Loading : MovieDetailUiState

    @Stable
    data class Content(
        val detail: MovieDetail,
        val isRefreshing: Boolean,
    ) : MovieDetailUiState

    data class Error(
        @StringRes val messageRes: Int,
    ) : MovieDetailUiState
}

sealed interface MovieDetailUiAction {
    data object Retry : MovieDetailUiAction

    data object BackClicked : MovieDetailUiAction
}

sealed interface MovieDetailUiEvent {
    data object NavigateBack : MovieDetailUiEvent

    data class ShowError(
        @StringRes val messageRes: Int,
        val type: SnackbarType,
    ) : MovieDetailUiEvent
}
