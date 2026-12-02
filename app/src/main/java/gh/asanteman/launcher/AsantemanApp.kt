package gh.asanteman.launcher

import android.app.Application
import android.os.StrictMode
import gh.asanteman.launcher.BuildConfig
import gh.asanteman.launcher.badge.BadgeStore
import gh.asanteman.launcher.data.LauncherAppsMonitor
import gh.asanteman.launcher.data.LauncherRepository
import gh.asanteman.launcher.media.NowPlayingMonitor

class AsantemanApp : Application() {
    lateinit var repository: LauncherRepository
        private set
    val badges: BadgeStore = BadgeStore()
    lateinit var nowPlaying: NowPlayingMonitor
        private set

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build(),
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build(),
            )
        }
        repository = LauncherRepository(this)
        nowPlaying = NowPlayingMonitor(this)
        LauncherAppsMonitor(this).start()
    }
}
