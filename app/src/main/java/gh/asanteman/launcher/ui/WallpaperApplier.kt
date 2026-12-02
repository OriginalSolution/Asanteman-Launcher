package gh.asanteman.launcher.ui

import android.Manifest
import android.app.WallpaperManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import gh.asanteman.launcher.logic.WallpaperCatalog
import gh.asanteman.launcher.logic.WallpaperEntry
import java.io.ByteArrayInputStream

object WallpaperApplier {
    private const val TAG = "AsantemanWallpaper"

    /**
     * Sets the system wallpaper from the fold or phone asset. Must be called off
     * the main thread. A failure is logged and returned; the caller still saves
     * the choice so the home screen can draw the image itself.
     */
    fun apply(context: Context, entry: WallpaperEntry, smallestWidthDp: Int): Boolean {
        if (context.checkSelfPermission(Manifest.permission.SET_WALLPAPER) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "SET_WALLPAPER is not granted")
            return false
        }
        val path = WallpaperCatalog.assetFor(entry, smallestWidthDp)
        if (!path.startsWith("wallpapers/phone/") && !path.startsWith("wallpapers/fold/")) {
            Log.e(TAG, "Refusing to set a non-wallpaper asset: $path")
            return false
        }
        return try {
            val bytes = context.assets.open(path).use { it.readBytes() }
            ByteArrayInputStream(bytes).use { stream ->
                val manager = WallpaperManager.getInstance(context.applicationContext)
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
        } catch (error: Exception) {
            Log.e(TAG, "setStream failed for $path", error)
            false
        }
    }
}
