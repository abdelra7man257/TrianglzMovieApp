package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.local.entity.MovieDetailEntity
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.remote.api.TmdbQueryValue
import com.trianglz.movieapp.data.remote.dto.GenreDto
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.domain.model.Genre
import com.trianglz.movieapp.domain.model.MovieDetail
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val genresSerializer = ListSerializer(GenreDto.serializer())
private val lenientJson = Json { ignoreUnknownKeys = true }

internal fun MovieDetailDto.toEntity(): MovieDetailEntity =
    MovieDetailEntity(
        id = id,
        title = title,
        tagline = tagline?.takeIf { it.isNotBlank() },
        overview = overview,
        genresJson = Json.encodeToString(genresSerializer, genres),
        runtimeMinutes = runtime?.takeIf { it > 0 },
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseYear = releaseDate.toReleaseYear(),
        rating = voteAverage,
        voteCount = voteCount,
        releaseDate = releaseDate?.takeIf { it.isNotBlank() },
        originalLanguage = originalLanguage?.takeIf { it.isNotBlank() },
        status = status?.takeIf { it.isNotBlank() },
        budget = budget.takeIf { it > 0 },
        certification = usCertification(),
    )

internal fun MovieDetailEntity.toDomain(): MovieDetail =
    MovieDetail(
        id = id,
        title = title,
        tagline = tagline,
        overview = overview,
        genres = genresJson.toGenres(),
        runtimeMinutes = runtimeMinutes,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseYear = releaseYear,
        rating = rating,
        voteCount = voteCount,
        releaseDate = releaseDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        originalLanguage = originalLanguage,
        status = status,
        budget = budget,
        certification = certification,
    )

private fun MovieDetailDto.usCertification(): String? =
    releaseDates
        ?.results
        ?.firstOrNull { it.country == TmdbQueryValue.CERTIFICATION_COUNTRY }
        ?.releaseDates
        ?.map { it.certification.trim() }
        ?.firstOrNull { it.isNotEmpty() }

private fun String.toGenres(): List<Genre> =
    runCatching { lenientJson.decodeFromString(genresSerializer, this) }
        .getOrDefault(emptyList())
        .map { Genre(id = it.id, name = it.name) }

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
