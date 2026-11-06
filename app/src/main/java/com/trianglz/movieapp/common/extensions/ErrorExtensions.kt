package com.trianglz.movieapp.common.extensions

import androidx.annotation.StringRes
import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.component.feedback.SnackbarType
import com.trianglz.movieapp.domain.error.AppException

@StringRes
fun Throwable.toErrorMessageRes(): Int =
    when (this) {
        is AppException.Network.NoConnection -> R.string.error_no_internet_title
        is AppException.Network.Timeout -> R.string.error_timeout
        is AppException.Http.Unauthorized, is AppException.Http.Forbidden -> R.string.error_unauthorized
        is AppException.Http.NotFound -> R.string.error_not_found
        is AppException.Http.Server -> R.string.error_server
        else -> R.string.error_unknown
    }

fun Throwable.toSnackbarType(): SnackbarType =
    when (this) {
        is AppException.Network.NoConnection -> SnackbarType.OFFLINE
        is AppException.Network.Timeout, is AppException.Http.Server -> SnackbarType.WARNING
        else -> SnackbarType.ERROR
    }
