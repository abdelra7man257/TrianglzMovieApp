package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.remote.dto.CustomTrianglzApiMovieDto
import com.trianglz.movieapp.data.remote.dto.GenreDto
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto

internal fun CustomTrianglzApiMovieDto.toDetailDto(): MovieDetailDto =
    MovieDetailDto(
        id = id,
        title = title,
        overview = overview,
        genres = genres.mapIndexed { index, genreName -> GenreDto(id = index + 1, name = genreName) },
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
    )
