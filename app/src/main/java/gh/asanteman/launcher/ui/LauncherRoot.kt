package gh.asanteman.launcher.ui

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import gh.asanteman.launcher.R
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.logic.GridLayout
import gh.asanteman.launcher.logic.ThemeId
import gh.asanteman.launcher.ui.anim.AmbientMotes
import gh.asanteman.launcher.ui.anim.DeferredEffects
import gh.asanteman.launcher.ui.anim.LocalEffectsReady
import gh.asanteman.launcher.ui.anim.LaunchBurst
import gh.asanteman.launcher.ui.anim.rememberMotion
import gh.asanteman.launcher.ui.components.ActionMenu
import gh.asanteman.launcher.ui.components.AppDrawer
import gh.asanteman.launcher.ui.components.AppGlyph
import gh.asanteman.launcher.ui.components.IconStyle
import gh.asanteman.launcher.ui.components.MenuAction
import gh.asanteman.launcher.ui.components.rememberAppIcon
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController
import gh.asanteman.launcher.ui.drag.DragOrigin
import gh.asanteman.launcher.ui.drag.DragTarget
import gh.asanteman.launcher.ui.draw.AdinkraFinish
import gh.asanteman.launcher.ui.draw.LocalAdinkraFinish
import gh.asanteman.launcher.ui.draw.LocalCoinAdinkra
import gh.asanteman.launcher.ui.draw.drawKente
import gh.asanteman.launcher.ui.home.FloatingGlassHome
import gh.asanteman.launcher.ui.home.GoldenCylinderHome
import gh.asanteman.launcher.ui.home.MidnightClockHome
import gh.asanteman.launcher.ui.home.RoyalGoldHome
import gh.asanteman.launcher.ui.settings.SettingsScreen
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

private data class MenuRequest(
    val app: InstalledApp,
    val anchor: Rect,
    val fromHome: Boolean,
    val dockSlot: Int?,
)

private data class LaunchRequest(val app: InstalledApp, val anchor: Rect)

@Composable
fun LauncherRoot(viewModel: LauncherViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val home by viewModel.home.collectAsStateWithLifecycle()
    val dock by viewModel.dock.collectAsStateWithLifecycle()
    val badges by viewModel.badges.collectAsStateWithLifecycle()
    val nowPlaying by viewModel.nowPlaying.collectAsStateWithLifecycle()
    val isDefault by viewModel.isDefault.collectAsStateWithLifecycle()
    val pulse by viewModel.homePulse.collectAsStateWithLifecycle()
    val motion = rememberMotion(settings.animation)
    val context = LocalContext.current

    val byKey = remember(apps) { apps.associateBy { it.key } }
    val homeApps = remember(home, byKey) { home.mapNotNull { byKey[it] } }
    val dockApps = remember(dock, byKey) { dock.map { key -> key?.let { byKey[it] } } }

    var drawerOpen by remember { mutableStateOf(false) }
    var drawerMounted by remember { mutableStateOf(false) }
    var drawerQuery by remember { mutableStateOf("") }
    var settingsOpen by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf<MenuRequest?>(null) }
    var shortcuts by remember { mutableStateOf<List<AppShortcut>>(emptyList()) }
    var editing by remember { mutableStateOf<InstalledApp?>(null) }
    var wallpapers by remember { mutableStateOf<List<gh.asanteman.launcher.logic.WallpaperEntry>>(emptyList()) }
    var wallpaperError by remember { mutableStateOf<String?>(null) }
    var wallpaperRequested by remember { mutableStateOf(false) }
    var launch by remember { mutableStateOf<LaunchRequest?>(null) }
    var resetSignal by remember { mutableIntStateOf(0) }
    val drag = remember { DragController() }
    val bounds = remember { BoundsRegistry() }
    val drawerProgress = remember { Animatable(0f) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var rootSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(pulse) {
        if (pulse > 0) {
            drawerOpen = false
            settingsOpen = false
            menu = null
            drag.cancel()
            resetSignal += 1
        }
    }
    LaunchedEffect(drawerOpen, motion.policy.off) {
        if (drawerOpen) {
            drawerMounted = true
            if (motion.policy.off) drawerProgress.snapTo(1f) else {
                drawerProgress.animateTo(1f, tween((460 * motion.policy.scale).toInt().coerceAtLeast(1)))
            }
        } else if (drawerMounted) {
            if (motion.policy.off) drawerProgress.snapTo(0f) else {
                drawerProgress.animateTo(0f, tween((260 * motion.policy.scale).toInt().coerceAtLeast(1)))
            }
            drawerMounted = false
        }
    }
    LaunchedEffect(Unit) {
        try {
            wallpapers = withContext(Dispatchers.IO) {
                context.assets.open("wallpapers/wallpapers.json").bufferedReader().use {
                    gh.asanteman.launcher.logic.WallpaperCatalog.parse(it.readText())
                }
            }
            wallpaperError = null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            val message = error.message ?: error.javaClass.simpleName
            wallpaperError = message
            Log.e("AsantemanWallpaper", "Could not load the wallpaper catalog", error)
        }
    }
    LaunchedEffect(wallpaperRequested, wallpapers, wallpaperError) {
        val message = wallpaperError
        if (wallpaperRequested && wallpapers.isEmpty() && message != null) {
            Toast.makeText(
                context,
                context.getString(gh.asanteman.launcher.R.string.wallpaper_catalog_failed, message),
                Toast.LENGTH_LONG,
            ).show()
            wallpaperRequested = false
        }
    }
    val homePromptVisible = gh.asanteman.launcher.logic.FirstRun.showHomePrompt(
        isDefault = isDefault,
        dismissed = settings.dismissedHomePrompt,
        blocked = drawerOpen || settingsOpen,
        wallpaperRequested = wallpaperRequested,
    )
    val wallpaperOpen = gh.asanteman.launcher.logic.FirstRun.showWallpaper(
        homePromptVisible = homePromptVisible,
        pickerShown = settings.wallpaperPickerShown,
        requested = wallpaperRequested,
        blocked = drawerOpen || settingsOpen,
    )
    var lastCrash by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(settingsOpen) {
        if (!settingsOpen) return@LaunchedEffect
        lastCrash = withContext(Dispatchers.IO) { gh.asanteman.launcher.CrashLog.read(context) }
    }
    LaunchedEffect(drag.active) {
        if (drag.active) menu = null
    }
    LaunchedEffect(menu?.app?.key) {
        val key = menu?.app?.key
        shortcuts = if (key == null) {
            emptyList()
        } else {
            try {
                withContext(Dispatchers.IO) { Shortcuts.load(context, key) }
            } catch (_: Throwable) {
                emptyList()
            }
        }
    }

    BackHandler(enabled = true) {
        when {
            wallpaperOpen -> {
                wallpaperRequested = false
                if (!settings.wallpaperPickerShown) viewModel.dismissWallpaperPicker()
            }
            settingsOpen -> settingsOpen = false
            menu != null -> menu = null
            drawerOpen -> drawerOpen = false
            else -> Unit
        }
    }

    fun badgeOf(packageName: String): Int = if (settings.badges) badges[packageName] ?: 0 else 0

    fun openApp(app: InstalledApp, anchor: Rect) {
        if (launch != null) return
        menu = null
        val bounds = android.graphics.Rect(
            anchor.left.toInt(),
            anchor.top.toInt(),
            anchor.right.toInt(),
            anchor.bottom.toInt(),
        )
        if (motion.policy.off) {
            AppActions.launch(context, app.key, bounds)
        } else {
            launch = LaunchRequest(app, anchor)
        }
    }

    fun openDockMenu(app: InstalledApp, rect: Rect) {
        val slot = dockApps.indexOfFirst { it?.key == app.key }
        menu = MenuRequest(app, rect, fromHome = false, dockSlot = slot.takeIf { it >= 0 })
    }

    fun finishDrag() {
        val drop = drag.finish() ?: return
        when (val target = drop.target) {
            null -> Unit
            DragTarget.Remove -> when (val origin = drop.origin) {
                is DragOrigin.Home -> viewModel.removeFromHome(drop.key)
                is DragOrigin.Dock -> viewModel.clearDock(origin.slot)
            }
            is DragTarget.Home -> {
                val origin = drop.origin
                if (origin is DragOrigin.Home) viewModel.moveHome(origin.index, target.index)
            }
            is DragTarget.Dock -> when (val origin = drop.origin) {
                is DragOrigin.Dock -> viewModel.swapDock(origin.slot, target.slot)
                is DragOrigin.Home -> viewModel.pinDock(target.slot, drop.key)
            }
        }
    }

    val chosenWallpaper = wallpapers.firstOrNull { it.id == settings.wallpaperId }
    val style = iconStyle(settings.theme)
    val adinkraFinish = when (settings.theme) {
        ThemeId.GLASS -> AdinkraFinish.GLASS
        ThemeId.MIDNIGHT -> AdinkraFinish.NEON
        ThemeId.CYLINDER, ThemeId.ROYAL -> AdinkraFinish.EMBOSSED
    }
    DeferredEffects {
    CompositionLocalProvider(
        LocalCoinAdinkra provides settings.coinAdinkra,
        LocalAdinkraFinish provides adinkraFinish,
        LocalHomeWallpaper provides (settings.showWallpaper && chosenWallpaper != null),
    ) {
    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOrigin = coords.positionInWindow()
                rootSize = coords.size
            },
    ) {
        ThemeBackdrop(
            theme = settings.theme,
            policy = motion.policy,
            wallpaper = chosenWallpaper,
        )
        Box(
            Modifier
                .fillMaxSize()
                .systemBarPadding()
                .graphicsLayer { alpha = if (drawerOpen) 0f else 1f },
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val widthDp = maxWidth.value.roundToInt()
                val heightDp = maxHeight.value.roundToInt()
                val columns = GridLayout.columns(widthDp, settings.grid, settings.theme)
                val rows = GridLayout.rows(widthDp, heightDp, settings.grid, settings.theme)
                val iconSize = GridLayout.iconSizeDp(settings.iconSize).dp
                when (settings.theme) {
                    ThemeId.CYLINDER -> GoldenCylinderHome(
                        apps = homeApps,
                        dock = dockApps,
                        columns = columns,
                        rows = rows,
                        iconSize = iconSize,
                        policy = motion.policy,
                        drag = drag,
                        bounds = bounds,
                        resetSignal = resetSignal,
                        badgeOf = ::badgeOf,
                        onLaunch = ::openApp,
                        onMenu = { app, rect -> menu = MenuRequest(app, rect, fromHome = true, dockSlot = null) },
                        onDockMenu = ::openDockMenu,
                        onOpenDrawer = { drawerQuery = ""; drawerOpen = true },
                        onSettings = { settingsOpen = true },
                        onDragFinished = ::finishDrag,
                    )
                    ThemeId.GLASS -> FloatingGlassHome(
                        apps = homeApps,
                        dock = dockApps,
                        columns = columns,
                        rows = rows,
                        iconSize = iconSize,
                        policy = motion.policy,
                        nowPlaying = nowPlaying,
                        drag = drag,
                        bounds = bounds,
                        resetSignal = resetSignal,
                        badgeOf = ::badgeOf,
                        onLaunch = ::openApp,
                        onMenu = { app, rect -> menu = MenuRequest(app, rect, fromHome = true, dockSlot = null) },
                        onDockMenu = ::openDockMenu,
                        onOpenDrawer = { query ->
                            drawerQuery = query
                            drawerOpen = true
                        },
                        onSettings = { settingsOpen = true },
                        onTogglePlayback = viewModel::togglePlayback,
                        onPrevious = viewModel::skipPrevious,
                        onNext = viewModel::skipNext,
                        onDragFinished = ::finishDrag,
                    )
                    ThemeId.MIDNIGHT -> MidnightClockHome(
                        dock = dockApps,
                        policy = motion.policy,
                        drag = drag,
                        bounds = bounds,
                        drawerProgress = drawerProgress,
                        badgeOf = ::badgeOf,
                        onLaunch = ::openApp,
                        onMenu = { app, rect ->
                            val slot = dockApps.indexOfFirst { it?.key == app.key }
                            menu = MenuRequest(app, rect, fromHome = false, dockSlot = slot.takeIf { it >= 0 })
                        },
                        onOpenDrawer = { drawerQuery = ""; drawerOpen = true },
                        onSettings = { settingsOpen = true },
                        onDragFinished = ::finishDrag,
                        use24Hour = settings.clock24,
                    )
                    ThemeId.ROYAL -> RoyalGoldHome(
                        apps = homeApps,
                        dock = dockApps,
                        columns = columns,
                        rows = rows,
                        iconSize = iconSize,
                        policy = motion.policy,
                        drag = drag,
                        bounds = bounds,
                        resetSignal = resetSignal,
                        badgeOf = ::badgeOf,
                        onLaunch = ::openApp,
                        onMenu = { app, rect -> menu = MenuRequest(app, rect, fromHome = true, dockSlot = null) },
                        onDockMenu = ::openDockMenu,
                        onOpenDrawer = { drawerQuery = ""; drawerOpen = true },
                        onSettings = { settingsOpen = true },
                        onDragFinished = ::finishDrag,
                    )
                }
                if (homePromptVisible) {
                    HomePrompt(
                        onSet = {
                            viewModel.dismissHomePrompt()
                            (context as? gh.asanteman.launcher.MainActivity)?.requestDefaultHome()
                        },
                        onLater = viewModel::dismissHomePrompt,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp, start = 20.dp, end = 20.dp),
                    )
                }
            }
        }

        if (drag.active) {
            DisposableEffect(Unit) {
                onDispose { bounds.remove = null }
            }
            Text(
                text = stringResource(R.string.remove),
                color = Ashanti.GoldBright,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .topBarPadding()
                    .padding(top = 8.dp)
                    .onGloballyPositioned { bounds.remove = it.boundsInWindow() }
                    .border(1.dp, Ashanti.Gold, RoundedCornerShape(999.dp))
                    .background(Ashanti.Ink.copy(alpha = 0.8f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp),
            )
            DragGhost(drag = drag, apps = byKey, style = style, rootOrigin = rootOrigin)
        }

        val request = menu
        if (request != null) {
            val lotus = settings.theme == ThemeId.ROYAL
            val actions = buildMenu(
                request,
                lotus,
                shortcuts,
                viewModel,
                context,
                onEdit = { editing = it },
            ) { menu = null }
            ActionMenu(
                anchor = request.anchor,
                rootOrigin = rootOrigin,
                rootSize = rootSize,
                lotus = lotus,
                policy = motion.policy,
                actions = actions,
                onDismiss = { menu = null },
            )
        }

        if (drawerMounted) {
            AppDrawer(
                apps = apps,
                query = drawerQuery,
                onQuery = { drawerQuery = it },
                progress = drawerProgress,
                policy = motion.policy,
                style = style,
                badgeOf = ::badgeOf,
                onLaunch = ::openApp,
                onMenu = { app, rect -> menu = MenuRequest(app, rect, fromHome = false, dockSlot = null) },
                onSettings = {
                    drawerOpen = false
                    settingsOpen = true
                },
            )
        }

        if (settingsOpen) {
            SettingsScreen(
                settings = settings,
                systemScale = motion.systemScale,
                isDefault = isDefault,
                onTheme = viewModel::setTheme,
                onIconSize = viewModel::setIconSize,
                onGrid = viewModel::setGrid,
                onAnimation = viewModel::setAnimation,
                onBadges = { enabled ->
                    viewModel.setBadges(enabled)
                    if (enabled && !AppActions.listenerEnabled(context)) {
                        AppActions.notificationAccess(context)
                    }
                },
                onClock24 = viewModel::setClock24,
                onCoinAdinkra = viewModel::setCoinAdinkra,
                onRequestHome = { (context as? gh.asanteman.launcher.MainActivity)?.requestDefaultHome() },
                onChangeWallpaper = {
                    settingsOpen = false
                    wallpaperRequested = true
                },
                onShowWallpaper = viewModel::setShowWallpaper,
                onClose = { settingsOpen = false },
                lastCrash = lastCrash,
            )
        }

        editing?.let { app ->
            EditAppSheet(
                app = app,
                onSave = { label, style ->
                    viewModel.editApp(app.key, label, style)
                    editing = null
                },
                onDismiss = { editing = null },
            )
        }

        if (wallpaperOpen && wallpapers.isNotEmpty()) {
            WallpaperPicker(
                wallpapers = wallpapers,
                onSet = { entry ->
                    viewModel.wallpaperChosen(entry.id)
                    wallpaperRequested = false
                },
                onLater = {
                    viewModel.dismissWallpaperPicker()
                    wallpaperRequested = false
                },
            )
        }

        launch?.let { pending ->
            LaunchBurst(
                app = pending.app,
                anchor = pending.anchor,
                rootOrigin = rootOrigin,
                rootSize = rootSize,
                policy = motion.policy,
                style = style,
                onFinished = {
                    launch = null
                    AppActions.launch(
                        context,
                        pending.app.key,
                        android.graphics.Rect(
                            pending.anchor.left.toInt(),
                            pending.anchor.top.toInt(),
                            pending.anchor.right.toInt(),
                            pending.anchor.bottom.toInt(),
                        ),
                    )
                },
            )
        }
    }
    }
    }
}

@Composable
private fun buildMenu(
    request: MenuRequest,
    lotus: Boolean,
    shortcuts: List<AppShortcut>,
    viewModel: LauncherViewModel,
    context: android.content.Context,
    onEdit: (InstalledApp) -> Unit,
    dismiss: () -> Unit,
): List<MenuAction> {
    val shortcutActions = shortcuts.map { shortcut ->
        MenuAction(shortcut.label) {
            val anchor = request.anchor
            AppActions.startShortcut(
                context,
                request.app.key,
                shortcut.id,
                android.graphics.Rect(
                    anchor.left.toInt(),
                    anchor.top.toInt(),
                    anchor.right.toInt(),
                    anchor.bottom.toInt(),
                ),
            )
            dismiss()
        }
    }
    if (lotus) {
        val slot = request.dockSlot
        return shortcutActions + listOf(
            MenuAction(stringResource(R.string.menu_edit)) {
                onEdit(request.app)
                dismiss()
            },
            MenuAction(stringResource(R.string.menu_remove)) {
                if (slot != null) viewModel.clearDock(slot) else viewModel.removeFromHome(request.app.key)
                dismiss()
            },
            MenuAction(stringResource(R.string.menu_app_info)) {
                AppActions.info(context, request.app.key)
                dismiss()
            },
            MenuAction(stringResource(R.string.menu_share)) {
                AppActions.share(context, request.app.key)
                dismiss()
            },
            MenuAction(stringResource(R.string.uninstall)) {
                AppActions.uninstall(context, request.app.key)
                dismiss()
            },
        )
    }
    val already = stringResource(R.string.already_home)
    val actions = shortcutActions.toMutableList()
    actions += listOf(
        MenuAction(stringResource(R.string.app_info)) {
            AppActions.info(context, request.app.key)
            dismiss()
        },
        MenuAction(stringResource(R.string.uninstall)) {
            AppActions.uninstall(context, request.app.key)
            dismiss()
        },
        MenuAction(stringResource(R.string.add_to_home)) {
            if (!viewModel.addToHome(request.app.key)) {
                Toast.makeText(context, already, Toast.LENGTH_SHORT).show()
            }
            dismiss()
        },
    )
    if (request.fromHome) {
        actions += MenuAction(stringResource(R.string.remove_from_home)) {
            viewModel.removeFromHome(request.app.key)
            dismiss()
        }
    }
    val slot = request.dockSlot
    if (slot != null) {
        actions += MenuAction(stringResource(R.string.remove_from_dock)) {
            viewModel.clearDock(slot)
            dismiss()
        }
    }
    return actions
}

@Composable
private fun EditAppSheet(
    app: InstalledApp,
    onSave: (String, String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(app.key) { mutableStateOf(app.label) }
    var style by remember(app.key) { mutableStateOf(app.iconStyle) }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .background(Ashanti.Ink, RoundedCornerShape(18.dp))
                .border(1.dp, Ashanti.Gold, RoundedCornerShape(18.dp))
                .clickable(onClick = {})
                .padding(16.dp),
        ) {
            Text(stringResource(R.string.edit_title), color = Ashanti.GoldBright, fontSize = 20.sp)
            Text(
                stringResource(R.string.edit_name),
                color = Ashanti.GoldDim,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
            )
            androidx.compose.foundation.text.BasicTextField(
                value = name,
                onValueChange = { name = it },
                textStyle = androidx.compose.ui.text.TextStyle(color = Ashanti.Ivory, fontSize = 16.sp),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(Ashanti.Gold),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Ashanti.Black, RoundedCornerShape(8.dp))
                    .padding(10.dp),
            )
            Text(
                stringResource(R.string.edit_style),
                color = Ashanti.GoldDim,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
            )
            androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth()) {
                listOf(
                    null to stringResource(R.string.edit_style),
                    "DISC" to stringResource(R.string.style_disc),
                    "COIN" to stringResource(R.string.style_coin),
                    "LINE" to stringResource(R.string.style_line),
                ).drop(1).forEach { (value, label) ->
                    val selected = style == value
                    Text(
                        text = label,
                        color = if (selected) Ashanti.Ink else Ashanti.GoldBright,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .background(
                                if (selected) Ashanti.Gold else Color.Transparent,
                                RoundedCornerShape(999.dp),
                            )
                            .border(1.dp, Ashanti.Gold, RoundedCornerShape(999.dp))
                            .clickable { style = value }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            androidx.compose.foundation.layout.Row(
                Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
            ) {
                Text(
                    stringResource(R.string.close),
                    color = Ashanti.GoldDim,
                    modifier = Modifier.clickable(onClick = onDismiss).padding(8.dp),
                )
                Text(
                    stringResource(R.string.done),
                    color = Ashanti.GoldBright,
                    modifier = Modifier.clickable { onSave(name, style) }.padding(8.dp),
                )
            }
        }
    }
}

@Composable
private fun DragGhost(
    drag: DragController,
    apps: Map<gh.asanteman.launcher.logic.AppKey, InstalledApp>,
    style: IconStyle,
    rootOrigin: Offset,
) {
    val key = drag.key ?: return
    val app = apps[key] ?: return
    val bitmap = rememberAppIcon(key)
    Box(
        Modifier
            .offset {
                val half = 28.dp.toPx()
                IntOffset(
                    (drag.pointer.x - rootOrigin.x - half).roundToInt(),
                    (drag.pointer.y - rootOrigin.y - half).roundToInt(),
                )
            }
            .graphicsLayer {
                scaleX = 1.08f
                scaleY = 1.08f
                alpha = 0.92f
            },
    ) {
        AppGlyph(
            label = app.label,
            bitmap = bitmap,
            style = style,
            badge = 0,
            iconSize = 56.dp,
            packageName = app.key.packageName,
        )
    }
}

@Composable
private fun ThemeBackdrop(
    theme: ThemeId,
    policy: AnimPolicy,
    wallpaper: gh.asanteman.launcher.logic.WallpaperEntry?,
) {
    val effectsReady = LocalEffectsReady.current
    val picture = wallpaper.takeIf { LocalHomeWallpaper.current }
    if (picture != null) {
        WallpaperBackdrop(picture)
        Box(Modifier.fillMaxSize().background(Color(0x66070605)))
    } else {
        Box(Modifier.fillMaxSize().background(Color.Black))
    }
    if (theme == ThemeId.ROYAL && effectsReady && policy.particles >= 36) {
        AmbientMotes(enabled = true, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun KenteLayer(alpha: Float, running: Boolean) {
    var frame by remember { mutableStateOf(0L) }
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (isActive) {
            withFrameNanos { frame = it }
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        val phase = if (running && frame != 0L) (frame / 1_000_000_000f) % 120f else 0f
        drawKente(phase, alpha)
    }
}

@Composable
private fun HomePrompt(onSet: () -> Unit, onLater: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Ashanti.Ink.copy(alpha = 0.88f), RoundedCornerShape(20.dp))
            .border(1.dp, Ashanti.Gold, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(stringResource(R.string.set_as_home_title), color = Ashanti.GoldBright, fontSize = 16.sp)
        Text(
            stringResource(R.string.set_as_home_body),
            color = Ashanti.Ivory.copy(alpha = 0.85f),
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
        )
        androidx.compose.foundation.layout.Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
        ) {
            Text(
                stringResource(R.string.not_now),
                color = Ashanti.GoldDim,
                modifier = Modifier.clickable(onClick = onLater).padding(8.dp),
            )
            Text(
                stringResource(R.string.set_as_home_action),
                color = Ashanti.GoldBright,
                modifier = Modifier.clickable(onClick = onSet).padding(8.dp),
            )
        }
    }
}

private fun iconStyle(theme: ThemeId): IconStyle = when (theme) {
    ThemeId.CYLINDER -> IconStyle.DISC
    ThemeId.GLASS, ThemeId.MIDNIGHT -> IconStyle.LINE
    ThemeId.ROYAL -> IconStyle.COIN
}
