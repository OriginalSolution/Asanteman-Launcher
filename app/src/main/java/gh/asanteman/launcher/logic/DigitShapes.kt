package gh.asanteman.launcher.logic

/**
 * Each numeral is two strokes of eight points in a unit square, so a minute
 * change can lerp every point into the next glyph. A stroke whose points sit
 * on top of each other is skipped by the renderer.
 */
data class Pt(val x: Float, val y: Float)

data class Stroke(val points: List<Pt>) {
    init {
        require(points.size == 8)
    }

    fun spread(): Float {
        var minX = 1f
        var maxX = 0f
        var minY = 1f
        var maxY = 0f
        for (point in points) {
            if (point.x < minX) minX = point.x
            if (point.x > maxX) maxX = point.x
            if (point.y < minY) minY = point.y
            if (point.y > maxY) maxY = point.y
        }
        return (maxX - minX) + (maxY - minY)
    }
}

data class DigitShape(val strokes: List<Stroke>) {
    init {
        require(strokes.size == 2)
    }
}

object DigitShapes {
    fun of(digit: Int): DigitShape = SHAPES[digit.mod(10)]

    fun morph(from: DigitShape, to: DigitShape, t: Float): DigitShape {
        if (t <= 0f) return from
        if (t >= 1f) return to
        val clamped = t.coerceIn(0f, 1f)
        val strokes = List(STROKE_COUNT) { stroke ->
            Stroke(
                List(POINT_COUNT) { index ->
                    val a = from.strokes[stroke].points[index]
                    val b = to.strokes[stroke].points[index]
                    Pt(
                        x = a.x + (b.x - a.x) * clamped,
                        y = a.y + (b.y - a.y) * clamped,
                    )
                },
            )
        }
        return DigitShape(strokes)
    }

    const val POINT_COUNT = 8
    const val STROKE_COUNT = 2

    private fun stroke(vararg xy: Float): Stroke {
        require(xy.size == POINT_COUNT * 2)
        return Stroke(List(POINT_COUNT) { index -> Pt(xy[index * 2], xy[index * 2 + 1]) })
    }

    private fun dot(x: Float, y: Float): Stroke = stroke(
        x, y, x, y, x, y, x, y, x, y, x, y, x, y, x, y,
    )

    private val SHAPES: List<DigitShape> = listOf(
        // 0 upright oval
        DigitShape(
            listOf(
                stroke(0.50f, 0.08f, 0.78f, 0.16f, 0.90f, 0.40f, 0.90f, 0.64f, 0.70f, 0.90f, 0.50f, 0.96f, 0.22f, 0.84f, 0.12f, 0.50f),
                dot(0.50f, 0.50f),
            ),
        ),
        // 1
        DigitShape(
            listOf(
                stroke(0.36f, 0.26f, 0.50f, 0.10f, 0.60f, 0.18f, 0.60f, 0.36f, 0.60f, 0.54f, 0.60f, 0.72f, 0.60f, 0.86f, 0.60f, 0.94f),
                stroke(0.34f, 0.94f, 0.42f, 0.94f, 0.50f, 0.94f, 0.58f, 0.94f, 0.66f, 0.94f, 0.74f, 0.94f, 0.82f, 0.94f, 0.88f, 0.94f),
            ),
        ),
        // 2
        DigitShape(
            listOf(
                stroke(0.18f, 0.30f, 0.28f, 0.12f, 0.52f, 0.06f, 0.78f, 0.16f, 0.84f, 0.36f, 0.60f, 0.56f, 0.34f, 0.74f, 0.18f, 0.90f),
                stroke(0.16f, 0.94f, 0.28f, 0.94f, 0.40f, 0.94f, 0.52f, 0.94f, 0.64f, 0.94f, 0.76f, 0.94f, 0.86f, 0.94f, 0.92f, 0.94f),
            ),
        ),
        // 3
        DigitShape(
            listOf(
                stroke(0.22f, 0.18f, 0.40f, 0.06f, 0.64f, 0.06f, 0.86f, 0.18f, 0.82f, 0.34f, 0.60f, 0.44f, 0.46f, 0.48f, 0.40f, 0.48f),
                stroke(0.42f, 0.52f, 0.62f, 0.52f, 0.84f, 0.60f, 0.88f, 0.76f, 0.70f, 0.94f, 0.46f, 0.96f, 0.24f, 0.84f, 0.30f, 0.68f),
            ),
        ),
        // 4
        DigitShape(
            listOf(
                stroke(0.74f, 0.94f, 0.74f, 0.76f, 0.74f, 0.58f, 0.74f, 0.40f, 0.70f, 0.22f, 0.52f, 0.40f, 0.32f, 0.58f, 0.14f, 0.72f),
                stroke(0.12f, 0.72f, 0.24f, 0.72f, 0.38f, 0.72f, 0.50f, 0.72f, 0.62f, 0.72f, 0.76f, 0.72f, 0.86f, 0.72f, 0.92f, 0.72f),
            ),
        ),
        // 5
        DigitShape(
            listOf(
                stroke(0.82f, 0.10f, 0.64f, 0.08f, 0.44f, 0.10f, 0.26f, 0.18f, 0.22f, 0.36f, 0.40f, 0.48f, 0.62f, 0.50f, 0.74f, 0.56f),
                stroke(0.78f, 0.64f, 0.86f, 0.78f, 0.70f, 0.94f, 0.48f, 0.96f, 0.28f, 0.86f, 0.20f, 0.70f, 0.36f, 0.56f, 0.54f, 0.52f),
            ),
        ),
        // 6
        DigitShape(
            listOf(
                stroke(0.76f, 0.20f, 0.56f, 0.06f, 0.34f, 0.12f, 0.16f, 0.34f, 0.14f, 0.58f, 0.24f, 0.80f, 0.46f, 0.94f, 0.66f, 0.88f),
                stroke(0.72f, 0.74f, 0.56f, 0.62f, 0.38f, 0.60f, 0.24f, 0.70f, 0.22f, 0.82f, 0.38f, 0.94f, 0.58f, 0.92f, 0.72f, 0.78f),
            ),
        ),
        // 7
        DigitShape(
            listOf(
                stroke(0.12f, 0.10f, 0.26f, 0.08f, 0.42f, 0.08f, 0.58f, 0.08f, 0.74f, 0.10f, 0.88f, 0.16f, 0.66f, 0.52f, 0.42f, 0.94f),
                stroke(0.28f, 0.38f, 0.36f, 0.38f, 0.44f, 0.38f, 0.52f, 0.38f, 0.60f, 0.38f, 0.66f, 0.38f, 0.70f, 0.38f, 0.74f, 0.38f),
            ),
        ),
        // 8
        DigitShape(
            listOf(
                stroke(0.50f, 0.06f, 0.76f, 0.14f, 0.80f, 0.30f, 0.62f, 0.44f, 0.38f, 0.44f, 0.20f, 0.30f, 0.24f, 0.14f, 0.50f, 0.08f),
                stroke(0.50f, 0.50f, 0.78f, 0.58f, 0.84f, 0.76f, 0.66f, 0.94f, 0.34f, 0.94f, 0.16f, 0.76f, 0.22f, 0.58f, 0.50f, 0.52f),
            ),
        ),
        // 9
        DigitShape(
            listOf(
                stroke(0.34f, 0.22f, 0.52f, 0.08f, 0.74f, 0.14f, 0.84f, 0.32f, 0.70f, 0.48f, 0.48f, 0.50f, 0.30f, 0.38f, 0.32f, 0.22f),
                stroke(0.72f, 0.36f, 0.86f, 0.50f, 0.82f, 0.70f, 0.62f, 0.88f, 0.40f, 0.96f, 0.22f, 0.82f, 0.30f, 0.62f, 0.48f, 0.52f),
            ),
        ),
    )
}
