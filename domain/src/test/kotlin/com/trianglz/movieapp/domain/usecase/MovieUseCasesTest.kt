package com.trianglz.movieapp.domain.usecase

import androidx.paging.PagingData
import app.cash.turbine.test
import com.trianglz.movieapp.domain.error.AppException
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.domain.repository.MovieRepository
import com.trianglz.movieapp.domain.usecase.movie.GetMoviesUseCase
import com.trianglz.movieapp.domain.usecase.movie.ObserveMovieDetailUseCase
import com.trianglz.movieapp.domain.usecase.movie.RefreshMovieDetailUseCase
import com.trianglz.movieapp.domain.usecase.search.ObserveOfflineSearchUseCase
import com.trianglz.movieapp.domain.usecase.search.ObserveSearchTotalResultsUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MovieUseCasesTest {
    private val repository = mockk<MovieRepository>()

    @Test
    fun `GetMovies exposes the repository paging flow`() {
        val flow = flowOf(PagingData.empty<Movie>())
        every { repository.getMovies() } returns flow

        assertSame(flow, GetMoviesUseCase(repository)())
    }

    @Test
    fun `ObserveMovieDetail emits the detail for the requested id`() =
        runTest {
            val detail = mockk<MovieDetail>()
            every { repository.observeMovieDetail(7) } returns flowOf(null, detail)

            ObserveMovieDetailUseCase(repository)(7).test {
                assertEquals(null, awaitItem())
                assertSame(detail, awaitItem())
                awaitComplete()
            }
        }

    @Test
    fun `RefreshMovieDetail returns success from the repository`() =
        runTest {
            coEvery { repository.refreshMovieDetail(7) } returns Result.success(Unit)

            assertTrue(RefreshMovieDetailUseCase(repository)(7).isSuccess)
        }

    @Test
    fun `RefreshMovieDetail propagates the repository failure`() =
        runTest {
            val error = AppException.Network.NoConnection(IOException())
            coEvery { repository.refreshMovieDetail(7) } returns Result.failure(error)

            assertSame(error, RefreshMovieDetailUseCase(repository)(7).exceptionOrNull())
        }

    @Test
    fun `search state use cases expose the repository state flows`() {
        val offline = MutableStateFlow(true)
        val total = MutableStateFlow<Int?>(42)
        every { repository.isOfflineSearchResults } returns offline
        every { repository.searchTotalResults } returns total

        assertSame(offline, ObserveOfflineSearchUseCase(repository)())
        assertSame(total, ObserveSearchTotalResultsUseCase(repository)())
    }
}
