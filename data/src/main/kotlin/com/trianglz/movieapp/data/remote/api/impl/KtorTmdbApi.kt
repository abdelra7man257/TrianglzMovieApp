package com.trianglz.movieapp.data.remote.api.impl

import com.trianglz.movieapp.data.dispatcher.DispatcherProvider
import com.trianglz.movieapp.data.paging.FIRST_PAGE
import com.trianglz.movieapp.data.remote.api.TmdbEndpoint
import com.trianglz.movieapp.data.remote.api.TmdbQueryParameter
import com.trianglz.movieapp.data.remote.api.TmdbQueryValue
import com.trianglz.movieapp.data.remote.api.contracts.MovieApi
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
        discover(page = FIRST_PAGE) { parameter(TmdbQueryParameter.RELEASED_SINCE, releasedSince) }

    override suspend fun getGenres(): Result<GenreListDto> = request { client.get(TmdbEndpoint.MOVIE_GENRES).body() }

    override suspend fun searchMovies(
        query: String,
        page: Int,
    ): Result<PagedResponseDto<MovieDto>> =
        request {
            client
                .get(TmdbEndpoint.SEARCH_MOVIES) {
                    excludeAdultContent()
                    parameter(TmdbQueryParameter.SEARCH_QUERY, query)
                    parameter(TmdbQueryParameter.PAGE, page)
                }.body()
        }

    override suspend fun getMovieDetail(id: Int): Result<MovieDetailDto> =
        request {
            client
                .get(TmdbEndpoint.movieDetail(id)) {
                    parameter(TmdbQueryParameter.APPEND_TO_RESPONSE, TmdbQueryValue.APPEND_RELEASE_DATES)
                }.body()
        }

    private suspend fun discover(
        page: Int,
        extra: HttpRequestBuilder.() -> Unit = {},
    ): Result<PagedResponseDto<MovieDto>> =
        request {
            client
                .get(TmdbEndpoint.DISCOVER_MOVIES) {
                    excludeAdultContent()
                    limitCertification()
                    parameter(TmdbQueryParameter.SORT_BY, TmdbQueryValue.SORT_BY_POPULARITY_DESCENDING)
                    parameter(TmdbQueryParameter.PAGE, page)
                    extra()
                }.body()
        }

    private suspend inline fun <T> request(crossinline block: suspend () -> T): Result<T> =
        safeCall { withContext(dispatchers.io) { block() } }

    private fun HttpRequestBuilder.excludeAdultContent() {
        parameter(TmdbQueryParameter.INCLUDE_ADULT, TmdbQueryValue.INCLUDE_ADULT)
    }

    private fun HttpRequestBuilder.limitCertification() {
        parameter(TmdbQueryParameter.CERTIFICATION_COUNTRY, TmdbQueryValue.CERTIFICATION_COUNTRY)
        parameter(TmdbQueryParameter.MAX_CERTIFICATION, TmdbQueryValue.MAX_CERTIFICATION)
    }
}
