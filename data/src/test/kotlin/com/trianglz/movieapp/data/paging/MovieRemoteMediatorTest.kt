package com.trianglz.movieapp.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.InitializeAction
import androidx.paging.RemoteMediator.MediatorResult
import com.trianglz.movieapp.data.local.datasource.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity
import com.trianglz.movieapp.data.remote.datasource.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import com.trianglz.movieapp.domain.error.AppException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalPagingApi::class)
class MovieRemoteMediatorTest {
    private val remote = mockk<MovieRemoteDataSource>()
    private val local = mockk<MovieLocalDataSource>(relaxed = true)
    private val mediator = MovieRemoteMediator(remote, local)

    private fun response(
        page: Int,
        totalPages: Int,
        vararg ids: Int,
    ) = PagedResponseDto(page, ids.map { MovieDto(id = it, title = "Movie $it") }, totalPages, totalPages * PAGE_SIZE)

    private fun stateWithLast(id: Int?): PagingState<Int, MovieEntity> {
        val pages: List<PagingSource.LoadResult.Page<Int, MovieEntity>> =
            if (id == null) {
                emptyList()
            } else {
                listOf(
                    PagingSource.LoadResult.Page(
                        data = listOf(MovieEntity(id, 0, "Movie $id", "", null, null, null, 0.0)),
                        prevKey = null,
                        nextKey = null,
                    ),
                )
            }
        return PagingState(pages, null, PagingConfig(PAGE_SIZE), 0)
    }

    @Test
    fun `always launches an initial refresh`() =
        runTest {
            assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator.initialize())
        }

    @Test
    fun `refresh stores the first page with positions and clears existing rows`() =
        runTest {
            coEvery { remote.getPopularMovies(1) } returns Result.success(response(1, 3, 10, 11))

            val result = mediator.load(LoadType.REFRESH, stateWithLast(null))

            assertTrue(result is MediatorResult.Success)
            assertFalse((result as MediatorResult.Success).endOfPaginationReached)
            coVerify {
                local.storePage(
                    match { it.map { m -> m.id } == listOf(10, 11) && it.map { m -> m.position } == listOf(0, 1) },
                    2,
                    true,
                )
            }
        }

    @Test
    fun `refresh of a single page reaches the end and stores no next page`() =
        runTest {
            coEvery { remote.getPopularMovies(1) } returns Result.success(response(1, 1, 10))

            val result = mediator.load(LoadType.REFRESH, stateWithLast(null))

            assertTrue((result as MediatorResult.Success).endOfPaginationReached)
            coVerify { local.storePage(any(), null, true) }
        }

    @Test
    fun `refresh failure is returned as an error and nothing is stored`() =
        runTest {
            val error = AppException.Network.NoConnection()
            coEvery { remote.getPopularMovies(1) } returns Result.failure(error)

            val result = mediator.load(LoadType.REFRESH, stateWithLast(null))

            assertSame(error, (result as MediatorResult.Error).throwable)
            coVerify(exactly = 0) { local.storePage(any(), any(), any()) }
        }

    @Test
    fun `prepend ends pagination without touching the network`() =
        runTest {
            val result = mediator.load(LoadType.PREPEND, stateWithLast(10))

            assertTrue((result as MediatorResult.Success).endOfPaginationReached)
            coVerify(exactly = 0) { remote.getPopularMovies(any()) }
        }

    @Test
    fun `append fetches the page after the last item and keeps existing rows`() =
        runTest {
            coEvery { local.getRemoteKeys(10) } returns RemoteKeysEntity(10, 2)
            coEvery { remote.getPopularMovies(2) } returns Result.success(response(2, 3, 30, 31))

            val result = mediator.load(LoadType.APPEND, stateWithLast(10))

            assertFalse((result as MediatorResult.Success).endOfPaginationReached)
            coVerify {
                local.storePage(
                    match { it.map { m -> m.position } == listOf(PAGE_SIZE, PAGE_SIZE + 1) },
                    3,
                    false,
                )
            }
        }

    @Test
    fun `append on the last page reaches the end`() =
        runTest {
            coEvery { local.getRemoteKeys(10) } returns RemoteKeysEntity(10, 3)
            coEvery { remote.getPopularMovies(3) } returns Result.success(response(3, 3, 50))

            val result = mediator.load(LoadType.APPEND, stateWithLast(10))

            assertTrue((result as MediatorResult.Success).endOfPaginationReached)
            coVerify { local.storePage(any(), null, false) }
        }

    @Test
    fun `append with no next page ends pagination without a request`() =
        runTest {
            coEvery { local.getRemoteKeys(10) } returns RemoteKeysEntity(10, null)

            val result = mediator.load(LoadType.APPEND, stateWithLast(10))

            assertTrue((result as MediatorResult.Success).endOfPaginationReached)
            coVerify(exactly = 0) { remote.getPopularMovies(any()) }
        }

    @Test
    fun `append with nothing loaded yet does not end pagination`() =
        runTest {
            val result = mediator.load(LoadType.APPEND, stateWithLast(null))

            assertFalse((result as MediatorResult.Success).endOfPaginationReached)
            coVerify(exactly = 0) { remote.getPopularMovies(any()) }
        }

    @Test
    fun `append with missing remote keys does not end pagination`() =
        runTest {
            coEvery { local.getRemoteKeys(10) } returns null

            val result = mediator.load(LoadType.APPEND, stateWithLast(10))

            assertFalse((result as MediatorResult.Success).endOfPaginationReached)
        }

    @Test
    fun `append failure is returned as an error`() =
        runTest {
            val error = AppException.Http.Server(500, "boom")
            coEvery { local.getRemoteKeys(10) } returns RemoteKeysEntity(10, 2)
            coEvery { remote.getPopularMovies(2) } returns Result.failure(error)

            val result = mediator.load(LoadType.APPEND, stateWithLast(10))

            assertSame(error, (result as MediatorResult.Error).throwable)
        }
}
