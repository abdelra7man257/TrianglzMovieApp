package com.trianglz.movieapp.testing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.trianglz.movieapp.domain.model.Movie
import kotlinx.coroutines.flow.flowOf

private val Idle = LoadState.NotLoading(endOfPaginationReached = false)
private val End = LoadState.NotLoading(endOfPaginationReached = true)

fun movie(id: Int) =
    Movie(
        id = id,
        title = "Movie $id",
        overview = "Overview $id",
        posterPath = null,
        releaseYear = 2020 + id,
        rating = 7.5,
    )

@Composable
fun rememberPagingItems(
    movies: List<Movie> = emptyList(),
    refresh: LoadState = if (movies.isEmpty()) End else Idle,
    append: LoadState = End,
): LazyPagingItems<Movie> {
    val flow =
        remember(movies, refresh, append) {
            flowOf(
                PagingData.from(
                    data = movies,
                    sourceLoadStates = LoadStates(refresh = refresh, prepend = End, append = append),
                ),
            )
        }
    return flow.collectAsLazyPagingItems()
}
