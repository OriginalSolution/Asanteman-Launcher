package gh.asanteman.launcher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.R
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.ui.draw.drawPetal
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlin.math.roundToInt

data class MenuAction(val label: String, val onClick: () -> Unit)

@Composable
fun ActionMenu(
    anchor: Rect,
    rootOrigin: Offset,
    rootSize: IntSize,
    lotus: Boolean,
    policy: AnimPolicy,
    actions: List<MenuAction>,
    onDismiss: () -> Unit,
) {
    Box(Modifier.fillMaxSize().clickable(onClick = onDismiss)) {
        if (lotus) {
            LotusActions(anchor, rootOrigin, policy, actions)
        } else {
            CardActions(anchor, rootOrigin, rootSize, policy, actions)
        }
    }
}

@Composable
private fun LotusActions(
    anchor: Rect,
    rootOrigin: Offset,
    policy: AnimPolicy,
    actions: List<MenuAction>,
) {
    val progress = remember { Animatable(if (policy.off) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!policy.off) {
            progress.animateTo(1f, tween((420 * policy.scale).toInt().coerceAtLeast(1)))
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, bottom = 12.dp)
            .graphicsLayer {
                val fraction = progress.value
                alpha = fraction
                translationY = (1f - fraction) * 80.dp.toPx()
            },
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(gh.asanteman.launcher.R.drawable.ornament_lotus_top),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(72.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.FillWidth,
        )
        Row(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(androidx.compose.ui.graphics.Color(0xFFF6E3A1), Ashanti.Gold, Ashanti.GoldDeep, Ashanti.GoldBright),
                    ),
                    RoundedCornerShape(999.dp),
                )
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            actions.forEachIndexed { index, action ->
                if (index > 0) {
                    Box(Modifier.width(1.dp).height(22.dp).background(Ashanti.GoldDeep.copy(alpha = 0.7f)))
                }
                Text(
                    text = action.label,
                    color = Ashanti.Ink,
                    fontSize = 13.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).clickable(onClick = action.onClick).padding(vertical = 8.dp),
                )
            }
        }
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(gh.asanteman.launcher.R.drawable.ornament_lotus_bottom),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(96.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.FillWidth,
        )
    }
}

@Composable
private fun CardActions(
    anchor: Rect,
    rootOrigin: Offset,
    rootSize: IntSize,
    policy: AnimPolicy,
    actions: List<MenuAction>,
) {
    val progress = remember { Animatable(if (policy.off) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!policy.off) progress.animateTo(1f, tween((240 * policy.scale).toInt().coerceAtLeast(1)))
    }
    val menuWidth = 210.dp
    val rowHeight = 48.dp
    Column(
        Modifier
            .offset {
                val widthPx = menuWidth.toPx()
                val heightPx = rowHeight.toPx() * actions.size
                val rawX = anchor.center.x - rootOrigin.x - widthPx / 2f
                val maxX = (rootSize.width - widthPx - 12.dp.toPx()).coerceAtLeast(12.dp.toPx())
                val x = rawX.coerceIn(12.dp.toPx(), maxX)
                val below = anchor.bottom - rootOrigin.y + 8.dp.toPx()
                val y = if (below + heightPx > rootSize.height - 12.dp.toPx()) {
                    (anchor.top - rootOrigin.y - heightPx - 8.dp.toPx()).coerceAtLeast(12.dp.toPx())
                } else {
                    below
                }
                IntOffset(x.roundToInt(), y.roundToInt())
            }
            .width(menuWidth)
            .graphicsLayer {
                val fraction = progress.value
                alpha = fraction
                scaleX = 0.94f + 0.06f * fraction
                scaleY = scaleX
            }
            .background(Ashanti.Glass, RoundedCornerShape(18.dp))
            .border(1.dp, Ashanti.Gold.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
    ) {
        actions.forEach { action ->
            Text(
                text = action.label,
                color = Ashanti.Ivory,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = action.onClick)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}

@Composable
fun menuLabels(
    showRemoveHome: Boolean,
    showRemoveDock: Boolean,
): List<Int> {
    val labels = mutableListOf(R.string.app_info, R.string.uninstall, R.string.add_to_home)
    if (showRemoveHome) labels += R.string.remove_from_home
    if (showRemoveDock) labels += R.string.remove_from_dock
    return labels
}
