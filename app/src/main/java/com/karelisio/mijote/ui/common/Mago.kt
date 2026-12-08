package com.karelisio.mijote.ui.common

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.ShoppingDraft
import com.karelisio.mijote.domain.draftsToText
import com.karelisio.mijote.platform.openMago
import com.karelisio.mijote.platform.shareText
import kotlinx.coroutines.launch

/**
 * "Send to Mago" (v1 `sendToMago` + `MagoDialogHost`): opens Mago with the items, the list
 * name of the settings (omitted when empty); without Mago, a dialog offers a text share.
 * Returns `send(drafts, title)`.
 */
@Composable
fun rememberSendToMago(): (List<ShoppingDraft>, String) -> Unit {
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbar = LocalAppSnackbar.current
    val haptics = rememberHaptics()
    val settings = appContainer().settings
    val lang = currentLang()
    val scope = rememberCoroutineScope()
    var fallback by remember { mutableStateOf<Pair<String, String>?>(null) }

    fallback?.let { (title, text) ->
        AlertDialog(
            onDismissRequest = { fallback = null },
            icon = { MIcon(R.drawable.ic_shopping_cart, null) },
            title = { Text(resources.getString(R.string.mago_not_installed_title)) },
            text = { Text(resources.getString(R.string.mago_not_installed_body)) },
            confirmButton = {
                TextButton(onClick = {
                    fallback = null
                    shareText(context, title, text)
                }) { Text(resources.getString(R.string.mago_share_instead)) }
            },
            dismissButton = { TextButton(onClick = { fallback = null }) { Text(resources.getString(R.string.common_close)) } },
        )
    }

    return remember(context, lang) {
        { drafts, title ->
            val items = drafts.filter { it.name.isNotBlank() }
            if (items.isEmpty()) {
                haptics.reject()
                snackbar.show(resources.getString(R.string.mago_nothing_to_send))
            } else {
                scope.launch {
                    if (openMago(context, items, settings.current().magoListName, lang)) {
                        haptics.confirm()
                        snackbar.show(resources.getString(R.string.mago_sent))
                    } else {
                        fallback = title to draftsToText(items, title, lang, resources.getString(R.string.share_footer))
                    }
                }
            }
        }
    }
}
