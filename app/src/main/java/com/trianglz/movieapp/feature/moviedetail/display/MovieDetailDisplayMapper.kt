package com.trianglz.movieapp.feature.moviedetail.display

import com.trianglz.movieapp.common.extensions.toBackdropUrl
import com.trianglz.movieapp.common.extensions.toGroupedText
import com.trianglz.movieapp.common.extensions.toLanguageName
import com.trianglz.movieapp.common.extensions.toMediumDateText
import com.trianglz.movieapp.common.extensions.toPosterUrl
import com.trianglz.movieapp.common.extensions.toUsdText
import com.trianglz.movieapp.common.extensions.withLatinDigits
import com.trianglz.movieapp.designsystem.component.detail.InfoItem
import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.feature.moviedetail.ui.MovieDetailLabels
import java.util.Locale

private const val META_SEPARATOR = " · "
private val UPCOMING_STATUSES = setOf("Rumored", "Planned", "In Production", "Post Production")

fun MovieDetail.toDisplay(
    locale: Locale,
    labels: MovieDetailLabels,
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
    labels: MovieDetailLabels,
): List<InfoItem> {
    val items = mutableListOf<InfoItem>()
    releaseDate?.let { items += InfoItem(labels.releaseDate, it.toMediumDateText(latinLocale)) }
    originalLanguage?.let { items += InfoItem(labels.language, it.toLanguageName(locale)) }
    status?.let { items += InfoItem(labels.status, it.toLocalizedStatus(labels)) }
    if (originalLanguage != null || status != null) {
        val budgetText = budget?.toUsdText() ?: labels.budgetUnknown
        items += InfoItem(labels.budget, budgetText)
    }
    return items
}

private fun String.toLocalizedStatus(labels: MovieDetailLabels): String =
    when {
        this == "Released" -> labels.released
        this in UPCOMING_STATUSES -> labels.upcoming
        else -> this
    }
