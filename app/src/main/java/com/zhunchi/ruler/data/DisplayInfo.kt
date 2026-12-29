package com.zhunchi.ruler.data

import android.content.Context
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import com.zhunchi.ruler.core.CalibrationMath
import kotlin.math.roundToInt

/**
 * A snapshot of the physical display the ruler is being drawn on.
 *
 * [signature] intentionally ignores orientation: rotating the phone does not
 * invalidate calibration, while switching displays, resolutions or densities does.
 */
data class DisplayInfo(
    val signature: String,
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val xdpi: Float,
    val ydpi: Float,
    val defaultPxPerMm: Float,
)

@Suppress("DEPRECATION")
fun readDisplayInfo(context: Context): DisplayInfo {
    val dm = context.resources.displayMetrics
    var widthPx = dm.widthPixels
    var heightPx = dm.heightPixels

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        runCatching {
            context.display?.mode?.let { mode ->
                widthPx = mode.physicalWidth
                heightPx = mode.physicalHeight
            }
        }
    } else {
        runCatching {
            val real = DisplayMetrics()
            (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
                .defaultDisplay
                .getRealMetrics(real)
            widthPx = real.widthPixels
            heightPx = real.heightPixels
        }
    }

    var xdpi = dm.xdpi
    var ydpi = dm.ydpi
    if (!xdpi.isFinite() || xdpi <= 0f) xdpi = dm.densityDpi.toFloat()
    if (!ydpi.isFinite() || ydpi <= 0f) ydpi = dm.densityDpi.toFloat()

    val shortSide = minOf(widthPx, heightPx)
    val longSide = maxOf(widthPx, heightPx)
    val signature = "${shortSide}x${longSide}@${dm.densityDpi}/${xdpi.roundToInt()}x${ydpi.roundToInt()}"

    return DisplayInfo(
        signature = signature,
        widthPx = widthPx,
        heightPx = heightPx,
        densityDpi = dm.densityDpi,
        xdpi = xdpi,
        ydpi = ydpi,
        defaultPxPerMm = CalibrationMath.clampScale(CalibrationMath.defaultPxPerMm(xdpi)),
    )
}
