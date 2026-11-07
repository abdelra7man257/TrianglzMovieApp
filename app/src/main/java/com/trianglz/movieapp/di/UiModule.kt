package com.trianglz.movieapp.di

import com.trianglz.movieapp.common.snackbar.SnackbarController
import com.trianglz.movieapp.feature.moviedetail.viewmodel.MovieDetailViewModel
import com.trianglz.movieapp.feature.movielist.viewmodel.MovieListViewModel
import com.trianglz.movieapp.feature.search.viewmodel.SearchViewModel
import com.trianglz.movieapp.notification.MovieUpdateNotifier
import com.trianglz.movieapp.root.viewmodel.AppViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule =
    module {
        viewModelOf(::AppViewModel)
        viewModelOf(::MovieListViewModel)
        viewModelOf(::SearchViewModel)
        viewModelOf(::MovieDetailViewModel)
        single { MovieUpdateNotifier(androidContext()) }
        single { SnackbarController() }
    }
