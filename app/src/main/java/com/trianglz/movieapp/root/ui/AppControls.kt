package com.trianglz.movieapp.root.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.component.common.HeaderIconButton
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.model.ThemeMode

@Composable
fun AppControls(
    themeMode: ThemeMode,
    onLanguageToggleClick: () -> Unit,
    onThemeToggleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MovieTheme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.s8),
        modifier =
            modifier
                .windowInsetsPadding(
                    WindowInsets.systemBars.only(WindowInsetsSides.End + WindowInsetsSides.Top),
                ).padding(spacing.s16),
    ) {
        HeaderIconButton(
            icon = Icons.Rounded.Translate,
            contentDescription = stringResource(R.string.cd_change_language),
            onClick = onLanguageToggleClick,
        )
        HeaderIconButton(
            icon = themeMode.icon(),
            contentDescription = stringResource(R.string.cd_change_theme),
            onClick = onThemeToggleClick,
        )
    }
}

private fun ThemeMode.icon(): ImageVector =
    when (this) {
        ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
        ThemeMode.LIGHT -> Icons.Rounded.LightMode
        ThemeMode.DARK -> Icons.Rounded.DarkMode
    }

@MoviePreviews
@Composable
private fun AppControlsPreview() =
    MoviePreview {
        AppControls(themeMode = ThemeMode.SYSTEM, onLanguageToggleClick = {}, onThemeToggleClick = {})
    }
