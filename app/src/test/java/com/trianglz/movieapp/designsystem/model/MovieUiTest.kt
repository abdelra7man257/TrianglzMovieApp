package com.trianglz.movieapp.designsystem.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MovieUiTest {
    private fun ui(
        year: String = "2024",
        rating: String = "7.5",
        genres: String = "Drama",
    ) = MovieUi(1, "T", year, rating, genres, null, null)

    @Test
    fun `rate info joins rating, genres and year`() {
        assertEquals("7.5 · Drama · 2024", ui().rateInfoText)
    }

    @Test
    fun `rate info skips blank parts`() {
        assertEquals("7.5 · 2024", ui(genres = "").rateInfoText)
        assertEquals("7.5", ui(year = "", genres = "").rateInfoText)
    }

    @Test
    fun `genre info joins year and genres and skips blanks`() {
        assertEquals("2024 · Drama", ui().genreInfo)
        assertEquals("Drama", ui(year = "").genreInfo)
        assertEquals("", ui(year = "", genres = "").genreInfo)
    }

    @Test
    fun `the placeholder colour follows the id`() {
        assertEquals(1, ui().placeholderColorIndex)
    }
}
