package gh.asanteman.launcher.logic

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class WallpaperEntry(
    val id: String,
    val name: String,
    val phone: String,
    val fold: String,
    val thumb: String,
)

object WallpaperCatalog {
    const val FOLD_SMALLEST_WIDTH_DP = 600

    fun parse(json: String): List<WallpaperEntry> {
        val objects = Regex("\\{[^{}]*}").findAll(json)
        return objects.map { match ->
            fun field(name: String): String {
                val found = Regex(""""$name"\s*:\s*"([^"]+)"""").find(match.value)
                return found?.groupValues?.get(1) ?: error("Missing $name")
            }
            WallpaperEntry(
                id = field("id"),
                name = field("name"),
                phone = field("phone"),
                fold = field("fold"),
                thumb = field("thumb"),
            )
        }.toList()
    }

    fun smallestWidthDp(widthPx: Int, heightPx: Int, densityDpi: Int): Int {
        if (widthPx <= 0 || heightPx <= 0 || densityDpi <= 0) return 0
        return (min(widthPx, heightPx) * 160f / densityDpi).roundToInt()
    }

    fun assetFor(entry: WallpaperEntry, smallestWidthDp: Int): String =
        if (smallestWidthDp >= FOLD_SMALLEST_WIDTH_DP) entry.fold else entry.phone

    /** Power-of-two downsample so a thumbnail is never decoded larger than [target] px. */
    fun sampleSize(width: Int, height: Int, target: Int): Int {
        if (width <= 0 || height <= 0 || target <= 0) return 1
        var sample = 1
        val largest = max(width, height)
        while (largest / (sample * 2) >= target && sample < 32) sample *= 2
        return sample
    }

    fun circularDelta(index: Int, focus: Float, count: Int): Float {
        if (count <= 0) return 0f
        var delta = index - focus
        delta %= count
        if (delta > count / 2f) delta -= count
        if (delta < -count / 2f) delta += count
        return delta
    }
}
