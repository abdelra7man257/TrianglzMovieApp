package com.trianglz.movieapp.feature.moviedetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.extensions.toRuntimeText
import com.trianglz.movieapp.domain.model.MovieDetail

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
