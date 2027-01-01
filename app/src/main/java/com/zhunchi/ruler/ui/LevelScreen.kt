package com.zhunchi.ruler.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zhunchi.ruler.core.LevelMath
import com.zhunchi.ruler.core.LevelReading
import com.zhunchi.ruler.core.LevelZero
import com.zhunchi.ruler.core.TiltAngles
import com.zhunchi.ruler.ui.components.Glyph
import com.zhunchi.ruler.ui.components.ZhButton
import com.zhunchi.ruler.ui.components.ZhButtonKind
import com.zhunchi.ruler.ui.components.ZhTextButton
import com.zhunchi.ruler.ui.theme.Zh
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private fun formatDeg(value: Double): String = String.format(Locale.US, "%.1f", value)

private fun formatSignedDeg(value: Double): String = String.format(Locale.US, "%+.1f°", value)

@Composable
fun LevelScreen(
    levelZero: LevelZero?,
    onSaveZero: (LevelZero) -> Unit,
    onClearZero: () -> Unit,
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
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val currentZero = rememberUpdatedState(levelZero)

    var rawAngles by remember { mutableStateOf<TiltAngles?>(null) }
    var reading by remember { mutableStateOf<LevelReading?>(null) }
    var smoothed by remember { mutableStateOf<Triple<Float, Float, Float>?>(null) }
    var savedNotice by remember { mutableStateOf(false) }

    val listener = remember(sensor) {
        object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val values = event.values
                if (values.size < 3) return
                val x = values[0]
                val y = values[1]
                val z = values[2]
                if (!x.isFinite() || !y.isFinite() || !z.isFinite()) return
                val next = LevelMath.smoothVector(smoothed, x, y, z)
                smoothed = next
                val raw = LevelMath.rawAngles(next.first, next.second, next.third)
                rawAngles = raw
                reading = LevelMath.applyZero(raw, currentZero.value)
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
        val current = reading ?: return
        onSave(
            "${formatDeg(current.totalDeg)}°",
            "左右 ${formatSignedDeg(current.xDeg)} · 前后 ${formatSignedDeg(current.yDeg)}" +
                if (levelZero != null) " · 已归零" else "",
        )
        savedNotice = true
    }

    fun zeroHere() {
        val vector = smoothed ?: return
        val raw = rawAngles ?: return
        val zero = LevelMath.zeroFrom(vector.first, vector.second, vector.third)
        onSaveZero(zero)
        reading = LevelMath.applyZero(raw, zero)
    }

    fun clearZero() {
        onClearZero()
        rawAngles?.let { reading = LevelMath.applyZero(it, null) }
    }

    ToolboxPage(
        title = "水平仪",
        subtitle = "准尺 · 现场测量工具箱",
        onBack = onBack,
        onAbout = onAbout,
    ) {
        if (sensor == null) {
            Spacer(Modifier.height(8.dp))
            InfoCallout(
                text = "本机没有检测到加速度计，无法显示水平气泡与倾角。请尝试其他工具。",
                tint = Zh.Success,
                glyph = Glyph.Level,
            )
            return@ToolboxPage
        }

        Spacer(Modifier.height(4.dp))
        val current = reading
        val band = current?.let { LevelMath.band(it.totalDeg) }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = Zh.PaperRaised,
            border = BorderStroke(1.dp, Zh.Hairline.copy(alpha = 0.75f)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "气泡水平与倾角",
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
                        text = if (levelZero == null) "未归零" else "已归零",
                        color = if (levelZero == null) Zh.InkSoft else Zh.Success,
                    )
                }
                Spacer(Modifier.height(2.dp))
                BubbleLevel(
                    reading = current,
                    modifier = Modifier.size(190.dp),
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = current?.let { formatDeg(it.totalDeg) } ?: "—",
                        color = Zh.Ink,
                        style = TextStyle(
                            fontFamily = Zh.Mono,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 52.sp,
                            letterSpacing = (-1.0).sp,
                        ),
                        maxLines = 1,
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(
                        text = "°",
                        color = Zh.InkSoft,
                        style = TextStyle(
                            fontFamily = Zh.Mono,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                Text(
                    text = when {
                        band != null -> "${band.label} · ${band.description}"
                        else -> "请将手机背面平放在被测表面，屏幕朝上"
                    },
                    color = Zh.InkSoft,
                    style = TextStyle(
                        fontFamily = Zh.Sans,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    ),
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        SectionLabel(text = "左右与前后")
        Spacer(Modifier.height(7.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MetricTile(
                label = "左右",
                value = current?.let { formatSignedDeg(it.xDeg) } ?: "—",
                accent = Zh.Success,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = "前后",
                value = current?.let { formatSignedDeg(it.yDeg) } ?: "—",
                accent = Zh.Success,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ZhButton(
                text = if (levelZero == null) "归零校准" else "重新归零",
                onClick = ::zeroHere,
                enabled = smoothed != null,
                modifier = Modifier.weight(1f),
                kind = ZhButtonKind.Ink,
                leadingGlyph = Glyph.Target,
                height = 48.dp,
            )
            ZhButton(
                text = if (savedNotice) "已保存 ✓" else "保存读数",
                onClick = ::saveReading,
                enabled = reading != null && !savedNotice,
                modifier = Modifier.weight(1f),
                kind = ZhButtonKind.Raised,
                leadingGlyph = Glyph.Save,
                height = 48.dp,
            )
        }
        if (levelZero != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                ZhTextButton(
                    text = "清除归零",
                    onClick = ::clearZero,
                    color = Zh.InkSoft,
                    fontSize = 12,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        InfoCallout(
            text = "将手机背面平放在被测表面，屏幕朝上。若桌面本身有坡度，可先放在已知水平面上点「归零校准」，让当前角度作为新的零点。水平仪使用加速度计，不需要额外权限；归零值仅保存在本机。它能帮你日常调平，但不是专业水平仪。",
            tint = Zh.InkSoft,
            glyph = Glyph.Level,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun BubbleLevel(
    reading: LevelReading?,
    modifier: Modifier = Modifier,
) {
    val bubble = reading?.let(LevelMath::bubble)
    val description = reading?.let { "气泡水平，当前倾角 ${formatDeg(it.totalDeg)} 度" } ?: "气泡水平，等待加速度计"
    Canvas(
        modifier = modifier.semantics { contentDescription = description },
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.minDimension / 2f
        val innerRadius = outerRadius * 0.84f
        drawCircle(color = Zh.Paper, radius = outerRadius, center = center)
        drawCircle(
            color = Zh.Hairline,
            radius = outerRadius - 2.dp.toPx(),
            center = center,
            style = Stroke(width = 2.dp.toPx()),
        )
        drawCircle(
            color = Zh.Hairline.copy(alpha = 0.9f),
            radius = innerRadius,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )
        for (index in 0 until 12) {
            val angle = Math.toRadians(index * 30.0)
            val start = innerRadius - if (index % 3 == 0) 12.dp.toPx() else 6.dp.toPx()
            drawLine(
                color = Zh.InkFaint.copy(alpha = if (index % 3 == 0) 0.7f else 0.42f),
                start = Offset(
                    center.x + (cos(angle) * start).toFloat(),
                    center.y + (sin(angle) * start).toFloat(),
                ),
                end = Offset(
                    center.x + (cos(angle) * innerRadius).toFloat(),
                    center.y + (sin(angle) * innerRadius).toFloat(),
                ),
                strokeWidth = if (index % 3 == 0) 1.4.dp.toPx() else 1.dp.toPx(),
            )
        }
        drawLine(
            color = Zh.Ink.copy(alpha = 0.12f),
            start = Offset(center.x - innerRadius * 0.72f, center.y),
            end = Offset(center.x + innerRadius * 0.72f, center.y),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = Zh.Ink.copy(alpha = 0.12f),
            start = Offset(center.x, center.y - innerRadius * 0.72f),
            end = Offset(center.x, center.y + innerRadius * 0.72f),
            strokeWidth = 1.dp.toPx(),
        )
        drawCircle(
            color = Zh.Success.copy(alpha = 0.7f),
            radius = innerRadius * 0.22f,
            center = center,
            style = Stroke(width = 1.2.dp.toPx()),
        )
        if (bubble != null) {
            val bx = center.x + bubble.first * innerRadius * 0.64f
            val by = center.y + bubble.second * innerRadius * 0.64f
            drawCircle(
                color = Zh.Success.copy(alpha = 0.16f),
                radius = innerRadius * 0.22f,
                center = Offset(bx, by),
            )
            drawCircle(
                color = Zh.Success,
                radius = innerRadius * 0.15f,
                center = Offset(bx, by),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = innerRadius * 0.045f,
                center = Offset(bx - innerRadius * 0.04f, by - innerRadius * 0.045f),
            )
        }
    }
}
