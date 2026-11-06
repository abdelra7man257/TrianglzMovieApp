package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.MovieDetail

internal fun MovieDto.toEntity(position: Int): MovieEntity =
    MovieEntity(
        id = id,
        position = position,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseYear = parseReleaseYear(releaseDate),
        rating = voteAverage,
    )

internal fun MovieDto.toDomain(): Movie =
    Movie(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        releaseYear = parseReleaseYear(releaseDate),
        rating = voteAverage,
    )

internal fun MovieEntity.toDomain(): Movie =
    Movie(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        releaseYear = releaseYear,
        rating = rating,
    )

internal fun MovieEntity.toPartialDetail(): MovieDetail =
    MovieDetail(
        id = id,
        title = title,
        tagline = null,
        overview = overview,
        genres = emptyList(),
        runtimeMinutes = null,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseYear = releaseYear,
        rating = rating,
        voteCount = null,
        releaseDate = null,
        originalLanguage = null,
        status = null,
        budget = null,
        certification = null,
    )
