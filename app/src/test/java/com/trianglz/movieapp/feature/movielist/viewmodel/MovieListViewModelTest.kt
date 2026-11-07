package com.trianglz.movieapp.feature.movielist.viewmodel

import androidx.paging.PagingData
import app.cash.turbine.test
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.usecase.movie.GetMoviesUseCase
import com.trianglz.movieapp.domain.usecase.trending.ObserveTrendingUseCase
import com.trianglz.movieapp.domain.usecase.trending.RefreshTrendingUseCase
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiAction
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiEvent
import com.trianglz.movieapp.testing.MainDispatcherRule
import com.trianglz.movieapp.testing.trendingMovie
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MovieListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val trending = MutableStateFlow(emptyList<com.trianglz.movieapp.domain.model.TrendingMovie>())
    private val getMovies = mockk<GetMoviesUseCase> { every { this@mockk() } returns flowOf(PagingData.empty<Movie>()) }
    private val observeTrending = mockk<ObserveTrendingUseCase> { every { this@mockk() } returns trending }
    private val refreshTrending =
        mockk<RefreshTrendingUseCase> { coEvery { this@mockk() } returns Result.success(Unit) }

    private fun viewModel() = MovieListViewModel(getMovies, observeTrending, refreshTrending)

    @Test
    fun `trending loading stays true until the refresh completes`() =
        runTest {
            val gate = CompletableDeferred<Result<Unit>>()
            coEvery { refreshTrending() } coAnswers { gate.await() }

            val viewModel = viewModel()
            assertTrue(viewModel.uiState.value.isTrendingLoading)

            gate.complete(Result.success(Unit))
            assertFalse(viewModel.uiState.value.isTrendingLoading)
        }

    @Test
    fun `trending loading ends even when the refresh fails`() =
        runTest {
            coEvery { refreshTrending() } returns Result.failure(RuntimeException())

            assertFalse(viewModel().uiState.value.isTrendingLoading)
        }

    @Test
    fun `trending movies are exposed in the state`() =
        runTest {
            val viewModel = viewModel()
            val items = listOf(trendingMovie(1), trendingMovie(2))

            trending.value = items

            assertEquals(items, viewModel.uiState.value.trending)
        }

    @Test
    fun `Refresh triggers another trending refresh`() =
        runTest {
            val viewModel = viewModel()

            viewModel.onAction(MovieListUiAction.Refresh)

            coVerify(exactly = 2) { refreshTrending() }
        }

    @Test
    fun `MovieClicked emits NavigateToDetail`() =
        runTest {
            val viewModel = viewModel()
            viewModel.events.test {
                viewModel.onAction(MovieListUiAction.MovieClicked(42))

                assertEquals(MovieListUiEvent.NavigateToDetail(42), awaitItem())
            }
        }

    @Test
    fun `SearchClicked emits NavigateToSearch`() =
        runTest {
            val viewModel = viewModel()
            viewModel.events.test {
                viewModel.onAction(MovieListUiAction.SearchClicked)

                assertEquals(MovieListUiEvent.NavigateToSearch, awaitItem())
            }
        }
}
