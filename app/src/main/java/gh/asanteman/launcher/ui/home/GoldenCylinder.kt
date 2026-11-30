package gh.asanteman.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
import gh.asanteman.launcher.ui.theme.Ashanti

@Composable
fun GoldenCylinderHome(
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
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
            Wordmark(Modifier.padding(start = 12.dp, top = 8.dp))
            SettingsButton(onSettings, Modifier.align(androidx.compose.ui.Alignment.CenterEnd))
        }
        ThemePager(
            pageCount = pages,
            dragActive = drag.active,
            policy = policy,
            resetSignal = resetSignal,
            motion = PageMotion.CYLINDER,
            modifier = Modifier.weight(1f),
        ) { page ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Ashanti.Panel)
                    .border(1.dp, Ashanti.Gold.copy(alpha = 0.55f), RoundedCornerShape(28.dp)),
            ) {
                HomeGrid(
                    apps = apps,
                    page = page,
                    columns = columns,
                    rows = rows,
                    iconSize = iconSize,
                    style = IconStyle.DISC,
                    drag = drag,
                    bounds = bounds,
                    badgeOf = badgeOf,
                    onLaunch = onLaunch,
                    onMenu = onMenu,
                    onDragFinished = onDragFinished,
                )
            }
        }
        SwipeHint(onOpenDrawer)
        DockBar(
            slots = dock,
            style = DockStyle.BAR,
            iconStyle = IconStyle.DISC,
            drag = drag,
            bounds = bounds,
            badgeOf = badgeOf,
            onLaunch = onLaunch,
            onMenu = onDockMenu,
            onDragFinished = onDragFinished,
        )
    }
}
