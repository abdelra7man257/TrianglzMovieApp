package com.trianglz.movieapp.domain.di

import com.trianglz.movieapp.domain.usecase.movie.GetMoviesUseCase
import com.trianglz.movieapp.domain.usecase.movie.ObserveMovieDetailUseCase
import com.trianglz.movieapp.domain.usecase.movie.RefreshMovieDetailUseCase
import com.trianglz.movieapp.domain.usecase.movie.UpdateCachedMovieUseCase
import com.trianglz.movieapp.domain.usecase.search.ObserveOfflineSearchUseCase
import com.trianglz.movieapp.domain.usecase.search.ObserveRecentSearchesUseCase
import com.trianglz.movieapp.domain.usecase.search.ObserveSearchTotalResultsUseCase
import com.trianglz.movieapp.domain.usecase.search.SaveRecentSearchUseCase
import com.trianglz.movieapp.domain.usecase.search.SearchMoviesUseCase
import com.trianglz.movieapp.domain.usecase.settings.ObserveSettingsUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetLanguageUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetThemeModeUseCase
import com.trianglz.movieapp.domain.usecase.trending.ObserveTrendingUseCase
import com.trianglz.movieapp.domain.usecase.trending.RefreshTrendingUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule =
    module {
        factoryOf(::GetMoviesUseCase)
        factoryOf(::SearchMoviesUseCase)
        factoryOf(::ObserveOfflineSearchUseCase)
        factoryOf(::ObserveMovieDetailUseCase)
        factoryOf(::RefreshMovieDetailUseCase)
        factoryOf(::UpdateCachedMovieUseCase)
        factoryOf(::ObserveSearchTotalResultsUseCase)
        factoryOf(::ObserveRecentSearchesUseCase)
        factoryOf(::SaveRecentSearchUseCase)
        factoryOf(::ObserveTrendingUseCase)
        factoryOf(::RefreshTrendingUseCase)
        factoryOf(::ObserveSettingsUseCase)
        factoryOf(::SetLanguageUseCase)
        factoryOf(::SetThemeModeUseCase)
    }
