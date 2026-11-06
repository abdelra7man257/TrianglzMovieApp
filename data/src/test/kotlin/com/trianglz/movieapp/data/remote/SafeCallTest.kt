package com.trianglz.movieapp.data.remote

import com.trianglz.movieapp.data.remote.client.safeCall
import com.trianglz.movieapp.domain.error.AppException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class SafeCallTest {
    @Test
    fun `returns success with the block value`() =
        runTest {
            assertEquals(5, safeCall { 5 }.getOrNull())
        }

    @Test
    fun `maps IOException to NoConnection`() =
        runTest {
            val error = safeCall<Unit> { throw IOException() }.exceptionOrNull()

            assertTrue(error is AppException.Network.NoConnection)
        }

    @Test
    fun `maps a socket timeout to Timeout`() =
        runTest {
            val error = safeCall<Unit> { throw java.net.SocketTimeoutException() }.exceptionOrNull()

            assertTrue(error is AppException.Network.Timeout)
        }

    @Test
    fun `maps serialization errors to Serialization`() =
        runTest {
            val error = safeCall<Unit> { throw SerializationException("bad") }.exceptionOrNull()

            assertTrue(error is AppException.Serialization)
        }

    @Test
    fun `maps anything else to Unknown`() =
        runTest {
            val error = safeCall<Unit> { throw IllegalStateException() }.exceptionOrNull()

            assertTrue(error is AppException.Unknown)
        }

    @Test
    fun `keeps an AppException as is`() =
        runTest {
            val original = AppException.Http.Server(500, "boom")

            assertSame(original, safeCall<Unit> { throw original }.exceptionOrNull())
        }

    @Test
    fun `rethrows cancellation instead of wrapping it`() =
        runTest {
            try {
                safeCall<Unit> { throw CancellationException("cancelled") }
                fail("expected CancellationException")
            } catch (_: CancellationException) {
            }
        }
}
