package com.trianglz.movieapp.common.extensions

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class FormatExtensionsTest {
    private val defaultLocale = Locale.getDefault()

    @After
    fun restoreLocale() = Locale.setDefault(defaultLocale)

    @Test
    fun `rating keeps one decimal`() {
        assertEquals("7.5", 7.5.toRatingText())
        assertEquals("7.0", 7.0.toRatingText())
        assertEquals("0.0", 0.0.toRatingText())
    }

    @Test
    fun `rating rounds to one decimal`() {
        assertEquals("7.5", 7.46.toRatingText())
        assertEquals("8.0", 7.96.toRatingText())
    }

    @Test
    fun `rating uses a dot whatever the device locale`() {
        Locale.setDefault(Locale.GERMANY)

        assertEquals("7.5", 7.5.toRatingText())
    }

    @Test
    fun `grouped text follows the locale separators`() {
        assertEquals("1,234,567", 1_234_567.toGroupedText(Locale.US))
        assertEquals("1.234.567", 1_234_567.toGroupedText(Locale.GERMANY))
        assertEquals("999", 999.toGroupedText(Locale.US))
    }

    @Test
    fun `latin digits locale formats numbers with ascii digits`() {
        val arabic = Locale.forLanguageTag("ar").withLatinDigits()

        val text = 1234.toGroupedText(arabic)

        assertTrue(text, text.filter { it.isDigit() } == "1234")
        assertTrue(text, text.all { !it.isDigit() || it in '0'..'9' })
    }

    @Test
    fun `usd text has no decimals`() {
        assertEquals("$1,000,000", 1_000_000L.toUsdText())
        assertEquals("$0", 0L.toUsdText())
    }

    @Test
    fun `medium date follows the locale`() {
        val date = LocalDate.of(2026, 3, 12)

        assertEquals("Mar 12, 2026", date.toMediumDateText(Locale.US))
    }

    @Test
    fun `language name is shown in the given locale and capitalised`() {
        assertEquals("English", "en".toLanguageName(Locale.US))
        assertEquals("French", "fr".toLanguageName(Locale.US))
        assertEquals("Français", "fr".toLanguageName(Locale.FRENCH))
    }

    @Test
    fun `an empty language code stays empty`() {
        assertEquals("", "".toLanguageName(Locale.US))
    }
}
