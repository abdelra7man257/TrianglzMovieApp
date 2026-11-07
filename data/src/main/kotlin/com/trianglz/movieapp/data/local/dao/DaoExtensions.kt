package com.trianglz.movieapp.data.local.dao

import com.trianglz.movieapp.domain.model.Movie

internal suspend fun MovieDao.updateFrom(movie: Movie): Int =
    updateFields(
        id = movie.id,
        title = movie.title,
        overview = movie.overview,
        posterPath = movie.posterPath,
        releaseYear = movie.releaseYear,
        rating = movie.rating,
    )

internal suspend fun TrendingDao.updateFrom(movie: Movie): Int =
    updateFields(
        id = movie.id,
        title = movie.title,
        posterPath = movie.posterPath,
        releaseYear = movie.releaseYear,
        rating = movie.rating,
    )

internal suspend fun MovieDetailDao.updateFrom(movie: Movie): Int =
    updateFields(
        id = movie.id,
        title = movie.title,
        overview = movie.overview,
        posterPath = movie.posterPath,
        releaseYear = movie.releaseYear,
        rating = movie.rating,
    )
