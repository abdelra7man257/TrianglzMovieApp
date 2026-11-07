package com.trianglz.movieapp.designsystem.component.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews
import com.trianglz.movieapp.designsystem.theme.MovieShape
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SnackbarType { SUCCESS, OFFLINE, WARNING, ERROR }

class MovieSnackbarVisuals(
    override val message: String,
    val type: SnackbarType,
    override val actionLabel: String? = null,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
}

private const val AUTO_DISMISS_MS = 2_500L

@Composable
fun MovieSnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(state, modifier = modifier.windowInsetsPadding(WindowInsets.systemBars)) { MovieSnackbar(it) }
}

@Composable
fun MovieSnackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
) {
    val visuals = data.visuals as? MovieSnackbarVisuals
    MovieSnackbarContent(
        message = data.visuals.message,
        type = visuals?.type ?: SnackbarType.SUCCESS,
        actionLabel = data.visuals.actionLabel ?: stringResource(R.string.action_dismiss),
        onAction = { if (data.visuals.actionLabel != null) data.performAction() else data.dismiss() },
        modifier = modifier,
    )
}

@Composable
internal fun MovieSnackbarContent(
    message: String,
    type: SnackbarType,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Snackbar(
        modifier = modifier,
        shape = MovieShape.lg,
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        actionContentColor = MaterialTheme.colorScheme.inversePrimary,
        action = { TextButton(onClick = onAction) { Text(actionLabel) } },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = type.icon(),
                contentDescription = null,
                tint = type.tint(),
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(message, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun SnackbarType.icon(): ImageVector =
    when (this) {
        SnackbarType.SUCCESS -> Icons.Rounded.CheckCircle
        SnackbarType.OFFLINE -> Icons.Rounded.WifiOff
        SnackbarType.WARNING -> Icons.Rounded.WarningAmber
        SnackbarType.ERROR -> Icons.Rounded.ErrorOutline
    }

@Composable
private fun SnackbarType.tint(): Color =
    when (this) {
        SnackbarType.SUCCESS -> MovieTheme.extended.success
        SnackbarType.OFFLINE, SnackbarType.WARNING -> MovieTheme.extended.warning
        SnackbarType.ERROR -> MovieTheme.extended.errorOnInverse
    }

suspend fun SnackbarHostState.showMovieSnackbar(
    message: String,
    type: SnackbarType,
    actionLabel: String? = null,
): SnackbarResult = showSnackbar(MovieSnackbarVisuals(message, type, actionLabel))

suspend fun SnackbarHostState.showAutoDismissing(
    message: String,
    type: SnackbarType = SnackbarType.SUCCESS,
) = coroutineScope {
    val shown =
        launch {
            showSnackbar(MovieSnackbarVisuals(message, type, duration = SnackbarDuration.Indefinite))
        }
    delay(AUTO_DISMISS_MS)
    currentSnackbarData?.dismiss()
    shown.join()
}

@MoviePreviews
@Composable
private fun MovieSnackbarPreview() =
    MoviePreview {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
            MovieSnackbarContent("Updated just now", SnackbarType.SUCCESS, "Dismiss", onAction = {})
            MovieSnackbarContent("You’re offline", SnackbarType.OFFLINE, "Retry", onAction = {})
            MovieSnackbarContent("Taking too long, please retry", SnackbarType.WARNING, "Retry", onAction = {})
            MovieSnackbarContent("Something went wrong", SnackbarType.ERROR, "Retry", onAction = {})
        }
    }
