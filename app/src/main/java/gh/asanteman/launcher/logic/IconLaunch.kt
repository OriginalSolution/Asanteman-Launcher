package gh.asanteman.launcher.logic

/**
 * The icon and Finder must start the home activity itself and leave that task
 * in front. Forwarding into a new task and then closing the caller brings
 * Samsung Finder back on top, which looks like the app vanishing.
 */
object IconLaunch {
    const val FORWARD_IN_NEW_TASK = false
    const val FINISH_AFTER_FORWARD = false

    fun staysInForeground(): Boolean = !FORWARD_IN_NEW_TASK && !FINISH_AFTER_FORWARD
}
