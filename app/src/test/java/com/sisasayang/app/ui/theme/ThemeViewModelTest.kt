package com.sisasayang.app.ui.theme

import com.sisasayang.app.data.local.AppThemeMode
import com.sisasayang.app.data.local.ThemePreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Fake implementation of ThemePreferencesRepository for isolated unit testing.
 */
class FakeThemePreferencesRepository(initialMode: AppThemeMode = AppThemeMode.SYSTEM) {
    private val _themeMode = MutableStateFlow(initialMode)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ThemeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun appThemeMode_hasAllRequiredOptions() {
        val modes = AppThemeMode.entries
        assertEquals(3, modes.size)
        assertTrue(modes.contains(AppThemeMode.SYSTEM))
        assertTrue(modes.contains(AppThemeMode.LIGHT))
        assertTrue(modes.contains(AppThemeMode.DARK))

        modes.forEach { mode ->
            assertNotNull(mode.displayName)
            assertTrue(mode.displayName.isNotBlank())
            assertNotNull(mode.description)
            assertTrue(mode.description.isNotBlank())
        }
    }

    @Test
    fun fakeThemeRepository_updatesModeCorrectly() = runTest {
        val fakeRepo = FakeThemePreferencesRepository(AppThemeMode.SYSTEM)
        assertEquals(AppThemeMode.SYSTEM, fakeRepo.themeMode.value)

        fakeRepo.setThemeMode(AppThemeMode.DARK)
        assertEquals(AppThemeMode.DARK, fakeRepo.themeMode.value)

        fakeRepo.setThemeMode(AppThemeMode.LIGHT)
        assertEquals(AppThemeMode.LIGHT, fakeRepo.themeMode.value)
    }
}
