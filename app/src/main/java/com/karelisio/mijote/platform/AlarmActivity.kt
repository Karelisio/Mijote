package com.karelisio.mijote.platform

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.MijoteApp
import com.karelisio.mijote.R
import com.karelisio.mijote.data.settings.Settings
import com.karelisio.mijote.ui.cooking.TimerRing
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.theme.MijoteTheme
import com.karelisio.mijote.ui.theme.parseSeedColor

/**
 * The full-screen alarm (notification full-screen intent): shown over the lock screen while a
 * timer rings, with one big "Stop" button. Nothing else of the app is reachable from it.
 */
class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        enableEdgeToEdge()
        val container = (application as MijoteApp).container
        val timers = container.timers
        setContent {
            val settings by container.settings.settings.collectAsStateWithLifecycle(Settings())
            val state by timers.state.collectAsStateWithLifecycle()
            val ringing by timers.ringing.collectAsStateWithLifecycle()
            LaunchedEffect(ringing) { if (ringing.isEmpty()) finish() }
            val rung = state.timers.filter { it.id in ringing }
            MijoteTheme(settings.theme, settings.dynamicColor, parseSeedColor(settings.seedColor)) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    Column(
                        Modifier.fillMaxSize().systemBarsPadding().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
                    ) {
                        TimerRing(1f, finished = true, modifier = Modifier.size(200.dp), strokeWidth = 12.dp) {
                            MIcon(R.drawable.ic_alarm, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.tertiary)
                        }
                        Text(stringResource(R.string.cooking_timer_done), style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
                        rung.forEach { t ->
                            Text(
                                if (t.recipeTitle.isEmpty()) t.label else "${t.label} · ${t.recipeTitle}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                        Button(
                            onClick = timers::stopRinging,
                            modifier = Modifier.padding(top = 24.dp).height(ButtonDefaults.LargeContainerHeight),
                            contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.LargeContainerHeight),
                        ) {
                            MIcon(R.drawable.ic_stop, null, Modifier.size(ButtonDefaults.LargeIconSize))
                            Text(stringResource(R.string.timers_stop), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(start = 12.dp))
                        }
                    }
                }
            }
        }
    }
}
