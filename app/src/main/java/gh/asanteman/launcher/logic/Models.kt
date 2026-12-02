package gh.asanteman.launcher.logic

/**
 * Stable identity of a launcher activity. Persisted as the home grid and dock.
 */
data class AppKey(
    val packageName: String,
    val className: String,
    val userSerial: Long = 0,
) {
    val id: String
        get() = if (userSerial == 0L) "$packageName/$className" else "$packageName/$className#$userSerial"

    companion object {
        fun parse(packageName: String?, className: String?, userSerial: Long = 0): AppKey? {
            if (packageName.isNullOrBlank() || className.isNullOrBlank()) return null
            if (packageName.contains('\t') || className.contains('\t')) return null
            return AppKey(packageName, className, userSerial)
        }
    }
}

enum class ThemeId {
    CYLINDER,
    GLASS,
    MIDNIGHT,
    ROYAL,
    ;

    companion object {
        fun fromStored(value: String?): ThemeId =
            entries.firstOrNull { it.name == value } ?: CYLINDER

        /** Fresh installs open on Midnight Clock. A saved theme, or an older install, stays put. */
        fun forInstall(stored: String?, existingInstall: Boolean): ThemeId {
            if (stored != null) return fromStored(stored)
            return if (existingInstall) CYLINDER else MIDNIGHT
        }
    }
}

enum class IconSize {
    SMALL,
    MEDIUM,
    LARGE,
    ;

    companion object {
        fun fromStored(value: String?): IconSize =
            entries.firstOrNull { it.name == value } ?: MEDIUM
    }
}

enum class GridDensity {
    COMPACT,
    REGULAR,
    LARGE,
    ;

    companion object {
        fun fromStored(value: String?): GridDensity =
            entries.firstOrNull { it.name == value } ?: REGULAR
    }
}

enum class AnimIntensity {
    FULL,
    REDUCED,
    OFF,
    ;

    companion object {
        fun fromStored(value: String?): AnimIntensity =
            entries.firstOrNull { it.name == value } ?: FULL
    }
}

data class LauncherSettings(
    val theme: ThemeId = ThemeId.MIDNIGHT,
    val iconSize: IconSize = IconSize.MEDIUM,
    val grid: GridDensity = GridDensity.REGULAR,
    val animation: AnimIntensity = AnimIntensity.FULL,
    val badges: Boolean = false,
    val dismissedHomePrompt: Boolean = false,
    val clock24: Boolean = true,
    val coinAdinkra: Boolean = false,
    val wallpaperPickerShown: Boolean = false,
    val showWallpaper: Boolean = false,
    val wallpaperId: String? = null,
) {
    fun withChosenWallpaper(id: String) = copy(
        wallpaperPickerShown = true,
        showWallpaper = true,
        wallpaperId = id,
    )
}
