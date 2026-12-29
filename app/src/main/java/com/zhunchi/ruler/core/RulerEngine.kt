package com.zhunchi.ruler.core

import java.util.Locale
import kotlin.math.floor

/**
 * 「准尺」支持的度量单位。
 *
 * [key] 是用于持久化 / 路由的稳定小写标识；[symbol] 是标题区展示用的单位符号。
 */
enum class RulerUnit(val key: String, val symbol: String) {
    CENTIMETER("cm", "cm"),
    MILLIMETER("mm", "mm"),
    INCH("in", "in"),
    FOOT("ft", "ft"),
    MIL("mil", "mil");

    companion object {
        val DEFAULT = CENTIMETER

        /**
         * 按 [key] 精确匹配单位；null、空串、大小写不符或任何未知值一律回退到 [DEFAULT]。
         *
         * 不做 trim / 大小写归一化：只有契约里的 5 个小写 key 是有效值，
         * 其余输入统一视为未知并回退，避免把非契约值静默当成另一种单位。
         */
        fun fromKey(key: String?): RulerUnit = when (key) {
            CENTIMETER.key -> CENTIMETER
            MILLIMETER.key -> MILLIMETER
            INCH.key -> INCH
            FOOT.key -> FOOT
            MIL.key -> MIL
            else -> DEFAULT
        }
    }
}

/**
 * 一个刻度。
 *
 * @property offsetMm 从零点起的物理距离（毫米）。offsetMm = 整数索引 * 基准间隔，一次性相乘，不累加。
 * @property level 层级 0..4：0 最短，4 最长 / 主刻度。UI 按此映射刻度线长度。
 * @property label 仅标注刻度非空；纯数字/小数点文本（Locale.US 风格，小数点固定为 '.'），不带单位。
 *   标注刻度与 level == 4 的刻度完全重合。
 */
data class RulerTick(
    val offsetMm: Double,
    val level: Int,
    val label: String?
)

/**
 * 纯 JVM 的直尺刻度引擎（无 Android 依赖，可在单元测试与预览中直接调用）。
 *
 * 各单位规则（基准间隔 -> 每格 offsetMm 增量；索引 n 从 0 开始）：
 *
 * 1. [RulerUnit.CENTIMETER]：基准 1 mm。n % 10 == 0 -> level 4，label 为整数厘米 "0","1","2",...；
 *    n % 5 == 0（非 10 倍数）-> level 2；其余 level 0。
 * 2. [RulerUnit.MILLIMETER]：基准 1 mm，层级与 cm 相同；n % 10 == 0 -> level 4，
 *    label 为整数毫米 "0","10","20",...。
 * 3. [RulerUnit.INCH]：基准 1/16 in = 1.5875 mm。n % 16 == 0 -> level 4，label 为整数英寸 "0","1","2",...；
 *    n % 8 == 0 -> level 3；n % 4 == 0 -> level 2；n % 2 == 0 -> level 1；其余 level 0。
 * 4. [RulerUnit.FOOT]：十进制英尺，基准 0.01 ft = 3.048 mm。n % 10 == 0 -> level 4，label 为
 *    n == 0 时的 "0"，其余保留 1 位小数（"0.1","0.2",...,"1.0","1.1",...，小数点用 Locale.US 的 '.'）；
 *    n % 5 == 0（非 10 倍数）-> level 2；其余 level 0。
 * 5. [RulerUnit.MIL]：基准 10 mil = 0.254 mm。n % 50 == 0 -> level 4，label 为整数密尔
 *    "0","500","1000",...；n % 10 == 0（非 50 倍数）-> level 3（100 mil）；n % 5 == 0（非 10 倍数）
 *    -> level 2（50 mil）；其余 level 0（10 mil 小刻度）。
 *
 * 所有单位中，标注刻度（label != null）的集合恰好等于 level == 4 的集合。
 */
object RulerEngine {

    /**
     * 可见长度容差的绝对下限（毫米）。只用来吸收 Double 侧的乘法 / 加法舍入尾差，
     * 不用于放宽「略小于刻度时不包含」的判定；真正的容差来自 [toleranceMm] 的半 ULP 项。
     */
    private const val ABSOLUTE_TOLERANCE_MM = 1e-9

    /**
     * 单次调用允许生成的最大刻度数（安全上限，非业务规则）。
     *
     * 1,000,000 个刻度对应 MIL 下约 254 m、CM 下 1 km 的尺长，远超直尺 App 的整屏 / 长尺场景
     * （2000 mm 的 MIL 仅 7875 个刻度）。超过该上限时抛出 [IllegalArgumentException]，
     * 而不是尝试分配必然耗尽内存的列表。
     */
    private const val MAX_TICK_COUNT = 1_000_000

    /** 主刻度 / 标注刻度的 level。 */
    private const val LEVEL_MAJOR = 4

    // 各单位基准间隔的物理长度（毫米），直接取规则中给出的十进制精确值：
    //   cm / mm : 1 mm
    //   in      : 1/16 in = 1.5875 mm
    //   ft      : 0.01 ft = 3.048 mm
    //   mil     : 10 mil = 0.254 mm
    private const val STEP_MM_CENTIMETER = 1.0
    private const val STEP_MM_MILLIMETER = 1.0
    private const val STEP_MM_INCH = 1.5875
    private const val STEP_MM_FOOT = 3.048
    private const val STEP_MM_MIL = 0.254

    /**
     * 生成从零点到 [visibleLengthMm] 的全部刻度。
     *
     * 返回的列表从 offsetMm = 0 开始，按 offsetMm 严格升序，包含所有 offsetMm <= visibleLengthMm 的刻度，
     * 不包含超出可见范围的刻度；0 刻度始终存在且带 label "0"、level 4。
     *
     * 浮点容差：入参是 Float，任何「恰好等于某刻度」的调用（如 25.4f 表示 1 in）实际传入的
     * 是该十进制值最接近的 Float，可能与真实刻度位置相差最多半个 Float ULP。因此判定条件为
     * `offsetMm <= visibleLengthMm + tolerance`，其中 tolerance = 0.5 * ulp(visibleLengthMm) + 1e-9 mm
     * （见 [toleranceMm]）。这保证 25.4f / 101.6f / 304.8f / 609.6f 等值能纳入对应的主刻度，
     * 而比某刻度小一个 Float ULP 的值（哪怕只小一个 ULP）仍会排除该刻度。
     *
     * 精度的保证：偏移量一律由整数索引 n 一次相乘得到（offsetMm = n * 基准间隔），不做逐刻度累加，
     * 因此没有累积漂移；索引与偏移量一一对应，不会重复、缺失或乱序。
     *
     * 复杂度 O(刻度数)，无正则、无格式化开销（仅 FT 的主刻度做一次整数格式化）。
     * 200 mm 的 MIL 约 788 个刻度，2000 mm 的 MIL 约 7875 个刻度，均在毫秒级完成。
     *
     * @param unit 单位及其刻度规则。
     * @param visibleLengthMm 可见物理长度（毫米）。
     * @return 新分配的列表；visibleLengthMm <= 0（含 -0.0f、负无穷）或为 NaN 时返回空列表。
     * @throws IllegalArgumentException visibleLengthMm 为 +Infinity，或所需刻度数超过 1,000,000 的安全上限。
     */
    fun ticks(unit: RulerUnit, visibleLengthMm: Float): List<RulerTick> {
        // 契约：visibleLengthMm <= 0 返回空列表。
        // NaN 与任何数比较都为 false，没有任何偏移量 <= NaN，所以同样返回空列表。
        if (visibleLengthMm.isNaN() || visibleLengthMm <= 0f) return emptyList()
        // 走到这里 visibleLengthMm 必为有限正数或 +Infinity；+Infinity 需要无限多个刻度，无法满足，明确拒绝。
        require(visibleLengthMm.isFinite()) {
            "visibleLengthMm must be finite, was $visibleLengthMm"
        }

        val step = stepMm(unit)
        val tolerance = toleranceMm(visibleLengthMm)
        val limit = visibleLengthMm.toDouble() + tolerance

        // 先按公式取候选最大索引，再按「索引 * 间隔 <= limit」双向校正，
        // 使索引集合与逐刻度比较的结果完全一致，不受除法舍入影响（例如 limit/step 恰好差 1 个 ULP）。
        val candidate = floor(limit / step)
        require(candidate + 1.0 <= MAX_TICK_COUNT.toDouble()) {
            "visibleLengthMm=$visibleLengthMm needs more than $MAX_TICK_COUNT " +
                "$unit ticks; refusing to allocate such a large list"
        }
        var maxIndex = candidate.toLong()
        while ((maxIndex + 1L).toDouble() * step <= limit) maxIndex++
        while (maxIndex > 0L && maxIndex.toDouble() * step > limit) maxIndex--

        val count = (maxIndex + 1L).toInt()
        val ticks = ArrayList<RulerTick>(count)
        for (index in 0L..maxIndex) {
            val level = levelFor(unit, index)
            ticks.add(
                RulerTick(
                    // 每个刻度独立由整数索引相乘得到：无累加，故无累积漂移。
                    offsetMm = index.toDouble() * step,
                    level = level,
                    // 所有单位的标注刻度集合都恰好是 level == 4 的集合，非主刻度不分配字符串。
                    label = if (level == LEVEL_MAJOR) labelForMajorTick(unit, index) else null
                )
            )
        }
        return ticks
    }

    /**
     * 刻度包含容差（毫米）：半个 Float ULP + 1e-9。
     *
     * visibleLengthMm 是 Float，其相对真实十进制值的舍入误差最多为半个 ULP（ULP = 2^-23 量级）。
     * 取半个 ULP 作为容差，恰好覆盖「把真实刻度值转成最近 Float」带来的误差：
     *  - 25.4f（真实 25.4，误差 3.8e-7，半 ULP 9.5e-7）-> 1 in 刻度被包含；
     *  - 101.6f（误差 1.5e-6，半 ULP 3.8e-6）-> 4 in 刻度被包含；
     *  - 304.8f / 609.6f（误差 1.2e-5 / 2.4e-5，半 ULP 1.5e-5 / 3.1e-5）-> 1 ft / 2 ft 刻度被包含；
     *  - nextDown(30f)、nextDown(25.4f) 等「小一个 Float ULP」的值与刻度的距离 >= 半个 ULP，
     *    仍会被排除（见 RulerEngineBoundaryTest）。
     * 额外加 1e-9 mm 只用于吸收 Double 侧乘法 / 加法的舍入尾差（刻度偏移量与十进制真值可差约 1e-13）。
     */
    private fun toleranceMm(visibleLengthMm: Float): Double =
        ABSOLUTE_TOLERANCE_MM + 0.5 * Math.ulp(visibleLengthMm).toDouble()

    /** 各单位基准间隔的毫米数，即相邻两个刻度的物理间距。 */
    private fun stepMm(unit: RulerUnit): Double = when (unit) {
        RulerUnit.CENTIMETER -> STEP_MM_CENTIMETER
        RulerUnit.MILLIMETER -> STEP_MM_MILLIMETER
        RulerUnit.INCH -> STEP_MM_INCH
        RulerUnit.FOOT -> STEP_MM_FOOT
        RulerUnit.MIL -> STEP_MM_MIL
    }

    /**
     * 按整数索引计算层级。分支顺序即优先级：整除性范围更大的分支在前。
     * 所有分支的返回值都落在 0..4。
     */
    private fun levelFor(unit: RulerUnit, index: Long): Int = when (unit) {
        // 1 mm 基准：每 1 mm 细刻度(0)，每 5 mm 中刻度(2)，每 10 mm 主刻度(4)。
        RulerUnit.CENTIMETER,
        RulerUnit.MILLIMETER -> when {
            index % 10L == 0L -> 4
            index % 5L == 0L -> 2
            else -> 0
        }

        // 1/16 in 基准：1/16 -> 0，1/8 -> 1，1/4 -> 2，1/2 -> 3，1 in -> 4。
        RulerUnit.INCH -> when {
            index % 16L == 0L -> 4
            index % 8L == 0L -> 3
            index % 4L == 0L -> 2
            index % 2L == 0L -> 1
            else -> 0
        }

        // 0.01 ft 基准：每 0.05 ft 中刻度(2)，每 0.1 ft 主刻度(4)。
        RulerUnit.FOOT -> when {
            index % 10L == 0L -> 4
            index % 5L == 0L -> 2
            else -> 0
        }

        // 10 mil 基准：每 50 mil 中刻度(2)，每 100 mil 大刻度(3)，每 500 mil 主刻度(4)。
        // 50 的倍数同时是 10 的倍数，先命中第一个分支，因此后两个分支天然只覆盖「非 50 倍数」。
        RulerUnit.MIL -> when {
            index % 50L == 0L -> 4
            index % 10L == 0L -> 3
            index % 5L == 0L -> 2
            else -> 0
        }
    }

    /**
     * 主刻度（level == 4）的标注文本。只对主刻度调用。
     *
     * 每个单位的主刻度索引集合与标注刻度集合相同：
     * cm: n % 10 == 0；mm: n % 10 == 0；in: n % 16 == 0；ft: n % 10 == 0；mil: n % 50 == 0。
     * 所有文本都不带单位，数字为 ASCII，小数点为 '.'（Locale.US），与系统 Locale 无关。
     */
    private fun labelForMajorTick(unit: RulerUnit, index: Long): String = when (unit) {
        // 整数厘米：n = 0,10,20,... -> "0","1","2",...
        RulerUnit.CENTIMETER -> (index / 10L).toString()

        // 整数毫米：n = 0,10,20,... -> "0","10","20",...
        RulerUnit.MILLIMETER -> index.toString()

        // 整数英寸：n = 0,16,32,... -> "0","1","2",...
        RulerUnit.INCH -> (index / 16L).toString()

        // 英尺：n = 0 -> "0"；n = 10,20,...,90 -> "0.1".."0.9"；n = 100,110,... -> "1.0","1.1",...
        RulerUnit.FOOT -> if (index == 0L) "0" else formatFootLabel(index)

        // 整数密尔：n = 0,50,100,... -> "0","500","1000",...
        RulerUnit.MIL -> (index * 10L).toString()
    }

    /**
     * 十进制英尺的标签：index 以 0.01 ft 为单位且为 10 的倍数，故 (index / 10) 即 0.1 ft 的个数。
     * 整数位与十分位用整数除法 / 取余拆分，再以 Locale.US 格式化：
     *  - index = 10  -> 0.1 ft  -> "0.1"
     *  - index = 100 -> 1.0 ft  -> "1.0"（保留 1 位小数，不是 "1"）
     *  - index = 1010 -> 10.1 ft -> "10.1"
     * 不使用 Double 格式化，因此不存在二进制浮点舍入或系统 Locale 把小数点变成逗号的风险。
     */
    private fun formatFootLabel(index: Long): String {
        val tenthsOfFoot = index / 10L
        val wholeFeet = tenthsOfFoot / 10L
        val tenths = tenthsOfFoot % 10L
        return String.format(Locale.US, "%d.%d", wholeFeet, tenths)
    }
}
