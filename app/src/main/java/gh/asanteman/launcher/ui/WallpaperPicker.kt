package gh.asanteman.launcher.ui

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import gh.asanteman.launcher.R
import gh.asanteman.launcher.logic.WallpaperCatalog
import gh.asanteman.launcher.logic.WallpaperEntry
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.cos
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
    val widthDp = context.resources.configuration.smallestScreenWidthDp
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(720))
    }
    val focus = ((spin.value % count) + count) % count
    val focused = wallpapers[focus.roundToInt().mod(count)]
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
            BoxWithConstraints(
                Modifier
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
                                scope.launch { spin.stop() }
                            },
                            onHorizontalDrag = { _, drag ->
                                dragVelocity = -drag / 160f
                                scope.launch { spin.snapTo(spin.value - drag / 180f) }
                            },
                            onDragEnd = {
                                val projected = spin.value + dragVelocity * 8f
                                val target = projected.roundToInt().toFloat()
                                scope.launch { spin.animateTo(target, tween(420)) }
                            },
                        )
                    },
            ) {
                val radius = maxWidth * 0.42f
                wallpapers.forEachIndexed { index, entry ->
                    val delta = WallpaperCatalog.circularDelta(index, focus, count)
                    if (abs(delta) > 2.4f) return@forEachIndexed
                    val angle = delta * 0.62f
                    val scale = (1.18f - abs(delta) * 0.28f).coerceAtLeast(0.42f)
                    val thumb = rememberAssetThumb(entry.thumb)
                    Box(
                        Modifier
                            .align(Alignment.Center)
                            .zIndex(10f - abs(delta))
                            .graphicsLayer {
                                translationX = sin(angle) * radius.toPx()
                                translationY = (1f - cos(angle)) * 36.dp.toPx()
                                scaleX = scale
                                scaleY = scale
                                alpha = (1f - abs(delta) * 0.28f).coerceIn(0.25f, 1f)
                                rotationY = delta * -28f
                                cameraDistance = 10f * density
                            }
                            .size(168.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (abs(delta) < 0.5f) 2.5.dp else 1.dp,
                                color = if (abs(delta) < 0.5f) Ashanti.GoldBright else Ashanti.GoldDeep,
                                shape = CircleShape,
                            )
                            .background(Color.Black),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (thumb != null) {
                            androidx.compose.foundation.Image(
                                bitmap = thumb,
                                contentDescription = entry.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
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
                            if (ok) {
                                Toast.makeText(context, R.string.wallpaper_set, Toast.LENGTH_SHORT).show()
                                onSet(focused)
                            } else {
                                Toast.makeText(context, R.string.wallpaper_failed, Toast.LENGTH_SHORT).show()
                            }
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
private fun rememberAssetThumb(path: String): ImageBitmap? {
    val context = LocalContext.current
    var image by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(path) {
        image = withContext(Dispatchers.IO) {
            context.assets.open(path).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }
    }
    return image
}
