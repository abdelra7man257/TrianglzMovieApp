package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.domain.model.Movie

internal fun MovieDto.toEntity(position: Int): MovieEntity =
    MovieEntity(
        id = id,
        position = position,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseYear = releaseDate.toReleaseYear(),
        rating = voteAverage,
    )

internal fun MovieDto.toDomain(): Movie =
    Movie(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        releaseYear = releaseDate.toReleaseYear(),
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
