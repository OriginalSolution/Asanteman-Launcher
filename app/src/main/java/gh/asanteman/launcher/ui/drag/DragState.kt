package gh.asanteman.launcher.ui.drag

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import gh.asanteman.launcher.logic.AppKey
import kotlin.math.abs

sealed interface DragOrigin {
    data class Home(val index: Int) : DragOrigin
    data class Dock(val slot: Int) : DragOrigin
}

sealed interface DragTarget {
    data class Home(val index: Int) : DragTarget
    data class Dock(val slot: Int) : DragTarget
    data object Remove : DragTarget
}

data class DragDrop(
    val key: AppKey,
    val origin: DragOrigin,
    val target: DragTarget?,
)

class DragController {
    var key by mutableStateOf<AppKey?>(null)
    var label by mutableStateOf("")
    var origin by mutableStateOf<DragOrigin?>(null)
    var pointer by mutableStateOf(Offset.Zero)
    var hovering by mutableStateOf<DragTarget?>(null)

    val active: Boolean get() = key != null

    fun start(key: AppKey, label: String, origin: DragOrigin, window: Offset) {
        this.key = key
        this.label = label
        this.origin = origin
        this.pointer = window
    }

    fun moveTo(window: Offset, hit: DragTarget?) {
        pointer = window
        hovering = hit
    }

    fun finish(): DragDrop? {
        val current = key
        val from = origin
        val drop = if (current != null && from != null) DragDrop(current, from, hovering) else null
        cancel()
        return drop
    }

    fun cancel() {
        key = null
        label = ""
        origin = null
        hovering = null
    }
}

class BoundsRegistry {
    val home = HashMap<Int, Rect>()
    val dock = HashMap<Int, Rect>()
    var remove: Rect? = null

    fun hit(pointer: Offset, origin: DragOrigin?): DragTarget? {
        remove?.let { zone ->
            if (zone.contains(pointer)) return DragTarget.Remove
        }
        val dockHit = nearest(dock, pointer)
        val homeHit = if (origin is DragOrigin.Home) nearest(home, pointer) else null
        val dockTarget = dockHit?.let { DragTarget.Dock(it) }
        val homeTarget = homeHit?.let { DragTarget.Home(it) }
        return when {
            dockTarget != null && homeTarget != null -> {
                val dockDist = (dock.getValue(dockHit).center - pointer).getDistance()
                val homeDist = (home.getValue(homeHit).center - pointer).getDistance()
                if (dockDist <= homeDist) dockTarget else homeTarget
            }
            else -> dockTarget ?: homeTarget
        }
    }

    private fun nearest(map: Map<Int, Rect>, pointer: Offset): Int? {
        var best: Int? = null
        var bestDist = Float.MAX_VALUE
        for ((index, rect) in map) {
            val dx = abs(pointer.x - rect.center.x)
            val dy = abs(pointer.y - rect.center.y)
            if (dx > rect.width * 0.65f || dy > rect.height * 0.65f) continue
            val dist = dx + dy
            if (dist < bestDist) {
                bestDist = dist
                best = index
            }
        }
        return best
    }
}
