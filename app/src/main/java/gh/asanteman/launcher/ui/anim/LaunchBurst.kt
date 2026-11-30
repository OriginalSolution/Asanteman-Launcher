package gh.asanteman.launcher.ui.anim

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.ui.components.AppGlyph
import gh.asanteman.launcher.ui.components.IconStyle
import gh.asanteman.launcher.ui.components.rememberAppIcon
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

@Composable
fun LaunchBurst(
    app: InstalledApp,
    anchor: Rect,
    rootOrigin: Offset,
    rootSize: IntSize,
    policy: AnimPolicy,
    style: IconStyle,
    onFinished: () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val field = remember { ParticleField(48) }
    var frame by remember { mutableLongStateOf(0L) }
    val bitmap = rememberAppIcon(app.key)
    LaunchedEffect(app.key) {
        if (policy.off) {
            onFinished()
            return@LaunchedEffect
        }
        progress.animateTo(
            1f,
            tween(
                durationMillis = (340 * policy.scale).toInt().coerceIn(90, 520),
                easing = FastOutSlowInEasing,
            ),
        )
        onFinished()
    }
    LaunchedEffect(policy.particles) {
        if (policy.particles <= 0) return@LaunchedEffect
        var last = 0L
        var emitted = false
        while (isActive) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceIn(0.001f, 0.034f)
                last = now
                if (!emitted) {
                    val origin = Offset(
                        anchor.center.x - rootOrigin.x,
                        anchor.center.y - rootOrigin.y,
                    )
                    field.burst(origin, policy.particles)
                    emitted = true
                }
                field.tick(dt)
                frame = now
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val fraction = progress.value
            drawRect(Color.Black.copy(alpha = 0.28f * fraction))
            if (frame != 0L) field.draw(this)
            val at = burstPoint(anchor, rootOrigin, rootSize, fraction, size.width, size.height)
            drawCircle(
                color = Ashanti.Gold.copy(alpha = (1f - fraction) * 0.85f),
                radius = 24.dp.toPx() + fraction * 110.dp.toPx(),
                center = at,
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }
        Box(
            Modifier
                .offset {
                    val fraction = progress.value
                    val at = burstPoint(anchor, rootOrigin, rootSize, fraction, rootSize.width.toFloat(), rootSize.height.toFloat())
                    val half = 36.dp.toPx()
                    IntOffset((at.x - half).roundToInt(), (at.y - half).roundToInt())
                }
                .graphicsLayer {
                    val fraction = progress.value
                    val scale = 1f + fraction * 1.7f
                    scaleX = scale
                    scaleY = scale
                }
                .size(72.dp),
        ) {
            AppGlyph(
                label = app.label,
                bitmap = bitmap,
                style = style,
                badge = 0,
                iconSize = 72.dp,
            )
        }
    }
}

private fun burstPoint(
    anchor: Rect,
    rootOrigin: Offset,
    rootSize: IntSize,
    fraction: Float,
    width: Float,
    height: Float,
): Offset {
    val start = if (anchor == Rect.Zero) {
        Offset(width / 2f, height / 2f)
    } else {
        Offset(anchor.center.x - rootOrigin.x, anchor.center.y - rootOrigin.y)
    }
    val end = Offset(
        if (rootSize.width > 0) rootSize.width / 2f else width / 2f,
        if (rootSize.height > 0) rootSize.height / 2f else height / 2f,
    )
    return Offset(
        start.x + (end.x - start.x) * fraction,
        start.y + (end.y - start.y) * fraction,
    )
}
