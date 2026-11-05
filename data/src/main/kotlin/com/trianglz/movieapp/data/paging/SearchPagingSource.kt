package com.trianglz.movieapp.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.trianglz.movieapp.data.local.dao.MovieDao
import com.trianglz.movieapp.data.mapper.toDomain
import com.trianglz.movieapp.data.remote.contracts.TmdbApi
import com.trianglz.movieapp.domain.error.AppException
import com.trianglz.movieapp.domain.movie.Movie

internal class SearchPagingSource(
    private val api: TmdbApi,
    private val movieDao: MovieDao,
    private val query: String,
    private val reportOffline: (Boolean) -> Unit,
) : PagingSource<Int, Movie>() {
    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.let { it.prevKey?.plus(1) ?: it.nextKey?.minus(1) }
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: FIRST_PAGE
        return api.searchMovies(query, page).fold(
            onSuccess = { response ->
                if (page == FIRST_PAGE) reportOffline(false)
                LoadResult.Page(
                    data = response.results.map { it.toDomain() },
                    prevKey = null,
                    nextKey = if (page < response.totalPages) page + 1 else null,
                )
            },
            onFailure = { error ->
                if (page == FIRST_PAGE && error is AppException.Network) {
                    loadFromCache()
                } else {
                    LoadResult.Error(error)
                }
            },
        )
    }

    private suspend fun loadFromCache(): LoadResult<Int, Movie> {
        val cached =
            movieDao.searchByTitle(pattern = "%${query.escapeLike()}%", limit = CACHE_LIMIT)
        reportOffline(true)
        return LoadResult.Page(data = cached.map { it.toDomain() }, prevKey = null, nextKey = null)
    }

    private fun String.escapeLike(): String = replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")

    private companion object {
        const val CACHE_LIMIT = 100
    }
}
