package com.karelisio.mijote.ui.importer

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.DEFAULT_SITE
import com.karelisio.mijote.domain.RECIPE_SITES
import com.karelisio.mijote.domain.normalizeUrl
import com.karelisio.mijote.domain.siteHost
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.SheetItem
import com.karelisio.mijote.ui.common.appContainer
import com.karelisio.mijote.ui.common.rememberHaptics

/** v1 `ImportPage`: browse recipe sites, a link, a text or a photo; a found recipe goes to review. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ImportScreen(vm: ImportViewModel, onBack: () -> Unit, onBrowse: (url: String) -> Unit, onReview: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(vm) { vm.review.collect { onReview() } }
    val snackbar = LocalAppSnackbar.current
    val context = LocalContext.current
    val haptics = rememberHaptics()
    // An import that failed: a dry double buzz along with the message.
    LaunchedEffect(state.error) { if (state.error != null) haptics.reject() }
    val pasteFailed = stringResource(R.string.import_paste_failed)
    val clipboardEmpty = stringResource(R.string.import_clipboard_empty)
    /** Pastes the clipboard into a field, or says why nothing was pasted (v1). */
    val paste: ((String) -> Unit) -> Unit = { apply ->
        val text = readClipboard(context)
        when {
            text == null -> {
                haptics.reject()
                snackbar.show(pasteFailed)
            }
            text.isBlank() -> snackbar.show(clipboardEmpty)
            else -> apply(text)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.import_title)) },
                navigationIcon = { IconButton(onClick = onBack) { MIcon(R.drawable.ic_arrow_back, stringResource(R.string.common_back)) } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar.host) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
            PrimaryTabRow(selectedTabIndex = state.mode.ordinal) {
                ImportMode.entries.forEach { m ->
                    Tab(
                        selected = state.mode == m,
                        onClick = {
                            if (state.mode != m) haptics.tick()
                            vm.setMode(m)
                        },
                        text = { Text(stringResource(m.label)) },
                        icon = { MIcon(m.icon, null) },
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(4.dp)) {
                if (state.loading) LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            }
            AnimatedContent(
                targetState = state.mode,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { w -> if (targetState > initialState) w / 12 else -w / 12 }) togetherWith fadeOut()
                },
                label = "import-mode",
            ) { mode ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (mode) {
                        ImportMode.Browse -> BrowsePanel(onBrowse)
                        ImportMode.Url -> UrlPanel(state, vm, paste)
                        ImportMode.Text -> TextPanel(state, vm, paste)
                        ImportMode.Photo -> PhotoPanel(state.loading, vm)
                    }
                    ErrorMessage(state.error)
                    Spacer(Modifier.navigationBarsPadding())
                }
            }
        }
    }
}

private val ImportMode.label
    get() = when (this) {
        ImportMode.Browse -> R.string.import_browse
        ImportMode.Url -> R.string.import_from_url
        ImportMode.Text -> R.string.import_from_text
        ImportMode.Photo -> R.string.import_from_photo
    }

private val ImportMode.icon
    get() = when (this) {
        ImportMode.Browse -> R.drawable.ic_public
        ImportMode.Url -> R.drawable.ic_link
        ImportMode.Text -> R.drawable.ic_content_paste
        ImportMode.Photo -> R.drawable.ic_photo_camera
    }

/** Text on the clipboard: "" when empty, null when it cannot be read. */
private fun readClipboard(context: Context): String? = try {
    val clip = context.getSystemService(ClipboardManager::class.java)?.primaryClip
    if (clip == null || clip.itemCount == 0) "" else clip.getItemAt(0).coerceToText(context).toString()
} catch (_: Exception) {
    null
}

/** Marmiton search up front, other recipe sites below; everything opens in the in-app browser (v1 `BrowsePanel`). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BrowsePanel(onOpen: (String) -> Unit) {
    val site = DEFAULT_SITE
    var query by rememberSaveable { mutableStateOf("") }
    val search = {
        val q = query.trim()
        onOpen(if (q.isNotEmpty() && site.search != null) site.search.invoke(q) else site.home)
    }
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(28.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShapedIcon(R.drawable.ic_restaurant, 52)
                Column {
                    Text(site.name, style = MaterialTheme.typography.titleLarge)
                    Text(siteHost(site), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            TextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.import_search_placeholder)) },
                leadingIcon = { MIcon(R.drawable.ic_search, null) },
                singleLine = true,
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() }),
                modifier = Modifier.fillMaxWidth(),
            )
            val searching = query.isNotBlank()
            Button(onClick = search, modifier = Modifier.fillMaxWidth().height(ButtonDefaults.MediumContainerHeight)) {
                MIcon(if (searching) R.drawable.ic_search else R.drawable.ic_open_in_new, null)
                Text(
                    stringResource(if (searching) R.string.import_search_on else R.string.import_open_site, site.name),
                    Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(stringResource(R.string.import_browse_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Column {
        Text(
            stringResource(R.string.import_other_sites),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        )
        RECIPE_SITES.filter { it.id != site.id }.forEach { s ->
            SheetItem(
                icon = R.drawable.ic_public,
                headline = s.name,
                supporting = siteHost(s),
                onClick = { onOpen(s.home) },
                trailing = { MIcon(R.drawable.ic_chevron_right, null) },
            )
        }
    }
}

@Composable
private fun UrlPanel(state: ImportUiState, vm: ImportViewModel, paste: ((String) -> Unit) -> Unit) {
    OutlinedTextField(
        value = state.url,
        onValueChange = vm::setUrl,
        label = { Text(stringResource(R.string.import_url_label)) },
        supportingText = { Text(stringResource(R.string.import_url_hint)) },
        leadingIcon = { MIcon(R.drawable.ic_link, null) },
        trailingIcon = {
            TextButton(onClick = { paste { c -> vm.setUrl(normalizeUrl(c) ?: c.trim()) } }) { Text(stringResource(R.string.import_paste)) }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
        keyboardActions = KeyboardActions(onGo = { vm.analyzeUrl() }),
        modifier = Modifier.fillMaxWidth(),
    )
    Button(
        onClick = { vm.analyzeUrl() },
        enabled = !state.loading && state.url.isNotBlank(),
        modifier = Modifier.fillMaxWidth().height(ButtonDefaults.MediumContainerHeight),
    ) {
        MIcon(R.drawable.ic_download, null)
        Text(
            stringResource(if (state.loading) R.string.import_loading else R.string.import_analyze),
            Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun TextPanel(state: ImportUiState, vm: ImportViewModel, paste: ((String) -> Unit) -> Unit) {
    OutlinedTextField(
        value = state.text,
        onValueChange = vm::setText,
        label = { Text(stringResource(R.string.import_text_label)) },
        supportingText = { Text(stringResource(R.string.import_text_hint)) },
        minLines = 10,
        modifier = Modifier.fillMaxWidth(),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilledTonalButton(onClick = { paste(vm::setText) }, modifier = Modifier.height(ButtonDefaults.MediumContainerHeight)) {
            MIcon(R.drawable.ic_content_paste, null)
            Text(stringResource(R.string.import_paste), Modifier.padding(start = 8.dp))
        }
        Button(
            onClick = { vm.analyzeText() },
            enabled = state.text.isNotBlank(),
            modifier = Modifier.weight(1f).height(ButtonDefaults.MediumContainerHeight),
        ) {
            MIcon(R.drawable.ic_check, null)
            Text(stringResource(R.string.import_analyze), Modifier.padding(start = 8.dp), style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Camera or gallery → text recognition on the device. */
@Composable
private fun PhotoPanel(loading: Boolean, vm: ImportViewModel) {
    val images = appContainer().images
    // The capture file (always the same URI) is only resolved when the camera is used.
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok -> if (ok) vm.analyzeImage(images.cameraUri()) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let(vm::analyzeImage) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ShapedIcon(R.drawable.ic_photo_camera, 96)
        Text(
            stringResource(if (loading) R.string.import_loading else R.string.import_photo_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Button(
        onClick = { camera.launch(images.cameraUri()) },
        enabled = !loading,
        modifier = Modifier.fillMaxWidth().height(ButtonDefaults.MediumContainerHeight),
    ) {
        MIcon(R.drawable.ic_photo_camera, null)
        Text(stringResource(R.string.editor_take_photo), Modifier.padding(start = 8.dp), style = MaterialTheme.typography.titleMedium)
    }
    OutlinedButton(
        onClick = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        enabled = !loading,
        modifier = Modifier.fillMaxWidth().height(ButtonDefaults.MediumContainerHeight),
    ) {
        MIcon(R.drawable.ic_image, null)
        Text(stringResource(R.string.editor_choose_photo), Modifier.padding(start = 8.dp), style = MaterialTheme.typography.titleMedium)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ShapedIcon(@DrawableRes icon: Int, size: Int) {
    Box(
        Modifier.size(size.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialShapes.Cookie9Sided.toShape()),
        contentAlignment = Alignment.Center,
    ) { MIcon(icon, null, Modifier.size((size * 0.46f).dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) }
}

@Composable
private fun ErrorMessage(error: ImportError?) {
    // AnimatedContent keeps the previous message on screen while it fades out.
    AnimatedContent(targetState = error, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "import-error") { e ->
        if (e != null) {
            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MIcon(R.drawable.ic_warning, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                    Text(stringResource(e.message), color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    }
}

private val ImportError.message
    get() = when (this) {
        ImportError.Empty -> R.string.import_error_empty
        ImportError.NoRecipe -> R.string.import_error_no_recipe
        ImportError.Insecure -> R.string.import_error_insecure
        ImportError.Timeout -> R.string.import_error_timeout
        ImportError.Network -> R.string.import_error_network
        ImportError.NoText -> R.string.import_error_no_text
    }
