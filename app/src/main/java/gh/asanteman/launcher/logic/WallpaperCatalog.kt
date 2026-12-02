package gh.asanteman.launcher.logic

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

    fun assetFor(entry: WallpaperEntry, smallestWidthDp: Int): String =
        if (smallestWidthDp >= FOLD_SMALLEST_WIDTH_DP) entry.fold else entry.phone

    fun circularDelta(index: Int, focus: Float, count: Int): Float {
        if (count <= 0) return 0f
        var delta = index - focus
        delta %= count
        if (delta > count / 2f) delta -= count
        if (delta < -count / 2f) delta += count
        return delta
    }
}
