package gh.asanteman.launcher

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import gh.asanteman.launcher.ui.HomeRole
import gh.asanteman.launcher.ui.LauncherRoot
import gh.asanteman.launcher.ui.LauncherViewModel
import gh.asanteman.launcher.ui.theme.AsantemanTheme

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()
    private val homeRoleRequest = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        HomeRole.onRoleResult(this, result.resultCode)
        if (homeReady) viewModel.refreshDefault(this)
    }

    private var homeReady = false

    fun requestDefaultHome() {
        HomeRole.request(this, homeRoleRequest)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        val pending = CrashLog.readPending(this)
        val continued = savedInstanceState?.getBoolean(KEY_CONTINUED) == true
        if (CrashLog.shouldShowOnLaunch(pending != null, continued)) {
            splash.setKeepOnScreenCondition { false }
            window.decorView.post { showCrashDialog(pending.orEmpty()) }
            return
        }
        showHome()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_CONTINUED, homeReady)
    }

    override fun onResume() {
        super.onResume()
        if (!homeReady) return
        HomeRole.onHostResume()
        viewModel.refreshDefault(this)
        try {
            (application as AsantemanApp).nowPlaying.refresh()
        } catch (_: RuntimeException) {
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val returningHome = intent.action == Intent.ACTION_MAIN &&
            (intent.hasCategory(Intent.CATEGORY_HOME) || intent.hasCategory(Intent.CATEGORY_LAUNCHER))
        if (returningHome && homeReady) viewModel.onHomePressed()
    }

    private fun showCrashDialog(text: String) {
        val body = TextView(this).apply {
            this.text = text.ifBlank { getString(R.string.last_crash_none) }
            setTextIsSelectable(true)
            setPadding(48, 32, 48, 32)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.last_crash)
            .setView(ScrollView(this).apply { addView(body) })
            .setCancelable(false)
            .setPositiveButton(R.string.continue_home) { _, _ ->
                CrashLog.acknowledge(this)
                showHome()
            }
            .show()
    }

    private fun showHome() {
        if (homeReady) return
        homeReady = true
        try {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            )
            WindowCompat.setDecorFitsSystemWindows(window, false)
            setContent {
                AsantemanTheme {
                    LauncherRoot(viewModel)
                }
            }
            ViewCompat.requestApplyInsets(window.decorView)
        } catch (error: Throwable) {
            homeReady = false
            val report = CrashLog.format("home", error)
            CrashLog.write(this, report)
            showCrashDialog(report)
        }
    }

    private companion object {
        const val KEY_CONTINUED = "crash_continued"
    }
}
