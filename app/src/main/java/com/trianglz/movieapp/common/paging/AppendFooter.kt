package com.trianglz.movieapp.common.paging

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.paging.compose.LazyPagingItems
import com.trianglz.movieapp.common.extensions.toErrorMessageRes
import com.trianglz.movieapp.designsystem.component.feedback.PagingFooter

@Composable
fun AppendFooter(items: LazyPagingItems<*>) {
    PagingFooter(
        loadState = items.loadState.append,
        errorMessage = { stringResource(it.toErrorMessageRes()) },
        onRetry = items::retry,
    )
}
