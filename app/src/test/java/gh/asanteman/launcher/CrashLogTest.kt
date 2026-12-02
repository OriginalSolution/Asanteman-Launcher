package gh.asanteman.launcher

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashLogTest {
    @Test
    fun aCrashReportNamesTheThreadAndTheException() {
        val text = CrashLog.format("main", IllegalStateException("home role"))
        assertTrue(text.contains("thread=main"))
        assertTrue(text.contains("home role"))
        assertTrue(text.contains("IllegalStateException"))
    }

    @Test
    fun theNextLaunchShowsAPendingCrashUntilTheUserContinues() {
        assertTrue(CrashLog.shouldShowOnLaunch(hasPendingCrash = true, continued = false))
        assertFalse(CrashLog.shouldShowOnLaunch(hasPendingCrash = true, continued = true))
        assertFalse(CrashLog.shouldShowOnLaunch(hasPendingCrash = false, continued = false))
    }

    @Test
    fun theHandlerDoesNotExitTheProcessItself() {
        assertFalse(CrashLog.EXITS_PROCESS)
    }
}
