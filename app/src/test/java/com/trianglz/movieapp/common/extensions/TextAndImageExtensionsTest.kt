package com.trianglz.movieapp.common.extensions

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import com.trianglz.movieapp.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TextAndImageExtensionsTest {
    private val bold = SpanStyle(fontWeight = FontWeight.Bold)

    @Test
    fun `emphasis wraps the matching part`() {
        val result = "Results for dune".withEmphasis("dune", bold)

        assertEquals("Results for dune", result.text)
        assertEquals(1, result.spanStyles.size)
        assertEquals(12, result.spanStyles.single().start)
        assertEquals(16, result.spanStyles.single().end)
        assertEquals(bold, result.spanStyles.single().item)
    }

    @Test
    fun `emphasis uses the last occurrence`() {
        val result = "dune and dune".withEmphasis("dune", bold)

        assertEquals(9, result.spanStyles.single().start)
    }

    @Test
    fun `emphasis leaves the text alone when the part is missing`() {
        val result = "Results for dune".withEmphasis("zzz", bold)

        assertEquals("Results for dune", result.text)
        assertTrue(result.spanStyles.isEmpty())
    }

    @Test
    fun `poster and backdrop urls use their sizes`() {
        assertEquals("${BuildConfig.TMDB_IMAGE_BASE_URL}w342/p.jpg", "/p.jpg".toPosterUrl())
        assertEquals(
            "${BuildConfig.TMDB_IMAGE_BASE_URL}w780/b.jpg",
            "/b.jpg".toBackdropUrl(),
        )
    }

    @Test
    fun `a missing path gives no url`() {
        assertNull(null.toPosterUrl())
        assertNull(null.toBackdropUrl())
    }
}
