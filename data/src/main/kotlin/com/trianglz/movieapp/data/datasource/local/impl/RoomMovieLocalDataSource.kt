package com.trianglz.movieapp.data.datasource.local.impl

import androidx.room.withTransaction
import com.trianglz.movieapp.data.datasource.local.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.local.AppDatabase
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity

internal class RoomMovieLocalDataSource(
    private val database: AppDatabase,
) : MovieLocalDataSource {
    private val movieDao = database.movieDao()
    private val remoteKeysDao = database.remoteKeysDao()

    override fun pagingSource() = movieDao.pagingSource()

    override fun observeMovie(id: Int) = movieDao.observeById(id)

    override suspend fun searchByTitle(
        query: String,
        limit: Int,
    ) = movieDao.searchByTitle(pattern = "%${query.escapeLike()}%", limit = limit)

    override suspend fun getRemoteKeys(movieId: Int) = remoteKeysDao.getByMovieId(movieId)

    override suspend fun storePage(
        movies: List<MovieEntity>,
        nextPage: Int?,
        clearExisting: Boolean,
    ) {
        val keys = movies.map { RemoteKeysEntity(movieId = it.id, nextPage = nextPage) }
        database.withTransaction {
            if (clearExisting) {
                remoteKeysDao.clearAll()
                movieDao.clearAll()
            }
            movieDao.insertAll(movies)
            remoteKeysDao.upsertAll(keys)
        }
    }

    private fun String.escapeLike(): String = replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
