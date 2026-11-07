package com.trianglz.movieapp.feature.search.contract

import androidx.compose.runtime.Stable

@Stable
data class SearchUiState(
    val query: String = "",
    val recentSearches: List<String> = emptyList(),
    val totalResults: Int? = null,
    val isOfflineResults: Boolean = false,
)

sealed interface SearchUiAction {
    data class QueryChanged(
        val query: String,
    ) : SearchUiAction

    data object ClearQuery : SearchUiAction

    data class PickRecent(
        val query: String,
    ) : SearchUiAction

    data object Submit : SearchUiAction

    data class MovieClicked(
        val id: Int,
    ) : SearchUiAction

    data object BackClicked : SearchUiAction
}

sealed interface SearchUiEvent {
    data class NavigateToDetail(
        val id: Int,
    ) : SearchUiEvent

    data object NavigateBack : SearchUiEvent
}
