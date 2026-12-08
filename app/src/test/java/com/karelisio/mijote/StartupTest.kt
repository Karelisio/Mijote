package com.karelisio.mijote

import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.data.LegacyDb
import com.karelisio.mijote.data.legacy.LegacyMigrator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
class StartupTest {
    private val context = ApplicationProvider.getApplicationContext<MijoteApp>()
    private val container = AppContainer(context)

    private fun startAndWait(): StartupState = runBlocking {
        container.start()
        withTimeout(60_000) { container.startup.first { it !is StartupState.Migrating } }
    }

    @After
    fun close() = container.database.close()

    @Test
    fun newInstallationIsReadyWithTheSamples() = runBlocking {
        assertEquals(StartupState.Ready(null), startAndWait())
        assertEquals(3, container.database.dao().recipeCount())
    }

    @Test
    fun failureCanBeRetriedOnceTheFileIsReadable() = runBlocking {
        val legacy = context.getDatabasePath(LegacyMigrator.LEGACY_DB)
        legacy.parentFile!!.mkdirs()
        legacy.writeBytes(ByteArray(8192) { (it % 251).toByte() })

        val failed = startAndWait()
        assertTrue(failed is StartupState.Failed)
        assertEquals(0, container.database.dao().recipeCount())
        val export = runCatching { container.exportLegacyData(ByteArrayOutputStream()) }
        assertTrue(export.isFailure)

        // "Retry" after the file became readable (here: replaced by a valid v1 database).
        val db = LegacyDb.create(File(context.cacheDir, "fixture"))
        db.populate()
        db.populateShopping()
        db.copyTo(legacy)
        db.connection.close()
        val ready = startAndWait()

        assertEquals(4, (ready as StartupState.Ready).migration!!.recipes)
        // Migrated data already holds 'seeded': no sample recipe is added.
        assertEquals(4, container.database.dao().recipeCount())
    }
}
