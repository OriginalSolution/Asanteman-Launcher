package gh.asanteman.launcher

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import gh.asanteman.launcher.logic.IconLaunch
import gh.asanteman.launcher.ui.HomeRole

/**
 * Kept so a Finder shortcut that still names this class can open the home
 * screen. The icon itself is [MainActivity]. This activity stays alive behind
 * that screen. Closing it would uncover Finder.
 */
class OpenActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        check(IconLaunch.staysInForeground())
        HomeRole.restoreLaunchable(this)
        startActivity(Intent(this, MainActivity::class.java))
    }
}
