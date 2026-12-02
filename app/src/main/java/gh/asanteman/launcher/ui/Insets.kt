package gh.asanteman.launcher.ui

import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView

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
        .union(WindowInsets.systemGestures)
        .union(WindowInsets.displayCutout)
    val top = bars.getTop(density).takeIf { it > 0 } ?: statusBarFallbackPx(context)
    val bottom = bars.getBottom(density).takeIf { it > 0 } ?: navigationBarFallbackPx(context)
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

/**
 * Leaves the left and right system-gesture strips for Back, and claims the
 * rest of this layout so a horizontal pager is not fighting that gesture.
 */
private var lastGestureExclusion: android.graphics.Rect? = null

@Composable
fun Modifier.leaveEdgeForBackGesture(): Modifier {
    val view = LocalView.current
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val left = WindowInsets.systemGestures.getLeft(density, direction)
    val right = WindowInsets.systemGestures.getRight(density, direction)
    return onGloballyPositioned { coords ->
        if (Build.VERSION.SDK_INT < 29) return@onGloballyPositioned
        val origin = coords.positionInWindow()
        val width = coords.size.width
        val height = coords.size.height
        val rect = android.graphics.Rect(
            (origin.x + left).toInt(),
            origin.y.toInt(),
            (origin.x + width - right).toInt(),
            (origin.y + height).toInt(),
        )
        if (rect.width() <= 0 || rect.height() <= 0 || rect == lastGestureExclusion) return@onGloballyPositioned
        lastGestureExclusion = android.graphics.Rect(rect)
        view.rootView.systemGestureExclusionRects = listOf(rect)
    }
}

private fun navigationBarFallbackPx(context: Context): Int {
    val id = context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
    return if (id > 0) context.resources.getDimensionPixelSize(id) else (48 * context.resources.displayMetrics.density).toInt()
}
