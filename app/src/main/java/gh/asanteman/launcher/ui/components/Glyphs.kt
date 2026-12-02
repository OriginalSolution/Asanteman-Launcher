package gh.asanteman.launcher.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.R
import gh.asanteman.launcher.data.IconCache
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AppKey
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController
import gh.asanteman.launcher.ui.drag.DragOrigin
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import gh.asanteman.launcher.logic.AdinkraAssign
import gh.asanteman.launcher.ui.draw.LocalAdinkraFinish
import gh.asanteman.launcher.ui.draw.LocalCoinAdinkra
import gh.asanteman.launcher.ui.draw.drawAdinkra
import gh.asanteman.launcher.ui.draw.drawCoin
import gh.asanteman.launcher.ui.draw.drawDiscIcon
import gh.asanteman.launcher.ui.draw.drawable
import gh.asanteman.launcher.ui.draw.drawLineIcon
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlinx.coroutines.withTimeoutOrNull

enum class IconStyle { DISC, COIN, LINE }

@Composable
fun rememberAppIcon(key: AppKey): ImageBitmap? {
    val context = LocalContext.current
    var image by remember(key) { mutableStateOf(IconCache.peek(key)) }
    LaunchedEffect(key) {
        if (image != null) return@LaunchedEffect
        withFrameNanos { }
        image = IconCache.load(context, key)
    }
    return image
}

@Composable
private fun rememberCoinRim(): ImageBitmap {
    val context = LocalContext.current
    return remember {
        val drawable = androidx.core.content.ContextCompat.getDrawable(
            context,
            gh.asanteman.launcher.R.drawable.ornament_coin_rim,
        ) ?: return@remember ImageBitmap(1, 1)
        drawable.toBitmap(320, 320).asImageBitmap()
    }
}

fun monogram(label: String): String =
    label.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "•"

@Composable
fun AppGlyph(
    label: String,
    bitmap: ImageBitmap?,
    style: IconStyle,
    badge: Int,
    modifier: Modifier = Modifier,
    iconSize: Dp = 56.dp,
    packageName: String? = null,
    work: Boolean = false,
) {
    val useSymbol = LocalCoinAdinkra.current && packageName != null
    val finish = LocalAdinkraFinish.current
    val symbolPainter = if (useSymbol) {
        painterResource(AdinkraAssign.forPackage(packageName!!).drawable())
    } else {
        null
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) {
            val rim = if (style == IconStyle.COIN) rememberCoinRim() else null
            Canvas(Modifier.fillMaxSize()) {
                val face = if (symbolPainter != null) null else bitmap
                when (style) {
                    IconStyle.DISC -> drawDiscIcon(face)
                    IconStyle.COIN -> drawCoin(face, rim)
                    IconStyle.LINE -> drawLineIcon(face)
                }
                if (symbolPainter != null) drawAdinkra(symbolPainter, finish)
            }
            if (bitmap == null && symbolPainter == null && label.isNotEmpty()) {
                Text(
                    text = monogram(label),
                    color = if (style == IconStyle.COIN) Ashanti.GoldDeep else Ashanti.GoldBright,
                    fontSize = (iconSize.value * 0.34f).sp,
                )
            }
        }
        if (work) {
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 1.dp, start = 1.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Ashanti.GoldDeep),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "W", color = Ashanti.GoldBright, fontSize = 8.sp)
            }
        }
        if (badge > 0) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 1.dp, end = 1.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Ashanti.Gold),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (badge > 9) "9+" else badge.toString(),
                    color = Ashanti.Ink,
                    fontSize = 8.sp,
                )
            }
        }
    }
}

@Composable
fun HomeCell(
    app: InstalledApp?,
    globalIndex: Int,
    style: IconStyle,
    iconSize: Dp,
    badge: Int,
    drag: DragController,
    bounds: BoundsRegistry,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
    onDragFinished: () -> Unit,
    showLabel: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val coordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    DisposableEffect(globalIndex) {
        onDispose { bounds.home.remove(globalIndex) }
    }
    val highlighted = (drag.hovering as? gh.asanteman.launcher.ui.drag.DragTarget.Home)?.index == globalIndex
    Box(
        modifier
            .onGloballyPositioned { coords ->
                coordinates.value = coords
                bounds.home[globalIndex] = coords.boundsInWindow()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (highlighted) {
            Canvas(Modifier.size(iconSize + 14.dp)) {
                drawCircle(
                    color = Ashanti.GoldBright.copy(alpha = 0.9f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx()),
                )
            }
        }
        if (app != null) {
            val hidden = drag.key == app.key && drag.origin == DragOrigin.Home(globalIndex)
            AppIconButton(
                app = app,
                style = style,
                iconSize = iconSize,
                badge = badge,
                hidden = hidden,
                onLaunch = {
                    val rect = coordinates.value?.boundsInWindow() ?: Rect.Zero
                    onLaunch(app, rect)
                },
                onMenu = {
                    val rect = coordinates.value?.boundsInWindow() ?: Rect.Zero
                    onMenu(app, rect)
                },
                onDragStart = { window ->
                    drag.start(app.key, app.label, DragOrigin.Home(globalIndex), window)
                },
                onDrag = { window -> drag.moveTo(window, bounds.hit(window, drag.origin)) },
                onDragEnd = onDragFinished,
                onDragCancel = { drag.cancel() },
                coordinates = { coordinates.value },
                showLabel = showLabel,
            )
        }
    }
}

@Composable
fun DockSlot(
    app: InstalledApp?,
    slot: Int,
    style: IconStyle,
    badge: Int,
    drag: DragController,
    bounds: BoundsRegistry,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
    onDragFinished: () -> Unit,
    glyph: Dp = 34.dp,
    modifier: Modifier = Modifier,
) {
    val coordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    DisposableEffect(slot) {
        onDispose { bounds.dock.remove(slot) }
    }
    val highlighted = (drag.hovering as? gh.asanteman.launcher.ui.drag.DragTarget.Dock)?.slot == slot
    Box(
        modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                coordinates.value = coords
                bounds.dock[slot] = coords.boundsInWindow()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (app == null) {
            Canvas(Modifier.size(36.dp)) {
                drawCircle(
                    color = if (highlighted) Ashanti.GoldBright else Ashanti.Gold.copy(alpha = 0.7f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = if (highlighted) 2.dp.toPx() else 1.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4f, 4f)),
                    ),
                )
            }
        } else {
            val hidden = drag.key == app.key && drag.origin == DragOrigin.Dock(slot)
            AppIconButton(
                app = app,
                style = style,
                iconSize = glyph,
                badge = badge,
                hidden = hidden,
                showLabel = true,
                onLaunch = {
                    val rect = coordinates.value?.boundsInWindow() ?: Rect.Zero
                    onLaunch(app, rect)
                },
                onMenu = {
                    val rect = coordinates.value?.boundsInWindow() ?: Rect.Zero
                    onMenu(app, rect)
                },
                onDragStart = { window ->
                    drag.start(app.key, app.label, DragOrigin.Dock(slot), window)
                },
                onDrag = { window -> drag.moveTo(window, bounds.hit(window, drag.origin)) },
                onDragEnd = onDragFinished,
                onDragCancel = { drag.cancel() },
                coordinates = { coordinates.value },
            )
        }
    }
}

@Composable
private fun AppIconButton(
    app: InstalledApp,
    style: IconStyle,
    iconSize: Dp,
    badge: Int,
    hidden: Boolean,
    showLabel: Boolean = true,
    onLaunch: () -> Unit,
    onMenu: () -> Unit,
    onDragStart: (androidx.compose.ui.geometry.Offset) -> Unit,
    onDrag: (androidx.compose.ui.geometry.Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    coordinates: () -> LayoutCoordinates?,
) {
    val view = LocalView.current
    val description = app.label
    val bitmap = rememberAppIcon(app.key)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                role = Role.Button
                contentDescription = description
                onClick(description) { onLaunch(); true }
                onLongClick(description) { onMenu(); true }
            }
            .pointerInput(app.key) {
                detectTapLongPressOrDrag(
                    onTap = onLaunch,
                    onLongPress = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        onMenu()
                    },
                    onDragStart = { local ->
                        val window = coordinates()?.localToWindow(local)
                        if (window != null) onDragStart(window)
                    },
                    onDrag = { change ->
                        val window = coordinates()?.localToWindow(change.position)
                        if (window != null) {
                            onDrag(window)
                            change.consume()
                        }
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel,
                )
            },
    ) {
        val drawn = when (app.iconStyle) {
            "DISC" -> IconStyle.DISC
            "COIN" -> IconStyle.COIN
            "LINE" -> IconStyle.LINE
            else -> style
        }
        Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) {
            if (!hidden) {
                AppGlyph(
                    label = app.label,
                    bitmap = bitmap,
                    style = drawn,
                    badge = badge,
                    iconSize = iconSize,
                    packageName = app.key.packageName,
                    work = app.work,
                )
            }
        }
        if (showLabel) {
            Text(
                text = app.label,
                color = when (drawn) {
                    IconStyle.LINE -> Ashanti.GoldBright
                    else -> Ashanti.Gold
                }.copy(alpha = if (hidden) 0f else 0.92f),
                fontSize = 11.sp,
                fontFamily = FontFamily.Serif,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp, start = 1.dp, end = 1.dp),
            )
        }
    }
}

/**
 * One pointer stream so a still long-press opens the menu and a long-press
 * that then moves starts a drag. Two stacked detectors drop the still press.
 */
private suspend fun PointerInputScope.detectTapLongPressOrDrag(
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (PointerInputChange) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val pointerId = down.id
        val origin = down.position
        val slop = viewConfiguration.touchSlop
        var movedEarly = false
        var aborted = false
        val releasedEarly = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == pointerId }
                if (change == null || change.isConsumed) {
                    aborted = true
                    return@withTimeoutOrNull null
                }
                if (!change.pressed) return@withTimeoutOrNull change
                if ((change.position - origin).getDistance() > slop) {
                    movedEarly = true
                    return@withTimeoutOrNull null
                }
            }
            @Suppress("UNREACHABLE_CODE")
            null
        }
        if (movedEarly || aborted) return@awaitEachGesture
        if (releasedEarly != null) {
            onTap()
            return@awaitEachGesture
        }
        var dragging = false
        try {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == pointerId }
                if (change == null || !change.pressed) {
                    if (dragging) onDragEnd() else onLongPress()
                    return@awaitEachGesture
                }
                val traveled = (change.position - origin).getDistance()
                if (!dragging && traveled > slop) {
                    dragging = true
                    change.consume()
                    onDragStart(change.position)
                } else if (dragging) {
                    change.consume()
                    onDrag(change)
                }
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            if (dragging) onDragCancel()
            throw cancelled
        }
    }
}
