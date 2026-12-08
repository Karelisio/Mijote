package com.karelisio.mijote.ui.settings

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.MijoteApp
import com.karelisio.mijote.R
import com.karelisio.mijote.data.settings.LanguagePref
import com.karelisio.mijote.data.settings.RecipeView
import com.karelisio.mijote.data.settings.Settings
import com.karelisio.mijote.data.settings.ThemeMode
import com.karelisio.mijote.platform.AppLanguage
import com.karelisio.mijote.ui.common.AppSnackbar
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.theme.MijoteTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Settings choices are saved; the language also becomes the per-app language. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w600dp-h2400dp")
class SettingsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<MijoteApp>()
    private val repo get() = app.container.settings

    private fun current(): Settings = runBlocking { repo.current() }

    private fun clickText(id: Int) {
        compose.onNode(hasText(app.getString(id)) and hasClickAction()).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun showSettings() = compose.setContent {
        MijoteTheme {
            CompositionLocalProvider(LocalAppSnackbar provides AppSnackbar(SnackbarHostState(), rememberCoroutineScope())) {
                SettingsScreen(onBackups = {}, onPermissions = {})
            }
        }
    }

    @Test
    fun appearanceAndCookingChoicesAreSaved() {
        showSettings()
        clickText(R.string.settings_theme_dark)
        compose.waitUntil(5_000) { current().theme == ThemeMode.Dark }

        // Dynamic colors off: the base color swatches appear.
        clickText(R.string.settings_dynamic_color)
        compose.waitUntil(5_000) { !current().dynamicColor }
        compose.onNode(hasContentDescription(app.getString(R.string.settings_color_swatch, "#2F6690"))).performScrollTo().performClick()
        compose.waitUntil(5_000) { current().seedColor == "#2F6690" }

        clickText(R.string.settings_view_list)
        clickText(R.string.settings_keep_screen_on)
        clickText(R.string.settings_haptics)
        compose.waitUntil(5_000) { current().recipeView == RecipeView.List && !current().keepScreenOn && !current().hapticsEnabled }
        assertEquals(
            Settings(ThemeMode.Dark, false, "#2F6690", LanguagePref.System, RecipeView.List, "", keepScreenOn = false, hapticsEnabled = false),
            current(),
        )
    }

    /** Before Android 13 AppCompat keeps the per-app language itself (Robolectric has no LocaleManager service). */
    @Test
    @Config(sdk = [30])
    fun languageIsSavedAndApplied() {
        showSettings()
        // No dynamic colors before Android 12: the swatches are always there.
        compose.onNode(hasContentDescription(app.getString(R.string.settings_color_swatch, "#3F6F3A"))).performScrollTo().performClick()
        compose.waitUntil(5_000) { current().seedColor == "#3F6F3A" }

        clickText(R.string.settings_language_en)
        compose.waitUntil(5_000) { current().language == LanguagePref.En && AppLanguage.current() == LanguagePref.En }
        clickText(R.string.settings_language_fr)
        compose.waitUntil(5_000) { current().language == LanguagePref.Fr && AppLanguage.current() == LanguagePref.Fr }
        // "System" is both a theme and a language: the second one.
        compose.onAllNodes(hasText(app.getString(R.string.settings_language_system)) and hasClickAction())[1].performScrollTo().performClick()
        compose.waitUntil(5_000) { current().language == LanguagePref.System && AppLanguage.current() == LanguagePref.System }
    }
}
