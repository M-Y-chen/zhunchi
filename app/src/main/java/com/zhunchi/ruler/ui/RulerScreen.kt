package com.zhunchi.ruler.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.core.RulerUnit
import com.zhunchi.ruler.ui.components.BrandMark
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.GlyphIcon
import com.zhunchi.ruler.ui.components.IconAction
import com.zhunchi.ruler.ui.components.ZhButton
import com.zhunchi.ruler.ui.components.ZhButtonKind
import com.zhunchi.ruler.ui.components.ZhTextButton
import com.zhunchi.ruler.ui.theme.PaperBackdrop
import com.zhunchi.ruler.ui.theme.Zh

@Composable
fun RulerScreen(
    unit: RulerUnit,
    pxPerMm: Float,
    calibrated: Boolean,
    savedNotice: String? = null,
    setupDismissed: Boolean = false,
    onDismissSetup: () -> Unit = {},
    onSelectUnit: (RulerUnit) -> Unit,
    onCalibrate: () -> Unit,
    onAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLandscape = LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp }
    val haptics = LocalHapticFeedback.current
    var flipped by rememberSaveable { mutableStateOf(false) }

    fun tick() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    PaperBackdrop(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ),
        ) {
            RulerTopBar(
                calibrated = calibrated,
                flipped = flipped,
                isLandscape = isLandscape,
                onFlip = {
                    tick()
                    flipped = !flipped
                },
                onCalibrate = onCalibrate,
                onAbout = onAbout,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                RulerCanvas(
                    unit = unit,
                    pxPerMm = pxPerMm,
                    horizontal = isLandscape,
                    flipped = flipped,
                    calibrated = calibrated,
                    modifier = Modifier.fillMaxSize(),
                )

                val showSetup = !calibrated && !setupDismissed
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            start = if (isLandscape) 14.dp else 104.dp,
                            end = 14.dp,
                            bottom = 12.dp,
                        ),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    if (showSetup) {
                        SetupCard(
                            compact = isLandscape,
                            onCalibrate = onCalibrate,
                            onDismiss = {
                                tick()
                                onDismissSetup()
                            },
                        )
                    } else {
                        WorkspaceHint(
                            calibrated = calibrated,
                            onClick = if (calibrated) {
                                null
                            } else {
                                {
                                    onDismissSetup()
                                    onCalibrate()
                                }
                            },
                        )
                    }
                }
            }

            RulerDock(
                unit = unit,
                calibrated = calibrated,
                savedNotice = savedNotice,
                onSelectUnit = { next ->
                    if (next != unit) {
                        tick()
                        onSelectUnit(next)
                    }
                },
                onCalibrate = onCalibrate,
            )
        }
    }
}

@Composable
private fun RulerTopBar(
    calibrated: Boolean,
    flipped: Boolean,
    isLandscape: Boolean,
    onFlip: () -> Unit,
    onCalibrate: () -> Unit,
    onAbout: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandMark(Modifier.size(34.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "准尺",
                color = Zh.Ink,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    lineHeight = 23.sp,
                ),
                maxLines = 1,
            )
            Text(
                text = "屏幕直尺 · 无广告",
                color = Zh.InkSoft,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.8.sp,
                    lineHeight = 13.sp,
                ),
                maxLines = 1,
            )
        }
        CalibrationPill(calibrated = calibrated, onClick = onCalibrate)
        Spacer(Modifier.width(2.dp))
        IconAction(
            glyph = if (isLandscape) Glyph.FlipHorizontal else Glyph.FlipVertical,
            contentDescription = if (flipped) "恢复默认零点" else "翻转零点",
            onClick = onFlip,
            tint = Zh.Ink,
            glyphSize = 21.dp,
        )
        IconAction(
            glyph = Glyph.Info,
            contentDescription = "关于与精度说明",
            onClick = onAbout,
            tint = Zh.Ink,
            glyphSize = 21.dp,
        )
    }
}

@Composable
private fun CalibrationPill(
    calibrated: Boolean,
    onClick: () -> Unit,
) {
    val dotColor = if (calibrated) Zh.Success else Zh.Warning
    val background = if (calibrated) Zh.SuccessSoft.copy(alpha = 0.92f) else Zh.WarningSoft.copy(alpha = 0.94f)
    val label = if (calibrated) "已校准" else "未校准"
    val description = if (calibrated) "校准状态：已校准，点击重新校准" else "校准状态：未校准，点击校准"
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .height(32.dp)
                .clip(RoundedCornerShape(50))
                .background(background)
                .border(1.dp, dotColor.copy(alpha = 0.16f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = dotColor,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SetupCard(
    compact: Boolean,
    onCalibrate: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Zh.PaperRaised,
        border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.85f)),
        shadowElevation = 6.dp,
    ) {
        if (compact) {
            Row(
                modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TargetBadge(size = 34)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "先校准，再测量",
                        color = Zh.Ink,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.2.sp,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = "系统报告的 DPI 只是估算",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                ZhButton(
                    text = "开始校准",
                    onClick = onCalibrate,
                    kind = ZhButtonKind.Accent,
                    leadingGlyph = Glyph.Target,
                    height = 40.dp,
                    horizontalPadding = 14.dp,
                    fontSize = 12,
                )
                Spacer(Modifier.width(2.dp))
                ZhTextButton(text = "先用估算", onClick = onDismiss, fontSize = 12)
            }
        } else {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TargetBadge(size = 36)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "先校准，再测量",
                            color = Zh.Ink,
                            style = TextStyle(
                                fontFamily = Zh.Sans,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.3.sp,
                            ),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "系统报告的 DPI 只是估算",
                            color = Zh.InkSoft,
                            style = TextStyle(fontFamily = Zh.Sans, fontSize = 11.5.sp),
                        )
                    }
                }
                Spacer(Modifier.height(11.dp))
                Text(
                    text = "拿一张银行卡或一把直尺，对齐标线。\n约 20 秒，让每一格都准确。",
                    color = Zh.InkSoft,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                    ),
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ZhButton(
                        text = "开始校准",
                        onClick = onCalibrate,
                        kind = ZhButtonKind.Accent,
                        leadingGlyph = Glyph.Target,
                        height = 42.dp,
                        horizontalPadding = 16.dp,
                        fontSize = 13,
                    )
                    Spacer(Modifier.width(2.dp))
                    ZhTextButton(text = "先用估算", onClick = onDismiss)
                }
            }
        }
    }
}

@Composable
private fun TargetBadge(size: Int) {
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
private fun WorkspaceHint(
    calibrated: Boolean,
    onClick: (() -> Unit)?,
) {
    val shape = RoundedCornerShape(50)
    val background = if (calibrated) {
        Zh.PaperRaised.copy(alpha = 0.9f)
    } else {
        Zh.WarningSoft.copy(alpha = 0.94f)
    }
    val borderColor = if (calibrated) Zh.Hairline.copy(alpha = 0.8f) else Zh.Warning.copy(alpha = 0.18f)
    val dotColor = if (calibrated) Zh.Accent else Zh.Warning
    val textColor = if (calibrated) Zh.InkSoft else Zh.Warning
    val label = if (calibrated) "边缘对齐 0 线，读取另一端" else "系统估算中 · 点此校准"
    Row(
        modifier = Modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .background(background)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = textColor,
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.15.sp,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun RulerDock(
    unit: RulerUnit,
    calibrated: Boolean,
    savedNotice: String?,
    onSelectUnit: (RulerUnit) -> Unit,
    onCalibrate: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = Zh.PaperRaised,
        border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.65f)),
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 11.dp, bottom = 11.dp),
        ) {
            UnitSelector(selected = unit, onSelect = onSelectUnit)
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = unit.graduationSummary,
                        color = Zh.Ink,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.15.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val statusColor = when {
                            savedNotice != null -> Zh.Accent
                            calibrated -> Zh.Success
                            else -> Zh.InkFaint
                        }
                        val statusTextColor = when {
                            savedNotice != null -> Zh.Ink
                            calibrated -> Zh.Success
                            else -> Zh.InkSoft
                        }
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = savedNotice
                                ?: if (calibrated) "已按实物校准" else "系统估算，建议校准",
                            color = statusTextColor,
                            style = TextStyle(
                                fontFamily = Zh.Sans,
                                fontSize = 10.5.sp,
                                fontWeight = if (savedNotice != null) FontWeight.SemiBold else FontWeight.Medium,
                                letterSpacing = 0.15.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                ZhButton(
                    text = if (calibrated) "重新校准" else "校准刻度",
                    onClick = onCalibrate,
                    kind = if (calibrated) ZhButtonKind.Outline else ZhButtonKind.Accent,
                    leadingGlyph = Glyph.Target,
                    height = 44.dp,
                    horizontalPadding = 15.dp,
                    fontSize = 13,
                )
            }
        }
    }
}

@Composable
private fun UnitSelector(
    selected: RulerUnit,
    onSelect: (RulerUnit) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Zh.Ink.copy(alpha = 0.055f))
            .padding(3.dp)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RulerUnit.entries.forEach { unit ->
            val isSelected = unit == selected
            val background by animateColorAsState(
                targetValue = if (isSelected) Zh.Ink else Color.Transparent,
                animationSpec = tween(180),
                label = "unitChipBg",
            )
            val foreground by animateColorAsState(
                targetValue = if (isSelected) Zh.PaperRaised else Zh.InkSoft,
                animationSpec = tween(180),
                label = "unitChipFg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(13.dp))
                    .background(background)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(unit) },
                    )
                    .semantics { contentDescription = "${unit.displayName} ${unit.symbol}" },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = unit.symbol,
                    color = foreground,
                    style = TextStyle(
                        fontFamily = Zh.Mono,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = 0.3.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}
