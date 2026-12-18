package pt.ricardo.seiva

import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Cada tema tem uma cor forte (texto e formas) e um fundo suave, em claro e em escuro. */
class CoresTema(val forte: Color, val suave: Color, val sobreSuave: Color)

fun Tema.cores(escuro: Boolean): CoresTema = when (this) {
    Tema.FISIOLOGIA ->
        if (escuro) CoresTema(Color(0xFF8FD3A4), Color(0xFF1B3325), Color(0xFFE2F3E7))
        else CoresTema(Color(0xFF2E7D4F), Color(0xFFE0F0E4), Color(0xFF13261B))
    Tema.BOTANICA ->
        if (escuro) CoresTema(Color(0xFF7FD0CF), Color(0xFF16302F), Color(0xFFDDF2F1))
        else CoresTema(Color(0xFF1F7A7A), Color(0xFFDCEFEE), Color(0xFF0E2626))
    Tema.DESTAQUE ->
        if (escuro) CoresTema(Color(0xFFF0B56A), Color(0xFF38281A), Color(0xFFFBEBD6))
        else CoresTema(Color(0xFF9A5200), Color(0xFFFAEAD3), Color(0xFF301B02))
}

object Ease {
    val Entrada = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Saida = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
}

private val Serif = FontFamily.Serif

private val Tipos = Typography(
    headlineLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 32.sp),
    headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.2.sp),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp)
)

@Composable
fun SeivaTheme(content: @Composable () -> Unit) {
    val escuro = isSystemInDarkTheme()
    val cores = if (escuro) darkColorScheme(
        primary = Color(0xFF8FD3A4), onPrimary = Color(0xFF0B2615),
        primaryContainer = Color(0xFF23402F), onPrimaryContainer = Color(0xFFD7F0DE),
        secondary = Color(0xFFF2B84B), onSecondary = Color(0xFF2B1D00),
        background = Color(0xFF111A14), onBackground = Color(0xFFE6EFE8),
        surface = Color(0xFF111A14), onSurface = Color(0xFFE6EFE8),
        surfaceVariant = Color(0xFF222E26), onSurfaceVariant = Color(0xFFB9C7BD),
        surfaceContainer = Color(0xFF18231C), surfaceContainerHigh = Color(0xFF1F2B23),
        surfaceContainerLow = Color(0xFF141E17), surfaceContainerHighest = Color(0xFF28362D),
        outline = Color(0xFF76867B), outlineVariant = Color(0xFF34443A)
    ) else lightColorScheme(
        primary = Color(0xFF2E7D4F), onPrimary = Color.White,
        primaryContainer = Color(0xFFD3EBDA), onPrimaryContainer = Color(0xFF0C2518),
        secondary = Color(0xFF9A5200), onSecondary = Color.White,
        background = Color(0xFFF3F7F0), onBackground = Color(0xFF17201A),
        surface = Color(0xFFF3F7F0), onSurface = Color(0xFF17201A),
        surfaceVariant = Color(0xFFE2EBE3), onSurfaceVariant = Color(0xFF47554B),
        surfaceContainer = Color(0xFFEAF1EA), surfaceContainerHigh = Color(0xFFE3ECE4),
        surfaceContainerLow = Color(0xFFEFF5EE), surfaceContainerHighest = Color(0xFFDCE6DD),
        outline = Color(0xFF7B8A7F), outlineVariant = Color(0xFFCBD8CD)
    )
    MaterialTheme(colorScheme = cores, typography = Tipos, content = content)
}

/** Respeita "Remover animações" nas definições do sistema. */
@Composable
fun rememberReducedMotion(): Boolean {
    val c = LocalContext.current
    return remember {
        Settings.Global.getFloat(c.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

fun <T> entrada(reduzido: Boolean, ms: Int = 240): FiniteAnimationSpec<T> =
    if (reduzido) snap() else tween(ms, easing = Ease.Entrada)

fun <T> saida(reduzido: Boolean, ms: Int = 150): FiniteAnimationSpec<T> =
    if (reduzido) snap() else tween(ms, easing = Ease.Saida)
