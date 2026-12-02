package gh.asanteman.launcher.data

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserManager
import gh.asanteman.launcher.logic.AppKey
import gh.asanteman.launcher.logic.AnimIntensity
import gh.asanteman.launcher.logic.GridDensity
import gh.asanteman.launcher.logic.HomeLayout
import gh.asanteman.launcher.logic.IconSize
import gh.asanteman.launcher.logic.LauncherSettings
import gh.asanteman.launcher.logic.ThemeId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LauncherRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs by lazy { appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var reloadJob: Job? = null
    private var touched = 0

    private val _apps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val _home = MutableStateFlow<List<AppKey>>(emptyList())
    private val _dock = MutableStateFlow<List<AppKey?>>(List(HomeLayout.DOCK_SLOTS) { null })
    private val _settings = MutableStateFlow(LauncherSettings())

    val apps: StateFlow<List<InstalledApp>> = _apps.asStateFlow()
    val home: StateFlow<List<AppKey>> = _home.asStateFlow()
    val dock: StateFlow<List<AppKey?>> = _dock.asStateFlow()
    val settings: StateFlow<LauncherSettings> = _settings.asStateFlow()

    init {
        scope.launch {
            val snapshot = withContext(Dispatchers.IO) { loadSnapshot() }
            if (touched == 0) {
                _settings.value = snapshot.settings
                _home.value = snapshot.home
                _dock.value = snapshot.dock
            }
            reload()
        }
    }

    private fun loadSnapshot(): StoredSnapshot {
        if (!prefs.getBoolean(KEY_COIN_MIGRATED, false)) {
            prefs.edit().putBoolean(KEY_COIN, false).putBoolean(KEY_COIN_MIGRATED, true).apply()
        }
        val (home, dock) = HomeLayout.decode(prefs.getString(KEY_LAYOUT, null))
        return StoredSnapshot(readSettings(), home, HomeLayout.normalize(dock))
    }

    fun reload() {
        reloadJob?.cancel()
        reloadJob = scope.launch {
            delay(160)
            val loaded = withContext(Dispatchers.IO) {
                LoadedApps(queryApps(), prefs.getBoolean(KEY_SEEDED, false))
            }
            applyInstalled(loaded.apps, loaded.seeded)
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        touched++
        _settings.value = transform(_settings.value)
        persistSettings()
    }

    fun addToHome(key: AppKey): Boolean {
        touched++
        val next = HomeLayout.add(_home.value, key)
        if (next == _home.value) return false
        _home.value = next
        persistLayout()
        return true
    }

    fun removeFromHome(key: AppKey) {
        touched++
        _home.value = HomeLayout.remove(_home.value, key)
        persistLayout()
    }

    fun moveHome(from: Int, to: Int) {
        touched++
        _home.value = HomeLayout.move(_home.value, from, to)
        persistLayout()
    }

    fun pinDock(slot: Int, key: AppKey) {
        touched++
        _dock.value = HomeLayout.pin(_dock.value, slot, key)
        persistLayout()
    }

    fun swapDock(from: Int, to: Int) {
        touched++
        _dock.value = HomeLayout.swapDock(_dock.value, from, to)
        persistLayout()
    }

    fun clearDock(slot: Int) {
        touched++
        _dock.value = HomeLayout.clearSlot(_dock.value, slot)
        persistLayout()
    }

    fun editApp(key: AppKey, label: String, iconStyle: String?) {
        touched++
        val map = readCustom().toMutableMap()
        map[key.id] = CustomApp(label.trim(), iconStyle?.takeIf { it.isNotBlank() })
        prefs.edit().putString(KEY_CUSTOM, encodeCustom(map)).apply()
        reload()
    }

    private fun applyInstalled(installed: List<InstalledApp>, seeded: Boolean) {
        _apps.value = installed
        val available = installed.map { it.key }.toSet()
        var home = _home.value
        var dock = _dock.value
        if (!seeded && home.isEmpty() && dock.all { it == null }) {
            home = installed.map { it.key }
            dock = HomeLayout.seedDock(home)
            prefs.edit().putBoolean(KEY_SEEDED, true).apply()
        }
        val cleared = HomeLayout.clearMissing(home, dock, available)
        val known = cleared.first.toSet()
        val arrived = installed.map { it.key }.filter { it !in known }
        _home.value = cleared.first + arrived
        _dock.value = cleared.second
        persistLayout()
    }

    private fun queryApps(): List<InstalledApp> {
        val launcherApps = appContext.getSystemService(LauncherApps::class.java) ?: return emptyList()
        val userManager = appContext.getSystemService(UserManager::class.java)
        val self = appContext.packageName
        val mine = Process.myUserHandle()
        val mySerial = userManager?.getSerialNumberForUser(mine) ?: 0L
        val users = try {
            launcherApps.profiles
        } catch (_: SecurityException) {
            listOf(mine)
        }
        val found = ArrayList<InstalledApp>()
        for (user in users) {
            val serial = userManager?.getSerialNumberForUser(user) ?: mySerial
            val activities = try {
                launcherApps.getActivityList(null, user)
            } catch (_: SecurityException) {
                emptyList()
            }
            for (info in activities) {
                val component = info.componentName
                if (component.packageName == self && serial == mySerial) continue
                val key = AppKey(component.packageName, component.className, serial)
                val fallback = info.label?.toString()?.takeIf { it.isNotBlank() } ?: component.packageName
                val custom = customFor(key)
                found += InstalledApp(
                    key = key,
                    label = custom?.label?.takeIf { it.isNotBlank() } ?: fallback,
                    iconStyle = custom?.style,
                    work = serial != mySerial,
                )
            }
        }
        return found.distinctBy { it.key }.sortedBy { it.label.lowercase() }
    }

    private fun persistLayout() {
        prefs.edit().putString(KEY_LAYOUT, HomeLayout.encode(_home.value, _dock.value)).apply()
    }

    private fun readSettings(): LauncherSettings = LauncherSettings(
        theme = ThemeId.forInstall(
            prefs.getString(KEY_THEME, null),
            existingInstall = prefs.getBoolean(KEY_SEEDED, false),
        ),
        iconSize = IconSize.fromStored(prefs.getString(KEY_ICON, null)),
        grid = GridDensity.fromStored(prefs.getString(KEY_GRID, null)),
        animation = AnimIntensity.fromStored(prefs.getString(KEY_ANIM, null)),
        badges = prefs.getBoolean(KEY_BADGES, false),
        dismissedHomePrompt = prefs.getBoolean(KEY_PROMPT, false),
        clock24 = prefs.getBoolean(KEY_CLOCK24, true),
        coinAdinkra = prefs.getBoolean(KEY_COIN, false),
        wallpaperPickerShown = prefs.getBoolean(KEY_WALL_SHOWN, false),
        showWallpaper = prefs.getBoolean(KEY_SHOW_WALL, false),
        wallpaperId = prefs.getString(KEY_WALL_ID, null),
    )

    private fun persistSettings() {
        val value = _settings.value
        prefs.edit()
            .putString(KEY_THEME, value.theme.name)
            .putString(KEY_ICON, value.iconSize.name)
            .putString(KEY_GRID, value.grid.name)
            .putString(KEY_ANIM, value.animation.name)
            .putBoolean(KEY_BADGES, value.badges)
            .putBoolean(KEY_PROMPT, value.dismissedHomePrompt)
            .putBoolean(KEY_CLOCK24, value.clock24)
            .putBoolean(KEY_COIN, value.coinAdinkra)
            .putBoolean(KEY_WALL_SHOWN, value.wallpaperPickerShown)
            .putBoolean(KEY_SHOW_WALL, value.showWallpaper)
            .putString(KEY_WALL_ID, value.wallpaperId)
            .apply()
    }

    private fun customFor(key: gh.asanteman.launcher.logic.AppKey): CustomApp? = readCustom()[key.id]

    private fun readCustom(): Map<String, CustomApp> {
        val raw = prefs.getString(KEY_CUSTOM, null).orEmpty()
        if (raw.isBlank()) return emptyMap()
        val map = LinkedHashMap<String, CustomApp>()
        raw.lineSequence().forEach { line ->
            val parts = line.split('\t')
            if (parts.size < 2) return@forEach
            val id = parts[0]
            if (id.isBlank()) return@forEach
            map[id] = CustomApp(parts[1], parts.getOrNull(2)?.takeIf { it.isNotBlank() })
        }
        return map
    }

    private fun encodeCustom(map: Map<String, CustomApp>): String = buildString {
        map.forEach { (id, custom) ->
            append(id)
            append('\t')
            append(custom.label.replace('\t', ' '))
            append('\t')
            append(custom.style.orEmpty())
            append('\n')
        }
    }

    private companion object {
        const val PREFS = "asanteman"
        const val KEY_LAYOUT = "layout"
        const val KEY_SEEDED = "seeded"
        const val KEY_THEME = "theme"
        const val KEY_ICON = "icon"
        const val KEY_GRID = "grid"
        const val KEY_ANIM = "anim"
        const val KEY_BADGES = "badges"
        const val KEY_PROMPT = "prompt_dismissed"
        const val KEY_CLOCK24 = "clock24"
        const val KEY_COIN = "coin_adinkra"
        const val KEY_COIN_MIGRATED = "coin_icons_default"
        const val KEY_WALL_SHOWN = "wallpaper_picker_shown"
        const val KEY_SHOW_WALL = "show_wallpaper"
        const val KEY_WALL_ID = "wallpaper_id"
        const val KEY_CUSTOM = "custom_apps"
    }
}

private data class CustomApp(val label: String, val style: String?)

private data class StoredSnapshot(
    val settings: LauncherSettings,
    val home: List<AppKey>,
    val dock: List<AppKey?>,
)

private data class LoadedApps(val apps: List<InstalledApp>, val seeded: Boolean)
