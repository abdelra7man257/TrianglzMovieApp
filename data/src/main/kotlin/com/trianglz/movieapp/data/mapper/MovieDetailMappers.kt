package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.local.entity.MovieDetailEntity
import com.trianglz.movieapp.data.remote.dto.GenreDto
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.domain.movie.Genre
import com.trianglz.movieapp.domain.movie.MovieDetail
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val genresSerializer = ListSerializer(GenreDto.serializer())
private val lenientJson = Json { ignoreUnknownKeys = true }

internal fun MovieDetailDto.toEntity(language: String): MovieDetailEntity =
    MovieDetailEntity(
        id = id,
        language = language,
        title = title,
        tagline = tagline?.takeIf { it.isNotBlank() },
        overview = overview,
        genresJson = Json.encodeToString(genresSerializer, genres),
        runtimeMinutes = runtime?.takeIf { it > 0 },
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseYear = parseReleaseYear(releaseDate),
        rating = voteAverage,
    )

internal fun MovieDetailEntity.toDomain(): MovieDetail =
    MovieDetail(
        id = id,
        title = title,
        tagline = tagline,
        overview = overview,
        genres = decodeGenres(genresJson),
        runtimeMinutes = runtimeMinutes,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseYear = releaseYear,
        rating = rating,
    )

private fun decodeGenres(genresJson: String): List<Genre> =
    runCatching { lenientJson.decodeFromString(genresSerializer, genresJson) }
        .getOrDefault(emptyList())
        .map { Genre(id = it.id, name = it.name) }
