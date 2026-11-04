package com.trianglz.movieapp.feature.movielist

data class MovieListUiState(
    val query: String = "",
    val isOfflineResults: Boolean = false,
)

sealed interface MovieListUiAction {
    data class QueryChanged(
        val query: String,
    ) : MovieListUiAction

    data object ClearQuery : MovieListUiAction

    data class MovieClicked(
        val id: Int,
    ) : MovieListUiAction
}

sealed interface MovieListUiEvent {
    data class NavigateToDetail(
        val id: Int,
    ) : MovieListUiEvent
}
