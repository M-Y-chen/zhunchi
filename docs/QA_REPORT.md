# 准尺 · QA 与验证报告

- 更新日期：2026-12-30（Asia/Shanghai）
- 当前发布：**v1.2.1**（versionCode 5，1,060,594 字节，SHA-256 `C3908109C9E262F9B313DA1B3C27700E64F8728FF3E8EC012C89FC18AA121E8A`，沿用 v1.2.0 起的同一把正式发布密钥，证书主题 `CN=cmy` 为历史密钥标识；应用开发者为实名陈名洋）
- 当前版本专项记录：[`docs/QA_MARKERS.md`](QA_MARKERS.md)（开发者实名同步、隐私合规 50 项、A/B 标线 57 项、签名与权限）；[`docs/WEBSITE_QA.md`](WEBSITE_QA.md)（官网 v1.2.1 与隐私政策页）；[`store/huawei/`](../store/huawei/README.md)（**华为 Android 应用个人开发者上架物料已准备；账号已注册实名陈名洋；应用尚未提交**）；[`store/xiaomi/`](../store/xiaomi/README.md)（小米素材与个人软著 **陈名洋 / V1.2.1**；**小米不接受个人开发者，当前个人版本不可提交，需企业主体，尚未提交/获证**）
- 安装包与校验值：[README](../README.md#立即安装)；发布密钥备份：[`keystore/README.md`](../keystore/README.md)；华为提审清单：[`store/huawei/SUBMISSION_CHECKLIST.md`](../store/huawei/SUBMISSION_CHECKLIST.md)；小米提审清单：[`store/xiaomi/SUBMISSION_CHECKLIST.md`](../store/xiaomi/SUBMISSION_CHECKLIST.md)

## 当前版本 v1.2.1（2026-12-30）

| 检查 | 结果 |
|---|---|
| Android JUnit（刻度/校准/参照物 52 + A/B 标线 16 + 隐私政策 4） | **72 / 72** 通过 |
| release 端到端 · 隐私同意/政策/About/开发者（`tools/qa/compliance.mjs`） | **50 / 50** 通过 |
| release 端到端 · A/B 标线，含首启同意（`tools/qa/markers.mjs`） | **57 / 57** 通过 |
| Android Lint / 构建 | 0 errors、16 warnings（非阻断）；`assembleDebug`、`assembleRelease`、`testDebugUnitTest` 成功 |
| 签名 / 权限 | 沿用正式发布密钥（证书主题 `CN=cmy`，历史密钥标识；非 debug）；应用内开发者陈名洋；仅 1 条 AndroidX 签名级内部权限，无 `INTERNET` 或用户权限 |
| 官网站点测试 | **46 / 46** 通过（ruler-core 19 + site-content 13 + privacy-policy 14） |
| 官网浏览器自动化 | **230 / 230** 通过；隐私政策页 320–1440 px 检查通过 |
| axe-core | **14 个状态 0 violations**（含隐私页桌面/移动） |
| GitHub Pages | run #7 成功，部署提交 `3cf71e8`；主页、隐私页与 APK 1,060,594 B/SHA-256 线上复核通过（主页 56,236 B、隐私页 32,736 B） |
| 华为应用市场 | Android 应用个人开发者路线；账号已注册并实名（陈名洋）；216×216 方形图标、5 张 450×800 截图（含陈名洋 About）、17 字简介、提审清单已备；**应用尚未提交，无审核结论**。App/隐私/官网/软著均已同步实名；**纯血鸿蒙 5+ 不在 APK 覆盖范围** |
| 小米商店 | 图标、5 张 1080×1920 截图、文案、提审清单、软著底稿（陈名洋 / V1.2.1）已备；**小米应用商店仅接受企业开发者，当前按个人陈名洋准备的版本不可提交；未上架，尚无软著证书/备案号** |

**结论：通过（本地自动化与模拟器范围）。** v1.2.1 在正式签名 release 上完成了开发者实名同步（About、隐私政策、官网、软著）、首启隐私同意、拒绝退出、同意持久化、App 内完整政策、A/B 标线回归与官网部署复核；无崩溃、无 ANR。

> 本轮在独立 AVD `zhunchi_qa`（Android 16 / API 36，1080×2400 / 420 dpi）上验证；真实华为/小米手机 + 实物的物理精度与安装体验未覆盖。华为账号已注册并实名陈名洋，剩余**后台填写与提交**需开发者本人完成；小米要求的**企业主体注册、企业认证、以企业名义申请软著/备案与提交**亦需本人办理。当前 App 可走[华为 Android 应用个人路线](../store/huawei/README.md)；小米当前个人版本不能直接提交。详见 [QA_MARKERS.md](QA_MARKERS.md) 与 [README 的已知限制](../README.md#已知限制与后续可做)。

---

## v1.0.0 历史基线（2026-12-29）

- 验证日期：2026-12-29
- 历史交付包：v1.0.0（1,027,826 字节，SHA-256 `0FD3504CD77E71E74405D5BC2D006533F28F5C21C77D27FB3E507B42AE4EA675`；已由后续版本取代并从 `dist/` 移除）
- 后续版本记录：v1.1.0 加入 A/B 标线、v1.1.1 做文案整理（两者均为调试证书签名，已被 v1.2.x 取代）；v1.2.0 使用开发者 cmy，v1.2.1 起开发者实名为陈名洋；当前说明见 [QA_MARKERS.md](QA_MARKERS.md)
- 测试环境：AVD `lh_android`（Android 16 / API 36，x86_64，1080 × 2400，420 dpi，headless），Windows 10 主机
- 被测包：
  - release `com.zhunchi.ruler`（R8 压缩，v1.0.0 包 SHA 见上）
  - debug `com.zhunchi.ruler.debug`（仅用于 `run-as` 验证 SharedPreferences 落盘）
- 原始证据：`tools/qa/artifacts/round1/`、`round2/`、`round3/`、`round4/`（截图、uiautomator XML、logcat、像素测量 JSON）
- QA 工程师完整原始报告（含逐项坐标、截图索引与修复追踪）：[`docs/qa/QA_ROUND4_REPORT.md`](qa/QA_ROUND4_REPORT.md)
- 复现脚本（历史基线）：[`tools/qa/qa.ps1`](../tools/qa/qa.ps1)、[`tools/qa/measure_ticks.py`](../tools/qa/measure_ticks.py)、[`tools/qa/README.md`](../tools/qa/README.md)

> 以下第 1–6 节保留 v1.0.0 的原始验收记录（当时使用调试签名，后由 v1.2.x 正式签名取代）；其中“当前版本”“上架前需更换签名”等表述均指 v1.0.0 当时状态，不代表 v1.2.1。

### v1.0.0 结论

**通过。** 在最终 release 包上完成了从首次启动、实物校准、保存、冷启动持久化、旋转、翻转零点、五种单位切换、About 信息、清除校准到引导卡分支的端到端验证；无崩溃、无 ANR、无阻断问题。52 个单元测试全部通过，Android Lint 0 errors；校准后的刻度间距与理论值在全部检查点上误差均小于 0.5 px（容差 ±2 px）。

> 说明：本轮验证在**模拟器**上进行，屏幕没有真实物理尺寸；验证对象是「校准→像素换算→刻度绘制」的正确性、持久化与交互。真实手机 + 真实银行卡/钢尺的物理精度需在你自己的设备上校准后用已知量具复核，参见 [README 的精度边界](../README.md#精度边界请如实看待)。

## 1. 自动化检查

### 单元测试（52 / 52 通过）

```text
> Task :app:testDebugUnitTest
TEST-com.zhunchi.ruler.core.CalibrationMathTest.xml      tests=12  failures=0  errors=0
TEST-com.zhunchi.ruler.core.RulerEngineBoundaryTest.xml  tests=14  failures=0  errors=0
TEST-com.zhunchi.ruler.core.RulerEngineTest.xml          tests=15  failures=0  errors=0
TEST-com.zhunchi.ruler.core.RulerUnitTest.xml            tests=5   failures=0  errors=0
TEST-com.zhunchi.ruler.data.CalibrationReferenceTest.xml tests=6   failures=0  errors=0
合计：52 tests, 0 failures, 0 errors, 0 skipped
```

核心引擎测试由独立子任务编写，覆盖：五种单位的完整刻度序列与层级；`cm/mm/in/ft/mil` 的标签格式（含 `Locale.US` 小数点）；边界容差与 `nextDown` 排除；2000 mm 长量程的刻度数量、无重复/缺失/越界；校准数学的默认值、非法输入、互逆与钳制；参照物尺寸与适配。

### 构建与静态检查

- `assembleDebug`、`assembleRelease`、`testDebugUnitTest` 均 `BUILD SUCCESSFUL`。
- `lintDebug`：**0 errors, 13 warnings**。warning 为依赖/Gradle 版本提示、自适应图标缺少 monochrome 标签、`allowBackup` 在 Android 12+ 的弃用提示、未使用颜色资源、`SharedPreferences.edit` KTX 建议等非阻断项；未屏蔽或忽略错误。
- Release 经 R8 压缩与资源裁剪；包内无 `debuggable`；`apksigner verify` 通过（APK Signature Scheme v2）。
- 依赖缓存之外的首次依赖解析联网完成；之后 wrapper 构建在离线缓存下可重复运行。

## 2. 模拟器端到端结果

### 启动与稳定性

| 项目 | 结果 | 证据 |
|---|---|---|
| 最终包 `pm clear` 后首次冷启动 | `TotalTime 1725 ms` / `WaitTime 1737 ms` | round4 启动记录 |
| 最终包 force-stop 后冷启动（已校准态） | `TotalTime 1727 ms` | round4 启动记录 |
| 最终包多次 `pm clear` 后冷启动 | 1725 / 1941 / 1783 ms（约 1.7–1.9 s） | round4 启动记录 |
| 首版首次安装后冷启动（对照） | `TotalTime 3069 ms`（一次性 dex/资产初始化） | round2 启动记录 |
| 全部测试过程崩溃 / ANR | **0 次**（logcat 过滤 `zhunchi`、`AndroidRuntime`、`FATAL EXCEPTION`、`ANR in` 无命中） | `round*-crash.log` |
| 启动/操作错误日志 | 仅系统模拟器噪声（SystemUI、输入法等）；被测包无异常栈 | `round*-errors.log` |

### 校准数值与交互（Round 2，完整流程）

| 操作 | 期望 | 实测 |
|---|---|---|
| 初始系统估算 | 420 ÷ 25.4 = 16.535 px/mm | **16.535**（未校准） |
| 直尺 5 cm，伸长 1 px 一次 | +1/50 = +0.020 | **16.555** |
| 再伸至 10 次 | 16.535 + 0.200 | **16.735** |
| 缩短 1 px 两次 | 16.735 − 0.040 | **16.695** |
| 把把手向上拖约 200 px | 明显减小；有效拖动约 173 px（含触摸 slop） | **13.218**，条形明显缩短，把手中心 y 1419 → ≈1246 |
| 在别处点击/拖动 | 数值不变 | 仍 **13.218**，截图字节一致 |
| 点「重置」 | 回到系统估算 16.535；最终包保留所选参照 | **16.535**；最终包复验见下节 |
| 选「银行卡短边」 | 徽标 53.98 mm；条长 = 53.98 × 16.535 ≈ 892.6 px | 标线中心距 **892.5 px**，水平居中 x=540 |
| 切回直尺 5 cm，+10 px 后保存 | 16.735 px/mm | **16.735**；调试包 SharedPreferences 实测 `px_per_mm=16.735435`、`reference_mm=50.0`、`reference_label=直尺 5 cm · 50.00 mm` |
| 保存 toast | 「校准已保存 · 16.735 px/mm」 | 实测出现（旧版顶部浮层会挡副标题；最终包改为底部状态行，见下节） |
| About | 显示 `16.735 px/mm · 1 cm = 167.4 px`、参照「直尺 5 cm · 50.00 mm」 | 一致 |

### 状态、旋转、单位与读数

| 场景 | 结果 |
|---|---|
| force-stop 后重开 | 仍「已校准」；单位保持；About 仍 16.735 / 50.00 mm |
| 竖屏 → 横屏 | 自动切换为顶部横向标尺；仍「已校准」，px/mm 不变（屏幕签名与方向无关） |
| 横屏 About | 居中弹窗展示；可滚动；关闭正常 |
| 翻转零点（竖屏、横屏） | 竖屏零点到底部、数字 1→9 向上递增；横屏零点到右侧、数字 13→0 自左向右；按钮描述变「恢复默认零点」，再次点击恢复 |
| cm 单位 | 0–9 cm 可见（16.735 校准态约 9.9 cm 可见范围）；1 mm 小刻度、5 mm 中刻度、1 cm 主刻度 |
| mm 单位 | 0–90（步进 10）标签；刻度密度与 cm 相同 |
| in 单位 | 0–3 英寸（竖屏）、0–5 英寸（横屏）；1/16 小刻度、1/8、1/4、1/2、1 英寸逐级加长；无重叠 |
| ft 单位 | 十进制：0 / 0.1 / 0.2 / 0.3…；0.01 ft 小刻度；About 中明确「十进制英尺」 |
| mil 单位 | 0 / 500 / 1000 … 3500（竖屏）、… 5000（横屏）；10 mil 小格、50 mil 中、100 mil 大、500 mil 标注；密度高但可读 |
| About「当前」标记 | 切换单位后跟随（实测 mm → 「毫米 · 当前」；重启后切 in → 「英寸 · 当前」） |

### 清除校准与引导分支

| 场景 | 结果 |
|---|---|
| About →「清除校准数据」 | sheet 自动关闭；状态回「未校准」；About 恢复未校准说明；引导卡重新出现；单位保留 cm |
| 竖屏「先用估算」 | 引导卡消失，显示「系统估算中 · 点此校准」小提示；提示可进入校准 |
| 横屏引导卡 | 紧凑横条卡片；按钮可进入校准或先估算；小提示进入校准正常 |
| 未保存修改 + 系统 BACK | 返回直尺页；再次进入仍为原 16.535 / 原参照，不保存改动 |
| 校准页顶部 BACK / 系统 BACK | 均返回直尺页；不产生崩溃，不误保存 |

## 3. 像素级刻度校验

方法：使用 [`tools/qa/measure_ticks.py`](../tools/qa/measure_ticks.py) 对截图做颜色/亮度分析。先定位橙色 0 基准线中心，再在只有 1 cm 主刻度线才到达的像素区间内聚类求中心；计算 0→n cm 的距离并与 `n × 10 × pxPerMm` 比较。像素坐标最小分辨率为 0.5 px，理论值按配置值 16.735 计算（实际保存值为 16.735435，1 cm 精确理论值为 167.354 px）。

### 校准态（最终包实测：保存值 16.735435 px/mm；Round 4 截图）

配置值取实际落盘的 16.735435 px/mm（1 cm 理论值 167.354 px；JSON 中显示为 16.735435、按该值计算期望）。

| 图片 | 方向 | 量程检查 | 实测 | 理论 | 误差 | 结果 |
|---|---|---|---|---:|---:|---|
| `40-14-final-state-calibrated-portrait-cm.png` | 竖屏 | 0→5 cm | 837.00 px | 836.77 px | **+0.23 px** | PASS |
| 同上 | 竖屏 | 1→5 cm | 669.50 px | 669.42 px | +0.08 px | PASS |
| 同上 | 竖屏 | 5→9 cm | 669.00 px | 669.42 px | −0.42 px | PASS |
| 同上 | 竖屏 | 0→9 cm | 1506.00 px | 1506.19 px | −0.19 px | PASS |
| `40-11-final-calibrated-landscape.png` | 横屏 | 0→5 cm | 837.00 px | 836.77 px | +0.23 px | PASS |
| 同上 | 横屏 | 5→10 cm | 836.50 px | 836.77 px | −0.27 px | PASS |
| 同上 | 横屏 | 0→10 cm | 1673.50 px | 1673.54 px | **−0.04 px** | PASS |
| 同上 | 横屏 | 10→13 cm | 502.00 px | 502.06 px | −0.06 px | PASS |

- 竖屏首刻度→末刻度平均间距 167.3125 px → 隐含 **16.73125 px/mm**（与保存值 16.735435 相差 **0.025%**，小于单像素取整误差）。
- 横屏首刻度→末刻度平均间距 167.3333 px → 隐含 **16.73333 px/mm**（相差 **0.013%**）。
- 全部距离检查在 ±0.42 px 内通过（容差 ±2 px）。竖屏 16.735 校准态下 10 cm 刻度位于可视区之外（可见范围约 9.9 cm），故 10 cm 校验采用横屏。
- 对应测量文件：`tools/qa/artifacts/round4/measure-final-portrait.json`、`measure-final-landscape.json`。

### 未校准态 16.535 px/mm（Round 4 截图，补充）

| 图片 | 方向 | 检查 | 实测 | 理论 | 误差 |
|---|---|---|---:|---:|---:|
| `40-01-fresh-first-run.png` | 竖屏 | 0→10 cm | 1653.50 px | 1653.50 px | **0.00 px** |
| 同上 | 竖屏 | 0→5 cm | 827.00 px | 826.75 px | +0.25 px |
| 同上 | 竖屏 | 5→10 cm | 826.50 px | 826.75 px | −0.25 px |

> 这些结果证明「校准得到的数值 → 实际绘制的刻度像素位置」严格一致；真实物理尺寸的准确度最终取决于你用实物完成的校准。

## 4. 发现与修复记录

### Round 1（初版 UI）→ 已修复

| 级别 | 问题 | 处理 |
|---|---|---|
| P3 | 竖屏校准页第 4 个参照 chip 贴右缘被裁切（可横滑看到） | 改为只展示当前放得下的参照，并给出「横屏可用更长参照」提示；不再有裁切 |
| P3 | 指令末尾「（85.60 mm）」单独换行 | 尺寸改为标题右侧的紧凑徽标，说明保持单行 |
| P3 | 底部面板与系统手势区之间出现底色断层 | Dock 背景延伸至导航栏下方，底部内容通过 navigationBarsPadding 避让 |
| P3 | 引导卡文案孤字换行（「秒」单独成行） | 重写为两行均衡文案 |
| P3 | 引导卡/横屏副文与按钮文案不一致 | 竖屏、横屏统一为「系统报告的 DPI 只是估算」+「开始校准 / 先用估算」 |

### Round 2（完整流程）→ 最终包修复

| 级别 | 问题 | 处理 |
|---|---|---|
| P3 | 保存成功提示（顶部浮层）会短暂盖住副标题与状态胶囊 | 改为底部状态行内联显示「校准已保存 · 16.735 px/mm」约 2.6 秒，不遮挡顶栏与标尺 |
| P3 | 「重置」会把参照物从直尺 5 cm 恢复为默认银行卡长边 | 重置只恢复系统估算值，保留当前选中的参照物 |
| P3 | 横屏引导卡按钮为「稍后」，与竖屏「先用估算」不一致 | 统一为「先用估算」与同一副文 |
| P3 | 从小提示进入校准再 BACK，会重新出现完整引导卡 | 从小提示进入校准时视为已选择「先用估算」，返回后保持小提示 |
| P3 | 校准阶段无障碍描述「参照直尺 5 cm50.00 mm」缺分隔符 | 改为「参照：直尺 5 cm，50.00 mm」 |
| 观察 | 16.735 校准态竖屏看不到 10 cm 标签 | 非缺陷：可视范围约 9.9 cm，超出范围不绘制刻度与标签；横屏可读到 13 cm。符合设计，避免标签被截断 |
| 观察 | 横屏引导卡会覆盖部分工作区/水印 | 首次引导可一键关闭；为保证文案空间采用全宽横条，属有意取舍 |
| 观察 | 模拟器首次冷启动约 3 s | 软件渲染 + 首次 dex/资源准备；同一包 force-stop 后冷启动 1.7 s，属模拟器性能特征 |

### 最终包 Round 3 复验

<!-- QA_ROUND3_START -->
**Round 3（中间构建 SHA `062209…`）**：验证了保存内联提示、重置保留参照、横屏引导卡统一文案与无障碍描述。保存后底部状态行显示「校准已保存 · 16.735 px/mm」，顶栏/标尺完全可见，约 2.6 s 后恢复「已按实物校准」；「重置」后保持直尺 5 cm 参照、读数回到 16.535；横屏引导卡显示「系统报告的 DPI 只是估算 / 先用估算」；无障碍描述为「校准标线，参照：直尺 5 cm，50.00 mm…」。

**Round 3 发现并修复**：从「系统估算中 · 点此校准」小提示进入校准再按 BACK，仍会回到完整引导卡（原修复无效）。根因是 `setupDismissed` 保存在 `RulerScreen` 内部，切到校准页时直尺页组合被移除，返回后重建为默认 `false`。已把该状态提升到 `RulerApp` 的 `rememberSaveable`，随页面往返保留。

**Round 4（最终交付包 SHA `0FD3504C…4EA675`）**：

- 安装后的 APK 实测 SHA-256 与交付包一致（`0FD3504C…4EA675`）。
- 「先用估算」→ 小提示 → 小提示进校准 → 系统 BACK → **仍保持小提示**；连续两次进入/返回、旋转横屏再回竖屏均保持小提示（`40-03a/03c/03e/03g/05b` XML 均为小提示状态，不再出现完整引导卡）。
- 从完整引导卡点「开始校准」→ BACK，仍回到完整引导卡（符合设计：从引导卡主动开始校准时不视为已选择「先用估算」）。
- 保存后内联「校准已保存 · 16.735 px/mm」、约 2.6 s 后恢复；force-stop 重新启动仍为已校准、About 仍为 16.735 / 50.00 mm；旋转、清除校准等快速回归通过；logcat 无崩溃/无 ANR。
- 最终模拟器状态：release、已校准（16.735435 px/mm，参照 直尺 5 cm · 50.00 mm）、竖屏、cm，停在直尺页。
<!-- QA_ROUND3_END -->

## 5. 已知限制与未覆盖项

- **没有在真实手机上做实物标定**：模拟器无物理尺寸，无法验证真实银行卡/钢尺对齐误差。请在自己的手机上校准后用已知量具复核。
- 未覆盖多品牌真机、折叠屏内外屏切换、外接显示器、分屏/小窗、超大字体/极小屏幕、触控笔等场景；相关逻辑按屏幕签名与安全区设计，但未经真机矩阵验证。
- 16.735 px/mm 竖屏时 10 cm 超出可视范围；不同校准值和屏幕尺寸的可读量程不同。
- 未实现双轴独立校准（假设方形像素）、1/32 与 1/64 英寸、英尺-英寸分数记法、角度/水平仪。
- v1.0.0 的 release 包使用本机调试证书签名，仅适合侧载体验；该历史签名已由 v1.2.x 的个人正式发布密钥取代（v1.2.1 起开发者为实名陈名洋，见 README）。
- 极端字体缩放下底部控件可能拥挤，标尺数字可能因防重叠而减少标注，但刻度位置不变。
- 已校准后重新进入校准页时，参照物默认回到当前屏幕放得下的首选（通常为银行卡长边），已保存的 px/mm 仍会代入；About 中「参照」反映最近一次保存，若重新保存则更新为本次参照。
- 未校准状态下「先用估算」的关闭状态在旋转与页面往返中保持，但冷启动后会重新显示完整引导卡；这是有意的提醒。

## 6. 最终状态与证据索引

<!-- QA_FINAL_STATE_START -->
最终 state 截图：`tools/qa/artifacts/round4/40-25-FINAL-state.png`（竖屏、cm、已校准、提示「边缘对齐 0 线，读取另一端」）；`40-23-save-inline-final.*` 为最后一次保存；`40-06-save-inline-immediate.png` 为内联保存反馈；`40-01-fresh-first-run.*` 为全新首启；`40-03*` 为小提示往返；`40-04*` 为横屏引导卡；`40-20*` 为重置保留 5 cm 参照；`40-24-about-final.xml` 为最终 About；`measure-final-*.json` 为像素测量。

最终包复验证据目录：`tools/qa/artifacts/round4/`（含 `installed-release-base.apk`、保存内联提示、引导卡/小提示分支、About、最终状态截图与 XML、`measure-final-*.json`、logcat）。

> 验收结束后已用 `qa.ps1 stop` 优雅关闭 headless 模拟器，以释放主机资源；AVD 与已安装的 App 保留，可用 `qa.ps1 start -Wait` 重新启动。上述最终状态为关闭前锁定状态。
<!-- QA_FINAL_STATE_END -->

精选截图位于 [`docs/screenshots/`](screenshots/)；QA 原始产物位于 `tools/qa/artifacts/`（未纳入 Git，保留在本地工作区）。
