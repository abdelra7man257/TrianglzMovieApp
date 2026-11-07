package com.trianglz.movieapp.common.snackbar

import com.trianglz.movieapp.common.event.EventChannel
import kotlinx.coroutines.flow.Flow

class SnackbarController {
    private val messageChannel = EventChannel<SnackbarMessage>()
    val messages: Flow<SnackbarMessage> = messageChannel.events

    fun show(message: SnackbarMessage) = messageChannel.send(message)
}
