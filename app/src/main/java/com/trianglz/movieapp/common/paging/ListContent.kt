package com.trianglz.movieapp.common.paging

import androidx.annotation.StringRes

sealed interface ListContent {
    data object Loading : ListContent

    data object Empty : ListContent

    data object Success : ListContent

    data class Error(
        @StringRes val messageRes: Int,
    ) : ListContent
}
