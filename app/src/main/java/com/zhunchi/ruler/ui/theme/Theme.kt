package com.zhunchi.ruler.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.Canvas
import androidx.compose.ui.unit.dp

/**
 * 准尺's visual language: warm drafting paper, deep green-black ink and a single
 * vermilion signal colour (used only for the zero datum and calibration handle).
 */
object Zh {
    val Paper = Color(0xFFF2ECDD)
    val PaperDeep = Color(0xFFEAE2D0)
    val PaperRaised = Color(0xFFFCF8F0)
    val Ink = Color(0xFF1D241F)
    val InkSoft = Color(0xFF5A655C)
    val InkFaint = Color(0xFF8B9388)
    val Hairline = Color(0xFFDAD1BE)

    val Accent = Color(0xFFE4572E)
    val AccentDeep = Color(0xFFC5451F)
    val AccentSoft = Color(0xFFF9E2D8)
    /** Deep teal reserved for the added B endpoint marker. */
    val MarkerB = Color(0xFF1E5E64)
    val Success = Color(0xFF24745A)
    val SuccessSoft = Color(0xFFDDEBE3)
    val Warning = Color(0xFFA7661D)
    val WarningSoft = Color(0xFFF5E7CE)
    val White = Color(0xFFFFFFFF)

    val Sans = FontFamily.SansSerif
    val Mono = FontFamily.Monospace
}

private val LightColors = lightColorScheme(
    primary = Zh.Ink,
    onPrimary = Zh.PaperRaised,
    secondary = Zh.Accent,
    onSecondary = Zh.White,
    background = Zh.Paper,
    onBackground = Zh.Ink,
    surface = Zh.PaperRaised,
    onSurface = Zh.Ink,
    surfaceVariant = Zh.PaperDeep,
    onSurfaceVariant = Zh.InkSoft,
    outline = Zh.Hairline,
    error = Color(0xFFB3261E),
)

private val ZhTypography = Typography()

@Composable
fun ZhunchiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = ZhTypography,
        content = content,
    )
}

/**
 * Painted backdrop shared by both screens: warm paper with a barely-there dot grid
 * and a soft wash of light in the upper corner. The grid makes the empty measuring
 * field feel like drafting paper without competing with the graduation marks.
 */
@Composable
fun PaperBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.fillMaxSize().background(Zh.Paper)) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Zh.Accent.copy(alpha = 0.065f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.02f),
                    radius = size.width * 1.05f,
                ),
            )
            val step = 24.dp.toPx()
            val dotRadius = 0.9.dp.toPx()
            val dotColor = Zh.Ink.copy(alpha = 0.055f)
            var y = step / 2f
            while (y < size.height) {
                var x = step / 2f
                while (x < size.width) {
                    drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
        content()
    }
}
