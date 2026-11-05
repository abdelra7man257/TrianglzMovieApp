package com.trianglz.movieapp.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(40.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (body != null) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (actionLabel != null && onAction != null) {
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}

/** [onRetry] is null for errors that retrying cannot fix, such as a movie that does not exist. */
@Composable
fun FullScreenError(
    message: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    EmptyState(
        icon = Icons.Rounded.CloudOff,
        title = message,
        body = body,
        actionLabel = onRetry?.let { stringResource(R.string.action_try_again) },
        onAction = onRetry,
        modifier = modifier,
    )
}

@MoviePreviews
@Composable
private fun FullScreenErrorPreview() =
    MoviePreview {
        FullScreenError(
            message = stringResource(R.string.error_no_internet_title),
            body = stringResource(R.string.error_no_internet_body),
            onRetry = {},
        )
    }

@MoviePreviews
@Composable
private fun EmptyStatePreview() =
    MoviePreview {
        EmptyState(Icons.Rounded.SearchOff, title = "No movies match “zzz”", body = "Check the spelling.")
    }
