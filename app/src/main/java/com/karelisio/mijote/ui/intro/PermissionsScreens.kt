package com.karelisio.mijote.ui.intro

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.platform.AppPermission
import com.karelisio.mijote.platform.PermissionStatus
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.appContainer
import com.karelisio.mijote.ui.common.containerViewModel
import com.karelisio.mijote.ui.common.rememberHaptics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun permissionsViewModel(): PermissionsViewModel = containerViewModel { PermissionsViewModel(it.permissions) }

/**
 * "Allow" for a permission: the system dialog for a runtime permission (the app's settings once it
 * was asked), else the special permission's system screen. States are read again on return.
 */
@Composable
fun rememberPermissionRequest(vm: PermissionsViewModel): (AppPermission) -> Unit {
    val context = LocalContext.current
    val permissions = appContainer().permissions
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.refresh() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }
    return remember(vm, permissions, context, launcher) {
        { permission ->
            val runtime = permissions.runtimeName(permission)
            if (runtime != null && !vm.markAsked(permission)) {
                launcher.launch(runtime)
            } else {
                permissions.open(context, permissions.settingsIntent(permission))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun permissionShape(permission: AppPermission): Shape = when (permission.ordinal % 4) {
    0 -> MaterialShapes.Cookie9Sided.toShape()
    1 -> MaterialShapes.SoftBurst.toShape()
    2 -> MaterialShapes.Clover4Leaf.toShape()
    else -> MaterialShapes.Sunny.toShape()
}

/**
 * Intro permissions: one page per permission still to grant (notifications, exact alarms, camera,
 * microphone, APK install, battery). A granted page shows its check mark, then moves on by itself.
 */
@Composable
fun PermissionsIntro(onDone: () -> Unit) {
    val vm = permissionsViewModel()
    val statuses by vm.statuses.collectAsStateWithLifecycle()
    val pages = vm.pages
    if (pages.isEmpty()) {
        LaunchedEffect(Unit) { onDone() }
        return
    }
    val request = rememberPermissionRequest(vm)
    val haptics = rememberHaptics()
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val next: () -> Unit = {
        if (pager.currentPage >= pages.lastIndex) onDone() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
    }
    val current = pages[pager.currentPage]
    val currentGranted = statuses[current] == PermissionStatus.Granted
    LaunchedEffect(current, currentGranted) {
        if (currentGranted) {
            haptics.confirm()
            delay(1100)
            next()
        }
    }
    val progress by animateFloatAsState((pager.currentPage + 1f) / pages.size, label = "progress")

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(24.dp)) {
            Text(
                stringResource(R.string.perm_step, pager.currentPage + 1, pages.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            HorizontalPager(pager, userScrollEnabled = false, modifier = Modifier.weight(1f)) { i ->
                val permission = pages[i]
                PermissionPage(
                    permission = permission,
                    granted = statuses[permission] == PermissionStatus.Granted,
                    active = i == pager.currentPage,
                    onAllow = { request(permission) },
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                TextButton(onClick = next, enabled = !currentGranted) { Text(stringResource(R.string.perm_later)) }
            }
        }
    }
}

@Composable
private fun PermissionPage(permission: AppPermission, granted: Boolean, active: Boolean, onAllow: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val permissions = appContainer().permissions
    val honor = remember(permission) { if (permission == AppPermission.Battery) permissions.honorLaunchIntent() else null }
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        PopHero(
            permission.icon,
            permissionShape(permission),
            colors.primaryContainer,
            colors.onPrimaryContainer,
            wiggles = if (active) 2 else 0,
            key = active,
        )
        Text(
            stringResource(permission.title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            stringResource(permission.body),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 420.dp),
        )
        if (honor != null) {
            Text(
                stringResource(R.string.perm_battery_honor),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 420.dp),
            )
            OutlinedButton(onClick = { permissions.open(context, honor) }) { Text(stringResource(R.string.perm_honor_open)) }
        }
        Box(Modifier.heightIn(min = 72.dp), contentAlignment = Alignment.Center) {
            AnimatedContent(
                granted,
                transitionSpec = {
                    (scaleIn(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow), initialScale = 0.3f) + fadeIn()) togetherWith
                        (scaleOut(targetScale = 0.6f) + fadeOut())
                },
                label = "granted",
            ) { isGranted ->
                if (isGranted) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MIcon(R.drawable.ic_check_circle, null, Modifier.size(40.dp), tint = colors.primary)
                        Text(stringResource(R.string.perm_granted), style = MaterialTheme.typography.titleMedium, color = colors.primary)
                    }
                } else {
                    Button(onClick = onAllow, modifier = Modifier.heightIn(min = 56.dp).widthIn(min = 200.dp)) {
                        Text(stringResource(R.string.perm_allow), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

/** Settings → Permissions: every permission with its state, granted from here too. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    val vm = permissionsViewModel()
    val statuses by vm.statuses.collectAsStateWithLifecycle()
    val request = rememberPermissionRequest(vm)
    val permissions = appContainer().permissions
    val context = LocalContext.current
    val honor = remember { permissions.honorLaunchIntent() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.perm_title)) },
                navigationIcon = { IconButton(onClick = onBack) { MIcon(R.drawable.ic_arrow_back, stringResource(R.string.common_back)) } },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Text(
                stringResource(R.string.perm_settings_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            AppPermission.entries.forEach { permission ->
                PermissionRow(permission, statuses[permission] ?: PermissionStatus.Denied) { request(permission) }
                if (permission == AppPermission.Battery && honor != null) {
                    ListItem(
                        onClick = { permissions.open(context, honor) },
                        leadingContent = { MIcon(R.drawable.ic_open_in_new, null) },
                        supportingContent = { Text(stringResource(R.string.perm_battery_honor)) },
                    ) { Text(stringResource(R.string.perm_honor_open)) }
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(permission: AppPermission, status: PermissionStatus, onAllow: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ListItem(
        onClick = { if (status == PermissionStatus.Denied) onAllow() },
        leadingContent = { MIcon(permission.icon, null) },
        supportingContent = {
            Column {
                Text(stringResource(permission.body))
                if (status == PermissionStatus.NotApplicable) Text(stringResource(R.string.perm_not_applicable), color = colors.primary)
            }
        },
        trailingContent = {
            AnimatedContent(status, label = "status") { s ->
                when (s) {
                    PermissionStatus.Granted -> MIcon(R.drawable.ic_check_circle, stringResource(R.string.perm_granted), tint = colors.primary)
                    PermissionStatus.Denied -> FilledTonalButton(onClick = onAllow) { Text(stringResource(R.string.perm_allow)) }
                    PermissionStatus.NotApplicable -> MIcon(R.drawable.ic_check_circle, stringResource(R.string.perm_granted), tint = colors.outline)
                    PermissionStatus.NotNeeded -> Text(stringResource(R.string.perm_not_needed), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                }
            }
        },
    ) { Text(stringResource(permission.title)) }
}
