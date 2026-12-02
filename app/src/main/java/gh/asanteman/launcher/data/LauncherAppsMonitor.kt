package gh.asanteman.launcher.data

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.UserHandle
import gh.asanteman.launcher.AsantemanApp

/**
 * Live install, remove, and work-profile changes. Replaces the package broadcast,
 * which never sees another user's apps.
 */
class LauncherAppsMonitor(context: Context) : LauncherApps.Callback() {
    private val app = context.applicationContext as AsantemanApp
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val thread = HandlerThread("asanteman-packages").apply { start() }
    private val handler = Handler(thread.looper)
    private val main = Handler(Looper.getMainLooper())
    private val reload = Runnable { app.repository.reload() }

    fun start() {
        val apps = launcherApps ?: return
        try {
            apps.registerCallback(this, handler)
        } catch (_: SecurityException) {
        }
    }

    override fun onPackageRemoved(packageName: String, user: UserHandle) = refresh(packageName)

    override fun onPackageAdded(packageName: String, user: UserHandle) = refresh(packageName)

    override fun onPackageChanged(packageName: String, user: UserHandle) = refresh(packageName)

    override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
        packageNames.forEach(IconCache::clearPackage)
        schedule()
    }

    override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
        packageNames.forEach(IconCache::clearPackage)
        schedule()
    }

    private fun refresh(packageName: String) {
        IconCache.clearPackage(packageName)
        schedule()
    }

    private fun schedule() {
        main.removeCallbacks(reload)
        main.postDelayed(reload, 400L)
    }
}
