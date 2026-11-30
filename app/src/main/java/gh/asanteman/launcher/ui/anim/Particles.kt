package gh.asanteman.launcher.ui.anim

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlinx.coroutines.isActive
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class ParticleField(capacity: Int) {
    private val cap = capacity
    private val x = FloatArray(capacity)
    private val y = FloatArray(capacity)
    private val vx = FloatArray(capacity)
    private val vy = FloatArray(capacity)
    private val life = FloatArray(capacity)
    private val maxLife = FloatArray(capacity)
    private val radius = FloatArray(capacity)
    private val spin = FloatArray(capacity)
    private val shard = BooleanArray(capacity)
    private var count = 0
    private var ambient = false
    var width = 0f
    var height = 0f

    fun burst(origin: Offset, amount: Int) {
        ambient = false
        count = amount.coerceIn(0, cap)
        val random = Random(System.nanoTime())
        for (i in 0 until count) {
            val angle = random.nextFloat() * 6.2831855f
            val speed = 140f + random.nextFloat() * 560f
            x[i] = origin.x
            y[i] = origin.y
            vx[i] = cos(angle) * speed
            vy[i] = sin(angle) * speed - 120f
            maxLife[i] = 0.40f + random.nextFloat() * 0.45f
            life[i] = maxLife[i]
            radius[i] = 1.6f + random.nextFloat() * 3.4f
            spin[i] = random.nextFloat() * 6f
            shard[i] = i % 2 == 0
        }
    }

    fun seedAmbient(width: Float, height: Float) {
        ambient = true
        this.width = width
        this.height = height
        count = cap
        val random = Random(width.toBits() xor height.toBits())
        for (i in 0 until count) {
            x[i] = random.nextFloat() * width
            y[i] = random.nextFloat() * height
            vx[i] = -8f + random.nextFloat() * 16f
            vy[i] = -18f - random.nextFloat() * 14f
            life[i] = 1f
            maxLife[i] = 1f
            radius[i] = 1.1f + random.nextFloat() * 1.8f
            spin[i] = 0f
            shard[i] = false
        }
    }

    fun tick(dt: Float) {
        if (count == 0) return
        for (i in 0 until count) {
            if (!ambient) {
                life[i] -= dt
                if (life[i] <= 0f) continue
                vy[i] += 380f * dt
            }
            x[i] += vx[i] * dt
            y[i] += vy[i] * dt
            spin[i] += dt * 3f
            if (ambient && width > 0f) {
                if (y[i] < -8f) y[i] = height + 8f
                if (x[i] < -8f) x[i] = width
                if (x[i] > width + 8f) x[i] = 0f
            }
        }
    }

    fun draw(scope: DrawScope) {
        for (i in 0 until count) {
            val alpha = if (ambient) 0.4f else (life[i] / maxLife[i]).coerceIn(0f, 1f)
            if (alpha <= 0f) continue
            val color = if (i % 3 == 0) Ashanti.GoldBright else Ashanti.Gold
            val center = Offset(x[i], y[i])
            if (shard[i]) {
                scope.rotate(degrees = spin[i] * 40f, pivot = center) {
                    drawRect(
                        color = color.copy(alpha = alpha),
                        topLeft = Offset(center.x - radius[i], center.y - radius[i] * 0.35f),
                        size = Size(radius[i] * 2.1f, radius[i] * 0.7f),
                    )
                }
            } else {
                scope.drawCircle(color.copy(alpha = alpha), radius = radius[i], center = center)
            }
        }
    }
}

@Composable
fun AmbientMotes(enabled: Boolean, modifier: Modifier = Modifier) {
    val field = remember { ParticleField(14) }
    val measured = remember { floatArrayOf(0f, 0f) }
    var seeded by remember { mutableLongStateOf(0L) }
    var frame by remember { mutableLongStateOf(0L) }
    LaunchedEffect(enabled) {
        if (!enabled) return@LaunchedEffect
        var last = 0L
        while (isActive) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceIn(0.001f, 0.034f)
                last = now
                val width = measured[0]
                val height = measured[1]
                if (width > 0f && height > 0f && seeded == 0L) {
                    field.seedAmbient(width, height)
                    seeded = 1L
                } else if (seeded != 0L) {
                    field.width = width
                    field.height = height
                    field.tick(dt)
                }
                frame = now
            }
        }
    }
    Canvas(modifier) {
        measured[0] = size.width
        measured[1] = size.height
        if (frame != 0L) field.draw(this)
    }
}
