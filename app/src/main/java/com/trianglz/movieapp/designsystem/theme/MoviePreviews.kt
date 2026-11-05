package com.trianglz.movieapp.designsystem.theme

import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Arabic RTL", locale = "ar", showBackground = true)
annotation class MoviePreviews

@Composable
internal fun MoviePreview(content: @Composable () -> Unit) {
    MovieTheme {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}
