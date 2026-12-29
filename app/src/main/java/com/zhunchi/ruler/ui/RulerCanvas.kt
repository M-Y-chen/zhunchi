package com.zhunchi.ruler.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.core.RulerEngine
import com.zhunchi.ruler.core.RulerTick
import com.zhunchi.ruler.core.RulerUnit
import com.zhunchi.ruler.ui.theme.Zh
import kotlin.math.roundToInt

/**
 * The graduation surface.
 *
 * Every pixel position is derived from the calibrated px/mm value — never from
 * dp or the system density — so a 1 cm graduation is physically 10 mm apart
 * regardless of font scale or density bucket. Only the stroke widths, tick
 * lengths and label sizes use dp/sp for legibility.
 *
 * Layout:
 *  - landscape: the scale runs left → right along the top, the object sits below.
 *  - portrait: the scale runs top → bottom along the left, the object sits to the right.
 *  - [flipped]: zero moves to the opposite end, useful when measuring from the other side.
 */
@Composable
fun RulerCanvas(
    unit: RulerUnit,
    pxPerMm: Float,
    horizontal: Boolean,
    flipped: Boolean,
    calibrated: Boolean,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = remember(unit) {
        TextStyle(
            fontFamily = Zh.Mono,
            fontSize = when (unit) {
                RulerUnit.MIL -> 11.sp
                else -> 13.sp
            },
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp,
        )
    }
    val watermarkStyle = remember(unit) {
        TextStyle(
            fontFamily = Zh.Mono,
            fontSize = if (unit == RulerUnit.MIL) 68.sp else 64.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-3).sp,
        )
    }
    val zeroPlace = when {
        horizontal && !flipped -> "左侧"
        horizontal -> "右侧"
        !flipped -> "顶部"
        else -> "底部"
    }
    val semanticsText = "${unit.displayName}直尺，零点在${zeroPlace}，" +
        if (calibrated) "已校准" else "当前使用系统估算，尚未校准"

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = semanticsText },
    ) {
        val origin = 16.dp.toPx()
        val endPad = 14.dp.toPx()
        val tickLengths = floatArrayOf(
            6.dp.toPx(),
            9.dp.toPx(),
            13.dp.toPx(),
            18.dp.toPx(),
            24.dp.toPx(),
        )
        val tickWidths = floatArrayOf(
            0.75.dp.toPx(),
            0.85.dp.toPx(),
            1.05.dp.toPx(),
            1.3.dp.toPx(),
            1.75.dp.toPx(),
        )
        val tickAlphas = floatArrayOf(0.40f, 0.52f, 0.68f, 0.82f, 0.96f)
        val maxTickLength = tickLengths.last()
        val labelGap = 7.dp.toPx()
        val labelOffset = maxTickLength + labelGap
        val labelEdge = 2.dp.toPx()
        val labelMinGap = 5.dp.toPx()

        val availablePx = if (horizontal) {
            size.width - origin - endPad
        } else {
            size.height - origin - endPad
        }
        if (availablePx <= 0f || pxPerMm <= 0f) return@Canvas

        // Watermark: a quiet, oversized unit symbol in the workspace corner.
        val watermark = textMeasurer.measure(unit.symbol.lowercase(), watermarkStyle)
        val watermarkTopLeft = if (horizontal) {
            Offset(
                x = size.width - 22.dp.toPx() - watermark.size.width,
                y = origin + labelOffset + watermark.size.height * 0.35f,
            )
        } else {
            Offset(
                x = size.width - 22.dp.toPx() - watermark.size.width,
                y = origin + 22.dp.toPx(),
            )
        }
        drawText(watermark, topLeft = watermarkTopLeft, color = Zh.Ink.copy(alpha = 0.055f))

        // The run of the scale itself (the line the ticks hang from).
        val runStart = origin
        val runEnd = if (horizontal) size.width - 10.dp.toPx() else size.height - 10.dp.toPx()
        if (horizontal) {
            drawLine(
                color = Zh.Ink.copy(alpha = 0.34f),
                start = Offset(runStart, origin),
                end = Offset(runEnd, origin),
                strokeWidth = 1.15.dp.toPx(),
                cap = StrokeCap.Round,
            )
        } else {
            drawLine(
                color = Zh.Ink.copy(alpha = 0.34f),
                start = Offset(origin, runStart),
                end = Offset(origin, runEnd),
                strokeWidth = 1.15.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        val zero = if (horizontal) {
            if (flipped) size.width - origin else origin
        } else {
            if (flipped) size.height - origin else origin
        }
        val sign = if (flipped) -1f else 1f

        // Zero datum: a dashed vermilion guide reaching across the measuring field.
        val datumColor = Zh.Accent.copy(alpha = 0.58f)
        val datumEffect = PathEffect.dashPathEffect(
            floatArrayOf(4.dp.toPx(), 6.dp.toPx()),
            phase = 0f,
        )
        if (horizontal) {
            drawLine(
                color = datumColor,
                start = Offset(zero, origin),
                end = Offset(zero, size.height - 8.dp.toPx()),
                strokeWidth = 1.25.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = datumEffect,
            )
        } else {
            drawLine(
                color = datumColor,
                start = Offset(origin, zero),
                end = Offset(size.width - 8.dp.toPx(), zero),
                strokeWidth = 1.25.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = datumEffect,
            )
        }

        val visibleLengthMm = availablePx / pxPerMm
        val ticks = RulerEngine.ticks(unit, visibleLengthMm)

        // Ticks first, then labels, so the zero accent is always on top.
        ticks.forEach { tick ->
            val level = tick.level.coerceIn(0, 4)
            val offsetPx = (tick.offsetMm * pxPerMm).toFloat()
            val position = zero + sign * offsetPx
            val isZero = tick.offsetMm == 0.0
            val length = if (isZero) maxTickLength else tickLengths[level]
            val color = if (isZero) Zh.Accent else Zh.Ink.copy(alpha = tickAlphas[level])
            val width = if (isZero) 2.0.dp.toPx() else tickWidths[level]
            if (horizontal) {
                drawLine(
                    color = color,
                    start = Offset(position, origin),
                    end = Offset(position, origin + length),
                    strokeWidth = width,
                    cap = StrokeCap.Round,
                )
            } else {
                drawLine(
                    color = color,
                    start = Offset(origin, position),
                    end = Offset(origin + length, position),
                    strokeWidth = width,
                    cap = StrokeCap.Round,
                )
            }
        }

        // Labels: measure, skip anything that would collide or leave the canvas.
        // Iterate in spatial order so the overlap guard also works when the zero
        // is flipped to the opposite end of the scale.
        var lastLabelEnd = Float.NEGATIVE_INFINITY
        val labelTicks = if (flipped) ticks.asReversed() else ticks
        labelTicks.forEach { tick ->
            val label = tick.label ?: return@forEach
            val layout = textMeasurer.measure(label, labelStyle)
            val offsetPx = (tick.offsetMm * pxPerMm).toFloat()
            val position = zero + sign * offsetPx
            val isZero = tick.offsetMm == 0.0
            val labelColor = if (isZero) Zh.Accent else Zh.Ink
            if (horizontal) {
                val left = position - layout.size.width / 2f
                val top = origin + labelOffset
                if (left < labelEdge || left + layout.size.width > size.width - labelEdge) return@forEach
                if (left < lastLabelEnd + labelMinGap) return@forEach
                drawText(layout, topLeft = Offset(left, top), color = labelColor)
                lastLabelEnd = left + layout.size.width
            } else {
                val left = origin + labelOffset
                val top = position - layout.size.height / 2f
                if (top < labelEdge || top + layout.size.height > size.height - labelEdge) return@forEach
                if (top < lastLabelEnd + labelMinGap) return@forEach
                drawText(layout, topLeft = Offset(left, top), color = labelColor)
                lastLabelEnd = top + layout.size.height
            }
        }

        // A small vermilion marker at the zero origin makes the datum unmistakable.
        if (horizontal) {
            drawCircle(color = Zh.Accent, radius = 2.4.dp.toPx(), center = Offset(zero, origin))
        } else {
            drawCircle(color = Zh.Accent, radius = 2.4.dp.toPx(), center = Offset(origin, zero))
        }
    }
}
