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
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController
import gh.asanteman.launcher.ui.theme.Ashanti

enum class DockStyle { BAR, PILL }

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
    val shape = if (style == DockStyle.PILL) RoundedCornerShape(999.dp) else RoundedCornerShape(22.dp)
    val barModifier = modifier
        .fillMaxWidth()
        .padding(horizontal = if (style == DockStyle.PILL) 28.dp else 14.dp, vertical = 6.dp)
        .height(68.dp)
        .clip(shape)
        .background(if (style == DockStyle.PILL) Ashanti.Glass else Ashanti.Panel)
        .border(1.dp, Ashanti.Gold.copy(alpha = if (style == DockStyle.BAR) 0.85f else 0.55f), shape)
    Box(barModifier, contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (slot in 0 until 5) {
                DockSlot(
                    app = slots.getOrNull(slot),
                    slot = slot,
                    style = iconStyle,
                    badge = slots.getOrNull(slot)?.let { badgeOf(it.key.packageName) } ?: 0,
                    drag = drag,
                    bounds = bounds,
                    onLaunch = onLaunch,
                    onMenu = onMenu,
                    onDragFinished = onDragFinished,
                )
            }
        }
    }
}
