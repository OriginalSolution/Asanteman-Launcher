package gh.asanteman.launcher

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Icon entry point. It carries none of the home-activity task flags, so a tap
 * in Finder still opens Asanteman when it is not the default home app. It also
 * turns [MainActivity] back on if an older build left that component disabled.
 */
class OpenActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            gh.asanteman.launcher.ui.HomeRole.restoreLaunchable(this)
            startActivity(
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            finish()
        } catch (error: RuntimeException) {
            CrashLog.write(this, CrashLog.format("open", error))
            val text = android.widget.TextView(this)
            text.text = CrashLog.read(this) ?: error.message
            text.setPadding(48, 48, 48, 48)
            setContentView(text)
        }
    }
}
