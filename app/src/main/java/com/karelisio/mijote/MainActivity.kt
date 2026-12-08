package com.karelisio.mijote

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.animation.PathInterpolator
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.core.content.IntentCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.data.settings.IntroState
import com.karelisio.mijote.data.settings.Settings
import com.karelisio.mijote.domain.PendingImport
import com.karelisio.mijote.domain.incomingOf
import com.karelisio.mijote.ui.MijoteNavHost
import com.karelisio.mijote.platform.AppLanguage
import com.karelisio.mijote.ui.StartupFailedScreen
import com.karelisio.mijote.ui.common.reduceMotion
import com.karelisio.mijote.ui.intro.IntroHost
import com.karelisio.mijote.ui.update.UpdateSheetHost
import com.karelisio.mijote.ui.theme.MijoteTheme
import com.karelisio.mijote.ui.theme.parseSeedColor
import kotlinx.coroutines.launch

private const val SPLASH_EXIT_MS = 280L

/** AppCompat for the per-app language before Android 13 (AppCompatDelegate.setApplicationLocales). */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        val container = (application as MijoteApp).container
        container.start()
        // While the v1 data is migrated, the splash stays up.
        splash.setKeepOnScreenCondition { container.startup.value is StartupState.Migrating }
        // Then it gives way quickly: the pot grows a little as the splash fades into the app.
        splash.setOnExitAnimationListener { provider ->
            if (reduceMotion(this)) {
                provider.remove()
                return@setOnExitAnimationListener
            }
            val easing = PathInterpolator(0.2f, 0f, 0f, 1f)
            runCatching { provider.iconView }.getOrNull()?.animate()?.scaleX(1.2f)?.scaleY(1.2f)?.setDuration(SPLASH_EXIT_MS)?.setInterpolator(easing)?.start()
            provider.view.animate().alpha(0f).setDuration(SPLASH_EXIT_MS).setInterpolator(easing).withEndAction { provider.remove() }.start()
        }
        // A recreated activity (rotation, process restore) or a launch from Recents brings back an
        // intent already handled.
        if (savedInstanceState == null && intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0) receive(intent)
        enableEdgeToEdge()
        setContent {
            val settings by container.settings.settings.collectAsStateWithLifecycle(Settings())
            val startup by container.startup.collectAsStateWithLifecycle()
            MijoteTheme(settings.theme, settings.dynamicColor, parseSeedColor(settings.seedColor)) {
                when (val state = startup) {
                    StartupState.Migrating -> Surface(Modifier.fillMaxSize()) {}
                    is StartupState.Ready -> ReadyContent(container, state)
                    is StartupState.Failed -> StartupFailedScreen(state.error, container::start, container::exportLegacyData)
                }
            }
        }
    }

    /** The intro until it was seen (persisted), then the app with its update sheet. */
    @Composable
    private fun ReadyContent(container: AppContainer, state: StartupState.Ready) {
        val intro by container.settings.intro.collectAsStateWithLifecycle(null)
        val scope = rememberCoroutineScope()
        LaunchedEffect(state.migration) { syncLanguage(container, migrated = state.migration != null) }
        Crossfade(intro?.done, animationSpec = tween(500), label = "intro") { done ->
            when (done) {
                null -> Surface(Modifier.fillMaxSize()) {}
                false -> IntroHost(intro ?: IntroState(), onFinished = { scope.launch { container.settings.finishIntro() } })
                true -> {
                    LaunchedEffect(Unit) { if (container.autoUpdateCheck) container.updates.checkOnLaunch() }
                    MijoteNavHost()
                    UpdateSheetHost(container.updates, BuildConfig.VERSION_NAME)
                }
            }
        }
    }

    /**
     * Language setting ↔ per-app language: the v1 language just migrated is applied; otherwise the
     * setting follows the per-app language (Android 13+ lets it be changed in the system settings).
     */
    private suspend fun syncLanguage(container: AppContainer, migrated: Boolean) {
        val stored = container.settings.current().language
        val applied = AppLanguage.current()
        if (stored == applied) return
        if (migrated) AppLanguage.apply(stored) else container.settings.update { it.copy(language = applied) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receive(intent)
    }

    /** A share or a mijote:// link waits in [PendingImport] until the navigation host takes it. */
    private fun receive(intent: Intent) {
        val stream = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        val incoming = incomingOf(
            intent.action,
            intent.type,
            intent.getStringExtra(Intent.EXTRA_TEXT),
            intent.getStringExtra(Intent.EXTRA_SUBJECT),
            stream?.toString(),
            intent.dataString,
        ) ?: return
        (application as MijoteApp).container.pending.offer(incoming)
    }
}
