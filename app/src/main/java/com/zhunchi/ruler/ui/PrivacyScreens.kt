package com.zhunchi.ruler.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhunchi.ruler.data.PolicySection
import com.zhunchi.ruler.data.PrivacyPolicy
import com.zhunchi.ruler.ui.components.BrandMark
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.GlyphIcon
import com.zhunchi.ruler.ui.components.IconAction
import com.zhunchi.ruler.ui.components.ZhButton
import com.zhunchi.ruler.ui.components.ZhButtonKind
import com.zhunchi.ruler.ui.components.ZhTextButton
import com.zhunchi.ruler.ui.theme.PaperBackdrop
import com.zhunchi.ruler.ui.theme.Zh

/**
 * First-launch privacy gate. It is intentionally not dismissible by tapping
 * outside or pressing Back without a choice: the user must either tick the
 * explicit consent box and continue, or decline and leave the app.
 */
@Composable
fun PrivacyConsentScreen(
    agreed: Boolean,
    onAgreedChange: (Boolean) -> Unit,
    onAgree: () -> Unit,
    onDecline: () -> Unit,
    onViewPolicy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PaperBackdrop(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 20.dp, bottom = 16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(Modifier.size(38.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = PrivacyPolicy.APP_NAME,
                            color = Zh.Ink,
                            style = TextStyle(
                                fontFamily = Zh.Sans,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                            ),
                        )
                        Text(
                            text = "现场测量工具箱",
                            color = Zh.InkSoft,
                            style = TextStyle(
                                fontFamily = Zh.Sans,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.4.sp,
                            ),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "隐私与权限",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.6.sp,
                        ),
                    )
                }

                Spacer(Modifier.height(26.dp))
                Text(
                    text = "先了解隐私，\n再开始测量。",
                    color = Zh.Ink,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 36.sp,
                        letterSpacing = (-0.4).sp,
                    ),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "准尺不需要账号，也不联网。开始前，请先阅读并同意下面的隐私说明；分贝计只在你主动开始测量时使用麦克风。",
                    color = Zh.InkSoft,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 13.sp,
                        lineHeight = 21.sp,
                    ),
                )

                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Zh.PaperRaised,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.8f)),
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Zh.SuccessSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                GlyphIcon(
                                    glyph = Glyph.Check,
                                    tint = Zh.Success,
                                    modifier = Modifier.size(15.dp),
                                    strokeWidth = 2.0.dp,
                                )
                            }
                            Spacer(Modifier.width(9.dp))
                            Text(
                                text = "我们只在本机保存",
                                color = Zh.Ink,
                                style = TextStyle(
                                    fontFamily = Zh.Sans,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.2.sp,
                                ),
                            )
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text = "校准值、单位偏好、隐私同意版本与最多 100 条测量记录。分贝计音频只实时处理，不录音、不上传。",
                            color = Zh.InkSoft,
                            style = TextStyle(
                                fontFamily = Zh.Sans,
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                PrivacyPolicy.summary.forEach { line ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(Zh.Accent),
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            text = line,
                            color = Zh.InkSoft,
                            style = TextStyle(
                                fontFamily = Zh.Sans,
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Zh.Ink.copy(alpha = 0.04f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = agreed,
                        onCheckedChange = onAgreedChange,
                        modifier = Modifier.semantics {
                            contentDescription = "我已阅读并同意《准尺隐私政策》"
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Zh.Accent,
                            uncheckedColor = Zh.InkSoft,
                            checkmarkColor = Zh.White,
                        ),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "我已阅读并同意《准尺隐私政策》",
                            color = Zh.Ink,
                            style = TextStyle(
                                fontFamily = Zh.Sans,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 18.sp,
                            ),
                        )
                        ZhTextButton(
                            text = "查看完整隐私政策 →",
                            onClick = onViewPolicy,
                            color = Zh.AccentDeep,
                            fontSize = 12,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                ZhButton(
                    text = "同意并继续",
                    onClick = onAgree,
                    enabled = agreed,
                    kind = ZhButtonKind.Accent,
                    height = 52.dp,
                    fontSize = 15,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                ZhTextButton(
                    text = "不同意并退出",
                    onClick = onDecline,
                    color = Zh.InkSoft,
                    fontSize = 13,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "开发者：${PrivacyPolicy.DEVELOPER_NAME}  ·  联系邮箱：${PrivacyPolicy.CONTACT_EMAIL}\n" +
                        "隐私政策版本：${PrivacyPolicy.VERSION}  ·  生效日期：${PrivacyPolicy.EFFECTIVE_DATE}",
                    color = Zh.InkFaint,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 10.sp,
                        lineHeight = 16.sp,
                    ),
                )
            }
        }
    }
}

/** Full privacy policy, available both from the consent gate and from About. */
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PaperBackdrop(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(start = 8.dp, end = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconAction(
                    glyph = Glyph.Back,
                    contentDescription = "返回",
                    onClick = onBack,
                    tint = Zh.Ink,
                    glyphSize = 21.dp,
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = "隐私政策",
                    color = Zh.Ink,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Zh.Ink.copy(alpha = 0.06f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "版本 ${PrivacyPolicy.VERSION}",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Mono,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding(),
            ) {
                Text(
                    text = "准尺隐私政策",
                    color = Zh.Ink,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                    ),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "生效日期：${PrivacyPolicy.EFFECTIVE_DATE}  ·  更新日期：${PrivacyPolicy.UPDATED_DATE}",
                    color = Zh.InkSoft,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                    ),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "本政策适用于 Android 应用「${PrivacyPolicy.APP_NAME}」，由个人开发者 ${PrivacyPolicy.DEVELOPER_NAME} 提供。我们尽量用直白的语言说明：应用不收集你的个人信息，所有设置与主动保存的测量记录只留在你的设备上。",
                    color = Zh.InkSoft,
                    style = bodyStyle(),
                )

                Spacer(Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Zh.PaperRaised,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.8f)),
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        ContactRow("开发者", PrivacyPolicy.DEVELOPER_NAME)
                        ContactRow("联系邮箱", PrivacyPolicy.CONTACT_EMAIL)
                        ContactRow("应用名称", PrivacyPolicy.APP_NAME)
                        ContactRow("应用包名", PrivacyPolicy.PACKAGE_NAME)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "公开政策地址",
                            color = Zh.InkFaint,
                            style = TextStyle(
                                fontFamily = Zh.Sans,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.2.sp,
                            ),
                        )
                        Text(
                            text = PrivacyPolicy.PUBLIC_URL,
                            color = Zh.Ink,
                            style = TextStyle(
                                fontFamily = Zh.Mono,
                                fontSize = 10.5.sp,
                                lineHeight = 16.sp,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                PrivacyPolicy.sections.forEach { section ->
                    PolicySectionView(section)
                }

                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Zh.AccentSoft.copy(alpha = 0.6f))
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                ) {
                    Text(
                        text = "如对本政策或隐私处理有任何疑问，请发送邮件至 ${PrivacyPolicy.CONTACT_EMAIL}。我们通常会在 15 个工作日内回复。",
                        color = Zh.InkSoft,
                        style = bodyStyle(fontSize = 11.5f),
                    )
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun ContactRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            color = Zh.InkFaint,
            modifier = Modifier.width(66.dp),
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 11.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        Text(
            text = value,
            color = Zh.Ink,
            style = TextStyle(
                fontFamily = Zh.Sans,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}

@Composable
private fun PolicySectionView(section: PolicySection) {
    Column(Modifier.padding(bottom = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(Zh.Accent),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = section.title,
                color = Zh.Ink,
                style = TextStyle(
                    fontFamily = Zh.Sans,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp,
                ),
            )
        }
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            section.paragraphs.forEach { paragraph ->
                Text(
                    text = paragraph,
                    color = Zh.InkSoft,
                    style = bodyStyle(),
                )
            }
        }
    }
}

private fun bodyStyle(fontSize: Float = 12.5f) = TextStyle(
    fontFamily = Zh.Sans,
    fontSize = fontSize.sp,
    fontWeight = FontWeight.Normal,
    lineHeight = (fontSize * 1.68f).sp,
    letterSpacing = 0.1.sp,
)
