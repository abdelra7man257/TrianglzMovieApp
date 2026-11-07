package com.trianglz.movieapp.designsystem.component.movie

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.trianglz.movieapp.designsystem.theme.MovieShape
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.designsystem.theme.toPosterPlaceholderColor

private const val CROSSFADE_MS = 250
private const val PLACEHOLDER_TITLE_LINES = 3

@Composable
fun MoviePoster(
    title: String,
    movieId: Int,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    shape: Shape = MovieShape.poster,
    titleStyle: TextStyle = MovieTheme.extendedTypography.posterTitle,
) {
    Box(
        modifier =
            modifier
                .clip(shape)
                .background(movieId.toPosterPlaceholderColor()),
    ) {
        Text(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
            text = title,
            style = titleStyle,
            color = MovieTheme.extended.onImage,
            maxLines = PLACEHOLDER_TITLE_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        if (imageUrl != null) {
            AsyncImage(
                modifier = Modifier.fillMaxSize(),
                model =
                    ImageRequest
                        .Builder(LocalContext.current)
                        .data(imageUrl)
                        .crossfade(CROSSFADE_MS)
                        .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
            )
        }
    }
}
