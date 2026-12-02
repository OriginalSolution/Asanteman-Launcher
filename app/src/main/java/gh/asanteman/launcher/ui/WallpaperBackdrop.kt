package gh.asanteman.launcher.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import gh.asanteman.launcher.logic.WallpaperCatalog
import gh.asanteman.launcher.logic.WallpaperEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Collections
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.max

/**
 * Draws the wallpaper the user picked. Fold and cover use different assets, and
 * the choice follows [LocalConfiguration] so opening the Fold swaps the picture.
 * The bitmap is decoded off the main thread.
 */
@Composable
fun WallpaperBackdrop(entry: WallpaperEntry, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val path = WallpaperCatalog.assetFor(entry, configuration.smallestScreenWidthDp)
    val target = max(configuration.screenWidthDp, configuration.screenHeightDp).let { longestDp ->
        (longestDp * configuration.densityDpi / 160f).toInt().coerceIn(720, 1920)
    }
    var image by remember(path) { mutableStateOf(WallpaperBitmaps.peek(path)) }
    LaunchedEffect(path, target) {
        if (image != null) return@LaunchedEffect
        image = try {
            WallpaperBitmaps.load(context, path, target)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            Log.e("AsantemanWallpaper", "Could not draw $path", error)
            null
        }
    }
    val bitmap = image ?: return
    Image(
        bitmap = bitmap,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize(),
    )
}

private object WallpaperBitmaps {
    private const val MAX = 2
    private val cache = Collections.synchronizedMap(
        object : LinkedHashMap<String, ImageBitmap>(MAX, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?) = size > MAX
        },
    )

    fun peek(path: String): ImageBitmap? = cache[path]

    suspend fun load(context: android.content.Context, path: String, targetPx: Int): ImageBitmap? {
        if (!path.startsWith("wallpapers/phone/") && !path.startsWith("wallpapers/fold/")) return null
        cache[path]?.let { return it }
        val bitmap = withContext(Dispatchers.IO) { decode(context, path, targetPx) } ?: return null
        val image = withContext(Dispatchers.Main.immediate) { bitmap.asImageBitmap() }
        cache[path] = image
        return image
    }

    private fun decode(context: android.content.Context, path: String, targetPx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
        val options = BitmapFactory.Options().apply {
            inSampleSize = WallpaperCatalog.sampleSize(bounds.outWidth, bounds.outHeight, targetPx)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.assets.open(path).use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val longest = max(decoded.width, decoded.height)
        if (longest <= targetPx) return decoded
        val scale = targetPx.toFloat() / longest
        val scaled = Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * scale).toInt().coerceAtLeast(1),
            (decoded.height * scale).toInt().coerceAtLeast(1),
            true,
        )
        if (scaled !== decoded) decoded.recycle()
        return scaled
    }
}
