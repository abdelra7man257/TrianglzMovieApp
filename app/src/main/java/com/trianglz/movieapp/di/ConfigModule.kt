package com.trianglz.movieapp.di

import com.trianglz.movieapp.BuildConfig
import com.trianglz.movieapp.data.remote.client.ApiConfig
import com.trianglz.movieapp.data.remote.client.ApiSource
import org.koin.dsl.module

val configModule =
    module {
        single {
            ApiConfig(
                source = ApiSource.valueOf(BuildConfig.API_SOURCE),
                baseUrl = BuildConfig.API_BASE_URL,
                accessToken = BuildConfig.TMDB_ACCESS_TOKEN,
                isDebug = BuildConfig.DEBUG,
            )
        }
    }
