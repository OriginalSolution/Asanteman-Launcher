package gh.asanteman.launcher.ui

import android.app.Activity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRoleTest {
    @Test
    fun aDeniedOrUnheldRoleRequestFallsBack() {
        assertTrue(HomeRole.shouldFallBack(Activity.RESULT_CANCELED, roleHeld = false))
        assertTrue(HomeRole.shouldFallBack(Activity.RESULT_OK, roleHeld = false))
        assertFalse(HomeRole.shouldFallBack(Activity.RESULT_OK, roleHeld = true))
    }
}
