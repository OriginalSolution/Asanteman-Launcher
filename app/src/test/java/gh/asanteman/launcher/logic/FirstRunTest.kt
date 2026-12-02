package gh.asanteman.launcher.logic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstRunTest {
    @Test
    fun theHomePromptComesBeforeTheWallpaperWheel() {
        val prompt = FirstRun.showHomePrompt(
            isDefault = false,
            dismissed = false,
            blocked = false,
            wallpaperRequested = false,
        )
        assertTrue(prompt)
        assertFalse(
            FirstRun.showWallpaper(
                homePromptVisible = prompt,
                pickerShown = false,
                requested = false,
                blocked = false,
            ),
        )
    }

    @Test
    fun notNowAndTheSetButtonBothRevealTheWheel() {
        assertTrue(
            FirstRun.showWallpaper(
                homePromptVisible = false,
                pickerShown = false,
                requested = false,
                blocked = false,
            ),
        )
    }

    @Test
    fun anAnsweredPromptStaysQuietOnceTheWheelWasSeen() {
        assertFalse(
            FirstRun.showHomePrompt(
                isDefault = false,
                dismissed = true,
                blocked = false,
                wallpaperRequested = false,
            ),
        )
        assertFalse(
            FirstRun.showWallpaper(
                homePromptVisible = false,
                pickerShown = true,
                requested = false,
                blocked = false,
            ),
        )
    }
}
