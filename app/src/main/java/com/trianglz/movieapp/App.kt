package com.trianglz.movieapp

import android.app.Application
import com.google.firebase.messaging.FirebaseMessaging
import com.trianglz.movieapp.data.remote.client.ApiSource
import com.trianglz.movieapp.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

private const val MOVIE_UPDATES_TOPIC = "movie-updates"

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            modules(appModules)
        }
        if (BuildConfig.API_SOURCE == ApiSource.CUSTOM_TRIANGLZ_API.name) {
            FirebaseMessaging.getInstance().subscribeToTopic(MOVIE_UPDATES_TOPIC)
        }
    }
}
