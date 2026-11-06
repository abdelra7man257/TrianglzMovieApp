package com.trianglz.movieapp.data.local

import com.trianglz.movieapp.data.local.database.AppDatabase
import com.trianglz.movieapp.data.local.entity.MovieDetailEntity
import com.trianglz.movieapp.data.local.entity.RecentSearchEntity
import com.trianglz.movieapp.data.local.entity.TrendingEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class OtherDaosTest {
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        db = inMemoryDatabase()
    }

    @After
    fun tearDown() = db.close()

    private fun trending(
        id: Int,
        rank: Int,
    ) = TrendingEntity(id, rank, "Trending $id", null, null, 2024, 8.0, "Drama")

    private fun detail(
        id: Int,
        title: String,
    ) = MovieDetailEntity(
        id,
        title,
        null,
        "Overview",
        "[]",
        90,
        null,
        null,
        2024,
        7.0,
        10,
        null,
        null,
        null,
        null,
        null,
    )

    @Test
    fun trending_is_observed_in_rank_order() =
        runTest {
            db.trendingDao().replaceAll(listOf(trending(1, rank = 2), trending(2, rank = 0), trending(3, rank = 1)))

            assertEquals(
                listOf(2, 3, 1),
                db
                    .trendingDao()
                    .observe()
                    .first()
                    .map { it.id },
            )
        }

    @Test
    fun trending_replaceAll_drops_the_previous_rows() =
        runTest {
            db.trendingDao().replaceAll(listOf(trending(1, 0), trending(2, 1)))

            db.trendingDao().replaceAll(listOf(trending(3, 0)))

            assertEquals(
                listOf(3),
                db
                    .trendingDao()
                    .observe()
                    .first()
                    .map { it.id },
            )
        }

    @Test
    fun detail_upsert_inserts_then_updates_the_same_row() =
        runTest {
            db.movieDetailDao().upsert(detail(1, "First"))
            db.movieDetailDao().upsert(detail(1, "Second"))

            assertEquals(
                "Second",
                db
                    .movieDetailDao()
                    .observe(1)
                    .first()
                    ?.title,
            )
        }

    @Test
    fun detail_observe_is_null_when_nothing_is_stored() =
        runTest {
            assertNull(db.movieDetailDao().observe(5).first())
        }

    @Test
    fun recent_searches_are_newest_first_and_limited() =
        runTest {
            val dao = db.recentSearchDao()
            dao.saveAndTrim(RecentSearchEntity("a", 1), keep = 10)
            dao.saveAndTrim(RecentSearchEntity("b", 2), keep = 10)
            dao.saveAndTrim(RecentSearchEntity("c", 3), keep = 10)

            assertEquals(listOf("c", "b", "a"), dao.observe(10).first())
            assertEquals(listOf("c", "b"), dao.observe(2).first())
        }

    @Test
    fun saving_an_existing_term_moves_it_to_the_front_without_a_duplicate() =
        runTest {
            val dao = db.recentSearchDao()
            dao.saveAndTrim(RecentSearchEntity("a", 1), keep = 10)
            dao.saveAndTrim(RecentSearchEntity("b", 2), keep = 10)

            dao.saveAndTrim(RecentSearchEntity("a", 3), keep = 10)

            assertEquals(listOf("a", "b"), dao.observe(10).first())
        }

    @Test
    fun saveAndTrim_keeps_only_the_newest_terms() =
        runTest {
            val dao = db.recentSearchDao()
            dao.saveAndTrim(RecentSearchEntity("a", 1), keep = 2)
            dao.saveAndTrim(RecentSearchEntity("b", 2), keep = 2)
            dao.saveAndTrim(RecentSearchEntity("c", 3), keep = 2)

            assertEquals(listOf("c", "b"), dao.observe(10).first())
        }
}
