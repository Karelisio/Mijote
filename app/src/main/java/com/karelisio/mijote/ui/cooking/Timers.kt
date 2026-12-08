package com.karelisio.mijote.ui.cooking

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.CookTimer
import com.karelisio.mijote.domain.formatClock
import com.karelisio.mijote.platform.TimerController
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.AnimatedCount
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.RollingText
import kotlinx.coroutines.delay

/** The clock, refreshed every [intervalMs] while [active]. */
@Composable
fun rememberNow(active: Boolean, intervalMs: Long = 250): Long {
    val now by produceState(System.currentTimeMillis(), active) {
        value = System.currentTimeMillis()
        while (active) {
            delay(intervalMs)
            value = System.currentTimeMillis()
        }
    }
    return now
}

/** Asked once per launch, at the first timer started: notifications (Android 13+). */
private var notificationsAsked = false

/**
 * To call after starting a timer: asks for the notification permission the first time (Android
 * 13+); refused, the timers still ring but do not show in the status bar.
 */
@Composable
fun rememberNotificationPermissionRequest(): () -> Unit {
    val context = LocalContext.current
    val snackbar = LocalAppSnackbar.current
    val denied = stringResource(R.string.cooking_notifications_denied)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (!granted) snackbar.show(denied) }
    return remember(launcher) {
        {
            if (Build.VERSION.SDK_INT >= 33 && !notificationsAsked &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationsAsked = true
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

/** A timer: ring, time left, label, Pause/Resume, +1 min, close (v1 `TimerCard`). */
@Composable
fun TimerCard(
    timer: CookTimer,
    ringing: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onAddMinute: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val now = rememberNow(timer.running)
    val colors = MaterialTheme.colorScheme
    val (container, content) = when {
        timer.done -> colors.tertiaryContainer to colors.onTertiaryContainer
        timer.paused -> colors.surfaceContainerHighest to colors.onSurfaceVariant
        else -> colors.secondaryContainer to colors.onSecondaryContainer
    }
    Surface(
        modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.large,
        color = container,
        contentColor = content,
    ) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TimerRing(timer.progress(now), timer.done, Modifier.size(44.dp), strokeWidth = 4.dp) {
                MIcon(if (ringing) R.drawable.ic_alarm else R.drawable.ic_timer, null, Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                RollingText(
                    formatClock(timer.remainingMs(now) / 1000.0),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    if (title != null) "$title · ${timer.label}" else timer.label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            when {
                timer.running -> IconButton(onClick = onPause) { MIcon(R.drawable.ic_pause, stringResource(R.string.cooking_pause)) }
                timer.paused -> IconButton(onClick = onResume) { MIcon(R.drawable.ic_play_arrow, stringResource(R.string.cooking_resume)) }
            }
            val addMinute = stringResource(R.string.cooking_add_minute)
            TextButton(
                onClick = onAddMinute,
                colors = ButtonDefaults.textButtonColors(contentColor = content),
                modifier = Modifier.semantics { contentDescription = addMinute },
            ) {
                Text(stringResource(R.string.timers_plus_one))
            }
            IconButton(onClick = onClose) {
                MIcon(if (ringing) R.drawable.ic_stop else R.drawable.ic_close, stringResource(if (ringing) R.string.timers_stop else R.string.timers_close))
            }
        }
    }
}

/** Floating reminder of the timers outside cooking mode (v1 `ActiveTimersPill`): opens the list. */
@Composable
fun ActiveTimersPill(timers: TimerController, visible: Boolean, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val state by timers.state.collectAsStateWithLifecycle()
    val list = state.timers
    val now = rememberNow(list.any { it.running }, 500)
    val next = list.minByOrNull { it.remainingMs(now) }
    AnimatedVisibility(visible && next != null, modifier, enter = fadeIn() + slideInVertically { it }, exit = fadeOut() + slideOutVertically { it }) {
        if (next == null) return@AnimatedVisibility
        val colors = MaterialTheme.colorScheme
        Surface(
            onClick = onOpen,
            shape = CircleShape,
            color = if (next.done) colors.error else colors.tertiary,
            contentColor = if (next.done) colors.onError else colors.onTertiary,
            shadowElevation = 6.dp,
        ) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 10.dp).widthIn(max = 260.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MIcon(if (next.done) R.drawable.ic_alarm else R.drawable.ic_timer, stringResource(R.string.cooking_timers), Modifier.size(20.dp))
                Text(formatClock(next.remainingMs(now) / 1000.0), fontWeight = FontWeight.Bold)
                Text(
                    next.recipeTitle.ifEmpty { next.label },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (list.size > 1) AnimatedCount(list.size - 1) { Text(stringResource(R.string.timers_more, it), fontWeight = FontWeight.Bold) }
            }
        }
    }
}

/** All the timers, with their controls; tapping one opens its recipe's cooking mode. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimersSheet(timers: TimerController, onOpenRecipe: (String) -> Unit, onDismiss: () -> Unit) {
    val state by timers.state.collectAsStateWithLifecycle()
    val ringing by timers.ringing.collectAsStateWithLifecycle()
    if (state.timers.isEmpty()) {
        // The last one was closed: nothing left to show.
        LaunchedEffect(Unit) { onDismiss() }
        return
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Text(
            stringResource(R.string.cooking_timers),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        Column(
            Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.timers.forEach { t ->
                TimerCard(
                    t,
                    t.id in ringing,
                    onPause = { timers.pause(t.id) },
                    onResume = { timers.resume(t.id) },
                    onAddMinute = { timers.addMinute(t.id) },
                    onClose = { timers.cancel(t.id) },
                    title = t.recipeTitle.takeIf { it.isNotEmpty() },
                    onClick = t.recipeId?.let { id -> { onOpenRecipe(id) } },
                )
            }
        }
    }
}
