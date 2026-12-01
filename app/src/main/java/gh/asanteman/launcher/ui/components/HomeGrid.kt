package gh.asanteman.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController

@Composable
fun HomeGrid(
    apps: List<InstalledApp>,
    page: Int,
    columns: Int,
    rows: Int,
    iconSize: Dp,
    style: IconStyle,
    drag: DragController,
    bounds: BoundsRegistry,
    badgeOf: (String) -> Int,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
    onDragFinished: () -> Unit,
    showLabel: Boolean = true,
    edgeCurve: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val pageSize = columns * rows
    Column(
        modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        for (row in 0 until rows) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (column in 0 until columns) {
                    val local = row * columns + column
                    val global = page * pageSize + local
                    val edge = if (!edgeCurve || columns <= 1) 0f else (column.toFloat() / (columns - 1) - 0.5f) * 2f
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                if (edge == 0f) return@graphicsLayer
                                rotationY = -edge * 34f
                                cameraDistance = 12f * density
                                val falloff = kotlin.math.abs(edge)
                                scaleX = 1f - falloff * 0.16f
                                scaleY = scaleX
                                alpha = 1f - falloff * 0.28f
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        val app = apps.getOrNull(global)
                        HomeCell(
                            app = app,
                            globalIndex = global,
                            style = style,
                            iconSize = iconSize,
                            badge = if (app == null) 0 else badgeOf(app.key.packageName),
                            drag = drag,
                            bounds = bounds,
                            onLaunch = onLaunch,
                            onMenu = onMenu,
                            onDragFinished = onDragFinished,
                            showLabel = showLabel,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}
