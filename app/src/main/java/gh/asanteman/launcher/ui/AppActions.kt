package gh.asanteman.launcher.ui

import android.app.Activity
import android.app.ActivityOptions
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.net.Uri
import android.os.Process
import android.os.UserManager
import android.provider.Settings
import android.widget.Toast
import gh.asanteman.launcher.R
import gh.asanteman.launcher.logic.AppKey

object AppActions {
    fun launch(context: Context, key: AppKey, sourceBounds: Rect? = null) {
        val component = ComponentName(key.packageName, key.className)
        val user = userFor(context, key.userSerial)
        val options = revealOptions(context, sourceBounds)
        val launcherApps = context.getSystemService(LauncherApps::class.java)
        if (launcherApps != null && user != null) {
            try {
                launcherApps.startMainActivity(component, user, sourceBounds, options?.toBundle())
                return
            } catch (_: ActivityNotFoundException) {
            } catch (_: SecurityException) {
            } catch (_: IllegalStateException) {
            }
        }
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(component)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        try {
            context.startActivity(intent, options?.toBundle())
        } catch (_: ActivityNotFoundException) {
            toast(context, R.string.cant_open)
        } catch (_: SecurityException) {
            toast(context, R.string.cant_open)
        }
    }

    fun startShortcut(context: Context, key: AppKey, shortcutId: String, sourceBounds: Rect? = null) {
        val launcherApps = context.getSystemService(LauncherApps::class.java) ?: return
        val user = userFor(context, key.userSerial) ?: return
        try {
            launcherApps.startShortcut(key.packageName, shortcutId, sourceBounds, null, user)
        } catch (_: ActivityNotFoundException) {
            toast(context, R.string.cant_open)
        } catch (_: SecurityException) {
            toast(context, R.string.cant_open)
        } catch (_: IllegalStateException) {
            toast(context, R.string.cant_open)
        }
    }

    private fun userFor(context: Context, serial: Long) =
        if (serial == 0L) {
            Process.myUserHandle()
        } else {
            context.getSystemService(UserManager::class.java)?.getUserForSerialNumber(serial)
        }

    private fun revealOptions(context: Context, source: Rect?): ActivityOptions? {
        if (source == null || context !is Activity) return null
        val view = context.window?.decorView ?: return null
        val width = source.width().coerceAtLeast(1)
        val height = source.height().coerceAtLeast(1)
        return try {
            ActivityOptions.makeClipRevealAnimation(view, source.left, source.top, width, height)
        } catch (_: RuntimeException) {
            ActivityOptions.makeScaleUpAnimation(view, source.left, source.top, width, height)
        }
    }

    fun info(context: Context, key: AppKey) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.fromParts("package", key.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            toast(context, R.string.cant_open)
        }
    }

    fun share(context: Context, key: AppKey) {
        val url = "https://play.google.com/store/apps/details?id=${key.packageName}"
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, url)
        val chooser = Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            toast(context, R.string.cant_open)
        }
    }

    fun uninstall(context: Context, key: AppKey) {
        val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:${key.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            toast(context, R.string.cant_uninstall)
        }
    }

    fun notificationAccess(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            toast(context, R.string.cant_open)
        }
    }

    fun listenerEnabled(context: Context): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
        return flat?.contains(context.packageName) == true
    }

    private fun toast(context: Context, message: Int) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
