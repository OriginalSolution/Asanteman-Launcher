package gh.asanteman.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Ashanti {
    val Ink = Color(0xFF070605)
    val Black = Color(0xFF100E0B)
    val Gold = Color(0xFFD4AF37)
    val GoldBright = Color(0xFFF6E3A1)
    val GoldDeep = Color(0xFF8C6A1F)
    val GoldDim = Color(0xFF6E5A2E)
    val KenteRed = Color(0xFF8E1E18)
    val KenteGreen = Color(0xFF1C4A3A)
    val Ivory = Color(0xFFF4EBD4)
    val Glass = Color(0xF214110E)
    val Panel = Color(0xB3100E0B)
}

private val Scheme = darkColorScheme(
    primary = Ashanti.Gold,
    onPrimary = Ashanti.Ink,
    secondary = Ashanti.GoldBright,
    background = Color.Transparent,
    surface = Ashanti.Black,
    onSurface = Ashanti.Ivory,
    onBackground = Ashanti.Ivory,
)

@Composable
fun AsantemanTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
