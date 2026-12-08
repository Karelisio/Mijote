package com.karelisio.mijote.platform

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import com.karelisio.mijote.R

/** What the app may ask for, in the order of the intro pages. */
enum class AppPermission(@DrawableRes val icon: Int, @StringRes val title: Int, @StringRes val body: Int) {
    Notifications(R.drawable.ic_notifications, R.string.perm_notifications, R.string.perm_notifications_body),
    ExactAlarms(R.drawable.ic_alarm, R.string.perm_exact_alarms, R.string.perm_exact_alarms_body),
    Camera(R.drawable.ic_photo_camera, R.string.perm_camera, R.string.perm_camera_body),
    Microphone(R.drawable.ic_mic, R.string.perm_microphone, R.string.perm_microphone_body),
    InstallPackages(R.drawable.ic_apk_install, R.string.perm_install, R.string.perm_install_body),
    Battery(R.drawable.ic_battery_full, R.string.perm_battery, R.string.perm_battery_body),
}

enum class PermissionStatus {
    Granted,
    Denied,

    /** Does not exist on this Android version (granted with the app). */
    NotApplicable,

    /** Nothing to grant: the camera is the system camera app's (no CAMERA permission declared). */
    NotNeeded,
}

/** Current state of each [AppPermission]; replaced by a fake in tests. */
fun interface PermissionSource {
    fun status(permission: AppPermission): PermissionStatus
}

/** Reads the permissions on the device and opens their system screens. */
class AndroidPermissions(private val context: Context) : PermissionSource {
    override fun status(permission: AppPermission): PermissionStatus = when (permission) {
        AppPermission.Notifications ->
            if (Build.VERSION.SDK_INT < 33) PermissionStatus.NotApplicable else runtime(Manifest.permission.POST_NOTIFICATIONS)
        AppPermission.ExactAlarms ->
            if (Build.VERSION.SDK_INT < 31) PermissionStatus.NotApplicable
            else granted(context.getSystemService<AlarmManager>()?.canScheduleExactAlarms() == true)
        AppPermission.Camera -> PermissionStatus.NotNeeded
        AppPermission.Microphone -> runtime(Manifest.permission.RECORD_AUDIO)
        AppPermission.InstallPackages ->
            if (Build.VERSION.SDK_INT < 26) PermissionStatus.NotApplicable else granted(context.packageManager.canRequestPackageInstalls())
        AppPermission.Battery ->
            granted(context.getSystemService<PowerManager>()?.isIgnoringBatteryOptimizations(context.packageName) == true)
    }

    private fun runtime(name: String) = granted(ContextCompat.checkSelfPermission(context, name) == PackageManager.PERMISSION_GRANTED)

    private fun granted(value: Boolean) = if (value) PermissionStatus.Granted else PermissionStatus.Denied

    /** The runtime permission behind [permission] (asked with the system dialog), else null. */
    fun runtimeName(permission: AppPermission): String? = when (permission) {
        AppPermission.Notifications -> Manifest.permission.POST_NOTIFICATIONS
        AppPermission.Microphone -> Manifest.permission.RECORD_AUDIO
        else -> null
    }

    /** System screen granting [permission] for this app (special permissions, or a refused runtime one). */
    @SuppressLint("BatteryLife") // Kitchen timers and reminders must ring: the exemption is the point.
    fun settingsIntent(permission: AppPermission): Intent {
        val pkg = Uri.parse("package:${context.packageName}")
        return when {
            permission == AppPermission.ExactAlarms && Build.VERSION.SDK_INT >= 31 ->
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkg)
            permission == AppPermission.InstallPackages && Build.VERSION.SDK_INT >= 26 ->
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, pkg)
            permission == AppPermission.Battery -> Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkg)
            else -> appDetails()
        }
    }

    private fun appDetails() = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))

    /** Opens [intent] from an activity context; the app's details screen when it is not available. */
    fun open(activity: Context, intent: Intent) {
        try {
            activity.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            runCatching { activity.startActivity(appDetails()) }
        } catch (_: SecurityException) {
            runCatching { activity.startActivity(appDetails()) }
        }
    }

    /** Honor / MagicOS: "App launch" settings, which stop background apps unless set to manual. */
    fun honorLaunchIntent(): Intent? = if (!isHonor()) null else Intent().setComponent(
        ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
    )

    companion object {
        fun isHonor(): Boolean = Build.MANUFACTURER.equals("HONOR", ignoreCase = true) || Build.BRAND.equals("HONOR", ignoreCase = true)
    }
}
