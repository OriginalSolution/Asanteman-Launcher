package gh.asanteman.launcher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.R
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.logic.GridLayout
import gh.asanteman.launcher.ui.components.DockBar
import gh.asanteman.launcher.ui.components.DockStyle
import gh.asanteman.launcher.ui.components.HomeGrid
import gh.asanteman.launcher.ui.components.IconStyle
import gh.asanteman.launcher.ui.components.SettingsButton
import gh.asanteman.launcher.ui.components.Wordmark
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlin.math.abs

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
    val faceColumns = columns.coerceIn(3, 5)
    val faceRows = rows.coerceIn(3, 4)
    val pages = GridLayout.pageCount(apps.size, faceColumns, faceRows)
    val pager = rememberPagerState { pages.coerceAtLeast(1) }
    LaunchedEffect(pages) {
        val last = (pages - 1).coerceAtLeast(0)
        if (pager.currentPage > last) pager.scrollToPage(last)
    }
    LaunchedEffect(resetSignal) {
        if (resetSignal == 0) return@LaunchedEffect
        if (policy.off) pager.scrollToPage(0) else pager.animateScrollToPage(0)
    }
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_cylinder_cloth),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp)) {
                Wordmark(Modifier.align(Alignment.Center), size = 26.sp)
                SettingsButton(onSettings, Modifier.align(Alignment.CenterEnd))
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Canvas(Modifier.fillMaxSize().padding(vertical = 10.dp)) {
                    val body = Rect(18.dp.toPx(), 18.dp.toPx(), size.width - 18.dp.toPx(), size.height - 18.dp.toPx())
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color(0x66110E0A),
                                Color(0x33181410),
                                Color(0x55110E0A),
                            ),
                        ),
                        topLeft = body.topLeft,
                        size = body.size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width * 0.42f, size.width * 0.42f),
                    )
                    drawOval(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFF6D8), Ashanti.Gold, Ashanti.GoldDeep)),
                        topLeft = androidx.compose.ui.geometry.Offset(4.dp.toPx(), 0f),
                        size = androidx.compose.ui.geometry.Size(size.width - 8.dp.toPx(), 36.dp.toPx()),
                        style = Stroke(width = 5.dp.toPx()),
                    )
                    drawOval(
                        brush = Brush.verticalGradient(listOf(Ashanti.GoldDeep, Color(0xFFFFF1C4), Ashanti.Gold)),
                        topLeft = androidx.compose.ui.geometry.Offset(4.dp.toPx(), size.height - 34.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(size.width - 8.dp.toPx(), 32.dp.toPx()),
                        style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawLine(
                        brush = Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent)),
                        start = androidx.compose.ui.geometry.Offset(size.width * 0.22f, 24.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height - 24.dp.toPx()),
                        strokeWidth = 10.dp.toPx(),
                    )
                }
                HorizontalPager(
                    state = pager,
                    modifier = Modifier.fillMaxSize().padding(vertical = 22.dp, horizontal = 10.dp),
                    contentPadding = PaddingValues(horizontal = 72.dp),
                    beyondViewportPageCount = 1,
                    userScrollEnabled = !drag.active,
                ) { page ->
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (policy.off) return@graphicsLayer
                                val offset = (pager.currentPage - page) + pager.currentPageOffsetFraction
                                val distance = abs(offset).coerceIn(0f, 1.4f)
                                rotationY = offset * 78f
                                cameraDistance = 6.2f * density
                                translationX = offset * size.width * 0.08f
                                scaleX = 1f - distance * 0.22f
                                scaleY = 1f - distance * 0.12f
                                alpha = (1f - distance * 0.55f).coerceIn(0.2f, 1f)
                            },
                    ) {
                        HomeGrid(
                            apps = apps,
                            page = page,
                            columns = faceColumns,
                            rows = faceRows,
                            iconSize = iconSize,
                            style = IconStyle.DISC,
                            drag = drag,
                            bounds = bounds,
                            badgeOf = badgeOf,
                            onLaunch = onLaunch,
                            onMenu = onMenu,
                            onDragFinished = onDragFinished,
                            edgeCurve = true,
                        )
                    }
                }
            }
            DockBar(
                slots = dock,
                style = DockStyle.RAIL,
                iconStyle = IconStyle.DISC,
                drag = drag,
                bounds = bounds,
                badgeOf = badgeOf,
                onLaunch = onLaunch,
                onMenu = onDockMenu,
                onDragFinished = onDragFinished,
                modifier = Modifier.pointerSwipeUp(onOpenDrawer),
            )
        }
    }
}

private fun Modifier.pointerSwipeUp(onOpen: () -> Unit): Modifier = pointerInput(onOpen) {
    var total = 0f
    detectVerticalDragGestures(
        onDragStart = { total = 0f },
        onVerticalDrag = { _, amount -> total += amount },
        onDragEnd = { if (total < -48.dp.toPx()) onOpen() },
    )
}
