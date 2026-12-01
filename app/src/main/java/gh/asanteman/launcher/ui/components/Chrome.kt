package gh.asanteman.launcher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.R
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.ui.draw.drawChevron
import gh.asanteman.launcher.ui.systemBarPadding
import gh.asanteman.launcher.ui.draw.drawMark
import gh.asanteman.launcher.ui.theme.Ashanti

@Composable
fun SettingsButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.settings)
    Box(
        modifier
            .size(42.dp)
            .semantics { contentDescription = label }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(22.dp)) { drawMark() }
    }
}

@Composable
fun SwipeHint(onOpen: () -> Unit, modifier: Modifier = Modifier, subtle: Boolean = false) {
    Column(
        modifier
            .fillMaxWidth()
            .pointerInput(onOpen) {
                var total = 0f
                detectVerticalDragGestures(
                    onDragStart = { total = 0f },
                    onVerticalDrag = { change, amount ->
                        total += amount
                        if (amount < 0f) change.consume()
                    },
                    onDragEnd = {
                        if (total < -48.dp.toPx()) onOpen()
                    },
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.size(if (subtle) 18.dp else 28.dp, if (subtle) 8.dp else 12.dp)) { drawChevron() }
        if (!subtle) {
            Text(
                text = stringResource(R.string.swipe_up),
                color = Ashanti.GoldDim,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
            )
        }
    }
}

@Composable
fun PageDots(count: Int, selected: Int, modifier: Modifier = Modifier) {
    if (count <= 1) return
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        for (index in 0 until count) {
            val active = index == selected
            Box(
                Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (active) 7.dp else 5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(if (active) Ashanti.GoldBright else Ashanti.GoldDim.copy(alpha = 0.7f)),
            )
        }
    }
}

@Composable
fun Wordmark(modifier: Modifier = Modifier, size: androidx.compose.ui.unit.TextUnit = 28.sp) {
    Text(
        text = stringResource(R.string.app_name),
        color = Ashanti.GoldBright,
        fontSize = size,
        fontFamily = gh.asanteman.launcher.ui.theme.Cinzel,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.5.sp,
        modifier = modifier,
    )
}

@Composable
fun AppDrawer(
    apps: List<InstalledApp>,
    query: String,
    onQuery: (String) -> Unit,
    progress: Animatable<Float, AnimationVector1D>,
    policy: AnimPolicy,
    style: IconStyle,
    badgeOf: (String) -> Int,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
    onSettings: () -> Unit,
) {
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = (1f - progress.value) * size.height
            }
            .background(Ashanti.Ink)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            },
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarPadding()
                .windowInsetsPadding(WindowInsets.ime)
                .padding(top = 8.dp),
        ) {
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = TextStyle(color = Ashanti.Ivory, fontSize = 16.sp),
                cursorBrush = SolidColor(Ashanti.Gold),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions.Default,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Ashanti.Black)
                    .border(1.dp, Ashanti.Gold.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) {
                            Text(stringResource(R.string.search_apps), color = Ashanti.GoldDim, fontSize = 16.sp)
                        }
                        inner()
                    }
                },
            )
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.no_matches), color = Ashanti.GoldDim)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(88.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                ) {
                    itemsIndexed(filtered, key = { _, app -> app.key.id }) { index, app ->
                        DrawerIcon(
                            app = app,
                            index = index,
                            progress = progress,
                            policy = policy,
                            style = style,
                            badge = badgeOf(app.key.packageName),
                            onLaunch = onLaunch,
                            onMenu = onMenu,
                        )
                    }
                }
            }
            Text(
                text = stringResource(R.string.settings),
                color = Ashanti.Gold,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSettings)
                    .padding(16.dp),
                fontSize = 14.sp,
                letterSpacing = 1.sp,
            )
        }
    }
}

@Composable
private fun DrawerIcon(
    app: InstalledApp,
    index: Int,
    progress: Animatable<Float, AnimationVector1D>,
    policy: AnimPolicy,
    style: IconStyle,
    badge: Int,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
) {
    val bitmap = rememberAppIcon(app.key)
    val coordinates = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(vertical = 8.dp)
            .onGloballyPositioned { coordinates.value = it }
            .graphicsLayer {
                val fraction = progress.value
                val threshold = index.coerceAtMost(18) / 24f
                val local = if (policy.off) 1f else ((fraction - threshold) / 0.4f).coerceIn(0f, 1f)
                alpha = local
                translationY = (1f - local) * 28.dp.toPx()
            }
            .pointerInput(app.key) {
                detectTapGestures(
                    onTap = {
                        val rect = coordinates.value?.boundsInWindow() ?: Rect.Zero
                        onLaunch(app, rect)
                    },
                    onLongPress = {
                        val rect = coordinates.value?.boundsInWindow() ?: Rect.Zero
                        onMenu(app, rect)
                    },
                )
            },
    ) {
        AppGlyph(
            label = app.label,
            bitmap = bitmap,
            style = style,
            badge = badge,
            iconSize = 52.dp,
        )
        Row(
            Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(14.dp)
                        .clip(CircleShape),
                )
            }
            Text(
                text = app.label,
                color = Ashanti.GoldBright.copy(alpha = 0.92f),
                fontSize = 11.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
