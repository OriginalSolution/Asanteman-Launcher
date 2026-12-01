package gh.asanteman.launcher.ui.draw

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import gh.asanteman.launcher.R
import gh.asanteman.launcher.logic.Adinkra

enum class AdinkraFinish { EMBOSSED, GLASS, NEON }

val LocalCoinAdinkra = staticCompositionLocalOf { false }
val LocalAdinkraFinish = staticCompositionLocalOf { AdinkraFinish.EMBOSSED }

fun Adinkra.drawable(): Int = when (this) {
    Adinkra.GYE_NYAME -> R.drawable.adinkra_gye_nyame
    Adinkra.SANKOFA -> R.drawable.adinkra_sankofa
    Adinkra.DWENNIMMEN -> R.drawable.adinkra_dwennimmen
    Adinkra.ADINKRAHENE -> R.drawable.adinkra_adinkrahene
    Adinkra.NKYINKYIM -> R.drawable.adinkra_nkyinkyim
    Adinkra.AKOMA -> R.drawable.adinkra_akoma
    Adinkra.FUNTUNFUNEFU -> R.drawable.adinkra_funtunfunefu
    Adinkra.NYAME_DUA -> R.drawable.adinkra_nyame_dua
    Adinkra.MATE_MASIE -> R.drawable.adinkra_mate_masie
    Adinkra.FAWOHODIE -> R.drawable.adinkra_fawohodie
    Adinkra.DUAFE -> R.drawable.adinkra_duafe
    Adinkra.EBAN -> R.drawable.adinkra_eban
    Adinkra.HWEMUDUA -> R.drawable.adinkra_hwemudua
    Adinkra.AYA -> R.drawable.adinkra_aya
    Adinkra.OSRAM -> R.drawable.adinkra_osram
    Adinkra.BESE_SAKA -> R.drawable.adinkra_bese_saka
    Adinkra.NSOROMMA -> R.drawable.adinkra_nsoromma
    Adinkra.AKOBEN -> R.drawable.adinkra_akoben
    Adinkra.DAME_DAME -> R.drawable.adinkra_dame_dame
    Adinkra.AKOFENA -> R.drawable.adinkra_akofena
    Adinkra.EPA -> R.drawable.adinkra_epa
    Adinkra.WAWA_ABA -> R.drawable.adinkra_wawa_aba
    Adinkra.HYE_WON_HYE -> R.drawable.adinkra_hye_won_hye
    Adinkra.ASASE_YE_DURU -> R.drawable.adinkra_asase_ye_duru
    Adinkra.BI_NKA_BI -> R.drawable.adinkra_bi_nka_bi
    Adinkra.NYAME_NWU -> R.drawable.adinkra_nyame_nwu
}

fun DrawScope.drawAdinkra(painter: Painter, finish: AdinkraFinish) {
    val inset = size.minDimension * 0.20f
    val side = (size.minDimension - inset * 2f).coerceAtLeast(1f)
    val origin = Offset((size.width - side) / 2f, (size.height - side) / 2f)
    fun stamp(dx: Float, dy: Float, color: Color, alpha: Float) {
        translate(origin.x + dx, origin.y + dy) {
            with(painter) {
                draw(Size(side, side), alpha = alpha, colorFilter = ColorFilter.tint(color))
            }
        }
    }
    val bright = Color(0xFFF6E3A1)
    val deep = Color(0xFF8C6A1F)
    when (finish) {
        AdinkraFinish.EMBOSSED -> {
            stamp(1.2f, 1.8f, Color(0xFF2A1C08), 0.95f)
            stamp(0f, 0f, bright, 1f)
            stamp(-0.6f, -0.8f, Color.White, 0.28f)
        }
        AdinkraFinish.GLASS -> {
            stamp(0.6f, 0.8f, deep, 0.45f)
            stamp(0f, 0f, bright, 0.95f)
        }
        AdinkraFinish.NEON -> {
            stamp(0f, 0f, Color(0xFFD4AF37), 0.28f)
            stamp(0f, 0f, bright, 1f)
        }
    }
}
