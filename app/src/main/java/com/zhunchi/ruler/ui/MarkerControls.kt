package com.zhunchi.ruler.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.core.MarkerMath
import com.zhunchi.ruler.core.RulerUnit
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.ZhButton
import com.zhunchi.ruler.ui.components.ZhButtonKind
import com.zhunchi.ruler.ui.theme.Zh

/**
 * Live A→B measurement readout.
 *
 * [idleLabel] lets the landscape dock keep showing the current unit's division
 * summary while B is absent; in portrait that summary lives in the row below.
 */
@Composable
internal fun MarkerReadoutText(
    unit: RulerUnit,
    calibrated: Boolean,
    markerA: Float,
    markerB: Float?,
    showMillimetres: Boolean,
    modifier: Modifier = Modifier,
    idleLabel: String? = null,
    notice: String? = null,
) {
    val distance = MarkerMath.distanceMm(markerA, markerB)
    val estimateSuffix = if (calibrated) "" else " · 系统估算"
    val label = notice ?: when {
        distance != null -> "A → B 距离$estimateSuffix"
        idleLabel != null -> "$idleLabel$estimateSuffix"
        else -> "标线测距$estimateSuffix"
    }
    val labelColor = when {
        notice != null -> Zh.Accent
        calibrated -> Zh.InkSoft
        else -> Zh.Warning
    }

    Column(modifier = modifier) {
        Text(
            text = label,
            color = labelColor,
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp,
                lineHeight = 14.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (distance != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = MarkerMath.formatDistance(distance, unit),
                    color = Zh.Ink,
                    style = TextStyle(
                        fontFamily = Zh.Mono,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        lineHeight = 26.sp,
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                val secondary = if (showMillimetres) MarkerMath.secondaryMillimeters(distance, unit) else null
                if (secondary != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "≈ $secondary",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Mono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 15.sp,
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        } else {
            Text(
                text = "点 ＋ 添加终点 B",
                color = Zh.InkSoft,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.1.sp,
                    lineHeight = 26.sp,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The single add/delete key for the B endpoint marker. */
@Composable
internal fun MarkerToggleButton(
    hasEnd: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = if (hasEnd) "删除 B 标线" else "添加 B 标线"
    ZhButton(
        text = if (hasEnd) "删除 B" else "添加 B",
        onClick = onClick,
        modifier = modifier,
        kind = if (hasEnd) ZhButtonKind.Outline else ZhButtonKind.Ink,
        leadingGlyph = if (hasEnd) Glyph.Minus else Glyph.Plus,
        height = 42.dp,
        horizontalPadding = 12.dp,
        fontSize = 12,
        contentDescription = description,
    )
}
