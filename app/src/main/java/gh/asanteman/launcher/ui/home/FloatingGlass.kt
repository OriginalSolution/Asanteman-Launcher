package gh.asanteman.launcher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.R
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.logic.GridLayout
import gh.asanteman.launcher.media.NowPlaying
import gh.asanteman.launcher.ui.components.DockBar
import gh.asanteman.launcher.ui.components.DockStyle
import gh.asanteman.launcher.ui.components.HomeGrid
import gh.asanteman.launcher.ui.components.IconStyle
import gh.asanteman.launcher.ui.components.PageMotion
import gh.asanteman.launcher.ui.components.SettingsButton
import gh.asanteman.launcher.ui.components.SwipeHint
import gh.asanteman.launcher.ui.components.ThemePager
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController
import gh.asanteman.launcher.ui.draw.drawNote
import gh.asanteman.launcher.ui.draw.drawPlay
import gh.asanteman.launcher.ui.draw.drawSearchGlyph
import gh.asanteman.launcher.ui.draw.drawSun
import gh.asanteman.launcher.ui.sensors.rememberTilt
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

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
    onDragFinished: () -> Unit,
) {
    val pages = GridLayout.pageCount(apps.size, columns, rows) + 1
    val tilt = rememberTilt(policy.tiltGain > 0f)
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.padding(end = 4.dp)) {
            SettingsButton(onSettings, Modifier.align(Alignment.CenterEnd))
        }
        ThemePager(
            pageCount = pages,
            dragActive = drag.active,
            policy = policy,
            resetSignal = resetSignal,
            motion = PageMotion.GLASS,
            modifier = Modifier.weight(1f),
        ) { page ->
            if (page == 0) {
                GlassDeck(
                    tilt = tilt,
                    gain = policy.tiltGain,
                    nowPlaying = nowPlaying,
                    onSearch = onOpenDrawer,
                    onTogglePlayback = onTogglePlayback,
                )
            } else {
                HomeGrid(
                    apps = apps,
                    page = page - 1,
                    columns = columns,
                    rows = rows,
                    iconSize = iconSize,
                    style = IconStyle.LINE,
                    drag = drag,
                    bounds = bounds,
                    badgeOf = badgeOf,
                    onLaunch = onLaunch,
                    onMenu = onMenu,
                    onDragFinished = onDragFinished,
                )
            }
        }
        SwipeHint({ onOpenDrawer("") })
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

@Composable
private fun GlassDeck(
    tilt: State<Offset>,
    gain: Float,
    nowPlaying: NowPlaying?,
    onSearch: (String) -> Unit,
    onTogglePlayback: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(
                tilt = tilt,
                gain = gain,
                depth = 1.3f,
                rotation = -5f,
                modifier = Modifier.weight(1.25f).height(168.dp),
            ) {
                ClockCard()
            }
            GlassCard(
                tilt = tilt,
                gain = gain,
                depth = 0.8f,
                rotation = 4f,
                modifier = Modifier.weight(0.9f).height(168.dp),
            ) {
                DateCard()
            }
        }
        GlassCard(
            tilt = tilt,
            gain = gain,
            depth = 1f,
            rotation = -1.5f,
            modifier = Modifier.fillMaxWidth(),
        ) {
            SearchCard(onSearch)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(
                tilt = tilt,
                gain = gain,
                depth = 1.15f,
                rotation = 3f,
                modifier = Modifier.weight(1.2f).height(148.dp),
            ) {
                MusicCard(nowPlaying, onTogglePlayback)
            }
            GlassCard(
                tilt = tilt,
                gain = gain,
                depth = 0.7f,
                rotation = -4f,
                modifier = Modifier.weight(0.85f).height(148.dp),
            ) {
                WeatherCard()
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
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .graphicsLayer {
                rotationZ = rotation
                if (gain > 0f) {
                    val sample = tilt.value
                    rotationY = sample.x * 9f * depth * gain
                    rotationX = -sample.y * 7f * depth * gain
                    translationX = sample.x * 14f * depth * gain
                    translationY = sample.y * 10f * depth * gain
                }
                cameraDistance = 16f * density
            }
            .clip(RoundedCornerShape(22.dp))
            .background(Ashanti.Glass.copy(alpha = 0.78f))
            .border(
                1.dp,
                Brush.linearGradient(listOf(Ashanti.GoldBright.copy(alpha = 0.9f), Ashanti.GoldDeep)),
                RoundedCornerShape(22.dp),
            )
            .padding(14.dp),
    ) {
        content()
    }
}

@Composable
private fun ClockCard() {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val time = remember(now) { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }
    Column {
        Text(stringResource(R.string.wordmark), color = Ashanti.GoldDim, fontSize = 11.sp, letterSpacing = 2.sp)
        Text(
            text = time,
            color = Ashanti.GoldBright,
            fontSize = 48.sp,
            fontWeight = FontWeight.Thin,
            letterSpacing = 1.sp,
        )
    }
}

@Composable
private fun DateCard() {
    val date = remember { LocalDate.now() }
    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
        Text(
            text = date.format(DateTimeFormatter.ofPattern("EEEE")),
            color = Ashanti.Gold,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
        )
        Text(
            text = date.format(DateTimeFormatter.ofPattern("d MMMM")),
            color = Ashanti.Ivory,
            fontSize = 20.sp,
            fontWeight = FontWeight.Light,
        )
        Canvas(Modifier.fillMaxWidth().height(8.dp)) {
            val stripe = size.width / 6f
            val colors = listOf(Ashanti.Gold, Ashanti.KenteRed, Ashanti.KenteGreen, Ashanti.GoldBright, Ashanti.GoldDeep, Ashanti.Ivory)
            colors.forEachIndexed { index, color ->
                drawRect(color, topLeft = androidx.compose.ui.geometry.Offset(index * stripe, 0f), size = androidx.compose.ui.geometry.Size(stripe, size.height))
            }
        }
    }
}

@Composable
private fun SearchCard(onSearch: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(22.dp)) { drawSearchGlyph() }
        BasicTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            textStyle = TextStyle(color = Ashanti.Ivory, fontSize = 16.sp),
            cursorBrush = SolidColor(Ashanti.Gold),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch(text) }),
            modifier = Modifier
                .weight(1f)
                .padding(start = 10.dp),
            decorationBox = { inner ->
                Box {
                    if (text.isEmpty()) {
                        Text(stringResource(R.string.search_apps), color = Ashanti.GoldDim, fontSize = 16.sp)
                    }
                    inner()
                }
            },
        )
    }
}

@Composable
private fun MusicCard(nowPlaying: NowPlaying?, onToggle: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(18.dp)) { drawNote() }
            Text(
                text = stringResource(R.string.music),
                color = Ashanti.Gold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
        Text(
            text = nowPlaying?.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.nothing_playing),
            color = Ashanti.Ivory,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = nowPlaying?.artist.orEmpty(),
                color = Ashanti.GoldDim,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (nowPlaying != null) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Ashanti.Gold)
                        .clickable(onClick = onToggle),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(16.dp)) { drawPlay(nowPlaying.playing) }
                }
            }
        }
    }
}

@Composable
private fun WeatherCard() {
    Column {
        Canvas(Modifier.size(28.dp)) { drawSun() }
        Text(stringResource(R.string.weather), color = Ashanti.GoldBright, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
        Text(stringResource(R.string.weather_placeholder), color = Ashanti.GoldDim, fontSize = 12.sp)
    }
}
