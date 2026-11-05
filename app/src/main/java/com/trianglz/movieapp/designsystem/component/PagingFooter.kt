package com.trianglz.movieapp.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.modifier.dashedBorder
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews
import com.trianglz.movieapp.designsystem.theme.MovieTheme

const val PAGING_RETRY_TAG = "paging_retry"

/** Shows nothing unless [loadState] is the append state of the list and is loading or failed. */
@Composable
fun PagingFooter(
    loadState: LoadState,
    errorMessage: @Composable (Throwable) -> String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (loadState) {
        is LoadState.Loading -> LoadingFooter(modifier)
        is LoadState.Error -> ErrorFooter(errorMessage(loadState.error), onRetry, modifier)
        is LoadState.NotLoading -> Unit
    }
}

@Composable
private fun LoadingFooter(modifier: Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().padding(vertical = 16.dp),
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = MovieTheme.extended.accentText,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
        )
        Text(
            text = stringResource(R.string.paging_loading_more),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ErrorFooter(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .dashedBorder(MaterialTheme.colorScheme.outline, cornerRadius = 14.dp)
                .padding(14.dp),
    ) {
        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Button(onClick = onRetry, modifier = Modifier.testTag(PAGING_RETRY_TAG)) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@MoviePreviews
@Composable
private fun PagingFooterPreview() =
    MoviePreview {
        Column(Modifier.padding(16.dp)) {
            PagingFooter(LoadState.Loading, errorMessage = { "" }, onRetry = {})
            PagingFooter(
                LoadState.Error(java.io.IOException()),
                errorMessage = { "Couldn’t load more movies" },
                onRetry = {},
            )
        }
    }
