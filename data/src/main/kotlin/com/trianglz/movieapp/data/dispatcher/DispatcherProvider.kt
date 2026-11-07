package com.trianglz.movieapp.data.dispatcher

import kotlinx.coroutines.CoroutineDispatcher

internal interface DispatcherProvider {
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}
