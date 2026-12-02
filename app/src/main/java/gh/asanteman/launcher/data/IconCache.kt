package gh.asanteman.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Process
import android.os.UserManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import gh.asanteman.launcher.logic.AppKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.util.Collections

object IconCache {
    private const val MAX = 128
    private val cache = Collections.synchronizedMap(
        object : LinkedHashMap<String, ImageBitmap>(MAX, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?) = size > MAX
        },
    )
    private val gate = Semaphore(permits = 3)

    fun peek(key: AppKey): ImageBitmap? = cache[key.id]

    suspend fun load(context: Context, key: AppKey): ImageBitmap? {
        cache[key.id]?.let { return it }
        return gate.withPermit {
            cache[key.id]?.let { return@withPermit it }
            withContext(Dispatchers.IO) {
                try {
                    val drawable = iconFor(context, key) ?: return@withContext null
                    val bitmap = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    drawable.setBounds(0, 0, 160, 160)
                    drawable.draw(canvas)
                    val image = withContext(Dispatchers.Main) { bitmap.asImageBitmap() }
                    cache[key.id] = image
                    image
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    private fun iconFor(context: Context, key: AppKey): android.graphics.drawable.Drawable? {
        val launcherApps = context.getSystemService(LauncherApps::class.java)
        val userManager = context.getSystemService(UserManager::class.java)
        val user = if (key.userSerial == 0L) {
            Process.myUserHandle()
        } else {
            userManager?.getUserForSerialNumber(key.userSerial)
        }
        if (launcherApps != null && user != null) {
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(ComponentName(key.packageName, key.className))
            val match = try {
                launcherApps.resolveActivity(intent, user)
            } catch (_: SecurityException) {
                null
            }
            match?.getIcon(context.resources.displayMetrics.densityDpi)?.let { return it }
        }
        return try {
            context.packageManager.getActivityIcon(ComponentName(key.packageName, key.className))
        } catch (_: Exception) {
            null
        }
    }

    fun clearPackage(packageName: String) {
        val prefix = "$packageName/"
        cache.keys.filter { it.startsWith(prefix) }.toList().forEach { cache.remove(it) }
    }
}
