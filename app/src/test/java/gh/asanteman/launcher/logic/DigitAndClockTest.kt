package gh.asanteman.launcher.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DigitAndClockTest {
    @Test
    fun morphEndpointsMatchTheSourceDigits() {
        val from = DigitShapes.of(2)
        val to = DigitShapes.of(8)
        assertEquals(from, DigitShapes.morph(from, to, 0f))
        assertEquals(to, DigitShapes.morph(from, to, 1f))
        val mid = DigitShapes.morph(from, to, 0.5f)
        val expected = (from.strokes[0].points[3].x + to.strokes[0].points[3].x) / 2f
        assertEquals(expected, mid.strokes[0].points[3].x, 0.0001f)
    }

    @Test
    fun everyDigitHasTwoStrokesAndTheOvalIsVisible() {
        for (digit in 0..9) {
            val shape = DigitShapes.of(digit)
            assertEquals(DigitShapes.STROKE_COUNT, shape.strokes.size)
            assertTrue(shape.strokes[0].spread() > 0.4f)
        }
        assertTrue(DigitShapes.of(0).strokes[1].spread() < 0.001f)
    }

    @Test
    fun clockReadingFollows24And12Hour() {
        assertEquals(ClockReading("0005", ""), clockReading(0, 5, is24Hour = true))
        assertEquals(ClockReading("1305", ""), clockReading(13, 5, is24Hour = true))
        assertEquals(ClockReading("0105", "PM"), clockReading(13, 5, is24Hour = false))
        assertEquals(ClockReading("1200", "AM"), clockReading(0, 0, is24Hour = false))
        assertEquals(ClockReading("1200", "PM"), clockReading(12, 0, is24Hour = false))
    }
}
