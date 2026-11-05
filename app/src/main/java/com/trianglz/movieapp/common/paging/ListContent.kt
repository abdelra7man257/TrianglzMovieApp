package com.trianglz.movieapp.common.paging

import androidx.annotation.StringRes
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import com.trianglz.movieapp.common.error.toErrorMessageRes

sealed interface ListContent {
    data object Loading : ListContent

    data object Empty : ListContent

    data object Success : ListContent

    data class Error(
        @StringRes val messageRes: Int,
    ) : ListContent
}

fun CombinedLoadStates.toListContent(itemCount: Int): ListContent =
    when {
        itemCount > 0 -> ListContent.Success
        refresh is LoadState.Error -> ListContent.Error((refresh as LoadState.Error).error.toErrorMessageRes())
        refresh is LoadState.NotLoading && refresh.endOfPaginationReached -> ListContent.Empty
        else -> ListContent.Loading
    }
