package com.trianglz.movieapp.feature.movielist

import com.trianglz.movieapp.BuildConfig
import com.trianglz.movieapp.designsystem.component.common.formatRating
import com.trianglz.movieapp.designsystem.model.MovieUi
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.TrendingMovie

private const val POSTER_SIZE = "w342"
private const val BACKDROP_SIZE = "w780"

fun Movie.toUi(): MovieUi =
    MovieUi(
        id = id,
        title = title,
        yearText = releaseYear?.toString().orEmpty(),
        ratingText = rating.formatRating,
        genresText = "",
        posterUrl = posterPath?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$POSTER_SIZE$it" },
        backdropUrl = null,
    )

fun TrendingMovie.toUi(): MovieUi =
    MovieUi(
        id = id,
        title = title,
        yearText = releaseYear?.toString().orEmpty(),
        ratingText = rating.formatRating,
        genresText = genreName.orEmpty(),
        posterUrl = posterPath?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$POSTER_SIZE$it" },
        backdropUrl = backdropPath?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$BACKDROP_SIZE$it" },
    )
