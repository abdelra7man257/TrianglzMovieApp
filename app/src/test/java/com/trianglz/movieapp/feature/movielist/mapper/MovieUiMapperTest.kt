package com.trianglz.movieapp.feature.movielist.mapper

import com.trianglz.movieapp.BuildConfig
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.testing.trendingMovie
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MovieUiMapperTest {
    private val movie = Movie(7, "Dune", "Overview", "/p.jpg", 2021, 7.46)

    @Test
    fun `a movie maps its text fields`() {
        val ui = movie.toUi()

        assertEquals(7, ui.id)
        assertEquals("Dune", ui.title)
        assertEquals("2021", ui.yearText)
        assertEquals("7.5", ui.ratingText)
        assertEquals("", ui.genresText)
    }

    @Test
    fun `a movie has a poster url but no backdrop`() {
        val ui = movie.toUi()

        assertEquals("${BuildConfig.TMDB_IMAGE_BASE_URL}w342/p.jpg", ui.posterUrl)
        assertNull(ui.backdropUrl)
    }

    @Test
    fun `a movie without a year or poster maps to blank and null`() {
        val ui = movie.copy(releaseYear = null, posterPath = null).toUi()

        assertEquals("", ui.yearText)
        assertNull(ui.posterUrl)
    }

    @Test
    fun `a trending movie keeps its genre and backdrop`() {
        val ui = trendingMovie(3).copy(backdropPath = "/b.jpg", posterPath = null, genreName = "Drama").toUi()

        assertEquals("Drama", ui.genresText)
        assertEquals("Trending 3", ui.title)
        assertEquals("8.0", ui.ratingText)
        assertNull(ui.posterUrl)
        assertEquals("${BuildConfig.TMDB_IMAGE_BASE_URL}w780/b.jpg", ui.backdropUrl)
    }

    @Test
    fun `a trending movie without a genre has blank genre text`() {
        assertEquals("", trendingMovie().copy(genreName = null).toUi().genresText)
    }
}
