package com.trianglz.movieapp.data.paging

import androidx.paging.PagingSource
import com.trianglz.movieapp.data.local.datasource.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.remote.datasource.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import com.trianglz.movieapp.domain.error.AppException
import com.trianglz.movieapp.domain.model.SearchSummary
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SearchPagingSourceTest {
    private val remote = mockk<MovieRemoteDataSource>()
    private val local = mockk<MovieLocalDataSource>()
    private val summaries = mutableListOf<SearchSummary>()
    private val source = SearchPagingSource(remote, local, "dune") { summary -> summaries += summary }

    private fun params(key: Int?) = PagingSource.LoadParams.Refresh(key, 20, false)

    private fun response(
        page: Int,
        totalPages: Int,
        totalResults: Int = 40,
    ) = PagedResponseDto(page, listOf(MovieDto(id = page, title = "Dune $page")), totalPages, totalResults)

    @Test
    fun `first page loads online results, reports the total and links the next page`() =
        runTest {
            coEvery { remote.searchMovies("dune", 1) } returns Result.success(response(1, 2))

            val page = source.load(params(null)) as PagingSource.LoadResult.Page

            assertEquals(listOf("Dune 1"), page.data.map { it.title })
            assertEquals(2, page.nextKey)
            assertNull(page.prevKey)
            assertEquals(listOf(SearchSummary(40, isOffline = false)), summaries)
        }

    @Test
    fun `last page has no next key and does not report again`() =
        runTest {
            coEvery { remote.searchMovies("dune", 2) } returns Result.success(response(2, 2))

            val page = source.load(params(2)) as PagingSource.LoadResult.Page

            assertNull(page.nextKey)
            assertTrue(summaries.isEmpty())
        }

    @Test
    fun `no connection on the first page falls back to the cache`() =
        runTest {
            coEvery { remote.searchMovies("dune", 1) } returns
                Result.failure(AppException.Network.NoConnection(IOException()))
            coEvery { local.searchByTitle("dune", 100) } returns
                listOf(MovieEntity(7, 0, "Dune cached", "", null, null, 2021, 8.0))

            val page = source.load(params(null)) as PagingSource.LoadResult.Page

            assertEquals(listOf("Dune cached"), page.data.map { it.title })
            assertNull(page.nextKey)
            assertEquals(listOf(SearchSummary(1, isOffline = true)), summaries)
        }

    @Test
    fun `timeout on the first page falls back to the cache`() =
        runTest {
            coEvery { remote.searchMovies("dune", 1) } returns
                Result.failure(AppException.Network.Timeout(IOException()))
            coEvery { local.searchByTitle("dune", 100) } returns
                listOf(MovieEntity(7, 0, "Dune cached", "", null, null, 2021, 8.0))

            val page = source.load(params(null)) as PagingSource.LoadResult.Page

            assertEquals(listOf("Dune cached"), page.data.map { it.title })
            assertEquals(listOf(SearchSummary(1, isOffline = true)), summaries)
        }

    @Test
    fun `no connection with nothing cached is an error, not an empty result`() =
        runTest {
            val error = AppException.Network.NoConnection(IOException())
            coEvery { remote.searchMovies("dune", 1) } returns Result.failure(error)
            coEvery { local.searchByTitle("dune", 100) } returns emptyList()

            val result = source.load(params(null)) as PagingSource.LoadResult.Error

            assertSame(error, result.throwable)
            assertTrue(summaries.isEmpty())
        }

    @Test
    fun `timeout with nothing cached is an error, not an empty result`() =
        runTest {
            val error = AppException.Network.Timeout(IOException())
            coEvery { remote.searchMovies("dune", 1) } returns Result.failure(error)
            coEvery { local.searchByTitle("dune", 100) } returns emptyList()

            val result = source.load(params(null)) as PagingSource.LoadResult.Error

            assertSame(error, result.throwable)
        }

    @Test
    fun `network failure on a later page is an error, not a fallback`() =
        runTest {
            val error = AppException.Network.NoConnection(IOException())
            coEvery { remote.searchMovies("dune", 2) } returns Result.failure(error)

            val result = source.load(params(2)) as PagingSource.LoadResult.Error

            assertSame(error, result.throwable)
            coVerify(exactly = 0) { local.searchByTitle(any(), any()) }
        }

    @Test
    fun `unauthorized and server errors are not masked by the cache`() =
        runTest {
            listOf<AppException>(
                AppException.Http.Unauthorized("no key"),
                AppException.Http.Server(500, "boom"),
                AppException.Serialization(),
            ).forEach { error ->
                coEvery { remote.searchMovies("dune", 1) } returns Result.failure(error)

                val result = source.load(params(null)) as PagingSource.LoadResult.Error

                assertSame(error, result.throwable)
            }
            coVerify(exactly = 0) { local.searchByTitle(any(), any()) }
            assertTrue(summaries.isEmpty())
        }
}
