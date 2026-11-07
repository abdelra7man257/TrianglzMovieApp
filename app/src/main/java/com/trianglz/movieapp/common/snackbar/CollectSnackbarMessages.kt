package com.trianglz.movieapp.common.snackbar

import android.content.res.Resources
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalResources
import com.trianglz.movieapp.designsystem.component.feedback.showAutoDismissing
import com.trianglz.movieapp.designsystem.component.feedback.showMovieSnackbar
import kotlinx.coroutines.launch

@Composable
fun CollectSnackbarMessages(
    controller: SnackbarController,
    snackbarHostState: SnackbarHostState,
) {
    val resources by rememberUpdatedState(LocalResources.current)
    LaunchedEffect(controller, snackbarHostState) {
        controller.messages.collect { message ->
            launch { snackbarHostState.showMessage(message, resources) }
        }
    }
}

private suspend fun SnackbarHostState.showMessage(
    message: SnackbarMessage,
    resources: Resources,
) {
    val text = resources.getString(message.messageRes)
    if (message.dismissesAutomatically) {
        showAutoDismissing(text, message.type)
        return
    }
    val actionLabel = message.actionLabelRes?.let(resources::getString)
    if (showMovieSnackbar(text, message.type, actionLabel) == SnackbarResult.ActionPerformed) {
        message.onActionClick?.invoke()
    }
}
