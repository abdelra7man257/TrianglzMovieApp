package com.trianglz.movieapp.feature.movielist

import androidx.annotation.StringRes
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import com.trianglz.movieapp.error.toErrorMessageRes

sealed interface MovieListContent {
    data object Loading : MovieListContent

    data object Empty : MovieListContent

    data object Success : MovieListContent

    data class Error(
        @StringRes val messageRes: Int,
    ) : MovieListContent
}

fun CombinedLoadStates.toMovieListContent(itemCount: Int): MovieListContent =
    when {
        itemCount > 0 -> MovieListContent.Success
        refresh is LoadState.Error -> MovieListContent.Error((refresh as LoadState.Error).error.toErrorMessageRes())
        refresh is LoadState.NotLoading && refresh.endOfPaginationReached -> MovieListContent.Empty
        else -> MovieListContent.Loading
    }
