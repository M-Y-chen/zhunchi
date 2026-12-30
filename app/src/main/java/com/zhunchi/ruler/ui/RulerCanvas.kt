package com.zhunchi.ruler.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import com.zhunchi.ruler.core.MarkerMath
import com.zhunchi.ruler.core.RulerEngine
import com.zhunchi.ruler.core.RulerTick
import com.zhunchi.ruler.core.RulerUnit
import com.zhunchi.ruler.ui.theme.Zh
import kotlin.math.abs
import kotlin.math.roundToInt

/** Horizontal padding before the physical zero on the graduation surface. */
internal val RulerScaleOrigin = 16.dp

/** Padding reserved after the last visible graduation. */
internal val RulerScaleEndPad = 14.dp

/** Touch half-width of a draggable marker line, in dp. */
private val MarkerHitRadius = 26.dp

/** Identifies the two movable measurement lines. */
enum class MarkerKind(val tag: String) {
    START("A"),
    END("B"),
}

/** Physical length in px available between the scale origin and its end padding. */
internal fun rulerScaleSpanPx(size: IntSize, horizontal: Boolean, density: Density): Float {
    if (size.width <= 0 || size.height <= 0) return 0f
    return with(density) {
        if (horizontal) {
            size.width - RulerScaleOrigin.toPx() - RulerScaleEndPad.toPx()
        } else {
            size.height - RulerScaleOrigin.toPx() - RulerScaleEndPad.toPx()
        }
    }.coerceAtLeast(0f)
}

/**
 * Shared geometry for the A/B tags. Both drawing and hit-testing call this so
 * that a fanned-out tag (when the markers are close or overlapped) is still the
 * thing the finger picks. In landscape the tags sit below the tick labels, away
 * from the onboarding card; in portrait they sit at the right end of each line.
 */
private fun markerTagCenter(
    kind: MarkerKind,
    axis: Float,
    tagsCollide: Boolean,
    horizontal: Boolean,
    canvasWidth: Float,
    canvasHeight: Float,
    tagRadius: Float,
    tagSpread: Float,
    tagEdge: Float,
    tagRightInset: Float,
    tagTopOffset: Float,
): Offset {
    val shift = when (kind) {
        MarkerKind.START -> if (tagsCollide) -tagSpread else 0f
        MarkerKind.END -> if (tagsCollide) tagSpread else 0f
    }
    val minX = tagRadius + tagEdge
    val maxX = canvasWidth - tagRadius - tagEdge
    val minY = tagRadius + tagEdge
    val maxY = canvasHeight - tagRadius - tagEdge
    return if (horizontal) {
        Offset(
            x = (axis + shift).coerceIn(minX, maxX),
            y = tagTopOffset.coerceIn(minY, maxY),
        )
    } else {
        Offset(
            x = (canvasWidth - tagRightInset + shift).coerceIn(minX, maxX),
            y = axis.coerceIn(minY, maxY),
        )
    }
}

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
 *  - [markerA] / [markerB]: movable A (zero datum) and B (endpoint) lines, in mm
 *    offsets from the scale zero. They mirror with the ticks when [flipped]; the
 *    readout distance never changes on flip. Dragging is relative to the grab
 *    point so a marker never jumps under the finger.
 */
@Composable
fun RulerCanvas(
    unit: RulerUnit,
    pxPerMm: Float,
    horizontal: Boolean,
    flipped: Boolean,
    calibrated: Boolean,
    markerA: Float = 0f,
    markerB: Float? = null,
    onMarkerMove: (MarkerKind, Float) -> Unit = { _, _ -> },
    onMarkerDragStart: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val originPx = with(density) { RulerScaleOrigin.toPx() }
    val endPadPx = with(density) { RulerScaleEndPad.toPx() }
    val hitRadiusPx = with(density) { MarkerHitRadius.toPx() }
    val markerTagRadiusPx = with(density) { 11.dp.toPx() }
    val markerTagSpreadPx = with(density) { 28.dp.toPx() }
    val markerTagEdgePx = with(density) { 2.5.dp.toPx() }
    val markerTagGapPx = with(density) { 6.dp.toPx() }
    val markerTagHitPadPx = with(density) { 10.dp.toPx() }
    val markerTagTopOffsetPx = originPx + with(density) { 67.dp.toPx() }
    val markerTagRightInsetPx = with(density) { 22.dp.toPx() }
    val currentMarkerA by rememberUpdatedState(markerA)
    val currentMarkerB by rememberUpdatedState(markerB)
    val currentOnMarkerMove by rememberUpdatedState(onMarkerMove)
    val currentOnMarkerDragStart by rememberUpdatedState(onMarkerDragStart)
    var draggingMarker by remember { mutableStateOf<MarkerKind?>(null) }
    var layoutSize by remember { mutableStateOf(IntSize.Zero) }
    val maxMarkerMm = if (pxPerMm > 0f) {
        rulerScaleSpanPx(layoutSize, horizontal, density) / pxPerMm
    } else {
        0f
    }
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
    val markerTagStyle = remember {
        TextStyle(
            fontFamily = Zh.Mono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
    val zeroPlace = when {
        horizontal && !flipped -> "左侧"
        horizontal -> "右侧"
        !flipped -> "顶部"
        else -> "底部"
    }
    val markerSemantics = if (markerB != null) {
        val distance = MarkerMath.distanceMm(markerA, markerB)
        "，标记 A 到 B 距离 ${distance?.let { MarkerMath.formatDistance(it, unit) } ?: "未知"}"
    } else {
        "。可拖动 A 标线定位起点，添加 B 标线后自动读出距离"
    }
    val semanticsText = "${unit.displayName}直尺，刻度零点在${zeroPlace}，" +
        (if (calibrated) "已校准" else "当前使用系统估算，尚未校准") +
        markerSemantics

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { layoutSize = it }
            .pointerInput(horizontal, flipped, pxPerMm, originPx, endPadPx, hitRadiusPx) {
                if (pxPerMm <= 0f) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downAxis = if (horizontal) down.position.x else down.position.y
                    val scaleSpan = if (horizontal) {
                        size.width - originPx - endPadPx
                    } else {
                        size.height - originPx - endPadPx
                    }
                    if (scaleSpan <= 0f) return@awaitEachGesture
                    val maxMm = scaleSpan / pxPerMm
                    val zeroAxis = if (horizontal) {
                        if (flipped) size.width - originPx else originPx
                    } else {
                        if (flipped) size.height - originPx else originPx
                    }
                    val sign = if (flipped) -1f else 1f
                    fun axisOf(mm: Float): Float =
                        zeroAxis + sign * mm.coerceIn(0f, maxMm) * pxPerMm

                    val a = currentMarkerA
                    val b = currentMarkerB
                    val aAxis = axisOf(a)
                    val bAxis = b?.let(::axisOf)
                    val tagsCollide = bAxis != null &&
                        abs(aAxis - bAxis) < markerTagRadiusPx * 2f + markerTagGapPx
                    val aTag = markerTagCenter(
                        kind = MarkerKind.START,
                        axis = aAxis,
                        tagsCollide = tagsCollide,
                        horizontal = horizontal,
                        canvasWidth = size.width.toFloat(),
                        canvasHeight = size.height.toFloat(),
                        tagRadius = markerTagRadiusPx,
                        tagSpread = markerTagSpreadPx,
                        tagEdge = markerTagEdgePx,
                        tagRightInset = markerTagRightInsetPx,
                        tagTopOffset = markerTagTopOffsetPx,
                    )
                    val bTag = bAxis?.let {
                        markerTagCenter(
                            kind = MarkerKind.END,
                            axis = it,
                            tagsCollide = tagsCollide,
                            horizontal = horizontal,
                            canvasWidth = size.width.toFloat(),
                            canvasHeight = size.height.toFloat(),
                            tagRadius = markerTagRadiusPx,
                            tagSpread = markerTagSpreadPx,
                            tagEdge = markerTagEdgePx,
                            tagRightInset = markerTagRightInsetPx,
                            tagTopOffset = markerTagTopOffsetPx,
                        )
                    }
                    val aDistance = abs(downAxis - aAxis)
                    val bDistance = bAxis?.let { abs(downAxis - it) } ?: Float.MAX_VALUE
                    val tagHitRadius = markerTagRadiusPx + markerTagHitPadPx
                    val aTagDistance = (down.position - aTag).getDistance()
                    val bTagDistance = bTag?.let { (down.position - it).getDistance() } ?: Float.MAX_VALUE
                    val pickedByTag = when {
                        bTag != null && bTagDistance <= tagHitRadius &&
                            (aTagDistance > tagHitRadius || bTagDistance <= aTagDistance) -> MarkerKind.END
                        aTagDistance <= tagHitRadius -> MarkerKind.START
                        else -> null
                    }
                    val picked = pickedByTag ?: when {
                        bAxis != null && aDistance <= hitRadiusPx && bDistance <= hitRadiusPx ->
                            if (bDistance <= aDistance) MarkerKind.END else MarkerKind.START
                        aDistance <= hitRadiusPx -> MarkerKind.START
                        bAxis != null && bDistance <= hitRadiusPx -> MarkerKind.END
                        else -> null
                    } ?: return@awaitEachGesture

                    val startMm = when (picked) {
                        MarkerKind.START -> MarkerMath.clampStart(a, b, maxMm)
                        MarkerKind.END -> MarkerMath.clampEnd(b ?: 0f, a, maxMm)
                    }
                    draggingMarker = picked
                    currentOnMarkerDragStart()
                    // Drag relative to the touch-down point: the marker tracks the
                    // finger's movement instead of jumping to where the tag was touched.
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        val currentAxis = if (horizontal) change.position.x else change.position.y
                        val deltaMm = (currentAxis - downAxis) / sign / pxPerMm
                        val next = startMm + deltaMm
                        val clamped = when (picked) {
                            MarkerKind.START -> MarkerMath.clampStart(next, currentMarkerB, maxMm)
                            MarkerKind.END -> MarkerMath.clampEnd(next, currentMarkerA, maxMm)
                        }
                        currentOnMarkerMove(picked, clamped)
                        change.consume()
                    }
                    draggingMarker = null
                }
            }
            .semantics {
                contentDescription = semanticsText
                // TalkBack cannot comfortably drag a line, so expose the same
                // fine adjustment as 1 mm custom actions. The add/delete button
                // and the readout remain ordinary accessible nodes.
                if (maxMarkerMm > 0f) {
                    customActions = buildList {
                        if (markerB == null) {
                            add(
                                CustomAccessibilityAction("A 向刻度零点移动 1 毫米") {
                                    currentOnMarkerMove(
                                        MarkerKind.START,
                                        MarkerMath.clampStart(markerA - 1f, null, maxMarkerMm),
                                    )
                                    true
                                },
                            )
                            add(
                                CustomAccessibilityAction("A 向刻度末端移动 1 毫米") {
                                    currentOnMarkerMove(
                                        MarkerKind.START,
                                        MarkerMath.clampStart(markerA + 1f, null, maxMarkerMm),
                                    )
                                    true
                                },
                            )
                        } else {
                            add(
                                CustomAccessibilityAction("A 远离 B 1 毫米") {
                                    currentOnMarkerMove(
                                        MarkerKind.START,
                                        MarkerMath.clampStart(markerA - 1f, markerB, maxMarkerMm),
                                    )
                                    true
                                },
                            )
                            add(
                                CustomAccessibilityAction("A 靠近 B 1 毫米") {
                                    currentOnMarkerMove(
                                        MarkerKind.START,
                                        MarkerMath.clampStart(markerA + 1f, markerB, maxMarkerMm),
                                    )
                                    true
                                },
                            )
                            add(
                                CustomAccessibilityAction("B 靠近 A 1 毫米") {
                                    currentOnMarkerMove(
                                        MarkerKind.END,
                                        MarkerMath.clampEnd(markerB - 1f, markerA, maxMarkerMm),
                                    )
                                    true
                                },
                            )
                            add(
                                CustomAccessibilityAction("B 远离 A 1 毫米") {
                                    currentOnMarkerMove(
                                        MarkerKind.END,
                                        MarkerMath.clampEnd(markerB + 1f, markerA, maxMarkerMm),
                                    )
                                    true
                                },
                            )
                        }
                    }
                }
            },
    ) {
        val origin = RulerScaleOrigin.toPx()
        val endPad = RulerScaleEndPad.toPx()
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
        val maxMm = availablePx / pxPerMm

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
        fun markerAxis(mm: Float): Float = zero + sign * mm.coerceIn(0f, maxMm) * pxPerMm

        // Movable marker lines sit underneath ticks and labels, exactly like the
        // old fixed zero datum, so graduations stay readable where they cross.
        fun drawMarkerLine(kind: MarkerKind, mm: Float, color: Color) {
            val axis = markerAxis(mm)
            val active = draggingMarker == kind
            val width = if (active) 2.8.dp.toPx() else 2.0.dp.toPx()
            val fieldEnd = 8.dp.toPx()
            if (horizontal) {
                drawLine(
                    color = color,
                    start = Offset(axis, origin),
                    end = Offset(axis, size.height - fieldEnd),
                    strokeWidth = width,
                    cap = StrokeCap.Round,
                )
            } else {
                drawLine(
                    color = color,
                    start = Offset(origin, axis),
                    end = Offset(size.width - fieldEnd, axis),
                    strokeWidth = width,
                    cap = StrokeCap.Round,
                )
            }
        }
        drawMarkerLine(MarkerKind.START, markerA, Zh.Accent)
        markerB?.let { drawMarkerLine(MarkerKind.END, it, Zh.MarkerB) }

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

        // A small vermilion marker at the scale's zero origin keeps the fixed zero
        // unmistakable even after A has been dragged away.
        if (horizontal) {
            drawCircle(color = Zh.Accent, radius = 2.4.dp.toPx(), center = Offset(zero, origin))
        } else {
            drawCircle(color = Zh.Accent, radius = 2.4.dp.toPx(), center = Offset(origin, zero))
        }

        // A/B tags are drawn last so they remain tappable-looking and legible on
        // top of both the graduations and the marker lines.
        val tagRadius = markerTagRadiusPx
        val aAxisForTags = markerAxis(markerA)
        val bAxisForTags = markerB?.let(::markerAxis)
        val tagsCollide = bAxisForTags != null &&
            abs(aAxisForTags - bAxisForTags) < tagRadius * 2f + markerTagGapPx
        fun drawMarkerTag(kind: MarkerKind, mm: Float, color: Color) {
            val axis = markerAxis(mm)
            val active = draggingMarker == kind
            val radius = tagRadius + if (active) 1.5.dp.toPx() else 0f
            val center = markerTagCenter(
                kind = kind,
                axis = axis,
                tagsCollide = tagsCollide,
                horizontal = horizontal,
                canvasWidth = size.width,
                canvasHeight = size.height,
                tagRadius = tagRadius,
                tagSpread = markerTagSpreadPx,
                tagEdge = markerTagEdgePx,
                tagRightInset = markerTagRightInsetPx,
                tagTopOffset = markerTagTopOffsetPx,
            )
            drawCircle(
                color = Zh.PaperRaised.copy(alpha = 0.97f),
                radius = radius + 2.2.dp.toPx(),
                center = center,
            )
            drawCircle(color = color, radius = radius, center = center)
            val tag = textMeasurer.measure(kind.tag, markerTagStyle)
            drawText(
                textLayoutResult = tag,
                topLeft = Offset(
                    center.x - tag.size.width / 2f,
                    center.y - tag.size.height / 2f,
                ),
                color = Zh.White,
            )
        }
        drawMarkerTag(MarkerKind.START, markerA, Zh.Accent)
        markerB?.let { drawMarkerTag(MarkerKind.END, it, Zh.MarkerB) }
    }
}
