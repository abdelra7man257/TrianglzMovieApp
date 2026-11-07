package com.trianglz.movieapp.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val releaseYear: Int?,
    val rating: Double,
)
