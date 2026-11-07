package com.trianglz.movieapp.data.local

import com.trianglz.movieapp.data.local.database.AppDatabase
import com.trianglz.movieapp.data.local.datasource.impl.RoomMovieLocalDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class MovieDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var local: RoomMovieLocalDataSource

    @Before
    fun setUp() {
        db = inMemoryDatabase()
        local = RoomMovieLocalDataSource(db.movieDao(), db.moviePageDao(), db.remoteKeysDao())
    }

    @After
    fun tearDown() = db.close()

    private suspend fun store(vararg movies: com.trianglz.movieapp.data.local.entity.MovieEntity) =
        local.storePage(movies.toList(), nextPage = 2, clearExisting = false)

    @Test
    fun observeMovie_emits_the_stored_row_and_null_when_missing() =
        runTest {
            store(movieEntity(1))

            assertEquals("Movie 1", local.observeMovie(1).first()?.title)
            assertNull(local.observeMovie(99).first())
        }

    @Test
    fun searchByTitle_matches_a_substring_ignoring_case() =
        runTest {
            store(movieEntity(1, title = "The Dune Runner"), movieEntity(2, title = "Garden"))

            assertEquals(listOf(1), local.searchByTitle("dune", 10).map { it.id })
        }

    @Test
    fun searchByTitle_orders_by_position_and_respects_the_limit() =
        runTest {
            store(
                movieEntity(1, position = 3, title = "Star C"),
                movieEntity(2, position = 1, title = "Star A"),
                movieEntity(3, position = 2, title = "Star B"),
            )

            assertEquals(listOf(2, 3, 1), local.searchByTitle("Star", 10).map { it.id })
            assertEquals(listOf(2, 3), local.searchByTitle("Star", 2).map { it.id })
        }

    @Test
    fun searchByTitle_treats_percent_as_a_literal() =
        runTest {
            store(movieEntity(1, title = "100% Wolf"), movieEntity(2, title = "Wolf Pack"))

            assertEquals(listOf(1), local.searchByTitle("%", 10).map { it.id })
        }

    @Test
    fun searchByTitle_treats_underscore_as_a_literal() =
        runTest {
            store(movieEntity(1, title = "Snake_Eyes"), movieEntity(2, title = "Snake Eyes"))

            assertEquals(listOf(1), local.searchByTitle("e_E", 10).map { it.id })
        }

    @Test
    fun searchByTitle_treats_backslash_as_a_literal() =
        runTest {
            store(movieEntity(1, title = "A\\B"), movieEntity(2, title = "AB"))

            assertEquals(listOf(1), local.searchByTitle("\\", 10).map { it.id })
        }

    @Test
    fun searchByTitle_returns_nothing_when_nothing_matches() =
        runTest {
            store(movieEntity(1))

            assertEquals(emptyList<Int>(), local.searchByTitle("zzz", 10).map { it.id })
        }
}
