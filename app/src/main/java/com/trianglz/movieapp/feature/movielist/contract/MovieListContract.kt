package com.trianglz.movieapp.feature.movielist.contract

import androidx.compose.runtime.Stable
import com.trianglz.movieapp.domain.model.TrendingMovie

@Stable
data class MovieListUiState(
    val trending: List<TrendingMovie> = emptyList(),
    val isTrendingLoading: Boolean = true,
)

sealed interface MovieListUiAction {
    data class MovieClicked(
        val id: Int,
    ) : MovieListUiAction

    data object SearchClicked : MovieListUiAction

    data object Refresh : MovieListUiAction
}

sealed interface MovieListUiEvent {
    data class NavigateToDetail(
        val id: Int,
    ) : MovieListUiEvent

    data object NavigateToSearch : MovieListUiEvent
}
