package com.karelisio.mijote.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.karelisio.mijote.data.legacy.MigrationResult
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

/** User settings; same defaults as v1 (tag v1.2.0) `src/store/settings.ts` (plus `hapticsEnabled`, new in v2). */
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

        /** Settings' color swatches: v2's brand color, then v1's (tag v1.2.0, `src/theme/palette.ts`). */
        val SEED_PRESETS = listOf(DEFAULT_SEED, "#B5562A", "#8E4E9E", "#3F6F3A", "#2F6690", "#A23B55", "#7A6A1E")
        private val HEX_COLOR = Regex("^#[0-9a-fA-F]{6}$")

        fun isColor(s: String) = HEX_COLOR.matches(s)
    }
}

data class IntroState(val pendingMigration: MigrationResult? = null, val done: Boolean = false)

data class UpdateCheckState(val lastCheck: Long = 0, val dismissedTag: String? = null)

class SettingsRepository(private val store: DataStore<Preferences>) {
    /** Current settings; an unreadable store gives the defaults. */
    val settings: Flow<Settings> = store.data.catch { emit(emptyPreferences()) }.map { it.toSettings() }

    suspend fun current(): Settings = settings.first()

    suspend fun update(transform: (Settings) -> Settings) {
        store.edit { it.write(transform(it.toSettings())) }
    }

    /** Set once the v1 data has been moved (or there was none): written last by the migration. */
    suspend fun isLegacyMigrated(): Boolean = store.data.first()[LEGACY_MIGRATED] == true

    /**
     * [result]: what was brought over from v1, kept (same write as the flag) until the "Mijote goes
     * native" screen has been seen, so that a kill before it does not lose it.
     */
    suspend fun setLegacyMigrated(result: MigrationResult? = null) {
        store.edit {
            if (result != null) it[PENDING_MIGRATION] = Json.encodeToString(MigrationResult.serializer(), result)
            it[LEGACY_MIGRATED] = true
        }
    }

    /** First launch screens: the v1 migration summary not seen yet, and whether the intro was done. */
    val intro: Flow<IntroState> = store.data.catch { emit(emptyPreferences()) }.map { p ->
        IntroState(
            pendingMigration = p[PENDING_MIGRATION]?.let { runCatching { Json.decodeFromString(MigrationResult.serializer(), it) }.getOrNull() },
            done = p[INTRO_DONE] == true,
        )
    }

    /** End of the intro (onboarding or migration screen, then permissions): never shown again. */
    suspend fun finishIntro() {
        store.edit {
            it[INTRO_DONE] = true
            it.remove(PENDING_MIGRATION)
        }
    }

    /** Last check of GitHub releases (ms, 0 = never), and the release whose "Later" was chosen. */
    val updateCheck: Flow<UpdateCheckState> = store.data.catch { emit(emptyPreferences()) }.map {
        UpdateCheckState(it[LAST_UPDATE_CHECK] ?: 0L, it[DISMISSED_UPDATE])
    }

    suspend fun setLastUpdateCheck(at: Long) {
        store.edit { it[LAST_UPDATE_CHECK] = at }
    }

    suspend fun dismissUpdate(tag: String) {
        store.edit { it[DISMISSED_UPDATE] = tag }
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
        val PENDING_MIGRATION = stringPreferencesKey("pendingMigration")
        val INTRO_DONE = booleanPreferencesKey("introDone")
        val LAST_UPDATE_CHECK = longPreferencesKey("lastUpdateCheck")
        val DISMISSED_UPDATE = stringPreferencesKey("dismissedUpdate")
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
