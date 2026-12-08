package com.karelisio.mijote.ui.update

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.data.update.UpdateManager
import com.karelisio.mijote.data.update.UpdateStatus
import com.karelisio.mijote.domain.MdLine
import com.karelisio.mijote.domain.formatMegabytes
import com.karelisio.mijote.domain.markdownLines
import com.karelisio.mijote.platform.AppPermission
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.appContainer
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.common.rememberHaptics

/**
 * "Mijote X is available": changelog, then "Update" → download (progress, SHA-256 checked) →
 * system installer. The install permission is asked first if needed, the install resuming on return.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdateSheetHost(updates: UpdateManager, installed: String) {
    val state by updates.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { updates.onResume() }
    val latest = state.latest
    if (!state.prompt || latest == null) return
    val busy = state.status == UpdateStatus.Downloading || state.status == UpdateStatus.Installing
    val busyNow by rememberUpdatedState(busy)
    val context = LocalContext.current
    val permissions = appContainer().permissions
    val haptics = rememberHaptics()
    val colors = MaterialTheme.colorScheme
    val lang = currentLang()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { it != SheetValue.Hidden || !busyNow })
    ModalBottomSheet(onDismissRequest = { if (!busy) updates.later() }, sheetState = sheetState) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp).padding(bottom = 16.dp).animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).background(colors.primaryContainer, MaterialShapes.Cookie9Sided.toShape()), contentAlignment = Alignment.Center) {
                    MIcon(if (state.needsPermission) R.drawable.ic_apk_install else R.drawable.ic_update, null, tint = colors.onPrimaryContainer)
                }
                Text(
                    if (state.needsPermission) stringResource(R.string.update_permission_title) else stringResource(R.string.update_available_title, latest.version),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 16.dp),
                )
            }
            if (state.needsPermission) {
                Text(stringResource(R.string.update_permission_body), style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                    TextButton(onClick = updates::later) { Text(stringResource(R.string.update_later)) }
                    Button(onClick = { permissions.open(context, permissions.settingsIntent(AppPermission.InstallPackages)) }) {
                        Text(stringResource(R.string.perm_open_settings))
                    }
                }
                return@Column
            }
            val size = if (latest.apkSize > 0) " · ${formatMegabytes(latest.apkSize, lang)}" else ""
            Text(stringResource(R.string.update_available_body, installed) + size, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
            val lines = remember(latest.notes) { markdownLines(latest.notes) }
            if (lines.isNotEmpty()) {
                Text(stringResource(R.string.update_whats_new), style = MaterialTheme.typography.titleSmall, color = colors.primary)
                Column(Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lines.forEach { NoteLine(it) }
                }
            }
            AnimatedVisibility(busy, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    val progress = state.progress
                    if (progress == null || state.status == UpdateStatus.Installing) {
                        LinearWavyProgressIndicator(Modifier.fillMaxWidth())
                    } else {
                        val animated by animateFloatAsState(progress, label = "download")
                        LinearWavyProgressIndicator(progress = { animated }, modifier = Modifier.fillMaxWidth())
                    }
                    Text(
                        when {
                            state.status == UpdateStatus.Installing -> stringResource(R.string.update_installing)
                            progress == null -> stringResource(R.string.update_downloading_unknown)
                            else -> stringResource(R.string.update_downloading, (progress * 100).toInt())
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            if (state.status == UpdateStatus.Error) {
                Text(stringResource(R.string.update_failed), style = MaterialTheme.typography.bodyMedium, color = colors.error)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                TextButton(onClick = updates::later, enabled = !busy) { Text(stringResource(R.string.update_later)) }
                Button(
                    onClick = {
                        haptics.confirm()
                        updates.install()
                    },
                    enabled = !busy,
                ) {
                    AnimatedContent(state.status == UpdateStatus.Error, label = "install") { failed ->
                        Text(stringResource(if (failed) R.string.update_retry else R.string.update_install))
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteLine(line: MdLine) {
    val text = remember(line) { line.annotated() }
    Row {
        if (line.bullet) Text("•", modifier = Modifier.padding(end = 8.dp), color = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun MdLine.annotated(): AnnotatedString = buildAnnotatedString {
    for (span in spans) {
        val style = SpanStyle(
            fontWeight = if (span.bold) FontWeight.Bold else null,
            fontFamily = if (span.code) FontFamily.Monospace else null,
        )
        withStyle(style) { append(span.text) }
    }
}
