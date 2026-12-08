package com.karelisio.mijote

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Once the intro was seen, the app starts on the recipe list, showing the sample recipes of a new installation. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w600dp-h1600dp")
class RecipesListLaunchTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private fun shows(text: String) =
        compose.onAllNodes(hasText(text, substring = true, ignoreCase = true)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun startsOnTheSampleRecipes() {
        runBlocking { ApplicationProvider.getApplicationContext<MijoteApp>().container.settings.finishIntro() }
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.waitUntil(30_000) { shows("Quiche") }
            compose.waitUntil(5_000) { shows("Curry") && shows("crêpes") }
        }
    }
}
