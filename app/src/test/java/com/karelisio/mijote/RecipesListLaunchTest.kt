package com.karelisio.mijote

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The app starts on the recipe list, showing the sample recipes of a new installation. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w600dp-h1600dp")
class RecipesListLaunchTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun shows(text: String) =
        compose.onAllNodes(hasText(text, substring = true, ignoreCase = true)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun startsOnTheSampleRecipes() {
        compose.waitUntil(30_000) { shows("Quiche") }
        compose.waitUntil(5_000) { shows("Curry") && shows("crêpes") }
    }
}
