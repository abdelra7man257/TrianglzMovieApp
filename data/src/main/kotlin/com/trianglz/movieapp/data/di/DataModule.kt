package com.trianglz.movieapp.data.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.trianglz.movieapp.data.dispatcher.DefaultDispatcherProvider
import com.trianglz.movieapp.data.dispatcher.DispatcherProvider
import com.trianglz.movieapp.data.local.database.AppDatabase
import com.trianglz.movieapp.data.local.datasource.contracts.MovieDetailLocalDataSource
import com.trianglz.movieapp.data.local.datasource.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.local.datasource.contracts.RecentSearchLocalDataSource
import com.trianglz.movieapp.data.local.datasource.contracts.SettingsLocalDataSource
import com.trianglz.movieapp.data.local.datasource.contracts.TrendingLocalDataSource
import com.trianglz.movieapp.data.local.datasource.impl.DataStoreSettingsLocalDataSource
import com.trianglz.movieapp.data.local.datasource.impl.RoomMovieDetailLocalDataSource
import com.trianglz.movieapp.data.local.datasource.impl.RoomMovieLocalDataSource
import com.trianglz.movieapp.data.local.datasource.impl.RoomRecentSearchLocalDataSource
import com.trianglz.movieapp.data.local.datasource.impl.RoomTrendingLocalDataSource
import com.trianglz.movieapp.data.remote.api.contracts.MovieApi
import com.trianglz.movieapp.data.remote.api.impl.KtorCustomTrianglzApi
import com.trianglz.movieapp.data.remote.api.impl.KtorTmdbApi
import com.trianglz.movieapp.data.remote.client.ApiConfig
import com.trianglz.movieapp.data.remote.client.ApiSource
import com.trianglz.movieapp.data.remote.client.createHttpClient
import com.trianglz.movieapp.data.remote.datasource.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.data.remote.datasource.contracts.TrendingRemoteDataSource
import com.trianglz.movieapp.data.remote.datasource.impl.MovieRemoteDataSourceImpl
import com.trianglz.movieapp.data.remote.datasource.impl.TrendingRemoteDataSourceImpl
import com.trianglz.movieapp.data.repository.MovieRepositoryImpl
import com.trianglz.movieapp.data.repository.RecentSearchesRepositoryImpl
import com.trianglz.movieapp.data.repository.SettingsRepositoryImpl
import com.trianglz.movieapp.data.repository.TrendingRepositoryImpl
import com.trianglz.movieapp.domain.repository.MovieRepository
import com.trianglz.movieapp.domain.repository.RecentSearchesRepository
import com.trianglz.movieapp.domain.repository.SettingsRepository
import com.trianglz.movieapp.domain.repository.TrendingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

private const val DATABASE_NAME = "movies.db"
private const val SETTINGS_STORE = "settings"
private const val APPLICATION_SCOPE = "applicationScope"

val dataModule =
    module {
        single<DispatcherProvider> { DefaultDispatcherProvider }
        single(named(APPLICATION_SCOPE)) { CoroutineScope(SupervisorJob() + get<DispatcherProvider>().default) }
        single { createHttpClient(get()) }
        single<MovieApi> {
            when (get<ApiConfig>().source) {
                ApiSource.TMDB -> KtorTmdbApi(get(), get())
                ApiSource.CUSTOM_TRIANGLZ_API -> KtorCustomTrianglzApi(get(), get())
            }
        }
        single {
            Room
                .databaseBuilder(androidContext(), AppDatabase::class.java, DATABASE_NAME)
                .setQueryCoroutineContext(get<DispatcherProvider>().io)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }

        single { get<AppDatabase>().movieDao() }
        single { get<AppDatabase>().moviePageDao() }
        single { get<AppDatabase>().remoteKeysDao() }
        single { get<AppDatabase>().movieDetailDao() }
        single { get<AppDatabase>().trendingDao() }
        single { get<AppDatabase>().recentSearchDao() }

        singleOf(::MovieRemoteDataSourceImpl) bind MovieRemoteDataSource::class
        singleOf(::TrendingRemoteDataSourceImpl) bind TrendingRemoteDataSource::class
        singleOf(::RoomMovieLocalDataSource) bind MovieLocalDataSource::class
        singleOf(::RoomMovieDetailLocalDataSource) bind MovieDetailLocalDataSource::class
        singleOf(::RoomTrendingLocalDataSource) bind TrendingLocalDataSource::class
        singleOf(::RoomRecentSearchLocalDataSource) bind RecentSearchLocalDataSource::class
        single {
            PreferenceDataStoreFactory.create(
                produceFile = { androidContext().preferencesDataStoreFile(SETTINGS_STORE) },
            )
        }
        singleOf(::DataStoreSettingsLocalDataSource) bind SettingsLocalDataSource::class

        singleOf(::MovieRepositoryImpl) bind MovieRepository::class
        singleOf(::TrendingRepositoryImpl) bind TrendingRepository::class
        singleOf(::RecentSearchesRepositoryImpl) bind RecentSearchesRepository::class
        single<SettingsRepository> { SettingsRepositoryImpl(get(), get(named(APPLICATION_SCOPE))) }
    }
