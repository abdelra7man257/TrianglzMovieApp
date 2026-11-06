package com.trianglz.movieapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailDto(
    val id: Int,
    val title: String,
    val overview: String = "",
    val tagline: String? = null,
    val runtime: Int? = null,
    val genres: List<GenreDto> = emptyList(),
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Int = 0,
    @SerialName("original_language") val originalLanguage: String? = null,
    val status: String? = null,
    val budget: Long = 0,
    @SerialName("release_dates") val releaseDates: ReleaseDatesDto? = null,
)

@Serializable
data class ReleaseDatesDto(
    val results: List<CountryReleaseDatesDto> = emptyList(),
)

@Serializable
data class CountryReleaseDatesDto(
    @SerialName("iso_3166_1") val country: String,
    @SerialName("release_dates") val releaseDates: List<ReleaseDateDto> = emptyList(),
)

@Serializable
data class ReleaseDateDto(
    val certification: String = "",
)

@Serializable
data class GenreListDto(
    val genres: List<GenreDto> = emptyList(),
)

@Serializable
data class GenreDto(
    val id: Int,
    val name: String,
)
