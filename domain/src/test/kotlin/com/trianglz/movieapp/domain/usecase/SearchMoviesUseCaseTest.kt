package com.trianglz.movieapp.domain.usecase

import androidx.paging.PagingData
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.repository.MovieRepository
import com.trianglz.movieapp.domain.usecase.search.SearchMoviesUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertSame
import org.junit.Test

class SearchMoviesUseCaseTest {
    private val repository = mockk<MovieRepository>()
    private val useCase = SearchMoviesUseCase(repository)

    private val popular = flowOf(PagingData.empty<Movie>())
    private val results = flowOf(PagingData.empty<Movie>())

    @Test
    fun `blank query returns the popular movies`() {
        every { repository.getMovies() } returns popular

        assertSame(popular, useCase("   "))
        verify(exactly = 0) { repository.searchMovies(any()) }
    }

    @Test
    fun `non blank query searches with the trimmed text`() {
        every { repository.searchMovies("batman") } returns results

        assertSame(results, useCase("  batman "))
        verify(exactly = 0) { repository.getMovies() }
    }
}
