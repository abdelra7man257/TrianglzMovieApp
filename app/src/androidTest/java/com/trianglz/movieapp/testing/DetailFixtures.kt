package com.trianglz.movieapp.testing

import com.trianglz.movieapp.domain.model.Genre
import com.trianglz.movieapp.domain.model.MovieDetail

fun movieDetail(
    id: Int = 1,
    tagline: String? = "A tagline",
    overview: String = "A long overview of the movie.",
) = MovieDetail(
    id = id,
    title = "Title $id",
    tagline = tagline,
    overview = overview,
    genres = listOf(Genre(1, "Action"), Genre(2, "Drama")),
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
