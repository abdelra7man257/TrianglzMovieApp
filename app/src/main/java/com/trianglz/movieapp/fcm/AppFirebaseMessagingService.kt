package com.trianglz.movieapp.fcm

import android.util.Log
import androidx.work.WorkManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.trianglz.movieapp.BuildConfig
import com.trianglz.movieapp.work.enqueueCachedMovieUpdate

private const val LOG_TAG = "AppFcmService"

class AppFirebaseMessagingService : FirebaseMessagingService() {
    @Deprecated("Deprecated in Java")
    override fun onNewToken(token: String) {
        if (BuildConfig.DEBUG) Log.d(LOG_TAG, "FCM token: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        message.data.toMovie()?.let { WorkManager.getInstance(this).enqueueCachedMovieUpdate(it) }
    }
}
