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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.core.RulerUnit
import com.zhunchi.ruler.data.Calibration
import com.zhunchi.ruler.data.PrivacyPolicy
import com.zhunchi.ruler.ui.components.BrandMark
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.IconAction
import com.zhunchi.ruler.ui.components.ZhButton
import com.zhunchi.ruler.ui.components.ZhButtonKind
import com.zhunchi.ruler.ui.components.ZhTextButton
import com.zhunchi.ruler.ui.theme.Zh
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutSheet(
    calibrated: Boolean,
    calibration: Calibration?,
    currentUnit: RulerUnit,
    onDismiss: () -> Unit,
    onOpenCalibration: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onClearCalibration: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Zh.PaperRaised,
        contentColor = Zh.Ink,
        scrimColor = Zh.Ink.copy(alpha = 0.36f),
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 2.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Zh.Ink.copy(alpha = 0.2f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(Modifier.size(44.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "准尺",
                        color = Zh.Ink,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            lineHeight = 25.sp,
                        ),
                    )
                    Text(
                        text = "屏幕直尺 · 版本 1.2.1",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.4.sp,
                        ),
                    )
                }
                IconAction(
                    glyph = Glyph.Close,
                    contentDescription = "关闭说明",
                    onClick = onDismiss,
                    tint = Zh.InkSoft,
                    glyphSize = 19.dp,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "把手机屏幕，变成一把准确、克制的直尺。",
                color = Zh.InkSoft,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                ),
            )

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(thickness = 1.dp, color = Zh.Hairline.copy(alpha = 0.75f))
            Spacer(Modifier.height(18.dp))

            AboutSection(number = "01", title = "为什么更准") {
                Text(
                    text = "系统报告的 DPI 只是厂商估算。拿一张银行卡/身份证，或一把直尺，对照屏幕上的标线，就能得到这台设备专属的 px/mm。",
                    color = Zh.InkSoft,
                    style = bodyStyle(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "校准结果只保存在本机；切换屏幕、改变分辨率或折叠屏内外屏切换后，应用会提示重新校准，绝不会悄悄沿用旧数值。",
                    color = Zh.InkSoft,
                    style = bodyStyle(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "量程内任意两点都能测：拖动橙色 A 起点标线，点底部「添加 B」增加终点标线，两条标线之间的读数会自动显示；再用右下角按钮删除 B。",
                    color = Zh.InkSoft,
                    style = bodyStyle(),
                )
            }

            Spacer(Modifier.height(18.dp))
            AboutSection(number = "02", title = "单位与分度") {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    RulerUnit.entries.forEach { unit ->
                        UnitInfoRow(unit = unit, active = unit == currentUnit)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            AboutSection(number = "03", title = "怎么读") {
                StepRow(number = "1", title = "先校准", body = "在直尺页点「校准刻度」，按提示让两条标线与实物重合。")
                StepRow(number = "2", title = "对齐 A 起点", body = "拖动橙色 A 标线，让它对齐物体的一端。A 标线可以放在量程内任意位置。")
                StepRow(number = "3", title = "添加并拖动 B", body = "点底部「添加 B」，把深色 B 标线拖到物体另一端；底部会实时显示 A→B 的距离。点「删除 B」收起终点标线。")
                StepRow(number = "4", title = "也可以直接读刻度", body = "刻度本身固定不动。旋转手机自动切换横/竖；右上角可翻转刻度方向，A/B 标线会随刻度一起翻转，读数不变。")
            }

            Spacer(Modifier.height(18.dp))
            AboutSection(number = "04", title = "校准与精度") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Zh.Paper,
                    border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.8f)),
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        if (calibrated && calibration != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Zh.Success),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "当前使用实物校准",
                                    color = Zh.Success,
                                    style = TextStyle(
                                        fontFamily = Zh.Sans,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                )
                            }
                            Spacer(Modifier.height(7.dp))
                            Text(
                                text = "${formatScale(calibration.pxPerMm)} px/mm · 1 cm = ${
                                    formatPx(calibration.pxPerMm * 10f)
                                } px",
                                color = Zh.Ink,
                                style = TextStyle(
                                    fontFamily = Zh.Mono,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.1.sp,
                                ),
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "参照：${calibration.referenceLabel}",
                                color = Zh.InkSoft,
                                style = TextStyle(
                                    fontFamily = Zh.Sans,
                                    fontSize = 11.5.sp,
                                ),
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Zh.Warning),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "当前使用系统估算，尚未校准",
                                    color = Zh.Warning,
                                    style = TextStyle(
                                        fontFamily = Zh.Sans,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                )
                            }
                            Spacer(Modifier.height(7.dp))
                            Text(
                                text = "系统的 DPI 往往只是近似值，建议先用实物校准一次再测量。",
                                color = Zh.InkSoft,
                                style = bodyStyle(),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "校准后的误差主要来自屏幕像素分辨率、参照物与拖动对位。对精度要求高时，请用同一参照物或真实卡尺复核。",
                            color = Zh.InkSoft,
                            style = bodyStyle(fontSize = 11.5f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            AboutSection(number = "05", title = "隐私与开发者") {
                Text(
                    text = "不申请任何用户权限，也不声明联网权限；没有统计、崩溃上报或推送 SDK，也没有账号系统。应用不收集、不上传任何数据；校准、单位偏好与隐私同意版本只保存在本机应用私有目录。",
                    color = Zh.InkSoft,
                    style = bodyStyle(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "准尺的每一行代码都属于你手里的这台手机，而不是某个远程服务。",
                    color = Zh.InkSoft,
                    style = bodyStyle(),
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Zh.Paper,
                    border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.8f)),
                ) {
                    Column(Modifier.padding(horizontal = 13.dp, vertical = 11.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "开发者",
                                color = Zh.InkFaint,
                                style = TextStyle(
                                    fontFamily = Zh.Sans,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = PrivacyPolicy.DEVELOPER_NAME,
                                color = Zh.Ink,
                                style = TextStyle(
                                    fontFamily = Zh.Sans,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "联系邮箱",
                                color = Zh.InkFaint,
                                style = TextStyle(
                                    fontFamily = Zh.Sans,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "myaiwa@outlook.com",
                                color = Zh.Ink,
                                style = TextStyle(
                                    fontFamily = Zh.Sans,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        ZhTextButton(
                            text = "查看完整隐私政策 →",
                            onClick = {
                                onDismiss()
                                onOpenPrivacy()
                            },
                            color = Zh.AccentDeep,
                            fontSize = 12,
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (calibrated) {
                    ZhTextButton(
                        text = "清除校准数据",
                        onClick = {
                            onClearCalibration()
                            onDismiss()
                        },
                        color = Zh.AccentDeep,
                        fontSize = 12,
                    )
                } else {
                    ZhTextButton(
                        text = "去校准",
                        onClick = {
                            onDismiss()
                            onOpenCalibration()
                        },
                        color = Zh.AccentDeep,
                        fontSize = 12,
                    )
                }
                Spacer(Modifier.weight(1f))
                ZhButton(
                    text = "完成",
                    onClick = onDismiss,
                    kind = ZhButtonKind.Ink,
                    leadingGlyph = Glyph.Check,
                    height = 46.dp,
                    horizontalPadding = 22.dp,
                    fontSize = 14,
                )
            }
        }
    }
}

private fun bodyStyle(fontSize: Float = 12.5f) = TextStyle(
    fontFamily = Zh.Sans,
    fontSize = fontSize.sp,
    fontWeight = FontWeight.Normal,
    lineHeight = (fontSize * 1.62f).sp,
    letterSpacing = 0.1.sp,
)

private fun formatScale(scale: Float): String = String.format(Locale.US, "%.3f", scale)

private fun formatPx(px: Float): String = String.format(Locale.US, "%.1f", px)

@Composable
private fun AboutSection(
    number: String,
    title: String,
    content: @Composable () -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = number,
                color = Zh.Accent,
                style = TextStyle(
                    fontFamily = Zh.Mono,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                ),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                color = Zh.Ink,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                ),
            )
        }
        Spacer(Modifier.height(9.dp))
        content()
    }
}

@Composable
private fun UnitInfoRow(
    unit: RulerUnit,
    active: Boolean,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (active) Zh.Ink else Zh.Ink.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = unit.symbol,
                color = if (active) Zh.PaperRaised else Zh.InkSoft,
                style = TextStyle(
                    fontFamily = Zh.Mono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = unit.displayName + if (active) " · 当前" else "",
                color = if (active) Zh.Ink else Zh.Ink.copy(alpha = 0.9f),
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = unit.longDescription.substringAfter("— "),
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
private fun StepRow(
    number: String,
    title: String,
    body: String,
) {
    Row(modifier = Modifier.padding(bottom = 9.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(Zh.AccentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                color = Zh.AccentDeep,
                style = TextStyle(
                    fontFamily = Zh.Mono,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = Zh.Ink,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = body,
                color = Zh.InkSoft,
                style = bodyStyle(fontSize = 11.5f),
            )
        }
    }
}
