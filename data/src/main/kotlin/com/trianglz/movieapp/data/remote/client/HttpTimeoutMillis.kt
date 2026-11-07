package com.trianglz.movieapp.data.remote.client

internal object HttpTimeoutMillis {
    const val CONNECT = 15_000L
    const val SOCKET = 30_000L
    const val REQUEST = 30_000L
}
