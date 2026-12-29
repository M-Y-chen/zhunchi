package com.zhunchi.ruler.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * 各单位刻度规则测试：
 *  - 典型长度（100 mm / 200 mm）下的刻度数量、标签序列、首尾范围与 level 分布；
 *  - 所有规定的 label 刻度与关键 level 判定（cm 5 mm = 2；inch 1/8 = 1、1/2 = 3；mil 50 / 100 / 500 等）；
 *  - 严格升序、不越界、无重复、无缺失由 [assertTickSequence] 对每个刻度做全量校验。
 */
class RulerEngineTest {

    // ==================== CENTIMETER ====================

    @Test
    fun `centimeter 100mm yields 101 ticks labelled 0 through 10`() {
        val ticks = RulerEngine.ticks(RulerUnit.CENTIMETER, 100f)

        assertEquals(101, ticks.size)
        assertTickSequence(RulerUnit.CENTIMETER, 100f, ticks)

        // 首尾
        assertEquals(0.0, ticks.first().offsetMm, 0.0)
        assertEquals(4, ticks.first().level)
        assertEquals("0", ticks.first().label)
        assertEquals(100.0, ticks.last().offsetMm, 0.0)
        assertEquals(4, ticks.last().level)
        assertEquals("10", ticks.last().label)

        // 只有整数厘米刻度有标签："0".."10"
        assertEquals((0..10).map(Int::toString), labelsOf(ticks))
        assertEquals(mapOf(0 to 80, 2 to 10, 4 to 11), countByLevel(ticks))

        // 1 mm 细刻度、5 mm 中刻度、10 mm 主刻度
        assertEquals(0, ticks[1].level)
        assertNull(ticks[1].label)
        assertEquals(1.0, ticks[1].offsetMm, 0.0)
        assertEquals(0, ticks[4].level)
        assertNull(ticks[4].label)
        assertEquals(2, ticks[5].level) // 5 mm = level 2
        assertNull(ticks[5].label)
        assertEquals(5.0, ticks[5].offsetMm, 0.0)
        assertEquals(2, ticks[15].level)
        assertNull(ticks[15].label)
        assertEquals(4, ticks[20].level)
        assertEquals("2", ticks[20].label)
        assertEquals(2, ticks[25].level)
        assertNull(ticks[25].label)
        assertEquals(4, ticks[30].level)
        assertEquals("3", ticks[30].label)
        assertEquals(30.0, ticks[30].offsetMm, 0.0)
        assertEquals(2, ticks[95].level)
        assertNull(ticks[95].label)
        assertEquals(4, ticks[100].level)
        assertEquals("10", ticks[100].label)

        // 每个 level 4 刻度都带标签，其余层级不带标签；标签是无单位、无小数的整数文本
        for (tick in ticks) {
            if (tick.level == 4) assertNotNull(tick.label) else assertNull(tick.label)
        }
        assertTrue(
            ticks.mapNotNull { it.label }.all { label -> label.isNotEmpty() && label.all { it in '0'..'9' } }
        )
    }

    @Test
    fun `centimeter 200mm yields 201 ticks labelled 0 through 20`() {
        val ticks = RulerEngine.ticks(RulerUnit.CENTIMETER, 200f)

        assertEquals(201, ticks.size)
        assertTickSequence(RulerUnit.CENTIMETER, 200f, ticks)
        assertEquals((0..20).map(Int::toString), labelsOf(ticks))
        assertEquals(mapOf(0 to 160, 2 to 20, 4 to 21), countByLevel(ticks))

        assertEquals(0.0, ticks.first().offsetMm, 0.0)
        assertEquals(200.0, ticks.last().offsetMm, 0.0)
        assertEquals("20", ticks.last().label)
        assertEquals(4, ticks.last().level)

        // 5 mm = level 2；10 mm = level 4 且标签 "1"；25 mm = level 2；30 mm = "3"
        assertEquals(2, ticks[5].level)
        assertNull(ticks[5].label)
        assertEquals(4, ticks[10].level)
        assertEquals("1", ticks[10].label)
        assertEquals(2, ticks[25].level)
        assertNull(ticks[25].label)
        assertEquals(4, ticks[30].level)
        assertEquals("3", ticks[30].label)
        assertEquals(2, ticks[175].level)
        assertNull(ticks[175].label)
        assertEquals(0, ticks[199].level)
        assertNull(ticks[199].label)
        assertEquals(4, ticks[200].level)
        assertEquals("20", ticks[200].label)
    }

    // ==================== MILLIMETER ====================

    @Test
    fun `millimeter 100mm shares centimetre hierarchy but labels whole millimetres`() {
        val cm = RulerEngine.ticks(RulerUnit.CENTIMETER, 100f)
        val mm = RulerEngine.ticks(RulerUnit.MILLIMETER, 100f)

        assertEquals(101, mm.size)
        assertTickSequence(RulerUnit.MILLIMETER, 100f, mm)
        assertEquals(
            listOf("0", "10", "20", "30", "40", "50", "60", "70", "80", "90", "100"),
            labelsOf(mm)
        )
        assertEquals((0..100 step 10).map(Int::toString), labelsOf(mm))
        assertEquals(mapOf(0 to 80, 2 to 10, 4 to 11), countByLevel(mm))

        // 刻度位置与层级和 cm 完全一致（同一把尺，只是标注单位不同）
        assertEquals(cm.map { it.offsetMm }, mm.map { it.offsetMm })
        assertEquals(cm.map { it.level }, mm.map { it.level })

        // 关键刻度
        assertEquals(2, mm[5].level) // 5 mm = level 2
        assertNull(mm[5].label)
        assertEquals(0, mm[1].level) // 1 mm = level 0
        assertNull(mm[1].label)
        assertEquals(4, mm[10].level)
        assertEquals("10", mm[10].label)
        assertEquals(4, mm[50].level)
        assertEquals("50", mm[50].label)
        assertEquals(2, mm[95].level)
        assertNull(mm[95].label)
        assertEquals(4, mm[100].level)
        assertEquals("100", mm[100].label)

        // mm 的标签是整数毫米：cm 上 "1" 的位置在 mm 上必须是 "10"
        for (i in 1 until mm.size) {
            if (i % 10 == 0) {
                assertNotNull(cm[i].label)
                assertNotNull(mm[i].label)
                assertTrue("mm label at $i must differ from cm label", mm[i].label != cm[i].label)
            }
        }
        assertTrue(
            mm.mapNotNull { it.label }.all { label -> label.isNotEmpty() && label.all { it in '0'..'9' } }
        )
    }

    @Test
    fun `millimeter 200mm labels 0 through 200 in steps of 10`() {
        val ticks = RulerEngine.ticks(RulerUnit.MILLIMETER, 200f)

        assertEquals(201, ticks.size)
        assertTickSequence(RulerUnit.MILLIMETER, 200f, ticks)
        assertEquals((0..200 step 10).map(Int::toString), labelsOf(ticks))
        assertEquals(mapOf(0 to 160, 2 to 20, 4 to 21), countByLevel(ticks))

        assertEquals(200.0, ticks.last().offsetMm, 0.0)
        assertEquals("200", ticks.last().label)
        assertEquals(4, ticks[30].level)
        assertEquals("30", ticks[30].label)
        assertEquals(2, ticks[35].level)
        assertNull(ticks[35].label)
        assertEquals(4, ticks[130].level)
        assertEquals("130", ticks[130].label)
        assertEquals(0, ticks[199].level)
        assertNull(ticks[199].label)
    }

    // ==================== INCH ====================

    @Test
    fun `inch 100mm yields 63 ticks ending at 98_425mm`() {
        val ticks = RulerEngine.ticks(RulerUnit.INCH, 100f)

        // n = 0..62；63 * 1.5875 = 100.0125 > 100，故不包含 63 号刻度
        assertEquals(63, ticks.size)
        assertTickSequence(RulerUnit.INCH, 100f, ticks)

        // 整英寸标注：0 in, 1 in, 2 in, 3 in
        assertEquals(listOf("0", "1", "2", "3"), labelsOf(ticks))
        assertEquals(mapOf(0 to 31, 1 to 16, 2 to 8, 3 to 4, 4 to 4), countByLevel(ticks))

        assertEquals(0.0, ticks.first().offsetMm, 0.0)
        assertEquals("0", ticks.first().label)
        assertEquals(4, ticks.first().level)
        assertEquals(98.425, ticks.last().offsetMm, 1e-9) // 62 / 16 in
        assertEquals(1, ticks.last().level)
        assertNull(ticks.last().label)

        // 1 in = 25.4 mm, 2 in = 50.8 mm, 3 in = 76.2 mm，各带整数英寸标签
        assertEquals(25.4, ticks[16].offsetMm, 1e-9)
        assertEquals(4, ticks[16].level)
        assertEquals("1", ticks[16].label)
        assertEquals(50.8, ticks[32].offsetMm, 1e-9)
        assertEquals(4, ticks[32].level)
        assertEquals("2", ticks[32].label)
        assertEquals(76.2, ticks[48].offsetMm, 1e-9)
        assertEquals(4, ticks[48].level)
        assertEquals("3", ticks[48].label)

        // 只有整英寸刻度带标签
        for (i in ticks.indices) {
            if (i % 16 == 0) assertNotNull(ticks[i].label) else assertNull(ticks[i].label)
        }
        // 标签为纯整数文本、不带单位
        assertTrue(
            ticks.mapNotNull { it.label }.all { label -> label.isNotEmpty() && label.all { it in '0'..'9' } }
        )
    }

    @Test
    fun `inch 200mm yields 126 ticks labelled 0 through 7 inches`() {
        val ticks = RulerEngine.ticks(RulerUnit.INCH, 200f)

        // n = 0..125；125 * 1.5875 = 198.4375；126 * 1.5875 = 200.025 > 200
        assertEquals(126, ticks.size)
        assertTickSequence(RulerUnit.INCH, 200f, ticks)

        assertEquals((0..7).map(Int::toString), labelsOf(ticks))
        assertEquals(listOf("0", "1", "2", "3", "4", "5", "6", "7"), labelsOf(ticks))
        assertEquals(mapOf(0 to 63, 1 to 31, 2 to 16, 3 to 8, 4 to 8), countByLevel(ticks))

        assertEquals(198.4375, ticks.last().offsetMm, 1e-9) // 125 / 16 in
        assertEquals(0, ticks.last().level)
        assertNull(ticks.last().label)

        // 4 in = 101.6 mm, 5 in = 127 mm, 6 in = 152.4 mm, 7 in = 177.8 mm
        assertEquals(101.6, ticks[64].offsetMm, 1e-9)
        assertEquals(4, ticks[64].level)
        assertEquals("4", ticks[64].label)
        assertEquals(127.0, ticks[80].offsetMm, 1e-9)
        assertEquals("5", ticks[80].label)
        assertEquals(4, ticks[80].level)
        assertEquals(152.4, ticks[96].offsetMm, 1e-9)
        assertEquals("6", ticks[96].label)
        assertEquals(4, ticks[96].level)
        assertEquals(177.8, ticks[112].offsetMm, 1e-9)
        assertEquals("7", ticks[112].label)
        assertEquals(4, ticks[112].level)
    }

    @Test
    fun `inch levels follow sixteenth eighth quarter half and whole inch hierarchy`() {
        val ticks = RulerEngine.ticks(RulerUnit.INCH, 100f)

        // 0 到 1 英寸（含）每 1/16 的 level：
        // 0, 1/16, 2/16(1/8), 3/16, 4/16(1/4), 5/16, 6/16(3/8), 7/16, 8/16(1/2), 9/16, 10/16, 11/16, 12/16, 13/16, 14/16, 15/16, 16/16(1 in)
        val firstInchLevels = listOf(4, 0, 1, 0, 2, 0, 1, 0, 3, 0, 1, 0, 2, 0, 1, 0, 4)
        for (n in firstInchLevels.indices) {
            assertEquals("level at $n/16 in", firstInchLevels[n], ticks[n].level)
        }

        // 关键判定（题面明确要求）：1/16 -> 0；1/8 -> 1；1/4 -> 2；1/2 -> 3；1 in -> 4
        assertEquals(0, ticks[1].level) // 1/16 in = 1.5875 mm
        assertNull(ticks[1].label)
        assertEquals(1, ticks[2].level) // 1/8 in = 3.175 mm
        assertEquals(3.175, ticks[2].offsetMm, 1e-9)
        assertNull(ticks[2].label)
        assertEquals(2, ticks[4].level) // 1/4 in = 6.35 mm
        assertEquals(6.35, ticks[4].offsetMm, 1e-9)
        assertNull(ticks[4].label)
        assertEquals(3, ticks[8].level) // 1/2 in = 12.7 mm
        assertEquals(12.7, ticks[8].offsetMm, 1e-9)
        assertNull(ticks[8].label)
        assertEquals(4, ticks[16].level) // 1 in = 25.4 mm
        assertEquals(25.4, ticks[16].offsetMm, 1e-9)
        assertEquals("1", ticks[16].label)

        // 1 in 之后：1-1/8 = level 1，1-1/4 = level 2，1-1/2 = level 3，1-3/4 = level 2，2 in = level 4
        assertEquals(1, ticks[18].level)
        assertEquals(2, ticks[20].level)
        assertEquals(3, ticks[24].level)
        assertEquals(2, ticks[28].level)
        assertEquals(1, ticks[30].level)
        assertEquals(4, ticks[32].level)
        assertEquals("2", ticks[32].label)
        assertEquals(0, ticks[17].level)

        // 3 in = level 4 带标签 "3"；2-1/2 in 是 level 3 但不带标签
        assertEquals(4, ticks[48].level)
        assertEquals("3", ticks[48].label)
        assertEquals(3, ticks[40].level)
        assertNull(ticks[40].label)

        // 63 个刻度的层级 / 标签逐条由规则推导校验
        for (i in ticks.indices) {
            val expected = when {
                i % 16 == 0 -> 4
                i % 8 == 0 -> 3
                i % 4 == 0 -> 2
                i % 2 == 0 -> 1
                else -> 0
            }
            assertEquals("level at index $i", expected, ticks[i].level)
            assertEquals("label presence at index $i", i % 16 == 0, ticks[i].label != null)
        }
    }

    // ==================== FOOT ====================

    @Test
    fun `foot 100mm yields 33 ticks labelled 0 through 0_3 feet`() {
        val ticks = RulerEngine.ticks(RulerUnit.FOOT, 100f)

        // n = 0..32；33 * 3.048 = 100.584 > 100
        assertEquals(33, ticks.size)
        assertTickSequence(RulerUnit.FOOT, 100f, ticks)

        assertEquals(listOf("0", "0.1", "0.2", "0.3"), labelsOf(ticks))
        assertEquals(mapOf(0 to 26, 2 to 3, 4 to 4), countByLevel(ticks))

        assertEquals(0.0, ticks.first().offsetMm, 0.0)
        assertEquals(97.536, ticks.last().offsetMm, 1e-9) // 32 * 3.048
        assertEquals(0, ticks.last().level)
        assertNull(ticks.last().label)

        // 0.01 ft 细刻度
        assertEquals(3.048, ticks[1].offsetMm, 1e-9)
        assertEquals(0, ticks[1].level)
        assertNull(ticks[1].label)
        // 0.05 ft = 15.24 mm -> level 2
        assertEquals(15.24, ticks[5].offsetMm, 1e-9)
        assertEquals(2, ticks[5].level)
        assertNull(ticks[5].label)
        // 0.1 ft = 30.48 mm -> level 4 标签 "0.1"
        assertEquals(30.48, ticks[10].offsetMm, 1e-9)
        assertEquals(4, ticks[10].level)
        assertEquals("0.1", ticks[10].label)
        // 0.15 ft = 45.72 mm -> level 2；0.2 ft = 60.96 mm -> level 4 标签 "0.2"
        assertEquals(45.72, ticks[15].offsetMm, 1e-9)
        assertEquals(2, ticks[15].level)
        assertEquals(60.96, ticks[20].offsetMm, 1e-9)
        assertEquals(4, ticks[20].level)
        assertEquals("0.2", ticks[20].label)
        // 0.25 ft = 76.2 mm -> level 2；0.3 ft = 91.44 mm -> level 4 标签 "0.3"
        assertEquals(76.2, ticks[25].offsetMm, 1e-9)
        assertEquals(2, ticks[25].level)
        assertEquals(91.44, ticks[30].offsetMm, 1e-9)
        assertEquals(4, ticks[30].level)
        assertEquals("0.3", ticks[30].label)

        // 只有 0.1 ft 的整数倍带标签
        for (i in ticks.indices) {
            if (i % 10 == 0) assertNotNull(ticks[i].label) else assertNull(ticks[i].label)
        }
        // 标签：'0' 或带 Locale.US 小数点的 1 位小数；无逗号、无单位、无空格
        val labels = labelsOf(ticks)
        assertTrue(labels.filter { it != "0" }.all { it.contains('.') && !it.contains(',') })
        assertTrue(labels.all { label -> label.all { it in '0'..'9' || it == '.' } })
    }

    @Test
    fun `foot 200mm yields 66 ticks labelled 0 through 0_6 feet`() {
        val ticks = RulerEngine.ticks(RulerUnit.FOOT, 200f)

        // n = 0..65；65 * 3.048 = 198.12；66 * 3.048 = 201.168 > 200
        assertEquals(66, ticks.size)
        assertTickSequence(RulerUnit.FOOT, 200f, ticks)
        assertEquals(
            listOf("0", "0.1", "0.2", "0.3", "0.4", "0.5", "0.6"),
            labelsOf(ticks)
        )
        assertEquals(mapOf(0 to 52, 2 to 7, 4 to 7), countByLevel(ticks))

        assertEquals(198.12, ticks.last().offsetMm, 1e-9)
        assertEquals(2, ticks.last().level) // 65 = 13 * 5，非 10 的倍数
        assertNull(ticks.last().label)
        // 0.5 ft = 152.4 mm；0.6 ft = 182.88 mm
        assertEquals(152.4, ticks[50].offsetMm, 1e-9)
        assertEquals(4, ticks[50].level)
        assertEquals("0.5", ticks[50].label)
        assertEquals(182.88, ticks[60].offsetMm, 1e-9)
        assertEquals(4, ticks[60].level)
        assertEquals("0.6", ticks[60].label)
        assertEquals(0, ticks[1].level)
    }

    @Test
    fun `foot labels keep one decimal with Locale US point including whole feet`() {
        // 1 ft = 304.8 mm -> 最后一个刻度为 "1.0"，不是 "1"
        val oneFoot = RulerEngine.ticks(RulerUnit.FOOT, 304.8f)
        assertEquals(101, oneFoot.size)
        assertTickSequence(RulerUnit.FOOT, 304.8f, oneFoot)
        assertEquals(
            listOf("0", "0.1", "0.2", "0.3", "0.4", "0.5", "0.6", "0.7", "0.8", "0.9", "1.0"),
            labelsOf(oneFoot)
        )
        assertEquals(304.8, oneFoot[100].offsetMm, 1e-9)
        assertEquals(4, oneFoot[100].level)
        assertEquals("1.0", oneFoot[100].label)

        // 1 m = 1000 mm：标签覆盖 "0.1".."1.0".."3.2"
        val metre = RulerEngine.ticks(RulerUnit.FOOT, 1000f)
        assertEquals(329, metre.size)
        assertTickSequence(RulerUnit.FOOT, 1000f, metre)
        val expectedMetreLabels = (0..32).map { tenths ->
            if (tenths == 0) "0" else "${tenths / 10}.${tenths % 10}"
        }
        assertEquals(expectedMetreLabels, labelsOf(metre))
        assertEquals("1.0", metre[100].label)
        assertEquals("1.1", metre[110].label)
        assertEquals("2.0", metre[200].label)
        assertEquals("3.0", metre[300].label)
        assertEquals("3.2", metre[320].label)
        assertEquals(4, metre[100].level)
        assertEquals(999.744, metre.last().offsetMm, 1e-9) // 328 * 3.048
        assertEquals(0, metre.last().level)
        assertEquals(mapOf(0 to 263, 2 to 33, 4 to 33), countByLevel(metre))

        // 跨过两位数整英尺：10.0 ft 与 10.1 ft 的标签
        val longer = RulerEngine.ticks(RulerUnit.FOOT, 3100f)
        assertEquals(1018, longer.size)
        assertTickSequence(RulerUnit.FOOT, 3100f, longer)
        assertEquals(3048.0, longer[1000].offsetMm, 1e-9)
        assertEquals(4, longer[1000].level)
        assertEquals("10.0", longer[1000].label)
        assertEquals(3078.48, longer[1010].offsetMm, 1e-9)
        assertEquals(4, longer[1010].level)
        assertEquals("10.1", longer[1010].label)
        assertEquals("0", longer[0].label)
        assertEquals(3099.816, longer.last().offsetMm, 1e-9) // 1017 * 3.048

        // 所有标签都是 Locale.US 风格："0" 或 "<整数>.<恰好 1 位小数>"；
        // 不接受 "1"、"0.10"、"1,0"、"0.1 ft" 等其他形式。
        val pattern = Regex("""^(0|(0|[1-9][0-9]*)\.[0-9])$""")
        for (ticks in listOf(oneFoot, metre, longer)) {
            for (label in labelsOf(ticks)) {
                assertTrue("unexpected foot label: '$label'", pattern.matches(label))
                assertTrue("foot label must not contain a comma: '$label'", !label.contains(','))
                assertTrue("foot label must not contain a unit suffix: '$label'", !label.contains("ft"))
            }
        }
    }

    // ==================== MIL ====================

    @Test
    fun `mil 100mm yields 394 ticks with 500 mil label ticks`() {
        val ticks = RulerEngine.ticks(RulerUnit.MIL, 100f)

        // n = 0..393；394 * 0.254 = 100.076 > 100
        assertEquals(394, ticks.size)
        assertTickSequence(RulerUnit.MIL, 100f, ticks)

        assertEquals(
            listOf("0", "500", "1000", "1500", "2000", "2500", "3000", "3500"),
            labelsOf(ticks)
        )
        assertEquals(mapOf(0 to 315, 2 to 39, 3 to 32, 4 to 8), countByLevel(ticks))

        assertEquals(0.0, ticks.first().offsetMm, 0.0)
        assertEquals(99.822, ticks.last().offsetMm, 1e-9) // 393 * 0.254
        assertEquals(0, ticks.last().level)
        assertNull(ticks.last().label)

        // 10 mil = 0.254 mm -> 最小刻度 level 0；50 mil = 1.27 mm -> level 2；100 mil = 2.54 mm -> level 3
        assertEquals(0.254, ticks[1].offsetMm, 1e-9)
        assertEquals(0, ticks[1].level)
        assertNull(ticks[1].label)
        assertEquals(1.27, ticks[5].offsetMm, 1e-9)
        assertEquals(2, ticks[5].level) // 50 mil = level 2
        assertNull(ticks[5].label)
        assertEquals(2.54, ticks[10].offsetMm, 1e-9)
        assertEquals(3, ticks[10].level) // 100 mil = level 3
        assertNull(ticks[10].label)
        // 100 mil 的奇数倍仍是 level 3；50 mil 的奇数倍（非 100 倍数）是 level 2；490 mil 是 level 0
        assertEquals(3, ticks[30].level) // 300 mil
        assertEquals(2, ticks[15].level) // 150 mil
        assertEquals(0, ticks[49].level) // 490 mil
        // 500 mil = 12.7 mm -> level 4 标签 "500"；1000 mil = 25.4 mm -> "1000"
        assertEquals(12.7, ticks[50].offsetMm, 1e-9)
        assertEquals(4, ticks[50].level)
        assertEquals("500", ticks[50].label)
        assertEquals(25.4, ticks[100].offsetMm, 1e-9)
        assertEquals(4, ticks[100].level)
        assertEquals("1000", ticks[100].label)
        assertEquals("1500", ticks[150].label)
        assertEquals(38.1, ticks[150].offsetMm, 1e-9)
        assertEquals("3500", ticks[350].label)
        assertEquals(88.9, ticks[350].offsetMm, 1e-9)
        assertEquals(4, ticks[350].level)

        // 标签只在 500 mil（n % 50 == 0）的刻度上；不存在 level 1
        for (i in ticks.indices) {
            if (i % 50 == 0) assertNotNull(ticks[i].label) else assertNull(ticks[i].label)
        }
        assertTrue(ticks.none { it.level == 1 })
        assertTrue(
            ticks.mapNotNull { it.label }.all { label -> label.isNotEmpty() && label.all { it in '0'..'9' } }
        )
    }

    @Test
    fun `mil 200mm yields 788 ticks with 16 label ticks`() {
        val ticks = RulerEngine.ticks(RulerUnit.MIL, 200f)

        // n = 0..787；787 * 0.254 = 199.898；788 * 0.254 = 200.152 > 200
        assertEquals(788, ticks.size)
        assertTickSequence(RulerUnit.MIL, 200f, ticks)
        assertEquals((0..7500 step 500).map(Int::toString), labelsOf(ticks))
        assertEquals(mapOf(0 to 630, 2 to 79, 3 to 63, 4 to 16), countByLevel(ticks))

        assertEquals(199.898, ticks.last().offsetMm, 1e-9)
        assertEquals(0, ticks.last().level)
        assertNull(ticks.last().label)
        assertEquals(190.5, ticks[750].offsetMm, 1e-9) // 7500 mil
        assertEquals("7500", ticks[750].label)
        assertEquals(4, ticks[750].level)
        assertEquals(190.754, ticks[751].offsetMm, 1e-9)
        assertEquals(0, ticks[751].level)
    }

    @Test
    fun `mil 127mm equals 5 inches and ends on the 5000 mil label tick`() {
        val milTicks = RulerEngine.ticks(RulerUnit.MIL, 127f)
        val inchTicks = RulerEngine.ticks(RulerUnit.INCH, 127f)

        // n = 0..500；500 * 0.254 = 127 mm 恰好是 5 in
        assertEquals(501, milTicks.size)
        assertTickSequence(RulerUnit.MIL, 127f, milTicks)
        assertEquals((0..5000 step 500).map(Int::toString), labelsOf(milTicks))
        assertEquals(mapOf(0 to 400, 2 to 50, 3 to 40, 4 to 11), countByLevel(milTicks))
        assertEquals(127.0, milTicks.last().offsetMm, 1e-9)
        assertEquals(4, milTicks.last().level)
        assertEquals("5000", milTicks.last().label)

        // inch 在 127 mm 处：80 * 1.5875 = 127 mm，共 81 个刻度，最后一个标签是 "5"
        assertEquals(81, inchTicks.size)
        assertTickSequence(RulerUnit.INCH, 127f, inchTicks)
        assertEquals(127.0, inchTicks.last().offsetMm, 1e-9)
        assertEquals(4, inchTicks.last().level)
        assertEquals("5", inchTicks.last().label)
        // 两种单位的最后刻度是同一个物理位置
        assertEquals(inchTicks.last().offsetMm, milTicks.last().offsetMm, 1e-9)
        assertEquals(5 * 25.4, milTicks.last().offsetMm, 1e-9)
    }

    @Test(timeout = 10_000)
    fun `mil 2000mm yields 7875 ticks without duplicates gaps or ordering errors`() {
        val ticks = RulerEngine.ticks(RulerUnit.MIL, 2000f)

        // n = 0..7874；7874 * 0.254 = 1999.996；7875 * 0.254 = 2000.25 > 2000
        assertEquals(7875, ticks.size)
        assertTickSequence(RulerUnit.MIL, 2000f, ticks)
        assertEquals(mapOf(0 to 6300, 2 to 787, 3 to 630, 4 to 158), countByLevel(ticks))

        // 无重复：偏移量严格升序 => 与索引一一对应
        assertEquals(ticks.size, ticks.map { it.offsetMm }.distinct().size)
        // 相邻间距恒为 0.254 mm，每个偏移量恰为 index * 0.254：无缺失、无累积漂移
        for (i in 1 until ticks.size) {
            assertEquals("gap at $i", 0.254, ticks[i].offsetMm - ticks[i - 1].offsetMm, 1e-9)
            assertEquals("offset at $i", i * 0.254, ticks[i].offsetMm, 1e-9)
        }

        // 首尾与最后一个标注刻度
        assertEquals(1999.996, ticks.last().offsetMm, 1e-9) // 7874 * 0.254
        assertEquals(0, ticks.last().level)
        assertNull(ticks.last().label)
        val labels = labelsOf(ticks)
        assertEquals(158, labels.size)
        assertEquals("0", labels.first())
        assertEquals("78500", labels.last()) // 7850 * 10 mil = 78.5 in = 1993.9 mm
        assertEquals(1993.9, ticks[7850].offsetMm, 1e-9)
        assertEquals("78500", ticks[7850].label)
        assertEquals(4, ticks[7850].level)
        assertEquals(1994.916, ticks[7854].offsetMm, 1e-9) // 7854 * 0.254
        assertEquals(0, ticks[7854].level)
        assertNull(ticks[7854].label)

        // 全部标注刻度：index % 50 == 0、level 4、label == index * 10；其余无标签
        var labelCount = 0
        for (i in ticks.indices) {
            if (i % 50 == 0) {
                assertEquals("label at $i", (i * 10L).toString(), ticks[i].label)
                assertEquals("level at $i", 4, ticks[i].level)
                labelCount++
            } else {
                assertNull(ticks[i].label)
                assertTrue("only label ticks may be level 4 (index $i)", ticks[i].level != 4)
            }
        }
        assertEquals(158, labelCount)
    }

    // ==================== Locale 无关性 ====================

    @Test
    fun `labels keep Locale US decimal point even when the default locale uses commas`() {
        val previous = Locale.getDefault()
        try {
            // 德语等 Locale 的十进制分隔符是逗号；标签必须不受系统 Locale 影响，仍使用 '.'
            Locale.setDefault(Locale.GERMANY)
            assertEquals("0,1", String.format("%.1f", 0.1))

            val footTicks = RulerEngine.ticks(RulerUnit.FOOT, 3100f)
            assertEquals("0", footTicks[0].label)
            assertEquals("0.1", footTicks[10].label)
            assertEquals("1.0", footTicks[100].label)
            assertEquals("1.1", footTicks[110].label)
            assertEquals("10.0", footTicks[1000].label)
            assertEquals("10.1", footTicks[1010].label)
            assertTrue(
                "foot labels must not switch to comma decimals",
                labelsOf(footTicks).none { it.contains(',') }
            )

            // 其他单位的标签仍为纯 ASCII 整数文本（不受 Locale 的数字分组 / 数字形状影响）
            for (unit in listOf(
                RulerUnit.CENTIMETER,
                RulerUnit.MILLIMETER,
                RulerUnit.INCH,
                RulerUnit.MIL
            )) {
                val labels = labelsOf(RulerEngine.ticks(unit, 3048f))
                assertTrue("$unit labels must be non-empty", labels.isNotEmpty())
                assertTrue(
                    "$unit labels must be plain ASCII digits",
                    labels.all { label -> label.isNotEmpty() && label.all { it in '0'..'9' } }
                )
            }
        } finally {
            Locale.setDefault(previous)
        }
    }
}
