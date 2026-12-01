package gh.asanteman.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.HomeLayout
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController
import gh.asanteman.launcher.ui.theme.Ashanti

enum class DockStyle { BAR, PILL, RAIL, COINS }

@Composable
fun DockBar(
    slots: List<InstalledApp?>,
    style: DockStyle,
    iconStyle: IconStyle,
    drag: DragController,
    bounds: BoundsRegistry,
    badgeOf: (String) -> Int,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
    onDragFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = if (style == DockStyle.PILL) RoundedCornerShape(999.dp) else RoundedCornerShape(8.dp)
    val glyph = when (style) {
        DockStyle.RAIL -> 30.dp
        DockStyle.COINS -> 36.dp
        DockStyle.BAR -> 22.dp
        DockStyle.PILL -> 34.dp
    }
    if (style == DockStyle.RAIL || style == DockStyle.COINS) {
        androidx.compose.foundation.layout.Column(
            modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                for (slot in 0 until HomeLayout.DOCK_SLOTS) {
                    DockSlot(
                        modifier = Modifier.weight(1f),
                        app = slots.getOrNull(slot),
                        slot = slot,
                        style = iconStyle,
                        badge = slots.getOrNull(slot)?.let { badgeOf(it.key.packageName) } ?: 0,
                        drag = drag,
                        bounds = bounds,
                        onLaunch = onLaunch,
                        onMenu = onMenu,
                        onDragFinished = onDragFinished,
                        glyph = glyph,
                    )
                }
            }
            if (style == DockStyle.RAIL) Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
                    .height(11.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFFFFF1C9),
                                androidx.compose.ui.graphics.Color(0xFFE2C074),
                                androidx.compose.ui.graphics.Color(0xFF8A6420),
                                androidx.compose.ui.graphics.Color(0xFFF0D48A),
                            ),
                        ),
                    ),
            )
        }
        return
    }
    val barModifier = modifier
        .fillMaxWidth()
        .padding(horizontal = if (style == DockStyle.PILL) 8.dp else 12.dp, vertical = 6.dp)
        .clip(shape)
        .background(
            if (style == DockStyle.PILL) {
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(androidx.compose.ui.graphics.Color(0xF014100C), androidx.compose.ui.graphics.Color(0xF0070605)),
                )
            } else {
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(
                        androidx.compose.ui.graphics.Color(0xFFF3E2B0),
                        androidx.compose.ui.graphics.Color(0xFFD7B45A),
                        androidx.compose.ui.graphics.Color(0xFF8C6420),
                        androidx.compose.ui.graphics.Color(0xFFE6C98A),
                    ),
                )
            },
        )
        .border(
            if (style == DockStyle.PILL) 1.4.dp else 0.dp,
            androidx.compose.ui.graphics.Brush.verticalGradient(
                listOf(Ashanti.GoldBright, Ashanti.GoldDeep),
            ),
            shape,
        )
    Box(barModifier, contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (slot in 0 until HomeLayout.DOCK_SLOTS) {
                DockSlot(
                    modifier = Modifier.weight(1f),
                    app = slots.getOrNull(slot),
                    slot = slot,
                    style = iconStyle,
                    badge = slots.getOrNull(slot)?.let { badgeOf(it.key.packageName) } ?: 0,
                    drag = drag,
                    bounds = bounds,
                    onLaunch = onLaunch,
                    onMenu = onMenu,
                    onDragFinished = onDragFinished,
                    glyph = glyph,
                )
            }
        }
    }
}
