package com.zhunchi.ruler.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * 边界 / 容差 / 健壮性测试：
 *  - visibleLengthMm 恰好落在主刻度上（30 mm、25.4 mm = 1 in、30.48 mm = 0.1 ft、12.7 mm = 500 mil 等）时包含该刻度；
 *  - 略小于刻度（含只小一个 Float ULP）时不包含该刻度；
 *  - 0 / 负数 / 极小正数 / NaN / 非有限值 / 超长输入的行为；
 *  - 整屏规模（100 / 200 / 2000 mm）下各单位的数量，以及多组长度下的全量不变量。
 */
class RulerEngineBoundaryTest {

    // ==================== 整屏长度规模 ====================

    @Test
    fun `typical screen lengths yield expected tick counts for every unit`() {
        val expectedCounts: Map<Float, Map<RulerUnit, Int>> = mapOf(
            100f to mapOf(
                RulerUnit.CENTIMETER to 101,
                RulerUnit.MILLIMETER to 101,
                RulerUnit.INCH to 63,
                RulerUnit.FOOT to 33,
                RulerUnit.MIL to 394
            ),
            200f to mapOf(
                RulerUnit.CENTIMETER to 201,
                RulerUnit.MILLIMETER to 201,
                RulerUnit.INCH to 126,
                RulerUnit.FOOT to 66,
                RulerUnit.MIL to 788
            ),
            2000f to mapOf(
                RulerUnit.CENTIMETER to 2001,
                RulerUnit.MILLIMETER to 2001,
                RulerUnit.INCH to 1260,
                RulerUnit.FOOT to 657,
                RulerUnit.MIL to 7875
            )
        )
        for ((visibleMm, counts) in expectedCounts) {
            for (unit in RulerUnit.values()) {
                assertEquals(
                    "tick count for $unit at $visibleMm mm",
                    counts.getValue(unit),
                    RulerEngine.ticks(unit, visibleMm).size
                )
            }
        }
    }

    @Test(timeout = 15_000)
    fun `sequence invariants hold for every unit at typical and 2000mm lengths`() {
        for (unit in RulerUnit.values()) {
            for (visibleMm in floatArrayOf(100f, 200f, 2000f)) {
                assertTickSequence(unit, visibleMm, RulerEngine.ticks(unit, visibleMm))
            }
        }
    }

    // ==================== 恰好等于刻度：包含；小一个 ULP：排除 ====================

    @Test
    fun `centimeter tick at exactly 30mm is included while one float ulp below is excluded`() {
        val at = RulerEngine.ticks(RulerUnit.CENTIMETER, 30f)
        assertEquals(31, at.size)
        assertEquals(30.0, at.last().offsetMm, 0.0)
        assertEquals(4, at.last().level)
        assertEquals("3", at.last().label)

        val justBelowFloat = Math.nextDown(30f) // 29.999998092651367，比 30 f 小恰好一个 Float ULP
        val below = RulerEngine.ticks(RulerUnit.CENTIMETER, justBelowFloat)
        assertEquals(30, below.size)
        assertEquals(29.0, below.last().offsetMm, 0.0)
        assertEquals(0, below.last().level)
        assertNull(below.last().label)
        assertTrue("30 mm tick must be excluded below 30 mm", below.none { it.offsetMm >= 30.0 })
        assertTrue("label 3 must be absent below 30 mm", below.none { it.label == "3" })

        // 明显小于：29.999 mm、29.9 mm、29 mm 都不包含 30 mm 刻度
        for (visible in floatArrayOf(29.999f, 29.9f, 29f)) {
            val ticks = RulerEngine.ticks(RulerUnit.CENTIMETER, visible)
            assertEquals("count at $visible mm", 30, ticks.size)
            assertEquals(29.0, ticks.last().offsetMm, 0.0)
            assertTrue(ticks.none { it.label == "3" })
        }
        // 略大于：30.0001 mm 仍包含 30 mm 刻度（且不包含 31 mm 刻度）
        val justAbove = RulerEngine.ticks(RulerUnit.CENTIMETER, 30.0001f)
        assertEquals(31, justAbove.size)
        assertEquals("3", justAbove.last().label)
    }

    @Test
    fun `inch tick at exactly one inch is included while one float ulp below is excluded`() {
        // 25.4f 是最接近 25.4 的 Float（实际为 25.399999618530273）；1 in 刻度在 25.4 mm 处，
        // 两者只差 3.8e-7 mm（< 半个 Float ULP），必须包含。
        val at = RulerEngine.ticks(RulerUnit.INCH, 25.4f)
        assertEquals(17, at.size) // n = 0..16
        assertEquals(0, at[15].level) // 15/16 in 仍是无标签细刻度
        assertNull(at[15].label)
        val oneInch = at.last()
        assertEquals(25.4, oneInch.offsetMm, 1e-9)
        assertEquals(16, (oneInch.offsetMm / 1.5875).toInt())
        assertEquals(4, oneInch.level)
        assertEquals("1", oneInch.label)
        assertEquals(listOf("0", "1"), labelsOf(at))
        // 刻度位置可以比 Float 入参高出至多容差
        assertTrue(
            "included tick may exceed the Float argument only within tolerance",
            oneInch.offsetMm <= 25.4f.toDouble() + toleranceMm(25.4f)
        )
        // 下一个刻度 17/16 in = 26.9875 mm 必须超出可见范围 + 容差
        assertTrue(at.none { it.offsetMm > 25.4 + 1e-9 })

        val justBelowFloat = Math.nextDown(25.4f) // 25.39999771118164，比 25.4f 小一个 Float ULP
        val below = RulerEngine.ticks(RulerUnit.INCH, justBelowFloat)
        assertEquals(16, below.size) // n = 0..15
        assertEquals(23.8125, below.last().offsetMm, 1e-9) // 15/16 in
        assertEquals(0, below.last().level)
        assertNull(below.last().label)
        assertEquals(listOf("0"), labelsOf(below))
        assertTrue("1 in tick must be excluded one ULP below 25.4f", below.none { it.offsetMm >= 25.4 })

        // 明显小于：25.3 mm、25 mm 都不包含 1 in 刻度
        for (visible in floatArrayOf(25.3f, 25f)) {
            val ticks = RulerEngine.ticks(RulerUnit.INCH, visible)
            assertEquals("count at $visible mm", 16, ticks.size)
            assertTrue(ticks.none { it.label == "1" })
        }
    }

    @Test
    fun `foot tick at exactly 0_1 ft is included while one float ulp below is excluded`() {
        val at = RulerEngine.ticks(RulerUnit.FOOT, 30.48f)
        assertEquals(11, at.size) // n = 0..10
        val tenth = at.last()
        assertEquals(30.48, tenth.offsetMm, 1e-9)
        assertEquals(4, tenth.level)
        assertEquals("0.1", tenth.label)
        assertEquals(listOf("0", "0.1"), labelsOf(at))

        val justBelowFloat = Math.nextDown(30.48f)
        val below = RulerEngine.ticks(RulerUnit.FOOT, justBelowFloat)
        assertEquals(10, below.size) // n = 0..9
        assertEquals(27.432, below.last().offsetMm, 1e-9) // 9 * 3.048
        assertEquals(0, below.last().level)
        assertNull(below.last().label)
        assertEquals(listOf("0"), labelsOf(below))
        assertTrue("0.1 ft tick must be excluded one ULP below 30.48f", below.none { it.offsetMm >= 30.48 })
    }

    @Test
    fun `mil tick at exactly 500mil is included while one float ulp below is excluded`() {
        val at = RulerEngine.ticks(RulerUnit.MIL, 12.7f)
        assertEquals(51, at.size) // n = 0..50
        val halfThousand = at.last()
        assertEquals(12.7, halfThousand.offsetMm, 1e-9)
        assertEquals(4, halfThousand.level)
        assertEquals("500", halfThousand.label)
        assertEquals(listOf("0", "500"), labelsOf(at))

        val justBelowFloat = Math.nextDown(12.7f)
        val below = RulerEngine.ticks(RulerUnit.MIL, justBelowFloat)
        assertEquals(50, below.size) // n = 0..49
        assertEquals(12.446, below.last().offsetMm, 1e-9) // 49 * 0.254
        assertEquals(0, below.last().level)
        assertNull(below.last().label)
        assertEquals(listOf("0"), labelsOf(below))
        assertTrue("500 mil tick must be excluded one ULP below 12.7f", below.none { it.offsetMm >= 12.7 })
    }

    @Test
    fun `mil smallest non zero tick at 0_254mm is included only when visible length reaches it`() {
        val at = RulerEngine.ticks(RulerUnit.MIL, 0.254f)
        assertEquals(2, at.size)
        assertEquals(0.0, at[0].offsetMm, 0.0)
        assertEquals("0", at[0].label)
        assertEquals(0.254, at[1].offsetMm, 1e-12)
        assertEquals(0, at[1].level)
        assertNull(at[1].label)

        val below = RulerEngine.ticks(RulerUnit.MIL, Math.nextDown(0.254f))
        assertEquals(1, below.size)
        assertEquals(0.0, below.single().offsetMm, 0.0)
        assertEquals("0", below.single().label)
        assertEquals(4, below.single().level)
    }

    @Test
    fun `exact label ticks are included at every magnitude from 1cm up to 3m`() {
        val cases: List<Pair<RulerUnit, List<Pair<Float, String>>>> = listOf(
            RulerUnit.CENTIMETER to listOf(
                10f to "1", 30f to "3", 100f to "10", 200f to "20",
                500f to "50", 1000f to "100", 2000f to "200", 5000f to "500"
            ),
            RulerUnit.MILLIMETER to listOf(
                10f to "10", 30f to "30", 100f to "100", 200f to "200",
                500f to "500", 1000f to "1000", 2000f to "2000", 5000f to "5000"
            ),
            // 25.4f / 76.2f / 101.6f / 152.4f / 304.8f / 609.6f 的 Float 值都略微偏离十进制真值，
            // 仍必须包含对应的整英寸刻度。
            RulerUnit.INCH to listOf(
                25.4f to "1", 50.8f to "2", 76.2f to "3", 101.6f to "4",
                127f to "5", 152.4f to "6", 177.8f to "7", 203.2f to "8",
                254f to "10", 304.8f to "12", 609.6f to "24"
            ),
            RulerUnit.FOOT to listOf(
                30.48f to "0.1", 60.96f to "0.2", 91.44f to "0.3",
                304.8f to "1.0", 609.6f to "2.0", 914.4f to "3.0", 3048f to "10.0"
            ),
            RulerUnit.MIL to listOf(
                12.7f to "500",
                25.4f to "1000", 38.1f to "1500", 50.8f to "2000", 63.5f to "2500",
                76.2f to "3000", 88.9f to "3500", 101.6f to "4000", 127f to "5000",
                152.4f to "6000", 254f to "10000", 304.8f to "12000", 1016f to "40000",
                3048f to "120000"
            )
        )
        for ((unit, unitCases) in cases) {
            for ((visibleMm, label) in unitCases) {
                assertExactLabelTickIsLast(unit, visibleMm, label)
            }
        }
    }

    @Test
    fun `one float ulp below a label tick excludes that tick across all units`() {
        val targets: Map<RulerUnit, List<Double>> = mapOf(
            RulerUnit.CENTIMETER to listOf(10.0, 30.0, 100.0, 200.0, 1000.0, 2000.0, 5000.0),
            RulerUnit.MILLIMETER to listOf(10.0, 30.0, 100.0, 200.0, 1000.0, 2000.0, 5000.0),
            RulerUnit.INCH to listOf(
                25.4, 50.8, 76.2, 101.6, 127.0, 152.4, 177.8, 203.2, 254.0, 304.8, 609.6
            ),
            RulerUnit.FOOT to listOf(30.48, 60.96, 91.44, 304.8, 609.6, 914.4, 3048.0),
            RulerUnit.MIL to listOf(
                12.7, 25.4, 38.1, 50.8, 63.5, 76.2, 88.9,
                101.6, 127.0, 152.4, 254.0, 304.8, 1016.0, 3048.0
            )
        )
        for ((unit, unitTargets) in targets) {
            val step = expectedStepMm(unit)
            for (target in unitTargets) {
                val atFloat = target.toFloat()
                // 恰好等于刻度：包含，且是列表最后一个刻度
                val atTicks = RulerEngine.ticks(unit, atFloat)
                val included = atTicks.last()
                assertTrue(
                    "$unit: label tick at $target mm must be included at visible=$atFloat",
                    included.level == 4 && included.offsetMm >= target - 1e-9
                )

                // 小一个 Float ULP：排除该刻度；刻度序列连续，故数量 = 该刻度的索引
                val justBelowFloat = Math.nextDown(atFloat)
                val below = RulerEngine.ticks(unit, justBelowFloat)
                val index = Math.round(target / step).toInt()
                assertTrue(
                    "$unit: tick at $target mm must be excluded at nextDown($atFloat)=$justBelowFloat",
                    below.none { it.offsetMm >= target - 1e-9 }
                )
                assertEquals("$unit: count at $justBelowFloat mm", index, below.size)
                assertEquals(
                    "$unit: last offset at $justBelowFloat mm",
                    (index - 1) * step,
                    below.last().offsetMm,
                    1e-9
                )
                assertEquals("$unit: last level at $justBelowFloat mm", expectedLevel(unit, index - 1), below.last().level)
            }
        }
    }

    // ==================== 非正常输入 ====================

    @Test
    fun `zero and negative visible lengths return an empty list for every unit`() {
        val nonPositive = floatArrayOf(
            0f, -0.0f, -Float.MIN_VALUE, -1e-9f, -0.001f, -1f, -25.4f,
            -100f, -2000f, -Float.MAX_VALUE, Float.NEGATIVE_INFINITY
        )
        for (unit in RulerUnit.values()) {
            for (visible in nonPositive) {
                assertTrue(
                    "$unit @ $visible mm should yield no ticks",
                    RulerEngine.ticks(unit, visible).isEmpty()
                )
            }
        }
    }

    @Test
    fun `nan visible length returns an empty list`() {
        for (unit in RulerUnit.values()) {
            assertTrue("$unit @ NaN should yield no ticks", RulerEngine.ticks(unit, Float.NaN).isEmpty())
        }
    }

    @Test
    fun `tiny positive visible length still yields exactly the zero tick`() {
        for (unit in RulerUnit.values()) {
            val ticks = RulerEngine.ticks(unit, Float.MIN_VALUE) // 最小正 Float（次正规数 1.4e-45）
            assertEquals("$unit @ Float.MIN_VALUE", 1, ticks.size)
            val zero = ticks.single()
            assertEquals(0.0, zero.offsetMm, 0.0)
            assertEquals(4, zero.level)
            assertEquals("0", zero.label)
        }
        // 小于最小非零刻度（MIL 0.254 mm）的正长度：所有单位都只返回 0 刻度
        for (unit in RulerUnit.values()) {
            val ticks = RulerEngine.ticks(unit, 0.1f)
            assertEquals("$unit @ 0.1 mm", 1, ticks.size)
            assertEquals(0.0, ticks.single().offsetMm, 0.0)
            assertEquals(4, ticks.single().level)
            assertEquals("0", ticks.single().label)
        }
    }

    @Test
    fun `positive infinity and absurdly long visible lengths are rejected with IllegalArgumentException`() {
        for (unit in RulerUnit.values()) {
            assertRejected("$unit @ +Infinity") { RulerEngine.ticks(unit, Float.POSITIVE_INFINITY) }
        }
        // 1,000,000 mm 的 cm 需要 1,000,001 个刻度，超过 1,000,000 的安全上限
        assertRejected("cm @ 1,000,000 mm") { RulerEngine.ticks(RulerUnit.CENTIMETER, 1_000_000f) }
        // 1e9 mm 的 MIL 需要约 39 亿个刻度
        assertRejected("mil @ 1e9 mm") { RulerEngine.ticks(RulerUnit.MIL, 1_000_000_000f) }
        assertRejected("inch @ Float.MAX_VALUE") { RulerEngine.ticks(RulerUnit.INCH, Float.MAX_VALUE) }
        assertRejected("foot @ Float.MAX_VALUE") { RulerEngine.ticks(RulerUnit.FOOT, Float.MAX_VALUE) }
    }

    // ==================== 多长度全量不变量 ====================

    @Test(timeout = 20_000)
    fun `sequence invariants hold for a spread of visible lengths`() {
        val lengths = floatArrayOf(
            0.01f, 0.1f, 0.254f, 0.5f, 1f, 2.54f, 3.048f, 10f, 12.7f, 25.4f,
            30f, 30.48f, 50.8f, 100f, 101.6f, 127f, 152.4f, 200f, 203.2f,
            254f, 304.8f, 609.6f, 914.4f, 1000f, 2000f, 3048f
        )
        for (unit in RulerUnit.values()) {
            val step = expectedStepMm(unit)
            for (visible in lengths) {
                val ticks = RulerEngine.ticks(unit, visible)
                assertTickSequence(unit, visible, ticks)

                // 无重复偏移量
                assertEquals(
                    "$unit @ $visible mm: duplicate offsets",
                    ticks.size,
                    ticks.map { it.offsetMm }.distinct().size
                )
                // 相邻间距恒为一个基准间隔：没有缺失刻度，也没有累积漂移
                for (i in 1 until ticks.size) {
                    val gap = ticks[i].offsetMm - ticks[i - 1].offsetMm
                    assertEquals("$unit @ $visible mm: gap at index $i", step, gap, 1e-9)
                }
                // 最后一个刻度贴近可见长度（超出量不超过容差）
                val limit = visible.toDouble() + toleranceMm(visible)
                assertTrue(
                    "$unit @ $visible mm: last offset ${ticks.last().offsetMm} beyond limit $limit",
                    ticks.last().offsetMm <= limit
                )
                // 首尾范围：首刻度恒为 0，末刻度离可见长度的距离小于一个基准间隔 + 容差
                assertEquals(0.0, ticks.first().offsetMm, 0.0)
                assertTrue(
                    "$unit @ $visible mm: last offset ${ticks.last().offsetMm} is too far from $visible",
                    visible - ticks.last().offsetMm < step + toleranceMm(visible)
                )
            }
        }
    }

    // ==================== 辅助 ====================

    /** 标签对应的物理位置（毫米），由标注值独立换算，用于校验末刻度确实是该标注刻度。 */
    private fun offsetOfLabel(unit: RulerUnit, label: String): Double = when (unit) {
        RulerUnit.CENTIMETER -> label.toDouble() * 10.0 // 1 cm
        RulerUnit.MILLIMETER -> label.toDouble() * 1.0 // 1 mm
        RulerUnit.INCH -> label.toDouble() * 25.4 // 1 in
        RulerUnit.FOOT -> label.toDouble() * 304.8 // 1 ft
        RulerUnit.MIL -> label.toDouble() * 25.4 / 1000.0 // 1 mil = 0.001 in
    }

    /**
     * 断言 visibleLengthMm 恰好等于某标注刻度时：整段序列合法、末刻度就是该标注刻度（level 4、标签正确、
     * 物理位置与标注换算值一致），且末刻度不超过可见长度 + 容差。
     */
    private fun assertExactLabelTickIsLast(unit: RulerUnit, visibleLengthMm: Float, expectedLabel: String) {
        val ticks = RulerEngine.ticks(unit, visibleLengthMm)
        assertTickSequence(unit, visibleLengthMm, ticks)
        val last = ticks.last()
        assertEquals("$unit @ $visibleLengthMm mm: last tick level", 4, last.level)
        assertEquals("$unit @ $visibleLengthMm mm: last tick label", expectedLabel, last.label)
        assertEquals(
            "$unit @ $visibleLengthMm mm: physical position of label $expectedLabel",
            offsetOfLabel(unit, expectedLabel),
            last.offsetMm,
            1e-9
        )
        assertTrue(
            "$unit @ $visibleLengthMm mm: exact tick at ${last.offsetMm} may exceed the Float argument only within tolerance",
            last.offsetMm <= visibleLengthMm.toDouble() + toleranceMm(visibleLengthMm)
        )
    }

    private fun assertRejected(case: String, block: () -> Unit) {
        try {
            block()
        } catch (expected: IllegalArgumentException) {
            return
        }
        fail("$case should have thrown IllegalArgumentException")
    }
}
