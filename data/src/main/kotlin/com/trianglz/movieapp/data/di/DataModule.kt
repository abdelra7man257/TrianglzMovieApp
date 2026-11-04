package com.trianglz.movieapp.data.di

import androidx.room.Room
import com.trianglz.movieapp.data.local.AppDatabase
import com.trianglz.movieapp.data.remote.TmdbApi
import com.trianglz.movieapp.data.remote.createHttpClient
import com.trianglz.movieapp.data.repository.MovieRepositoryImpl
import com.trianglz.movieapp.domain.movie.MovieRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private const val DATABASE_NAME = "movies.db"

val dataModule =
    module {
        single { createHttpClient(get()) }
        single { TmdbApi(get()) }
        single {
            Room
                .databaseBuilder(androidContext(), AppDatabase::class.java, DATABASE_NAME)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
        single { get<AppDatabase>().movieDao() }
        single { get<AppDatabase>().remoteKeysDao() }
        single { get<AppDatabase>().movieDetailDao() }
        single<MovieRepository> { MovieRepositoryImpl(get(), get(), get(), get()) }
    }
