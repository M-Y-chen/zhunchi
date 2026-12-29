package com.zhunchi.ruler.core

/**
 * 屏幕校准相关的纯数学函数（无 Android 依赖，纯 JVM 可测）。
 *
 * 约定：`pxPerMm` 表示「每毫米物理长度对应多少屏幕像素」，即缩放比例；
 * `referenceMm` 是用户用来校准的参照物真实长度（毫米），`spanPx` 是它在屏幕上测得的像素跨度。
 */
object CalibrationMath {

    /** 允许的最小比例（px/mm）。低于此值视为不合理（尺子会小到无法使用）。 */
    const val MIN_PX_PER_MM = 2.0f

    /** 允许的最大比例（px/mm）。高于此值视为不合理（放大到无法验证 / 疑似误触）。 */
    const val MAX_PX_PER_MM = 80.0f

    /** 非法 xdpi、以及非有限比例的统一回退值：16 px/mm，约等于 406.4 dpi。 */
    private const val FALLBACK_PX_PER_MM = 16.0f

    /** 1 英寸 = 25.4 mm（定义值，精确）。 */
    private const val MM_PER_INCH = 25.4

    /**
     * 由屏幕的 xdpi（每英寸物理像素数）估算默认比例，单位 px/mm：xdpi / 25.4。
     *
     * 非法 xdpi 一律回退到 16f（约 406 dpi）：NaN、<= 0（含 -0.0f）、±Infinity。
     * 非有限值无法得到可用的比例；+Infinity 虽满足 > 0，但结果仍是无限大，同样按非法处理。
     *
     * 本函数只做换算，不做合理性截断：例如 xdpi = 100f 会返回约 3.937 px/mm（低于 [MIN_PX_PER_MM]）。
     * 是否需要截断由调用方通过 [isPlausible] / [clampScale] 决定，避免隐藏真实传感器读数。
     *
     * 用 Double 做除法再转回 Float，结果正确舍入到最近的 Float（例：406.4f -> 恰好 16f）。
     */
    fun defaultPxPerMm(xdpi: Float): Float {
        if (!xdpi.isFinite() || xdpi <= 0f) return FALLBACK_PX_PER_MM
        return (xdpi / MM_PER_INCH).toFloat()
    }

    /**
     * 参照物在屏幕上的像素跨度：pxPerMm * referenceMm。
     *
     * 纯乘法，不做校验 / 截断；调用方应保证 referenceMm > 0。
     */
    fun spanPx(pxPerMm: Float, referenceMm: Float): Float = pxPerMm * referenceMm

    /**
     * 由实测像素跨度反推比例：spanPx / referenceMm。
     *
     * 严格按定义做除法，不做校验：referenceMm <= 0 时结果为 IEEE 语义的 ±Infinity 或 NaN
     * （非法信号）。调用方应先用 [isPlausible] / [clampScale] 过滤，再采用该比例。
     */
    fun scaleFromSpan(spanPx: Float, referenceMm: Float): Float = spanPx / referenceMm

    /**
     * 比例是否合理：有限（非 NaN / 非 ±Infinity）且落在 [MIN_PX_PER_MM, MAX_PX_PER_MM] 闭区间内。
     * 端点 2.0f 与 80.0f 视为合理。
     */
    fun isPlausible(pxPerMm: Float): Boolean =
        pxPerMm.isFinite() && pxPerMm >= MIN_PX_PER_MM && pxPerMm <= MAX_PX_PER_MM

    /**
     * 把比例限制到 [MIN_PX_PER_MM, MAX_PX_PER_MM] 闭区间。
     *
     * 非有限值（NaN、±Infinity）无法有意义地截断，回退到 16f；有限值直接 coerceIn。
     * 例：0f -> 2f；1.5f -> 2f；16f -> 16f；100f -> 80f；NaN -> 16f；+Infinity -> 16f。
     */
    fun clampScale(pxPerMm: Float): Float {
        if (!pxPerMm.isFinite()) return FALLBACK_PX_PER_MM
        return pxPerMm.coerceIn(MIN_PX_PER_MM, MAX_PX_PER_MM)
    }
}
