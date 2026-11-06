package com.trianglz.movieapp.feature.moviedetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.image.toBackdropUrl
import com.trianglz.movieapp.common.image.toPosterUrl
import com.trianglz.movieapp.designsystem.component.detail.InfoItem
import com.trianglz.movieapp.domain.model.MovieDetail
import java.util.Locale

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
    val runtimeText = detail.runtimeMinutes?.toRuntimeText()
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
        posterUrl = posterPath.toPosterUrl(),
        backdropUrl = backdropPath.toBackdropUrl(),
        rating = rating.toFloat(),
        votesText = voteCount?.toGroupedText(latinLocale),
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
        items += InfoItem(labels.releaseDate, it.toMediumDateText(latinLocale))
    }
    originalLanguage?.let { items += InfoItem(labels.language, it.toLanguageName(locale)) }
    status?.let { items += InfoItem(labels.status, it.toLocalizedStatus(labels)) }
    if (originalLanguage != null || status != null) {
        val budgetText = budget?.toUsdText() ?: labels.budgetUnknown
        items += InfoItem(labels.budget, budgetText)
    }
    return items
}

private fun String.toLocalizedStatus(labels: DetailLabels): String =
    when {
        this == "Released" -> labels.released
        this in UPCOMING_STATUSES -> labels.upcoming
        else -> this
    }
