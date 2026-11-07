package com.trianglz.movieapp.root.viewmodel

import app.cash.turbine.test
import com.trianglz.movieapp.domain.model.AppLanguage
import com.trianglz.movieapp.domain.model.AppSettings
import com.trianglz.movieapp.domain.model.ThemeMode
import com.trianglz.movieapp.domain.usecase.settings.ObserveSettingsUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetLanguageUseCase
import com.trianglz.movieapp.domain.usecase.settings.SetThemeModeUseCase
import com.trianglz.movieapp.root.contract.AppUiAction
import com.trianglz.movieapp.root.contract.AppUiState
import com.trianglz.movieapp.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = MutableStateFlow(AppSettings(ThemeMode.SYSTEM, AppLanguage.ENGLISH))
    private val observeSettings = mockk<ObserveSettingsUseCase> { every { this@mockk() } returns settings }
    private val setThemeMode = mockk<SetThemeModeUseCase> { coEvery { this@mockk(any()) } returns Unit }
    private val setLanguage = mockk<SetLanguageUseCase> { coEvery { this@mockk(any()) } returns Unit }

    private fun viewModel() = AppViewModel(observeSettings, setThemeMode, setLanguage)

    @Test
    fun `uiState mirrors the stored settings`() =
        runTest {
            val viewModel = viewModel()

            viewModel.uiState.test {
                assertEquals(AppUiState(ThemeMode.SYSTEM, AppLanguage.ENGLISH, isLoading = false), awaitItem())

                settings.value = AppSettings(ThemeMode.DARK, AppLanguage.ARABIC)

                assertEquals(AppUiState(ThemeMode.DARK, AppLanguage.ARABIC, isLoading = false), awaitItem())
            }
        }

    @Test
    fun `ToggleTheme sets the next theme mode`() =
        runTest {
            val viewModel = viewModel()
            viewModel.uiState.test {
                awaitItem()

                viewModel.onAction(AppUiAction.ToggleTheme)

                coVerify(exactly = 1) { setThemeMode(ThemeMode.LIGHT) }
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `ToggleLanguage sets the other language`() =
        runTest {
            val viewModel = viewModel()
            viewModel.uiState.test {
                awaitItem()

                viewModel.onAction(AppUiAction.ToggleLanguage)

                coVerify(exactly = 1) { setLanguage(AppLanguage.ARABIC) }
                cancelAndIgnoreRemainingEvents()
            }
        }
}
