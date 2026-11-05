package com.trianglz.movieapp.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.trianglz.movieapp.data.local.datasource.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.mapper.toEntity
import com.trianglz.movieapp.data.remote.datasource.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto

@OptIn(ExperimentalPagingApi::class)
internal class MovieRemoteMediator(
    private val remote: MovieRemoteDataSource,
    private val local: MovieLocalDataSource,
) : RemoteMediator<Int, MovieEntity>() {
    override suspend fun initialize(): InitializeAction = InitializeAction.LAUNCH_INITIAL_REFRESH

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, MovieEntity>,
    ): MediatorResult =
        when (loadType) {
            LoadType.REFRESH -> fetch(FIRST_PAGE, clearExisting = true)
            LoadType.PREPEND -> MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> append(state)
        }

    private suspend fun append(state: PagingState<Int, MovieEntity>): MediatorResult {
        val keys =
            state.lastItemOrNull()?.let { local.getRemoteKeys(it.id) }
                ?: return MediatorResult.Success(endOfPaginationReached = false)
        val nextPage = keys.nextPage ?: return MediatorResult.Success(endOfPaginationReached = true)
        return fetch(nextPage, clearExisting = false)
    }

    private suspend fun fetch(
        page: Int,
        clearExisting: Boolean,
    ): MediatorResult =
        remote.getPopularMovies(page).fold(
            onSuccess = { response ->
                store(page, response, clearExisting)
                MediatorResult.Success(endOfPaginationReached = page >= response.totalPages)
            },
            onFailure = { MediatorResult.Error(it) },
        )

    private suspend fun store(
        page: Int,
        response: PagedResponseDto<MovieDto>,
        clearExisting: Boolean,
    ) {
        val nextPage = if (page < response.totalPages) page + 1 else null
        val firstPosition = (page - FIRST_PAGE) * PAGE_SIZE
        val movies = response.results.mapIndexed { index, dto -> dto.toEntity(firstPosition + index) }
        local.storePage(movies, nextPage, clearExisting)
    }
}

internal const val FIRST_PAGE = 1
internal const val PAGE_SIZE = 20
