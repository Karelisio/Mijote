package com.karelisio.mijote.ui.intro

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.MainActivity
import com.karelisio.mijote.MijoteApp
import com.karelisio.mijote.R
import com.karelisio.mijote.data.legacy.MigrationResult
import com.karelisio.mijote.data.settings.IntroState
import com.karelisio.mijote.platform.AppPermission
import com.karelisio.mijote.platform.PermissionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** First launch: v1 migration → "goes native" → permissions; new install → onboarding; then the list, once. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w600dp-h1600dp")
class IntroFlowTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = ApplicationProvider.getApplicationContext<MijoteApp>()
    private val settings get() = app.container.settings

    private fun text(id: Int, vararg args: Any): String = app.getString(id, *args)

    private fun shows(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    private fun click(text: String) {
        compose.onNode(hasText(text) and hasClickAction()).performClick()
        compose.waitForIdle()
    }

    /** "Later" on every permission page still to grant (one per denied permission); the list comes next. */
    private fun skipPermissions() {
        val pages = AppPermission.entries.count { app.container.permissions.status(it) == PermissionStatus.Denied }
        for (page in 1..pages) {
            compose.waitUntil(10_000) { shows(text(R.string.perm_step, page, pages)) }
            click(text(R.string.perm_later))
        }
        compose.waitUntil(10_000) { !shows(text(R.string.perm_later)) }
    }

    private fun waitForRecipes() = compose.waitUntil(30_000) { shows("Quiche") }

    private fun intro(): IntroState = runBlocking { settings.intro.first() }

    @Test
    fun migratedUsersSeeTheNativeScreenThenPermissions() {
        runBlocking { settings.setLegacyMigrated(MigrationResult(recipes = 12, photos = 9, mealPlanEntries = 4, collections = 2, shoppingItems = 7)) }
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.waitUntil(30_000) { shows(text(R.string.native_title)) }
            compose.waitUntil(10_000) { shows("12") && shows("9") && shows("7") }
            assertFalse(shows(text(R.string.onboarding_recipes_title)))
            click(text(R.string.common_continue))
            skipPermissions()
            waitForRecipes()
        }
        assertEquals(IntroState(pendingMigration = null, done = true), intro())
    }

    @Test
    fun newInstallationsSeeTheOnboardingOnce() {
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.waitUntil(30_000) { shows(text(R.string.onboarding_recipes_title)) }
            click(text(R.string.common_next))
            compose.waitUntil(5_000) { shows(text(R.string.onboarding_import_title)) }
            click(text(R.string.onboarding_skip))
            skipPermissions()
            waitForRecipes()
            assertFalse(shows(text(R.string.native_title)))
        }
        assertEquals(IntroState(done = true), intro())

        // Next launch: straight to the recipes.
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForRecipes()
            assertFalse(shows(text(R.string.onboarding_recipes_title)))
            assertFalse(shows(text(R.string.perm_later)))
        }
    }

    @Test
    fun theLastOnboardingPageStartsThePermissions() {
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.waitUntil(30_000) { shows(text(R.string.onboarding_recipes_title)) }
            repeat(3) { click(text(R.string.common_next)) }
            compose.waitUntil(5_000) { shows(text(R.string.onboarding_planning_title)) }
            click(text(R.string.onboarding_start))
            skipPermissions()
            waitForRecipes()
        }
    }
}
