package com.trianglz.movieapp.feature.search.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.paging.PagingData
import app.cash.turbine.test
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.SearchSummary
import com.trianglz.movieapp.domain.usecase.search.ObserveRecentSearchesUseCase
import com.trianglz.movieapp.domain.usecase.search.SaveRecentSearchUseCase
import com.trianglz.movieapp.domain.usecase.search.SearchMoviesUseCase
import com.trianglz.movieapp.feature.search.contract.SearchUiAction
import com.trianglz.movieapp.feature.search.contract.SearchUiEvent
import com.trianglz.movieapp.feature.search.contract.SearchUiState
import com.trianglz.movieapp.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val recent = MutableStateFlow(emptyList<String>())

    private val searchMovies =
        mockk<SearchMoviesUseCase> {
            every { this@mockk(any(), any()) } returns
                flowOf(PagingData.empty<Movie>())
        }
    private val observeRecent = mockk<ObserveRecentSearchesUseCase> { every { this@mockk() } returns recent }
    private val saveRecent = mockk<SaveRecentSearchUseCase> { coEvery { this@mockk(any()) } returns Unit }

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) =
        SearchViewModel(handle, searchMovies, observeRecent, saveRecent)

    @Test
    fun `initial query is restored from the saved state`() {
        val viewModel = viewModel(SavedStateHandle(mapOf("query" to "dune")))

        assertEquals("dune", viewModel.uiState.value.query)
    }

    @Test
    fun `QueryChanged updates the state and the saved state`() {
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle)

        viewModel.onAction(SearchUiAction.QueryChanged("bat"))

        assertEquals("bat", viewModel.uiState.value.query)
        assertEquals("bat", handle.get<String>("query"))
    }

    @Test
    fun `ClearQuery empties the query`() {
        val viewModel = viewModel(SavedStateHandle(mapOf("query" to "dune")))

        viewModel.onAction(SearchUiAction.ClearQuery)

        assertEquals("", viewModel.uiState.value.query)
    }

    @Test
    fun `PickRecent fills the query with the picked text`() {
        val viewModel = viewModel()

        viewModel.onAction(SearchUiAction.PickRecent("batman"))

        assertEquals("batman", viewModel.uiState.value.query)
    }

    @Test
    fun `search summary is reflected in the state and cleared for the next search`() =
        runTest {
            val onSummary = slot<(SearchSummary) -> Unit>()
            every { searchMovies(any(), capture(onSummary)) } returns flowOf(PagingData.empty<Movie>())
            val viewModel = viewModel()
            backgroundScope.launch { viewModel.movies.collect {} }
            recent.value = listOf("batman", "dune")
            viewModel.onAction(SearchUiAction.QueryChanged("bat"))
            advanceTimeBy(350)
            runCurrent()

            onSummary.captured(SearchSummary(totalResults = 12, isOffline = true))

            assertEquals(
                SearchUiState(
                    query = "bat",
                    recentSearches = listOf("batman", "dune"),
                    totalResults = 12,
                    isOfflineResults = true,
                ),
                viewModel.uiState.value,
            )

            viewModel.onAction(SearchUiAction.QueryChanged("batman"))
            advanceTimeBy(350)
            runCurrent()

            assertEquals(null, viewModel.uiState.value.totalResults)
            assertEquals(false, viewModel.uiState.value.isOfflineResults)
        }

    @Test
    fun `Submit saves the current query`() {
        val viewModel = viewModel()
        viewModel.onAction(SearchUiAction.QueryChanged("batman"))

        viewModel.onAction(SearchUiAction.Submit)

        coVerify(exactly = 1) { saveRecent("batman") }
    }

    @Test
    fun `MovieClicked saves the query and emits NavigateToDetail`() =
        runTest {
            val viewModel = viewModel()
            viewModel.onAction(SearchUiAction.QueryChanged("batman"))

            viewModel.events.test {
                viewModel.onAction(SearchUiAction.MovieClicked(5))

                assertEquals(SearchUiEvent.NavigateToDetail(5), awaitItem())
            }
            coVerify(exactly = 1) { saveRecent("batman") }
        }

    @Test
    fun `BackClicked emits NavigateBack`() =
        runTest {
            val viewModel = viewModel()
            viewModel.events.test {
                viewModel.onAction(SearchUiAction.BackClicked)

                assertEquals(SearchUiEvent.NavigateBack, awaitItem())
            }
        }

    @Test
    fun `search is debounced and skipped for a blank query`() =
        runTest {
            val viewModel = viewModel()
            backgroundScope.launch { viewModel.movies.collect {} }
            runCurrent()
            verify(exactly = 0) { searchMovies(any(), any()) }

            viewModel.onAction(SearchUiAction.QueryChanged("bat"))
            advanceTimeBy(349)
            runCurrent()
            verify(exactly = 0) { searchMovies(any(), any()) }

            advanceTimeBy(1)
            runCurrent()
            verify(exactly = 1) { searchMovies("bat", any()) }
        }

    @Test
    fun `only the last query within the debounce window is searched`() =
        runTest {
            val viewModel = viewModel()
            backgroundScope.launch { viewModel.movies.collect {} }

            viewModel.onAction(SearchUiAction.QueryChanged("b"))
            advanceTimeBy(100)
            viewModel.onAction(SearchUiAction.QueryChanged("ba"))
            advanceTimeBy(100)
            viewModel.onAction(SearchUiAction.QueryChanged("bat"))
            advanceTimeBy(400)
            runCurrent()

            verify(exactly = 1) { searchMovies(any(), any()) }
            verify(exactly = 1) { searchMovies("bat", any()) }
        }

    @Test
    fun `clearing the query stops searching`() =
        runTest {
            val viewModel = viewModel()
            backgroundScope.launch { viewModel.movies.collect {} }
            viewModel.onAction(SearchUiAction.QueryChanged("bat"))
            advanceTimeBy(400)
            runCurrent()
            verify(exactly = 1) { searchMovies("bat", any()) }

            viewModel.onAction(SearchUiAction.ClearQuery)
            advanceTimeBy(400)
            runCurrent()

            verify(exactly = 1) { searchMovies(any(), any()) }
        }

    @Test
    fun `whitespace around the query does not trigger a second search`() =
        runTest {
            val viewModel = viewModel()
            backgroundScope.launch { viewModel.movies.collect {} }
            viewModel.onAction(SearchUiAction.QueryChanged("bat"))
            advanceTimeBy(400)
            runCurrent()

            viewModel.onAction(SearchUiAction.QueryChanged("bat "))
            advanceTimeBy(400)
            runCurrent()

            verify(exactly = 1) { searchMovies(any(), any()) }
        }

    @Test
    fun `Submit with a blank query still delegates to the save use case`() {
        val viewModel = viewModel()

        viewModel.onAction(SearchUiAction.Submit)

        coVerify(exactly = 1) { saveRecent("") }
    }
}
