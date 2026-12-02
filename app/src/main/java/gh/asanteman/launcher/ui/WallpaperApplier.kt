package gh.asanteman.launcher.ui

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import gh.asanteman.launcher.logic.WallpaperCatalog
import gh.asanteman.launcher.logic.WallpaperEntry

object WallpaperApplier {
    fun apply(context: Context, entry: WallpaperEntry, smallestWidthDp: Int): Boolean {
        val path = WallpaperCatalog.assetFor(entry, smallestWidthDp)
        return try {
            context.assets.open(path).use { stream ->
                val manager = WallpaperManager.getInstance(context)
                if (Build.VERSION.SDK_INT >= 24) {
                    manager.setStream(
                        stream,
                        null,
                        true,
                        WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK,
                    )
                } else {
                    manager.setStream(stream)
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}
