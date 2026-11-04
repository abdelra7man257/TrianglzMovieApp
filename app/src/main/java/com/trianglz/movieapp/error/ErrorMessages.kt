package com.trianglz.movieapp.error

import androidx.annotation.StringRes
import com.trianglz.movieapp.R
import com.trianglz.movieapp.domain.error.AppException

@StringRes
fun Throwable.toErrorMessageRes(): Int =
    when (this) {
        is AppException.Network.NoConnection -> R.string.error_no_connection
        is AppException.Network.Timeout -> R.string.error_timeout
        is AppException.Http.Unauthorized, is AppException.Http.Forbidden -> R.string.error_unauthorized
        is AppException.Http.Server -> R.string.error_server
        else -> R.string.error_unknown
    }
