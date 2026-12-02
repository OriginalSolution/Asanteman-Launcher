package gh.asanteman.launcher.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeLayoutTest {
    private fun key(pkg: String) = AppKey(pkg, "$pkg.Main")

    @Test
    fun moveReordersAndAppendsPastTheEnd() {
        val home = listOf(key("a"), key("b"), key("c"), key("d"))
        assertEquals(listOf(key("b"), key("c"), key("a"), key("d")), HomeLayout.move(home, 0, 2))
        assertEquals(listOf(key("d"), key("a"), key("b"), key("c")), HomeLayout.move(home, 3, 0))
        assertEquals(home, HomeLayout.move(home, 1, 1))
        assertEquals(listOf(key("b"), key("c"), key("d"), key("a")), HomeLayout.move(home, 0, 99))
    }

    @Test
    fun addDoesNotDuplicateAndRemoveDropsOne() {
        val home = listOf(key("a"))
        assertEquals(listOf(key("a"), key("b")), HomeLayout.add(home, key("b")))
        assertEquals(home, HomeLayout.add(home, key("a")))
        assertEquals(emptyList<AppKey>(), HomeLayout.remove(home, key("a")))
        assertEquals(home, HomeLayout.remove(home, key("missing")))
    }

    @Test
    fun dockPinMovesADuplicateAndSwapExchangesSlots() {
        val dock = HomeLayout.pin(List(5) { null }, 0, key("a"))
        val moved = HomeLayout.pin(dock, 3, key("a"))
        assertNull(moved[0])
        assertEquals(key("a"), moved[3])
        val swapped = HomeLayout.swapDock(moved, 3, 1)
        assertEquals(key("a"), swapped[1])
        assertNull(swapped[3])
        assertEquals(listOf(null, null, null, null, null), HomeLayout.clearSlot(swapped, 1))
    }

    @Test
    fun movingAnAppAlreadyOnTheDockKeepsEveryOtherIcon() {
        val dock = listOf(key("a"), key("b"), key("c"), key("d"), key("e"))
        val moved = HomeLayout.pin(dock, 3, key("a"))
        assertEquals(5, moved.size)
        assertEquals(key("d"), moved[0])
        assertEquals(key("a"), moved[3])
        assertEquals(dock.toSet(), moved.toSet())
    }

    @Test
    fun clearMissingDropsUninstalledApps() {
        val home = listOf(key("a"), key("gone"))
        val dock = listOf(key("gone"), key("a"), null, null, null)
        val (nextHome, nextDock) = HomeLayout.clearMissing(home, dock, setOf(key("a")))
        assertEquals(listOf(key("a")), nextHome)
        assertEquals(listOf(null, key("a"), null, null, null), nextDock)
    }

    @Test
    fun seedDockPrefersPhoneCameraAndBrowser() {
        val apps = listOf(
            key("com.example.notes"),
            key("com.android.chrome"),
            key("com.google.android.dialer"),
            key("com.android.camera2"),
        )
        val dock = HomeLayout.seedDock(apps)
        assertEquals(key("com.google.android.dialer"), dock[0])
        assertEquals(key("com.android.camera2"), dock[2])
        assertEquals(key("com.android.chrome"), dock[3])
        assertEquals(key("com.example.notes"), dock[1])
        assertEquals(5, dock.size)
    }

    @Test
    fun encodeRoundTripsHolesAndSkipsGarbage() {
        val home = listOf(key("com.a"), key("com.b"))
        val dock = listOf<AppKey?>(null, key("com.a"), null, null, key("com.b"))
        val encoded = HomeLayout.encode(home, dock)
        assertEquals(home to dock, HomeLayout.decode(encoded))
        val work = AppKey("com.work", "com.work.Main", userSerial = 12)
        val encodedWork = HomeLayout.encode(listOf(work), listOf(work, null, null, null, null))
        assertEquals(work, HomeLayout.decode(encodedWork).first.single())
        val dirty = encoded + "nope\nD9\tcom.a\tcom.a.Main\nH\tonlyone\n"
        assertEquals(home to dock, HomeLayout.decode(dirty))
        assertEquals(emptyList<AppKey>() to List(5) { null }, HomeLayout.decode("   "))
    }
}
