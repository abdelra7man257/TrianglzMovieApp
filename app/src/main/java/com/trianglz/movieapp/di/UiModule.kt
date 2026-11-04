package com.trianglz.movieapp.di

import com.trianglz.movieapp.feature.movielist.MovieListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule =
    module {
        viewModelOf(::MovieListViewModel)
    }
