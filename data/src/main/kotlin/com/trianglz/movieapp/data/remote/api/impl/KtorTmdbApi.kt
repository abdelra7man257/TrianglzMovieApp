package com.trianglz.movieapp.data.remote.api.impl

import com.trianglz.movieapp.data.dispatcher.DispatcherProvider
import com.trianglz.movieapp.data.remote.api.contracts.MovieApi
import com.trianglz.movieapp.data.remote.client.CERTIFICATION_COUNTRY
import com.trianglz.movieapp.data.remote.client.MAX_CERTIFICATION
import com.trianglz.movieapp.data.remote.client.safeCall
import com.trianglz.movieapp.data.remote.dto.GenreListDto
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.withContext

internal class KtorTmdbApi(
    private val client: HttpClient,
    private val dispatchers: DispatcherProvider,
) : MovieApi {
    override suspend fun discoverMovies(page: Int): Result<PagedResponseDto<MovieDto>> = discover(page)

    override suspend fun discoverTrending(releasedSince: String): Result<PagedResponseDto<MovieDto>> =
        discover(page = 1) { parameter("primary_release_date.gte", releasedSince) }

    override suspend fun getGenres(): Result<GenreListDto> = request { client.get("genre/movie/list").body() }

    override suspend fun searchMovies(
        query: String,
        page: Int,
    ): Result<PagedResponseDto<MovieDto>> =
        request {
            client
                .get("search/movie") {
                    excludeAdultContent()
                    parameter("query", query)
                    parameter("page", page)
                }.body()
        }

    override suspend fun getMovieDetail(id: Int): Result<MovieDetailDto> =
        request {
            client
                .get("movie/$id") {
                    parameter("append_to_response", "release_dates")
                }.body()
        }

    private suspend fun discover(
        page: Int,
        extra: HttpRequestBuilder.() -> Unit = {},
    ): Result<PagedResponseDto<MovieDto>> =
        request {
            client
                .get("discover/movie") {
                    excludeAdultContent()
                    limitCertification()
                    parameter("sort_by", "popularity.desc")
                    parameter("page", page)
                    extra()
                }.body()
        }

    private suspend inline fun <T> request(crossinline block: suspend () -> T): Result<T> =
        safeCall { withContext(dispatchers.io) { block() } }

    private fun HttpRequestBuilder.excludeAdultContent() {
        parameter("include_adult", false)
    }

    private fun HttpRequestBuilder.limitCertification() {
        parameter("certification_country", CERTIFICATION_COUNTRY)
        parameter("certification.lte", MAX_CERTIFICATION)
    }
}
