package gh.asanteman.launcher.badge

import org.junit.Assert.assertEquals
import org.junit.Test

class BadgeCountsTest {
    @Test
    fun numberIsHonouredAndSummariesAreSkipped() {
        val counts = BadgeCounts.from(
            listOf(
                BadgeNotice("mail", number = 3, groupSummary = false),
                BadgeNotice("mail", number = 0, groupSummary = true),
                BadgeNotice("chat", number = 0, groupSummary = false),
                BadgeNotice("chat", number = 2, groupSummary = false),
            ),
        )
        assertEquals(3, counts["mail"])
        assertEquals(3, counts["chat"])
    }
}
