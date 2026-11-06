package com.trianglz.movieapp.domain.usecase

import com.trianglz.movieapp.domain.repository.RecentSearchesRepository
import com.trianglz.movieapp.domain.usecase.search.SaveRecentSearchUseCase
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SaveRecentSearchUseCaseTest {
    private val repository = mockk<RecentSearchesRepository>(relaxed = true)
    private val useCase = SaveRecentSearchUseCase(repository)

    @Test
    fun `saves the trimmed query`() =
        runTest {
            useCase("  batman  ")

            coVerify(exactly = 1) { repository.save("batman") }
        }

    @Test
    fun `ignores blank queries`() =
        runTest {
            useCase("")
            useCase("   ")

            coVerify(exactly = 0) { repository.save(any()) }
        }
}
