package com.zhunchi.ruler.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * CalibrationMath 测试：
 *  - MIN / MAX 常量；
 *  - defaultPxPerMm：xdpi / 25.4、约 406 dpi -> 16 px/mm、非法 xdpi 回退 16f、不做截断；
 *  - spanPx / scaleFromSpan：定义、互逆、IEEE 除法语义；
 *  - isPlausible / clampScale：闭区间端点、非有限值回退 16f。
 */
class CalibrationMathTest {

    @Test
    fun `range constants match the contract`() {
        assertEquals(2.0f, CalibrationMath.MIN_PX_PER_MM, 0.0f)
        assertEquals(80.0f, CalibrationMath.MAX_PX_PER_MM, 0.0f)
        assertTrue(CalibrationMath.MIN_PX_PER_MM < CalibrationMath.MAX_PX_PER_MM)
    }

    @Test
    fun `defaultPxPerMm converts xdpi to pixels per millimeter`() {
        // 约 406 dpi 的参照值：406.4 dpi 恰好是 16 px/mm
        assertEquals(16.0f, CalibrationMath.defaultPxPerMm(406.4f), 0.0f)
        // 常见密度：160 / 240 / 320 / 420 / 440 / 480 dpi
        assertEquals(160.0 / 25.4, CalibrationMath.defaultPxPerMm(160f).toDouble(), 1e-6)
        assertEquals(240.0 / 25.4, CalibrationMath.defaultPxPerMm(240f).toDouble(), 1e-6)
        assertEquals(320.0 / 25.4, CalibrationMath.defaultPxPerMm(320f).toDouble(), 1e-6)
        assertEquals(420.0 / 25.4, CalibrationMath.defaultPxPerMm(420f).toDouble(), 1e-6)
        assertEquals(440.0 / 25.4, CalibrationMath.defaultPxPerMm(440f).toDouble(), 1e-6)
        assertEquals(480.0 / 25.4, CalibrationMath.defaultPxPerMm(480f).toDouble(), 1e-6)
        // 公式：xdpi / 25.4，结果正确舍入到最近的 Float
        val sampleXdpi = floatArrayOf(
            1f, 25.4f, 50f, 96f, 120f, 160f, 200f, 240f, 320f, 400f,
            406.4f, 420f, 440f, 480f, 560f, 640f, 800f, 1000f, 1440f
        )
        for (xdpi in sampleXdpi) {
            assertEquals(
                "xdpi=$xdpi",
                (xdpi / 25.4).toFloat(),
                CalibrationMath.defaultPxPerMm(xdpi),
                0.0f
            )
            assertTrue("xdpi=$xdpi must yield a finite positive scale", CalibrationMath.defaultPxPerMm(xdpi) > 0f)
        }
        // 单调性：xdpi 越大，估算比例越大
        var previous = 0f
        for (xdpi in floatArrayOf(100f, 160f, 320f, 480f, 640f, 800f)) {
            val current = CalibrationMath.defaultPxPerMm(xdpi)
            assertTrue("defaultPxPerMm must be increasing in xdpi", current > previous)
            previous = current
        }
    }

    @Test
    fun `defaultPxPerMm falls back to 16 for invalid xdpi`() {
        val invalid = floatArrayOf(
            Float.NaN,
            0f,
            -0.0f,
            -1e-9f,
            -1f,
            -25.4f,
            -406.4f,
            -Float.MIN_VALUE,
            -Float.MAX_VALUE,
            Float.NEGATIVE_INFINITY,
            Float.POSITIVE_INFINITY
        )
        for (xdpi in invalid) {
            assertEquals(
                "invalid xdpi=$xdpi must fall back to 16 px/mm",
                16.0f,
                CalibrationMath.defaultPxPerMm(xdpi),
                0.0f
            )
        }
    }

    @Test
    fun `defaultPxPerMm does not clamp plausible range`() {
        // 低于 MIN 的合法读数按公式返回：40 dpi -> ~1.575 px/mm（100 dpi 约 3.94 px/mm，仍在合理区间内）
        val low = CalibrationMath.defaultPxPerMm(40f)
        assertEquals(40.0 / 25.4, low.toDouble(), 1e-6)
        assertTrue("40 dpi should be below MIN", low < CalibrationMath.MIN_PX_PER_MM)
        assertFalse("defaultPxPerMm must not clamp", CalibrationMath.isPlausible(low))
        // 100 dpi 虽不常见，但换算结果 3.94 px/mm 仍在 [MIN, MAX] 内
        assertEquals(100.0 / 25.4, CalibrationMath.defaultPxPerMm(100f).toDouble(), 1e-6)
        assertTrue(CalibrationMath.isPlausible(CalibrationMath.defaultPxPerMm(100f)))

        // 高于 MAX 的合法读数按公式返回：6000 dpi -> ~236.22 px/mm
        val high = CalibrationMath.defaultPxPerMm(6000f)
        assertEquals(6000.0 / 25.4, high.toDouble(), 1e-5)
        assertTrue("6000 dpi should be above MAX", high > CalibrationMath.MAX_PX_PER_MM)
        assertFalse("defaultPxPerMm must not clamp", CalibrationMath.isPlausible(high))

        // 极端但有限的 xdpi：不回退 16f、不崩溃；结果有限但不在合理区间
        val huge = CalibrationMath.defaultPxPerMm(Float.MAX_VALUE)
        assertTrue("Float.MAX_VALUE xdpi is legal input", huge.isFinite())
        assertTrue(huge > CalibrationMath.MAX_PX_PER_MM)
        assertFalse(CalibrationMath.isPlausible(huge))

        // 极小正 xdpi 仍属合法输入（非 NaN、非 <= 0）：公式结果下溢为 0，而不是回退 16f
        assertEquals(0.0f, CalibrationMath.defaultPxPerMm(Float.MIN_VALUE), 0.0f)
    }

    @Test
    fun `spanPx multiplies pxPerMm by referenceMm`() {
        // 16 px/mm 的尺子上，1 in = 25.4 mm 参照物跨度约 406.4 px
        assertEquals(406.4f, CalibrationMath.spanPx(16f, 25.4f), 0.0f)
        assertEquals(200f, CalibrationMath.spanPx(2f, 100f), 0.0f)
        assertEquals(4000f, CalibrationMath.spanPx(80f, 50f), 0.0f)
        assertEquals(0f, CalibrationMath.spanPx(16f, 0f), 0.0f)
        assertEquals(0f, CalibrationMath.spanPx(0f, 25.4f), 0.0f)
        // 直接乘法语义（含负参照物）：不校验、不截断
        assertEquals(-254f, CalibrationMath.spanPx(10f, -25.4f), 1e-3f)
        val samples = listOf(
            2f to 10f, 2f to 25.4f, 16f to 25.4f, 23.5f to 50f,
            37.795275f to 101.6f, 50f to 127f, 80f to 300f, 16f to 304.8f
        )
        for ((pxPerMm, referenceMm) in samples) {
            assertEquals(
                "spanPx($pxPerMm, $referenceMm)",
                pxPerMm * referenceMm,
                CalibrationMath.spanPx(pxPerMm, referenceMm),
                0.0f
            )
        }
    }

    @Test
    fun `scaleFromSpan divides spanPx by referenceMm`() {
        // 实测 406.4 px 对应 25.4 mm 参照物 -> 16 px/mm
        assertEquals(16f, CalibrationMath.scaleFromSpan(406.4f, 25.4f), 0.0f)
        assertEquals(2f, CalibrationMath.scaleFromSpan(200f, 100f), 0.0f)
        assertEquals(80f, CalibrationMath.scaleFromSpan(4000f, 50f), 0.0f)
        assertEquals(10f, CalibrationMath.scaleFromSpan(254f, 25.4f), 1e-4f)
        assertEquals(23.5f, CalibrationMath.scaleFromSpan(23.5f * 50f, 50f), 1e-5f)
        val cases = listOf(
            406.4f to 25.4f, 320f to 25.4f, 123.456f to 30.48f,
            0.5f to 0.254f, 4000f to 80f, 152.4f to 152.4f, 1f to 3f
        )
        for ((span, referenceMm) in cases) {
            assertEquals(
                "scaleFromSpan($span, $referenceMm)",
                span / referenceMm,
                CalibrationMath.scaleFromSpan(span, referenceMm),
                0.0f
            )
        }
    }

    @Test
    fun `spanPx and scaleFromSpan are inverses across plausible scales and references`() {
        val scales = floatArrayOf(2f, 3.5f, 8f, 10f, 16f, 23.5f, 37.795275f, 50f, 63.5f, 80f)
        val references = floatArrayOf(1f, 10f, 25.4f, 30.48f, 50f, 101.6f, 127f, 152.4f, 300f)
        for (scale in scales) {
            for (reference in references) {
                val span = CalibrationMath.spanPx(scale, reference)
                assertTrue("span must be positive for scale=$scale reference=$reference", span > 0f)

                val recoveredScale = CalibrationMath.scaleFromSpan(span, reference)
                assertEquals(
                    "scale round trip for scale=$scale reference=$reference",
                    scale,
                    recoveredScale,
                    maxOf(1e-4f, scale * 1e-5f)
                )
                assertTrue(
                    "recovered scale $recoveredScale for scale=$scale reference=$reference must be plausible",
                    CalibrationMath.isPlausible(recoveredScale)
                )

                val recoveredSpan = CalibrationMath.spanPx(recoveredScale, reference)
                assertEquals(
                    "span round trip for scale=$scale reference=$reference",
                    span,
                    recoveredSpan,
                    maxOf(1e-3f, span * 1e-5f)
                )
            }
        }
    }

    @Test
    fun `scaleFromSpan with zero or negative reference follows IEEE division and is not plausible`() {
        // 除以 +0 -> +Infinity
        val infinite = CalibrationMath.scaleFromSpan(100f, 0f)
        assertTrue(infinite.isInfinite())
        assertTrue(infinite > 0f)
        // 0 / 0 -> NaN
        assertTrue(CalibrationMath.scaleFromSpan(0f, 0f).isNaN())
        // 正 / 负 -> 负的有限值
        val negative = CalibrationMath.scaleFromSpan(100f, -25.4f)
        assertTrue(negative.isFinite())
        assertTrue(negative < 0f)
        // 非法输入传播为 NaN / Infinity，而不是伪造一个比例
        assertTrue(CalibrationMath.scaleFromSpan(Float.NaN, 25.4f).isNaN())
        assertTrue(CalibrationMath.scaleFromSpan(Float.POSITIVE_INFINITY, 25.4f).isInfinite())

        // 这些结果都不可用；经 clampScale 统一回退 16f（负有限值则被截断到 MIN）
        assertFalse(CalibrationMath.isPlausible(infinite))
        assertFalse(CalibrationMath.isPlausible(negative))
        assertEquals(16f, CalibrationMath.clampScale(infinite), 0.0f)
        assertEquals(16f, CalibrationMath.clampScale(CalibrationMath.scaleFromSpan(0f, 0f)), 0.0f)
        assertEquals(CalibrationMath.MIN_PX_PER_MM, CalibrationMath.clampScale(negative), 0.0f)
    }

    @Test
    fun `isPlausible accepts finite scales inside the closed range`() {
        val plausible = floatArrayOf(
            CalibrationMath.MIN_PX_PER_MM,
            Math.nextUp(CalibrationMath.MIN_PX_PER_MM),
            2.0001f,
            5f,
            16f,
            40f,
            79.9f,
            Math.nextDown(CalibrationMath.MAX_PX_PER_MM),
            CalibrationMath.MAX_PX_PER_MM
        )
        for (scale in plausible) {
            assertTrue("$scale should be plausible", CalibrationMath.isPlausible(scale))
        }
    }

    @Test
    fun `isPlausible rejects out of range and non finite scales`() {
        val implausible = floatArrayOf(
            Math.nextDown(CalibrationMath.MIN_PX_PER_MM),
            CalibrationMath.MIN_PX_PER_MM - 0.001f,
            1.99f,
            0f,
            -0.0f,
            -1f,
            -Float.MAX_VALUE,
            Float.MIN_VALUE,
            Math.nextUp(CalibrationMath.MAX_PX_PER_MM),
            CalibrationMath.MAX_PX_PER_MM + 0.5f,
            80.01f,
            100f,
            1000f,
            Float.MAX_VALUE,
            Float.NaN,
            Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY
        )
        for (scale in implausible) {
            assertFalse("$scale should not be plausible", CalibrationMath.isPlausible(scale))
        }
    }

    @Test
    fun `clampScale limits finite scales to the closed range`() {
        assertEquals(2f, CalibrationMath.clampScale(2f), 0.0f)
        assertEquals(80f, CalibrationMath.clampScale(80f), 0.0f)
        assertEquals(16f, CalibrationMath.clampScale(16f), 0.0f)
        assertEquals(37.795275f, CalibrationMath.clampScale(37.795275f), 0.0f)
        assertEquals(2.0001f, CalibrationMath.clampScale(2.0001f), 0.0f)
        assertEquals(79.99999f, CalibrationMath.clampScale(79.99999f), 0.0f)

        // 低于 MIN 的有限值 -> 2f
        assertEquals(2f, CalibrationMath.clampScale(0f), 0.0f)
        assertEquals(2f, CalibrationMath.clampScale(1.999f), 0.0f)
        assertEquals(2f, CalibrationMath.clampScale(Math.nextDown(2f)), 0.0f)
        assertEquals(2f, CalibrationMath.clampScale(Float.MIN_VALUE), 0.0f)
        assertEquals(2f, CalibrationMath.clampScale(-1f), 0.0f)
        assertEquals(2f, CalibrationMath.clampScale(-Float.MAX_VALUE), 0.0f)

        // 高于 MAX 的有限值 -> 80f
        assertEquals(80f, CalibrationMath.clampScale(80.0001f), 0.0f)
        assertEquals(80f, CalibrationMath.clampScale(Math.nextUp(80f)), 0.0f)
        assertEquals(80f, CalibrationMath.clampScale(100f), 0.0f)
        assertEquals(80f, CalibrationMath.clampScale(Float.MAX_VALUE), 0.0f)

        // 非有限值 -> 16f（不参与大小比较）
        assertEquals(16f, CalibrationMath.clampScale(Float.NaN), 0.0f)
        assertEquals(16f, CalibrationMath.clampScale(Float.POSITIVE_INFINITY), 0.0f)
        assertEquals(16f, CalibrationMath.clampScale(Float.NEGATIVE_INFINITY), 0.0f)
    }

    @Test
    fun `clampScale always returns a plausible value`() {
        val samples = floatArrayOf(
            Float.NEGATIVE_INFINITY,
            -Float.MAX_VALUE,
            -100f,
            -1f,
            -0.0f,
            0f,
            Float.MIN_VALUE,
            1f,
            Math.nextDown(2f),
            2f,
            Math.nextUp(2f),
            3.5f,
            16f,
            42f,
            Math.nextDown(80f),
            80f,
            Math.nextUp(80f),
            100f,
            Float.MAX_VALUE,
            Float.POSITIVE_INFINITY,
            Float.NaN,
            CalibrationMath.scaleFromSpan(406.4f, 25.4f),
            CalibrationMath.defaultPxPerMm(160f),
            CalibrationMath.defaultPxPerMm(420f),
            CalibrationMath.scaleFromSpan(100f, 0f),
            CalibrationMath.scaleFromSpan(0f, 0f)
        )
        for (scale in samples) {
            val clamped = CalibrationMath.clampScale(scale)
            assertTrue(
                "clampScale($scale) = $clamped must be plausible",
                CalibrationMath.isPlausible(clamped)
            )
            assertTrue(
                "clampScale($scale) = $clamped must stay within [MIN, MAX]",
                clamped >= CalibrationMath.MIN_PX_PER_MM && clamped <= CalibrationMath.MAX_PX_PER_MM
            )
            // 幂等：再次 clamp 不再变化
            assertEquals("clampScale must be idempotent for $scale", clamped, CalibrationMath.clampScale(clamped), 0.0f)
        }
    }
}
