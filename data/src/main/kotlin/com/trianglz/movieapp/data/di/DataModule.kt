package com.trianglz.movieapp.data.di

import com.trianglz.movieapp.data.remote.TmdbApi
import com.trianglz.movieapp.data.remote.createHttpClient
import org.koin.dsl.module

val dataModule =
    module {
        single { createHttpClient(get()) }
        single { TmdbApi(get()) }
    }
