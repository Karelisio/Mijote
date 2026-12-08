package com.karelisio.mijote.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.BuildConfig
import com.karelisio.mijote.R
import com.karelisio.mijote.data.backup.LocalBackup
import com.karelisio.mijote.data.settings.LanguagePref
import com.karelisio.mijote.data.settings.RecipeView
import com.karelisio.mijote.data.settings.Settings
import com.karelisio.mijote.data.settings.ThemeMode
import com.karelisio.mijote.data.settings.UpdateCheckState
import com.karelisio.mijote.data.update.UpdateStatus
import com.karelisio.mijote.domain.SOURCE_URL
import com.karelisio.mijote.domain.formatMegabytes
import com.karelisio.mijote.platform.AppLanguage
import com.karelisio.mijote.platform.shareCacheFile
import com.karelisio.mijote.platform.shareFile
import com.karelisio.mijote.ui.common.ConfirmDialog
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.appContainer
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.common.rememberHaptics
import com.karelisio.mijote.ui.theme.parseSeedColor
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Settings: appearance (theme, dynamic or base color, language, recipe layout), cooking mode,
 * Mago, data (backups, sample recipes), permissions, updates and about.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(onBackups: () -> Unit, onPermissions: () -> Unit) {
    val container = appContainer()
    val repo = container.settings
    val settings by repo.settings.collectAsStateWithLifecycle(Settings())
    val updateCheck by repo.updateCheck.collectAsStateWithLifecycle(UpdateCheckState())
    val update by container.updates.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val snackbar = LocalAppSnackbar.current
    val resources = LocalResources.current
    val context = LocalContext.current
    val lang = currentLang()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var magoPrompt by rememberSaveable { mutableStateOf(false) }
    // A tick for a choice, a click for a switch.
    val save: ((Settings) -> Settings) -> Unit = { change ->
        haptics.tick()
        scope.launch { repo.update(change) }
    }
    val switch: (Boolean, (Settings) -> Settings) -> Unit = { on, change ->
        haptics.toggle(on)
        scope.launch { repo.update(change) }
    }
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { LargeFlexibleTopAppBar(title = { Text(stringResource(R.string.settings_title)) }, scrollBehavior = scrollBehavior) },
        snackbarHost = { SnackbarHost(snackbar.host) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            SectionTitle(R.string.settings_appearance)
            ChoiceRow(
                R.string.settings_theme,
                listOf(ThemeMode.System to R.string.settings_theme_system, ThemeMode.Light to R.string.settings_theme_light, ThemeMode.Dark to R.string.settings_theme_dark),
                settings.theme,
            ) { mode -> save { it.copy(theme = mode) } }
            if (dynamicAvailable) {
                SwitchRow(R.drawable.ic_palette, R.string.settings_dynamic_color, R.string.settings_dynamic_color_hint, settings.dynamicColor) { on ->
                    switch(on) { it.copy(dynamicColor = on) }
                }
            }
            AnimatedVisibility(!dynamicAvailable || !settings.dynamicColor, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                ColorSwatches(settings.seedColor) { hex -> save { it.copy(seedColor = hex) } }
            }
            ChoiceRow(
                R.string.settings_language,
                listOf(LanguagePref.System to R.string.settings_language_system, LanguagePref.Fr to R.string.settings_language_fr, LanguagePref.En to R.string.settings_language_en),
                settings.language,
            ) { pref ->
                haptics.tick()
                // Saved first: the activity is recreated in the new language once it is applied.
                scope.launch {
                    repo.update { it.copy(language = pref) }
                    AppLanguage.apply(pref)
                }
            }
            ChoiceRow(
                R.string.settings_recipe_view,
                listOf(RecipeView.Grid to R.string.settings_view_grid, RecipeView.List to R.string.settings_view_list),
                settings.recipeView,
            ) { view -> save { it.copy(recipeView = view) } }

            SectionTitle(R.string.settings_cooking)
            SwitchRow(R.drawable.ic_screen_on, R.string.settings_keep_screen_on, R.string.settings_keep_screen_on_hint, settings.keepScreenOn) { on ->
                switch(on) { it.copy(keepScreenOn = on) }
            }
            SwitchRow(R.drawable.ic_vibration, R.string.settings_haptics, R.string.settings_haptics_hint, settings.hapticsEnabled) { on ->
                switch(on) { it.copy(hapticsEnabled = on) }
            }

            SectionTitle(R.string.settings_mago)
            ListItem(
                onClick = { magoPrompt = true },
                leadingContent = { MIcon(R.drawable.ic_shopping_cart, null) },
                supportingContent = { Text(settings.magoListName.ifEmpty { stringResource(R.string.settings_mago_list_hint) }) },
            ) { Text(stringResource(R.string.settings_mago_list)) }

            SectionTitle(R.string.settings_data)
            ListItem(
                onClick = onBackups,
                leadingContent = { MIcon(R.drawable.ic_backup, null) },
                supportingContent = { Text(stringResource(R.string.settings_backups_hint)) },
            ) { Text(stringResource(R.string.settings_backups)) }
            ListItem(
                onClick = {
                    scope.launch {
                        container.addSampleRecipes(lang)
                        haptics.confirm()
                        snackbar.show(resources.getString(R.string.settings_samples_done))
                    }
                },
                leadingContent = { MIcon(R.drawable.ic_restaurant_menu, null) },
                supportingContent = { Text(stringResource(R.string.settings_samples_hint)) },
            ) { Text(stringResource(R.string.settings_samples)) }
            ListItem(
                onClick = onPermissions,
                leadingContent = { MIcon(R.drawable.ic_verified, null) },
                supportingContent = { Text(stringResource(R.string.settings_permissions_hint)) },
            ) { Text(stringResource(R.string.settings_permissions)) }

            SectionTitle(R.string.update_section)
            val checking = update.status == UpdateStatus.Checking
            ListItem(
                onClick = { if (update.status == UpdateStatus.Available) container.updates.show() else if (!checking) container.updates.checkNow() },
                leadingContent = { MIcon(R.drawable.ic_update, null) },
                supportingContent = {
                    val last = updateCheck.lastCheck
                    Text(
                        if (last > 0) {
                            stringResource(R.string.update_last_check, formatDateTime(last, lang))
                        } else {
                            stringResource(R.string.update_never_checked)
                        },
                    )
                },
                trailingContent = { if (checking) LoadingIndicator(Modifier.size(36.dp)) },
            ) {
                Text(
                    when (update.status) {
                        UpdateStatus.Checking -> stringResource(R.string.update_checking)
                        UpdateStatus.UpToDate -> stringResource(R.string.update_up_to_date)
                        UpdateStatus.Error -> stringResource(R.string.update_error)
                        UpdateStatus.Idle -> stringResource(R.string.update_check)
                        else -> update.latest?.let { stringResource(R.string.update_available, it.version) } ?: stringResource(R.string.update_check)
                    },
                )
            }

            SectionTitle(R.string.settings_about)
            ListItem(
                leadingContent = { MIcon(R.drawable.ic_info, null) },
                supportingContent = { Text(stringResource(R.string.settings_about_body)) },
            ) { Text(stringResource(R.string.settings_version, BuildConfig.VERSION_NAME)) }
            ListItem(
                onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(SOURCE_URL))) } },
                leadingContent = { MIcon(R.drawable.ic_code, null) },
                supportingContent = { Text(SOURCE_URL.removePrefix("https://")) },
                trailingContent = { MIcon(R.drawable.ic_open_in_new, null) },
            ) { Text(stringResource(R.string.settings_source)) }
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

private fun formatDateTime(at: Long, lang: String): String {
    val locale = Locale.forLanguageTag(lang)
    return SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "yMMMdjmm"), locale).format(Date(at))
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

@Composable
private fun SwitchRow(icon: Int, title: Int, hint: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    ListItem(
        onClick = { onChange(!checked) },
        leadingContent = { MIcon(icon, null) },
        supportingContent = { Text(stringResource(hint)) },
        trailingContent = { Switch(checked = checked, onCheckedChange = onChange) },
    ) { Text(stringResource(title)) }
}

/** A label over connected toggle buttons (M3 Expressive button group), one choice. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun <T> ChoiceRow(label: Int, options: List<Pair<T, Int>>, selected: T, onSelect: (T) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)) {
        Text(stringResource(label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 8.dp))
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
            options.forEachIndexed { i, (value, text) ->
                ToggleButton(
                    checked = value == selected,
                    onCheckedChange = { if (value != selected) onSelect(value) },
                    shapes = when (i) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                    modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                ) { Text(stringResource(text), maxLines = 1) }
            }
        }
    }
}

/** v1's color swatches (the v2 brand color first): the chosen one becomes a cookie with a check. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColorSwatches(selected: String, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)) {
        Text(stringResource(R.string.settings_seed_color), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 12.dp))
        FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Settings.SEED_PRESETS.forEach { hex ->
                val isSelected = hex.equals(selected, ignoreCase = true)
                val color = parseSeedColor(hex)
                val size by animateDpAsState(if (isSelected) 52.dp else 44.dp, spring(Spring.DampingRatioMediumBouncy), label = "swatch")
                val check by animateFloatAsState(if (isSelected) 1f else 0f, spring(Spring.DampingRatioHighBouncy), label = "check")
                val description = stringResource(R.string.settings_color_swatch, hex)
                Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(size)
                            .background(color, if (isSelected) MaterialShapes.Cookie9Sided.toShape() else CircleShape)
                            .then(if (isSelected) Modifier else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape))
                            .clickable(role = Role.RadioButton) { onSelect(hex) }
                            .semantics {
                                this.selected = isSelected
                                contentDescription = description
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        MIcon(R.drawable.ic_check, null, Modifier.graphicsLayer { scaleX = check; scaleY = check }, tint = Color.White)
                    }
                }
            }
        }
    }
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
