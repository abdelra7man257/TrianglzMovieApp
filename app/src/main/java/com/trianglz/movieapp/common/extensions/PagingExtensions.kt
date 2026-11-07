package com.trianglz.movieapp.common.extensions

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.trianglz.movieapp.common.paging.ListContent

val LazyPagingItems<*>.isRefreshingWithCachedItems: Boolean
    get() = itemCount > 0 && loadState.mediator?.refresh is LoadState.Loading

fun CombinedLoadStates.toListContent(itemCount: Int): ListContent =
    when {
        itemCount > 0 -> ListContent.Success
        refresh is LoadState.Error -> ListContent.Error((refresh as LoadState.Error).error.toErrorMessageRes())
        refresh is LoadState.NotLoading && refresh.endOfPaginationReached -> ListContent.Empty
        else -> ListContent.Loading
    }
