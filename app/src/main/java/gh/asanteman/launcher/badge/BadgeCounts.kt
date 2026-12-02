package gh.asanteman.launcher.badge

/**
 * One posted notification. Group summaries are not badges. A missing or zero
 * [number] still counts as one, matching the shade when the app did not set a count.
 */
data class BadgeNotice(
    val packageName: String,
    val number: Int,
    val groupSummary: Boolean,
)

object BadgeCounts {
    fun from(notices: List<BadgeNotice>): Map<String, Int> {
        val totals = HashMap<String, Int>()
        for (notice in notices) {
            if (notice.groupSummary || notice.packageName.isBlank()) continue
            val amount = if (notice.number > 0) notice.number else 1
            totals[notice.packageName] = (totals[notice.packageName] ?: 0) + amount
        }
        return totals.filterValues { it > 0 }
    }
}
