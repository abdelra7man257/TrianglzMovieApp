package com.trianglz.movieapp.common.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.trianglz.movieapp.R
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private const val MINUTES_PER_HOUR = 60

@Composable
fun Int.toRuntimeText(): String =
    if (this >= MINUTES_PER_HOUR) {
        stringResource(R.string.runtime_format, this / MINUTES_PER_HOUR, this % MINUTES_PER_HOUR)
    } else {
        stringResource(R.string.runtime_minutes_format, this)
    }

fun Double.toRatingText(): String = String.format(Locale.ROOT, "%.1f", this)

fun Int.toGroupedText(locale: Locale): String = NumberFormat.getIntegerInstance(locale).format(this)

fun Long.toUsdText(): String =
    NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }.format(this)

fun LocalDate.toMediumDateText(locale: Locale): String =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale).format(this)

fun String.toLanguageName(locale: Locale): String =
    Locale
        .forLanguageTag(this)
        .getDisplayLanguage(locale)
        .ifBlank { this }
        .replaceFirstChar { it.titlecase(locale) }

fun Locale.withLatinDigits(): Locale =
    Locale
        .Builder()
        .setLocale(this)
        .setUnicodeLocaleKeyword("nu", "latn")
        .build()
