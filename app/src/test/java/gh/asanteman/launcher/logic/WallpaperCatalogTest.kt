package gh.asanteman.launcher.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class WallpaperCatalogTest {
    private val json = """
        {"wallpapers":[{"id":"01","name":"Opoku Ware Watch","phone":"wallpapers/phone/01.webp","fold":"wallpapers/fold/01.webp","thumb":"wallpapers/thumbs/01.webp"}]}
    """.trimIndent()

    @Test
    fun parseReadsTheManifestAndPicksFoldOnAWideScreen() {
        val entry = WallpaperCatalog.parse(json).single()
        assertEquals("Opoku Ware Watch", entry.name)
        assertEquals(entry.phone, WallpaperCatalog.assetFor(entry, 360))
        assertEquals(entry.fold, WallpaperCatalog.assetFor(entry, 600))
    }

    @Test
    fun freshInstallsOpenOnMidnightAndOlderInstallsKeepCylinder() {
        assertEquals(ThemeId.MIDNIGHT, ThemeId.forInstall(stored = null, existingInstall = false))
        assertEquals(ThemeId.CYLINDER, ThemeId.forInstall(stored = null, existingInstall = true))
        assertEquals(ThemeId.ROYAL, ThemeId.forInstall(stored = "ROYAL", existingInstall = true))
    }

    @Test
    fun thumbsAreSampledBelowTheWheelTarget() {
        assertEquals(1, WallpaperCatalog.sampleSize(200, 200, 256))
        assertEquals(2, WallpaperCatalog.sampleSize(360, 780, 256))
        assertEquals(4, WallpaperCatalog.sampleSize(1768, 1472, 256))
    }

    @Test
    fun theWheelWrapsAroundTheCircle() {
        assertEquals(0f, WallpaperCatalog.circularDelta(2, 2f, 11), 0.001f)
        assertEquals(-1f, WallpaperCatalog.circularDelta(0, 1f, 11), 0.001f)
        assertEquals(1f, WallpaperCatalog.circularDelta(0, 10f, 11), 0.001f)
    }
}
