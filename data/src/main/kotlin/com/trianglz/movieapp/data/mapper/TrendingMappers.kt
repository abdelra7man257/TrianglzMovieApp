package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.local.entity.TrendingEntity
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.domain.model.TrendingMovie

internal fun MovieDto.toTrendingEntity(
    rank: Int,
    genreName: String?,
): TrendingEntity =
    TrendingEntity(
        id = id,
        rank = rank,
        title = title,
        backdropPath = backdropPath,
        posterPath = posterPath,
        releaseYear = parseReleaseYear(releaseDate),
        rating = voteAverage,
        genreName = genreName,
    )

internal fun TrendingEntity.toDomain(): TrendingMovie =
    TrendingMovie(
        id = id,
        title = title,
        backdropPath = backdropPath,
        posterPath = posterPath,
        releaseYear = releaseYear,
        rating = rating,
        genreName = genreName,
    )
