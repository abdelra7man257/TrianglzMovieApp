package com.trianglz.movieapp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {
    @Test
    fun `other switches between English and Arabic`() {
        assertEquals(AppLanguage.ARABIC, AppLanguage.ENGLISH.other())
        assertEquals(AppLanguage.ENGLISH, AppLanguage.ARABIC.other())
    }

    @Test
    fun `fromTag resolves known tags`() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en"))
        assertEquals(AppLanguage.ARABIC, AppLanguage.fromTag("ar"))
    }

    @Test
    fun `fromTag falls back to English for unknown or null tags`() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("fr"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag(null))
    }
}
