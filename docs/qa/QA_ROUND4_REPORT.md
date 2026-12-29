# 准尺 Android 直尺 — QA 最终报告（Round 2–4）

- 报告日期：2026-12-29（Asia/Shanghai）
- 设备：`emulator-5554`（AVD `lh_android`，Android 16 / API 36 / x86_64，1080x2400 @ 420dpi，headless）
- 被测对象（最终）：`app/build/outputs/apk/release/app-release.apk` / `dist/zhunchi-1.0.0.apk`
- 结论：**最终包通过验收**。Round 4 的 4 项修复（内联保存反馈、重置保留参照、横屏引导卡文案、小提示返回保持）全部验证通过；快速回归（校准保存→force-stop 重启→About→旋转→单位→清除校准→引导卡）通过；像素级刻度校验全 PASS；无崩溃、无 ANR、无阻断问题。遗留仅 P3 级 UX/观察项（见 §9）。

> 本报告为总报告，`round2/REPORT.md` 与 `round3/REPORT.md` 为同一份副本。Round 2/3 的长测结果为最终包之前的构建；日志中涉及的构建标注如下：
> - Round 2：release build mtime **22:16:16**（首版，1,027,826 B；SHA 未作为交付物）
> - Round 3：release build mtime **22:28:59**，SHA-256 **062209439A284ACBC05089755968B19B7C238C4477185C97B4CA9EA932D50A9D**（修复 1/2/3/6，但小提示 bug 仍在）
> - Round 4（最终）：release build mtime **22:35:12**，SHA-256 **0FD3504CD77E71E74405D5BC2D006533F28F5C21C77D27FB3E507B42AE4EA675**（追加小提示状态提升修复）

---

## 1. 最终交付包验证（Round 4）

| 项目 | 结果 |
|---|---|
| APK | `app\build\outputs\apk\release\app-release.apk`，1,027,826 B，mtime 2026-12-29 22:35:12 |
| dist 副本 | `dist\zhunchi-1.0.0.apk`，1,027,826 B，mtime 22:35:12，**与构建产物 SHA 完全相同** |
| 文件 SHA-256 | **`0FD3504CD77E71E74405D5BC2D006533F28F5C21C77D27FB3E507B42AE4EA675`**（app-release.apk 与 dist 副本一致，均与 Lead 提供一致） |
| 安装 | `adb install -r -t app-release.apk` → `Performing Streamed Install` / `Success` |
| **设备内安装包 SHA** | `pm path com.zhunchi.ruler` → 拉取 `base.apk` 到 `installed-release-base.apk`，计算 SHA-256 = **`0FD3504CD77E71E74405D5BC2D006533F28F5C21C77D27FB3E507B42AE4EA675`**（与文件一致） |
| 包信息 | `com.zhunchi.ruler`，versionName **1.0.0**，versionCode 1，minSdk 26，targetSdk 36；组件 `com.zhunchi.ruler/.MainActivity`；lastUpdateTime 22:35:34（firstInstallTime 22:17:21，`-r` 保留数据后 `pm clear`） |
| 其他包 | debug `com.zhunchi.ruler.debug` 仍安装（未卸载）；release/debug 互不干扰 |

**冷启动耗时**（`am start -W`，均先 force-stop 或 pm clear）：

| 场景 | LaunchState | TotalTime / WaitTime |
|---|---|---|
| 最终包 0FD3504C，pm clear 后首次冷启动 | COLD | **1725 ms / 1737 ms** |
| 最终包，再次 pm clear 后冷启动 | COLD | 1941 ms |
| 最终包，force-stop 后重启（已校准态） | COLD | **1727 ms / 1735 ms** |
| 最终包，再次 pm clear 后冷启动（未 dismiss 分支测试） | COLD | 1783 ms |
| 上一版 062209（对照） | COLD | 1704 ms（首次）/ 1637 ms（force-stop 后） |
| Round 2 首版（首次安装后，对照） | COLD | 3069 ms（首次安装后 dex 初始化）；force-stop 后 1685 ms |
| 更新后 debug（22:28:31 构建） | COLD | 5382 ms |

> 观察：release 冷启动约 **1.6–1.9 s**（首版首次安装后 3.1 s 属一次性初始化）；warm 唤起/`am start` 已在前台时 TotalTime 0。无启动黑屏/白屏异常。

## 2. 修复项追踪（Round 2 发现 → 最终包验证）

| # | 问题（发现轮次） | 修复 | 最终验证（Round 4，0FD3504C，除注明外） | 状态 |
|---|---|---|---|---|
| 1 | 保存反馈顶部 toast 遮挡副标题（R2 P3） | 改为底部状态行内联「校准已保存 · 16.735 px/mm」约 2.6s | 即时截图 `40-06-save-inline-immediate.png`：底部状态行「● 校准已保存 · 16.735 px/mm」，顶栏/胶囊/直尺完全可见；3s 后恢复「● 已按实物校准」。逐帧计时（`timing/`，每次 screencap≈1.1s）：采样约 0.1s/1.2s/2.2s 仍为内联橙点提示，约 3.3s 已恢复绿点；与设计 2.6s 一致（持续窗口约 2.2–3.3s，采样分辨率 ±0.6s）。Round 3（062209）亦通过 | **PASS** |
| 2 | 「重置」会把参照恢复默认（R2 P3） | 重置只回 16.535，保留当前参照 | Round 3（062209）：5cm +10→16.735，重置→16.535，徽标仍 50.00 mm、标题「用直尺 5 cm 校准」、把手 y≈1411（标线 y=584，条长 827px=50mm×16.535）。**最终包**：重进校准→选 5cm（16.735）→重置→16.535、仍 50.00 mm/「用直尺 5 cm 校准」（`40-20-reset-keeps-5cm-final.*`） | **PASS** |
| 3 | 横屏引导卡副文/按钮与竖屏不一致（R2 P3） | 横屏统一「系统报告的 DPI 只是估算」+「先用估算」 | `40-04-guide-card-landscape.png/.xml`：文本含「系统报告的 DPI 只是估算」「开始校准」「先用估算」，**不含「稍后」**；两按钮完整无裁切、无溢出 | **PASS** |
| 4 | 小提示→校准→系统 BACK 后回到完整引导卡（R3 发现，确认 bug） | `setupDismissed` 从 RulerScreen rememberSaveable 提升到 RulerApp | 全新首启：先用估算→小提示；点小提示进校准→系统 BACK→**仍为小提示**（`40-03c-hint-after-back.*`）；再次进校准→BACK→**仍小提示**（`40-03e`）；横屏→小提示（`40-03f`）；回竖屏→小提示（`40-03g`）。对照：完整引导卡→开始校准→BACK→**仍完整引导卡**（`40-02b`）；从横屏引导卡点先用估算→横屏小提示→回竖屏小提示（`40-05*`）。清除校准：从未 dismiss 时→完整引导卡重现（`40-22-clear-never-dismissed.*`）；已 dismiss 时→保持小提示（`40-07a`） | **PASS** |
| 5 | 校准页 a11y 描述「参照直尺 5 cm50.00 mm」缺分隔符（R2 P3） | 改为「参照：直尺 5 cm，50.00 mm」 | `30-02-calibration-5cm-portrait.xml`（062209）与 `40-06b-calibration-5cm.xml`、`40-07d-5cm.xml`、`40-20-reset-keeps-5cm-final.xml`（最终包）均含 `参照：直尺 5 cm，50.00 mm`；默认参照 desc 为 `参照：银行卡长边，85.60 mm`；旧格式 `参照直尺 5 cm50.00 mm` 不存在 | **PASS** |
| 6 | 校准页竖屏第 4 个 chip 贴边被裁 / 标题与徽标不统一 / 指令孤行（R1→R2） | 只显示放得下的参照 + 提示；标题+徽标同行 | 最终包 `30-02`：竖屏 3 个 chip（银行卡长边/短边/直尺 5 cm）+「横屏可用更长参照」；标题「用直尺 5 cm 校准」与徽标「50.00 mm」同行；说明单行；无溢出/裁切 | **PASS** |

## 3. Round 4 逐项结果

### 3.1 首启 & 首屏
- `pm clear` 后冷启动：COLD **1725 ms**；`40-01-fresh-first-run.png/.xml`：57 nodes，副标题「屏幕直尺 · 无广告」、引导卡两行正文「拿一张银行卡或一把直尺，对齐标线。/ 约 20 秒，让每一格都准确。」、按钮「开始校准」「先用估算」、底部面板延伸至手势区无断层。顶栏/胶囊无遮挡。

### 3.2 小提示状态（本轮核心）
- 步骤与结果：
  1. 全新首启 → 完整引导卡；点「开始校准」→ 校准页 → 系统 BACK → **完整引导卡**（符合预期；`40-02a/40-02b`）。
  2. 点「先用估算」→ 小提示「系统估算中 · 点此校准」（`40-03a`，50 nodes，无引导卡）。
  3. 点小提示 (858,1948) → 校准页（`40-03b`，36 nodes）；系统 BACK → **小提示**（`40-03c-hint-after-back.png/.xml`，无引导卡）。
  4. 再点小提示 → 校准页（`40-03d`）→ 系统 BACK → **小提示**（`40-03e`）。
  5. 旋转横屏 → 仍小提示（`40-03f-hint-landscape.png/.xml`）；旋转回竖屏 → 仍小提示（`40-03g`）。
  6. 小提示下点进校准→BACK 不改初始值（16.535 / 85.60 mm / 银行卡长边），未保存改动仍丢弃（Round 3 已验证；Round 4 `40-06a` 同样 16.535/85.60 mm）。
- 清除校准状态机：`40-22`（从未 dismiss→清除后完整引导卡重现，未校准、cm 保留）；`40-07a`（已 dismiss→清除后保持小提示）。**两者均符合新逻辑**。

### 3.3 快速回归（最终包）
| 项 | 结果 | 证据 |
|---|---|---|
| 小提示→校准→选 5 cm→+10 | 16.535 → **16.735 px/mm**，徽标 50.00 mm，标题「用直尺 5 cm 校准」 | `40-06a/06b/06c/07c/07d/07e` |
| 保存内联反馈 | 「校准已保存 · 16.735 px/mm」底部状态行（橙点），顶栏不被遮挡；约 3s 后恢复「已按实物校准」 | `40-06-save-inline-immediate.png`、`timing/`、`40-07-after-save-restored.*` |
| force-stop → 重启 | `pidof` 为空；COLD 1727 ms；仍「已校准」、单位保持 cm（Round 3 另在 in 上验证保留；Round 2 亦验证 in） | `40-12-relaunch-calibrated.*`；Round 2/3 同项 |
| 旧小提示状态不影响已校准显示 | 从小提示进校准保存后，胶囊「已校准」、引导卡/小提示均消失、显示「边缘对齐 0 线，读取另一端」；重启后一致 | `40-06/40-07/40-12` |
| About | 「当前使用实物校准」「16.735 px/mm · 1 cm = 167.4 px」「参照：直尺 5 cm · 50.00 mm」「厘米 · 当前」「版本 1.0.0」 | `40-13-about-calibrated.png/.xml`、`40-24-about-final.xml` |
| 旋转 | 横屏仍「已校准」、`厘米直尺，零点在左侧，已校准`、2400x1080 | `40-11-final-calibrated-landscape.png/.xml` |
| 单位 mil/in（最终包快检） | mil「密尔 · 最小分度 10 mil」、in「英寸 · 最小分度 1/16 in」，均「已按实物校准」；Round 2/3 已验证 5 单位与横屏无重叠 | `30-13-unit-mil-portrait.*`、`30-13b-unit-in-portrait.*`；`round2/09-*`、`10-*` |
| 清除校准 | About 滚到底→「清除校准数据」→ sheet 关闭、状态回「未校准」、About 变「当前使用系统估算，尚未校准」、单位保持 cm | `30-15-after-clear.*`、`30-15b-about-uncalibrated.*`、`40-22*` |
| 取消重校准（不保存） | 已校准 16.735 状态重进校准→选 5cm→重置(16.535)→系统 BACK：仍「已校准」，About 仍 16.735/50.00 mm | `40-15`～`40-18` |
| 稳定日志 | crash buffer **0 行**；E+ 日志 460 行全为系统噪声；无 `AndroidRuntime`/`FATAL EXCEPTION`/`ANR in` | `round4-crash.log`、`round4-errors.log` |

**日志中仅有的 app 相关 E 行（均为系统行为，不是 App 缺陷）**：
- `E m.zhunchi.ruler: Not starting debugger since process cannot load the jdwp agent.` — release 每次进程启动时系统打印的常规信息；
- `E InputDispatcher: channel '...com.zhunchi.ruler/...MainActivity' ~ Channel is unrecoverably broken and will be disposed!` — 均紧跟在我们的 `am force-stop` 之后（22:36:43、22:40:15、22:42:38），系统回收被强杀窗口的提示，非崩溃。

## 4. 校准交互与数值（Round 2，首版构建 22:16:16；最终包复验关键项见上）

| 操作 | 读数 / 结果 |
|---|---|
| 初始（直尺 5 cm 参照，50.00 mm） | 16.535 px/mm（系统估算） |
| 伸长 1 次 | 16.555 (+0.020) |
| 伸长共 10 次 | **16.735** (+0.200，理论 16.535+10/50=16.735) |
| 缩短 2 次 | 16.695 (−0.040，方向正确) |
| 把手中心 (540,1419) 上拖 200px（900ms） | **13.218 px/mm**；把手中心 y≈1246（有效位移 ≈173px，含触摸 slop），条形由 835px 缩至约 662px；标线 y=584 不变 |
| 别处点击 (250,900) / 拖动 (780,1000→780,850) | 仍 13.218 px/mm；前后截图字节完全一致 → 拖动只作用于把手附近 |
| 重置 | 16.535；Round 2 旧构建会把参照复位为银行卡长边，**已在 062209/0FD3504C 修复为保留参照** |
| 切「银行卡短边」 | 徽标 53.98 mm、标题「用银行卡短边校准」、条长：把手中心 y≈1476.5 − 标线 y=584 = **892.5px**（理论 53.98×16.535=892.6），水平居中 x=540 ✓；切回 5 cm 正常 |
| 保存（5 cm，16.735） | 内联反馈「校准已保存 · 16.735 px/mm」；返回直尺页：胶囊「已校准」、引导卡消失、右下小提示「边缘对齐 0 线，读取另一端」、底部「已按实物校准 / 重新校准」 |

> 未保存改动的丢弃：按系统 BACK 返回后重进校准，仍为 16.535 / 85.60 mm / 银行卡长边（R2/R3/R4 均验证）。
> 竖屏拖动/微调/短边切换在 Round 2 首版构建上验证；最终包在本轮复验了选 5cm/+10/重置/保存/持久化/About，渲染与校准计算代码未被本轮改动（仅 setupDismissed 状态位置变化）。

## 5. 单位切换、翻转零点（Round 2/3，旧构建）

- 已校准状态下 cm→mm→in→ft→mil 全部生效；底部说明：cm「厘米 · 最小分度 1 mm」、mm「毫米 · 最小分度 1 mm」、in「英寸 · 最小分度 1/16 in」、ft「英尺 · 十进制，最小分度 0.01 ft」、mil「密尔 · 最小分度 10 mil」；直尺区 content-desc、水印、选中态同步；About「· 当前」标记跟随（厘米→毫米→英寸均验证）。
- 竖屏 mil 的 0/500/1000/1500…3500、in 的 0–3 与 1/16 刻度、ft 0/0.1/0.2/0.3、mm 10..90 均无重叠/截断；横屏 mil 0–5000（500/1000 等清晰）、in 0–5 无重叠。
- 翻转零点：竖屏「零点在底部」+ 数字 1→9 向上递增、橙色 0 线在底部；横屏「零点在右侧」+ 数字 13→0 自左向右；按钮 desc 由「翻转零点」变「恢复默认零点」，再点恢复「零点在顶部/左侧」。证据：`round2/08*`、`round2/09*`、`round2/10*`。

## 6. 像素级刻度校验（脚本 `tools/qa/measure_ticks.py`）

**方法**：对截图做 RGB 阈值分割——橙色像素定位 0 线（竖屏顶部/横屏左侧）；暗像素（luminance<120）在「只有主刻度才延伸到的窗口」内按行/列计数并聚类（竖屏 x∈[86,108]、横屏 y∈[282,302]，避开了更短的半厘米/毫米刻度与数字标签），聚类均值即主刻度中心；主刻度中心与 0 线中心的距离对比理论 `n×10×px_per_mm`。竖屏搜索截至 y<2005（避开底部面板的无关深色图形），并剔除间距 >1.8cm 的离群点。容差 ±2px。脚本可复用、带 `--json` 输出与 PASS/FAIL 退出码。

**最终包（0FD3504C）实测**（存储值 `px_per_mm=16.735435`，UI 显示 16.735；理论 5cm=836.77px、10cm=1673.54px）：

| 截图 | 检查 | 实测 | 理论 | 误差 | 结果 |
|---|---|---|---|---|---|
| `40-19/40-14/40-10` 竖屏已校准 16.735（1080x2400） | 0→5 cm | **837.00 px** | 836.77 | +0.23 | **PASS** |
| 同上 | 1→5 cm | 669.50 | 669.42 | +0.08 | PASS |
| 同上 | 5→9 cm | 669.00 | 669.42 | −0.42 | PASS |
| 同上 | 0→9 cm | 1506.00 | 1506.19 | −0.19 | PASS |
| 同上 | 平均每 cm 间距 | 167.3125 px → 反推 **16.73125 px/mm**（−0.025%） | — | — | — |
| `40-11` 横屏已校准 16.735（2400x1080） | 0→5 cm | **837.00 px** | 836.77 | +0.23 | **PASS** |
| 同上 | 5→10 cm | **836.50 px** | 836.77 | −0.27 | **PASS** |
| 同上 | 0→10 cm | **1673.50 px** | 1673.54 | −0.04 | **PASS** |
| 同上 | 10→13 cm | 502.00 | 502.06 | −0.06 | PASS |
| 同上 | 平均每 cm 间距 | 167.3333 px → 反推 **16.73333 px/mm**（−0.013%） | — | — | — |
| `40-01` 竖屏未校准 16.535（对照） | 0→5 / 5→10 / 0→10 cm | 827.00 / 826.50 / 1653.50 | 826.75 / 826.75 / 1653.50 | +0.25 / −0.25 / 0.00 | **PASS** |
| 同上 | 平均每 cm 间距 | 165.3333 px → 反推 16.53333 px/mm | — | — | — |

- **全部 PASS**，最大绝对误差 0.42px（容差 ±2px）；竖屏/横屏/未校准三种状态一致，等距性良好。Round 2 首版（16.735）及 Round 3 同样得到 837.00 / 836.50 / 1673.50，结果稳定。
- 说明：**竖屏 16.735 校准态下 10 cm 主刻度/标签被底部面板遮挡**（仅检出 1–9 cm；可读标签到 9 cm），因此 5→10、0→10 用横屏已校准截图（0–13 cm 全可见）验证；未校准竖屏 16.535 时 0–10 cm 均可读并已验证。详见 §9-①。
- 命令示例：
  `python tools/qa/measure_ticks.py --image tools/qa/artifacts/round4/40-19-FINAL-calibrated-portrait-cm.png --orientation portrait --px-per-mm 16.735435 --json tools/qa/artifacts/round4/measure-final-portrait.json`
- 结果 JSON：`measure-final-portrait.json`、`measure-final-landscape.json`、`measure-final-uncalibrated.json`（Round 2：`round2/measure-*.json`）。

## 7. debug SharedPreferences 落盘验证（可选补充）

- 安装 debug `com.zhunchi.ruler.debug`（22:12:40 构建校准、随后升级到 22:28:31 构建验证持久化；**最新 22:34:48 debug 未单独安装复测**）。仅 debug 可 `run-as`；release 未开 debuggable，按 Lead 要求通过 UI/About/截图验证。
- 在 debug 上执行与 release 相同操作（开始校准→直尺 5 cm→+10→保存），`run-as com.zhunchi.ruler.debug cat shared_prefs/zhunchi_prefs.xml` 得到（`round2/debug-prefs-calibrated.xml`）：

```xml
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="unit">cm</string>
    <long name="saved_at" value="1798554576443" />
    <float name="px_per_mm" value="16.735435" />
    <string name="display_signature">1080x2400@420/420x420</string>
    <float name="reference_mm" value="50.0" />
    <string name="reference_label">直尺 5 cm · 50.00 mm</string>
</map>
```

- 切到 mil 后再次读取（`round2/debug-prefs-unit-mil.xml`）：`unit` 由 `cm` → **`mil`**，其余键不变。升级到更新 debug 构建后重启仍「已校准」+ mil，prefs 不变（`round3/debug-prefs-latest.xml`）。
- 解读：`px_per_mm=16.735435`（16.535 + 10/50 = 16.735 的浮点存储值；UI 四舍五入显示 16.735）；`reference_mm=50.0`、`reference_label="直尺 5 cm · 50.00 mm"` 与 About 一致；`display_signature="1080x2400@420/420x420"` 与当前屏幕一致；`saved_at` 为保存时间戳（ms）。旋转/翻转不改变该签名，校准在横竖屏间保持（与 release 行为一致）；清除校准后 prefs 不再含校准项（release 上由 About 未校准文案与状态回退验证）。
- 这也解释了像素理论值：按存储值 16.735435 计，5cm=836.77px、10cm=1673.54px，与 Lead 给出的数值一致。release 的 About 显示 16.735 是同一存储值的展示舍入。

## 8. 最终状态（交付时）

- release（`com.zhunchi.ruler`，SHA 0FD3504C…）在**前台**，处于**已校准**状态、**竖屏**（`rotation=0`）、单位 **cm**、零点在顶部；About 值 **16.735 px/mm / 直尺 5 cm · 50.00 mm**（`40-25-FINAL-state.png/.xml`、`40-24-about-final.xml`）。
- 系统旋转设置已恢复 AVD 默认：`user_rotation=0`、`accelerometer_rotation=1`、`wm fixed-to-user-rotation=default`；屏幕 Awake；无弹窗/无锁屏。
- 模拟器继续运行：emulator PID 27716 / qemu PID 33384，serial `emulator-5554`。
- 包：release（最终）+ debug（已校准 16.735、单位 mil，可选测试用）并存，均未卸载；未修改 app 源码、Gradle、Manifest。
- 最终截图：`round4/40-25-FINAL-state.png`（= `40-23-FINAL-calibrated-portrait-cm.png`，314,263 B）；首屏 `40-01-fresh-first-run.png`；内联保存 `40-06-save-inline-immediate.png`；小提示保持 `40-03c-hint-after-back.png`；横屏引导卡 `40-04-guide-card-landscape.png`；横屏已校准 `40-11-final-calibrated-landscape.png`；About `40-13-about-calibrated.png`。

## 9. 遗留问题 / 观察项（均 P3，非阻断）

1. **【P3 UX】竖屏已校准 16.735 时 10 cm 刻度/标签不可见**：校准后 1 cm=167.35px，10 cm 标记落在 y≈1990，被底部面板/提示区域遮挡；竖屏可读标签到 9 cm（1–9 cm 主刻度清晰、像素校验精准）。16.535 未校准时 0–10 cm 可见；横屏可读 0–13 cm。属屏幕空间限制，可考虑在竖屏把底部面板/提示进一步压缩或提供轻微避让；不列为缺陷。
2. **【P3 UX/一致性】已校准后点胶囊「重新校准」进入校准页时，参照选择器回到默认「银行卡长边」（85.60 mm），而 px/mm 仍为 16.735**；About 仍写「参照：直尺 5 cm」。用户若沿用上次参照需手动重选 5 cm（选回后 px/mm 保持 16.735，重置/保存行为正确）。建议记住上次参照或进入时选中已保存参照（`40-15-recalibration-entry.xml`）。
3. **【P3 视觉】首次引导卡仍遮挡部分尺面**：横屏引导卡（y≈420–540）盖住约 8–13 cm 区间刻度；竖屏卡片遮住中下部部分刻度。文案已统一、可读性没问题，可按需考虑更紧凑或半透明（`40-04-guide-card-landscape.png`、`40-01-fresh-first-run.png`）。
4. **【观察】保存内联提示没有原先 toast 的「✓」图标**，为橙色圆点 +「校准已保存 · 16.735 px/mm」；文案清晰、不遮挡，属设计变化。持续时间按帧采样约 2.2–3.3s（设计 2.6s），与说明一致。
5. **【未测边界】引导卡 dismiss 状态仅验证了同进程/配置变化/清除校准/重启（已校准态）等路径**；未单独测试「点过先用估算后 force-stop 重启（仍未校准）」时引导卡是否重现（`rememberSaveable` 可能不跨进程持久化）。不影响已校准交付态。
6. **【未在最终包逐项复测】拖动把手、微调±1px、银行卡短边、翻转零点、全部 5 单位、调试 `run-as` 落盘是在 Round 2/3 构建上验证；最终包 0FD3504C 只改了 setupDismissed 状态位置（外加已复验的内联/重置/文案/a11y 修复），Round 4 在最终包复验了：首启、提示状态机、5cm/+10/重置/保存、内联反馈、force-stop 持久化、About、旋转、mil/in、清除校准、引导卡重现、a11y、像素校验、日志。
7. 过程备注：一次 BACK 意外退出 App 后误点进 Google Messages（已 force-stop，无数据影响）；此后操作前均先 dump 校验。无 App 崩溃/ANR。

## 10. 通过 / 失败汇总

| 类别 | 结果 |
|---|---|
| 最终包 SHA / 安装 / 设备内校验 | **PASS** |
| 首屏 & 新文案 & 底部面板延伸 | **PASS** |
| 校准页布局、chip、标题+徽标、a11y 描述 | **PASS** |
| 微调 +10/−2、拖动、别处无效、重置、短边、保存（R2 构建） | **PASS** |
| 内联保存反馈（不遮挡顶栏） | **PASS** |
| 重置保留参照 | **PASS** |
| 横屏引导卡新文案「系统报告的 DPI 只是估算」+「先用估算」 | **PASS** |
| 小提示 → 校准 → 系统 BACK 保持小提示（连续两次、横竖屏、两条 dismiss 路径） | **PASS** |
| 完整引导卡 → 开始校准 → BACK 回完整引导卡 | **PASS** |
| 清除校准 → 未校准/About 文案/引导卡或小提示按 dismiss 状态显示 | **PASS** |
| 持久化（force-stop→重启仍已校准/单位）、旋转、单位、翻转、About | **PASS** |
| 像素级刻度校验（0→5 / 5→10 / 0→10，±2px） | **PASS**（最大误差 0.42px） |
| 稳定性（crash 0 行、无 FATAL/ANR） | **PASS** |
| 阻断/严重缺陷 | **无** |
| 遗留 | P3 观察项 5 条（§9） |

## 11. 产物索引

- Round 4（最终包）：`tools/qa/artifacts/round4/` — 见 `40-01`…`40-25` 截图/XML、`timing/`（逐帧计时与 classify.py/results.txt）、`installed-release-base.apk`（设备拉取，SHA 与交付一致）、`measure-final-*.json`、`round4-crash.log`、`round4-errors.log`。
- Round 3（062209 构建）：`tools/qa/artifacts/round3/` — `30-01`…`30-18`（首屏/校准/内联/重置/About/清除/提示 bug 复现等）。
- Round 2：`tools/qa/artifacts/round2/` — `01`…`15`（完整校准闭环、拖动、单位、翻转、About、清除）、`measure-*.json`、`debug-prefs-*.xml`、`round2-crash.log`、`round2-errors.log`。
- 工具：`tools/qa/qa.ps1`（纯 ASCII，无 BOM；`launch` 自动解析真实组件并判错）、`tools/qa/measure_ticks.py`、`tools/qa/README.md`。
