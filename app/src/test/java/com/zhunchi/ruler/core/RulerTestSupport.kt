package com.zhunchi.ruler.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/**
 * 测试辅助：独立于实现、按题面规则重新表述的「参照规则」与全量不变量断言。
 *
 * 这里刻意不调用 RulerEngine 的私有逻辑，也不复用实现里的任何常量；
 * 若实现偏离题面（层级 / 标签 / 间隔 / 容差），[assertTickSequence] 会在具体索引处失败并给出可读信息。
 */

/** 与题面「允许极小浮点容差」一致的参照容差：半个 Float ULP + 1e-9 mm。 */
internal fun toleranceMm(visibleLengthMm: Float): Double =
    1e-9 + 0.5 * Math.ulp(visibleLengthMm).toDouble()

/** 各单位的基准间隔（毫米）。 */
internal fun expectedStepMm(unit: RulerUnit): Double = when (unit) {
    RulerUnit.CENTIMETER -> 1.0
    RulerUnit.MILLIMETER -> 1.0
    RulerUnit.INCH -> 1.5875
    RulerUnit.FOOT -> 3.048
    RulerUnit.MIL -> 0.254
}

/** 独立的层级参照实现（按题面文字逐条转写）。 */
internal fun expectedLevel(unit: RulerUnit, index: Int): Int = when (unit) {
    RulerUnit.CENTIMETER, RulerUnit.MILLIMETER -> when {
        index % 10 == 0 -> 4
        index % 5 == 0 -> 2
        else -> 0
    }

    RulerUnit.INCH -> when {
        index % 16 == 0 -> 4
        index % 8 == 0 -> 3
        index % 4 == 0 -> 2
        index % 2 == 0 -> 1
        else -> 0
    }

    RulerUnit.FOOT -> when {
        index % 10 == 0 -> 4
        index % 5 == 0 -> 2
        else -> 0
    }

    RulerUnit.MIL -> when {
        index % 50 == 0 -> 4
        index % 10 == 0 -> 3
        index % 5 == 0 -> 2
        else -> 0
    }
}

/** 独立的标签参照实现（按题面文字逐条转写）。 */
internal fun expectedLabel(unit: RulerUnit, index: Int): String? = when (unit) {
    RulerUnit.CENTIMETER -> if (index % 10 == 0) (index / 10).toString() else null
    RulerUnit.MILLIMETER -> if (index % 10 == 0) index.toString() else null
    RulerUnit.INCH -> if (index % 16 == 0) (index / 16).toString() else null
    RulerUnit.FOOT -> when {
        index % 10 != 0 -> null
        index == 0 -> "0"
        else -> "${index / 100}.${(index / 10) % 10}"
    }

    RulerUnit.MIL -> if (index % 50 == 0) (index * 10).toString() else null
}

/** 按出现顺序取全部非空标签。 */
internal fun labelsOf(ticks: List<RulerTick>): List<String> = ticks.mapNotNull { it.label }

/** 各 level 的刻度数量（只包含实际出现的 level）。 */
internal fun countByLevel(ticks: List<RulerTick>): Map<Int, Int> =
    ticks.groupingBy { it.level }.eachCount()

/**
 * 全量校验一段刻度序列：
 *  - 非空，首刻度 offsetMm 恰为 0、level 4、label "0"；
 *  - offsetMm 严格升序（无重复、无乱序）；
 *  - 每个刻度 offsetMm <= visibleLengthMm + 容差（不越界）；
 *  - 第 i 个刻度的 offsetMm = i * 基准间隔（无缺失、无累加漂移、索引连续）；
 *  - level 在 0..4 且与规则一致，label 与规则一致（非标注刻度必须为 null）；
 *  - 下一个未包含的刻度（索引 = size）必须越过可见范围 + 容差（没有漏刻度）。
 */
internal fun assertTickSequence(
    unit: RulerUnit,
    visibleLengthMm: Float,
    ticks: List<RulerTick>
) {
    val step = expectedStepMm(unit)
    val limit = visibleLengthMm.toDouble() + toleranceMm(visibleLengthMm)
    val context = "$unit @ ${visibleLengthMm}mm"

    assertTrue("$context: tick list must not be empty (zero tick is always present)", ticks.isNotEmpty())

    val zero = ticks.first()
    assertEquals("$context: first tick offset", 0.0, zero.offsetMm, 0.0)
    assertEquals("$context: zero tick level", 4, zero.level)
    assertEquals("$context: zero tick label", "0", zero.label)

    var previous = Double.NEGATIVE_INFINITY
    for ((index, tick) in ticks.withIndex()) {
        assertTrue(
            "$context: offsets must be strictly ascending at index $index " +
                "(previous=$previous, current=${tick.offsetMm})",
            tick.offsetMm > previous
        )
        previous = tick.offsetMm

        assertTrue(
            "$context: tick $index at ${tick.offsetMm}mm exceeds visible + tolerance ($limit)",
            tick.offsetMm <= limit
        )
        assertEquals(
            "$context: offset of tick $index must be index * step ($step)",
            index.toDouble() * step,
            tick.offsetMm,
            1e-9
        )
        assertTrue(
            "$context: level of tick $index out of 0..4: ${tick.level}",
            tick.level in 0..4
        )
        assertEquals("$context: level of tick $index", expectedLevel(unit, index), tick.level)
        assertEquals("$context: label of tick $index", expectedLabel(unit, index), tick.label)
    }

    // 完整覆盖：紧接着的下一个基准刻度必须严格超出可见范围 + 容差；否则说明漏掉了应包含的刻度。
    val nextOffset = ticks.size.toDouble() * step
    assertTrue(
        "$context: tick index ${ticks.size} at ${nextOffset}mm was omitted even though it is within " +
            "visible + tolerance ($limit)",
        nextOffset > limit
    )
}
