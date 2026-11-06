package com.trianglz.movieapp.testing

import com.trianglz.movieapp.domain.model.Genre
import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.domain.model.TrendingMovie

fun movieDetail(id: Int = 1) =
    MovieDetail(
        id = id,
        title = "Title $id",
        tagline = null,
        overview = "Overview",
        genres = listOf(Genre(1, "Action")),
        runtimeMinutes = 120,
        posterPath = null,
        backdropPath = null,
        releaseYear = 2024,
        rating = 7.5,
        voteCount = 100,
        releaseDate = null,
        originalLanguage = "en",
        status = "Released",
        budget = null,
        certification = null,
    )

fun trendingMovie(id: Int = 1) =
    TrendingMovie(
        id = id,
        title = "Trending $id",
        backdropPath = null,
        posterPath = null,
        releaseYear = 2024,
        rating = 8.0,
        genreName = "Drama",
    )
