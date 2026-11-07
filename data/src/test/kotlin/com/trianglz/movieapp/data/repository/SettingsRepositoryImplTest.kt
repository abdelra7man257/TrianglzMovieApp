package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.local.datasource.contracts.SettingsLocalDataSource
import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.model.AppSettings
import com.trianglz.movieapp.domain.model.ThemeMode
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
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
            every { observeSettings() } returns updates
        }

    @Test
    fun `settings expose what storage emits`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = SettingsRepositoryImpl(local)
            val firstSettings = async { repository.settings.first() }

            updates.emit(stored)

            assertEquals(stored, firstSettings.await())
        }

    @Test
    fun `settings follow later changes from storage`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = SettingsRepositoryImpl(local)
            val changed = AppSettings(ThemeMode.LIGHT, AppLanguage.ENGLISH)
            val collected = mutableListOf<AppSettings>()
            backgroundScope.launch { repository.settings.toList(collected) }

            updates.emit(stored)
            updates.emit(changed)

            assertEquals(listOf(stored, changed), collected)
        }

    @Test
    fun `writes are forwarded to storage`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = SettingsRepositoryImpl(local)

            repository.setThemeMode(ThemeMode.LIGHT)
            repository.setLanguage(AppLanguage.ENGLISH)

            coVerify(exactly = 1) { local.writeThemeMode(ThemeMode.LIGHT) }
            coVerify(exactly = 1) { local.writeLanguage(AppLanguage.ENGLISH) }
        }
}
