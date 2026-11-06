package com.trianglz.movieapp.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.trianglz.movieapp.data.local.database.AppDatabase
import com.trianglz.movieapp.data.local.entity.MovieEntity

fun inMemoryDatabase(): AppDatabase =
    Room
        .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()

fun movieEntity(
    id: Int,
    position: Int = id,
    title: String = "Movie $id",
) = MovieEntity(id, position, title, "Overview", null, null, 2024, 7.0)
