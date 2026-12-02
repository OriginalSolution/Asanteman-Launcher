package gh.asanteman.launcher.ui

import android.app.Activity
import android.content.pm.PackageManager
import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRoleTest {
    @Test
    fun aDeniedOrUnheldRoleRequestFallsBack() {
        assertTrue(HomeRole.shouldFallBack(Activity.RESULT_CANCELED, roleHeld = false))
        assertTrue(HomeRole.shouldFallBack(Activity.RESULT_OK, roleHeld = false))
        assertFalse(HomeRole.shouldFallBack(Activity.RESULT_OK, roleHeld = true))
    }

    @Test
    fun fallbackOpensHomeSettingsAndNeverTheAliasOrAHomeIntent() {
        val targets = HomeRole.fallbackTargets()
        assertEquals(FallbackTarget.Action(Settings.ACTION_HOME_SETTINGS), targets.first())
        assertEquals(4, targets.size)
        val settings = targets.filterIsInstance<FallbackTarget.Component>().single()
        assertEquals("com.android.settings.Settings\$HomeSettingsActivity", settings.className)
        assertFalse(settings.className.contains('\\'))
        assertTrue(targets.none { it is FallbackTarget.Component && it.className.contains("HomeAlias") })
        assertTrue(targets.none { it is FallbackTarget.Action && it.action == android.content.Intent.ACTION_MAIN })
        val chosen = HomeRole.firstFallback { target ->
            target is FallbackTarget.Action && target.action == Settings.ACTION_HOME_SETTINGS
        }
        assertEquals(targets.first(), chosen)
        assertNull(HomeRole.firstFallback { false })
    }

    @Test
    fun onlyADisabledHomeActivityIsTurnedBackOn() {
        assertFalse(HomeRole.needsReenable(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT))
        assertFalse(HomeRole.needsReenable(PackageManager.COMPONENT_ENABLED_STATE_ENABLED))
        assertTrue(HomeRole.needsReenable(PackageManager.COMPONENT_ENABLED_STATE_DISABLED))
        assertTrue(HomeRole.needsReenable(PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER))
    }
}
