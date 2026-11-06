package com.trianglz.movieapp.feature.movielist.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.paging.LoadState
import androidx.test.platform.app.InstrumentationRegistry
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.component.feedback.PAGING_RETRY_TAG
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.error.AppException
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiAction
import com.trianglz.movieapp.feature.movielist.contract.MovieListUiState
import com.trianglz.movieapp.testing.movie
import com.trianglz.movieapp.testing.rememberPagingItems
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MovieListScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val actions = mutableListOf<MovieListUiAction>()

    private fun string(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun show(
        movies: List<com.trianglz.movieapp.domain.model.Movie> = emptyList(),
        refresh: LoadState? = null,
        append: LoadState = LoadState.NotLoading(endOfPaginationReached = true),
    ) {
        rule.setContent {
            MovieTheme(darkTheme = false) {
                val items =
                    if (refresh != null) {
                        rememberPagingItems(movies, refresh, append)
                    } else {
                        rememberPagingItems(movies, append = append)
                    }
                MovieListScreen(
                    state = MovieListUiState(isTrendingLoading = false),
                    movies = items,
                    onAction = { actions += it },
                )
            }
        }
    }

    @Test
    fun movies_are_shown_in_the_grid() {
        show(movies = listOf(movie(1), movie(2)))

        rule.onNodeWithText("Movie 1").assertIsDisplayed()
        rule.onNodeWithText("Movie 2").assertIsDisplayed()
    }

    @Test
    fun the_home_header_and_section_title_are_shown() {
        show(movies = listOf(movie(1)))

        rule.onNodeWithText(string(R.string.home_title)).assertIsDisplayed()
        rule.onNodeWithText(string(R.string.home_popular_title)).assertIsDisplayed()
    }

    @Test
    fun tapping_a_poster_emits_MovieClicked_with_its_id() {
        show(movies = listOf(movie(1), movie(2)))

        rule.onNodeWithText("Movie 2").performClick()

        assertEquals(listOf<MovieListUiAction>(MovieListUiAction.MovieClicked(2)), actions)
    }

    @Test
    fun tapping_the_search_bar_emits_SearchClicked() {
        show(movies = listOf(movie(1)))

        rule.onNodeWithContentDescription(string(R.string.cd_search)).performClick()

        assertEquals(listOf<MovieListUiAction>(MovieListUiAction.SearchClicked), actions)
    }

    @Test
    fun the_first_load_shows_neither_movies_nor_an_error() {
        show(refresh = LoadState.Loading)

        rule.onNodeWithText(string(R.string.list_empty_title)).assertDoesNotExist()
        rule.onNodeWithText(string(R.string.action_try_again)).assertDoesNotExist()
    }

    @Test
    fun an_empty_list_shows_the_empty_state() {
        show()

        rule.onNodeWithText(string(R.string.list_empty_title)).assertIsDisplayed()
    }

    @Test
    fun a_failed_first_load_shows_the_error_with_try_again() {
        show(refresh = LoadState.Error(AppException.Network.NoConnection()))

        rule.onNodeWithText(string(R.string.error_no_internet_title)).assertIsDisplayed()
        rule.onNodeWithText(string(R.string.action_try_again)).assertIsDisplayed()
    }

    @Test
    fun an_append_in_progress_shows_the_loading_footer() {
        show(movies = listOf(movie(1)), append = LoadState.Loading)
        rule
            .onNode(
                hasScrollAction(),
            ).performScrollToNode(
                androidx.compose.ui.test
                    .hasText(string(R.string.paging_loading_more)),
            )

        rule.onNodeWithText(string(R.string.paging_loading_more)).assertIsDisplayed()
    }

    @Test
    fun a_failed_append_shows_the_error_footer_with_retry() {
        show(movies = listOf(movie(1)), append = LoadState.Error(AppException.Network.Timeout()))
        rule.onNode(hasScrollAction()).performScrollToNode(
            androidx.compose.ui.test
                .hasTestTag(PAGING_RETRY_TAG),
        )

        rule.onNodeWithText(string(R.string.error_timeout)).assertIsDisplayed()
        rule.onNodeWithTag(PAGING_RETRY_TAG).assertIsDisplayed()
    }
}
