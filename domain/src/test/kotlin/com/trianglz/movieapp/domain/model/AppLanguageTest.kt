package com.trianglz.movieapp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {
    @Test
    fun `other switches between English and Arabic`() {
        assertEquals(AppLanguage.Arabic, AppLanguage.English.other())
        assertEquals(AppLanguage.English, AppLanguage.Arabic.other())
    }

    @Test
    fun `fromTag resolves known tags`() {
        assertEquals(AppLanguage.English, AppLanguage.fromTag("en"))
        assertEquals(AppLanguage.Arabic, AppLanguage.fromTag("ar"))
    }

    @Test
    fun `fromTag falls back to English for unknown or null tags`() {
        assertEquals(AppLanguage.English, AppLanguage.fromTag("fr"))
        assertEquals(AppLanguage.English, AppLanguage.fromTag(null))
    }
}
