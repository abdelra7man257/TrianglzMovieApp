package com.trianglz.movieapp.data.local.datasource.impl

import com.trianglz.movieapp.data.local.dao.MovieDao
import com.trianglz.movieapp.data.local.dao.MoviePageDao
import com.trianglz.movieapp.data.local.dao.RemoteKeysDao
import com.trianglz.movieapp.data.local.datasource.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity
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
    ) = movieDao.searchByTitle(pattern = "%${query.escapeLike()}%", limit = limit)

    override suspend fun update(movie: Movie) =
        movieDao.updateFields(
            id = movie.id,
            title = movie.title,
            overview = movie.overview,
            posterPath = movie.posterPath,
            releaseYear = movie.releaseYear,
            rating = movie.rating,
        ) > 0

    override suspend fun getRemoteKeys(movieId: Int) = remoteKeysDao.getByMovieId(movieId)

    override suspend fun storePage(
        movies: List<MovieEntity>,
        nextPage: Int?,
        clearExisting: Boolean,
    ) {
        val keys = movies.map { RemoteKeysEntity(movieId = it.id, nextPage = nextPage) }
        moviePageDao.replacePage(movies, keys, clearExisting)
    }

    private fun String.escapeLike(): String = replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
