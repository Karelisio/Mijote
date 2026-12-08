package com.karelisio.mijote.data.backup

import android.content.Context
import com.karelisio.mijote.data.db.MijoteDatabase
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A zip in `filesDir/backups/`, written by v2 or left there by v1. */
data class LocalBackup(val file: File, val date: Long, val size: Long, val isSafetyCopy: Boolean)

/** Local backups, export and restore, as v1 (tag v1.2.0) `src/features/backup/backup.ts`. */
class BackupManager(
    private val context: Context,
    private val database: MijoteDatabase,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val dir get() = File(context.filesDir, BACKUP_DIR)

    /** Daily and manual backups plus the pre-restore copy, newest first. */
    fun listBackups(): List<LocalBackup> =
        dir.listFiles().orEmpty()
            .filter { it.isFile && (DAILY.matches(it.name) || it.name == SAFETY_NAME) }
            .map { LocalBackup(it, it.lastModified(), it.length(), it.name == SAFETY_NAME) }
            .sortedWith(compareByDescending<LocalBackup> { it.date }.thenByDescending { it.file.name })

    /** Writes everything as a v1-compatible zip (export to a file chosen by the user). */
    suspend fun export(out: OutputStream) {
        val data = collectBackupData(database.dao(), MijoteDatabase.V1_SCHEMA_VERSION, clock())
        writeBackupZip(data, context.filesDir, out)
    }

    /** Writes a local backup and keeps the five most recent (the pre-restore copy is not counted). */
    suspend fun backupNow() {
        val now = clock()
        write("mijote-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date(now))}.zip")
        listBackups().filter { !it.isSafetyCopy }.drop(KEEP).forEach { it.file.delete() }
        database.dao().setMeta(LAST_BACKUP_AT, now.toString())
    }

    /** Daily automatic backup, skipped when the last one is recent or the cookbook is empty. */
    suspend fun runAutoBackupIfDue(): Boolean {
        val dao = database.dao()
        val last = dao.getMeta(LAST_BACKUP_AT)?.toLongOrNull() ?: 0L
        if (clock() - last < DAY || dao.recipeCount() == 0) return false
        backupNow()
        return true
    }

    /** Restores a zip chosen by the user (copied first: a zip is read by random access). */
    suspend fun importFrom(input: InputStream) {
        val copy = File(context.cacheDir, "import.zip")
        try {
            copy.outputStream().use { input.copyTo(it) }
            restore(copy)
        } finally {
            copy.delete()
        }
    }

    suspend fun restore(file: File) {
        openBackupZip(file).use { archive ->
            // Safety net: the current data is saved first, in its own slot; without it nothing is replaced.
            try {
                write(SAFETY_NAME)
            } catch (e: Exception) {
                throw BackupError(BackupError.Code.SafetyFailed, e)
            }
            archive.extractPhotos(context.filesDir)
            restoreBackupData(database, archive.data)
        }
    }

    /** Written next to its final name then renamed: an interrupted write never replaces a good file. */
    private suspend fun write(name: String) {
        dir.mkdirs()
        val tmp = File(dir, "$name.tmp")
        try {
            tmp.outputStream().use { export(it) }
            if (!tmp.renameTo(File(dir, name))) throw IOException("cannot rename $tmp")
        } finally {
            tmp.delete()
        }
    }

    companion object {
        const val BACKUP_DIR = "backups"
        const val SAFETY_NAME = "mijote-avant-restauration.zip"
        const val LAST_BACKUP_AT = "lastBackupAt"
        private const val KEEP = 5
        private const val DAY = 24 * 3600 * 1000L
        private val DAILY = Regex("^mijote-\\d{8}-\\d{6}\\.zip$")
    }
}
