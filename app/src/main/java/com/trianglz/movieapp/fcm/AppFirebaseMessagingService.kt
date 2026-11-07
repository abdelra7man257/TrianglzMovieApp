package com.trianglz.movieapp.fcm

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.trianglz.movieapp.BuildConfig

private const val LOG_TAG = "AppFcmService"

class AppFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        // Debug only, so a test push can be sent from the Firebase console.
        if (BuildConfig.DEBUG) Log.d(LOG_TAG, "FCM token: $token")
    }
}
