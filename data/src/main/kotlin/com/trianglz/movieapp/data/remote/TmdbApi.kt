package com.trianglz.movieapp.data.remote

import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import com.trianglz.movieapp.domain.language.LanguageProvider
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class TmdbApi(
    private val client: HttpClient,
    private val languageProvider: LanguageProvider,
) {
    suspend fun discoverMovies(page: Int): Result<PagedResponseDto<MovieDto>> =
        safeCall {
            client
                .get("discover/movie") {
                    applyLanguage()
                    excludeAdultContent()
                    limitCertification()
                    parameter("sort_by", "popularity.desc")
                    parameter("page", page)
                }.body()
        }

    suspend fun searchMovies(
        query: String,
        page: Int,
    ): Result<PagedResponseDto<MovieDto>> =
        safeCall {
            client
                .get("search/movie") {
                    applyLanguage()
                    excludeAdultContent()
                    parameter("query", query)
                    parameter("page", page)
                }.body()
        }

    suspend fun getMovieDetail(id: Int): Result<MovieDetailDto> =
        safeCall {
            client
                .get("movie/$id") {
                    applyLanguage()
                }.body()
        }

    private fun HttpRequestBuilder.applyLanguage() {
        parameter("language", languageProvider.currentLanguageTag())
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
