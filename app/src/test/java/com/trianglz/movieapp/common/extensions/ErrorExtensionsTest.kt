package com.trianglz.movieapp.common.extensions

import com.trianglz.movieapp.R
import com.trianglz.movieapp.designsystem.component.feedback.SnackbarType
import com.trianglz.movieapp.domain.error.AppException
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorExtensionsTest {
    @Test
    fun `each error maps to its message`() {
        assertEquals(R.string.error_no_internet_title, AppException.Network.NoConnection().toErrorMessageRes())
        assertEquals(R.string.error_timeout, AppException.Network.Timeout().toErrorMessageRes())
        assertEquals(R.string.error_unauthorized, AppException.Http.Unauthorized("x").toErrorMessageRes())
        assertEquals(R.string.error_unauthorized, AppException.Http.Forbidden("x").toErrorMessageRes())
        assertEquals(R.string.error_not_found, AppException.Http.NotFound("x").toErrorMessageRes())
        assertEquals(R.string.error_server, AppException.Http.Server(500, "x").toErrorMessageRes())
    }

    @Test
    fun `other errors map to the generic message`() {
        assertEquals(R.string.error_unknown, AppException.Http.Client(400, "x").toErrorMessageRes())
        assertEquals(R.string.error_unknown, AppException.Serialization().toErrorMessageRes())
        assertEquals(R.string.error_unknown, AppException.Unknown().toErrorMessageRes())
        assertEquals(R.string.error_unknown, IllegalStateException().toErrorMessageRes())
    }

    @Test
    fun `being offline is shown as the offline snackbar`() {
        assertEquals(SnackbarType.OFFLINE, AppException.Network.NoConnection().toSnackbarType())
    }

    @Test
    fun `timeouts and server errors are warnings`() {
        assertEquals(SnackbarType.WARNING, AppException.Network.Timeout().toSnackbarType())
        assertEquals(SnackbarType.WARNING, AppException.Http.Server(503, "x").toSnackbarType())
    }

    @Test
    fun `everything else is an error snackbar`() {
        assertEquals(SnackbarType.ERROR, AppException.Http.Unauthorized("x").toSnackbarType())
        assertEquals(SnackbarType.ERROR, AppException.Http.NotFound("x").toSnackbarType())
        assertEquals(SnackbarType.ERROR, AppException.Serialization().toSnackbarType())
        assertEquals(SnackbarType.ERROR, RuntimeException().toSnackbarType())
    }
}
