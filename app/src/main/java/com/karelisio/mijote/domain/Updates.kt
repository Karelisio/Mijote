package com.karelisio.mijote.domain

/* In-app update policy (v1 (tag v1.2.0) `src/features/update/update.ts`), with v2's 6-hour launch cadence. */

/** At most one automatic check every 6 hours (a check on demand is always allowed). */
const val AUTO_CHECK_INTERVAL_MS = 6 * 3600 * 1000L

/** Is a launch check due? Never checked, 6 h passed, or the clock went back (changed by hand). */
fun isAutoCheckDue(lastCheck: Long, now: Long): Boolean =
    lastCheck <= 0 || now < lastCheck || now - lastCheck >= AUTO_CHECK_INTERVAL_MS

sealed interface UpdateDecision {
    data object UpToDate : UpdateDecision

    /** [prompt]: show the update sheet (not after "Later" for this release, unless asked for). */
    data class Available(val release: ReleaseInfo, val prompt: Boolean) : UpdateDecision
}

/**
 * [latest] (null: no APK release) against the [installed] version; [silent] for the launch check,
 * which respects "Later" ([dismissedTag]) while a check on demand always shows the sheet.
 */
fun decideUpdate(latest: ReleaseInfo?, installed: String, dismissedTag: String?, silent: Boolean): UpdateDecision =
    if (latest == null || compareVersions(latest.version, installed) <= 0) {
        UpdateDecision.UpToDate
    } else {
        UpdateDecision.Available(latest, prompt = !silent || dismissedTag != latest.tag)
    }

/** Download hosts: github.com, then the redirects GitHub sends release assets through. */
fun isAllowedDownloadHost(url: String, first: Boolean): Boolean {
    if (isGithubDownloadUrl(url)) return true
    if (first) return false
    return runCatching {
        val u = java.net.URL(url)
        val host = u.host.lowercase()
        u.protocol == "https" && (host == "objects.githubusercontent.com" || host == "release-assets.githubusercontent.com")
    }.getOrDefault(false)
}
