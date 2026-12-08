package com.karelisio.mijote.data.update

import android.util.Log
import com.karelisio.mijote.data.settings.SettingsRepository
import com.karelisio.mijote.domain.ReleaseInfo
import com.karelisio.mijote.domain.UpdateDecision
import com.karelisio.mijote.domain.decideUpdate
import com.karelisio.mijote.domain.isAutoCheckDue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class UpdateStatus { Idle, Checking, UpToDate, Available, Downloading, Installing, Error }

data class UpdateState(
    val status: UpdateStatus = UpdateStatus.Idle,
    val latest: ReleaseInfo? = null,
    /** Download progress 0..1, null while its size is unknown. */
    val progress: Float? = null,
    /** The update sheet is shown. */
    val prompt: Boolean = false,
    /** Waiting for "Install unknown apps" to be allowed (the install resumes on return). */
    val needsPermission: Boolean = false,
)

/** Installs a downloaded APK (PackageInstaller on the device). */
interface ApkInstall {
    fun canInstall(): Boolean

    /** Hands [apk] to the system installer; the file can be deleted once this returns. */
    fun install(apk: File)
}

/** In-app updates from GitHub releases: check (at launch, 6 h apart, or on demand), download, install. */
class UpdateManager(
    private val settings: SettingsRepository,
    private val client: UpdateClient,
    private val installer: ApkInstall,
    private val apk: File,
    private val installed: String,
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val _state = MutableStateFlow(UpdateState())
    val state: StateFlow<UpdateState> = _state
    private var job: Job? = null

    /** Launch check: silent (no error shown) and at most every 6 hours. */
    fun checkOnLaunch() {
        scope.launch {
            if (isAutoCheckDue(settings.updateCheck.first().lastCheck, clock())) check(silent = true)
        }
    }

    /** "Check now" in Settings: the sheet opens even for a release dismissed with "Later". */
    fun checkNow() {
        scope.launch { check(silent = false) }
    }

    suspend fun check(silent: Boolean) {
        val s = _state.value.status
        if (s == UpdateStatus.Checking || s == UpdateStatus.Downloading || s == UpdateStatus.Installing) return
        _state.update { it.copy(status = UpdateStatus.Checking) }
        try {
            val latest = client.latest()
            settings.setLastUpdateCheck(clock())
            when (val d = decideUpdate(latest, installed, settings.updateCheck.first().dismissedTag, silent)) {
                UpdateDecision.UpToDate -> _state.update { it.copy(status = UpdateStatus.UpToDate, latest = null, prompt = false) }
                is UpdateDecision.Available -> _state.update { it.copy(status = UpdateStatus.Available, latest = d.release, prompt = d.prompt) }
            }
        } catch (e: Exception) {
            Log.w(TAG, "update check failed", e)
            _state.update { it.copy(status = if (silent) UpdateStatus.Idle else UpdateStatus.Error) }
        }
    }

    /** "Update": the install permission first if needed, then download and install. */
    fun install() {
        val latest = _state.value.latest ?: return
        if (job?.isActive == true) return
        if (!installer.canInstall()) {
            _state.update { it.copy(needsPermission = true, prompt = true) }
            return
        }
        _state.update { it.copy(status = UpdateStatus.Downloading, progress = null, needsPermission = false, prompt = true) }
        job = scope.launch {
            try {
                client.download(latest.apkUrl, latest.apkSha256, apk) { p -> _state.update { it.copy(progress = p) } }
                _state.update { it.copy(status = UpdateStatus.Installing, progress = 1f) }
                // Copying the APK into the installer session takes a while: off the main thread.
                withContext(Dispatchers.IO) { installer.install(apk) }
            } catch (e: Exception) {
                Log.w(TAG, "update failed", e)
                _state.update { it.copy(status = UpdateStatus.Error) }
            } finally {
                // The installer session holds its own copy.
                apk.delete()
            }
        }
    }

    /** Back in the app: the install resumes once "Install unknown apps" was allowed. */
    fun onResume() {
        if (_state.value.needsPermission && installer.canInstall()) install()
    }

    /** The system installer reported a failure or a cancellation: the sheet offers to try again. */
    fun installFinished(success: Boolean) {
        _state.update { if (success) it.copy(prompt = false) else it.copy(status = UpdateStatus.Available, progress = null) }
    }

    /** "Later": not shown again at launch for this release. */
    fun later() {
        val tag = _state.value.latest?.tag
        _state.update { it.copy(prompt = false, needsPermission = false) }
        if (tag != null) scope.launch { settings.dismissUpdate(tag) }
    }

    /** Sheet reopened from Settings after "Later". */
    fun show() {
        if (_state.value.latest != null) _state.update { it.copy(prompt = true) }
    }

    private companion object {
        const val TAG = "MijoteUpdate"
    }
}
