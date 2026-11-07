package com.trianglz.movieapp.domain.model

import java.time.LocalDate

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
    val voteCount: Int?,
    val releaseDate: LocalDate?,
    val originalLanguage: String?,
    val status: String?,
    val budget: Long?,
    val certification: String?,
)
