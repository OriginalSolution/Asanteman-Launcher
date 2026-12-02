package gh.asanteman.launcher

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
}
