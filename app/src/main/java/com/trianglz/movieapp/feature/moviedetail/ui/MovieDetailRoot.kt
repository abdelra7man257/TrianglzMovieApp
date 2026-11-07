package com.trianglz.movieapp.feature.moviedetail.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trianglz.movieapp.common.event.CollectEvents
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiEvent
import com.trianglz.movieapp.feature.moviedetail.viewmodel.MovieDetailViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MovieDetailRoot(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MovieDetailViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CollectEvents(viewModel.events) { event ->
        when (event) {
            MovieDetailUiEvent.NavigateBack -> onBack()
        }
    }

    MovieDetailScreen(
        detail = state.detail,
        isRefreshing = state.isRefreshing,
        errorMessageRes = state.errorMessageRes,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}
