package gh.asanteman.launcher.ui

import android.content.Context

/**
 * Opens the notification shade. EXPAND_STATUS_BAR is declared, but One UI and
 * other builds still reject the call, so a failure just returns false.
 */
object StatusShade {
    @Volatile
    private var expandMethod: java.lang.reflect.Method? = null

    @Volatile
    private var lookedUp = false

    fun expand(context: Context): Boolean {
        val service = context.getSystemService(Context.STATUS_BAR_SERVICE) ?: context.getSystemService("statusbar")
            ?: return false
        return try {
            val method = expandMethod ?: if (lookedUp) {
                return false
            } else {
                val found = service.javaClass.methods.firstOrNull { it.name == "expandNotificationsPanel" && it.parameterCount == 0 }
                lookedUp = true
                expandMethod = found
                found ?: return false
            }
            method.invoke(service)
            true
        } catch (_: Exception) {
            false
        }
    }
}
