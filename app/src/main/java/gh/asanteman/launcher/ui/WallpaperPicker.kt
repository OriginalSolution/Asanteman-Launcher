package gh.asanteman.launcher.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.R
import gh.asanteman.launcher.logic.WallpaperCatalog
import gh.asanteman.launcher.logic.WallpaperEntry
import gh.asanteman.launcher.ui.theme.Ashanti
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Collections
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private val MidnightInk = Color(0xF0060A16)

@Composable
fun WallpaperPicker(
    wallpapers: List<WallpaperEntry>,
    onSet: (WallpaperEntry) -> Unit,
    onLater: () -> Unit,
) {
    if (wallpapers.isEmpty()) return
    val count = wallpapers.size
    val spin = remember { Animatable(0f) }
    val entrance = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var dragVelocity by remember { mutableFloatStateOf(0f) }
    var applying by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val widthDp = LocalConfiguration.current.smallestScreenWidthDp
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(720))
    }
    var selected by remember(count) { mutableIntStateOf(0) }
    val spins = remember(count) { Channel<Float>(Channel.CONFLATED) }
    LaunchedEffect(count) {
        for (value in spins) spin.snapTo(value)
    }
    LaunchedEffect(spin, count) {
        snapshotFlow {
            val raw = ((spin.value % count) + count) % count
            raw.roundToInt().mod(count)
        }.distinctUntilChanged().collect { selected = it }
    }
    val focused = wallpapers[selected]
    Box(
        Modifier
            .fillMaxSize()
            .background(MidnightInk),
    ) {
        Column(
            Modifier.fillMaxSize().padding(top = 48.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.choose_wallpaper),
                color = Ashanti.GoldBright,
                fontSize = 28.sp,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            var finger by remember { mutableFloatStateOf(0f) }
            WallpaperWheel(
                spin = spin,
                wallpapers = wallpapers,
                selected = selected,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        val shown = entrance.value
                        alpha = shown
                        scaleX = 0.82f + 0.18f * shown
                        scaleY = scaleX
                        rotationZ = (1f - shown) * -12f
                    }
                    .pointerInput(count, applying) {
                        if (applying) return@pointerInput
                        detectHorizontalDragGestures(
                            onDragStart = {
                                dragVelocity = 0f
                                finger = spin.value
                                scope.launch { spin.stop() }
                            },
                            onHorizontalDrag = { _, drag ->
                                dragVelocity = -drag / 160f
                                finger -= drag / 180f
                                spins.trySend(finger)
                            },
                            onDragEnd = {
                                val projected = finger + dragVelocity * 8f
                                val target = projected.roundToInt().toFloat()
                                finger = target
                                scope.launch { spin.animateTo(target, tween(420)) }
                            },
                        )
                    },
            )
            Text(
                text = focused.name,
                color = Ashanti.GoldBright,
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(top = 8.dp, bottom = 18.dp),
            )
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(Ashanti.Gold)
                    .clickable(enabled = !applying) {
                        applying = true
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) {
                                WallpaperApplier.apply(context, focused, widthDp)
                            }
                            applying = false
                            onSet(focused)
                            Toast.makeText(
                                context,
                                if (ok) R.string.wallpaper_set else R.string.wallpaper_failed,
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                    }
                    .padding(horizontal = 28.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (applying) {
                    CircularProgressIndicator(
                        color = Ashanti.Ink,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Text(
                        text = stringResource(R.string.set_wallpaper),
                        color = Ashanti.Ink,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Serif,
                    )
                }
            }
            Text(
                text = stringResource(R.string.maybe_later),
                color = Ashanti.GoldDim,
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .clickable(enabled = !applying, onClick = onLater)
                    .padding(8.dp),
            )
        }
    }
}

@Composable
private fun WallpaperWheel(
    spin: Animatable<Float, androidx.compose.animation.core.AnimationVector1D>,
    wallpapers: List<WallpaperEntry>,
    selected: Int,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val radiusPx = with(density) { 168.dp.toPx() }
    val liftPx = with(density) { 36.dp.toPx() }
    val densityScale = density.density
    Layout(
        modifier = modifier,
        content = {
            wallpapers.forEachIndexed { index, entry ->
                val thumb = rememberAssetThumb(entry.thumb)
                Box(
                    Modifier
                        .size(168.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (index == selected) 2.5.dp else 1.dp,
                            color = if (index == selected) Ashanti.GoldBright else Ashanti.GoldDeep,
                            shape = CircleShape,
                        )
                        .background(Color.Black),
                    contentAlignment = Alignment.Center,
                ) {
                    if (thumb != null) {
                        Image(
                            bitmap = thumb,
                            contentDescription = entry.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        layout(width, height) {
            val count = wallpapers.size
            val focus = ((spin.value % count) + count) % count
            placeables.forEachIndexed { index, placeable ->
                val delta = WallpaperCatalog.circularDelta(index, focus, count)
                if (abs(delta) > 2.4f) return@forEachIndexed
                val angle = delta * 0.62f
                val scale = (1.18f - abs(delta) * 0.28f).coerceAtLeast(0.42f)
                placeable.placeWithLayer(
                    x = (width - placeable.width) / 2,
                    y = (height - placeable.height) / 2,
                    zIndex = 10f - abs(delta),
                ) {
                    translationX = sin(angle) * radiusPx
                    translationY = (1f - cos(angle)) * liftPx
                    scaleX = scale
                    scaleY = scale
                    alpha = (1f - abs(delta) * 0.28f).coerceIn(0.25f, 1f)
                    rotationY = delta * -28f
                    cameraDistance = 10f * densityScale
                }
            }
        }
    }
}

@Composable
private fun rememberAssetThumb(path: String): ImageBitmap? {
    val context = LocalContext.current
    var image by remember(path) { mutableStateOf(WallpaperThumbs.peek(path)) }
    LaunchedEffect(path) {
        if (image != null) return@LaunchedEffect
        image = try {
            WallpaperThumbs.load(context, path)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            Log.e("AsantemanWallpaper", "Could not load thumb $path", error)
            null
        }
    }
    return image
}

private object WallpaperThumbs {
    private const val TARGET_PX = 256
    private const val MAX = 16
    private val cache = Collections.synchronizedMap(
        object : LinkedHashMap<String, ImageBitmap>(MAX, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?) = size > MAX
        },
    )

    fun peek(path: String): ImageBitmap? = cache[path]

    suspend fun load(context: android.content.Context, path: String): ImageBitmap? {
        if (!path.startsWith("wallpapers/thumbs/")) return null
        cache[path]?.let { return it }
        val bitmap = withContext(Dispatchers.IO) { decode(context, path) } ?: return null
        val image = withContext(Dispatchers.Main.immediate) { bitmap.asImageBitmap() }
        cache[path] = image
        return image
    }

    private fun decode(context: android.content.Context, path: String): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
        val options = BitmapFactory.Options().apply {
            inSampleSize = WallpaperCatalog.sampleSize(bounds.outWidth, bounds.outHeight, TARGET_PX)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.assets.open(path).use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val longest = max(decoded.width, decoded.height)
        if (longest <= TARGET_PX) return decoded
        val scale = TARGET_PX.toFloat() / longest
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
