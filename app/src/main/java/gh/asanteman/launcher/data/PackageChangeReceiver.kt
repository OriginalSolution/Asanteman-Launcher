package gh.asanteman.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import gh.asanteman.launcher.AsantemanApp

class PackageChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val replacing = intent?.getBooleanExtra(Intent.EXTRA_REPLACING, false) == true
        if (intent?.action == Intent.ACTION_PACKAGE_REMOVED && replacing) return
        val app = context.applicationContext as? AsantemanApp ?: return
        intent?.data?.schemeSpecificPart?.let(IconCache::clearPackage)
        app.repository.reload()
    }
}
