package com.trianglz.movieapp.common.event

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

class EventChannel<E> {
    private val channel = Channel<E>(Channel.BUFFERED)
    val events: Flow<E> = channel.receiveAsFlow()

    fun send(event: E) {
        channel.trySend(event)
    }
}
