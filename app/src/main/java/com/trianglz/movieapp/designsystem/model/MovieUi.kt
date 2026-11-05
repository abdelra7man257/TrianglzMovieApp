package com.trianglz.movieapp.designsystem.model

import androidx.compose.runtime.Stable

/** Display model with preformatted text, so composables contain no formatting logic. */
@Stable
data class MovieUi(
    val id: Int,
    val title: String,
    val yearText: String,
    val ratingText: String,
    val genresText: String,
    val posterUrl: String?,
    val backdropUrl: String?,
) {
    val placeholderColorIndex: Int get() = id
    val rateInfoText: String
        get() =
            listOf(
                ratingText,
                genresText,
                yearText,
            ).filter { it.isNotBlank() }.joinToString(" · ")

    val genreInfo: String get() = listOf(yearText, genresText).filter { it.isNotBlank() }.joinToString(" · ")
}
