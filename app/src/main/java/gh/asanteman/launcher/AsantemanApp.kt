package gh.asanteman.launcher

import android.app.Application
import android.os.StrictMode
import gh.asanteman.launcher.BuildConfig
import gh.asanteman.launcher.badge.BadgeStore
import gh.asanteman.launcher.data.LauncherAppsMonitor
import gh.asanteman.launcher.data.LauncherRepository
import gh.asanteman.launcher.media.NowPlayingMonitor
import gh.asanteman.launcher.ui.HomeRole

class AsantemanApp : Application() {
    lateinit var repository: LauncherRepository
        private set
    val badges: BadgeStore = BadgeStore()
    lateinit var nowPlaying: NowPlayingMonitor
        private set

    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
        if (BuildConfig.DEBUG) {
            // penaltyLog only. penaltyDeath would close the process on the first
            // disk or binder call and look like the icon does nothing.
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build(),
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build(),
            )
        }
        try {
            HomeRole.restoreLaunchable(this)
            repository = LauncherRepository(this)
            nowPlaying = NowPlayingMonitor(this)
            LauncherAppsMonitor(this).start()
        } catch (error: Throwable) {
            CrashLog.write(this, CrashLog.format("app", error))
        }
    }
}
