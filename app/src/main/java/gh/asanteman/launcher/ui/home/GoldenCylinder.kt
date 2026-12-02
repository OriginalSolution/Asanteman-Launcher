package gh.asanteman.launcher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.R
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.logic.GridLayout
import gh.asanteman.launcher.ui.StatusShade
import gh.asanteman.launcher.ui.components.DockBar
import gh.asanteman.launcher.ui.homeFieldGestures
import gh.asanteman.launcher.ui.leaveEdgeForBackGesture
import gh.asanteman.launcher.ui.components.DockStyle
import gh.asanteman.launcher.ui.components.HomeCell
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
    val context = LocalContext.current
    val showWallpaper = gh.asanteman.launcher.ui.LocalHomeWallpaper.current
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
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = if (showWallpaper) 0.28f else 1f },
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
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .homeFieldGestures(onOpenDrawer) { StatusShade.expand(context) }
                    .leaveEdgeForBackGesture(),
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
                        brush = Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.7f), Color.Transparent)),
                        start = androidx.compose.ui.geometry.Offset(size.width * 0.34f, 18.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.34f, size.height - 18.dp.toPx()),
                        strokeWidth = 16.dp.toPx(),
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color(0xCC050403),
                                Color(0x22000000),
                                Color.Transparent,
                                Color(0x22000000),
                                Color(0xCC050403),
                            ),
                        ),
                    )
                }
                HorizontalPager(
                    state = pager,
                    modifier = Modifier.fillMaxSize().padding(vertical = 22.dp, horizontal = 10.dp).leaveEdgeForBackGesture(),
                    contentPadding = PaddingValues(horizontal = 0.dp),
                    beyondViewportPageCount = 1,
                    userScrollEnabled = !drag.active,
                ) { page ->
                    val shift = if (policy.off) 0f else (pager.currentPage - page) + pager.currentPageOffsetFraction
                    CylinderDrum(
                        apps = apps,
                        page = page,
                        columns = faceColumns,
                        rows = faceRows,
                        iconSize = iconSize,
                        shift = shift,
                        drag = drag,
                        bounds = bounds,
                        badgeOf = badgeOf,
                        onLaunch = onLaunch,
                        onMenu = onMenu,
                        onDragFinished = onDragFinished,
                    )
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

@Composable
private fun CylinderDrum(
    apps: List<InstalledApp>,
    page: Int,
    columns: Int,
    rows: Int,
    iconSize: Dp,
    shift: Float,
    drag: DragController,
    bounds: BoundsRegistry,
    badgeOf: (String) -> Int,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
    onDragFinished: () -> Unit,
) {
    val slots = (0 until columns).map { page to it }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columnWidth = maxWidth / columns
        slots.forEach { (sourcePage, sourceColumn) ->
            val visual = if (sourcePage < page) -1 else if (sourcePage > page) columns else sourceColumn
            val center = (columns - 1) / 2f
            val angle = (visual - center) * 48f + shift * 18f
            if (abs(angle) > 86f) return@forEach
            Column(
                Modifier
                    .align(Alignment.Center)
                    .width(columnWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        rotationY = angle
                        cameraDistance = 5.5f * density
                        val radians = Math.toRadians(angle.toDouble())
                        val facing = kotlin.math.cos(radians).toFloat().coerceIn(0f, 1f)
                        val falloff = facing * facing
                        val along = kotlin.math.sin(radians).toFloat()
                        scaleX = 0.22f + 0.78f * falloff
                        scaleY = 0.55f + 0.45f * falloff
                        alpha = 0.08f + 0.92f * falloff
                        translationX = along * size.width * 1.25f
                    },
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                for (row in 0 until rows) {
                    val global = sourcePage * columns * rows + row * columns + sourceColumn
                    HomeCell(
                        app = apps.getOrNull(global),
                        globalIndex = global,
                        style = IconStyle.DISC,
                        iconSize = iconSize,
                        badge = apps.getOrNull(global)?.let { badgeOf(it.key.packageName) } ?: 0,
                        drag = drag,
                        bounds = bounds,
                        onLaunch = onLaunch,
                        onMenu = onMenu,
                        onDragFinished = onDragFinished,
                        showLabel = true,
                    )
                }
            }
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
