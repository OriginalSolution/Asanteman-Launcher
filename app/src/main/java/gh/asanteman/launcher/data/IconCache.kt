package gh.asanteman.launcher.data

import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import gh.asanteman.launcher.logic.AppKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

object IconCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun peek(key: AppKey): ImageBitmap? = cache[key.id]

    suspend fun load(context: Context, key: AppKey): ImageBitmap? {
        cache[key.id]?.let { return it }
        val bitmap = withContext(Dispatchers.IO) {
            try {
                val drawable: Drawable = context.packageManager.getActivityIcon(
                    ComponentName(key.packageName, key.className),
                )
                drawable.toBitmap(160, 160)
            } catch (_: Exception) {
                null
            }
        } ?: return null
        val image = bitmap.asImageBitmap()
        cache[key.id] = image
        return image
    }

    fun clearPackage(packageName: String) {
        val prefix = "$packageName/"
        cache.keys.filter { it.startsWith(prefix) }.forEach { cache.remove(it) }
    }
}
