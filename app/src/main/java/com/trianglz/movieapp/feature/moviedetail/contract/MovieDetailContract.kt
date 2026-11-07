package com.trianglz.movieapp.feature.moviedetail.contract

import androidx.annotation.StringRes
import androidx.compose.runtime.Stable
import com.trianglz.movieapp.domain.model.MovieDetail

@Stable
data class MovieDetailUiState(
    val detail: MovieDetail? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    @StringRes val errorMessageRes: Int? = null,
)

sealed interface MovieDetailUiAction {
    data object Retry : MovieDetailUiAction

    data object BackClicked : MovieDetailUiAction
}

sealed interface MovieDetailUiEvent {
    data object NavigateBack : MovieDetailUiEvent
}
