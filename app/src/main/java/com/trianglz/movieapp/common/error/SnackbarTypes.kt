package com.trianglz.movieapp.common.error

import com.trianglz.movieapp.designsystem.component.feedback.SnackbarType
import com.trianglz.movieapp.domain.error.AppException

fun Throwable.toSnackbarType(): SnackbarType =
    when (this) {
        is AppException.Network.NoConnection -> SnackbarType.OFFLINE
        is AppException.Network.Timeout, is AppException.Http.Server -> SnackbarType.WARNING
        else -> SnackbarType.ERROR
    }
