package gh.asanteman.launcher.data

import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserHandle
import gh.asanteman.launcher.AsantemanApp

/**
 * Live install, remove, and work-profile changes. Replaces the package broadcast,
 * which never sees another user's apps.
 */
class LauncherAppsMonitor(context: Context) : LauncherApps.Callback() {
    private val app = context.applicationContext as AsantemanApp
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    fun start() {
        val apps = launcherApps ?: return
        try {
            apps.registerCallback(this)
        } catch (_: SecurityException) {
        }
    }

    override fun onPackageRemoved(packageName: String, user: UserHandle) = refresh(packageName)

    override fun onPackageAdded(packageName: String, user: UserHandle) = refresh(packageName)

    override fun onPackageChanged(packageName: String, user: UserHandle) = refresh(packageName)

    override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
        packageNames.forEach { refresh(it) }
    }

    override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
        packageNames.forEach { refresh(it) }
    }

    private fun refresh(packageName: String) {
        IconCache.clearPackage(packageName)
        app.repository.reload()
    }
}
