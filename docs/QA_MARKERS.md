# 准尺 v1.1.1 · A/B 标线测距验证记录

- 验证日期：2026-12-30（Asia/Shanghai）
- 目标构建：release v1.1.1（`versionCode 3`，1,044,206 字节，SHA-256 `5E6F9F7B…1186A1`）
- 设备：Android 16 / API 36 模拟器（AVD `lh_android`，1080×2400，420 dpi，x86_64）
- 包名：`com.zhunchi.ruler`（release）；`com.zhunchi.ruler.debug`（debug，包名后缀 `.debug`）
- 自动化脚本：[`tools/qa/markers.mjs`](../tools/qa/markers.mjs)（Node 24 + adb + uiautomator dump）
- 原始输出：[`docs/qa/android-markers-release.txt`](qa/android-markers-release.txt)、[`docs/qa/android-markers-debug.txt`](qa/android-markers-debug.txt)
- 新截图：[`markers-portrait.png`](screenshots/markers-portrait.png)、[`markers-landscape.png`](screenshots/markers-landscape.png)、[`android-markers-fanned-tags.png`](screenshots/android-markers-fanned-tags.png)、[`android-markers-flipped.png`](screenshots/android-markers-flipped.png)

> v1.1.1 在 v1.1.0 的 A/B 功能之上只做文案整理：顶栏副标题「屏幕直尺 · 无广告」改为「屏幕直尺」，About 隐私段和官网不再以「无广告」为卖点；A/B 标线交互、测试断言与状态逻辑未变。本记录（含截图与日志）已按 v1.1.1 重新生成。

## 结论

**通过。**

| 检查 | 结果 |
|---|---|
| Android JUnit（含新增 `MarkerMathTest` 16 项） | **68 / 68** 通过 |
| release 端到端（`QA_PACKAGE=com.zhunchi.ruler node tools/qa/markers.mjs`） | **55 / 55** 通过 |
| debug 端到端（`node tools/qa/markers.mjs`） | **55 / 55** 通过 |
| `lintDebug` | 0 errors，15 warnings（非阻断） |
| 旋转 / 校准往返 / 冷启动 | 均通过；无崩溃、无 ANR |

> release 构建仍使用本机 Android 调试证书签名（SHA-256 `7efab8b8…72ef12`），只适合侧载体验；应用商店提审前仍需换成你自己的发布密钥。见 root README 的「配置自己的发布签名」。

## 1. 功能口径

- **A 起点**：原固定橙色 0 线改为可拖动的 A 标线，默认在刻度零点；可在量程内任意移动。刻度本身固定，不随 A 移动。
- **添加 / 删除 B**：底部同一个按钮在「添加 B」与「删除 B」间切换。添加时 B 位于 A 之后 30 mm；若靠近量程末端则放在末端；若剩余空间不足 1 mm，A 会左移到 `max − 30 mm` 位置，保证新标线有可用跨度（与网页版同一规则）。
- **拖动与读数**：A、B 都可拖动，读数随拖动实时更新；当前单位为主读数，非 mm 单位额外显示 `≈ mm`。精度为 cm 两位、mm 一位、in/ft 三位、mil 整数。
- **顺序与重叠**：始终 A ≤ B（按毫米偏移）；把 A 拖过 B 会停在 B 处，读数为 0。两线重叠时 A/B 标签沿水平方向各外移 28 dp，仍可分别抓取；抓取按标签与线的距离综合判定，支持标签点击区域优先。拖动相对手指按下点计算，不会因抓到离线的标签而让线跳到手指下方。
- **可发现性**：未校准时保留原有「先校准，再测量」引导卡；点「添加 B」或第一次抓取标线会自动收起引导卡，腾出完整测量区（顶栏的校准状态胶囊仍可点）。已校准且 B 未添加时，未翻转画面显示「拖动 A 对齐起点，点 ＋ 添加 B」小提示；翻转或移动 A 后该提示自动隐藏，避免遮挡标签。
- **翻转**：标线保存为相对刻度零点的毫米偏移；翻转时刻度与 A/B 一起镜像，读数不变；在翻转状态下的拖动方向也随符号取反。
- **旋转 / 校准**：A/B 状态提升在 `RulerApp`，进出校准页、旋转和切后台均保留；量程缩小导致越界时自动钳制进新量程。校准保存只改变 px/mm 与状态文案，不改变标线毫米位置。校准失效时读数标注「系统估算」。
- **冷启动**：A/B 不写入持久化存储；冷启动回到 A = 0、未添加 B。校准与单位仍持久化。这是有意的：标线是本次测量的临时工具，避免下次打开残留旧测量位置误导。
- **无障碍**：Canvas 语义包含「标记 A 到 B 距离 …」；读屏可通过 1 mm 步长的自定义操作让 A 靠近/远离 B、或让 B 靠近/远离 A；添加/删除按钮和读数文本是独立可聚焦节点。A/B 标签绘制与命中测试共用同一套几何。

## 2. 端到端实测（release）

原始记录：[`docs/qa/android-markers-release.txt`](qa/android-markers-release.txt)。adb 手势注入的落点会有几像素误差，因此拖动断言采用毫米级容差并校验主/副读数一致；脚本会对注入不完整的拖动从当前标线位置补齐剩余距离。

| 步骤 | 实测结果 |
|---|---|
| 初始状态 | 读数为「标线测距 · 系统估算」/「点 ＋ 添加终点 B」；无删除按钮；画布语义说明 A 可拖动、添加 B 后自动读距离 |
| 添加 B | `3.00 cm`、`≈ 30.0 mm`；按钮变为「删除 B」；画布语义带 `距离 3.00 cm` |
| 竖屏拖动 B | `4.78 cm / ≈ 47.8 mm`（目标约 48.1 mm，手势落点差约 0.3 mm）；主/副读数一致 |
| 竖屏拖动 A | `3.79 cm / ≈ 37.9 mm`；B 保持不动，距离随 A 实时减小 |
| A 拖过 B | 被钳制到同一点；`0.00 cm / ≈ 0.0 mm`；标签扇形错开（见截图） |
| 抓取错开的 A 标签 | A 单独上移，读数 `0.29 cm / ≈ 2.9 mm`（目标约 3.0 mm） |
| 删除 B | 回到空态；画布语义不再包含 A→B 距离；A 位置保留 |
| 重新添加 B | A 位置保留，B 在 A 之后 30 mm；`3.00 cm / ≈ 30.0 mm` |
| 单位 | mm `30.0 mm`；in `1.181 in`；mil `1181 mil`；ft `0.098 ft`；cm `3.00 cm`；非 mm 均有 `≈ 30.0 mm` |
| 翻转 | 读数保持 `3.00 cm`；零点语义变「底部」；在翻转态向上拖 B 后为 `3.58 cm / ≈ 35.8 mm`；翻回仍为 `3.58 cm` |
| 旋转 | 横屏后仍为 `3.58 cm`，显示 A→B 行与「删除 B」；横屏拖动后 `4.14 cm / ≈ 41.4 mm`；转回竖屏保持 `4.14 cm` |
| 带标线进入校准 | 选「直尺 5 cm」并 +1 px：`16.535 → 16.555 px/mm`；保存后状态「已校准」、读数标题去掉「系统估算」，跨度仍为 `4.14 cm`，A/B 位置保留 |
| About | 「屏幕直尺 · 版本 1.1.1」；包含 A/B 使用说明与新的「怎么读」步骤；隐私段不再出现「无广告」字样 |
| 冷启动 | 仍「已校准」；计数回到空态，A 可重新拖动；无残留 A→B 距离 |

## 3. 自动化脚本说明

```powershell
# debug 构建（需先安装 app/build/outputs/apk/debug/app-debug.apk）
node tools/qa/markers.mjs

# release 构建（需先安装 dist/zhunchi-1.1.1.apk）
$env:QA_PACKAGE = 'com.zhunchi.ruler'
node tools/qa/markers.mjs
```

- 脚本会 `pm clear` 目标包、切回竖屏、读取校准页的起始 px/mm（不依赖硬编码 xDPI），随后执行：初始状态 → 添加 B → 拖 B → 拖 A → 钳制与错开标签 → 删除/重加 → 五种单位 → 翻转与镜像拖动 → 横竖屏 → 校准往返 → About → 冷启动。
- 结束状态会留下一次已保存的校准（直尺 5 cm，16.555 px/mm）。
- 测试过程发现共享模拟器上的 adb 注入偶发丢帧（200 px 只送达约 130 px）；脚本用「读取当前读数 → 从当前标线位置补齐剩余距离」的方式消除误报。该补偿只影响测试手势，不改变 App 行为。
- 单元测试文件：[`app/src/test/java/com/zhunchi/ruler/core/MarkerMathTest.kt`](../app/src/test/java/com/zhunchi/ruler/core/MarkerMathTest.kt)。

## 4. 已知边界

- 只有 A/B 两个标线，不支持多点连续测距、多段累加或历史记录。
- A/B 位置不参与冷启动持久化；校准与单位仍持久化。
- 精度仍取决于屏幕校准与对位；标线读的是「线到线」的物理距离，不会识别物体边缘。
- 本轮在模拟器上验证；真实手机 + 真实物体上的对位体验需要实机复核。
- release 包为调试证书签名，上架前需换正式密钥（与本功能无关，但仍是提审阻断项）。
