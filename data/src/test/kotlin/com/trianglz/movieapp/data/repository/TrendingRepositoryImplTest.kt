package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.local.datasource.contracts.TrendingLocalDataSource
import com.trianglz.movieapp.data.local.entity.TrendingEntity
import com.trianglz.movieapp.data.remote.datasource.contracts.TrendingRemoteDataSource
import com.trianglz.movieapp.data.remote.dto.GenreDto
import com.trianglz.movieapp.data.remote.dto.GenreListDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import com.trianglz.movieapp.domain.error.AppException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class TrendingRepositoryImplTest {
    private val remote = mockk<TrendingRemoteDataSource>()
    private val local = mockk<TrendingLocalDataSource>(relaxed = true)
    private val repository = TrendingRepositoryImpl(remote, local)

    private fun page(count: Int) =
        PagedResponseDto(
            page = 1,
            results =
                List(count) {
                    MovieDto(id = it + 1, title = "M${it + 1}", releaseDate = "2024-01-01", genreIds = listOf(99, 18))
                },
            totalPages = 1,
            totalResults = count,
        )

    private fun stubRemote(
        count: Int = 3,
        genres: Result<GenreListDto> = Result.success(GenreListDto(listOf(GenreDto(18, "Drama")))),
    ) {
        coEvery { remote.getTrendingMovies(any()) } returns Result.success(page(count))
        coEvery { remote.getGenres() } returns genres
    }

    private suspend fun storedRows(): List<TrendingEntity> {
        val rows = slot<List<TrendingEntity>>()
        coVerify { local.replaceAll(capture(rows)) }
        return rows.captured
    }

    @Test
    fun `refresh stores ranked rows with the first known genre name`() =
        runTest {
            stubRemote()

            assertTrue(repository.refreshTrending().isSuccess)

            val rows = storedRows()
            assertEquals(listOf(1, 2, 3), rows.map { it.rank })
            assertEquals(listOf("Drama"), rows.map { it.genreName }.distinct())
            assertEquals(2024, rows.first().releaseYear)
        }

    @Test
    fun `refresh keeps only the top ten`() =
        runTest {
            stubRemote(count = 15)

            repository.refreshTrending()

            assertEquals(10, storedRows().size)
        }

    @Test
    fun `refresh still succeeds without genres`() =
        runTest {
            stubRemote(genres = Result.failure(IOException()))

            assertTrue(repository.refreshTrending().isSuccess)
            assertNull(storedRows().first().genreName)
        }

    @Test
    fun `refresh failure is returned and nothing is stored`() =
        runTest {
            val error = AppException.Network.NoConnection(IOException())
            coEvery { remote.getTrendingMovies(any()) } returns Result.failure(error)

            assertSame(error, repository.refreshTrending().exceptionOrNull())
            coVerify(exactly = 0) { local.replaceAll(any()) }
        }

    @Test
    fun `observeTrending maps stored rows to domain`() =
        runTest {
            val row = TrendingEntity(1, 1, "Title", null, null, 2024, 8.0, "Drama")
            coEvery { local.observeTrending() } returns flowOf(listOf(row))

            val result = repository.observeTrending().first()

            assertEquals("Title", result.single().title)
            assertEquals("Drama", result.single().genreName)
        }
}
