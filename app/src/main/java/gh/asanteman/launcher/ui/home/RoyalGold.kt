package gh.asanteman.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.logic.GridLayout
import gh.asanteman.launcher.ui.components.DockBar
import gh.asanteman.launcher.ui.components.DockStyle
import gh.asanteman.launcher.ui.components.HomeGrid
import gh.asanteman.launcher.ui.components.IconStyle
import gh.asanteman.launcher.ui.components.PageMotion
import gh.asanteman.launcher.ui.components.SettingsButton
import gh.asanteman.launcher.ui.components.SwipeHint
import gh.asanteman.launcher.ui.components.ThemePager
import gh.asanteman.launcher.ui.components.Wordmark
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController

@Composable
fun RoyalGoldHome(
    apps: List<InstalledApp>,
    dock: List<InstalledApp?>,
    columns: Int,
    rows: Int,
    iconSize: Dp,
    policy: AnimPolicy,
    drag: DragController,
    bounds: BoundsRegistry,
    resetSignal: Int,
    badgeOf: (String) -> Int,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
    onDockMenu: (InstalledApp, Rect) -> Unit,
    onOpenDrawer: () -> Unit,
    onSettings: () -> Unit,
    onDragFinished: () -> Unit,
) {
    val pages = GridLayout.pageCount(apps.size, columns, rows)
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Box(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Wordmark(Modifier.align(Alignment.Center), size = 26.sp)
            SettingsButton(onSettings, Modifier.align(Alignment.CenterEnd))
        }
        ThemePager(
            pageCount = pages,
            dragActive = drag.active,
            policy = policy,
            resetSignal = resetSignal,
            motion = PageMotion.ROYAL,
            modifier = Modifier.weight(1f),
        ) { page ->
            HomeGrid(
                apps = apps,
                page = page,
                columns = columns,
                rows = rows,
                iconSize = iconSize,
                style = IconStyle.COIN,
                drag = drag,
                bounds = bounds,
                badgeOf = badgeOf,
                onLaunch = onLaunch,
                onMenu = onMenu,
                onDragFinished = onDragFinished,
                showLabel = false,
            )
        }
        SwipeHint(onOpenDrawer)
        DockBar(
            slots = dock,
            style = DockStyle.PILL,
            iconStyle = IconStyle.COIN,
            drag = drag,
            bounds = bounds,
            badgeOf = badgeOf,
            onLaunch = onLaunch,
            onMenu = onDockMenu,
            onDragFinished = onDragFinished,
        )
    }
}
