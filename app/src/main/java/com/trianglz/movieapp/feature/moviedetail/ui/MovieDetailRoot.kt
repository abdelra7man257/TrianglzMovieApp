package com.trianglz.movieapp.feature.moviedetail.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trianglz.movieapp.common.event.CollectEvents
import com.trianglz.movieapp.designsystem.component.feedback.showMovieSnackbar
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
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    CollectEvents(viewModel.events) { event ->
        when (event) {
            MovieDetailUiEvent.NavigateBack -> {
                onBack()
            }

            is MovieDetailUiEvent.ShowError -> {
                snackbarHostState.showMovieSnackbar(resources.getString(event.messageRes), event.type)
            }
        }
    }

    MovieDetailScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}
