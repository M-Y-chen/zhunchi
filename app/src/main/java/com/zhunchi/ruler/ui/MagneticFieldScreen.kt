package com.zhunchi.ruler.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zhunchi.ruler.core.MagneticFieldMath
import com.zhunchi.ruler.core.MagneticFieldSample
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.ZhButton
import com.zhunchi.ruler.ui.components.ZhButtonKind
import com.zhunchi.ruler.ui.theme.Zh
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private fun formatUt(value: Float): String = String.format(Locale.US, "%.1f", value)

@Composable
fun MagneticFieldScreen(
    onSave: (String, String) -> Unit,
    onBack: () -> Unit,
    onAbout: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sensorManager = remember {
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val sensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }

    var sample by remember { mutableStateOf<MagneticFieldSample?>(null) }
    var peakUt by remember { mutableStateOf(0f) }
    var history by remember { mutableStateOf<List<Float>>(emptyList()) }
    var savedNotice by remember { mutableStateOf(false) }

    val listener = remember(sensor) {
        object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val values = event.values
                if (values.size < 2) return
                val x = values.getOrElse(0) { 0f }
                val y = values.getOrElse(1) { 0f }
                val z = values.getOrElse(2) { 0f }
                if (!x.isFinite() || !y.isFinite() || !z.isFinite()) return
                val next = MagneticFieldMath.sample(x, y, z)
                sample = next
                peakUt = MagneticFieldMath.trackPeak(peakUt, next.magnitudeUt)
                history = (history + next.magnitudeUt).takeLast(60)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
    }

    DisposableEffect(lifecycleOwner, sensor, listener) {
        var registered = false
        fun register() {
            if (!registered && sensor != null) {
                sensorManager?.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
                registered = true
            }
        }
        fun unregister() {
            if (registered) {
                sensorManager?.unregisterListener(listener)
                registered = false
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> unregister()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) register()
        onDispose {
            unregister()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(savedNotice) {
        if (savedNotice) {
            delay(1_800)
            savedNotice = false
        }
    }

    fun saveReading() {
        val current = sample ?: return
        onSave(
            "${formatUt(current.magnitudeUt)} μT",
            "X ${formatUt(current.x)} · Y ${formatUt(current.y)} · Z ${formatUt(current.z)} μT · 峰值 ${formatUt(peakUt)} μT",
        )
        savedNotice = true
    }

    ToolboxPage(
        title = "磁场计",
        subtitle = "准尺 · 现场测量工具箱",
        onBack = onBack,
        onAbout = onAbout,
    ) {
        if (sensor == null) {
            Spacer(Modifier.height(8.dp))
            InfoCallout(
                text = "本机没有检测到磁力计，无法测量磁感应强度（μT）。部分手机只有霍尔开关，只能判断磁铁是否靠近，不能给出磁场强度读数；请尝试其他工具。",
                tint = Zh.MarkerB,
                glyph = Glyph.Magnet,
            )
            Spacer(Modifier.height(12.dp))
            InfoCallout(
                text = "磁场计读取的是设备磁力计（TYPE_MAGNETIC_FIELD），不需要用户权限，也不会上传或保存传感器数据，除非你主动点击「保存读数」记入本机测量记录。",
            )
            return@ToolboxPage
        }

        Spacer(Modifier.height(4.dp))
        val reading = sample
        val band = reading?.let { MagneticFieldMath.band(it.magnitudeUt) }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = Zh.PaperRaised,
            border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
        ) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "当前磁感应强度",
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
                        text = if (reading == null) "等待磁力计" else "实时",
                        color = Zh.MarkerB,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = reading?.let { formatUt(it.magnitudeUt) } ?: "—",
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
                        text = "μT",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Mono,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(bottom = 11.dp),
                    )
                }
                Text(
                    text = when {
                        band != null -> "${band.label} · ${band.description}"
                        else -> "请将手机靠近待测物，磁力计会显示磁感应强度"
                    },
                    color = Zh.InkSoft,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    ),
                )
                Spacer(Modifier.height(12.dp))
                MagneticMeterBar(reading?.magnitudeUt, band?.level ?: 0)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth()) {
                    Text("0", color = Zh.InkFaint, fontSize = 9.5.sp, fontFamily = Zh.Mono)
                    Spacer(Modifier.weight(1f))
                    Text("150", color = Zh.InkFaint, fontSize = 9.5.sp, fontFamily = Zh.Mono)
                    Spacer(Modifier.weight(1f))
                    Text("300 μT", color = Zh.InkFaint, fontSize = 9.5.sp, fontFamily = Zh.Mono)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        SectionLabel(text = "三轴分量")
        Spacer(Modifier.height(7.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            MetricTile(
                label = "X",
                value = reading?.let { "${formatUt(it.x)} μT" } ?: "—",
                modifier = Modifier.weight(1f),
                accent = Zh.MarkerB,
            )
            MetricTile(
                label = "Y",
                value = reading?.let { "${formatUt(it.y)} μT" } ?: "—",
                modifier = Modifier.weight(1f),
                accent = Zh.MarkerB,
            )
            MetricTile(
                label = "Z",
                value = reading?.let { "${formatUt(it.z)} μT" } ?: "—",
                modifier = Modifier.weight(1f),
                accent = Zh.MarkerB,
            )
        }
        Spacer(Modifier.height(14.dp))

        val chartMax = maxOf(80f, peakUt * 1.1f)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Zh.PaperRaised,
            border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DotLabel(label = "磁感应强度", color = Zh.MarkerB)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "峰值 ${formatUt(peakUt)} μT",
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
                    minValue = 0f,
                    maxValue = chartMax,
                    lineColor = Zh.MarkerB,
                    contentDescription = if (history.isEmpty()) "暂无磁场趋势" else "最近 ${history.size} 个磁场读数的趋势图",
                    modifier = Modifier.height(104.dp),
                )
                Row(Modifier.fillMaxWidth()) {
                    Text("0", color = Zh.InkFaint, fontSize = 9.5.sp, fontFamily = Zh.Mono)
                    Spacer(Modifier.weight(1f))
                    Text("${chartMax.roundToInt()} μT", color = Zh.InkFaint, fontSize = 9.5.sp, fontFamily = Zh.Mono)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ZhButton(
            text = if (savedNotice) "已保存 ✓" else "保存本次读数",
            onClick = ::saveReading,
            modifier = Modifier.fillMaxWidth(),
            enabled = reading != null && !savedNotice,
            kind = ZhButtonKind.Ink,
            leadingGlyph = Glyph.Save,
            height = 48.dp,
        )
        Spacer(Modifier.height(12.dp))
        InfoCallout(
            text = "磁场计读取设备磁力计（磁感应强度，单位 μT），不需要用户权限。霍尔传感器通常只用于检测磁铁靠近，不能替代三轴磁力计。测量时请远离磁吸手机壳、扬声器和无线充电器；读数随位置与姿态变化，适合比较相对强弱，不是专业高斯计。",
            tint = Zh.InkSoft,
            glyph = Glyph.Magnet,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MagneticMeterBar(
    magnitudeUt: Float?,
    level: Int,
    modifier: Modifier = Modifier,
) {
    val fraction = magnitudeUt?.let(MagneticFieldMath::meterFraction) ?: 0f
    val color = when {
        level <= 0 -> Zh.Success
        level == 1 -> Zh.MarkerB
        level == 2 -> Zh.Warning
        else -> Zh.Accent
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(9.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(28) { index ->
            val active = (index + 1) / 28f <= fraction
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(if (active) color else Zh.Ink.copy(alpha = 0.09f)),
            )
        }
    }
}
