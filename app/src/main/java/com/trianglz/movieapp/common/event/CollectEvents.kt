package com.trianglz.movieapp.common.event

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Composable
fun <E> CollectEvents(
    events: Flow<E>,
    onEvent: suspend (E) -> Unit,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnEvent = rememberUpdatedState(onEvent)
    LaunchedEffect(lifecycle, events) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            events.collect { event -> this@repeatOnLifecycle.launch { currentOnEvent.value(event) } }
        }
    }
}
