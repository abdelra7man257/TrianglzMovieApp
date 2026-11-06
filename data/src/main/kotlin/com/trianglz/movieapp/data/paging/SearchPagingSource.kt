package com.trianglz.movieapp.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.trianglz.movieapp.data.local.datasource.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.mapper.toDomain
import com.trianglz.movieapp.data.remote.datasource.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.domain.error.AppException
import com.trianglz.movieapp.domain.model.Movie

internal class SearchPagingSource(
    private val remote: MovieRemoteDataSource,
    private val local: MovieLocalDataSource,
    private val query: String,
    private val report: (isOffline: Boolean, totalResults: Int?) -> Unit,
) : PagingSource<Int, Movie>() {
    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.let { it.prevKey?.plus(1) ?: it.nextKey?.minus(1) }
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: FIRST_PAGE
        return remote.searchMovies(query, page).fold(
            onSuccess = { response ->
                if (page == FIRST_PAGE) report(false, response.totalResults)
                LoadResult.Page(
                    data = response.results.map { it.toDomain() },
                    prevKey = null,
                    nextKey = if (page < response.totalPages) page + 1 else null,
                )
            },
            onFailure = { error ->
                if (page == FIRST_PAGE && error is AppException.Network) {
                    loadFromCache(error)
                } else {
                    LoadResult.Error(error)
                }
            },
        )
    }

    private suspend fun loadFromCache(networkError: Throwable): LoadResult<Int, Movie> {
        val cached = local.searchByTitle(query, CACHE_LIMIT)
        if (cached.isEmpty()) return LoadResult.Error(networkError)
        report(true, cached.size)
        return LoadResult.Page(data = cached.map { it.toDomain() }, prevKey = null, nextKey = null)
    }

    private companion object {
        const val CACHE_LIMIT = 100
    }
}
