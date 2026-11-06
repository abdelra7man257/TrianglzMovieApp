package com.trianglz.movieapp.feature.movielist

import com.trianglz.movieapp.common.image.backdropUrl
import com.trianglz.movieapp.common.image.posterUrl
import com.trianglz.movieapp.designsystem.component.common.formatRating
import com.trianglz.movieapp.designsystem.model.MovieUi
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.TrendingMovie

fun Movie.toUi(): MovieUi =
    MovieUi(
        id = id,
        title = title,
        yearText = releaseYear?.toString().orEmpty(),
        ratingText = rating.formatRating,
        genresText = "",
        posterUrl = posterUrl(posterPath),
        backdropUrl = null,
    )

fun TrendingMovie.toUi(): MovieUi =
    MovieUi(
        id = id,
        title = title,
        yearText = releaseYear?.toString().orEmpty(),
        ratingText = rating.formatRating,
        genresText = genreName.orEmpty(),
        posterUrl = posterUrl(posterPath),
        backdropUrl = backdropUrl(backdropPath),
    )
