package com.zhunchi.ruler.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.ui.components.BrandMark
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.GlyphIcon
import com.zhunchi.ruler.ui.components.IconAction
import com.zhunchi.ruler.ui.theme.PaperBackdrop
import com.zhunchi.ruler.ui.theme.Zh

/**
 * Shared page shell for every tool outside the ruler. It keeps the paper/ink
 * language, a single back affordance and a 48 dp touch target for About.
 */
@Composable
internal fun ToolboxPage(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)?,
    onAbout: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    PaperBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ),
        ) {
            ToolboxTopBar(
                title = title,
                subtitle = subtitle,
                onBack = onBack,
                onAbout = onAbout,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp),
                content = content,
            )
        }
    }
}

@Composable
internal fun ToolboxTopBar(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)?,
    onAbout: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .padding(start = if (onBack != null) 8.dp else 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconAction(
                glyph = Glyph.Back,
                contentDescription = "返回测量工具箱",
                onClick = onBack,
                tint = Zh.Ink,
                glyphSize = 21.dp,
            )
            Spacer(Modifier.width(2.dp))
        } else {
            BrandMark(Modifier.size(34.dp))
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = Zh.Ink,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                    lineHeight = 23.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = Zh.InkSoft,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp,
                    lineHeight = 13.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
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
internal fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = Zh.InkSoft,
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.3.sp,
            ),
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) trailing()
    }
}

@Composable
internal fun StatusChip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = color,
        style = TextStyle(
            fontFamily = Zh.Sans,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
        ),
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.11f))
            .padding(horizontal = 9.dp, vertical = 5.dp),
    )
}

@Composable
internal fun InfoCallout(
    text: String,
    modifier: Modifier = Modifier,
    tint: Color = Zh.InkSoft,
    glyph: Glyph = Glyph.Info,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Zh.PaperRaised,
        border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            GlyphIcon(
                glyph = glyph,
                tint = tint,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(16.dp),
                strokeWidth = 1.7.dp,
            )
            Spacer(Modifier.width(9.dp))
            Text(
                text = text,
                color = Zh.InkSoft,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                ),
            )
        }
    }
}

@Composable
internal fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = Zh.Ink,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Zh.PaperRaised,
        border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.7f)),
    ) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 11.dp)) {
            Text(
                text = label,
                color = Zh.InkSoft,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.3.sp,
                ),
                maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                color = accent,
                style = TextStyle(
                    fontFamily = Zh.Mono,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 19.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * A quiet line chart used by the sound and magnetic tools. Values outside the
 * fixed range are clamped so a bad sensor sample cannot draw outside the card.
 */
@Composable
internal fun TrendChart(
    values: List<Float>,
    minValue: Float,
    maxValue: Float,
    lineColor: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .semantics { this.contentDescription = contentDescription },
    ) {
        val span = (maxValue - minValue).takeIf { it > 0.001f } ?: 1f
        fun yFor(value: Float): Float {
            val fraction = ((value - minValue) / span).coerceIn(0f, 1f)
            return size.height - fraction * size.height
        }
        for (fraction in listOf(0f, 0.5f, 1f)) {
            val y = size.height * fraction
            drawLine(
                color = Zh.Hairline.copy(alpha = 0.75f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
            )
        }
        if (values.size >= 2) {
            val path = Path()
            values.forEachIndexed { index, value ->
                val x = size.width * index / (values.size - 1)
                val y = yFor(value)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            val lastX = size.width
            val lastY = yFor(values.last())
            drawCircle(
                color = Zh.PaperRaised,
                radius = 5.dp.toPx(),
                center = Offset(lastX, lastY),
            )
            drawCircle(
                color = lineColor,
                radius = 3.dp.toPx(),
                center = Offset(lastX, lastY),
            )
        }
    }
}

@Composable
internal fun DotLabel(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = Zh.InkSoft,
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

@Composable
internal fun ToolCard(
    title: String,
    subtitle: String,
    status: String,
    glyph: Glyph,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(170.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "$title，$subtitle" },
        shape = RoundedCornerShape(24.dp),
        color = Zh.PaperRaised,
        border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(15.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    GlyphIcon(
                        glyph = glyph,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 1.8.dp,
                    )
                }
                Spacer(Modifier.weight(1f))
                GlyphIcon(
                    glyph = Glyph.ArrowRight,
                    tint = Zh.InkFaint,
                    modifier = Modifier.size(17.dp),
                    strokeWidth = 1.7.dp,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                color = Zh.Ink,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    lineHeight = 22.sp,
                ),
                maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = Zh.InkSoft,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = status,
                color = accent,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
