package com.zhunchi.ruler.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.core.RulerUnit
import com.zhunchi.ruler.data.MeasurementRecord
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.ZhTextButton
import com.zhunchi.ruler.ui.theme.Zh

@Composable
fun ToolboxHomeScreen(
    records: List<MeasurementRecord>,
    calibrated: Boolean,
    unit: RulerUnit,
    onOpenRuler: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenMagnetic: () -> Unit,
    onOpenLevel: () -> Unit,
    onOpenHistory: () -> Unit,
    onAbout: () -> Unit,
) {
    ToolboxPage(
        title = "准尺",
        subtitle = "现场测量工具箱",
        onBack = null,
        onAbout = onAbout,
    ) {
        Spacer(Modifier.height(6.dp))
        Text(
            text = "把手机，变成随身的\n测量工具箱。",
            color = Zh.Ink,
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 36.sp,
                letterSpacing = (-0.3).sp,
            ),
        )
        Spacer(Modifier.height(9.dp))
        Text(
            text = "屏幕直尺、分贝计、磁场计与水平仪，四种现场测量装进同一部手机。离线可用，不设账号，读数只留在本机。",
            color = Zh.InkSoft,
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
            ),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusChip(text = "离线运行", color = Zh.InkSoft)
            StatusChip(text = "无账号", color = Zh.InkSoft)
            StatusChip(text = "本地记录", color = Zh.Success)
        }
        Spacer(Modifier.height(18.dp))

        SectionLabel(text = "选择工具")
        Spacer(Modifier.height(9.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ToolCard(
                title = "直尺",
                subtitle = "实物校准 · 五种单位\nA/B 双标线测距",
                status = if (calibrated) "已校准 · ${unit.symbol}" else "未校准 · 可先校准",
                glyph = Glyph.Target,
                accent = Zh.Accent,
                onClick = onOpenRuler,
                modifier = Modifier.weight(1f),
            )
            ToolCard(
                title = "分贝计",
                subtitle = "环境噪声 · 峰值与平均\n实时趋势",
                status = "参考级 · 按需使用麦克风",
                glyph = Glyph.Sound,
                accent = Zh.Warning,
                onClick = onOpenSound,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ToolCard(
                title = "磁场计",
                subtitle = "磁感应强度 · 三轴分量\n峰值保持",
                status = "磁力计 · 无需权限",
                glyph = Glyph.Magnet,
                accent = Zh.MarkerB,
                onClick = onOpenMagnetic,
                modifier = Modifier.weight(1f),
            )
            ToolCard(
                title = "水平仪",
                subtitle = "气泡水平 · 倾角读数\n可归零校准",
                status = "加速度计 · 无需权限",
                glyph = Glyph.Level,
                accent = Zh.Success,
                onClick = onOpenLevel,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(20.dp))

        SectionLabel(
            text = "测量记录",
            trailing = {
                ZhTextButton(
                    text = if (records.isEmpty()) "查看记录" else "全部 ${records.size} 条",
                    onClick = onOpenHistory,
                    color = Zh.AccentDeep,
                    fontSize = 11,
                )
            },
        )
        Spacer(Modifier.height(6.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable(role = Role.Button, onClick = onOpenHistory),
            shape = RoundedCornerShape(22.dp),
            color = Zh.PaperRaised,
            border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
        ) {
            if (records.isEmpty()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
                    Text(
                        text = "还没有保存的读数",
                        color = Zh.Ink,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "在任一工具里点「保存读数」，测量结果会按时间留在这里，方便前后对照。",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 11.5.sp,
                            lineHeight = 17.sp,
                        ),
                    )
                }
            } else {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                    records.take(2).forEachIndexed { index, record ->
                        MeasurementRecordRow(record = record)
                        if (index != records.take(2).lastIndex) {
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
        }
        Spacer(Modifier.height(16.dp))
        InfoCallout(
            text = "首次进入分贝计并点击开始测量时才会请求麦克风权限；音频只用于实时计算，不保存、不上传。磁场计与水平仪读取传感器，不需要额外权限。",
            tint = Zh.InkSoft,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "版本 1.3.0 · 开发者 陈名洋",
            color = Zh.InkFaint,
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 10.5.sp,
                letterSpacing = 0.2.sp,
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(2.dp))
    }
}
