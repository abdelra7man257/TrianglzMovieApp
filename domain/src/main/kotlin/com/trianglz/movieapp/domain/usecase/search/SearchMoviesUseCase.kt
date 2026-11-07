package com.trianglz.movieapp.domain.usecase.search

import androidx.paging.PagingData
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.SearchSummary
import com.trianglz.movieapp.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow

class SearchMoviesUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(
        query: String,
        onSummary: (SearchSummary) -> Unit,
    ): Flow<PagingData<Movie>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) repository.getMovies() else repository.searchMovies(trimmed, onSummary)
    }
}
