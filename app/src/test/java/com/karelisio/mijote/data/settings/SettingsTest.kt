package com.karelisio.mijote.data.settings

import com.karelisio.mijote.data.DataTest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsTest : DataTest() {
    @Test
    fun defaultsAreTheV1Ones() = runBlocking {
        val s = settings.current()
        assertEquals(Settings(ThemeMode.System, true, "#9A4A1C", LanguagePref.System, RecipeView.Grid, "", keepScreenOn = true, hapticsEnabled = true), s)
        assertFalse(settings.isLegacyMigrated())
    }

    @Test
    fun updatesAreStored() = runBlocking {
        settings.update { it.copy(theme = ThemeMode.Dark, hapticsEnabled = false, magoListName = "Maison") }
        settings.setLegacyMigrated()
        assertEquals(Settings(theme = ThemeMode.Dark, hapticsEnabled = false, magoListName = "Maison"), settings.current())
        assertTrue(settings.isLegacyMigrated())
    }

    @Test
    fun parsesTheZustandValueFieldByField() {
        assertNull(parseLegacySettings(null))
        assertNull(parseLegacySettings("{\"sta"))
        assertNull(parseLegacySettings("[]"))
        assertNull(parseLegacySettings("{\"version\":1}"))
        assertEquals(Settings(theme = ThemeMode.Dark), parseLegacySettings("""{"state":{"theme":"dark"},"version":1}"""))
        assertEquals(
            Settings(ThemeMode.Light, false, "#8E4E9E", LanguagePref.Fr, RecipeView.List, "Courses", keepScreenOn = false),
            parseLegacySettings(
                """{"state":{"theme":"light","dynamicColor":false,"seedColor":"#8E4E9E","language":"fr","recipeView":"list","magoListName":"Courses","keepScreenOn":false},"version":1}""",
            ),
        )
        assertEquals(
            Settings(),
            parseLegacySettings("""{"state":{"theme":1,"dynamicColor":"false","seedColor":"#12345","language":"de","recipeView":null,"magoListName":false,"keepScreenOn":"no"}}"""),
        )
    }
}
