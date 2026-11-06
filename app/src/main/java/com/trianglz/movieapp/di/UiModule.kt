package com.trianglz.movieapp.di

import com.trianglz.movieapp.feature.moviedetail.MovieDetailViewModel
import com.trianglz.movieapp.feature.movielist.MovieListViewModel
import com.trianglz.movieapp.feature.search.SearchViewModel
import com.trianglz.movieapp.root.AppViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule =
    module {
        viewModelOf(::AppViewModel)
        viewModelOf(::MovieListViewModel)
        viewModelOf(::SearchViewModel)
        viewModelOf(::MovieDetailViewModel)
    }
