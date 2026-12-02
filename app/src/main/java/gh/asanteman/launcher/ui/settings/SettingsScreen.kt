package gh.asanteman.launcher.ui.settings

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gh.asanteman.launcher.BuildConfig
import gh.asanteman.launcher.R
import gh.asanteman.launcher.logic.AnimIntensity
import gh.asanteman.launcher.logic.GridDensity
import gh.asanteman.launcher.logic.IconSize
import gh.asanteman.launcher.logic.LauncherSettings
import gh.asanteman.launcher.logic.ThemeId
import gh.asanteman.launcher.ui.systemBarPadding
import gh.asanteman.launcher.ui.theme.Ashanti

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    systemScale: Float,
    isDefault: Boolean,
    onTheme: (ThemeId) -> Unit,
    onIconSize: (IconSize) -> Unit,
    onGrid: (GridDensity) -> Unit,
    onAnimation: (AnimIntensity) -> Unit,
    onBadges: (Boolean) -> Unit,
    onClock24: (Boolean) -> Unit,
    onCoinAdinkra: (Boolean) -> Unit,
    onChangeWallpaper: () -> Unit,
    onShowWallpaper: (Boolean) -> Unit,
    onRequestHome: () -> Unit,
    onClose: () -> Unit,
    lastCrash: String? = null,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Ashanti.Ink.copy(alpha = 0.94f))
            .pointerInput(Unit) { detectTapGestures(onTap = {}) },
    ) {
    Column(
        Modifier
            .fillMaxSize()
            .systemBarPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.settings_title), color = Ashanti.GoldBright, fontSize = 28.sp, fontWeight = FontWeight.Light)
            Text(
                text = stringResource(R.string.done),
                color = Ashanti.Gold,
                modifier = Modifier.clickable(onClick = onClose).padding(8.dp),
            )
        }
        Text(stringResource(R.string.settings_live), color = Ashanti.GoldDim, fontSize = 13.sp, modifier = Modifier.padding(bottom = 18.dp))

        Section(stringResource(R.string.section_appearance))
        Text(stringResource(R.string.theme), color = Ashanti.Ivory, modifier = Modifier.padding(bottom = 8.dp))
        ThemeId.entries.forEach { theme ->
            ThemeRow(theme, selected = settings.theme == theme, onClick = { onTheme(theme) })
        }
        SpacerLabel(stringResource(R.string.icon_size))
        Segmented(
            options = listOf(
                IconSize.SMALL to stringResource(R.string.size_small),
                IconSize.MEDIUM to stringResource(R.string.size_medium),
                IconSize.LARGE to stringResource(R.string.size_large),
            ),
            selected = settings.iconSize,
            onSelect = onIconSize,
        )
        SpacerLabel(stringResource(R.string.grid_size))
        Segmented(
            options = listOf(
                GridDensity.COMPACT to stringResource(R.string.grid_compact),
                GridDensity.REGULAR to stringResource(R.string.grid_regular),
                GridDensity.LARGE to stringResource(R.string.grid_large),
            ),
            selected = settings.grid,
            onSelect = onGrid,
        )
        SpacerLabel(stringResource(R.string.animation))
        Segmented(
            options = listOf(
                AnimIntensity.FULL to stringResource(R.string.anim_full),
                AnimIntensity.REDUCED to stringResource(R.string.anim_reduced),
                AnimIntensity.OFF to stringResource(R.string.anim_off),
            ),
            selected = settings.animation,
            onSelect = onAnimation,
        )
        if (systemScale <= 0f) {
            Text(
                text = stringResource(R.string.system_animations_off),
                color = Ashanti.Gold,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        SpacerLabel(stringResource(R.string.clock_24))
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(stringResource(R.string.clock_24), color = Ashanti.Ivory)
                Text(stringResource(R.string.clock_24_body), color = Ashanti.GoldDim, fontSize = 12.sp)
            }
            Switch(
                checked = settings.clock24,
                onCheckedChange = onClock24,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Ashanti.GoldBright,
                    checkedTrackColor = Ashanti.GoldDeep,
                    uncheckedThumbColor = Ashanti.GoldDim,
                    uncheckedTrackColor = Ashanti.Black,
                    uncheckedBorderColor = Ashanti.GoldDim,
                ),
            )
        }

        SpacerLabel(stringResource(R.string.coin_style))
        Segmented(
            options = listOf(
                true to stringResource(R.string.coin_adinkra),
                false to stringResource(R.string.coin_icons),
            ),
            selected = settings.coinAdinkra,
            onSelect = onCoinAdinkra,
        )

        SpacerLabel(stringResource(R.string.change_wallpaper))
        Text(
            text = stringResource(R.string.change_wallpaper),
            color = Ashanti.GoldBright,
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .border(1.dp, Ashanti.Gold, RoundedCornerShape(999.dp))
                .clickable(onClick = onChangeWallpaper)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(stringResource(R.string.show_wallpaper), color = Ashanti.Ivory)
                Text(stringResource(R.string.show_wallpaper_body), color = Ashanti.GoldDim, fontSize = 12.sp)
            }
            Switch(
                checked = settings.showWallpaper,
                onCheckedChange = onShowWallpaper,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Ashanti.GoldBright,
                    checkedTrackColor = Ashanti.GoldDeep,
                    uncheckedThumbColor = Ashanti.GoldDim,
                    uncheckedTrackColor = Ashanti.Black,
                    uncheckedBorderColor = Ashanti.GoldDim,
                ),
            )
        }

        Section(stringResource(R.string.section_home))
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(stringResource(R.string.badges), color = Ashanti.Ivory)
                Text(stringResource(R.string.badges_body), color = Ashanti.GoldDim, fontSize = 12.sp)
            }
            Switch(
                checked = settings.badges,
                onCheckedChange = onBadges,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Ashanti.GoldBright,
                    checkedTrackColor = Ashanti.GoldDeep,
                    uncheckedThumbColor = Ashanti.GoldDim,
                    uncheckedTrackColor = Ashanti.Black,
                    uncheckedBorderColor = Ashanti.GoldDim,
                ),
            )
        }
        Text(stringResource(R.string.default_launcher), color = Ashanti.Ivory, modifier = Modifier.padding(top = 8.dp))
        Text(
            text = stringResource(if (isDefault) R.string.default_launcher_on else R.string.default_launcher_off),
            color = Ashanti.GoldDim,
            fontSize = 13.sp,
        )
        if (!isDefault) {
            Box(
                Modifier
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .border(1.dp, Ashanti.Gold, RoundedCornerShape(999.dp))
                    .clickable(onClick = onRequestHome)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(stringResource(R.string.make_home_screen), color = Ashanti.GoldBright)
            }
        }

        Section(stringResource(R.string.section_about))
        Text(
            text = stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
            color = Ashanti.Ivory,
        )
        Text(
            text = stringResource(R.string.about_body),
            color = Ashanti.GoldDim,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
        )
        Text(stringResource(R.string.last_crash), color = Ashanti.Ivory)
        Text(
            text = lastCrash ?: stringResource(R.string.last_crash_none),
            color = Ashanti.GoldDim,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 24.dp),
        )
    }
    }
}

@Composable
private fun Section(title: String) {
    Text(
        text = title,
        color = Ashanti.Gold,
        fontSize = 12.sp,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
    )
}

@Composable
private fun SpacerLabel(title: String) {
    Text(title, color = Ashanti.Ivory, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
}

@Composable
private fun ThemeRow(theme: ThemeId, selected: Boolean, onClick: () -> Unit) {
    val title = when (theme) {
        ThemeId.CYLINDER -> stringResource(R.string.theme_cylinder)
        ThemeId.GLASS -> stringResource(R.string.theme_glass)
        ThemeId.MIDNIGHT -> stringResource(R.string.theme_midnight)
        ThemeId.ROYAL -> stringResource(R.string.theme_royal)
    }
    val body = when (theme) {
        ThemeId.CYLINDER -> stringResource(R.string.theme_cylinder_body)
        ThemeId.GLASS -> stringResource(R.string.theme_glass_body)
        ThemeId.MIDNIGHT -> stringResource(R.string.theme_midnight_body)
        ThemeId.ROYAL -> stringResource(R.string.theme_royal_body)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Ashanti.Gold.copy(alpha = 0.16f) else Ashanti.Black.copy(alpha = 0.65f))
            .border(1.dp, if (selected) Ashanti.Gold else Ashanti.GoldDim.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Text(title, color = Ashanti.GoldBright, fontSize = 16.sp)
        Text(body, color = Ashanti.Ivory.copy(alpha = 0.8f), fontSize = 13.sp)
    }
}

@Composable
private fun <T> Segmented(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, Ashanti.GoldDim, RoundedCornerShape(999.dp)),
    ) {
        options.forEach { (value, label) ->
            val on = value == selected
            Box(
                Modifier
                    .weight(1f)
                    .background(if (on) Ashanti.Gold.copy(alpha = 0.22f) else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = if (on) Ashanti.GoldBright else Ashanti.GoldDim, fontSize = 13.sp)
            }
        }
    }
}
