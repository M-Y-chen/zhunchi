package com.zhunchi.ruler.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.ui.theme.Zh

/** Round 48 dp icon button used in the top bars and the calibration nudge control. */
@Composable
fun IconAction(
    glyph: Glyph,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Zh.Ink,
    glyphSize: Dp = 22.dp,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        GlyphIcon(
            glyph = glyph,
            tint = if (enabled) tint else tint.copy(alpha = 0.32f),
            modifier = Modifier.size(glyphSize),
        )
    }
}

enum class ZhButtonKind {
    /** High-emphasis ink pill for the primary action. */
    Ink,
    /** Vermilion pill reserved for "calibrate now". */
    Accent,
    /** Quiet outlined pill for secondary actions. */
    Outline,
    /** Paper-on-ink pill used inside raised cards. */
    Raised,
}

@Composable
fun ZhButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ZhButtonKind = ZhButtonKind.Ink,
    leadingGlyph: Glyph? = null,
    enabled: Boolean = true,
    height: Dp = 46.dp,
    horizontalPadding: Dp = 18.dp,
    fontSize: Int = 14,
    contentDescription: String? = null,
) {
    val shape = RoundedCornerShape(50)
    val background = when (kind) {
        ZhButtonKind.Ink -> Zh.Ink
        ZhButtonKind.Accent -> Zh.Accent
        ZhButtonKind.Outline -> Color.Transparent
        ZhButtonKind.Raised -> Zh.Paper
    }
    val foreground = when (kind) {
        ZhButtonKind.Ink -> Zh.PaperRaised
        ZhButtonKind.Accent -> Zh.White
        ZhButtonKind.Outline -> Zh.Ink
        ZhButtonKind.Raised -> Zh.Ink
    }
    val borderColor = when (kind) {
        ZhButtonKind.Outline -> Zh.Ink.copy(alpha = 0.22f)
        ZhButtonKind.Raised -> Zh.Hairline
        else -> Color.Transparent
    }
    val alpha = if (enabled) 1f else 0.42f

    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(background.copy(alpha = background.alpha * alpha))
            .border(1.dp, borderColor.copy(alpha = borderColor.alpha * alpha), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .then(
                if (enabled) {
                    Modifier
                } else {
                    Modifier.semantics { disabled() }
                },
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingGlyph != null) {
                GlyphIcon(
                    glyph = leadingGlyph,
                    tint = foreground.copy(alpha = alpha),
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 1.8.dp,
                )
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                color = foreground.copy(alpha = alpha),
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Text-only button with a 48 dp touch target. */
@Composable
fun ZhTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Zh.InkSoft,
    enabled: Boolean = true,
    fontSize: Int = 13,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) color else color.copy(alpha = 0.35f),
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp,
            ),
            maxLines = 1,
        )
    }
}
