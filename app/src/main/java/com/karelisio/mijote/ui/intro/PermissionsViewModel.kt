package com.karelisio.mijote.ui.intro

import androidx.lifecycle.ViewModel
import com.karelisio.mijote.platform.AppPermission
import com.karelisio.mijote.platform.PermissionSource
import com.karelisio.mijote.platform.PermissionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** State of each permission, read again when the app comes back to the front (ON_RESUME). */
class PermissionsViewModel(private val source: PermissionSource) : ViewModel() {
    private val _statuses = MutableStateFlow(read())
    val statuses: StateFlow<Map<AppPermission, PermissionStatus>> = _statuses

    /**
     * Intro pages: the permissions still to grant when the intro starts. Fixed then, so that a page
     * just granted stays to show its check mark.
     */
    val pages: List<AppPermission> = _statuses.value.filterValues { it == PermissionStatus.Denied }.keys.toList()

    /** Runtime permissions already asked once: the next "Allow" opens the app's settings. */
    private val asked = mutableSetOf<AppPermission>()

    fun refresh() {
        _statuses.value = read()
    }

    /** Marks [permission] as asked; true when it was asked before (its system dialog may no longer show). */
    fun markAsked(permission: AppPermission): Boolean = !asked.add(permission)

    private fun read(): Map<AppPermission, PermissionStatus> = AppPermission.entries.associateWith(source::status)
}
