package com.trianglz.movieapp.di

import com.trianglz.movieapp.BuildConfig
import com.trianglz.movieapp.data.remote.TmdbConfig
import org.koin.dsl.module

val configModule =
    module {
        single {
            TmdbConfig(
                baseUrl = BuildConfig.TMDB_BASE_URL,
                accessToken = BuildConfig.TMDB_API_KEY,
                isDebug = BuildConfig.DEBUG,
            )
        }
    }
