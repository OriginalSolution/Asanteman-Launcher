package gh.asanteman.launcher.badge

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import gh.asanteman.launcher.AsantemanApp

/**
 * Optional. Supplies badge counts and, when the user has allowed it, the
 * active media session for the Floating Glass music card. Notification text
 * and pictures are never shown.
 */
class AsantemanNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() = publish()

    override fun onNotificationPosted(sbn: StatusBarNotification?) = publish()

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = publish()

    private fun publish() {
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
        app.nowPlaying.refresh()
    }
}
