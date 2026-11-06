package com.trianglz.movieapp.data.mapper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReleaseYearTest {
    @Test
    fun `parses the year from a full date`() {
        assertEquals(2024, "2024-05-17".toReleaseYear())
    }

    @Test
    fun `parses a bare year`() {
        assertEquals(1999, "1999".toReleaseYear())
    }

    @Test
    fun `returns null for null, short or non numeric values`() {
        assertNull(null.toReleaseYear())
        assertNull("".toReleaseYear())
        assertNull("202".toReleaseYear())
        assertNull("abcd-01-01".toReleaseYear())
    }
}
