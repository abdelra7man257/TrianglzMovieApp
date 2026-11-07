package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.local.datasource.contracts.SettingsLocalDataSource
import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.model.AppSettings
import com.trianglz.movieapp.domain.model.ThemeMode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsRepositoryImplTest {
    private val stored = AppSettings(ThemeMode.DARK, AppLanguage.ARABIC)
    private val updates = MutableSharedFlow<AppSettings>()
    private val local =
        mockk<SettingsLocalDataSource>(relaxed = true) {
            coEvery { readSettings() } returns stored
            every { observeSettings() } returns updates
        }

    @Test
    fun `settings start with the value read from storage`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = SettingsRepositoryImpl(local, backgroundScope)

            assertEquals(stored, repository.settings.value)
        }

    @Test
    fun `settings follow later changes from storage`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = SettingsRepositoryImpl(local, backgroundScope)
            val changed = AppSettings(ThemeMode.LIGHT, AppLanguage.ENGLISH)

            updates.emit(changed)

            assertEquals(changed, repository.settings.value)
        }

    @Test
    fun `writes are forwarded to storage`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = SettingsRepositoryImpl(local, backgroundScope)

            repository.setThemeMode(ThemeMode.LIGHT)
            repository.setLanguage(AppLanguage.ENGLISH)

            coVerify(exactly = 1) { local.writeThemeMode(ThemeMode.LIGHT) }
            coVerify(exactly = 1) { local.writeLanguage(AppLanguage.ENGLISH) }
        }
}
