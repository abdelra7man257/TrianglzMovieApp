package com.trianglz.movieapp.data.remote.api

import com.trianglz.movieapp.data.dispatcher.DispatcherProvider
import com.trianglz.movieapp.data.remote.api.impl.KtorTmdbApi
import com.trianglz.movieapp.domain.error.AppException
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class KtorTmdbApiTest {
    private val requests = mutableListOf<HttpRequestData>()

    private val dispatchers =
        object : DispatcherProvider {
            override val io: CoroutineDispatcher = Dispatchers.Unconfined
            override val default: CoroutineDispatcher = Dispatchers.Unconfined
        }

    private fun api(handler: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): KtorTmdbApi {
        val client =
            HttpClient(
                MockEngine { request ->
                    requests += request
                    handler(request)
                },
            ) {
                expectSuccess = true
                install(ContentNegotiation) {
                    json(Json { ignoreUnknownKeys = true })
                }
            }
        return KtorTmdbApi(client, dispatchers)
    }

    private fun MockRequestHandleScope.json(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

    private val page =
        """{"page":1,"results":[{"id":1,"title":"A","vote_average":7.5}],"total_pages":3,"total_results":60}"""

    @Test
    fun `discoverMovies sends the content filter, sort and page`() =
        runTest {
            val result = api { json(page) }.discoverMovies(2)

            val url = requests.single().url
            assertEquals("/discover/movie", url.encodedPath)
            assertEquals("false", url.parameters["include_adult"])
            assertEquals("US", url.parameters["certification_country"])
            assertEquals("PG-13", url.parameters["certification.lte"])
            assertEquals("popularity.desc", url.parameters["sort_by"])
            assertEquals("2", url.parameters["page"])
            assertEquals(3, result.getOrThrow().totalPages)
            assertEquals(
                "A",
                result
                    .getOrThrow()
                    .results
                    .single()
                    .title,
            )
        }

    @Test
    fun `discoverTrending adds the release date lower bound on page one`() =
        runTest {
            api { json(page) }.discoverTrending("2026-01-01")

            val url = requests.single().url
            assertEquals("2026-01-01", url.parameters["primary_release_date.gte"])
            assertEquals("1", url.parameters["page"])
            assertEquals("PG-13", url.parameters["certification.lte"])
        }

    @Test
    fun `searchMovies excludes adult content but sends no certification filter`() =
        runTest {
            api { json(page) }.searchMovies("dune", 3)

            val url = requests.single().url
            assertEquals("/search/movie", url.encodedPath)
            assertEquals("dune", url.parameters["query"])
            assertEquals("3", url.parameters["page"])
            assertEquals("false", url.parameters["include_adult"])
            assertEquals(null, url.parameters["certification.lte"])
        }

    @Test
    fun `getMovieDetail requests release dates with the detail`() =
        runTest {
            val result = api { json("""{"id":5,"title":"Five"}""") }.getMovieDetail(5)

            val url = requests.single().url
            assertEquals("/movie/5", url.encodedPath)
            assertEquals("release_dates", url.parameters["append_to_response"])
            assertEquals("Five", result.getOrThrow().title)
        }

    @Test
    fun `401 maps to Unauthorized with the parsed error body`() =
        runTest {
            val body = """{"status_code":7,"status_message":"Invalid API key"}"""

            val error = api { json(body, HttpStatusCode.Unauthorized) }.discoverMovies(1).exceptionOrNull()

            assertTrue(error is AppException.Http.Unauthorized)
            assertEquals("Invalid API key", (error as AppException.Http.Unauthorized).errorBody?.message)
        }

    @Test
    fun `404 maps to NotFound`() =
        runTest {
            val error = api { json("{}", HttpStatusCode.NotFound) }.getMovieDetail(1).exceptionOrNull()

            assertTrue(error is AppException.Http.NotFound)
        }

    @Test
    fun `429 maps to a client error with its code`() =
        runTest {
            val error = api { json("{}", HttpStatusCode.TooManyRequests) }.discoverMovies(1).exceptionOrNull()

            assertEquals(429, (error as AppException.Http.Client).code)
        }

    @Test
    fun `5xx maps to Server`() =
        runTest {
            val error = api { respond("", HttpStatusCode.BadGateway) }.discoverMovies(1).exceptionOrNull()

            assertEquals(502, (error as AppException.Http.Server).code)
        }

    @Test
    fun `malformed json maps to Serialization`() =
        runTest {
            val error = api { json("""{"page":""") }.discoverMovies(1).exceptionOrNull()

            assertTrue(error is AppException.Serialization)
        }

    @Test
    fun `a body missing required fields maps to Serialization`() =
        runTest {
            val error = api { json("""{"unexpected":true}""") }.discoverMovies(1).exceptionOrNull()

            assertTrue(error is AppException.Serialization)
        }

    @Test
    fun `an IO failure maps to NoConnection`() =
        runTest {
            val error = api { throw IOException("offline") }.discoverMovies(1).exceptionOrNull()

            assertTrue(error is AppException.Network.NoConnection)
        }
}
