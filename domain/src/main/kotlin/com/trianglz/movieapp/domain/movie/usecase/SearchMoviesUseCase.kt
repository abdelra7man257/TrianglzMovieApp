package com.trianglz.movieapp.domain.movie.usecase

import androidx.paging.PagingData
import com.trianglz.movieapp.domain.movie.Movie
import com.trianglz.movieapp.domain.movie.MovieRepository
import kotlinx.coroutines.flow.Flow

class SearchMoviesUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(query: String): Flow<PagingData<Movie>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) repository.getMovies() else repository.searchMovies(trimmed)
    }
}
