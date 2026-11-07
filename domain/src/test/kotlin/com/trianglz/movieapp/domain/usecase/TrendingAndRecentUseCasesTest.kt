package com.trianglz.movieapp.domain.usecase

import app.cash.turbine.test
import com.trianglz.movieapp.domain.error.AppException
import com.trianglz.movieapp.domain.model.TrendingMovie
import com.trianglz.movieapp.domain.repository.RecentSearchesRepository
import com.trianglz.movieapp.domain.repository.TrendingRepository
import com.trianglz.movieapp.domain.usecase.search.ObserveRecentSearchesUseCase
import com.trianglz.movieapp.domain.usecase.trending.ObserveTrendingUseCase
import com.trianglz.movieapp.domain.usecase.trending.RefreshTrendingUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class TrendingAndRecentUseCasesTest {
    private val trendingRepository = mockk<TrendingRepository>()
    private val recentRepository = mockk<RecentSearchesRepository>()

    @Test
    fun `ObserveTrending emits the repository list`() =
        runTest {
            val list = listOf(mockk<TrendingMovie>())
            every { trendingRepository.observeTrending() } returns flowOf(list)

            ObserveTrendingUseCase(trendingRepository)().test {
                assertEquals(list, awaitItem())
                awaitComplete()
            }
        }

    @Test
    fun `RefreshTrending returns the repository result`() =
        runTest {
            coEvery { trendingRepository.refreshTrending() } returns Result.success(Unit)
            assertTrue(RefreshTrendingUseCase(trendingRepository)().isSuccess)

            val error = AppException.Network.Timeout(RuntimeException())
            coEvery { trendingRepository.refreshTrending() } returns Result.failure(error)
            assertSame(error, RefreshTrendingUseCase(trendingRepository)().exceptionOrNull())
        }

    @Test
    fun `ObserveRecentSearches emits the repository queries`() =
        runTest {
            every { recentRepository.observeRecent() } returns flowOf(listOf("batman", "dune"))

            ObserveRecentSearchesUseCase(recentRepository)().test {
                assertEquals(listOf("batman", "dune"), awaitItem())
                awaitComplete()
            }
        }
}
