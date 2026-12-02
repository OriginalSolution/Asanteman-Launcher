package gh.asanteman.launcher.ui.components

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import gh.asanteman.launcher.logic.AnimPolicy
import gh.asanteman.launcher.ui.anim.LocalEffectsReady
import gh.asanteman.launcher.ui.leaveEdgeForBackGesture
import kotlin.math.abs

enum class PageMotion { CYLINDER, GLASS, ROYAL }

@Composable
fun ThemePager(
    pageCount: Int,
    dragActive: Boolean,
    policy: AnimPolicy,
    resetSignal: Int,
    motion: PageMotion,
    modifier: Modifier = Modifier,
    pageContent: @Composable (page: Int) -> Unit,
) {
    val count = pageCount.coerceAtLeast(1)
    val effectsReady = LocalEffectsReady.current
    val state = rememberPagerState { count }
    LaunchedEffect(count) {
        val last = count - 1
        if (state.currentPage > last) state.scrollToPage(last)
    }
    LaunchedEffect(resetSignal) {
        if (resetSignal == 0) return@LaunchedEffect
        if (policy.off) state.scrollToPage(0) else state.animateScrollToPage(0)
    }
    Column(modifier.fillMaxSize()) {
        HorizontalPager(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .leaveEdgeForBackGesture(),
            beyondViewportPageCount = 1,
            userScrollEnabled = !dragActive,
        ) { page ->
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (policy.off) return@graphicsLayer
                        val offset = (state.currentPage - page) + state.currentPageOffsetFraction
                        val speed = abs(state.currentPageOffsetFraction)
                        val distance = abs(offset).coerceIn(0f, 1.5f)
                        when (motion) {
                            PageMotion.CYLINDER -> {
                                rotationY = offset * 46f
                                cameraDistance = 11f * density
                                translationX = offset * size.width * 0.16f
                                scaleX = (1f - distance * 0.05f) * (1f + speed * 0.04f)
                                scaleY = 1f - distance * 0.05f
                                alpha = (1f - distance * 0.25f).coerceIn(0.45f, 1f)
                                renderEffect = if (effectsReady && policy.blur && Build.VERSION.SDK_INT >= 31 && speed > 0.05f) {
                                    BlurEffect(speed * 16f, 0.6f, TileMode.Clamp)
                                } else {
                                    null
                                }
                            }
                            PageMotion.GLASS -> {
                                rotationY = offset * 14f
                                rotationZ = offset * 1.4f
                                cameraDistance = 18f * density
                                translationY = distance * 18f
                                alpha = (1f - distance * 0.22f).coerceIn(0.55f, 1f)
                            }
                            PageMotion.ROYAL -> {
                                rotationY = offset * 10f
                                cameraDistance = 16f * density
                                val settle = (1f - distance.coerceIn(0f, 1f))
                                scaleX = 0.90f + 0.10f * settle
                                scaleY = scaleX
                                alpha = (0.55f + 0.45f * settle).coerceIn(0.4f, 1f)
                            }
                        }
                    },
            ) {
                pageContent(page)
            }
        }
        PageDots(
            count = count,
            selected = state.currentPage,
            modifier = Modifier.padding(bottom = 4.dp),
        )
    }
}
