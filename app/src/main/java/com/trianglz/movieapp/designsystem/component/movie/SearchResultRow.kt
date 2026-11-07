package com.trianglz.movieapp.designsystem.component.movie

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trianglz.movieapp.designsystem.component.common.previewMovies
import com.trianglz.movieapp.designsystem.model.MovieUi
import com.trianglz.movieapp.designsystem.modifier.sharedPoster
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews
import com.trianglz.movieapp.designsystem.theme.MovieShape
import com.trianglz.movieapp.designsystem.theme.MovieSize

@Composable
fun SearchResultRow(
    movie: MovieUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .clip(MovieShape.lg)
                .clickable(onClick = onClick)
                .semantics(mergeDescendants = true) {}
                .padding(vertical = 8.dp, horizontal = 10.dp),
    ) {
        MoviePoster(
            title = movie.title,
            movieId = movie.placeholderColorIndex,
            imageUrl = movie.posterUrl,
            shape = MovieShape.md,
            titleStyle = MaterialTheme.typography.labelSmall,
            modifier =
                Modifier
                    .size(
                        width = MovieSize.resultThumbWidth,
                        height = MovieSize.resultThumbHeight,
                    ).sharedPoster(movie.id),
        )
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = movie.genreInfo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = movie.ratingText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
        )
    }
}

@MoviePreviews
@Composable
private fun SearchResultRowPreview() =
    MoviePreview { SearchResultRow(previewMovies[1], onClick = {}, modifier = Modifier.padding(16.dp)) }
