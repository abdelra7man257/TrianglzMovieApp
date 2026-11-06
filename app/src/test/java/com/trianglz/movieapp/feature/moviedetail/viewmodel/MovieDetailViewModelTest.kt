package com.trianglz.movieapp.feature.moviedetail.viewmodel

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.component.feedback.SnackbarType
import com.trianglz.movieapp.domain.error.AppException
import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.domain.usecase.movie.ObserveMovieDetailUseCase
import com.trianglz.movieapp.domain.usecase.movie.RefreshMovieDetailUseCase
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiAction
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiEvent
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiState
import com.trianglz.movieapp.testing.MainDispatcherRule
import com.trianglz.movieapp.testing.movieDetail
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MovieDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val movieId = 7
    private val detail = MutableSharedFlow<MovieDetail?>(replay = 1)
    private val observeDetail = mockk<ObserveMovieDetailUseCase> { every { this@mockk(movieId) } returns detail }
    private val refreshDetail =
        mockk<RefreshMovieDetailUseCase> {
            coEvery { this@mockk(movieId) } returns
                Result.success(Unit)
        }

    private val offline = AppException.Network.NoConnection(IOException())

    private fun viewModel() =
        MovieDetailViewModel(SavedStateHandle(mapOf("id" to movieId)), observeDetail, refreshDetail)

    @Test
    fun `starts in Loading while nothing is cached and the refresh is pending`() =
        runTest {
            coEvery { refreshDetail(movieId) } coAnswers { CompletableDeferred<Result<Unit>>().await() }

            assertEquals(MovieDetailUiState.Loading, viewModel().uiState.value)
        }

    @Test
    fun `shows cached content as refreshing then settles when the refresh succeeds`() =
        runTest {
            val gate = CompletableDeferred<Result<Unit>>()
            coEvery { refreshDetail(movieId) } coAnswers { gate.await() }
            val viewModel = viewModel()

            detail.emit(movieDetail(movieId))
            assertEquals(MovieDetailUiState.Content(movieDetail(movieId), isRefreshing = true), viewModel.uiState.value)

            gate.complete(Result.success(Unit))
            assertEquals(
                MovieDetailUiState.Content(movieDetail(movieId), isRefreshing = false),
                viewModel.uiState.value,
            )
        }

    @Test
    fun `refresh failure without cached content shows the error state`() =
        runTest {
            coEvery { refreshDetail(movieId) } returns Result.failure(offline)

            assertEquals(MovieDetailUiState.Error(R.string.error_no_internet_title), viewModel().uiState.value)
        }

    @Test
    fun `error from an early failed refresh is reported once content arrives`() =
        runTest {
            coEvery { refreshDetail(movieId) } returns Result.failure(offline)
            val viewModel = viewModel()

            viewModel.events.test {
                detail.emit(movieDetail(movieId))

                assertEquals(
                    MovieDetailUiEvent.ShowError(R.string.error_no_internet_title, SnackbarType.OFFLINE),
                    awaitItem(),
                )
            }
            assertEquals(
                MovieDetailUiState.Content(movieDetail(movieId), isRefreshing = false),
                viewModel.uiState.value,
            )
        }

    @Test
    fun `refresh failure with cached content keeps the content and emits ShowError`() =
        runTest {
            detail.emit(movieDetail(movieId))
            coEvery { refreshDetail(movieId) } returns Result.failure(AppException.Network.Timeout(IOException()))
            val viewModel = viewModel()

            viewModel.events.test {
                assertEquals(
                    MovieDetailUiEvent.ShowError(R.string.error_timeout, SnackbarType.WARNING),
                    awaitItem(),
                )
            }
            assertEquals(
                MovieDetailUiState.Content(movieDetail(movieId), isRefreshing = false),
                viewModel.uiState.value,
            )
        }

    @Test
    fun `Retry from the error state goes back to Loading and refreshes again`() =
        runTest {
            coEvery { refreshDetail(movieId) } returns Result.failure(offline)
            val viewModel = viewModel()
            val gate = CompletableDeferred<Result<Unit>>()
            coEvery { refreshDetail(movieId) } coAnswers { gate.await() }

            viewModel.onAction(MovieDetailUiAction.Retry)

            assertEquals(MovieDetailUiState.Loading, viewModel.uiState.value)
            coVerify(exactly = 2) { refreshDetail(movieId) }
        }

    @Test
    fun `BackClicked emits NavigateBack`() =
        runTest {
            val viewModel = viewModel()
            viewModel.events.test {
                viewModel.onAction(MovieDetailUiAction.BackClicked)

                assertEquals(MovieDetailUiEvent.NavigateBack, awaitItem())
            }
        }

    @Test
    fun `Retry while content is shown keeps the content and refreshes again`() =
        runTest {
            detail.emit(movieDetail(movieId))
            val viewModel = viewModel()
            val gate = CompletableDeferred<Result<Unit>>()
            coEvery { refreshDetail(movieId) } coAnswers { gate.await() }

            viewModel.onAction(MovieDetailUiAction.Retry)

            assertEquals(MovieDetailUiState.Content(movieDetail(movieId), isRefreshing = true), viewModel.uiState.value)
            coVerify(exactly = 2) { refreshDetail(movieId) }
        }

    @Test
    fun `Retry drops the stale error so it is not reported when content arrives`() =
        runTest {
            coEvery { refreshDetail(movieId) } returns Result.failure(offline)
            val viewModel = viewModel()
            coEvery { refreshDetail(movieId) } returns Result.success(Unit)

            viewModel.onAction(MovieDetailUiAction.Retry)

            viewModel.events.test {
                detail.emit(movieDetail(movieId))

                expectNoEvents()
            }
        }

    @Test
    fun `a newer refresh cancels the previous one`() =
        runTest {
            val first = CompletableDeferred<Result<Unit>>()
            val second = CompletableDeferred<Result<Unit>>()
            coEvery { refreshDetail(movieId) } coAnswers { first.await() }
            val viewModel = viewModel()
            detail.emit(movieDetail(movieId))
            coEvery { refreshDetail(movieId) } coAnswers { second.await() }

            viewModel.onAction(MovieDetailUiAction.Retry)
            first.complete(Result.failure(offline))
            second.complete(Result.success(Unit))

            viewModel.events.test { expectNoEvents() }
            assertEquals(
                MovieDetailUiState.Content(movieDetail(movieId), isRefreshing = false),
                viewModel.uiState.value,
            )
        }
}
