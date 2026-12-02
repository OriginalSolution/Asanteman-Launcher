package gh.asanteman.launcher.logic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class IconLaunchTest {
    @Test
    fun theIconTaskStaysInFront() {
        assertTrue(IconLaunch.staysInForeground())
        assertFalse(IconLaunch.FORWARD_IN_NEW_TASK)
        assertFalse(IconLaunch.FINISH_AFTER_FORWARD)
    }

    @Test
    fun theManifestStartsMainActivityFromTheIcon() {
        val root = listOf(File("."), File("app")).first { File(it, "src/main/AndroidManifest.xml").exists() }
        val manifest = File(root, "src/main/AndroidManifest.xml").readText()
        val main = manifest.substringAfter("android:name=\".MainActivity\"").substringBefore("</activity>")
        val open = manifest.substringAfter("android:name=\".OpenActivity\"").substringBefore("/>")
        assertTrue(main.contains("android.intent.category.LAUNCHER"))
        assertTrue(main.contains("android.intent.category.HOME"))
        assertFalse(open.contains("LAUNCHER"))
        assertFalse(main.contains("clearTaskOnLaunch"))
        assertFalse(main.contains("stateNotNeeded"))
        assertFalse(main.contains("noHistory"))
        val opener = File(root, "src/main/java/gh/asanteman/launcher/OpenActivity.kt").readText()
        assertFalse(opener.contains("finish()"))
        assertFalse(opener.contains("FLAG_ACTIVITY_NEW_TASK"))
        assertFalse(opener.contains("moveTaskToBack"))
    }
}