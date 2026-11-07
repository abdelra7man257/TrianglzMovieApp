package com.trianglz.movieapp.feature.moviedetail.display

import androidx.compose.runtime.Stable
import com.trianglz.movieapp.designsystem.component.detail.InfoItem

@Stable
data class MovieDetailDisplay(
    val title: String,
    val metaText: String,
    val certification: String?,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Float,
    val votesText: String?,
    val tagline: String?,
    val genres: List<String>,
    val overview: String,
    val infoItems: List<InfoItem>,
)
