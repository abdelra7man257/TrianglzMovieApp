package com.trianglz.movieapp.feature.moviedetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.image.backdropUrl
import com.trianglz.movieapp.common.image.posterUrl
import com.trianglz.movieapp.designsystem.component.detail.InfoItem
import com.trianglz.movieapp.domain.model.MovieDetail
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private const val MINUTES_PER_HOUR = 60
private const val META_SEPARATOR = " · "
private val UPCOMING_STATUSES = setOf("Rumored", "Planned", "In Production", "Post Production")

@Stable
data class MovieDetailDisplay(
    val title: String,
    val metaText: String,
    val certification: String?,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Float,
    val votesText: String?,
    val tagline: String?,
    val genres: List<String>,
    val overview: String,
    val infoItems: List<InfoItem>,
)

@Composable
fun rememberMovieDetailDisplay(detail: MovieDetail): MovieDetailDisplay {
    val locale = LocalConfiguration.current.locales[0]
    val labels =
        DetailLabels(
            releaseDate = stringResource(R.string.detail_release_date),
            language = stringResource(R.string.detail_language),
            status = stringResource(R.string.detail_status),
            budget = stringResource(R.string.detail_budget),
            budgetUnknown = stringResource(R.string.detail_budget_unknown),
            overviewUnavailable = stringResource(R.string.detail_overview_unavailable),
            released = stringResource(R.string.status_released),
            upcoming = stringResource(R.string.status_upcoming),
        )
    val runtimeText =
        detail.runtimeMinutes?.let { minutes ->
            if (minutes >= MINUTES_PER_HOUR) {
                stringResource(R.string.runtime_format, minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)
            } else {
                stringResource(R.string.runtime_minutes_format, minutes)
            }
        }
    return remember(detail, locale, runtimeText) { detail.toDisplay(locale, labels, runtimeText) }
}

private data class DetailLabels(
    val releaseDate: String,
    val language: String,
    val status: String,
    val budget: String,
    val budgetUnknown: String,
    val overviewUnavailable: String,
    val released: String,
    val upcoming: String,
)

private fun MovieDetail.toDisplay(
    locale: Locale,
    labels: DetailLabels,
    runtimeText: String?,
): MovieDetailDisplay {
    val latinLocale = locale.withLatinDigits()
    return MovieDetailDisplay(
        title = title,
        metaText = listOfNotNull(releaseYear?.toString(), runtimeText).joinToString(META_SEPARATOR),
        certification = certification,
        posterUrl = posterUrl(posterPath),
        backdropUrl = backdropUrl(backdropPath),
        rating = rating.toFloat(),
        votesText = voteCount?.let { NumberFormat.getIntegerInstance(latinLocale).format(it) },
        tagline = tagline,
        genres = genres.map { it.name },
        overview = overview.ifBlank { labels.overviewUnavailable },
        infoItems = infoItems(locale, latinLocale, labels),
    )
}

private fun MovieDetail.infoItems(
    locale: Locale,
    latinLocale: Locale,
    labels: DetailLabels,
): List<InfoItem> {
    val items = mutableListOf<InfoItem>()
    releaseDate?.let {
        val formatted = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(latinLocale).format(it)
        items += InfoItem(labels.releaseDate, formatted)
    }
    originalLanguage?.let { code ->
        val name = Locale.forLanguageTag(code).getDisplayLanguage(locale)
        items += InfoItem(labels.language, name.ifBlank { code }.replaceFirstChar { it.titlecase(locale) })
    }
    status?.let { items += InfoItem(labels.status, localizedStatus(it, labels)) }
    if (originalLanguage != null || status != null) {
        val budgetText = budget?.let { usdFormat().format(it) } ?: labels.budgetUnknown
        items += InfoItem(labels.budget, budgetText)
    }
    return items
}

private fun localizedStatus(
    status: String,
    labels: DetailLabels,
): String =
    when {
        status == "Released" -> labels.released
        status in UPCOMING_STATUSES -> labels.upcoming
        else -> status
    }

private fun usdFormat(): NumberFormat = NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }

private fun Locale.withLatinDigits(): Locale =
    Locale
        .Builder()
        .setLocale(this)
        .setUnicodeLocaleKeyword("nu", "latn")
        .build()
