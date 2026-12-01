package gh.asanteman.launcher.ui.draw

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import gh.asanteman.launcher.logic.DigitShapes
import gh.asanteman.launcher.logic.Stroke as DigitStroke
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlin.math.abs
import kotlin.math.hypot

fun DrawScope.drawMorphClock(
    fromDigits: String,
    toDigits: String,
    fraction: Float,
    suffix: String,
    millis: Long,
    animateColon: Boolean,
) {
    if (fromDigits.length < 4 || toDigits.length < 4) return
    val colonWidth = size.width * 0.07f
    val digitWidth = (size.width - colonWidth) / 4f
    val height = size.height
    var x = 0f
    for (index in 0 until 4) {
        if (index == 2) {
            drawColon(x, colonWidth, height, millis, animateColon)
            x += colonWidth
        }
        drawDigit(fromDigits[index], toDigits[index], fraction, x, digitWidth, height)
        x += digitWidth
    }
    if (suffix.isNotEmpty()) {
        // The suffix is drawn by the composable as text so it stays crisp.
    }
}

private fun DrawScope.drawDigit(
    from: Char,
    to: Char,
    fraction: Float,
    left: Float,
    width: Float,
    height: Float,
) {
    val start = from.digitToIntOrNull() ?: return
    val end = to.digitToIntOrNull() ?: return
    val a = DigitShapes.of(start)
    val b = DigitShapes.of(end)
    val t = fraction.coerceIn(0f, 1f)
    for (strokeIndex in 0 until DigitShapes.STROKE_COUNT) {
        val fromStroke = a.strokes[strokeIndex]
        val toStroke = b.strokes[strokeIndex]
        val fromSpread = fromStroke.spread()
        val toSpread = toStroke.spread()
        if (fromSpread < 0.02f && toSpread < 0.02f) continue
        val points: List<Offset>
        val alpha: Float
        when {
            fromSpread < 0.02f -> {
                points = place(toStroke, left, width, height)
                alpha = t
            }
            toSpread < 0.02f -> {
                points = place(fromStroke, left, width, height)
                alpha = 1f - t
            }
            else -> {
                points = List(DigitShapes.POINT_COUNT) { index ->
                    val p = fromStroke.points[index]
                    val q = toStroke.points[index]
                    Offset(
                        left + (p.x + (q.x - p.x) * t) * width,
                        (p.y + (q.y - p.y) * t) * height,
                    )
                }
                alpha = 1f
            }
        }
        if (alpha < 0.04f) continue
        drawParallel(points, width, alpha)
    }
}

private fun place(stroke: DigitStroke, left: Float, width: Float, height: Float): List<Offset> =
    stroke.points.map { point -> Offset(left + point.x * width, point.y * height) }

private fun DrawScope.drawParallel(points: List<Offset>, width: Float, alpha: Float) {
    if (points.size < 2) return
    val closed = (points.first() - points.last()).getDistance() < width * 0.42f
    val gap = width * 0.045f
    val layers = listOf(
        -gap to Ashanti.Gold.copy(alpha = 0.55f * alpha),
        0f to Ashanti.GoldBright.copy(alpha = alpha),
        gap to Ashanti.Gold.copy(alpha = 0.8f * alpha),
    )
    for ((amount, color) in layers) {
        drawPath(
            linePath(offsetPolyline(points, amount), closed),
            color,
            style = Stroke(width = width * 0.02f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

private fun offsetPolyline(points: List<Offset>, amount: Float): List<Offset> {
    if (amount == 0f || points.size < 2) return points
    return points.mapIndexed { index, point ->
        val prev = points[(index - 1).coerceAtLeast(0)]
        val next = points[(index + 1).coerceAtMost(points.lastIndex)]
        var tx = next.x - prev.x
        var ty = next.y - prev.y
        val length = hypot(tx.toDouble(), ty.toDouble()).toFloat().coerceAtLeast(0.001f)
        tx /= length
        ty /= length
        Offset(point.x - ty * amount, point.y + tx * amount)
    }
}

private fun linePath(points: List<Offset>, closed: Boolean): Path {
    val path = Path()
    path.moveTo(points.first().x, points.first().y)
    for (index in 1 until points.size) path.lineTo(points[index].x, points[index].y)
    if (closed) path.close()
    return path
}

private fun DrawScope.drawColon(left: Float, width: Float, height: Float, millis: Long, animate: Boolean) {
    val pulse = if (!animate) 1f else {
        val tri = abs((millis % 1000) / 500f - 1f)
        0.35f + 0.65f * (1f - tri)
    }
    val cx = left + width / 2f
    val r = width * 0.16f
    drawCircle(Ashanti.GoldBright.copy(alpha = pulse), r, Offset(cx, height * 0.36f))
    drawCircle(Ashanti.GoldBright.copy(alpha = pulse), r, Offset(cx, height * 0.64f))
}

