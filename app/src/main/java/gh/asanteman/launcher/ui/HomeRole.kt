package gh.asanteman.launcher.ui

import android.app.Activity
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import gh.asanteman.launcher.R

/**
 * Asks Android to make this package the home app.
 *
 * The role dialog is started for a result. One UI drops that dialog after it
 * has been dismissed twice, and some devices never show it, so a cancelled or
 * still-unheld result walks a settings fallback chain. The last resort enables
 * a disabled home alias so the system shows the home-app picker.
 */
object HomeRole {
    const val ALIAS_CLASS = "gh.asanteman.launcher.HomeAlias"
    private var aliasArmedAt = 0L

    fun shouldFallBack(resultCode: Int, roleHeld: Boolean): Boolean =
        resultCode != Activity.RESULT_OK || !roleHeld

    fun isDefault(context: Context): Boolean = isRoleHeld(context)

    fun isRoleHeld(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roles = context.getSystemService(RoleManager::class.java) ?: return false
            return roles.isRoleAvailable(RoleManager.ROLE_HOME) && roles.isRoleHeld(RoleManager.ROLE_HOME)
        }
        return resolvedHomePackage(context) == context.packageName
    }

    fun request(activity: Activity, launcher: ActivityResultLauncher<Intent>) {
        val intent = roleRequestIntent(activity)
        if (intent != null && resolves(activity, intent)) {
            try {
                launcher.launch(intent)
                return
            } catch (_: ActivityNotFoundException) {
            } catch (_: IllegalArgumentException) {
            } catch (_: SecurityException) {
            }
        }
        fallBack(activity)
    }

    fun onRoleResult(activity: Activity, resultCode: Int) {
        if (!shouldFallBack(resultCode, isRoleHeld(activity))) return
        fallBack(activity)
    }

    fun disarmChooser(context: Context, force: Boolean = false) {
        if (!force && SystemClock.elapsedRealtime() - aliasArmedAt < 2_500L) return
        try {
            context.packageManager.setComponentEnabledSetting(
                ComponentName(context, ALIAS_CLASS),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        } catch (_: IllegalArgumentException) {
        } catch (_: SecurityException) {
        }
    }

    private fun roleRequestIntent(activity: Activity): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val roles = activity.getSystemService(RoleManager::class.java) ?: return null
        if (!roles.isRoleAvailable(RoleManager.ROLE_HOME) || roles.isRoleHeld(RoleManager.ROLE_HOME)) return null
        return try {
            roles.createRequestRoleIntent(RoleManager.ROLE_HOME)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun fallBack(activity: Activity) {
        val opened = listOf(
            { Intent(Settings.ACTION_HOME_SETTINGS) },
            {
                Intent().setComponent(
                    ComponentName(
                        "com.android.settings",
                        "com.android.settings.Settings\$HomeSettingsActivity",
                    ),
                )
            },
            { Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS) },
            { homeChooserIntent(activity) },
            { Intent(Settings.ACTION_SETTINGS) },
        ).any { factory ->
            val intent = factory() ?: return@any false
            startIfResolves(activity, intent)
        }
        if (opened) {
            Toast.makeText(activity, R.string.choose_home_app, Toast.LENGTH_LONG).show()
        }
    }

    private fun homeChooserIntent(activity: Activity): Intent? {
        val alias = ComponentName(activity, ALIAS_CLASS)
        return try {
            activity.packageManager.setComponentEnabledSetting(
                alias,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            aliasArmedAt = SystemClock.elapsedRealtime()
            val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            if (!resolves(activity, home)) {
                disarmChooser(activity)
                null
            } else {
                home
            }
        } catch (_: IllegalArgumentException) {
            disarmChooser(activity)
            null
        } catch (_: SecurityException) {
            disarmChooser(activity)
            null
        }
    }

    private fun startIfResolves(activity: Activity, intent: Intent): Boolean {
        if (!resolves(activity, intent)) return false
        return try {
            activity.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun resolves(context: Context, intent: Intent): Boolean =
        try {
            intent.resolveActivity(context.packageManager) != null
        } catch (_: RuntimeException) {
            false
        }

    private fun resolvedHomePackage(context: Context): String? {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val flags = PackageManager.MATCH_DEFAULT_ONLY
        val resolved = if (Build.VERSION.SDK_INT >= 33) {
            context.packageManager.resolveActivity(home, PackageManager.ResolveInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(home, flags)
        }
        return resolved?.activityInfo?.packageName
    }
}
