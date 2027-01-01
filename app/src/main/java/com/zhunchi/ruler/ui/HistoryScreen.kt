package com.zhunchi.ruler.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.data.MeasurementKind
import com.zhunchi.ruler.data.MeasurementRecord
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.GlyphIcon
import com.zhunchi.ruler.ui.components.ZhButton
import com.zhunchi.ruler.ui.components.ZhButtonKind
import com.zhunchi.ruler.ui.components.ZhTextButton
import com.zhunchi.ruler.ui.theme.Zh
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal fun measurementAccent(kind: MeasurementKind): Color = when (kind) {
    MeasurementKind.RULER -> Zh.Accent
    MeasurementKind.SOUND -> Zh.Warning
    MeasurementKind.MAGNETIC -> Zh.MarkerB
    MeasurementKind.LEVEL -> Zh.Success
}

internal fun measurementGlyph(kind: MeasurementKind): Glyph = when (kind) {
    MeasurementKind.RULER -> Glyph.Target
    MeasurementKind.SOUND -> Glyph.Sound
    MeasurementKind.MAGNETIC -> Glyph.Magnet
    MeasurementKind.LEVEL -> Glyph.Level
}

private val recordTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MM-dd HH:mm", Locale.CHINA)

internal fun formatRecordTime(timestampMillis: Long): String =
    Instant.ofEpochMilli(timestampMillis)
        .atZone(ZoneId.systemDefault())
        .format(recordTimeFormatter)

@Composable
internal fun MeasurementRecordRow(
    record: MeasurementRecord,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null,
) {
    val accent = measurementAccent(record.kind)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            GlyphIcon(
                glyph = measurementGlyph(record.kind),
                tint = accent,
                modifier = Modifier.size(19.dp),
                strokeWidth = 1.8.dp,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = record.kind.label,
                    color = accent,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatRecordTime(record.timestampMillis),
                    color = Zh.InkFaint,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = record.valueText,
                color = Zh.Ink,
                style = TextStyle(
                    fontFamily = Zh.Mono,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 25.sp,
                    letterSpacing = (-0.2).sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (record.detailText.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = record.detailText,
                    color = Zh.InkSoft,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onDelete != null) {
            Spacer(Modifier.width(2.dp))
            ZhTextButton(
                text = "删除",
                onClick = onDelete,
                color = Zh.InkSoft,
                fontSize = 11,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
    }
}

@Composable
fun MeasurementHistoryScreen(
    records: List<MeasurementRecord>,
    onBack: () -> Unit,
    onAbout: () -> Unit,
    onDelete: (Long) -> Unit,
    onClear: () -> Unit,
) {
    var showClearDialog by remember { mutableStateOf(false) }
    ToolboxPage(
        title = "测量记录",
        subtitle = "仅保存在本机 · 最多 100 条",
        onBack = onBack,
        onAbout = onAbout,
    ) {
        if (records.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "共 ${records.size} 条",
                    color = Zh.InkSoft,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                ZhTextButton(
                    text = "清空全部",
                    onClick = { showClearDialog = true },
                    color = Zh.AccentDeep,
                    fontSize = 12,
                )
            }
            Spacer(Modifier.height(4.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Zh.PaperRaised,
                border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 5.dp)) {
                    records.forEachIndexed { index, record ->
                        MeasurementRecordRow(
                            record = record,
                            onDelete = { onDelete(record.timestampMillis) },
                        )
                        if (index != records.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(Zh.Hairline.copy(alpha = 0.55f)),
                            )
                        }
                    }
                }
            }
        } else {
            Spacer(Modifier.height(22.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Zh.PaperRaised,
                border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Zh.Ink.copy(alpha = 0.06f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        GlyphIcon(
                            glyph = Glyph.History,
                            tint = Zh.InkSoft,
                            modifier = Modifier.size(27.dp),
                            strokeWidth = 1.8.dp,
                        )
                    }
                    Spacer(Modifier.height(13.dp))
                    Text(
                        text = "还没有测量记录",
                        color = Zh.Ink,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = "在直尺、分贝计、磁场计或水平仪里点「保存读数」，记录会留在这里。数据只保存在本机，可逐条删除或清空。",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        ),
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        InfoCallout(
            text = "记录包含类型、读数、补充信息和保存时间，保存在应用私有存储；不上传、不参与系统备份。卸载应用或在系统设置中清除应用数据会删除全部记录。",
            glyph = Glyph.History,
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = Zh.PaperRaised,
            titleContentColor = Zh.Ink,
            textContentColor = Zh.InkSoft,
            title = {
                Text(
                    text = "清空全部测量记录？",
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            },
            text = {
                Text(
                    text = "将删除本机保存的 ${records.size} 条记录，此操作不可恢复。直尺校准和单位偏好不受影响。",
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    ),
                )
            },
            confirmButton = {
                ZhButton(
                    text = "清空记录",
                    onClick = {
                        onClear()
                        showClearDialog = false
                    },
                    kind = ZhButtonKind.Accent,
                    height = 42.dp,
                )
            },
            dismissButton = {
                ZhTextButton(
                    text = "取消",
                    onClick = { showClearDialog = false },
                    fontSize = 13,
                )
            },
        )
    }
}
