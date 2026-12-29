package com.zhunchi.ruler.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zhunchi.ruler.ui.theme.Zh

enum class Glyph {
    FlipHorizontal,
    FlipVertical,
    Info,
    Back,
    Check,
    Target,
    Plus,
    Minus,
    Close,
    ArrowRight,
    Grip,
}

/**
 * Hand-drawn 24-unit icon set so the app needs no icon-pack dependency and keeps
 * a consistent 1.7 dp stroke on every button.
 */
@Composable
fun GlyphIcon(
    glyph: Glyph,
    tint: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 1.7.dp,
) {
    Canvas(modifier) {
        drawGlyph(glyph, tint, strokeWidth.toPx())
    }
}

private fun DrawScope.drawGlyph(glyph: Glyph, tint: Color, sw: Float) {
    val scale = size.minDimension / 24f
    fun p(x: Float, y: Float) = Offset(x * scale, y * scale)

    fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
        drawLine(tint, p(x1, y1), p(x2, y2), strokeWidth = sw, cap = StrokeCap.Round)
    }

    fun polyline(vararg points: Pair<Float, Float>) {
        val path = Path().apply {
            points.forEachIndexed { index, (x, y) ->
                if (index == 0) moveTo(x * scale, y * scale) else lineTo(x * scale, y * scale)
            }
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }

    when (glyph) {
        Glyph.FlipHorizontal -> {
            line(4f, 9f, 20f, 9f)
            polyline(16f to 5f, 20f to 9f, 16f to 13f)
            line(20f, 15f, 4f, 15f)
            polyline(8f to 11f, 4f to 15f, 8f to 19f)
        }
        Glyph.FlipVertical -> {
            line(9f, 20f, 9f, 4f)
            polyline(5f to 8f, 9f to 4f, 13f to 8f)
            line(15f, 4f, 15f, 20f)
            polyline(11f to 16f, 15f to 20f, 19f to 16f)
        }
        Glyph.Info -> {
            drawCircle(tint, radius = 8.6f * scale, center = p(12f, 12f), style = Stroke(sw))
            drawCircle(tint, radius = 1.15f * scale, center = p(12f, 8.1f))
            line(12f, 11f, 12f, 16.3f)
        }
        Glyph.Back -> {
            line(19.5f, 12f, 6f, 12f)
            polyline(11.5f to 6.5f, 6f to 12f, 11.5f to 17.5f)
        }
        Glyph.Check -> polyline(5.2f to 12.5f, 9.8f to 17f, 18.8f to 7.2f)
        Glyph.Target -> {
            drawCircle(tint, radius = 6.6f * scale, center = p(12f, 12f), style = Stroke(sw))
            drawCircle(tint, radius = 1.7f * scale, center = p(12f, 12f))
            line(12f, 2.6f, 12f, 5.6f)
            line(12f, 18.4f, 12f, 21.4f)
            line(2.6f, 12f, 5.6f, 12f)
            line(18.4f, 12f, 21.4f, 12f)
        }
        Glyph.Plus -> {
            line(5.5f, 12f, 18.5f, 12f)
            line(12f, 5.5f, 12f, 18.5f)
        }
        Glyph.Minus -> line(5.5f, 12f, 18.5f, 12f)
        Glyph.Close -> {
            line(6.5f, 6.5f, 17.5f, 17.5f)
            line(17.5f, 6.5f, 6.5f, 17.5f)
        }
        Glyph.ArrowRight -> {
            line(4.5f, 12f, 19f, 12f)
            polyline(13.5f to 6.5f, 19f to 12f, 13.5f to 17.5f)
        }
        Glyph.Grip -> {
            line(8f, 8f, 16f, 8f)
            line(8f, 12f, 16f, 12f)
            line(8f, 16f, 16f, 16f)
        }
    }
}

/** In-app brand mark: a warm tile with a tiny graduation strip and zero dot. */
@Composable
fun BrandMark(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension
        drawRoundRect(
            color = Zh.Accent,
            cornerRadius = CornerRadius(s * 0.29f, s * 0.29f),
        )
        val stroke = s * 0.062f
        val baselineY = s * 0.385f
        val x0 = s * 0.235f
        val x1 = s * 0.765f
        drawLine(
            color = Zh.PaperRaised,
            start = Offset(x0, baselineY),
            end = Offset(x1, baselineY),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        val xs = floatArrayOf(0.235f, 0.323f, 0.412f, 0.5f, 0.588f, 0.677f, 0.765f)
        val ends = floatArrayOf(0.60f, 0.50f, 0.55f, 0.47f, 0.55f, 0.50f, 0.60f)
        for (i in xs.indices) {
            drawLine(
                color = Zh.PaperRaised,
                start = Offset(s * xs[i], baselineY),
                end = Offset(s * xs[i], s * ends[i]),
                strokeWidth = stroke * 0.82f,
                cap = StrokeCap.Round,
            )
        }
        drawCircle(
            color = Zh.PaperRaised.copy(alpha = 0.92f),
            radius = s * 0.04f,
            center = Offset(s * 0.765f, s * 0.265f),
        )
    }
}
