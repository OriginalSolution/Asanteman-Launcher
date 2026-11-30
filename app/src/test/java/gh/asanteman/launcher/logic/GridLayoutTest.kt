package gh.asanteman.launcher.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GridLayoutTest {
    @Test
    fun narrowPhoneIsFourByFive() {
        val width = GridLayout.pxToDp(720, 320)
        val height = GridLayout.pxToDp(1600, 320)
        assertEquals(360, width)
        assertEquals(800, height)
        assertEquals(4, GridLayout.columns(width, GridDensity.REGULAR, ThemeId.CYLINDER))
        assertEquals(5, GridLayout.rows(width, height, GridDensity.REGULAR, ThemeId.CYLINDER))
    }

    @Test
    fun foldInnerOpensToSixColumns() {
        val width = GridLayout.pxToDp(1812, 374)
        val height = GridLayout.pxToDp(2176, 374)
        assertEquals(775, width)
        assertEquals(931, height)
        assertEquals(6, GridLayout.columns(width, GridDensity.REGULAR, ThemeId.CYLINDER))
        assertEquals(6, GridLayout.rows(width, height, GridDensity.REGULAR, ThemeId.CYLINDER))
    }

    @Test
    fun royalGoldPrefersFourByFiveOnAPhone() {
        assertEquals(4, GridLayout.columns(360, GridDensity.REGULAR, ThemeId.ROYAL))
        assertEquals(5, GridLayout.rows(360, 800, GridDensity.REGULAR, ThemeId.ROYAL))
    }

    @Test
    fun royalGoldGrowsOnTheFoldInnerScreen() {
        val width = GridLayout.pxToDp(1812, 374)
        val height = GridLayout.pxToDp(2176, 374)
        assertEquals(5, GridLayout.columns(width, GridDensity.REGULAR, ThemeId.ROYAL))
        assertEquals(5, GridLayout.rows(width, height, GridDensity.REGULAR, ThemeId.ROYAL))
    }

    @Test
    fun landscapeShortensTheGrid() {
        assertEquals(3, GridLayout.rows(800, 360, GridDensity.REGULAR, ThemeId.CYLINDER))
        assertTrue(GridLayout.columns(800, GridDensity.REGULAR, ThemeId.CYLINDER) >= 5)
    }

    @Test
    fun tabletPortraitUsesMoreColumns() {
        assertEquals(8, GridLayout.columns(1024, GridDensity.REGULAR, ThemeId.GLASS))
    }

    @Test
    fun compactAddsAColumnAndLargeRemovesOne() {
        assertEquals(5, GridLayout.columns(360, GridDensity.COMPACT, ThemeId.CYLINDER))
        assertEquals(3, GridLayout.columns(360, GridDensity.LARGE, ThemeId.CYLINDER))
    }

    @Test
    fun veryNarrowWidthStillFits() {
        val columns = GridLayout.columns(300, GridDensity.REGULAR, ThemeId.CYLINDER)
        assertTrue(columns in 3..4)
    }

    @Test
    fun emptyHomeStillHasOnePage() {
        assertEquals(1, GridLayout.pageCount(0, 4, 5))
        assertEquals(2, GridLayout.pageCount(21, 4, 5))
    }
}
