package com.trianglz.movieapp.designsystem.component.movie

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trianglz.movieapp.designsystem.component.common.previewMovies
import com.trianglz.movieapp.designsystem.model.MovieUi
import com.trianglz.movieapp.designsystem.modifier.sharedPoster
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews
import com.trianglz.movieapp.designsystem.theme.MovieShape

private const val POSTER_ASPECT_RATIO = 2f / 3f

@Composable
fun PosterCard(
    movie: MovieUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier =
            modifier
                .clip(MovieShape.poster)
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick,
                ),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(POSTER_ASPECT_RATIO),
        ) {
            MoviePoster(
                title = movie.title,
                movieId = movie.placeholderColorIndex,
                imageUrl = movie.posterUrl,
                modifier = Modifier.fillMaxSize().sharedPoster(movie.id),
            )
            RatingBadge(
                ratingText = movie.ratingText,
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = movie.title,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = movie.yearText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@MoviePreviews
@Composable
private fun PosterCardPreview() =
    MoviePreview {
        PosterCard(
            previewMovies.first(),
            onClick = {},
            modifier =
                Modifier
                    .padding(16.dp)
                    .height(260.dp),
        )
    }
