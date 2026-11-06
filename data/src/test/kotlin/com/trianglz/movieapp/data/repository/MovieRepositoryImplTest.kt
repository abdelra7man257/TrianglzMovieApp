package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.local.datasource.contracts.MovieDetailLocalDataSource
import com.trianglz.movieapp.data.local.datasource.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.local.entity.MovieDetailEntity
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.remote.datasource.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.domain.error.AppException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MovieRepositoryImplTest {
    private val remote = mockk<MovieRemoteDataSource>()
    private val local = mockk<MovieLocalDataSource>()
    private val detailLocal = mockk<MovieDetailLocalDataSource>(relaxed = true)
    private val repository = MovieRepositoryImpl(remote, local, detailLocal)

    private val listRow = MovieEntity(1, 0, "From list", "Overview", null, null, 2024, 7.0)
    private val detailRow =
        MovieDetailEntity(
            1,
            "From detail",
            null,
            "Overview",
            "[]",
            90,
            null,
            null,
            2024,
            7.0,
            10,
            null,
            null,
            null,
            null,
            null,
        )

    @Test
    fun `refreshMovieDetail stores the fetched detail`() =
        runTest {
            coEvery { remote.getMovieDetail(1) } returns Result.success(MovieDetailDto(id = 1, title = "Title"))

            assertTrue(repository.refreshMovieDetail(1).isSuccess)

            coVerify(exactly = 1) { detailLocal.upsertDetail(match { it.id == 1 && it.title == "Title" }) }
        }

    @Test
    fun `refreshMovieDetail failure is returned and nothing is stored`() =
        runTest {
            val error = AppException.Network.Timeout(IOException())
            coEvery { remote.getMovieDetail(1) } returns Result.failure(error)

            assertSame(error, repository.refreshMovieDetail(1).exceptionOrNull())
            coVerify(exactly = 0) { detailLocal.upsertDetail(any()) }
        }

    @Test
    fun `observeMovieDetail prefers the full detail over the list row`() =
        runTest {
            every { detailLocal.observeDetail(1) } returns flowOf(detailRow)
            every { local.observeMovie(1) } returns flowOf(listRow)

            assertEquals("From detail", repository.observeMovieDetail(1).first()?.title)
        }

    @Test
    fun `observeMovieDetail falls back to the list row`() =
        runTest {
            every { detailLocal.observeDetail(1) } returns flowOf(null)
            every { local.observeMovie(1) } returns flowOf(listRow)

            assertEquals("From list", repository.observeMovieDetail(1).first()?.title)
        }

    @Test
    fun `observeMovieDetail is null when nothing is cached`() =
        runTest {
            every { detailLocal.observeDetail(1) } returns flowOf(null)
            every { local.observeMovie(1) } returns flowOf(null)

            assertNull(repository.observeMovieDetail(1).first())
        }

    @Test
    fun `search state starts online with unknown total`() {
        assertEquals(false, repository.isOfflineSearchResults.value)
        assertNull(repository.searchTotalResults.value)
    }
}
