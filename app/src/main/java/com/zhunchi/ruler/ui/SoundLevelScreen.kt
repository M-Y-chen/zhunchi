package com.zhunchi.ruler.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zhunchi.ruler.core.SoundLevelMath
import com.zhunchi.ruler.data.SoundLevelFrame
import com.zhunchi.ruler.data.SoundLevelRecorder
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.IconAction
import com.zhunchi.ruler.ui.components.ZhButton
import com.zhunchi.ruler.ui.components.ZhButtonKind
import com.zhunchi.ruler.ui.components.ZhTextButton
import com.zhunchi.ruler.ui.theme.Zh
import java.util.Locale
import kotlinx.coroutines.delay

private fun hasAudioPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED

private fun formatDb(value: Double): String = String.format(Locale.US, "%.1f", value)

@Composable
fun SoundLevelScreen(
    offsetDb: Double,
    onOffsetChange: (Double) -> Unit,
    onSave: (String, String) -> Unit,
    onBack: () -> Unit,
    onAbout: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val recorder = remember { SoundLevelRecorder() }
    val currentOffset = rememberUpdatedState(offsetDb)

    var permissionGranted by remember { mutableStateOf(hasAudioPermission(context)) }
    var running by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var currentDb by remember { mutableStateOf<Double?>(null) }
    var peakDb by remember { mutableStateOf<Double?>(null) }
    var averageDb by remember { mutableStateOf<Double?>(null) }
    var sampleCount by remember { mutableIntStateOf(0) }
    var history by remember { mutableStateOf<List<Float>>(emptyList()) }
    var savedNotice by remember { mutableStateOf(false) }

    fun resetStats() {
        currentDb = null
        peakDb = null
        averageDb = null
        sampleCount = 0
        history = emptyList()
        savedNotice = false
    }

    fun handleFrame(frame: SoundLevelFrame) {
        if (!running) return
        // Keep the last smoothed reading across isolated quiet frames; otherwise
        // the main display flickers between a number and "—" in a quiet room.
        if (frame.silent) return
        val offset = currentOffset.value
        val instant = SoundLevelMath.splFromDbfs(frame.rmsDbfs, offset)
        currentDb = SoundLevelMath.smooth(currentDb, instant)
        val peak = SoundLevelMath.peakSplFromDbfs(frame.peakDbfs, offset)
        peakDb = maxOf(peakDb ?: 0.0, peak)
        averageDb = SoundLevelMath.runningAverage(averageDb, sampleCount, instant)
        sampleCount += 1
        history = (history + instant.toFloat()).takeLast(SoundLevelMath.HISTORY_CAPACITY)
    }

    fun stopMeasurement() {
        recorder.stop()
        running = false
    }

    fun startMeasurement(fresh: Boolean = true) {
        if (!hasAudioPermission(context)) {
            permissionGranted = false
            error = "未获得麦克风权限，无法开始分贝测量。"
            return
        }
        permissionGranted = true
        error = null
        if (fresh) resetStats()
        running = true
        recorder.start(
            scope = scope,
            onFrame = ::handleFrame,
            onError = { message ->
                error = message
                running = false
                currentDb = null
            },
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            startMeasurement(fresh = true)
        } else {
            error = "未获得麦克风权限，无法开始分贝测量。分贝计只在你点击开始后使用麦克风。"
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> stopMeasurement()
                Lifecycle.Event.ON_RESUME -> permissionGranted = hasAudioPermission(context)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            recorder.stop()
            running = false
        }
    }

    LaunchedEffect(savedNotice) {
        if (savedNotice) {
            delay(1_800)
            savedNotice = false
        }
    }

    fun changeOffset(deltaDb: Double) {
        if (running) return
        val next = SoundLevelMath.clampOffset(offsetDb + deltaDb)
        if (next == offsetDb) return
        onOffsetChange(next)
        resetStats()
    }

    fun saveReading() {
        val db = currentDb ?: return
        val parts = buildList {
            peakDb?.let { add("峰值 ${formatDb(it)} dB") }
            averageDb?.let { add("平均 ${formatDb(it)} dB") }
            add("参考级读数")
        }
        onSave("${formatDb(db)} dB", parts.joinToString(" · "))
        savedNotice = true
    }

    ToolboxPage(
        title = "分贝计",
        subtitle = "准尺 · 现场测量工具箱",
        onBack = onBack,
        onAbout = onAbout,
    ) {
        Spacer(Modifier.height(4.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = Zh.PaperRaised,
            border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
        ) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "当前声级 · 参考值",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    StatusChip(
                        text = when {
                            running -> "测量中"
                            currentDb != null -> "已暂停"
                            else -> "待机"
                        },
                        color = if (running) Zh.Warning else Zh.InkSoft,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = currentDb?.let(::formatDb) ?: "—",
                        color = Zh.Ink,
                        style = TextStyle(
                            fontFamily = Zh.Mono,
                            fontSize = 60.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 64.sp,
                            letterSpacing = (-1.4).sp,
                        ),
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "dB",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Mono,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(bottom = 11.dp),
                    )
                }
                val band = currentDb?.let(SoundLevelMath::band)
                Text(
                    text = when {
                        band != null -> "${band.label} · ${band.description}"
                        running -> "等待声音…请让麦克风朝向声源"
                        error != null -> "暂时无法测量"
                        else -> "点击「开始测量」，分贝计才会使用麦克风"
                    },
                    color = if (band != null) Zh.InkSoft else Zh.InkSoft,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    ),
                )
                Spacer(Modifier.height(12.dp))
                SoundMeterBar(currentDb)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth()) {
                    Text("20", color = Zh.InkFaint, fontSize = 9.5.sp, fontFamily = Zh.Mono)
                    Spacer(Modifier.weight(1f))
                    Text("65", color = Zh.InkFaint, fontSize = 9.5.sp, fontFamily = Zh.Mono)
                    Spacer(Modifier.weight(1f))
                    Text("110 dB", color = Zh.InkFaint, fontSize = 9.5.sp, fontFamily = Zh.Mono)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        SectionLabel(
            text = "峰值与平均",
            trailing = {
                ZhTextButton(
                    text = "重置",
                    onClick = ::resetStats,
                    enabled = peakDb != null || averageDb != null,
                    color = Zh.InkSoft,
                    fontSize = 11,
                )
            },
        )
        Spacer(Modifier.height(7.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MetricTile(
                label = "峰值",
                value = peakDb?.let { "${formatDb(it)} dB" } ?: "—",
                accent = Zh.AccentDeep,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = "平均",
                value = averageDb?.let { "${formatDb(it)} dB" } ?: "—",
                accent = Zh.Ink,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Zh.PaperRaised,
            border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DotLabel(label = "实时声级", color = Zh.Warning)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "dB · 参考级",
                        color = Zh.InkFaint,
                        style = TextStyle(
                            fontFamily = Zh.Mono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
                Spacer(Modifier.height(4.dp))
                TrendChart(
                    values = history,
                    minValue = 20f,
                    maxValue = 110f,
                    lineColor = Zh.Warning,
                    contentDescription = if (history.isEmpty()) "暂无分贝趋势" else "最近 ${history.size} 个分贝读数的趋势图",
                    modifier = Modifier.height(104.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ZhButton(
                text = when {
                    running -> "暂停测量"
                    currentDb != null || peakDb != null -> "继续测量"
                    else -> "开始测量"
                },
                onClick = {
                    if (running) {
                        stopMeasurement()
                    } else if (permissionGranted) {
                        startMeasurement(
                            fresh = currentDb == null && peakDb == null && averageDb == null && history.isEmpty(),
                        )
                    } else {
                        error = null
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier.weight(1f),
                kind = if (running) ZhButtonKind.Outline else ZhButtonKind.Ink,
                leadingGlyph = Glyph.Sound,
                height = 48.dp,
            )
            ZhButton(
                text = if (savedNotice) "已保存 ✓" else "保存读数",
                onClick = ::saveReading,
                enabled = currentDb != null && !savedNotice,
                modifier = Modifier.weight(1f),
                kind = ZhButtonKind.Raised,
                leadingGlyph = Glyph.Save,
                height = 48.dp,
            )
        }
        Spacer(Modifier.height(12.dp))

        if (error != null) {
            InfoCallout(
                text = error.orEmpty(),
                tint = Zh.AccentDeep,
                glyph = Glyph.Info,
            )
            if (!permissionGranted) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ZhButton(
                        text = "重新授权",
                        onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        modifier = Modifier.weight(1f),
                        kind = ZhButtonKind.Outline,
                        height = 44.dp,
                        fontSize = 13,
                    )
                    ZhButton(
                        text = "打开系统设置",
                        onClick = {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}"),
                            )
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f),
                        kind = ZhButtonKind.Outline,
                        height = 44.dp,
                        fontSize = 13,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Zh.PaperRaised,
            border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconAction(
                    glyph = Glyph.Minus,
                    contentDescription = "降低校准偏移",
                    onClick = { changeOffset(-1.0) },
                    enabled = !running && offsetDb > SoundLevelMath.MIN_OFFSET_DB,
                    tint = Zh.Ink,
                    glyphSize = 19.dp,
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "校准偏移",
                        color = Zh.Ink,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Text(
                        text = "当前 ${offsetDb.toInt()} dB · 未校准麦克风仅作参考",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Sans,
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconAction(
                    glyph = Glyph.Plus,
                    contentDescription = "提高校准偏移",
                    onClick = { changeOffset(1.0) },
                    enabled = !running && offsetDb < SoundLevelMath.MAX_OFFSET_DB,
                    tint = Zh.Ink,
                    glyphSize = 19.dp,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        InfoCallout(
            text = "分贝计为未计权参考读数，不是计量级声级计。麦克风仅在测量期间使用，音频不保存、不上传；离开本页会自动停止。可对照专业声级计调整校准偏移。",
            tint = Zh.InkSoft,
            glyph = Glyph.Info,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SoundMeterBar(
    db: Double?,
    modifier: Modifier = Modifier,
) {
    val fraction = db?.let { ((it - 20.0) / 90.0).coerceIn(0.0, 1.0) } ?: 0.0
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(9.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(28) { index ->
            val position = (index + 1) / 28.0
            val active = position <= fraction
            val color = when {
                !active -> Zh.Ink.copy(alpha = 0.09f)
                position < 0.55 -> Zh.Success
                position < 0.78 -> Zh.Warning
                else -> Zh.Accent
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(color),
            )
        }
    }
}
