package gh.asanteman.launcher.ui

import android.content.Context
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection

/**
 * Status bar, navigation bar, and cutout, with a resource fallback when the
 * window has not dispatched insets yet (common on the first frame of a launcher).
 */
@Composable
fun Modifier.topBarPadding(): Modifier {
    val density = LocalDensity.current
    val context = LocalContext.current
    val bars = WindowInsets.statusBars.union(WindowInsets.displayCutout)
    val top = bars.getTop(density).takeIf { it > 0 } ?: statusBarFallbackPx(context)
    return padding(top = with(density) { top.toDp() })
}

@Composable
fun Modifier.systemBarPadding(): Modifier {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val context = LocalContext.current
    val bars = WindowInsets.statusBars
        .union(WindowInsets.navigationBars)
        .union(WindowInsets.tappableElement)
        .union(WindowInsets.displayCutout)
    val top = bars.getTop(density).takeIf { it > 0 } ?: statusBarFallbackPx(context)
    val reportedBottom = bars.getBottom(density)
    val taskbarFloor = if (context.resources.configuration.smallestScreenWidthDp >= 600) {
        (56 * context.resources.displayMetrics.density).toInt()
    } else {
        0
    }
    val bottom = maxOf(reportedBottom, navigationBarFallbackPx(context), taskbarFloor) +
        (8 * context.resources.displayMetrics.density).toInt()
    val start = bars.getLeft(density, layoutDirection)
    val end = bars.getRight(density, layoutDirection)
    return padding(
        start = with(density) { start.toDp() },
        top = with(density) { top.toDp() },
        end = with(density) { end.toDp() },
        bottom = with(density) { bottom.toDp() },
    )
}

private fun statusBarFallbackPx(context: Context): Int {
    val id = context.resources.getIdentifier("status_bar_height", "dimen", "android")
    return if (id > 0) context.resources.getDimensionPixelSize(id) else (24 * context.resources.displayMetrics.density).toInt()
}

private fun navigationBarFallbackPx(context: Context): Int {
    val id = context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
    return if (id > 0) context.resources.getDimensionPixelSize(id) else (48 * context.resources.displayMetrics.density).toInt()
}
