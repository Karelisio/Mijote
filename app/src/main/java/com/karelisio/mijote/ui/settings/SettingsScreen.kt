package com.karelisio.mijote.ui.settings

import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.data.backup.LocalBackup
import com.karelisio.mijote.data.settings.Settings
import com.karelisio.mijote.domain.formatMegabytes
import com.karelisio.mijote.platform.shareCacheFile
import com.karelisio.mijote.platform.shareFile
import com.karelisio.mijote.ui.common.ConfirmDialog
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.appContainer
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.common.rememberHaptics
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Minimal settings for now: the Mago list and the backups (the rest comes in milestone 8). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(onBackups: () -> Unit) {
    val repo = appContainer().settings
    val settings by repo.settings.collectAsStateWithLifecycle(Settings())
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var magoPrompt by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { LargeFlexibleTopAppBar(title = { Text(stringResource(R.string.settings_title)) }, scrollBehavior = scrollBehavior) },
    ) { padding ->
        LazyColumn(contentPadding = padding, modifier = Modifier.fillMaxSize()) {
            item { SectionTitle(R.string.settings_mago) }
            item {
                ListItem(
                    onClick = { magoPrompt = true },
                    leadingContent = { MIcon(R.drawable.ic_shopping_cart, null) },
                    supportingContent = { Text(settings.magoListName.ifEmpty { stringResource(R.string.settings_mago_list_hint) }) },
                ) { Text(stringResource(R.string.settings_mago_list)) }
            }
            item { SectionTitle(R.string.settings_data) }
            item {
                ListItem(
                    onClick = onBackups,
                    leadingContent = { MIcon(R.drawable.ic_backup, null) },
                    supportingContent = { Text(stringResource(R.string.settings_backups_hint)) },
                ) { Text(stringResource(R.string.settings_backups)) }
            }
            item {
                Text(
                    stringResource(R.string.settings_more_soon),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp),
                )
            }
        }
    }

    if (magoPrompt) {
        var text by rememberSaveable { mutableStateOf(settings.magoListName) }
        AlertDialog(
            onDismissRequest = { magoPrompt = false },
            title = { Text(stringResource(R.string.settings_mago_list)) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(stringResource(R.string.settings_mago_list)) },
                    supportingText = { Text(stringResource(R.string.settings_mago_list_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            // An empty name is allowed: Mago then asks for the list.
            confirmButton = {
                TextButton(onClick = {
                    magoPrompt = false
                    scope.launch { repo.update { it.copy(magoListName = text.trim()) } }
                }) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { magoPrompt = false }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}

@Composable
private fun SectionTitle(label: Int) {
    Text(
        stringResource(label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp),
    )
}

/** "Backups": export / import (SAF), back up now, and the local backups to restore or share. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BackupsScreen(vm: BackupsViewModel, onBack: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbar = LocalAppSnackbar.current
    val haptics = rememberHaptics()
    val lang = currentLang()
    var pendingImport by remember { mutableStateOf<android.net.Uri?>(null) }
    var pendingRestore by remember { mutableStateOf<LocalBackup?>(null) }
    val done: (Int, Boolean) -> Unit = { message, ok ->
        if (ok) haptics.confirm() else haptics.reject()
        snackbar.show(resources.getString(message))
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) vm.export({ context.contentResolver.openOutputStream(uri) }, done)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> pendingImport = uri }
    val fmt = remember(lang) {
        SimpleDateFormat(DateFormat.getBestDateTimePattern(Locale.forLanguageTag(lang), "yMMMdjmm"), Locale.forLanguageTag(lang))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_backups)) },
                navigationIcon = { IconButton(onClick = onBack) { MIcon(R.drawable.ic_arrow_back, stringResource(R.string.common_back)) } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar.host) },
    ) { padding ->
        LazyColumn(contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 24.dp), modifier = Modifier.fillMaxSize()) {
            item {
                if (state.busy) LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            }
            item {
                ListItem(
                    onClick = {
                        val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                        exportLauncher.launch("mijote-$day.zip")
                    },
                    leadingContent = { MIcon(R.drawable.ic_folder_zip, null) },
                    supportingContent = { Text(stringResource(R.string.settings_export_hint)) },
                ) { Text(stringResource(R.string.settings_export)) }
            }
            item {
                ListItem(
                    onClick = { importLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
                    leadingContent = { MIcon(R.drawable.ic_upload, null) },
                    supportingContent = { Text(stringResource(R.string.settings_import_hint)) },
                ) { Text(stringResource(R.string.settings_import)) }
            }
            item { SectionTitle(R.string.settings_backups) }
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), horizontalArrangement = Arrangement.Start) {
                    FilledTonalButton(onClick = { vm.backupNow(done) }, enabled = !state.busy) {
                        MIcon(R.drawable.ic_backup, null)
                        Text(stringResource(R.string.settings_backup_now), Modifier.padding(start = 8.dp))
                    }
                }
            }
            if (state.loaded && state.backups.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.settings_no_backups),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            }
            items(state.backups, key = { it.file.name }) { b ->
                val date = fmt.format(Date(b.date))
                val size = formatMegabytes(b.size, lang)
                ListItem(
                    onClick = { pendingRestore = b },
                    leadingContent = { MIcon(if (b.isSafetyCopy) R.drawable.ic_settings_backup_restore else R.drawable.ic_history, null) },
                    supportingContent = { Text(if (b.isSafetyCopy) "$date · $size" else size) },
                    trailingContent = {
                        Row {
                            IconButton(onClick = {
                                val copy = shareCacheFile(context, b.file.name)
                                b.file.copyTo(copy, overwrite = true)
                                shareFile(context, copy, "application/zip", b.file.name)
                            }) { MIcon(R.drawable.ic_share, stringResource(R.string.settings_share_backup)) }
                            TextButton(onClick = { pendingRestore = b }) { Text(stringResource(R.string.settings_restore)) }
                        }
                    },
                ) { Text(if (b.isSafetyCopy) stringResource(R.string.settings_safety_backup) else date) }
            }
        }
    }

    pendingImport?.let { uri ->
        ConfirmDialog(
            title = stringResource(R.string.settings_import_confirm_title),
            body = stringResource(R.string.settings_import_confirm_body),
            confirmLabel = stringResource(R.string.settings_import),
            icon = R.drawable.ic_upload,
            onConfirm = { vm.import({ context.contentResolver.openInputStream(uri) }, done) },
            onDismiss = { pendingImport = null },
        )
    }
    pendingRestore?.let { b ->
        ConfirmDialog(
            title = stringResource(R.string.settings_restore_confirm_title),
            body = stringResource(R.string.settings_import_confirm_body),
            confirmLabel = stringResource(R.string.settings_restore),
            icon = R.drawable.ic_settings_backup_restore,
            onConfirm = { vm.restore(b, done) },
            onDismiss = { pendingRestore = null },
        )
    }
}
