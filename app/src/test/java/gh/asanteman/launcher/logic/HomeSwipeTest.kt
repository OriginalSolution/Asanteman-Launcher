package gh.asanteman.launcher.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeSwipeTest {
    @Test
    fun verticalSwipesOpenTheDrawerOrTheShade() {
        assertEquals(HomeSwipe.None, HomeSwipeGesture.classify(2f, -3f, slop = 12f))
        assertEquals(HomeSwipe.Drawer, HomeSwipeGesture.classify(4f, -40f, slop = 12f))
        assertEquals(HomeSwipe.Shade, HomeSwipeGesture.classify(-6f, 36f, slop = 12f))
        assertEquals(HomeSwipe.None, HomeSwipeGesture.classify(40f, 8f, slop = 12f))
    }
}
