package com.trianglz.movieapp.data.remote.api.impl

import com.trianglz.movieapp.data.remote.api.contracts.TmdbApi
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

internal class KtorTmdbApi(
    private val client: HttpClient,
) : TmdbApi {
    override suspend fun discoverMovies(page: Int): Result<PagedResponseDto<MovieDto>> =
        safeCall {
            client
                .get("discover/movie") {
                    excludeAdultContent()
                    limitCertification()
                    parameter("sort_by", "popularity.desc")
                    parameter("page", page)
                }.body()
        }

    override suspend fun discoverTrending(releasedSince: String): Result<PagedResponseDto<MovieDto>> =
        safeCall {
            client
                .get("discover/movie") {
                    excludeAdultContent()
                    limitCertification()
                    parameter("sort_by", "popularity.desc")
                    parameter("primary_release_date.gte", releasedSince)
                    parameter("page", 1)
                }.body()
        }

    override suspend fun getGenres(): Result<GenreListDto> = safeCall { client.get("genre/movie/list").body() }

    override suspend fun searchMovies(
        query: String,
        page: Int,
    ): Result<PagedResponseDto<MovieDto>> =
        safeCall {
            client
                .get("search/movie") {
                    excludeAdultContent()
                    parameter("query", query)
                    parameter("page", page)
                }.body()
        }

    override suspend fun getMovieDetail(id: Int): Result<MovieDetailDto> =
        safeCall {
            client
                .get("movie/$id") {
                    parameter("append_to_response", "release_dates")
                }.body()
        }

    private fun HttpRequestBuilder.excludeAdultContent() {
        parameter("include_adult", false)
    }

    private fun HttpRequestBuilder.limitCertification() {
        parameter("certification_country", CERTIFICATION_COUNTRY)
        parameter("certification.lte", MAX_CERTIFICATION)
    }

    private companion object {
        const val CERTIFICATION_COUNTRY = "US"
        const val MAX_CERTIFICATION = "PG-13"
    }
}
