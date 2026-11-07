package com.trianglz.movieapp.feature.movielist.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.extensions.isRefreshingWithCachedItems
import com.trianglz.movieapp.common.extensions.toErrorMessageRes
import com.trianglz.movieapp.common.extensions.toSnackbarType
import com.trianglz.movieapp.common.snackbar.SnackbarController
import com.trianglz.movieapp.common.snackbar.SnackbarMessage
import com.trianglz.movieapp.designsystem.component.feedback.SnackbarType
import com.trianglz.movieapp.domain.model.Movie

@Composable
fun RefreshFeedbackEffect(
    movies: LazyPagingItems<Movie>,
    snackbarController: SnackbarController,
) {
    val refreshLoadState = movies.loadState.refresh
    val isRefreshingWithCachedItems = movies.isRefreshingWithCachedItems
    val hasMovies = movies.itemCount > 0
    var wasRefreshingWithCachedItems by remember { mutableStateOf(false) }

    LaunchedEffect(isRefreshingWithCachedItems, refreshLoadState) {
        if (wasRefreshingWithCachedItems && !isRefreshingWithCachedItems && refreshLoadState is LoadState.NotLoading) {
            snackbarController.show(
                SnackbarMessage(
                    messageRes = R.string.cache_updated_now,
                    type = SnackbarType.SUCCESS,
                    dismissesAutomatically = true,
                ),
            )
        }
        wasRefreshingWithCachedItems = isRefreshingWithCachedItems
    }

    val refreshError = (refreshLoadState as? LoadState.Error)?.error
    LaunchedEffect(refreshError, hasMovies) {
        if (refreshError != null && hasMovies) {
            snackbarController.show(
                SnackbarMessage(
                    messageRes = refreshError.toErrorMessageRes(),
                    type = refreshError.toSnackbarType(),
                    actionLabelRes = R.string.action_retry,
                    onActionClick = movies::retry,
                ),
            )
        }
    }
}
