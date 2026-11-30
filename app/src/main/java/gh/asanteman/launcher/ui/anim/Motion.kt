package gh.asanteman.launcher.ui.anim

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import gh.asanteman.launcher.logic.AnimIntensity
import gh.asanteman.launcher.logic.AnimPolicy
import kotlin.math.min

val LocalEffectsReady = staticCompositionLocalOf { false }

@Composable
fun DeferredEffects(content: @Composable () -> Unit) {
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(400)
        ready = true
    }
    CompositionLocalProvider(LocalEffectsReady provides ready, content = content)
}

data class MotionState(
    val policy: AnimPolicy,
    val systemScale: Float,
)

@Composable
fun rememberMotion(intensity: AnimIntensity): MotionState {
    val context = LocalContext.current
    var system by remember { mutableFloatStateOf(readSystemScale(context)) }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                system = readSystemScale(context)
            }
        }
        val names = arrayOf(
            Settings.Global.ANIMATOR_DURATION_SCALE,
            Settings.Global.TRANSITION_ANIMATION_SCALE,
            Settings.Global.WINDOW_ANIMATION_SCALE,
        )
        names.forEach { name ->
            resolver.registerContentObserver(Settings.Global.getUriFor(name), false, observer)
        }
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    val policy = remember(intensity, system) { AnimPolicy.resolve(intensity, system) }
    return MotionState(policy, system)
}

private fun readSystemScale(context: Context): Float {
    val resolver = context.contentResolver
    fun read(name: String): Float = try {
        Settings.Global.getFloat(resolver, name, 1f)
    } catch (_: Exception) {
        1f
    }
    return min(
        read(Settings.Global.ANIMATOR_DURATION_SCALE),
        min(
            read(Settings.Global.TRANSITION_ANIMATION_SCALE),
            read(Settings.Global.WINDOW_ANIMATION_SCALE),
        ),
    )
}
