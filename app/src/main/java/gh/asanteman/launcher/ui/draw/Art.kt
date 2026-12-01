package gh.asanteman.launcher.ui.draw

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun DrawScope.drawKente(phase: Float, alpha: Float) {
    if (alpha <= 0f || size.minDimension <= 0f) return
    val bands = 8
    val bandW = size.width / bands
    val colors = listOf(
        Ashanti.Ink,
        Ashanti.GoldDeep,
        Ashanti.KenteRed,
        Ashanti.KenteGreen,
        Ashanti.Gold,
        Ashanti.Black,
        Ashanti.KenteRed,
        Ashanti.GoldDeep,
    )
    for (band in 0 until bands) {
        drawRect(
            color = colors[band].copy(alpha = alpha),
            topLeft = Offset(band * bandW, 0f),
            size = Size(bandW, size.height),
        )
        val motif = 18.dp.toPx()
        var y = ((phase * 28f) + band * 14f) % (motif * 2.4f) - motif
        val inset = bandW * 0.22f
        while (y < size.height) {
            drawRect(
                color = Ashanti.GoldBright.copy(alpha = alpha * 0.85f),
                topLeft = Offset(band * bandW + inset, y),
                size = Size(bandW - inset * 2f, motif * 0.18f),
            )
            y += motif * 2.4f
        }
    }
}

fun DrawScope.drawMark() {
    val c = center
    val r = size.minDimension * 0.38f
    val diamond = Path().apply {
        moveTo(c.x, c.y - r)
        lineTo(c.x + r, c.y)
        lineTo(c.x, c.y + r)
        lineTo(c.x - r, c.y)
        close()
    }
    drawPath(diamond, Ashanti.Gold, style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))
    val inner = r * 0.55f
    val innerPath = Path().apply {
        moveTo(c.x, c.y - inner)
        lineTo(c.x + inner, c.y)
        lineTo(c.x, c.y + inner)
        lineTo(c.x - inner, c.y)
        close()
    }
    drawPath(innerPath, Ashanti.GoldBright, style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round))
    drawCircle(Ashanti.Gold, radius = r * 0.16f, style = Stroke(width = 1.2.dp.toPx()))
}

fun DrawScope.drawChevron() {
    val path = Path().apply {
        moveTo(size.width * 0.28f, size.height * 0.62f)
        lineTo(size.width * 0.5f, size.height * 0.34f)
        lineTo(size.width * 0.72f, size.height * 0.62f)
    }
    drawPath(
        path,
        Ashanti.Gold,
        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

fun DrawScope.drawDiscIcon(bitmap: ImageBitmap?) {
    val radius = size.minDimension / 2f
    drawCircle(Color.Black.copy(alpha = 0.55f), radius = radius, center = center + Offset(0f, 3.dp.toPx()))
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFF8E7B0), Color(0xFFC8962E), Color(0xFF5C4312)),
            center = center + Offset(-radius * 0.2f, -radius * 0.35f),
            radius = radius * 1.2f,
        ),
        radius = radius,
    )
    drawCircle(Color(0xFF120E09), radius = radius * 0.78f)
    if (bitmap != null) {
        val clip = Path().apply { addOval(androidx.compose.ui.geometry.Rect(center, radius * 0.70f)) }
        clipPath(clip) { drawRealIcon(bitmap, radius * 0.70f) }
    }
    drawCircle(Color(0xFFF6E3A1), radius = radius * 0.90f, style = Stroke(width = 1.3.dp.toPx()))
    drawCircle(Ashanti.GoldDeep, radius = radius * 0.97f, style = Stroke(width = 2.2.dp.toPx()))
    drawArc(
        color = Color.White.copy(alpha = 0.55f),
        startAngle = 200f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(radius * 0.35f, radius * 0.18f),
        size = Size(radius * 1.2f, radius * 0.9f),
        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
    )
}

fun DrawScope.drawLineIcon(bitmap: ImageBitmap?) {
    val radius = size.minDimension / 2f
    drawCircle(Ashanti.Gold.copy(alpha = 0.85f), radius = radius * 0.96f, style = Stroke(width = 1.2.dp.toPx()))
    if (bitmap != null) {
        drawRealIcon(bitmap, radius * 0.72f)
    }
}

fun DrawScope.drawCoin(bitmap: ImageBitmap?, rim: ImageBitmap? = null) {
    val radius = size.minDimension / 2f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF1C4), Color(0xFFE1C15A), Color(0xFF8A6416), Color(0xFF3E2C0C)),
            center = center + Offset(-radius * 0.28f, -radius * 0.32f),
            radius = radius * 1.2f,
        ),
        radius = radius,
    )
    drawCircle(Color(0xFF5A4312), radius = radius * 0.84f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF0D488), Color(0xFFB5892F)),
            center = center,
            radius = radius * 0.8f,
        ),
        radius = radius * 0.78f,
    )
    drawCircle(Color(0xFF3A2A08), radius = radius * 0.72f, style = Stroke(2.4.dp.toPx()))
    drawCircle(Color(0xFFFFE7A8).copy(alpha = 0.85f), radius = radius * 0.70f, style = Stroke(1.1.dp.toPx()))
    if (bitmap != null) {
        val clip = Path().apply { addOval(androidx.compose.ui.geometry.Rect(center, radius * 0.50f)) }
        clipPath(clip) { drawRealIcon(bitmap, radius * 0.46f, engraved = true) }
    }
    if (rim != null) {
        drawImage(
            rim,
            dstOffset = IntOffset((center.x - radius).roundToInt(), (center.y - radius).roundToInt()),
            dstSize = IntSize((radius * 2f).roundToInt().coerceAtLeast(1), (radius * 2f).roundToInt().coerceAtLeast(1)),
        )
    }
    val ticks = 40
    for (index in 0 until ticks) {
        val angle = index / ticks.toFloat() * 6.2831855f
        val inner = if (index % 5 == 0) radius * 0.86f else radius * 0.91f
        drawLine(
            color = Color(0xFF2C2108).copy(alpha = 0.8f),
            start = center + Offset(cos(angle) * inner, sin(angle) * inner),
            end = center + Offset(cos(angle) * radius * 0.98f, sin(angle) * radius * 0.98f),
            strokeWidth = 1.dp.toPx(),
        )
    }
    drawCircle(Ashanti.GoldBright.copy(alpha = 0.7f), radius = radius * 0.98f, style = Stroke(1.2.dp.toPx()))
    drawArc(
        color = Color.White.copy(alpha = 0.38f),
        startAngle = 200f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(radius * 0.28f, radius * 0.16f),
        size = Size(radius * 1.35f, radius * 1.05f),
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawRealIcon(bitmap: ImageBitmap, radius: Float, engraved: Boolean = false) {
    val side = (radius * 2f).roundToInt().coerceAtLeast(1)
    val filter = if (!engraved) {
        null
    } else {
        ColorFilter.colorMatrix(
            androidx.compose.ui.graphics.ColorMatrix(
                floatArrayOf(
                    0.45f, 0.35f, 0.08f, 0f, 36f,
                    0.32f, 0.32f, 0.06f, 0f, 22f,
                    0.08f, 0.08f, 0.02f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            ),
        )
    }
    drawImage(
        bitmap,
        dstOffset = IntOffset(
            (center.x - radius).roundToInt(),
            (center.y - radius).roundToInt(),
        ),
        dstSize = IntSize(side, side),
        colorFilter = filter,
    )
}

fun DrawScope.drawPetal() {
    val path = Path().apply {
        moveTo(size.width * 0.5f, size.height * 0.96f)
        cubicTo(
            size.width * 0.08f, size.height * 0.72f,
            size.width * 0.02f, size.height * 0.32f,
            size.width * 0.5f, size.height * 0.04f,
        )
        cubicTo(
            size.width * 0.98f, size.height * 0.32f,
            size.width * 0.92f, size.height * 0.72f,
            size.width * 0.5f, size.height * 0.96f,
        )
        close()
    }
    drawPath(
        path,
        brush = Brush.verticalGradient(listOf(Ashanti.GoldBright, Ashanti.Gold, Ashanti.GoldDeep)),
    )
    drawPath(path, Ashanti.GoldBright.copy(alpha = 0.9f), style = Stroke(1.dp.toPx()))
}

fun DrawScope.drawSkyline(phase: Float) {
    val gold = Ashanti.Gold
    val base = size.height * 0.94f
    val heights = floatArrayOf(
        0.22f, 0.40f, 0.26f, 0.58f, 0.34f, 0.78f, 0.46f, 0.30f, 0.64f, 0.36f, 0.52f, 0.24f, 0.44f, 0.28f,
    )
    val gap = size.width / heights.size
    drawLine(gold.copy(alpha = 0.9f), Offset(0f, base), Offset(size.width, base), strokeWidth = 1.3.dp.toPx())
    for (index in heights.indices) {
        val building = size.height * heights[index]
        val left = index * gap + gap * 0.16f
        val width = gap * 0.68f
        val top = base - building
        drawLine(gold, Offset(left, top), Offset(left + width, top), strokeWidth = 1.2.dp.toPx())
        drawLine(gold, Offset(left, top), Offset(left, base), strokeWidth = 1.1.dp.toPx())
        drawLine(gold, Offset(left + width, top), Offset(left + width, base), strokeWidth = 1.1.dp.toPx())
        if (heights[index] > 0.6f) {
            val spireX = left + width / 2f
            drawLine(gold, Offset(spireX, top), Offset(spireX, top - size.height * 0.08f), strokeWidth = 1.1.dp.toPx())
        }
        var y = top + 7.dp.toPx()
        var slot = 0
        while (y < base - 5.dp.toPx()) {
            val win = 1.7.dp.toPx()
            val wx = left + 3.dp.toPx() + (slot % 3) * (width / 3.4f)
            val twinkle = ((sin(phase * 6.2f + index * 0.7f + slot) + 1f) * 0.5f).toFloat()
            if (wx + win < left + width - 2.dp.toPx()) {
                drawRect(
                    gold.copy(alpha = 0.2f + 0.8f * twinkle),
                    topLeft = Offset(wx, y),
                    size = Size(win, win),
                )
            }
            y += 8.dp.toPx()
            slot++
        }
    }
}

fun DrawScope.drawNote() {
    val c = center
    drawCircle(Ashanti.GoldBright, radius = size.minDimension * 0.16f, center = c + Offset(-size.width * 0.08f, size.height * 0.16f))
    drawLine(
        Ashanti.GoldBright,
        c + Offset(size.width * 0.06f, size.height * 0.12f),
        c + Offset(size.width * 0.06f, -size.height * 0.28f),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawLine(
        Ashanti.GoldBright,
        c + Offset(size.width * 0.06f, -size.height * 0.28f),
        c + Offset(size.width * 0.24f, -size.height * 0.16f),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

fun DrawScope.drawSun() {
    drawCircle(Ashanti.Gold, radius = size.minDimension * 0.22f, style = Stroke(1.4.dp.toPx()))
    val r0 = size.minDimension * 0.32f
    val r1 = size.minDimension * 0.44f
    for (index in 0 until 8) {
        val angle = index / 8f * 6.2831855f
        drawLine(
            Ashanti.Gold,
            center + Offset(cos(angle) * r0, sin(angle) * r0),
            center + Offset(cos(angle) * r1, sin(angle) * r1),
            strokeWidth = 1.3.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

fun DrawScope.drawSearchGlyph() {
    val r = size.minDimension * 0.26f
    val c = center + Offset(-size.width * 0.06f, -size.height * 0.04f)
    drawCircle(Ashanti.Gold, radius = r, center = c, style = Stroke(1.5.dp.toPx()))
    drawLine(
        Ashanti.Gold,
        c + Offset(r * 0.7f, r * 0.7f),
        c + Offset(r * 1.55f, r * 1.55f),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

fun DrawScope.drawPlay(playing: Boolean) {
    if (playing) {
        val w = size.width
        val h = size.height
        drawRect(Ashanti.Ink, Offset(w * 0.30f, h * 0.26f), Size(w * 0.12f, h * 0.48f))
        drawRect(Ashanti.Ink, Offset(w * 0.56f, h * 0.26f), Size(w * 0.12f, h * 0.48f))
    } else {
        val path = Path().apply {
            moveTo(size.width * 0.36f, size.height * 0.26f)
            lineTo(size.width * 0.74f, size.height * 0.50f)
            lineTo(size.width * 0.36f, size.height * 0.74f)
            close()
        }
        drawPath(path, Ashanti.Ink)
    }
}

private fun sin(value: Float): Float = kotlin.math.sin(value)
