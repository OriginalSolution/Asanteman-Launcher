package gh.asanteman.launcher.logic

/**
 * The home prompt comes before the wallpaper wheel. Either answer on the prompt
 * (set home, or Not now) lets the wheel show. An explicit wallpaper request
 * still opens the wheel on its own.
 */
object FirstRun {
    fun showHomePrompt(
        isDefault: Boolean,
        dismissed: Boolean,
        blocked: Boolean,
        wallpaperRequested: Boolean,
    ): Boolean = !isDefault && !dismissed && !blocked && !wallpaperRequested

    fun showWallpaper(
        homePromptVisible: Boolean,
        pickerShown: Boolean,
        requested: Boolean,
        blocked: Boolean,
    ): Boolean = !blocked && !homePromptVisible && (requested || !pickerShown)
}
