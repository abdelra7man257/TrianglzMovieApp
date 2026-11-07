package com.trianglz.movieapp.root.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.component.feedback.EmptyState

@Composable
fun PermissionNeededScreen(
    isSettingsRequired: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actionLabelRes =
        if (isSettingsRequired) R.string.permission_action_open_settings else R.string.permission_action_allow
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        EmptyState(
            icon = Icons.Rounded.Lock,
            title = stringResource(R.string.permission_local_network_title),
            body = stringResource(R.string.permission_local_network_body),
            actionLabel = stringResource(actionLabelRes),
            onAction = onActionClick,
        )
    }
}
