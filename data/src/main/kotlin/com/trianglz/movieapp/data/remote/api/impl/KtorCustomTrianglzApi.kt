package com.trianglz.movieapp.data.remote.api.impl

import com.trianglz.movieapp.data.dispatcher.DispatcherProvider
import com.trianglz.movieapp.data.paging.PAGE_SIZE
import com.trianglz.movieapp.data.remote.api.contracts.MovieApi
import com.trianglz.movieapp.data.remote.client.safeCall
import com.trianglz.movieapp.data.remote.dto.CustomTrianglzApiMovieDto
import com.trianglz.movieapp.data.remote.dto.GenreDto
import com.trianglz.movieapp.data.remote.dto.GenreListDto
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.withContext

private const val TRENDING_COUNT = 10

internal class KtorCustomTrianglzApi(
    private val client: HttpClient,
    private val dispatchers: DispatcherProvider,
) : MovieApi {
    override suspend fun discoverMovies(page: Int): Result<PagedResponseDto<MovieDto>> =
        movies("api/movies", page, PAGE_SIZE)

    // The custom API has no trending endpoint; its list is ordered by popularity, so the top of it is used.
    override suspend fun discoverTrending(releasedSince: String): Result<PagedResponseDto<MovieDto>> =
        movies("api/movies", page = 1, size = TRENDING_COUNT)

    override suspend fun getGenres(): Result<GenreListDto> = Result.success(GenreListDto())

    override suspend fun searchMovies(
        query: String,
        page: Int,
    ): Result<PagedResponseDto<MovieDto>> = movies("api/movies/search", page, PAGE_SIZE, query)

    override suspend fun getMovieDetail(id: Int): Result<MovieDetailDto> =
        safeCall {
            withContext(dispatchers.io) {
                client.get("api/movies/$id").body<CustomTrianglzApiMovieDto>().toDetail()
            }
        }

    private suspend fun movies(
        path: String,
        page: Int,
        size: Int,
        query: String? = null,
    ): Result<PagedResponseDto<MovieDto>> =
        safeCall {
            withContext(dispatchers.io) {
                client
                    .get(path) {
                        query?.let { parameter("query", it) }
                        parameter("page", page)
                        parameter("size", size)
                    }.body()
            }
        }
}

private fun CustomTrianglzApiMovieDto.toDetail(): MovieDetailDto =
    MovieDetailDto(
        id = id,
        title = title,
        overview = overview,
        genres = genres.mapIndexed { index, name -> GenreDto(id = index + 1, name = name) },
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
    )
