package gh.asanteman.launcher.ui

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Process
import android.os.UserManager
import gh.asanteman.launcher.logic.AppKey

data class AppShortcut(
    val id: String,
    val label: String,
)

object Shortcuts {
    fun load(context: Context, key: AppKey): List<AppShortcut> {
        if (Build.VERSION.SDK_INT < 25) return emptyList()
        val launcherApps = context.getSystemService(LauncherApps::class.java) ?: return emptyList()
        if (!launcherApps.hasShortcutHostPermission()) return emptyList()
        val user = if (key.userSerial == 0L) {
            Process.myUserHandle()
        } else {
            context.getSystemService(UserManager::class.java)?.getUserForSerialNumber(key.userSerial)
        } ?: return emptyList()
        var flags = LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
            LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED or
            LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST
        if (Build.VERSION.SDK_INT >= 30) {
            flags = flags or LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED_BY_ANY_LAUNCHER
        }
        val query = LauncherApps.ShortcutQuery()
            .setPackage(key.packageName)
            .setQueryFlags(flags)
        val found = try {
            launcherApps.getShortcuts(query, user).orEmpty()
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: IllegalStateException) {
            emptyList()
        }
        return found.mapNotNull { shortcut ->
            val label = shortcut.shortLabel?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            AppShortcut(shortcut.id, label)
        }.distinctBy { it.id }.take(4)
    }
}
