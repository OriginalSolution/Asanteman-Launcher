package gh.asanteman.launcher.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import gh.asanteman.launcher.R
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
import androidx.compose.ui.platform.LocalContext
import gh.asanteman.launcher.ui.StatusShade
import gh.asanteman.launcher.ui.components.DockBar
import gh.asanteman.launcher.ui.homeFieldGestures
import gh.asanteman.launcher.ui.leaveEdgeForBackGesture
import gh.asanteman.launcher.ui.components.DockStyle
import gh.asanteman.launcher.ui.components.HomeGrid
import gh.asanteman.launcher.ui.components.IconStyle
import gh.asanteman.launcher.ui.components.PageMotion
import gh.asanteman.launcher.ui.components.SettingsButton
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
    val context = LocalContext.current
    val pages = GridLayout.pageCount(apps.size, columns, rows)
    Box(
        Modifier.fillMaxSize().background(
            if (gh.asanteman.launcher.ui.LocalHomeWallpaper.current) Color.Transparent else Color.Black,
        ),
    ) {
        if (!policy.off) {
            gh.asanteman.launcher.ui.anim.AmbientMotes(enabled = true, modifier = Modifier.fillMaxSize())
        }
        Column(Modifier.fillMaxSize()) {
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
            modifier = Modifier
                .weight(1f)
                .homeFieldGestures(onOpenDrawer) { StatusShade.expand(context) }
                .leaveEdgeForBackGesture(),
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
                showLabel = true,
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .pointerInput(onOpenDrawer) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragStart = { total = 0f },
                        onVerticalDrag = { _, amount -> total += amount },
                        onDragEnd = { if (total < -48.dp.toPx()) onOpenDrawer() },
                    )
                },
        ) {
            Image(
                painter = painterResource(R.drawable.ornament_lotus_top),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(70.dp),
                contentScale = ContentScale.FillWidth,
            )
            Image(
                painter = painterResource(R.drawable.ornament_lotus_bottom),
                contentDescription = null,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(110.dp),
                contentScale = ContentScale.FillWidth,
            )
            DockBar(
                slots = dock,
                style = DockStyle.COINS,
                iconStyle = IconStyle.COIN,
                drag = drag,
                bounds = bounds,
                badgeOf = badgeOf,
                onLaunch = onLaunch,
                onMenu = onDockMenu,
                onDragFinished = onDragFinished,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp),
            )
        }
        }
    }
}
