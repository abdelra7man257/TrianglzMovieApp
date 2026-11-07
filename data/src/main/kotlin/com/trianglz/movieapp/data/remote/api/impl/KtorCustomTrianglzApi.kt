package com.trianglz.movieapp.data.remote.api.impl

import com.trianglz.movieapp.data.dispatcher.DispatcherProvider
import com.trianglz.movieapp.data.mapper.toDetailDto
import com.trianglz.movieapp.data.paging.FIRST_PAGE
import com.trianglz.movieapp.data.paging.PAGE_SIZE
import com.trianglz.movieapp.data.remote.api.CustomTrianglzApiEndpoint
import com.trianglz.movieapp.data.remote.api.CustomTrianglzApiQueryParameter
import com.trianglz.movieapp.data.remote.api.contracts.MovieApi
import com.trianglz.movieapp.data.remote.client.safeCall
import com.trianglz.movieapp.data.remote.dto.CustomTrianglzApiMovieDto
import com.trianglz.movieapp.data.remote.dto.GenreListDto
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.withContext

private const val TRENDING_PAGE_SIZE = 10

internal class KtorCustomTrianglzApi(
    private val client: HttpClient,
    private val dispatchers: DispatcherProvider,
) : MovieApi {
    override suspend fun discoverMovies(page: Int): Result<PagedResponseDto<MovieDto>> =
        getMoviePage(CustomTrianglzApiEndpoint.MOVIES, page, PAGE_SIZE)

    override suspend fun discoverTrending(releasedSince: String): Result<PagedResponseDto<MovieDto>> =
        getMoviePage(CustomTrianglzApiEndpoint.MOVIES, FIRST_PAGE, TRENDING_PAGE_SIZE)

    override suspend fun getGenres(): Result<GenreListDto> = Result.success(GenreListDto())

    override suspend fun searchMovies(
        query: String,
        page: Int,
    ): Result<PagedResponseDto<MovieDto>> =
        getMoviePage(CustomTrianglzApiEndpoint.SEARCH_MOVIES, page, PAGE_SIZE, query)

    override suspend fun getMovieDetail(id: Int): Result<MovieDetailDto> =
        safeCall {
            withContext(dispatchers.io) {
                client.get(CustomTrianglzApiEndpoint.movieDetail(id)).body<CustomTrianglzApiMovieDto>().toDetailDto()
            }
        }

    private suspend fun getMoviePage(
        endpoint: String,
        page: Int,
        pageSize: Int,
        searchQuery: String? = null,
    ): Result<PagedResponseDto<MovieDto>> =
        safeCall {
            withContext(dispatchers.io) {
                client
                    .get(endpoint) {
                        searchQuery?.let { parameter(CustomTrianglzApiQueryParameter.SEARCH_QUERY, it) }
                        parameter(CustomTrianglzApiQueryParameter.PAGE, page)
                        parameter(CustomTrianglzApiQueryParameter.PAGE_SIZE, pageSize)
                    }.body()
            }
        }
}
