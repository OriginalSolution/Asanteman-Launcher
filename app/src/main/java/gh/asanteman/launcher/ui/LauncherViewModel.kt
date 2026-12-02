package gh.asanteman.launcher.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import gh.asanteman.launcher.AsantemanApp
import gh.asanteman.launcher.logic.AnimIntensity
import gh.asanteman.launcher.logic.AppKey
import gh.asanteman.launcher.logic.GridDensity
import gh.asanteman.launcher.logic.IconSize
import gh.asanteman.launcher.logic.ThemeId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val launcher = application as AsantemanApp
    private val repository = launcher.repository

    val apps = repository.apps
    val home = repository.home
    val dock = repository.dock
    val settings = repository.settings
    val badges = launcher.badges.counts
    val nowPlaying = launcher.nowPlaying.nowPlaying

    private val homePresses = MutableStateFlow(0)
    val homePulse: StateFlow<Int> = homePresses.asStateFlow()

    private val defaultHome = MutableStateFlow(false)
    val isDefault: StateFlow<Boolean> = defaultHome.asStateFlow()

    fun onHomePressed() {
        homePresses.value = homePresses.value + 1
    }

    fun refreshDefault(context: Context) {
        defaultHome.value = HomeRole.isDefault(context)
    }

    fun setTheme(theme: ThemeId) = repository.updateSettings { it.copy(theme = theme) }

    fun setIconSize(size: IconSize) = repository.updateSettings { it.copy(iconSize = size) }

    fun setGrid(density: GridDensity) = repository.updateSettings { it.copy(grid = density) }

    fun setAnimation(intensity: AnimIntensity) = repository.updateSettings { it.copy(animation = intensity) }

    fun setBadges(enabled: Boolean) = repository.updateSettings { it.copy(badges = enabled) }

    fun setClock24(enabled: Boolean) = repository.updateSettings { it.copy(clock24 = enabled) }

    fun setCoinAdinkra(enabled: Boolean) = repository.updateSettings { it.copy(coinAdinkra = enabled) }

    fun editApp(key: AppKey, label: String, iconStyle: String?) = repository.editApp(key, label, iconStyle)

    fun dismissHomePrompt() = repository.updateSettings { it.copy(dismissedHomePrompt = true) }

    fun dismissWallpaperPicker() = repository.updateSettings { it.copy(wallpaperPickerShown = true) }

    fun wallpaperChosen(id: String) = repository.updateSettings {
        it.copy(wallpaperPickerShown = true, showWallpaper = true, wallpaperId = id)
    }

    fun setShowWallpaper(enabled: Boolean) = repository.updateSettings { it.copy(showWallpaper = enabled) }

    fun addToHome(key: AppKey): Boolean = repository.addToHome(key)

    fun removeFromHome(key: AppKey) = repository.removeFromHome(key)

    fun moveHome(from: Int, to: Int) = repository.moveHome(from, to)

    fun pinDock(slot: Int, key: AppKey) = repository.pinDock(slot, key)

    fun swapDock(from: Int, to: Int) = repository.swapDock(from, to)

    fun clearDock(slot: Int) = repository.clearDock(slot)

    fun togglePlayback() = launcher.nowPlaying.toggle()

    fun skipPrevious() = launcher.nowPlaying.skip(false)

    fun skipNext() = launcher.nowPlaying.skip(true)
}
