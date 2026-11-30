package gh.asanteman.launcher

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import gh.asanteman.launcher.badge.BadgeStore
import gh.asanteman.launcher.data.LauncherRepository
import gh.asanteman.launcher.data.PackageChangeReceiver
import gh.asanteman.launcher.media.NowPlayingMonitor

class AsantemanApp : Application() {
    lateinit var repository: LauncherRepository
        private set
    val badges: BadgeStore = BadgeStore()
    lateinit var nowPlaying: NowPlayingMonitor
        private set

    private val packageReceiver = PackageChangeReceiver()

    override fun onCreate() {
        super.onCreate()
        repository = LauncherRepository(this)
        nowPlaying = NowPlayingMonitor(this)
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(packageReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(packageReceiver, filter)
        }
    }
}
