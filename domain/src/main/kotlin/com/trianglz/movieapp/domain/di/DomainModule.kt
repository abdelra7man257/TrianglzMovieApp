package com.trianglz.movieapp.domain.di

import com.trianglz.movieapp.domain.movie.usecase.GetMoviesUseCase
import com.trianglz.movieapp.domain.movie.usecase.ObserveMovieDetailUseCase
import com.trianglz.movieapp.domain.movie.usecase.ObserveOfflineSearchUseCase
import com.trianglz.movieapp.domain.movie.usecase.RefreshMovieDetailUseCase
import com.trianglz.movieapp.domain.movie.usecase.SearchMoviesUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule =
    module {
        factoryOf(::GetMoviesUseCase)
        factoryOf(::SearchMoviesUseCase)
        factoryOf(::ObserveOfflineSearchUseCase)
        factoryOf(::ObserveMovieDetailUseCase)
        factoryOf(::RefreshMovieDetailUseCase)
    }
