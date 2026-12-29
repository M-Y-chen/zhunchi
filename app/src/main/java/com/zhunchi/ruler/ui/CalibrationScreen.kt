package com.zhunchi.ruler.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.core.CalibrationMath
import com.zhunchi.ruler.data.Calibration
import com.zhunchi.ruler.data.CalibrationReference
import com.zhunchi.ruler.data.CalibrationReferencePreference
import com.zhunchi.ruler.data.CalibrationReferences
import com.zhunchi.ruler.data.DisplayInfo
import com.zhunchi.ruler.data.fitsStage
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.GlyphIcon
import com.zhunchi.ruler.ui.components.IconAction
import com.zhunchi.ruler.ui.components.ZhButton
import com.zhunchi.ruler.ui.components.ZhButtonKind
import com.zhunchi.ruler.ui.components.ZhTextButton
import com.zhunchi.ruler.ui.theme.PaperBackdrop
import com.zhunchi.ruler.ui.theme.Zh
import java.util.Locale

private val PortraitStartPad = 22.dp
private val LandscapeStartPad = 28.dp
private val EndPad = 26.dp

/**
 * Full-screen calibration flow. The user holds a known object (an ID-1 card edge
 * or a real ruler span) against the two tick lines and drags the vermilion handle
 * until they coincide. The span is measured in physical screen pixels and divided
 * by the reference length to obtain the device's true px/mm.
 */
@Composable
fun CalibrationScreen(
    displayInfo: DisplayInfo,
    initialCalibration: Calibration?,
    onBack: () -> Unit,
    onSaved: (pxPerMm: Float, reference: CalibrationReference) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val isLandscape = LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp }
    val baseScale = initialCalibration?.pxPerMm ?: displayInfo.defaultPxPerMm
    val systemScale = displayInfo.defaultPxPerMm

    var scale by rememberSaveable { mutableStateOf(baseScale) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var stageSize by remember { mutableStateOf(IntSize.Zero) }

    val startPad = if (isLandscape) LandscapeStartPad else PortraitStartPad
    val startPadPx = with(density) { startPad.toPx() }
    val endPadPx = with(density) { EndPad.toPx() }
    val axisLengthPx = if (isLandscape) stageSize.width.toFloat() else stageSize.height.toFloat()
    val maxBarPx = (axisLengthPx - startPadPx - endPadPx).coerceAtLeast(0f)
    val fitScale = maxOf(baseScale, systemScale)

    val offeredIds: Set<String> = if (axisLengthPx > 0f) {
        CalibrationReferences
            .filter { it.fitsStage(fitScale, axisLengthPx, startPadPx, endPadPx) }
            .map { it.id }
            .toSet()
    } else {
        emptySet()
    }
    val fallbackRef = CalibrationReferencePreference
        .firstNotNullOfOrNull { id -> CalibrationReferences.firstOrNull { it.id == id && it.id in offeredIds } }
        ?: CalibrationReferences.firstOrNull { it.id in offeredIds }
        ?: CalibrationReferences.minByOrNull { it.referenceMm }!!
    val effectiveRef = CalibrationReferences
        .firstOrNull { it.id == selectedId && it.id in offeredIds }
        ?: fallbackRef

    // Never leave the handle outside the stage after selecting a longer reference
    // or rotating the device mid-calibration.
    LaunchedEffect(effectiveRef.id, maxBarPx) {
        if (maxBarPx > 0f) {
            val maxScale = (maxBarPx / effectiveRef.referenceMm.toFloat())
                .coerceAtLeast(CalibrationMath.MIN_PX_PER_MM)
            if (scale > maxScale) {
                scale = CalibrationMath.clampScale(maxScale)
            }
        }
    }

    fun tick() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun nudge(deltaPx: Float) {
        if (maxBarPx <= 0f) return
        val mm = effectiveRef.referenceMm.toFloat()
        val minBar = CalibrationMath.MIN_PX_PER_MM * mm
        val allowedMax = maxOf(maxBarPx, minBar)
        val newBar = (scale * mm + deltaPx).coerceIn(minBar, allowedMax)
        scale = CalibrationMath.clampScale(newBar / mm)
        tick()
    }

    fun selectReference(ref: CalibrationReference) {
        if (ref.id !in offeredIds) return
        selectedId = ref.id
        val mm = ref.referenceMm.toFloat()
        if (maxBarPx > 0f && scale * mm > maxBarPx) {
            scale = CalibrationMath.clampScale(
                (maxBarPx / mm).coerceAtLeast(CalibrationMath.MIN_PX_PER_MM),
            )
        }
        tick()
    }

    PaperBackdrop(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            CalibrationTopBar(
                compact = isLandscape,
                onBack = onBack,
                onReset = {
                    // Reset only the measured scale. Keep the reference object the
                    // user picked so they can immediately re-align against it.
                    scale = systemScale
                    tick()
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StepBadge(34)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = effectiveRef.stepTitle,
                            color = Zh.Ink,
                            style = TextStyle(
                                fontFamily = Zh.Sans,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp,
                            ),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(Zh.Ink.copy(alpha = 0.06f))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = effectiveRef.valueLabel,
                                color = Zh.InkSoft,
                                style = TextStyle(
                                    fontFamily = Zh.Mono,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.1.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = effectiveRef.instruction,
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 11.5.sp,
                            lineHeight = 16.5.sp,
                        ),
                        maxLines = 2,
                    )
                }
            }

            Spacer(Modifier.height(5.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val shownReferences = if (offeredIds.isEmpty()) {
                    listOf(effectiveRef)
                } else {
                    CalibrationReferences.filter { it.id in offeredIds }
                }
                shownReferences.forEach { ref ->
                    ReferenceChip(
                        reference = ref,
                        selected = ref.id == effectiveRef.id,
                        onClick = { selectReference(ref) },
                    )
                }
                if (offeredIds.isNotEmpty() && offeredIds.size < CalibrationReferences.size) {
                    Text(
                        text = if (!isLandscape) "横屏可用更长参照" else "当前屏幕放不下更长参照",
                        color = Zh.InkFaint,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.15.sp,
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(start = 2.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(26.dp),
                color = Zh.PaperRaised,
                border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.8f)),
                shadowElevation = 3.dp,
            ) {
                CalibrationStage(
                    reference = effectiveRef,
                    scale = scale,
                    isLandscape = isLandscape,
                    startPadPx = startPadPx,
                    endPadPx = endPadPx,
                    onMeasured = { stageSize = it },
                    onBarLengthChange = { newBarPx ->
                        scale = CalibrationMath.clampScale(
                            newBarPx / effectiveRef.referenceMm.toFloat(),
                        )
                    },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NudgeGroup(
                    onMinus = { nudge(-1f) },
                    onPlus = { nudge(1f) },
                )
                Spacer(Modifier.weight(1f))
                ZhButton(
                    text = "保存校准",
                    onClick = {
                        if (CalibrationMath.isPlausible(scale)) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSaved(scale, effectiveRef)
                        }
                    },
                    kind = ZhButtonKind.Ink,
                    leadingGlyph = Glyph.Check,
                    height = 46.dp,
                    horizontalPadding = 18.dp,
                    fontSize = 14,
                )
            }
        }
    }
}

@Composable
private fun CalibrationTopBar(
    compact: Boolean,
    onBack: () -> Unit,
    onReset: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(start = 8.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconAction(
            glyph = Glyph.Back,
            contentDescription = "返回直尺",
            onClick = onBack,
            tint = Zh.Ink,
        )
        Spacer(Modifier.width(2.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "校准刻度",
                color = Zh.Ink,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    lineHeight = 22.sp,
                ),
                maxLines = 1,
            )
            if (!compact) {
                Text(
                    text = "对照实物，让每一格都准确",
                    color = Zh.InkSoft,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 10.5.sp,
                        lineHeight = 13.sp,
                        letterSpacing = 0.2.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
        ZhTextButton(
            text = "重置",
            onClick = onReset,
            color = Zh.InkSoft,
            fontSize = 12,
        )
    }
}

@Composable
private fun StepBadge(size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Zh.AccentSoft),
        contentAlignment = Alignment.Center,
    ) {
        GlyphIcon(
            glyph = Glyph.Target,
            tint = Zh.AccentDeep,
            modifier = Modifier.size((size * 0.5f).dp),
        )
    }
}

@Composable
private fun ReferenceChip(
    reference: CalibrationReference,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    val background = if (selected) Zh.Ink else Zh.PaperRaised
    val foreground = if (selected) Zh.PaperRaised else Zh.Ink
    Surface(
        onClick = onClick,
        modifier = Modifier.height(42.dp),
        shape = shape,
        color = background,
        contentColor = foreground,
        border = BorderStroke(1.dp, if (selected) Zh.Ink else Zh.Hairline.copy(alpha = 0.9f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = reference.chipTitle,
                color = foreground,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 12.5.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    letterSpacing = 0.15.sp,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun NudgeGroup(
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(Zh.PaperRaised)
            .border(1.dp, Zh.Hairline, RoundedCornerShape(50)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconAction(
            glyph = Glyph.Minus,
            contentDescription = "缩短标线 1 像素",
            onClick = onMinus,
            tint = Zh.Ink,
            glyphSize = 18.dp,
        )
        Text(
            text = "微调 1 px",
            color = Zh.InkSoft,
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp,
            ),
            maxLines = 1,
        )
        IconAction(
            glyph = Glyph.Plus,
            contentDescription = "伸长标线 1 像素",
            onClick = onPlus,
            tint = Zh.Ink,
            glyphSize = 18.dp,
        )
    }
}

@Composable
private fun CalibrationStage(
    reference: CalibrationReference,
    scale: Float,
    isLandscape: Boolean,
    startPadPx: Float,
    endPadPx: Float,
    onMeasured: (IntSize) -> Unit,
    onBarLengthChange: (Float) -> Unit,
) {
    val textMeasurer = rememberTextMeasurer()
    val pillStyle = remember {
        TextStyle(
            fontFamily = Zh.Mono,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp,
        )
    }
    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    var dragging by remember { mutableStateOf(false) }

    val latestScale by rememberUpdatedState(scale)
    val latestRef by rememberUpdatedState(reference)
    val latestLandscape by rememberUpdatedState(isLandscape)
    val latestStartPad by rememberUpdatedState(startPadPx)
    val latestEndPad by rememberUpdatedState(endPadPx)
    val latestSize by rememberUpdatedState(stageSize)
    val latestOnBarLengthChange by rememberUpdatedState(onBarLengthChange)

    fun handleCenter(
        box: IntSize,
        landscape: Boolean,
        ref: CalibrationReference,
        currentScale: Float,
        startPad: Float,
        endPad: Float,
    ): Offset {
        val mm = ref.referenceMm.toFloat()
        return if (landscape) {
            val maxBar = (box.width - startPad - endPad).coerceAtLeast(0f)
            Offset(startPad + (currentScale * mm).coerceIn(0f, maxBar), box.height / 2f)
        } else {
            val maxBar = (box.height - startPad - endPad).coerceAtLeast(0f)
            Offset(box.width / 2f, startPad + (currentScale * mm).coerceIn(0f, maxBar))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged {
                stageSize = it
                onMeasured(it)
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { down ->
                        val handle = handleCenter(
                            latestSize,
                            latestLandscape,
                            latestRef,
                            latestScale,
                            latestStartPad,
                            latestEndPad,
                        )
                        dragging = (down - handle).getDistance() <= 46.dp.toPx()
                    },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                    onDrag = { change, dragAmount ->
                        if (dragging) {
                            change.consume()
                            val landscape = latestLandscape
                            val box = latestSize
                            val axis = if (landscape) box.width.toFloat() else box.height.toFloat()
                            val maxBar = (axis - latestStartPad - latestEndPad).coerceAtLeast(1f)
                            val mm = latestRef.referenceMm.toFloat()
                            val minBar = (CalibrationMath.MIN_PX_PER_MM * mm).coerceAtMost(maxBar)
                            val delta = if (landscape) dragAmount.x else dragAmount.y
                            val newBar = (latestScale * mm + delta).coerceIn(minBar, maxBar)
                            latestOnBarLengthChange(newBar)
                        }
                    },
                )
            }
            .semantics {
                contentDescription =
                    "校准标线，参照：${reference.chipTitle}，${reference.valueLabel}。可拖动橙色端点，或用下方按钮按 1 像素微调。"
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val horizontal = isLandscape
            val axisLength = if (horizontal) size.width else size.height
            val maxBar = (axisLength - startPadPx - endPadPx).coerceAtLeast(0f)
            val mm = reference.referenceMm.toFloat()
            val barPx = (scale * mm).coerceIn(0f, maxBar)
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val capHalf = (if (horizontal) 30.dp else 52.dp).toPx()
            val bandThickness = 30.dp.toPx()
            val pillLayout = textMeasurer.measure(reference.valueLabel, pillStyle)
            val pillWidth = pillLayout.size.width + 22.dp.toPx()
            val pillHeight = pillLayout.size.height + 10.dp.toPx()
            val pillTextOffset = (pillWidth - pillLayout.size.width) / 2f
            val dash = PathEffect.dashPathEffect(
                floatArrayOf(2.5.dp.toPx(), 5.dp.toPx()),
                phase = 0f,
            )

            // Soft blueprint dots inside the stage.
            val dotStep = 22.dp.toPx()
            val dotColor = Zh.Ink.copy(alpha = 0.055f)
            var y = dotStep * 0.75f
            while (y < size.height) {
                var x = dotStep * 0.75f
                while (x < size.width) {
                    drawCircle(color = dotColor, radius = 0.85.dp.toPx(), center = Offset(x, y))
                    x += dotStep
                }
                y += dotStep
            }

            val startX = startPadPx
            val endX = startX + barPx
            val startY = startPadPx
            val endY = startY + barPx

            if (horizontal) {
                drawRoundRect(
                    color = Zh.AccentSoft.copy(alpha = 0.68f),
                    topLeft = Offset(startX, centerY - bandThickness / 2f),
                    size = Size(barPx, bandThickness),
                    cornerRadius = CornerRadius(bandThickness / 2f),
                )
                drawLine(
                    color = Zh.Accent.copy(alpha = 0.45f),
                    start = Offset(startX, centerY),
                    end = Offset(endX, centerY),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = dash,
                )
                drawLine(
                    color = Zh.Ink,
                    start = Offset(startX, centerY - capHalf),
                    end = Offset(startX, centerY + capHalf),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Zh.Accent,
                    start = Offset(endX, centerY - capHalf),
                    end = Offset(endX, centerY + capHalf),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                val pillLeft = startX + barPx / 2f - pillWidth / 2f
                val pillTop = centerY - pillHeight / 2f
                drawRoundRect(
                    color = Zh.Ink,
                    topLeft = Offset(pillLeft, pillTop),
                    size = Size(pillWidth, pillHeight),
                    cornerRadius = CornerRadius(pillHeight / 2f),
                )
                drawText(
                    textLayoutResult = pillLayout,
                    topLeft = Offset(pillLeft + pillTextOffset, centerY - pillLayout.size.height / 2f),
                    color = Zh.PaperRaised,
                )
            } else {
                drawRoundRect(
                    color = Zh.AccentSoft.copy(alpha = 0.68f),
                    topLeft = Offset(centerX - bandThickness / 2f, startY),
                    size = Size(bandThickness, barPx),
                    cornerRadius = CornerRadius(bandThickness / 2f),
                )
                drawLine(
                    color = Zh.Accent.copy(alpha = 0.45f),
                    start = Offset(centerX, startY),
                    end = Offset(centerX, endY),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = dash,
                )
                drawLine(
                    color = Zh.Ink,
                    start = Offset(centerX - capHalf, startY),
                    end = Offset(centerX + capHalf, startY),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Zh.Accent,
                    start = Offset(centerX - capHalf, endY),
                    end = Offset(centerX + capHalf, endY),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                val pillLeft = centerX - pillWidth / 2f
                val pillTop = startY + barPx / 2f - pillHeight / 2f
                drawRoundRect(
                    color = Zh.Ink,
                    topLeft = Offset(pillLeft, pillTop),
                    size = Size(pillWidth, pillHeight),
                    cornerRadius = CornerRadius(pillHeight / 2f),
                )
                drawText(
                    textLayoutResult = pillLayout,
                    topLeft = Offset(pillLeft + pillTextOffset, startY + barPx / 2f - pillLayout.size.height / 2f),
                    color = Zh.PaperRaised,
                )
            }

            val handle = if (horizontal) {
                Offset(endX, centerY)
            } else {
                Offset(centerX, endY)
            }
            val outerRadius = (if (dragging) 28.dp else 26.dp).toPx()
            val innerRadius = (if (dragging) 23.dp else 21.dp).toPx()
            drawCircle(
                color = Zh.Ink.copy(alpha = 0.08f),
                radius = outerRadius + 1.5.dp.toPx(),
                center = Offset(handle.x, handle.y + 2.dp.toPx()),
            )
            drawCircle(
                color = Zh.PaperRaised,
                radius = outerRadius,
                center = handle,
            )
            drawCircle(
                color = Zh.Hairline,
                radius = outerRadius,
                center = handle,
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = Zh.Accent,
                radius = innerRadius,
                center = handle,
            )
            val gripHalf = 6.dp.toPx()
            val gripGap = 4.5.dp.toPx()
            for (i in -1..1) {
                drawLine(
                    color = Zh.PaperRaised,
                    start = Offset(handle.x - gripHalf, handle.y + i * gripGap),
                    end = Offset(handle.x + gripHalf, handle.y + i * gripGap),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        Text(
            text = "${formatScale(scale)} px/mm",
            color = Zh.InkFaint.copy(alpha = 0.85f),
            style = TextStyle(
                fontFamily = Zh.Mono,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp,
            ),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 14.dp, top = 11.dp),
        )
    }
}

private fun formatScale(scale: Float): String = String.format(Locale.US, "%.3f", scale)
