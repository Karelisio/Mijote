package com.karelisio.mijote.ui.settings

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.mijote.R
import com.karelisio.mijote.data.backup.BackupError
import com.karelisio.mijote.data.backup.BackupManager
import com.karelisio.mijote.data.backup.LocalBackup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream

data class BackupsUiState(val loaded: Boolean = false, val backups: List<LocalBackup> = emptyList(), val busy: Boolean = false)

/** Local backups (v2's and those v1 left in `filesDir/backups`), export, import, restore (v1 SettingsPage). */
class BackupsViewModel(private val manager: BackupManager) : ViewModel() {
    private val _state = MutableStateFlow(BackupsUiState())
    val state: StateFlow<BackupsUiState> = _state

    init {
        refresh()
    }

    private fun refresh() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { manager.listBackups() }
            _state.update { it.copy(loaded = true, backups = list) }
        }
    }

    fun backupNow(onResult: (Int, Boolean) -> Unit) = run(R.string.settings_backup_done, onResult) { manager.backupNow() }

    /** Export to a document chosen by the user (SAF); [open] is null when it cannot be opened. */
    fun export(open: () -> OutputStream?, onResult: (Int, Boolean) -> Unit) =
        run(R.string.settings_export_done, onResult) { (open() ?: error("no output")).use { manager.export(it) } }

    /** Import of a zip chosen by the user; the current data is saved first ("before the last restore"). */
    fun import(open: () -> InputStream?, onResult: (Int, Boolean) -> Unit) =
        run(R.string.settings_import_done, onResult) { (open() ?: error("no input")).use { manager.importFrom(it) } }

    fun restore(backup: LocalBackup, onResult: (Int, Boolean) -> Unit) = run(R.string.settings_import_done, onResult) { manager.restore(backup.file) }

    /** [onResult] gets the message to show, [ok] or the error's (v1 `BACKUP_ERRORS`), and whether it worked. */
    private fun run(@StringRes ok: Int, onResult: (Int, Boolean) -> Unit, action: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            val message = try {
                withContext(Dispatchers.IO) { action() }
                ok
            } catch (e: BackupError) {
                Log.e("Mijote", "backup", e)
                errorMessage(e.code)
            } catch (e: Exception) {
                Log.e("Mijote", "backup", e)
                R.string.common_error
            }
            _state.update { it.copy(busy = false) }
            refresh()
            onResult(message, message == ok)
        }
    }

    companion object {
        @StringRes
        fun errorMessage(code: BackupError.Code): Int = when (code) {
            BackupError.Code.Corrupted -> R.string.settings_import_corrupted
            BackupError.Code.Invalid -> R.string.settings_import_failed
            BackupError.Code.Newer -> R.string.settings_import_newer
            BackupError.Code.SafetyFailed -> R.string.settings_safety_backup_failed
        }
    }
}
