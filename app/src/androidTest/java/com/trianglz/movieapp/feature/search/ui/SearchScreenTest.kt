package com.trianglz.movieapp.feature.search.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.paging.LoadState
import androidx.test.platform.app.InstrumentationRegistry
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.error.AppException
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.feature.search.contract.SearchUiAction
import com.trianglz.movieapp.feature.search.contract.SearchUiState
import com.trianglz.movieapp.testing.movie
import com.trianglz.movieapp.testing.rememberPagingItems
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SearchScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val actions = mutableListOf<SearchUiAction>()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun string(id: Int) = context.getString(id)

    private fun show(
        state: SearchUiState = SearchUiState(),
        movies: List<Movie> = emptyList(),
        refresh: LoadState? = null,
    ) {
        rule.setContent {
            MovieTheme(darkTheme = false) {
                val items =
                    if (refresh != null) {
                        rememberPagingItems(movies, refresh)
                    } else {
                        rememberPagingItems(movies)
                    }
                SearchScreen(
                    query = state.query,
                    recentSearches = state.recentSearches,
                    totalResults = state.totalResults,
                    isOfflineResults = state.isOfflineResults,
                    movies = items,
                    onAction = { actions += it },
                )
            }
        }
    }

    @Test
    fun typing_emits_QueryChanged() {
        show()

        rule.onNodeWithContentDescription(string(R.string.search_hint)).performTextInput("dune")

        assertEquals(listOf<SearchUiAction>(SearchUiAction.QueryChanged("dune")), actions)
    }

    @Test
    fun the_clear_button_emits_ClearQuery() {
        show(SearchUiState(query = "dune"), movies = listOf(movie(1)))

        rule.onNodeWithContentDescription(string(R.string.cd_clear_search)).performClick()

        assertEquals(listOf<SearchUiAction>(SearchUiAction.ClearQuery), actions)
    }

    @Test
    fun the_clear_button_is_hidden_while_the_query_is_empty() {
        show()

        rule.onNodeWithContentDescription(string(R.string.cd_clear_search)).assertDoesNotExist()
    }

    @Test
    fun the_back_button_emits_BackClicked() {
        show()

        rule.onNodeWithContentDescription(string(R.string.cd_back)).performClick()

        assertEquals(listOf<SearchUiAction>(SearchUiAction.BackClicked), actions)
    }

    @Test
    fun a_blank_query_without_history_shows_the_idle_prompt() {
        show()

        rule.onNodeWithText(string(R.string.search_idle_title)).assertIsDisplayed()
        rule.onNodeWithText(string(R.string.search_idle_body)).assertIsDisplayed()
    }

    @Test
    fun recent_searches_are_listed_and_tapping_one_emits_PickRecent() {
        show(SearchUiState(recentSearches = listOf("Harbor", "Garden")))

        rule.onNodeWithText(string(R.string.search_recent_title)).assertIsDisplayed()
        rule.onNodeWithText("Garden").performClick()

        assertEquals(listOf<SearchUiAction>(SearchUiAction.PickRecent("Garden")), actions)
    }

    @Test
    fun results_are_shown_and_tapping_one_emits_MovieClicked() {
        show(SearchUiState(query = "movie", totalResults = 2), movies = listOf(movie(1), movie(2)))

        rule.onNodeWithText("Movie 1").assertIsDisplayed()
        rule.onNodeWithText("Movie 2").performClick()

        assertEquals(listOf<SearchUiAction>(SearchUiAction.MovieClicked(2)), actions)
    }

    @Test
    fun the_result_count_is_shown_when_known() {
        show(SearchUiState(query = "movie", totalResults = 2), movies = listOf(movie(1), movie(2)))

        val count = context.resources.getQuantityString(R.plurals.search_results_count, 2, "2")
        rule.onNodeWithText(count).assertIsDisplayed()
    }

    @Test
    fun the_offline_hint_is_shown_for_cached_results() {
        show(SearchUiState(query = "movie", isOfflineResults = true), movies = listOf(movie(1)))

        rule.onNodeWithText(string(R.string.search_offline_results)).assertIsDisplayed()
    }

    @Test
    fun the_offline_hint_is_hidden_for_online_results() {
        show(SearchUiState(query = "movie"), movies = listOf(movie(1)))

        rule.onNodeWithText(string(R.string.search_offline_results)).assertDoesNotExist()
    }

    @Test
    fun no_matches_shows_the_empty_state_with_the_query() {
        show(SearchUiState(query = "zzz"))

        rule.onNodeWithText(context.getString(R.string.search_empty_title, "zzz")).assertIsDisplayed()
        rule.onNodeWithText(string(R.string.search_empty_body)).assertIsDisplayed()
    }

    @Test
    fun a_failed_search_shows_the_error_with_try_again() {
        show(SearchUiState(query = "dune"), refresh = LoadState.Error(AppException.Http.Server(500, "boom")))

        rule.onNodeWithText(string(R.string.error_server)).assertIsDisplayed()
        rule.onNodeWithText(string(R.string.action_try_again)).assertIsDisplayed()
    }

    @Test
    fun being_offline_shows_the_offline_message_with_try_again_not_the_empty_state() {
        show(SearchUiState(query = "dune"), refresh = LoadState.Error(AppException.Network.NoConnection()))

        rule.onNodeWithText(string(R.string.error_no_internet_title)).assertIsDisplayed()
        rule.onNodeWithText(string(R.string.action_try_again)).assertIsDisplayed()
        rule.onNodeWithText(context.getString(R.string.search_empty_title, "dune")).assertDoesNotExist()
    }
}
