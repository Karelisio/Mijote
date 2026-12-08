package com.karelisio.mijote

import android.app.Application

class MijoteApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Timers outlive the process: their alarms are scheduled again, the ended ones ring.
        container.timers.restore()
    }
}
