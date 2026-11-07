package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.local.entity.TrendingEntity
import com.trianglz.movieapp.data.remote.dto.GenreListDto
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
        releaseYear = releaseDate.toReleaseYear(),
        rating = voteAverage,
        genreName = genreName,
    )

internal fun GenreListDto.toNameById(): Map<Int, String> = genres.associate { genre -> genre.id to genre.name }

internal fun MovieDto.primaryGenreName(genreNameById: Map<Int, String>): String? =
    genreIds.firstNotNullOfOrNull { genreId -> genreNameById[genreId] } ?: genreNames.firstOrNull()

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
