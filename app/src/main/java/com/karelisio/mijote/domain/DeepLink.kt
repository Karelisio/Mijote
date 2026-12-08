package com.karelisio.mijote.domain

import java.util.concurrent.atomic.AtomicBoolean

/* External links (app shortcuts, mijote://…) → in-app path, as v1 (tag v1.2.0) `src/app/deepLink.ts`. */

private val MIJOTE_LINK = jsRegex("""^mijote://(.*)$""")
private val WEB_LINK = jsRegex("""^https?://[^/]+/(.*)$""")
private val TRAILING_SLASHES = jsRegex("""/+$""")
private val KNOWN_PATH = jsRegex("""^/(recipes|planner|shopping|settings|import|cook-with)(/|$|\?)""")

/** Maps an external deep link to an in-app path ("/recipes", "/shopping", "/recipes/new"…), else null. */
fun deepLinkToPath(url: String): String? {
    val m = MIJOTE_LINK.find(url) ?: WEB_LINK.find(url) ?: return null
    val path = "/${m.groupValues[1]}".replace(TRAILING_SLASHES, "").ifEmpty { "/recipes" }
    return if (KNOWN_PATH.containsMatchIn(path)) path else "/recipes"
}

/**
 * The launch link is handled once per process: the activity is recreated with the same intent
 * (rotation, theme change) and handling it again would send the user back to the shortcut screen.
 */
class LaunchLink {
    private val handled = AtomicBoolean(false)

    /** Path of the launch link on the first call only; `getLaunchUrl` is not called again afterwards. */
    fun take(getLaunchUrl: () -> String?): String? {
        if (!handled.compareAndSet(false, true)) return null
        return getLaunchUrl()?.takeIf { it.isNotEmpty() }?.let(::deepLinkToPath)
    }
}
