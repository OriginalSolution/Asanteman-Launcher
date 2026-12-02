package gh.asanteman.launcher.logic

import kotlin.math.abs

enum class HomeSwipe { None, Drawer, Shade }

object HomeSwipeGesture {
    fun classify(dx: Float, dy: Float, slop: Float): HomeSwipe {
        if (abs(dx) < slop && abs(dy) < slop) return HomeSwipe.None
        if (abs(dy) <= abs(dx) * 1.15f) return HomeSwipe.None
        return if (dy < 0f) HomeSwipe.Drawer else HomeSwipe.Shade
    }
}
