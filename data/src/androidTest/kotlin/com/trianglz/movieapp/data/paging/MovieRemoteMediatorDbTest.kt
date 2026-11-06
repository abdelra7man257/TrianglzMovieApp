package com.trianglz.movieapp.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.MediatorResult
import com.trianglz.movieapp.data.local.database.AppDatabase
import com.trianglz.movieapp.data.local.datasource.impl.RoomMovieLocalDataSource
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.inMemoryDatabase
import com.trianglz.movieapp.data.remote.datasource.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import com.trianglz.movieapp.domain.error.AppException
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalPagingApi::class)
class MovieRemoteMediatorDbTest {
    private lateinit var db: AppDatabase
    private lateinit var local: RoomMovieLocalDataSource
    private val pages = mutableMapOf<Int, Result<PagedResponseDto<MovieDto>>>()
    private val requested = mutableListOf<Int>()

    private val remote =
        object : MovieRemoteDataSource {
            override suspend fun getPopularMovies(page: Int): Result<PagedResponseDto<MovieDto>> {
                requested += page
                return pages.getValue(page)
            }

            override suspend fun searchMovies(
                query: String,
                page: Int,
            ): Result<PagedResponseDto<MovieDto>> = error("not used")

            override suspend fun getMovieDetail(id: Int): Result<MovieDetailDto> = error("not used")
        }

    @Before
    fun setUp() {
        db = inMemoryDatabase()
        local = RoomMovieLocalDataSource(db.movieDao(), db.moviePageDao(), db.remoteKeysDao())
    }

    @After
    fun tearDown() = db.close()

    private fun page(
        number: Int,
        totalPages: Int,
        vararg ids: Int,
    ) = Result.success(
        PagedResponseDto(number, ids.map { MovieDto(id = it, title = "Movie $it") }, totalPages, totalPages * 20),
    )

    private suspend fun storedIds(): List<Int> {
        val result = local.pagingSource().load(PagingSource.LoadParams.Refresh(null, 100, false))
        return (result as PagingSource.LoadResult.Page).data.map { it.id }
    }

    private suspend fun stateEndingAt(id: Int): PagingState<Int, MovieEntity> {
        val last =
            (
                local.pagingSource().load(
                    PagingSource.LoadParams.Refresh(null, 100, false),
                ) as PagingSource.LoadResult.Page
            ).data
                .first { it.id == id }
        return PagingState(
            listOf(PagingSource.LoadResult.Page(listOf(last), null, null)),
            null,
            PagingConfig(20),
            0,
        )
    }

    private val emptyState = PagingState<Int, MovieEntity>(emptyList(), null, PagingConfig(20), 0)

    @Test
    fun refresh_fills_the_database_and_reports_more_pages() =
        runTest {
            pages[1] = page(1, 2, 1, 2)
            val mediator = MovieRemoteMediator(remote, local)

            val result = mediator.load(LoadType.REFRESH, emptyState)

            assertFalse((result as MediatorResult.Success).endOfPaginationReached)
            assertEquals(listOf(1, 2), storedIds())
            assertEquals(2, local.getRemoteKeys(1)?.nextPage)
        }

    @Test
    fun append_adds_the_next_page_after_the_existing_rows() =
        runTest {
            pages[1] = page(1, 2, 1, 2)
            pages[2] = page(2, 2, 3, 4)
            val mediator = MovieRemoteMediator(remote, local)
            mediator.load(LoadType.REFRESH, emptyState)

            val result = mediator.load(LoadType.APPEND, stateEndingAt(2))

            assertTrue((result as MediatorResult.Success).endOfPaginationReached)
            assertEquals(listOf(1, 2, 3, 4), storedIds())
            assertEquals(listOf(1, 2), requested)
        }

    @Test
    fun a_second_refresh_replaces_the_cached_list() =
        runTest {
            pages[1] = page(1, 1, 1, 2)
            val mediator = MovieRemoteMediator(remote, local)
            mediator.load(LoadType.REFRESH, emptyState)

            pages[1] = page(1, 1, 9)
            mediator.load(LoadType.REFRESH, emptyState)

            assertEquals(listOf(9), storedIds())
        }

    @Test
    fun a_failed_refresh_keeps_the_cached_list() =
        runTest {
            pages[1] = page(1, 1, 1, 2)
            val mediator = MovieRemoteMediator(remote, local)
            mediator.load(LoadType.REFRESH, emptyState)

            val error = AppException.Network.NoConnection()
            pages[1] = Result.failure(error)
            val result = mediator.load(LoadType.REFRESH, emptyState)

            assertSame(error, (result as MediatorResult.Error).throwable)
            assertEquals(listOf(1, 2), storedIds())
        }

    @Test
    fun a_failed_append_keeps_the_rows_and_stays_retryable() =
        runTest {
            pages[1] = page(1, 2, 1, 2)
            val mediator = MovieRemoteMediator(remote, local)
            mediator.load(LoadType.REFRESH, emptyState)

            pages[2] = Result.failure(AppException.Network.Timeout())
            assertTrue(mediator.load(LoadType.APPEND, stateEndingAt(2)) is MediatorResult.Error)
            assertEquals(listOf(1, 2), storedIds())

            pages[2] = page(2, 2, 3)
            val retry = mediator.load(LoadType.APPEND, stateEndingAt(2))

            assertTrue((retry as MediatorResult.Success).endOfPaginationReached)
            assertEquals(listOf(1, 2, 3), storedIds())
        }
}
