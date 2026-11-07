package com.trianglz.movieapp.data.remote

import com.trianglz.movieapp.data.remote.api.contracts.MovieApi
import com.trianglz.movieapp.data.remote.datasource.impl.MovieRemoteDataSourceImpl
import com.trianglz.movieapp.data.remote.datasource.impl.TrendingRemoteDataSourceImpl
import com.trianglz.movieapp.data.remote.dto.GenreListDto
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RemoteDataSourcesTest {
    private val api = mockk<MovieApi>()
    private val paged = Result.success(PagedResponseDto<MovieDto>(1, emptyList(), 1, 0))

    @Test
    fun `movie data source delegates popular, search and detail to the api`() =
        runTest {
            val detail = Result.success(MovieDetailDto(id = 1, title = "T"))
            coEvery { api.discoverMovies(2) } returns paged
            coEvery { api.searchMovies("q", 3) } returns paged
            coEvery { api.getMovieDetail(1) } returns detail
            val source = MovieRemoteDataSourceImpl(api)

            assertEquals(paged, source.getPopularMovies(2))
            assertEquals(paged, source.searchMovies("q", 3))
            assertEquals(detail, source.getMovieDetail(1))
        }

    @Test
    fun `trending data source delegates trending and genres to the api`() =
        runTest {
            val genres = Result.success(GenreListDto(emptyList()))
            coEvery { api.discoverTrending("2026-01-01") } returns paged
            coEvery { api.getGenres() } returns genres
            val source = TrendingRemoteDataSourceImpl(api)

            assertEquals(paged, source.getTrendingMovies("2026-01-01"))
            assertEquals(genres, source.getGenres())
        }
}
