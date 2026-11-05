package com.trianglz.movieapp.di

import com.trianglz.movieapp.BuildConfig
import com.trianglz.movieapp.data.remote.client.TmdbConfig
import org.koin.dsl.module

val configModule =
    module {
        single {
            TmdbConfig(
                baseUrl = BuildConfig.TMDB_BASE_URL,
                accessToken = BuildConfig.TMDB_ACCESS_TOKEN,
                isDebug = BuildConfig.DEBUG,
            )
        }
    }
