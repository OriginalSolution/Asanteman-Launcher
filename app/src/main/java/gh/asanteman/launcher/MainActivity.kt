package gh.asanteman.launcher

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import gh.asanteman.launcher.ui.LauncherRoot
import gh.asanteman.launcher.ui.LauncherViewModel
import gh.asanteman.launcher.ui.theme.AsantemanTheme

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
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
        viewModel.refreshDefault(this)
        (application as AsantemanApp).nowPlaying.refresh()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val returningHome = intent.action == Intent.ACTION_MAIN &&
            (intent.hasCategory(Intent.CATEGORY_HOME) || intent.hasCategory(Intent.CATEGORY_LAUNCHER))
        if (returningHome) viewModel.onHomePressed()
    }
}
