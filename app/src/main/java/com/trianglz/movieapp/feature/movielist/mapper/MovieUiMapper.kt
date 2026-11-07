package com.trianglz.movieapp.feature.movielist.mapper

import com.trianglz.movieapp.common.extensions.toBackdropUrl
import com.trianglz.movieapp.common.extensions.toPosterUrl
import com.trianglz.movieapp.common.extensions.toRatingText
import com.trianglz.movieapp.designsystem.model.MovieUi
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.TrendingMovie

fun Movie.toUi(): MovieUi =
    MovieUi(
        id = id,
        title = title,
        yearText = releaseYear.asYearText(),
        ratingText = rating.toRatingText(),
        genresText = "",
        posterUrl = posterPath.toPosterUrl(),
        backdropUrl = null,
    )

fun TrendingMovie.toUi(): MovieUi =
    MovieUi(
        id = id,
        title = title,
        yearText = releaseYear.asYearText(),
        ratingText = rating.toRatingText(),
        genresText = genreName.orEmpty(),
        posterUrl = posterPath.toPosterUrl(),
        backdropUrl = backdropPath.toBackdropUrl(),
    )

private fun Int?.asYearText(): String = this?.toString().orEmpty()
