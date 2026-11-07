package com.trianglz.movieapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.trianglz.movieapp.data.local.dao.MovieDao
import com.trianglz.movieapp.data.local.dao.MovieDetailDao
import com.trianglz.movieapp.data.local.dao.MoviePageDao
import com.trianglz.movieapp.data.local.dao.RecentSearchDao
import com.trianglz.movieapp.data.local.dao.RemoteKeysDao
import com.trianglz.movieapp.data.local.dao.TrendingDao
import com.trianglz.movieapp.data.local.entity.MovieDetailEntity
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.entity.RecentSearchEntity
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity
import com.trianglz.movieapp.data.local.entity.TrendingEntity

@Database(
    entities = [
        MovieEntity::class,
        RemoteKeysEntity::class,
        MovieDetailEntity::class,
        TrendingEntity::class,
        RecentSearchEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao

    abstract fun moviePageDao(): MoviePageDao

    abstract fun remoteKeysDao(): RemoteKeysDao

    abstract fun movieDetailDao(): MovieDetailDao

    abstract fun trendingDao(): TrendingDao

    abstract fun recentSearchDao(): RecentSearchDao
}
