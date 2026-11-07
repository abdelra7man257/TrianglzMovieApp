package com.trianglz.movieapp.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.usecase.movie.UpdateCachedMovieUseCase
import com.trianglz.movieapp.fcm.toMovie
import com.trianglz.movieapp.fcm.toPayload
import com.trianglz.movieapp.notification.MovieUpdateNotifier
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val MAX_ATTEMPTS = 3

class UpdateCachedMovieWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params),
    KoinComponent {
    private val updateCachedMovie: UpdateCachedMovieUseCase by inject()
    private val notifier: MovieUpdateNotifier by inject()

    override suspend fun doWork(): Result {
        val movie = inputData.keyValueMap.mapValues { it.value.toString() }.toMovie() ?: return Result.failure()
        return updateCachedMovie(movie).fold(
            onSuccess = { updated ->
                if (updated) notifier.notifyUpdated(movie)
                Result.success()
            },
            onFailure = { if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure() },
        )
    }
}

fun WorkManager.enqueueCachedMovieUpdate(movie: Movie) {
    val request =
        OneTimeWorkRequestBuilder<UpdateCachedMovieWorker>()
            .setInputData(Data.Builder().putAll(movie.toPayload()).build())
            .build()
    enqueueUniqueWork("update-movie-${movie.id}", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
}
