package gh.asanteman.launcher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.R
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.logic.GridLayout
import gh.asanteman.launcher.media.NowPlaying
import androidx.compose.ui.platform.LocalContext
import gh.asanteman.launcher.ui.StatusShade
import gh.asanteman.launcher.ui.components.DockBar
import gh.asanteman.launcher.ui.homeFieldGestures
import gh.asanteman.launcher.ui.leaveEdgeForBackGesture
import gh.asanteman.launcher.ui.components.DockStyle
import gh.asanteman.launcher.ui.components.HomeGrid
import gh.asanteman.launcher.ui.components.IconStyle
import gh.asanteman.launcher.ui.components.SettingsButton
import gh.asanteman.launcher.ui.components.Wordmark
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController
import gh.asanteman.launcher.ui.draw.drawPlay
import gh.asanteman.launcher.ui.draw.drawSearchGlyph
import gh.asanteman.launcher.ui.draw.drawSun
import gh.asanteman.launcher.ui.sensors.rememberTilt
import gh.asanteman.launcher.ui.theme.Ashanti
import gh.asanteman.launcher.ui.theme.Cinzel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

@Composable
fun FloatingGlassHome(
    apps: List<InstalledApp>,
    dock: List<InstalledApp?>,
    columns: Int,
    rows: Int,
    iconSize: Dp,
    policy: AnimPolicy,
    nowPlaying: NowPlaying?,
    drag: DragController,
    bounds: BoundsRegistry,
    resetSignal: Int,
    badgeOf: (String) -> Int,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
    onDockMenu: (InstalledApp, Rect) -> Unit,
    onOpenDrawer: (String) -> Unit,
    onSettings: () -> Unit,
    onTogglePlayback: () -> Unit,
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    onDragFinished: () -> Unit,
) {
    val context = LocalContext.current
    val showWallpaper = gh.asanteman.launcher.ui.LocalHomeWallpaper.current
    val pages = GridLayout.pageCount(apps.size, columns, rows) + 1
    val tilt = rememberTilt(policy.tiltGain > 0f)
    val pager = rememberPagerState { pages.coerceAtLeast(1) }
    LaunchedEffect(resetSignal) {
        if (resetSignal == 0) return@LaunchedEffect
        if (policy.off) pager.scrollToPage(0) else pager.animateScrollToPage(0)
    }
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_glass_kente),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = if (showWallpaper) 0.22f else 1f },
        )
        Canvas(Modifier.fillMaxSize()) {
            val step = 42.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(Color(0x33D4AF37), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = size.height * 0.55f
            while (y < size.height) {
                drawLine(Color(0x44E6C875), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step * 0.72f
            }
            if (!showWallpaper) {
                drawRect(Brush.verticalGradient(listOf(Color(0x66000000), Color(0x22000000), Color(0x99000000))))
            }
        }
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().padding(top = 2.dp)) {
                Wordmark(Modifier.align(Alignment.Center), size = 22.sp)
                SettingsButton(onSettings, Modifier.align(Alignment.CenterEnd))
            }
            HorizontalPager(
                state = pager,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .homeFieldGestures({ onOpenDrawer("") }) { StatusShade.expand(context) }
                    .leaveEdgeForBackGesture(),
                userScrollEnabled = !drag.active,
            ) { page ->
                if (page == 0) {
                    GlassDeck(tilt, policy.tiltGain, nowPlaying, onOpenDrawer, onTogglePlayback, onPrevious, onNext)
                } else {
                    HomeGrid(
                        apps = apps,
                        page = page - 1,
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
            DockBar(
                slots = dock,
                style = DockStyle.PILL,
                iconStyle = IconStyle.LINE,
                drag = drag,
                bounds = bounds,
                badgeOf = badgeOf,
                onLaunch = onLaunch,
                onMenu = onDockMenu,
                onDragFinished = onDragFinished,
            )
        }
    }
}

@Composable
private fun GlassDeck(
    tilt: State<Offset>,
    gain: Float,
    nowPlaying: NowPlaying?,
    onSearch: (String) -> Unit,
    onTogglePlayback: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp)) {
        val wide = maxWidth > 640.dp
        val board = maxWidth
        if (wide) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WeatherCard(tilt, gain, 0.8f, -4f, Modifier.fillMaxWidth().weight(1f))
                    CalendarCard(tilt, gain, 1f, 3f, Modifier.fillMaxWidth().weight(1.3f))
                }
                Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SearchCard(tilt, gain, onSearch, Modifier.fillMaxWidth().weight(0.7f))
                    NowPlayingCard(tilt, gain, nowPlaying, onTogglePlayback, onPrevious, onNext, Modifier.fillMaxWidth().weight(1f))
                }
            }
        } else {
            Box(Modifier.fillMaxSize()) {
                SearchCard(
                    tilt, gain, onSearch,
                    Modifier.align(Alignment.TopEnd).padding(top = 4.dp).width(board * 0.42f).height(board * 0.40f),
                )
                NowPlayingCard(
                    tilt, gain, nowPlaying, onTogglePlayback, onPrevious, onNext,
                    Modifier.align(Alignment.Center).padding(top = 8.dp).fillMaxWidth(0.96f).height(148.dp),
                )
                WeatherCard(
                    tilt, gain, 0.9f, -6f,
                    Modifier.align(Alignment.BottomStart).padding(bottom = 8.dp).width(board * 0.40f).height(148.dp),
                )
                CalendarCard(
                    tilt, gain, 1.1f, 4f,
                    Modifier.align(Alignment.BottomEnd).padding(bottom = 4.dp).width(board * 0.54f).height(168.dp),
                )
            }
        }
    }
}

@Composable
private fun GlassCard(
    tilt: State<Offset>,
    gain: Float,
    depth: Float,
    rotation: Float,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .graphicsLayer {
                rotationZ = rotation
                if (gain > 0f) {
                    val sample = tilt.value
                    rotationY = sample.x * 10f * depth * gain
                    rotationX = -sample.y * 8f * depth * gain
                    translationX = sample.x * 12f * depth * gain
                    translationY = sample.y * 8f * depth * gain
                }
                cameraDistance = 16f * density
                shadowElevation = 18.dp.toPx()
            }
            .shadow(16.dp, shape, ambientColor = Color(0xFFD4AF37), spotColor = Color.Black)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xE616120C), Color(0xF20C0A08))))
            .border(1.6.dp, Brush.linearGradient(listOf(Color(0xFFF8E7B0), Color(0xFF8C6420), Color(0xFFF0D48A))), shape)
            .padding(12.dp),
    ) { content() }
}

@Composable
private fun SearchCard(tilt: State<Offset>, gain: Float, onSearch: (String) -> Unit, modifier: Modifier) {
    var text by remember { mutableStateOf("") }
    GlassCard(tilt, gain, 0.7f, 7f, modifier) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Canvas(Modifier.size(54.dp)) { drawSearchGlyph() }
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = TextStyle(color = Ashanti.GoldBright, fontSize = 14.sp, textAlign = TextAlign.Center, fontFamily = Cinzel),
                cursorBrush = SolidColor(Ashanti.Gold),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch(text) }),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        if (text.isEmpty()) Text(stringResource(R.string.search_apps), color = Ashanti.GoldDim, fontSize = 13.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
                        inner()
                    }
                },
            )
        }
    }
}

@Composable
private fun NowPlayingCard(
    tilt: State<Offset>,
    gain: Float,
    nowPlaying: NowPlaying?,
    onToggle: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier,
) {
    var liked by remember { mutableStateOf(false) }
    GlassCard(tilt, gain, 1.2f, -2f, modifier) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(Ashanti.Gold).clickable(onClick = onToggle),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(24.dp)) { drawPlay(nowPlaying?.playing == true) }
                }
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TransportGlyph("prev", onPrevious)
                    TransportGlyph("next", onNext)
                    TransportGlyph(if (liked) "heart-on" else "heart", { liked = !liked })
                }
            }
            Column(Modifier.padding(start = 16.dp).weight(1f)) {
                Text(stringResource(R.string.now_playing), color = Ashanti.GoldBright, fontSize = 22.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
                Text(
                    nowPlaying?.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.nothing_playing),
                    color = Ashanti.Gold,
                    fontSize = 14.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                )
            }
        }
    }
}

@Composable
private fun TransportGlyph(kind: String, onClick: () -> Unit) {
    Canvas(
        Modifier.size(18.dp).clickable(onClick = onClick),
    ) {
        val gold = Ashanti.GoldBright
        when (kind) {
            "prev", "next" -> {
                val dir = if (kind == "next") 1f else -1f
                val mid = center
                drawLine(gold, Offset(mid.x - 5f * dir, mid.y - 7f), Offset(mid.x + 4f * dir, mid.y), strokeWidth = 2.2f)
                drawLine(gold, Offset(mid.x + 4f * dir, mid.y), Offset(mid.x - 5f * dir, mid.y + 7f), strokeWidth = 2.2f)
                drawLine(gold, Offset(mid.x + 6f * dir, mid.y - 7f), Offset(mid.x + 6f * dir, mid.y + 7f), strokeWidth = 2.2f)
            }
            else -> {
                val on = kind == "heart-on"
                drawCircle(if (on) Ashanti.Gold else Color.Transparent, radius = size.minDimension * 0.28f, center = center)
                drawCircle(Ashanti.GoldBright, radius = size.minDimension * 0.28f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(1.6f))
            }
        }
    }
}

@Composable
private fun WeatherCard(tilt: State<Offset>, gain: Float, depth: Float, rotation: Float, modifier: Modifier) {
    GlassCard(tilt, gain, depth, rotation, modifier) {
        Column(Modifier.fillMaxSize()) {
            Text(stringResource(R.string.weather_city), color = Ashanti.Gold, fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, letterSpacing = 1.sp)
            Text(stringResource(R.string.weather_temp), color = Ashanti.GoldBright, fontSize = 32.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(22.dp)) { drawSun() }
                Text(stringResource(R.string.weather_condition), color = Ashanti.GoldDim, fontSize = 12.sp, modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun CalendarCard(tilt: State<Offset>, gain: Float, depth: Float, rotation: Float, modifier: Modifier) {
    val today = remember { LocalDate.now() }
    val month = remember(today) { YearMonth.from(today) }
    GlassCard(tilt, gain, depth, rotation, modifier) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(month.month.getDisplayName(JavaTextStyle.FULL, Locale.getDefault()), color = Ashanti.GoldBright, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, fontSize = 16.sp)
                Text(month.year.toString(), color = Ashanti.Gold, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, fontSize = 16.sp)
            }
            val first = month.atDay(1).dayOfWeek.value % 7
            val days = month.lengthOfMonth()
            Column(Modifier.padding(top = 6.dp)) {
                var day = 1
                for (week in 0 until 6) {
                    if (day > days) break
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (col in 0 until 7) {
                            val index = week * 7 + col
                            val show = index >= first && day <= days
                            val value = if (show) day else 0
                            if (show) day++
                            val selected = value == today.dayOfMonth && month == YearMonth.from(today)
                            Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                                if (value > 0) {
                                    if (selected) {
                                        Box(Modifier.size(16.dp).clip(CircleShape).background(Color(0xFFB42318)))
                                    }
                                    Text(
                                        value.toString(),
                                        color = if (selected) Color.White else Ashanti.GoldBright,
                                        fontSize = 9.sp,
                                        fontFamily = Cinzel,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
