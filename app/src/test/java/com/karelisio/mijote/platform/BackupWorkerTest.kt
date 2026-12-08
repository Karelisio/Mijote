package com.karelisio.mijote.platform

import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.karelisio.mijote.MijoteApp
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The daily backup work: scheduled once the app is ready, one backup a day at most. */
@RunWith(RobolectricTestRunner::class)
class BackupWorkerTest {
    private val app = ApplicationProvider.getApplicationContext<MijoteApp>()

    @Before
    fun initWorkManager() = WorkManagerTestInitHelper.initializeTestWorkManager(app)

    private fun runWorker(): ListenableWorker.Result = runBlocking { TestListenableWorkerBuilder<BackupWorker>(app).build().doWork() }

    @Test
    fun backsUpOnceADayAndIsScheduled() {
        // Starts the app data itself (new installation: the sample recipes), then backs up.
        assertEquals(ListenableWorker.Result.success(), runWorker())
        assertEquals(1, app.container.backups.listBackups().size)

        // The same day: nothing more.
        assertEquals(ListenableWorker.Result.success(), runWorker())
        assertEquals(1, app.container.backups.listBackups().size)

        val work = WorkManager.getInstance(app).getWorkInfosForUniqueWork("daily-backup").get().single()
        assertEquals(WorkInfo.State.ENQUEUED, work.state)
        assertEquals(24 * 3600 * 1000L, work.periodicityInfo!!.repeatIntervalMillis)
    }
}
