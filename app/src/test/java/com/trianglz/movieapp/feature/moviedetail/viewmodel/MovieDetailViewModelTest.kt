package com.trianglz.movieapp.feature.moviedetail.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.snackbar.SnackbarController
import com.trianglz.movieapp.common.snackbar.SnackbarMessage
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

    private val snackbarController = SnackbarController()
    private val offline = AppException.Network.NoConnection(IOException())

    private fun viewModel() =
        MovieDetailViewModel(SavedStateHandle(mapOf("id" to movieId)), observeDetail, refreshDetail, snackbarController)

    private fun loadingState() = MovieDetailUiState()

    private fun contentState(isRefreshing: Boolean) =
        MovieDetailUiState(detail = movieDetail(movieId), isLoading = false, isRefreshing = isRefreshing)

    private fun errorState(
        @StringRes messageRes: Int,
    ) = MovieDetailUiState(isLoading = false, errorMessageRes = messageRes)

    @Test
    fun `starts loading while nothing is cached and the refresh is pending`() =
        runTest {
            coEvery { refreshDetail(movieId) } coAnswers { CompletableDeferred<Result<Unit>>().await() }

            assertEquals(loadingState(), viewModel().uiState.value)
        }

    @Test
    fun `shows cached content as refreshing then settles when the refresh succeeds`() =
        runTest {
            val gate = CompletableDeferred<Result<Unit>>()
            coEvery { refreshDetail(movieId) } coAnswers { gate.await() }
            val viewModel = viewModel()

            detail.emit(movieDetail(movieId))
            assertEquals(contentState(isRefreshing = true), viewModel.uiState.value)

            gate.complete(Result.success(Unit))
            assertEquals(contentState(isRefreshing = false), viewModel.uiState.value)
        }

    @Test
    fun `refresh failure without cached content shows the error state`() =
        runTest {
            coEvery { refreshDetail(movieId) } returns Result.failure(offline)

            assertEquals(errorState(R.string.error_no_internet_title), viewModel().uiState.value)
        }

    @Test
    fun `error from an early failed refresh is reported once content arrives`() =
        runTest {
            coEvery { refreshDetail(movieId) } returns Result.failure(offline)
            val viewModel = viewModel()

            snackbarController.messages.test {
                detail.emit(movieDetail(movieId))

                assertEquals(SnackbarMessage(R.string.error_no_internet_title, SnackbarType.OFFLINE), awaitItem())
            }
            assertEquals(contentState(isRefreshing = false), viewModel.uiState.value)
        }

    @Test
    fun `refresh failure with cached content keeps the content and shows an error snackbar`() =
        runTest {
            detail.emit(movieDetail(movieId))
            coEvery { refreshDetail(movieId) } returns Result.failure(AppException.Network.Timeout(IOException()))
            val viewModel = viewModel()

            snackbarController.messages.test {
                assertEquals(SnackbarMessage(R.string.error_timeout, SnackbarType.WARNING), awaitItem())
            }
            assertEquals(contentState(isRefreshing = false), viewModel.uiState.value)
        }

    @Test
    fun `Retry from the error state goes back to loading and refreshes again`() =
        runTest {
            coEvery { refreshDetail(movieId) } returns Result.failure(offline)
            val viewModel = viewModel()
            val gate = CompletableDeferred<Result<Unit>>()
            coEvery { refreshDetail(movieId) } coAnswers { gate.await() }

            viewModel.onAction(MovieDetailUiAction.Retry)

            assertEquals(loadingState(), viewModel.uiState.value)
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

            assertEquals(contentState(isRefreshing = true), viewModel.uiState.value)
            coVerify(exactly = 2) { refreshDetail(movieId) }
        }

    @Test
    fun `Retry drops the stale error so it is not reported when content arrives`() =
        runTest {
            coEvery { refreshDetail(movieId) } returns Result.failure(offline)
            val viewModel = viewModel()
            coEvery { refreshDetail(movieId) } returns Result.success(Unit)

            viewModel.onAction(MovieDetailUiAction.Retry)

            snackbarController.messages.test {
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

            snackbarController.messages.test { expectNoEvents() }
            assertEquals(contentState(isRefreshing = false), viewModel.uiState.value)
        }
}
