package com.karelisio.mijote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.data.settings.Settings
import com.karelisio.mijote.ui.MijoteNavHost
import com.karelisio.mijote.ui.StartupFailedScreen
import com.karelisio.mijote.ui.theme.MijoteTheme
import com.karelisio.mijote.ui.theme.parseSeedColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        val container = (application as MijoteApp).container
        container.start()
        // The animated migration screen comes later: meanwhile the splash stays up.
        splash.setKeepOnScreenCondition { container.startup.value is StartupState.Migrating }
        enableEdgeToEdge()
        setContent {
            val settings by container.settings.settings.collectAsStateWithLifecycle(Settings())
            val startup by container.startup.collectAsStateWithLifecycle()
            MijoteTheme(settings.theme, settings.dynamicColor, parseSeedColor(settings.seedColor)) {
                when (val state = startup) {
                    StartupState.Migrating -> Surface(Modifier.fillMaxSize()) {}
                    is StartupState.Ready -> MijoteNavHost()
                    is StartupState.Failed -> StartupFailedScreen(state.error, container::start, container::exportLegacyData)
                }
            }
        }
    }
}
