package gh.asanteman.launcher.ui.draw

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import gh.asanteman.launcher.logic.DigitShapes
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlin.math.abs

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
        val points = ArrayList<Offset>(DigitShapes.POINT_COUNT)
        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        for (point in 0 until DigitShapes.POINT_COUNT) {
            val p = a.strokes[strokeIndex].points[point]
            val q = b.strokes[strokeIndex].points[point]
            val px = left + (p.x + (q.x - p.x) * t) * width
            val py = (p.y + (q.y - p.y) * t) * height
            if (px < minX) minX = px
            if (px > maxX) maxX = px
            if (py < minY) minY = py
            if (py > maxY) maxY = py
            points.add(Offset(px, py))
        }
        if ((maxX - minX) + (maxY - minY) < width * 0.12f) continue
        val path = smooth(points)
        val inner = smooth(insetPoints(points, 0.84f))
        drawPath(
            path,
            Ashanti.Gold.copy(alpha = 0.28f),
            style = Stroke(width = width * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
            path,
            Ashanti.GoldBright,
            style = Stroke(width = width * 0.018f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
            inner,
            Ashanti.Gold,
            style = Stroke(width = width * 0.014f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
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

private fun insetPoints(points: List<Offset>, scale: Float): List<Offset> {
    var cx = 0f
    var cy = 0f
    for (point in points) {
        cx += point.x
        cy += point.y
    }
    cx /= points.size
    cy /= points.size
    return points.map { point ->
        Offset(cx + (point.x - cx) * scale, cy + (point.y - cy) * scale)
    }
}

private fun smooth(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x, points.first().y)
    for (index in 0 until points.lastIndex) {
        val p0 = points.getOrElse(index - 1) { points[index] }
        val p1 = points[index]
        val p2 = points[index + 1]
        val p3 = points.getOrElse(index + 2) { p2 }
        path.cubicTo(
            p1.x + (p2.x - p0.x) / 6f,
            p1.y + (p2.y - p0.y) / 6f,
            p2.x - (p3.x - p1.x) / 6f,
            p2.y - (p3.y - p1.y) / 6f,
            p2.x,
            p2.y,
        )
    }
    return path
}
