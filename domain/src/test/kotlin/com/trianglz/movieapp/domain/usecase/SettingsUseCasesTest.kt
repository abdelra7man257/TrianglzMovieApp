package com.trianglz.movieapp.domain.usecase

import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.model.AppSettings
import com.trianglz.movieapp.domain.model.ThemeMode
import com.trianglz.movieapp.domain.repository.SettingsRepository
import com.trianglz.movieapp.domain.usecase.settings.ObserveSettingsUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetLanguageUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetThemeModeUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Test

class SettingsUseCasesTest {
    private val repository = mockk<SettingsRepository>(relaxed = true)

    @Test
    fun `ObserveSettings exposes the repository settings`() {
        val settings = MutableStateFlow(AppSettings(ThemeMode.SYSTEM, AppLanguage.ENGLISH))
        every { repository.settings } returns settings

        assertSame(settings, ObserveSettingsUseCase(repository)())
    }

    @Test
    fun `SetThemeMode forwards the mode`() =
        runTest {
            SetThemeModeUseCase(repository)(ThemeMode.DARK)

            coVerify(exactly = 1) { repository.setThemeMode(ThemeMode.DARK) }
        }

    @Test
    fun `SetLanguage forwards the language`() =
        runTest {
            SetLanguageUseCase(repository)(AppLanguage.ARABIC)

            coVerify(exactly = 1) { repository.setLanguage(AppLanguage.ARABIC) }
        }
}
