package com.trianglz.movieapp.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews
import com.trianglz.movieapp.designsystem.theme.MovieShape
import com.trianglz.movieapp.designsystem.theme.MovieSize
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.designsystem.theme.posterPlaceholderColor

private const val PARALLAX_FACTOR = 0.5f
private const val CROSSFADE_MS = 250

/**
 * Backdrop with a poster that overlaps its bottom edge. [scrollOffsetPx] is read in the draw phase,
 * so scrolling does not recompose the header.
 */
@Composable
fun DetailHeader(
    movieId: Int,
    title: String,
    posterUrl: String?,
    backdropUrl: String?,
    metaText: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    certification: String? = null,
    scrollOffsetPx: () -> Float = { 0f },
) {
    val colors = MovieTheme.extended
    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .height(MovieSize.detailBackdropHeight)
                .clipToBounds()
                .background(posterPlaceholderColor(movieId)),
        ) {
            if (backdropUrl != null) {
                AsyncImage(
                    model =
                        ImageRequest
                            .Builder(
                                LocalContext.current,
                            ).data(backdropUrl)
                            .crossfade(CROSSFADE_MS)
                            .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationY = scrollOffsetPx() * PARALLAX_FACTOR
                            },
                )
            }
        }
        val backDescription = stringResource(R.string.cd_back)
        Box(
            modifier =
                Modifier
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(12.dp)
                    .align(Alignment.TopStart)
                    .minimumInteractiveComponentSize()
                    .size(MovieSize.iconButton)
                    .clip(CircleShape)
                    .background(colors.overlayScrim)
                    .clickable(onClick = onBack)
                    .semantics { contentDescription = backDescription },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = colors.onImage,
            )
        }
        Row(
            modifier =
                Modifier
                    .padding(top = MovieSize.detailBackdropHeight - MovieSize.detailPosterOverlap)
                    .padding(horizontal = MovieTheme.spacing.screenHorizontal),
        ) {
            MoviePoster(
                modifier =
                    Modifier
                        .size(MovieSize.detailPosterWidth, MovieSize.detailPosterHeight)
                        .border(MovieSize.detailPosterBorder, MaterialTheme.colorScheme.background, MovieShape.lg),
                title = title,
                movieId = movieId,
                imageUrl = posterUrl,
                shape = MovieShape.lg,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.padding(top = MovieSize.detailPosterOverlap + 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = metaText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (certification != null) {
                        Spacer(Modifier.width(8.dp))
                        CertificationBadge(certification)
                    }
                }
            }
        }
    }
}

/** A Latin token like PG-13 stays in its own Text so it does not get reordered inside Arabic text. */
@Composable
private fun CertificationBadge(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
            Modifier
                .border(1.dp, MaterialTheme.colorScheme.outline, MovieShape.xs)
                .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@MoviePreviews
@Composable
private fun DetailHeaderPreview() =
    MoviePreview {
        DetailHeader(
            movieId = 2,
            title = "The Last Harbor",
            posterUrl = null,
            backdropUrl = null,
            metaText = "2025 · 2h 08m",
            onBack = {},
            certification = "PG-13",
        )
    }
