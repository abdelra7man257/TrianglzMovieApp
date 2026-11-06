package com.trianglz.movieapp.designsystem.component.detail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.component.common.toRatingText
import com.trianglz.movieapp.designsystem.modifier.rememberAnimationsEnabled
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews
import com.trianglz.movieapp.designsystem.theme.MovieShape

private const val COUNT_UP_MS = 600

@Composable
fun RatingCard(
    rating: Float,
    votesText: String?,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val shown = remember { Animatable(if (animationsEnabled) 0f else rating) }
    LaunchedEffect(rating) {
        if (animationsEnabled) shown.animateTo(rating, tween(COUNT_UP_MS)) else shown.snapTo(rating)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .clip(MovieShape.xl)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MovieShape.xl)
                .padding(16.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = shown.value.toDouble().toRatingText(),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.detail_out_of_ten),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (votesText != null) {
            Spacer(
                Modifier
                    .padding(horizontal = 14.dp)
                    .width(1.dp)
                    .height(24.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
            Text(
                text = stringResource(R.string.detail_votes, votesText),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@MoviePreviews
@Composable
private fun RatingCardPreview() =
    MoviePreview {
        RatingCard(rating = 7.4f, votesText = "2,140", modifier = Modifier.padding(16.dp))
    }
