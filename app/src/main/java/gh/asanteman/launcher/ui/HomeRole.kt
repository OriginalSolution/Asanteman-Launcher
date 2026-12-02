package gh.asanteman.launcher.ui

import android.app.Activity
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import gh.asanteman.launcher.R

/**
 * Asks Android to make this package the home app.
 *
 * One UI often returns RESULT_CANCELED at once and never shows the role dialog.
 * The fallback opens Home settings, exactly once, in its own task. It does not
 * enable or disable any component, and it does not send a HOME intent, which
 * would leave this activity and return to the current launcher.
 */
object HomeRole {
    const val HOME_CLASS = "gh.asanteman.launcher.MainActivity"

    private var requestInFlight = false

    fun shouldFallBack(resultCode: Int, roleHeld: Boolean): Boolean =
        resultCode != Activity.RESULT_OK || !roleHeld

    fun fallbackTargets(): List<FallbackTarget> = listOf(
        FallbackTarget.Action(Settings.ACTION_HOME_SETTINGS),
        FallbackTarget.Component(
            "com.android.settings",
            "com.android.settings.Settings\$HomeSettingsActivity",
        ),
        FallbackTarget.Action(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
        FallbackTarget.Action(Settings.ACTION_SETTINGS),
    )

    fun firstFallback(canOpen: (FallbackTarget) -> Boolean): FallbackTarget? =
        fallbackTargets().firstOrNull(canOpen)

    fun needsReenable(enabledState: Int): Boolean =
        enabledState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
            enabledState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER

    fun isDefault(context: Context): Boolean = isRoleHeld(context)

    fun isRoleHeld(context: Context): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roles = context.getSystemService(RoleManager::class.java) ?: return false
            roles.isRoleAvailable(RoleManager.ROLE_HOME) && roles.isRoleHeld(RoleManager.ROLE_HOME)
        } else {
            resolvedHomePackage(context) == context.packageName
        }
    } catch (_: RuntimeException) {
        false
    }

    /**
     * Turns the home activity back on if an older build disabled it. A component
     * that is already enabled is left alone, because writing the enabled state
     * can kill the process on One UI.
     */
    fun restoreLaunchable(context: Context) {
        val home = ComponentName(context, HOME_CLASS)
        try {
            val state = context.packageManager.getComponentEnabledSetting(home)
            if (!needsReenable(state)) return
            context.packageManager.setComponentEnabledSetting(
                home,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
        } catch (_: IllegalArgumentException) {
        } catch (_: SecurityException) {
        }
    }

    fun request(activity: Activity, launcher: ActivityResultLauncher<Intent>) {
        if (requestInFlight) return
        requestInFlight = true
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
        try {
            openHomeSettings(activity)
        } finally {
            requestInFlight = false
        }
    }

    fun onRoleResult(activity: Activity, resultCode: Int) {
        try {
            if (shouldFallBack(resultCode, isRoleHeld(activity))) {
                openHomeSettings(activity)
            }
        } finally {
            requestInFlight = false
        }
    }

    fun onHostResume() {
        requestInFlight = false
    }

    fun openHomeSettings(activity: Activity): Boolean {
        if (activity.isFinishing) return false
        val opened = fallbackTargets().any { target ->
            startIfResolves(activity, intentFor(target))
        }
        if (opened) {
            Toast.makeText(activity, R.string.choose_home_app, Toast.LENGTH_LONG).show()
        }
        return opened
    }

    private fun roleRequestIntent(activity: Activity): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val roles = activity.getSystemService(RoleManager::class.java) ?: return null
        if (!roles.isRoleAvailable(RoleManager.ROLE_HOME) || roles.isRoleHeld(RoleManager.ROLE_HOME)) return null
        return try {
            roles.createRequestRoleIntent(RoleManager.ROLE_HOME)
        } catch (_: RuntimeException) {
            null
        }
    }

    private fun intentFor(target: FallbackTarget): Intent = when (target) {
        is FallbackTarget.Action -> Intent(target.action)
        is FallbackTarget.Component -> Intent().setComponent(ComponentName(target.packageName, target.className))
    }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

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

sealed class FallbackTarget {
    data class Action(val action: String) : FallbackTarget()
    data class Component(val packageName: String, val className: String) : FallbackTarget()
}
