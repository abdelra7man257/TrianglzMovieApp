package com.trianglz.movieapp.data.di

import androidx.room.Room
import com.trianglz.movieapp.data.datasource.local.contracts.MovieDetailLocalDataSource
import com.trianglz.movieapp.data.datasource.local.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.datasource.local.impl.RoomMovieDetailLocalDataSource
import com.trianglz.movieapp.data.datasource.local.impl.RoomMovieLocalDataSource
import com.trianglz.movieapp.data.datasource.remote.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.data.datasource.remote.impl.MovieRemoteDataSourceImpl
import com.trianglz.movieapp.data.local.AppDatabase
import com.trianglz.movieapp.data.remote.contracts.TmdbApi
import com.trianglz.movieapp.data.remote.createHttpClient
import com.trianglz.movieapp.data.remote.impl.KtorTmdbApi
import com.trianglz.movieapp.data.repository.MovieRepositoryImpl
import com.trianglz.movieapp.domain.movie.MovieRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

private const val DATABASE_NAME = "movies.db"

val dataModule =
    module {
        single { createHttpClient(get()) }
        single<TmdbApi> { KtorTmdbApi(get()) }
        single {
            Room
                .databaseBuilder(androidContext(), AppDatabase::class.java, DATABASE_NAME)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }

        singleOf(::MovieRemoteDataSourceImpl) bind MovieRemoteDataSource::class
        singleOf(::RoomMovieLocalDataSource) bind MovieLocalDataSource::class
        singleOf(::RoomMovieDetailLocalDataSource) bind MovieDetailLocalDataSource::class

        singleOf(::MovieRepositoryImpl) bind MovieRepository::class
    }
