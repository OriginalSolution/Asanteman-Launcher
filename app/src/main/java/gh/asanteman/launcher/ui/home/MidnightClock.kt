package gh.asanteman.launcher.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.tween
import gh.asanteman.launcher.data.InstalledApp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.logic.clockReading
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import gh.asanteman.launcher.R
import androidx.compose.ui.platform.LocalContext
import gh.asanteman.launcher.ui.StatusShade
import gh.asanteman.launcher.ui.components.DockBar
import gh.asanteman.launcher.ui.homeFieldGestures
import gh.asanteman.launcher.ui.components.Wordmark
import gh.asanteman.launcher.ui.components.DockStyle
import gh.asanteman.launcher.ui.components.IconStyle
import gh.asanteman.launcher.ui.components.SettingsButton
import gh.asanteman.launcher.ui.components.SwipeHint
import gh.asanteman.launcher.ui.drag.BoundsRegistry
import gh.asanteman.launcher.ui.drag.DragController
import gh.asanteman.launcher.ui.draw.drawMorphClock
import gh.asanteman.launcher.ui.theme.Ashanti
import kotlinx.coroutines.isActive
import java.util.Calendar

@Composable
fun MidnightClockHome(
    dock: List<InstalledApp?>,
    policy: AnimPolicy,
    drag: DragController,
    bounds: BoundsRegistry,
    drawerProgress: Animatable<Float, AnimationVector1D>,
    badgeOf: (String) -> Int,
    onLaunch: (InstalledApp, Rect) -> Unit,
    onMenu: (InstalledApp, Rect) -> Unit,
    onOpenDrawer: () -> Unit,
    onSettings: () -> Unit,
    onDragFinished: () -> Unit,
    use24Hour: Boolean = true,
) {
    val context = LocalContext.current
    Box(
        Modifier
            .fillMaxSize()
            .background(
                if (gh.asanteman.launcher.ui.LocalHomeWallpaper.current) {
                    androidx.compose.ui.graphics.Color.Transparent
                } else {
                    androidx.compose.ui.graphics.Color.Black
                },
            )
            .graphicsLayer { translationY = drawerProgress.value * 18.dp.toPx() },
    ) {
        if (!gh.asanteman.launcher.ui.LocalHomeWallpaper.current) {
            Image(
                painter = painterResource(R.drawable.bg_midnight_skyline),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 78.dp),
            )
        }
        SettingsButton(
            onClick = onSettings,
            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Wordmark(Modifier.padding(top = 8.dp), size = 22.sp)
            MorphClock(
                policy = policy,
                use24Hour = use24Hour,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
                    .height(168.dp)
                    .homeFieldGestures(onOpenDrawer) { StatusShade.expand(context) },
            )
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .homeFieldGestures(onOpenDrawer) { StatusShade.expand(context) },
            )
            SwipeHint(onOpenDrawer, subtle = true, modifier = Modifier.padding(bottom = 2.dp))
            DockBar(
                slots = dock,
                style = DockStyle.PILL,
                iconStyle = IconStyle.LINE,
                drag = drag,
                bounds = bounds,
                badgeOf = badgeOf,
                onLaunch = onLaunch,
                onMenu = onMenu,
                onDragFinished = onDragFinished,
            )
        }
    }
}

@Composable
private fun MorphClock(policy: AnimPolicy, use24Hour: Boolean, modifier: Modifier = Modifier) {
    val morph = remember { Animatable(1f) }
    var fromDigits by remember { mutableStateOf("0000") }
    var toDigits by remember { mutableStateOf("0000") }
    var suffix by remember { mutableStateOf("") }
    var frame by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(policy.off, use24Hour) {
        var lastMinute = -1L
        while (isActive) {
            val now = System.currentTimeMillis()
            frame = now
            val minute = now / 60_000L
            if (minute != lastMinute) {
                val calendar = Calendar.getInstance().apply { timeInMillis = now }
                val reading = clockReading(
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    use24Hour,
                )
                suffix = reading.suffix
                if (lastMinute < 0 || policy.off) {
                    fromDigits = reading.digits
                    toDigits = reading.digits
                    morph.snapTo(1f)
                } else {
                    fromDigits = toDigits
                    toDigits = reading.digits
                    morph.snapTo(0f)
                    morph.animateTo(1f, tween((760 * policy.scale).toInt().coerceAtLeast(1)))
                }
                lastMinute = minute
            }
            if (policy.off) kotlinx.coroutines.delay(1000) else withFrameNanos { frame = System.currentTimeMillis() }
        }
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
            drawMorphClock(
                fromDigits = fromDigits,
                toDigits = toDigits,
                fraction = morph.value,
                suffix = suffix,
                millis = frame,
                animateColon = !policy.off,
            )
        }
        if (suffix.isNotEmpty()) {
            Text(
                text = suffix,
                color = Ashanti.Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 3.sp,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 8.dp),
            )
        }
    }
}
