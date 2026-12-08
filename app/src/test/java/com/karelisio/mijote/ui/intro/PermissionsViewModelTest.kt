package com.karelisio.mijote.ui.intro

import android.Manifest
import android.app.Application
import android.os.PowerManager
import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.platform.AndroidPermissions
import com.karelisio.mijote.platform.AppPermission
import com.karelisio.mijote.platform.PermissionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager

/** Permission pages and states by Android version, read on the (Robolectric) device. */
@RunWith(RobolectricTestRunner::class)
class PermissionsViewModelTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun viewModel() = PermissionsViewModel(AndroidPermissions(app))

    private fun grantAll() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.RECORD_AUDIO)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        shadowOf(app.packageManager).setCanRequestPackageInstalls(true)
        shadowOf(app.getSystemService(PowerManager::class.java)).setIgnoringBatteryOptimizations(app.packageName, true)
    }

    @Test
    @Config(sdk = [30])
    fun android11HasNoNotificationOrExactAlarmPage() {
        val vm = viewModel()
        val s = vm.statuses.value
        assertEquals(PermissionStatus.NotApplicable, s[AppPermission.Notifications])
        assertEquals(PermissionStatus.NotApplicable, s[AppPermission.ExactAlarms])
        assertEquals(PermissionStatus.NotNeeded, s[AppPermission.Camera])
        assertEquals(PermissionStatus.Denied, s[AppPermission.Microphone])
        assertEquals(PermissionStatus.Denied, s[AppPermission.InstallPackages])
        assertEquals(PermissionStatus.Denied, s[AppPermission.Battery])
        assertEquals(listOf(AppPermission.Microphone, AppPermission.InstallPackages, AppPermission.Battery), vm.pages)
    }

    @Test
    @Config(sdk = [33])
    fun android13AsksEverythingInOrder() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        val vm = viewModel()
        assertEquals(
            listOf(AppPermission.Notifications, AppPermission.ExactAlarms, AppPermission.Microphone, AppPermission.InstallPackages, AppPermission.Battery),
            vm.pages,
        )
    }

    @Test
    fun grantedPermissionsAreReadAgainButPagesStay() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        val vm = viewModel()
        val pages = vm.pages
        assertTrue(AppPermission.Notifications in pages && AppPermission.Battery in pages)
        grantAll()
        assertEquals(PermissionStatus.Denied, vm.statuses.value[AppPermission.Notifications])
        vm.refresh()
        assertEquals(
            AppPermission.entries.filter { it != AppPermission.Camera }.associateWith { PermissionStatus.Granted } +
                (AppPermission.Camera to PermissionStatus.NotNeeded),
            vm.statuses.value,
        )
        // The intro keeps its pages: a page just granted shows its check mark.
        assertEquals(pages, vm.pages)
        // Already granted at the start: no page at all.
        assertEquals(emptyList<AppPermission>(), viewModel().pages)
    }

    @Test
    fun aRuntimePermissionAskedTwiceGoesToTheSettings() {
        val vm = viewModel()
        assertFalse(vm.markAsked(AppPermission.Microphone))
        assertTrue(vm.markAsked(AppPermission.Microphone))
        assertFalse(vm.markAsked(AppPermission.Notifications))
    }
}
