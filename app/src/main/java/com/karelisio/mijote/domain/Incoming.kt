package com.karelisio.mijote.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Content handed to Mijote by another app or a link (v1 `readShare` and `deepLink.ts`). */
sealed interface Incoming {
    /** Shared text: a link to fetch or a recipe to parse (see [classifyShare]). */
    data class SharedText(val text: String, val subject: String) : Incoming

    /** Shared picture (content:// URI), read by text recognition. */
    data class SharedImage(val uri: String) : Incoming

    /** mijote://… link, as an in-app path (see [deepLinkToPath]). */
    data class Link(val path: String) : Incoming
}

const val ACTION_SEND = "android.intent.action.SEND"
const val ACTION_VIEW = "android.intent.action.VIEW"

/** What an intent brings: ACTION_SEND text or image, ACTION_VIEW link; null for anything else. */
fun incomingOf(action: String?, type: String?, text: String?, subject: String?, stream: String?, data: String?): Incoming? = when {
    action == ACTION_SEND && type?.startsWith("text/") == true ->
        text?.takeIf { it.isNotBlank() }?.let { Incoming.SharedText(it, subject.orEmpty()) }
    action == ACTION_SEND && type?.startsWith("image/") == true -> stream?.let { Incoming.SharedImage(it) }
    action == ACTION_VIEW -> data?.let(::deepLinkToPath)?.let { Incoming.Link(it) }
    else -> null
}

/**
 * Hand-over between the activity and the import screens (v1 `pendingImport.ts`): an incoming
 * item waits here until the app is ready and a screen takes it; the parsed recipe waits for review.
 */
class PendingImport {
    private val _incoming = MutableStateFlow<Incoming?>(null)
    val incoming: StateFlow<Incoming?> = _incoming.asStateFlow()

    /** Recipe waiting for the review screen. */
    @Volatile var draft: ImportedRecipe? = null

    fun offer(item: Incoming) {
        _incoming.value = item
    }

    /** True for the one caller that takes [item] while it is still pending. */
    fun take(item: Incoming): Boolean = _incoming.compareAndSet(item, null)
}
