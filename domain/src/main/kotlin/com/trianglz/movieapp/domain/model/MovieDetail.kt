package com.trianglz.movieapp.domain.model

data class MovieDetail(
    val id: Int,
    val title: String,
    val tagline: String?,
    val overview: String,
    val genres: List<Genre>,
    val runtimeMinutes: Int?,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseYear: Int?,
    val rating: Double,
)
