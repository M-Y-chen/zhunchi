package com.zhunchi.ruler.core

import org.junit.Assert.assertEquals
import org.junit.Test

/** RulerUnit 的 key / symbol 契约与 fromKey 回退规则。 */
class RulerUnitTest {

    @Test
    fun `enum exposes the five contract units in order with matching keys and symbols`() {
        assertEquals(
            listOf("cm", "mm", "in", "ft", "mil"),
            RulerUnit.values().map { it.key }
        )
        assertEquals(
            listOf("cm", "mm", "in", "ft", "mil"),
            RulerUnit.values().map { it.symbol }
        )
        assertEquals(
            listOf(
                RulerUnit.CENTIMETER,
                RulerUnit.MILLIMETER,
                RulerUnit.INCH,
                RulerUnit.FOOT,
                RulerUnit.MIL
            ),
            RulerUnit.values().toList()
        )
        // key 与 symbol 各自唯一，避免持久化 / 展示混淆
        assertEquals(5, RulerUnit.values().map { it.key }.toSet().size)
        assertEquals(5, RulerUnit.values().map { it.symbol }.toSet().size)
        // 每个单位 key 与 symbol 一致（题面契约）
        for (unit in RulerUnit.values()) {
            assertEquals("key/symbol mismatch for $unit", unit.key, unit.symbol)
        }
    }

    @Test
    fun `default unit is centimeter`() {
        assertEquals(RulerUnit.CENTIMETER, RulerUnit.DEFAULT)
        assertEquals("cm", RulerUnit.DEFAULT.key)
    }

    @Test
    fun `fromKey maps every canonical key to its unit`() {
        for (unit in RulerUnit.values()) {
            assertEquals("fromKey(${unit.key})", unit, RulerUnit.fromKey(unit.key))
        }
        assertEquals(RulerUnit.CENTIMETER, RulerUnit.fromKey("cm"))
        assertEquals(RulerUnit.MILLIMETER, RulerUnit.fromKey("mm"))
        assertEquals(RulerUnit.INCH, RulerUnit.fromKey("in"))
        assertEquals(RulerUnit.FOOT, RulerUnit.fromKey("ft"))
        assertEquals(RulerUnit.MIL, RulerUnit.fromKey("mil"))
    }

    @Test
    fun `fromKey falls back to the default for null empty and unknown keys`() {
        val unknownKeys = listOf<String?>(
            null,
            "",
            " ",
            "  ",
            "\t",
            "\n",
            // 大小写不符：key 精确匹配，不做大小写归一化
            "CM",
            "Mm",
            "IN",
            "Ft",
            "MIL",
            "Mil",
            "Centimeter",
            "centimeter",
            // 带空白 / 换行：不做 trim
            "cm ",
            " cm",
            "cm\n",
            "mil ",
            // 近义或拼写错误
            "cms",
            "mms",
            "inch",
            "inches",
            "feet",
            "foot",
            "mils",
            "m",
            "c",
            "cm2",
            "0",
            "1",
            "unknown",
            "毫米",
            "厘米",
            "厘米 cm"
        )
        for (key in unknownKeys) {
            assertEquals(
                "fromKey(${renderKey(key)}) must fall back to DEFAULT",
                RulerUnit.DEFAULT,
                RulerUnit.fromKey(key)
            )
        }
    }

    @Test
    fun `fromKey is stable for repeated calls and does not depend on surrounding state`() {
        // 往返：units -> key -> unit 恒等
        for (unit in RulerUnit.values()) {
            assertEquals(unit, RulerUnit.fromKey(unit.key))
            assertEquals(unit, RulerUnit.fromKey(unit.key))
        }
        // 回退值固定为 CENTIMETER，后续未知查询不会污染映射
        assertEquals(RulerUnit.DEFAULT, RulerUnit.fromKey("nope"))
        assertEquals(RulerUnit.INCH, RulerUnit.fromKey("in"))
        assertEquals(RulerUnit.DEFAULT, RulerUnit.fromKey(null))
        assertEquals(RulerUnit.MIL, RulerUnit.fromKey("mil"))
    }

    private fun renderKey(key: String?): String =
        if (key == null) "null" else "\"" + key.replace("\n", "\\n").replace("\t", "\\t") + "\""
}
