package gh.asanteman.launcher.ui

import android.content.Context

/**
 * Opens the notification shade. EXPAND_STATUS_BAR is declared, but One UI and
 * other builds still reject the call, so a failure just returns false.
 */
object StatusShade {
    fun expand(context: Context): Boolean {
        val service = context.getSystemService(Context.STATUS_BAR_SERVICE) ?: context.getSystemService("statusbar")
            ?: return false
        return try {
            val method = service.javaClass.getMethod("expandNotificationsPanel")
            method.invoke(service)
            true
        } catch (_: Exception) {
            false
        }
    }
}
