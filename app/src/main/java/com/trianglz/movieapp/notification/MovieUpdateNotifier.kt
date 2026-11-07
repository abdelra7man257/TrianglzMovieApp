package com.trianglz.movieapp.notification

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import com.trianglz.movieapp.MainActivity
import com.trianglz.movieapp.R
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.navigation.MOVIE_DEEP_LINK

private const val CHANNEL_ID = "movie_updates"

class MovieUpdateNotifier(
    private val context: Context,
) {
    @SuppressLint("MissingPermission")
    fun notifyUpdated(movie: Movie) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        createChannel(manager)
        val notification =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(context.getString(R.string.notification_movie_updated_title))
                .setContentText(context.getString(R.string.notification_movie_updated_text, movie.title))
                .setContentIntent(detailIntent(movie.id))
                .setAutoCancel(true)
                .build()
        manager.notify(movie.id, notification)
    }

    private fun createChannel(manager: NotificationManagerCompat) {
        val channel =
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = context.getString(R.string.notification_channel_description) }
        manager.createNotificationChannel(channel)
    }

    private fun detailIntent(movieId: Int): PendingIntent {
        val intent =
            Intent(Intent.ACTION_VIEW, "$MOVIE_DEEP_LINK/$movieId".toUri(), context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            context,
            movieId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
