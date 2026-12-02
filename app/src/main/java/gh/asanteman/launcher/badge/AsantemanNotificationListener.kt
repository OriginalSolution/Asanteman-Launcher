package gh.asanteman.launcher.badge

import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import gh.asanteman.launcher.AsantemanApp

/**
 * Optional. Supplies badge counts and, when the user has allowed it, the
 * active media session for the Floating Glass music card. Notification text
 * and pictures are never shown.
 */
class AsantemanNotificationListener : NotificationListenerService() {
    private var lastMediaRefresh = 0L

    override fun onListenerConnected() = publish(forceMedia = true)

    override fun onNotificationPosted(sbn: StatusBarNotification?) = publish(forceMedia = false)

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = publish(forceMedia = false)

    private fun publish(forceMedia: Boolean) {
        val app = applicationContext as? AsantemanApp ?: return
        val counts = try {
            val notices = activeNotifications.orEmpty()
                .filter { it.packageName != packageName }
                .map { posted ->
                    BadgeNotice(
                        packageName = posted.packageName,
                        number = posted.notification.number,
                        groupSummary = (posted.notification.flags and android.app.Notification.FLAG_GROUP_SUMMARY) != 0,
                    )
                }
            BadgeCounts.from(notices)
        } catch (_: Exception) {
            emptyMap()
        }
        app.badges.set(counts)
        val now = SystemClock.elapsedRealtime()
        if (forceMedia || now - lastMediaRefresh > 750L) {
            lastMediaRefresh = now
            app.nowPlaying.refresh()
        }
    }
}
