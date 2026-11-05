package com.trianglz.movieapp.domain.model

data class TrendingMovie(
    val id: Int,
    val title: String,
    val backdropPath: String?,
    val posterPath: String?,
    val releaseYear: Int?,
    val rating: Double,
    val genreName: String?,
)
