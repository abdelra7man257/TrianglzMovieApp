package com.trianglz.movieapp.di

import com.trianglz.movieapp.BuildConfig
import com.trianglz.movieapp.data.remote.TmdbConfig
import com.trianglz.movieapp.domain.language.LanguageProvider
import com.trianglz.movieapp.locale.SystemLanguageProvider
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
        single<LanguageProvider> { SystemLanguageProvider() }
    }
