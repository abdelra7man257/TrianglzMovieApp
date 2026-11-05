package com.trianglz.movieapp.domain.di

import com.trianglz.movieapp.domain.movie.usecase.GetMoviesUseCase
import com.trianglz.movieapp.domain.movie.usecase.ObserveMovieDetailUseCase
import com.trianglz.movieapp.domain.movie.usecase.ObserveOfflineSearchUseCase
import com.trianglz.movieapp.domain.movie.usecase.ObserveSearchTotalResultsUseCase
import com.trianglz.movieapp.domain.movie.usecase.ObserveTrendingUseCase
import com.trianglz.movieapp.domain.movie.usecase.RefreshMovieDetailUseCase
import com.trianglz.movieapp.domain.movie.usecase.RefreshTrendingUseCase
import com.trianglz.movieapp.domain.movie.usecase.SearchMoviesUseCase
import com.trianglz.movieapp.domain.search.ObserveRecentSearchesUseCase
import com.trianglz.movieapp.domain.search.SaveRecentSearchUseCase
import com.trianglz.movieapp.domain.settings.usecase.ObserveSettingsUseCase
import com.trianglz.movieapp.domain.settings.usecase.SetLanguageUseCase
import com.trianglz.movieapp.domain.settings.usecase.SetThemeModeUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule =
    module {
        factoryOf(::GetMoviesUseCase)
        factoryOf(::SearchMoviesUseCase)
        factoryOf(::ObserveOfflineSearchUseCase)
        factoryOf(::ObserveMovieDetailUseCase)
        factoryOf(::RefreshMovieDetailUseCase)
        factoryOf(::ObserveSearchTotalResultsUseCase)
        factoryOf(::ObserveRecentSearchesUseCase)
        factoryOf(::SaveRecentSearchUseCase)
        factoryOf(::ObserveTrendingUseCase)
        factoryOf(::RefreshTrendingUseCase)
        factoryOf(::ObserveSettingsUseCase)
        factoryOf(::SetLanguageUseCase)
        factoryOf(::SetThemeModeUseCase)
    }
