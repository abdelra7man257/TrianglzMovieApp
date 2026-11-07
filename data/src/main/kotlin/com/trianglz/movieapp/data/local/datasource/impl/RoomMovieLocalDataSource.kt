package com.trianglz.movieapp.data.local.datasource.impl

import com.trianglz.movieapp.data.local.dao.MovieDao
import com.trianglz.movieapp.data.local.dao.MoviePageDao
import com.trianglz.movieapp.data.local.dao.RemoteKeysDao
import com.trianglz.movieapp.data.local.dao.updateFrom
import com.trianglz.movieapp.data.local.datasource.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.toLikeContainsPattern
import com.trianglz.movieapp.data.mapper.toRemoteKeys
import com.trianglz.movieapp.domain.model.Movie

internal class RoomMovieLocalDataSource(
    private val movieDao: MovieDao,
    private val moviePageDao: MoviePageDao,
    private val remoteKeysDao: RemoteKeysDao,
) : MovieLocalDataSource {
    override fun pagingSource() = movieDao.pagingSource()

    override fun observeMovie(id: Int) = movieDao.observeById(id)

    override suspend fun searchByTitle(
        query: String,
        limit: Int,
    ) = movieDao.searchByTitle(pattern = query.toLikeContainsPattern(), limit = limit)

    override suspend fun update(movie: Movie) = movieDao.updateFrom(movie) > 0

    override suspend fun getRemoteKeys(movieId: Int) = remoteKeysDao.getByMovieId(movieId)

    override suspend fun storePage(
        movies: List<MovieEntity>,
        nextPage: Int?,
        clearExisting: Boolean,
    ) {
        val keys = movies.toRemoteKeys(nextPage)
        if (clearExisting) {
            moviePageDao.clearAndReplacePage(movies, keys)
        } else {
            moviePageDao.appendPage(movies, keys)
        }
    }
}
