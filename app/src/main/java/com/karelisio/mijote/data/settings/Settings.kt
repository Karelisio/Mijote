package com.karelisio.mijote.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

enum class ThemeMode(val key: String) { System("system"), Light("light"), Dark("dark") }

enum class LanguagePref(val key: String) { System("system"), Fr("fr"), En("en") }

enum class RecipeView(val key: String) { Grid("grid"), List("list") }

/** User settings; same defaults as v1 `src/store/settings.ts` (plus `hapticsEnabled`, new in v2). */
data class Settings(
    val theme: ThemeMode = ThemeMode.System,
    val dynamicColor: Boolean = true,
    val seedColor: String = DEFAULT_SEED,
    val language: LanguagePref = LanguagePref.System,
    val recipeView: RecipeView = RecipeView.Grid,
    val magoListName: String = "",
    val keepScreenOn: Boolean = true,
    val hapticsEnabled: Boolean = true,
) {
    companion object {
        const val DEFAULT_SEED = "#9A4A1C"
        private val HEX_COLOR = Regex("^#[0-9a-fA-F]{6}$")

        fun isColor(s: String) = HEX_COLOR.matches(s)
    }
}

class SettingsRepository(private val store: DataStore<Preferences>) {
    /** Current settings; an unreadable store gives the defaults. */
    val settings: Flow<Settings> = store.data.catch { emit(emptyPreferences()) }.map { it.toSettings() }

    suspend fun current(): Settings = settings.first()

    suspend fun update(transform: (Settings) -> Settings) {
        store.edit { it.write(transform(it.toSettings())) }
    }

    /** Set once the v1 data has been moved (or there was none): written last by the migration. */
    suspend fun isLegacyMigrated(): Boolean = store.data.first()[LEGACY_MIGRATED] == true

    suspend fun setLegacyMigrated() {
        store.edit { it[LEGACY_MIGRATED] = true }
    }

    private fun Preferences.toSettings(): Settings {
        val d = Settings()
        return Settings(
            theme = ThemeMode.entries.firstOrNull { it.key == this[THEME] } ?: d.theme,
            dynamicColor = this[DYNAMIC_COLOR] ?: d.dynamicColor,
            seedColor = this[SEED_COLOR]?.takeIf(Settings::isColor) ?: d.seedColor,
            language = LanguagePref.entries.firstOrNull { it.key == this[LANGUAGE] } ?: d.language,
            recipeView = RecipeView.entries.firstOrNull { it.key == this[RECIPE_VIEW] } ?: d.recipeView,
            magoListName = this[MAGO_LIST_NAME] ?: d.magoListName,
            keepScreenOn = this[KEEP_SCREEN_ON] ?: d.keepScreenOn,
            hapticsEnabled = this[HAPTICS] ?: d.hapticsEnabled,
        )
    }

    private fun MutablePreferences.write(s: Settings) {
        this[THEME] = s.theme.key
        this[DYNAMIC_COLOR] = s.dynamicColor
        this[SEED_COLOR] = s.seedColor
        this[LANGUAGE] = s.language.key
        this[RECIPE_VIEW] = s.recipeView.key
        this[MAGO_LIST_NAME] = s.magoListName
        this[KEEP_SCREEN_ON] = s.keepScreenOn
        this[HAPTICS] = s.hapticsEnabled
    }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamicColor")
        val SEED_COLOR = stringPreferencesKey("seedColor")
        val LANGUAGE = stringPreferencesKey("language")
        val RECIPE_VIEW = stringPreferencesKey("recipeView")
        val MAGO_LIST_NAME = stringPreferencesKey("magoListName")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keepScreenOn")
        val HAPTICS = booleanPreferencesKey("hapticsEnabled")
        val LEGACY_MIGRATED = booleanPreferencesKey("legacyMigrated")
    }
}

/**
 * v1 settings, as zustand persisted them (`{"state":{…},"version":1}`): each valid field is kept,
 * any other value falls back to its default. Null when the text is not a JSON object.
 */
fun parseLegacySettings(text: String?): Settings? {
    val root = try {
        Json.parseToJsonElement(text ?: return null) as? JsonObject
    } catch (_: Exception) {
        null
    } ?: return null
    val state = root["state"] as? JsonObject ?: return null
    fun string(key: String) = (state[key] as? JsonPrimitive)?.takeIf { it.isString }?.content
    fun bool(key: String) = (state[key] as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull
    val d = Settings()
    return Settings(
        theme = ThemeMode.entries.firstOrNull { it.key == string("theme") } ?: d.theme,
        dynamicColor = bool("dynamicColor") ?: d.dynamicColor,
        seedColor = string("seedColor")?.takeIf(Settings::isColor) ?: d.seedColor,
        language = LanguagePref.entries.firstOrNull { it.key == string("language") } ?: d.language,
        recipeView = RecipeView.entries.firstOrNull { it.key == string("recipeView") } ?: d.recipeView,
        magoListName = string("magoListName") ?: d.magoListName,
        keepScreenOn = bool("keepScreenOn") ?: d.keepScreenOn,
    )
}
