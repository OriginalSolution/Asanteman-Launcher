package gh.asanteman.launcher

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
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
        viewModel.refreshDefault(this)
    }

    fun requestDefaultHome() {
        HomeRole.request(this, homeRoleRequest)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        HomeRole.restoreLaunchable(this)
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
    }

    override fun onResume() {
        super.onResume()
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
        if (returningHome) viewModel.onHomePressed()
    }
}
