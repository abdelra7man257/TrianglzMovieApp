package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.local.datasource.contracts.RecentSearchLocalDataSource
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RecentSearchesRepositoryImplTest {
    private val local = mockk<RecentSearchLocalDataSource>(relaxed = true)
    private val repository = RecentSearchesRepositoryImpl(local)

    @Test
    fun `observeRecent asks for the six most recent terms`() =
        runTest {
            every { local.observeRecent(6) } returns flowOf(listOf("batman", "dune"))

            assertEquals(listOf("batman", "dune"), repository.observeRecent().first())
        }

    @Test
    fun `save stores the term and keeps the latest twenty`() =
        runTest {
            repository.save("batman")

            coVerify(exactly = 1) { local.save("batman", any(), 20) }
        }
}
