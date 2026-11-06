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

class MoviePageDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var local: RoomMovieLocalDataSource

    @Before
    fun setUp() {
        db = inMemoryDatabase()
        local = RoomMovieLocalDataSource(db.movieDao(), db.moviePageDao(), db.remoteKeysDao())
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun storePage_saves_the_movies_with_a_remote_key_each() =
        runTest {
            local.storePage(listOf(movieEntity(1), movieEntity(2)), nextPage = 2, clearExisting = false)

            assertEquals(2, local.getRemoteKeys(1)?.nextPage)
            assertEquals(2, local.getRemoteKeys(2)?.nextPage)
            assertEquals("Movie 2", local.observeMovie(2).first()?.title)
        }

    @Test
    fun storePage_with_no_next_page_stores_a_null_key() =
        runTest {
            local.storePage(listOf(movieEntity(1)), nextPage = null, clearExisting = false)

            assertNull(local.getRemoteKeys(1)?.nextPage)
            assertEquals(1, local.getRemoteKeys(1)?.movieId)
        }

    @Test
    fun an_append_keeps_the_existing_rows() =
        runTest {
            local.storePage(listOf(movieEntity(1)), nextPage = 2, clearExisting = false)
            local.storePage(listOf(movieEntity(2)), nextPage = 3, clearExisting = false)

            assertEquals("Movie 1", local.observeMovie(1).first()?.title)
            assertEquals("Movie 2", local.observeMovie(2).first()?.title)
            assertEquals(2, local.getRemoteKeys(1)?.nextPage)
            assertEquals(3, local.getRemoteKeys(2)?.nextPage)
        }

    @Test
    fun a_refresh_clears_the_old_movies_and_keys() =
        runTest {
            local.storePage(listOf(movieEntity(1), movieEntity(2)), nextPage = 2, clearExisting = false)

            local.storePage(listOf(movieEntity(3)), nextPage = 2, clearExisting = true)

            assertNull(local.observeMovie(1).first())
            assertNull(local.observeMovie(2).first())
            assertNull(local.getRemoteKeys(1))
            assertEquals("Movie 3", local.observeMovie(3).first()?.title)
        }

    @Test
    fun a_movie_already_stored_is_not_overwritten_by_an_append() =
        runTest {
            local.storePage(listOf(movieEntity(1, title = "Original")), nextPage = 2, clearExisting = false)

            local.storePage(listOf(movieEntity(1, title = "Changed")), nextPage = 3, clearExisting = false)

            assertEquals("Original", local.observeMovie(1).first()?.title)
            assertEquals(3, local.getRemoteKeys(1)?.nextPage)
        }

    @Test
    fun the_paging_source_is_ordered_by_position() =
        runTest {
            local.storePage(
                listOf(movieEntity(1, position = 2), movieEntity(2, position = 0), movieEntity(3, position = 1)),
                nextPage = 2,
                clearExisting = false,
            )

            val page =
                local.pagingSource().load(
                    androidx.paging.PagingSource.LoadParams
                        .Refresh(null, 10, false),
                )

            assertEquals(listOf(2, 3, 1), (page as androidx.paging.PagingSource.LoadResult.Page).data.map { it.id })
        }
}
