package com.trianglz.movieapp.feature.moviedetail.display

import com.trianglz.movieapp.designsystem.component.detail.InfoItem
import com.trianglz.movieapp.domain.model.Genre
import com.trianglz.movieapp.feature.moviedetail.ui.MovieDetailLabels
import com.trianglz.movieapp.testing.movieDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class MovieDetailDisplayMapperTest {
    private val labels =
        MovieDetailLabels(
            releaseDate = "Release date",
            language = "Language",
            status = "Status",
            budget = "Budget",
            budgetUnknown = "Not disclosed",
            overviewUnavailable = "No overview yet",
            released = "Released!",
            upcoming = "Coming soon",
        )

    private val full =
        movieDetail().copy(
            title = "Dune",
            tagline = "Fear is the mind-killer",
            overview = "Spice.",
            genres = listOf(Genre(1, "Sci-Fi"), Genre(2, "Adventure")),
            releaseYear = 2021,
            rating = 8.25,
            voteCount = 12_345,
            releaseDate = LocalDate.of(2021, 10, 22),
            originalLanguage = "en",
            status = "Released",
            budget = 165_000_000L,
            certification = "PG-13",
        )

    private fun display(
        detail: com.trianglz.movieapp.domain.model.MovieDetail = full,
        runtime: String? = "2h 35m",
    ) = detail.toDisplay(Locale.US, labels, runtime)

    @Test
    fun `core fields are copied across`() {
        val result = display()

        assertEquals("Dune", result.title)
        assertEquals("Fear is the mind-killer", result.tagline)
        assertEquals("PG-13", result.certification)
        assertEquals("Spice.", result.overview)
        assertEquals(listOf("Sci-Fi", "Adventure"), result.genres)
        assertEquals(8.25f, result.rating, 0f)
    }

    @Test
    fun `votes are grouped`() {
        assertEquals("12,345", display().votesText)
    }

    @Test
    fun `missing votes give no votes text`() {
        assertNull(display(full.copy(voteCount = null)).votesText)
    }

    @Test
    fun `meta joins year and runtime`() {
        assertEquals("2021 · 2h 35m", display().metaText)
    }

    @Test
    fun `meta with only one part has no separator`() {
        assertEquals("2021", display(runtime = null).metaText)
        assertEquals("2h 35m", display(full.copy(releaseYear = null)).metaText)
        assertEquals("", display(full.copy(releaseYear = null), runtime = null).metaText)
    }

    @Test
    fun `a blank overview uses the unavailable label`() {
        assertEquals("No overview yet", display(full.copy(overview = "  ")).overview)
    }

    @Test
    fun `missing images give null urls`() {
        val result = display(full.copy(posterPath = null, backdropPath = null))

        assertNull(result.posterUrl)
        assertNull(result.backdropUrl)
    }

    @Test
    fun `all info items are listed in order`() {
        assertEquals(
            listOf(
                InfoItem("Release date", "Oct 22, 2021"),
                InfoItem("Language", "English"),
                InfoItem("Status", "Released!"),
                InfoItem("Budget", "$165,000,000"),
            ),
            display().infoItems,
        )
    }

    @Test
    fun `an unknown budget uses the label`() {
        val budget = display(full.copy(budget = null)).infoItems.last()

        assertEquals(InfoItem("Budget", "Not disclosed"), budget)
    }

    @Test
    fun `upcoming statuses share one label`() {
        listOf("Rumored", "Planned", "In Production", "Post Production").forEach { status ->
            val item = display(full.copy(status = status)).infoItems.first { it.label == "Status" }

            assertEquals(status, "Coming soon", item.value)
        }
    }

    @Test
    fun `an unrecognised status is shown as is`() {
        val item = display(full.copy(status = "Canceled")).infoItems.first { it.label == "Status" }

        assertEquals("Canceled", item.value)
    }

    @Test
    fun `budget is omitted when neither language nor status is known`() {
        val result = display(full.copy(originalLanguage = null, status = null))

        assertEquals(listOf(InfoItem("Release date", "Oct 22, 2021")), result.infoItems)
    }

    @Test
    fun `no info at all gives an empty list`() {
        val result = display(full.copy(releaseDate = null, originalLanguage = null, status = null))

        assertEquals(emptyList<InfoItem>(), result.infoItems)
    }
}
