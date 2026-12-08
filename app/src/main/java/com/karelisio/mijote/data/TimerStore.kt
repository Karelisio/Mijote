package com.karelisio.mijote.data

import androidx.core.util.AtomicFile
import com.karelisio.mijote.domain.TimerState
import java.io.File

/**
 * The timers in a small JSON file, written whole at each change: read synchronously when the
 * process starts (an alarm or a boot can be its first entry point), unlike DataStore.
 */
class TimerStore(file: File) {
    private val file = AtomicFile(file)

    fun load(): TimerState = TimerState.decode(runCatching { file.readFully().decodeToString() }.getOrNull())

    fun save(state: TimerState) {
        val out = file.startWrite()
        try {
            out.write(state.encode().encodeToByteArray())
            file.finishWrite(out)
        } catch (e: Exception) {
            file.failWrite(out)
            throw e
        }
    }
}
