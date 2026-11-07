package com.trianglz.movieapp.feature.moviedetail.ui

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.theme.MovieTheme
import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiAction
import com.trianglz.movieapp.feature.moviedetail.contract.MovieDetailUiState
import com.trianglz.movieapp.testing.movieDetail
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MovieDetailScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val actions = mutableListOf<MovieDetailUiAction>()

    private fun string(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun show(state: MovieDetailUiState) {
        rule.setContent {
            MovieTheme(darkTheme = false) {
                MovieDetailScreen(
                    detail = state.detail,
                    isRefreshing = state.isRefreshing,
                    errorMessageRes = state.errorMessageRes,
                    onAction = { actions += it },
                )
            }
        }
    }

    private fun contentState(
        detail: MovieDetail = movieDetail(),
        isRefreshing: Boolean = false,
    ) = MovieDetailUiState(detail = detail, isLoading = false, isRefreshing = isRefreshing)

    private fun errorState(
        @StringRes messageRes: Int,
    ) = MovieDetailUiState(isLoading = false, errorMessageRes = messageRes)

    private fun clickBack() {
        rule.onAllNodesWithContentDescription(string(R.string.cd_back)).onFirst().performClick()
    }

    @Test
    fun content_shows_the_overview_tagline_and_genres() {
        show(contentState())

        rule.onNodeWithText(string(R.string.detail_overview)).assertIsDisplayed()
        rule.onNodeWithText("A long overview of the movie.").assertIsDisplayed()
        rule.onNodeWithText("A tagline").assertIsDisplayed()
        rule.onNodeWithText("Action").assertIsDisplayed()
        rule.onNodeWithText("Drama").assertIsDisplayed()
    }

    @Test
    fun content_shows_the_title_and_rating() {
        show(contentState())

        rule.onAllNodesWithText("Title 1").onFirst().assertIsDisplayed()
        rule.onNodeWithText("7.5").assertIsDisplayed()
    }

    @Test
    fun content_without_a_tagline_omits_it() {
        show(contentState(movieDetail(tagline = null)))

        rule.onNodeWithText("A tagline").assertDoesNotExist()
    }

    @Test
    fun content_keeps_showing_while_a_refresh_is_running() {
        show(contentState(isRefreshing = true))

        rule.onNodeWithText("A long overview of the movie.").assertIsDisplayed()
    }

    @Test
    fun the_back_button_emits_BackClicked_on_content() {
        show(contentState())

        clickBack()

        assertEquals(listOf<MovieDetailUiAction>(MovieDetailUiAction.BackClicked), actions)
    }

    @Test
    fun loading_shows_the_back_button_and_no_content() {
        show(MovieDetailUiState())

        rule.onNodeWithText(string(R.string.detail_overview)).assertDoesNotExist()
        clickBack()

        assertEquals(listOf<MovieDetailUiAction>(MovieDetailUiAction.BackClicked), actions)
    }

    @Test
    fun error_shows_the_message_and_try_again_emits_Retry() {
        show(errorState(R.string.error_no_internet_title))

        rule.onNodeWithText(string(R.string.error_no_internet_title)).assertIsDisplayed()
        rule.onNodeWithText(string(R.string.action_try_again)).performClick()

        assertEquals(listOf<MovieDetailUiAction>(MovieDetailUiAction.Retry), actions)
    }

    @Test
    fun the_back_button_emits_BackClicked_on_error() {
        show(errorState(R.string.error_not_found))

        clickBack()

        assertEquals(listOf<MovieDetailUiAction>(MovieDetailUiAction.BackClicked), actions)
    }
}
