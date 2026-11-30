package gh.asanteman.launcher.logic

import kotlin.math.roundToInt

/**
 * Responsive grid. Columns follow the shortest side's width in dp so a fold
 * cover, a 360dp phone, the Z Fold inner screen, and a tablet each get a
 * different density. Royal Gold prefers a 4 by 5 field on phones.
 */
object GridLayout {
    fun pxToDp(px: Int, dpi: Int): Int {
        require(dpi > 0)
        return (px * 160f / dpi).roundToInt()
    }

    fun columns(widthDp: Int, density: GridDensity, theme: ThemeId): Int {
        if (widthDp <= 0) return 4
        val base = when {
            widthDp < 340 -> 3
            widthDp < 420 -> 4
            widthDp < 600 -> 4
            widthDp < 720 -> 5
            widthDp < 900 -> 6
            else -> 8
        }
        var columns = when (density) {
            GridDensity.COMPACT -> base + 1
            GridDensity.REGULAR -> base
            GridDensity.LARGE -> base - 1
        }
        if (theme == ThemeId.ROYAL && density == GridDensity.REGULAR) {
            columns = when {
                widthDp < 600 -> 4
                widthDp < 900 -> 5
                else -> columns
            }
        }
        if (theme == ThemeId.CYLINDER && density != GridDensity.COMPACT && widthDp < 520) {
            columns = 3
        }
        val maxByCell = (widthDp / MIN_CELL_DP).coerceAtLeast(3)
        return columns.coerceIn(3, minOf(maxByCell, 8))
    }

    fun rows(widthDp: Int, heightDp: Int, density: GridDensity, theme: ThemeId): Int {
        if (heightDp <= 0) return 5
        val landscape = widthDp > heightDp
        var rows = when {
            landscape && heightDp < 520 -> 3
            heightDp < 700 -> 4
            heightDp < 900 -> 5
            else -> 6
        }
        rows = when (density) {
            GridDensity.COMPACT -> rows + 1
            GridDensity.REGULAR -> rows
            GridDensity.LARGE -> rows - 1
        }
        if (theme == ThemeId.ROYAL && density == GridDensity.REGULAR && !landscape) {
            rows = if (widthDp < 600) rows.coerceAtMost(4) else rows.coerceAtMost(5)
        }
        return rows.coerceIn(3, 7)
    }

    fun pageCount(itemCount: Int, columns: Int, rows: Int): Int {
        val perPage = (columns.coerceAtLeast(1) * rows.coerceAtLeast(1))
        if (itemCount <= 0) return 1
        return (itemCount + perPage - 1) / perPage
    }

    fun iconSizeDp(size: IconSize): Int = when (size) {
        IconSize.SMALL -> 46
        IconSize.MEDIUM -> 56
        IconSize.LARGE -> 68
    }

    private const val MIN_CELL_DP = 64
}
