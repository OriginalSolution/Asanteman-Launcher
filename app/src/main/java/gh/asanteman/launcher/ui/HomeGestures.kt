package gh.asanteman.launcher.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import gh.asanteman.launcher.logic.HomeSwipe
import gh.asanteman.launcher.logic.HomeSwipeGesture

fun Modifier.homeFieldGestures(
    onOpenDrawer: () -> Unit,
    onExpandShade: () -> Unit,
): Modifier = pointerInput(onOpenDrawer, onExpandShade) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val slop = viewConfiguration.touchSlop
        val started = System.currentTimeMillis()
        while (true) {
            if (System.currentTimeMillis() - started > viewConfiguration.longPressTimeoutMillis) {
                return@awaitEachGesture
            }
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
            if (!change.pressed) return@awaitEachGesture
            val delta = change.position - down.position
            when (HomeSwipeGesture.classify(delta.x, delta.y, slop)) {
                HomeSwipe.Drawer -> {
                    change.consume()
                    onOpenDrawer()
                    return@awaitEachGesture
                }
                HomeSwipe.Shade -> {
                    change.consume()
                    onExpandShade()
                    return@awaitEachGesture
                }
                HomeSwipe.None -> Unit
            }
        }
    }
}
