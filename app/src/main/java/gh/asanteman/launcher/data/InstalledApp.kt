package gh.asanteman.launcher.data

import gh.asanteman.launcher.logic.AppKey

data class InstalledApp(
    val key: AppKey,
    val label: String,
    val iconStyle: String? = null,
    val work: Boolean = false,
)
