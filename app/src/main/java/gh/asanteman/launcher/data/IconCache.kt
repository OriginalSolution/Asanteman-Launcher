package gh.asanteman.launcher.data

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import gh.asanteman.launcher.logic.AppKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

object IconCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()
    private val gate = Semaphore(permits = 3)

    fun peek(key: AppKey): ImageBitmap? = cache[key.id]

    suspend fun load(context: Context, key: AppKey): ImageBitmap? {
        cache[key.id]?.let { return it }
        return gate.withPermit {
            cache[key.id]?.let { return@withPermit it }
            withContext(Dispatchers.IO) {
                try {
                    val drawable = context.packageManager.getActivityIcon(
                        ComponentName(key.packageName, key.className),
                    )
                    val bitmap = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    drawable.setBounds(0, 0, 160, 160)
                    drawable.draw(canvas)
                    val image = bitmap.asImageBitmap()
                    cache[key.id] = image
                    image
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    fun clearPackage(packageName: String) {
        val prefix = "$packageName/"
        cache.keys.filter { it.startsWith(prefix) }.forEach { cache.remove(it) }
    }
}
