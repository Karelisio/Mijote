package com.karelisio.mijote

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import com.karelisio.mijote.data.ImageStore
import com.karelisio.mijote.data.OkHttpPageFetcher
import com.karelisio.mijote.data.PlanRepository
import com.karelisio.mijote.data.RecipeRepository
import com.karelisio.mijote.data.ShoppingRepository
import com.karelisio.mijote.data.TimerStore
import com.karelisio.mijote.data.backup.BackupManager
import com.karelisio.mijote.data.db.MijoteDatabase
import com.karelisio.mijote.data.db.Seeder
import com.karelisio.mijote.data.legacy.LegacyMigrator
import com.karelisio.mijote.data.legacy.MigrationResult
import com.karelisio.mijote.data.settings.SettingsRepository
import com.karelisio.mijote.data.update.UpdateClient
import com.karelisio.mijote.data.update.UpdateManager
import com.karelisio.mijote.domain.PendingImport
import com.karelisio.mijote.domain.resolveLang
import com.karelisio.mijote.platform.AndroidPermissions
import com.karelisio.mijote.platform.ApkInstaller
import com.karelisio.mijote.platform.BackupWorker
import com.karelisio.mijote.platform.MealWidget
import com.karelisio.mijote.platform.MlKitTextRecognizer
import com.karelisio.mijote.platform.PrepReminderAlarms
import com.karelisio.mijote.platform.ShoppingTileService
import com.karelisio.mijote.platform.TextRecognizer
import com.karelisio.mijote.platform.TimerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream
import java.util.Locale

sealed interface StartupState {
    data object Migrating : StartupState

    /** [migration] is null when there was no v1 data to bring over. */
    data class Ready(val migration: MigrationResult?) : StartupState

    data class Failed(val error: Throwable) : StartupState
}

/** Manual dependency container, created once by [MijoteApp]. */
class AppContainer(private val context: Context) {
    val database: MijoteDatabase by lazy { MijoteDatabase.build(context) }
    val settings: SettingsRepository by lazy {
        SettingsRepository(PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("settings") })
    }
    val backups: BackupManager by lazy { BackupManager(context, database) }
    val images: ImageStore by lazy { ImageStore(context) }
    val recipes: RecipeRepository by lazy { RecipeRepository(database, images) }
    val fetcher: OkHttpPageFetcher by lazy { OkHttpPageFetcher() }
    val plan: PlanRepository by lazy { PlanRepository(database, PrepReminderAlarms(context)) }
    val shopping: ShoppingRepository by lazy { ShoppingRepository(database) }
    /** Kitchen timers, saved in `filesDir/timers.json`; their alarms and service ([TimerController]). */
    val timers: TimerController by lazy {
        TimerController(
            context,
            TimerStore(File(context.filesDir, "timers.json")),
            { settings.current().hapticsEnabled },
            CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
        )
    }
    /** In-app updates of the GitHub APK (the downloaded file lives in the cache until installed). */
    val updates: UpdateManager by lazy {
        UpdateManager(
            settings,
            UpdateClient(),
            ApkInstaller(context),
            File(File(context.cacheDir, "updates"), "mijote-update.apk"),
            BuildConfig.VERSION_NAME,
            CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
        )
    }

    /** Permission states and their system screens (intro pages, Settings → Permissions). */
    val permissions: AndroidPermissions by lazy { AndroidPermissions(context) }

    /** Launch update check; off in debug builds (local runs and unit tests stay off the network). */
    var autoUpdateCheck = !BuildConfig.DEBUG

    /** Replaced by a fake in tests (no ML Kit model on the JVM). */
    var textRecognizer: TextRecognizer = MlKitTextRecognizer(images)

    /** Shares and links waiting for the app to be ready, and the recipe waiting for review. */
    val pending = PendingImport()
    private val migrator by lazy { LegacyMigrator(context, database, settings) }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _startup = MutableStateFlow<StartupState>(StartupState.Migrating)
    val startup: StateFlow<StartupState> = _startup
    private var job: Job? = null

    /** v1 migration then sample recipes; called at launch, and again by "Retry" after a failure. */
    @Synchronized
    fun start() {
        if (job?.isActive == true || _startup.value is StartupState.Ready) return
        _startup.value = StartupState.Migrating
        job = scope.launch {
            _startup.value = try {
                val migration = migrator.migrateIfNeeded()
                seedIfNeeded()
                // Never on the launch that migrated the v1 data: photos are left alone that time.
                if (migration == null) collectOrphanPhotos()
                startBackgroundWork()
                StartupState.Ready(migration)
            } catch (e: Exception) {
                Log.e(TAG, "startup failed", e)
                StartupState.Failed(e)
            }
        }
    }

    /** Starts the app data if needed and waits for it: false when the startup failed. */
    suspend fun awaitReady(): Boolean {
        start()
        return startup.first { it !is StartupState.Migrating } is StartupState.Ready
    }

    /** Daily backups (WorkManager) and the shopping tile kept up to date; not fatal. */
    private fun startBackgroundWork() {
        try {
            BackupWorker.schedule(context)
        } catch (e: Exception) {
            Log.e(TAG, "daily backup not scheduled", e)
        }
        scope.launch {
            try {
                shopping.remaining.drop(1).collect { ShoppingTileService.requestUpdate(context) }
            } catch (e: Exception) {
                Log.e(TAG, "shopping tile updates stopped", e)
            }
        }
        scope.launch {
            try {
                database.invalidationTracker.createFlow("meal_plan", "recipes").drop(1).collect { MealWidget.requestUpdate(context) }
            } catch (e: Exception) {
                Log.e(TAG, "widget updates stopped", e)
            }
        }
    }

    /** Settings → "Sample recipes", in the app's language [lang]. */
    suspend fun addSampleRecipes(lang: String) = withContext(Dispatchers.IO) { Seeder(context, database).addSamples(lang) }

    /** "Export my data" on the failure screen: a v1 zip built from the v1 database. */
    suspend fun exportLegacyData(out: OutputStream) = withContext(Dispatchers.IO) { migrator.exportLegacy(out) }

    /** Not fatal: without samples the app still works, and the next launch tries again (as v1). */
    private suspend fun seedIfNeeded() {
        try {
            Seeder(context, database).seedIfNeeded(resolveLang(settings.current().language.key, Locale.getDefault().language))
        } catch (e: Exception) {
            Log.e(TAG, "sample recipes not added", e)
        }
    }

    /** Not fatal either (v1 ignored its errors). */
    private suspend fun collectOrphanPhotos() {
        try {
            recipes.collectOrphanPhotos()
        } catch (e: Exception) {
            Log.e(TAG, "orphan photos not collected", e)
        }
    }

    private companion object {
        const val TAG = "Mijote"
    }
}
