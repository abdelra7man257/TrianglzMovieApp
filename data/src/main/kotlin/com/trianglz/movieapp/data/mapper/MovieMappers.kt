package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity
import com.trianglz.movieapp.data.paging.FIRST_PAGE
import com.trianglz.movieapp.data.paging.PAGE_SIZE
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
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

internal fun PagedResponseDto<MovieDto>.toEntities(page: Int): List<MovieEntity> {
    val firstPosition = (page - FIRST_PAGE) * PAGE_SIZE
    return results.mapIndexed { index, movieDto -> movieDto.toEntity(firstPosition + index) }
}

internal fun List<MovieEntity>.toRemoteKeys(nextPage: Int?): List<RemoteKeysEntity> =
    map { movie -> RemoteKeysEntity(movieId = movie.id, nextPage = nextPage) }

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
