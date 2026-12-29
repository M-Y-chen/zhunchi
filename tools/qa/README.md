# 准尺 QA 工具链（tools/qa）

本目录由 QA 维护，仅用于模拟器环境准备与端到端测试；**不修改 app/、Gradle、Manifest 或任何源码**。
所有截图、UI dump、日志等产物放在 `tools/qa/artifacts/`。

## 1. 当前模拟器状态（2026-12-29 22:46 +08:00，Round 4 最终交付态）

> 测试全部完成并锁定证据后，Lead 已用 `qa.ps1 stop` 优雅关闭 headless 模拟器；下表是 Round 4 验收结束时的状态快照。需要再次验收时执行 `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\qa\qa.ps1 start -Wait` 重新启动即可（AVD 数据与 App 安装保留）。

| 项目 | 值 |
|---|---|
| AVD | `lh_android`（未新建、未 wipe data、未恢复出厂） |
| adb serial | `emulator-5554`（`device`） |
| 启动方式 | headless 后台进程：`emulator -avd lh_android -no-window -no-audio -no-boot-anim -gpu swiftshader_indirect -no-snapshot-save` |
| 进程 | `emulator.exe` PID 27716（父进程）、`qemu-system-x86_64-headless` PID 33384（实际虚拟机） |
| 系统 | Android 16（API 36），x86_64，Google APIs 镜像 |
| 物理分辨率 / 密度 | `1080x2400` / `420` dpi（sw411dp） |
| 当前方向 | 竖屏 `mRotation=0`；`accelerometer_rotation=1`、`user_rotation=0`、`wm fixed-to-user-rotation=default`（已恢复 AVD 默认） |
| 屏幕/锁屏 | `mWakefulness=Awake`，`screen_off_timeout=2147483647`（常亮）；无锁屏，无首次启动向导；桌面为 `com.google.android.apps.nexuslauncher/.NexusLauncherActivity` |
| 已安装 App | **release（最终交付）**：`com.zhunchi.ruler`，versionName 1.0.0，APK 1,027,826 B（mtime 22:35:12，**SHA-256 `0FD3504CD77E71E74405D5BC2D006533F28F5C21C77D27FB3E507B42AE4EA675`**，dist 副本与设备内 base.apk 均一致）；前台、**已校准 16.735 px/mm（参照直尺 5 cm · 50.00 mm）、竖屏、cm**。**debug**：`com.zhunchi.ruler.debug` 仍安装（组件类在 `com.zhunchi.ruler.MainActivity`），已校准 16.735、单位 mil，仅作 run-as 落盘验证用。`round1`–`round4` 测试已完成，最终报告见 §7 与 `artifacts/round4/REPORT.md`（round2/round3 为同一副本） |
| 日志 | `artifacts/emulator.log`（stdout）、`artifacts/emulator.err.log`（stderr，含 netsim 启动信息） |

**启动耗时**（本次冷启动，记录于 `artifacts/boot-completed.json`）：
- 模拟器进程启动：`21:59:46.7`；
- `boot_progress_enable_screen` / ActivityManager `FinishBooting`：`22:00:44.2` → **约 57.5 s**；
- `wm_boot_animation_done`：`22:00:49.3`；adb 首次观察到 `sys.boot_completed=1` 约在 22:00:55（60–70 s 内）。
- 复测参考：从 `start -Wait` 到 `boot_completed=1` 预计 **60–90 s**（首次冷启动可能略久）。

**注意事项（重要）**：
1. **开机后 SystemUI ANR 弹窗**：约 22:01:20 桌面弹出 `System UI isn't responding`（`Close app` / `Wait`），是模拟器开机负载导致的 SystemUI ANR，非被测 App 问题。已点击 `Wait`（坐标 540,1363）关闭，之后桌面恢复正常、未复现；证据见 `artifacts/anr-dialog.png`、`artifacts/anr-dialog_ui.xml`。`install` 前如再遇到，可 `tap -X 540 -Y 1363`（或 `dump` 后按 `Wait` 节点 bounds 点击），不要把该弹窗当成 App 缺陷。
2. **旋转**：API 36 上只 `settings put system user_rotation 1` 不会让桌面/前台应用真正旋转（实测 `mRotation` 仍为 0）。`qa.ps1 rotate` 额外执行 `wm fixed-to-user-rotation enabled` 后才生效（已验证 `mRotation=1`、截图 2400x1080、`rotate 0` 恢复 1080x2400）。旋转会改变屏幕坐标系，`tap/swipe` 坐标按当前方向计算。测完建议 `rotate -Rotation 0`。
3. **uiautomator dump** 开机后首次可能报 `null root node returned by UiTestAutomationBridge`，属瞬时问题；脚本自动重试 4 次。若仍失败，等 1–2 s 再 `dump`。
4. **logcat 噪声**：未装 App 时基线 `errors`（`*:E`）已有 ~3966 行 Google 系统服务错误；这是镜像噪声。**建议每次测试前 `logcat -Clear`**，结束后用 `crashes`（crash buffer）+ `errors`，并按 `zhunchi|AndroidRuntime|FATAL|Ruler` 筛选。
5. 本机**没有 `pwsh`**（`pwsh` 命令不存在；DSH 的 pwsh 工具实际是 Windows PowerShell 5.1），请用 `powershell.exe -NoProfile -ExecutionPolicy Bypass -File ...` 调用脚本。`qa.ps1` 已重写为**纯 ASCII 英文提示、无 BOM**（0 个非 ASCII 字节），任何编辑器/编码下都不会再出现中文乱码解析错误；`README.md` 仍是中文说明。
6. 脚本内部已固定 JDK/SDK 路径并补全 `PATH`，调用时**无需**手动设置 `JAVA_HOME`/`ANDROID_HOME`；默认只操作 `emulator-5554`，不会创建/删除 AVD。
7. **不要 kill 模拟器进程**（PID 27716 / 33384）；需要重启时用 `stop` 再 `start -Wait`，避免直接 `Stop-Process` 导致 AVD 状态异常。
8. 截图用 `Start-Process -RedirectStandardOutput` 二进制安全落盘，避免 PowerShell 重定向破坏 PNG；不要用 `adb exec-out ... > file` 的旧式重定向。
9. 从 `app/build.gradle.kts` / Manifest（只读参考）得知：`applicationId=com.zhunchi.ruler`，**debug 构建包名为 `com.zhunchi.ruler.debug`**，release 为 `com.zhunchi.ruler`；入口 Activity 类为 `com.zhunchi.ruler.MainActivity`（属于 namespace 包，**不是** `com.zhunchi.ruler.debug.MainActivity`）。因此 `launch` 不要传 `-Activity .MainActivity`（旧逻辑拼错组件会 `Error type 3`），直接 `launch -Package com.zhunchi.ruler.debug` 即可——脚本会用 `cmd package resolve-activity --brief -c android.intent.category.LAUNCHER` 解析真实组件（实测解析为 `com.zhunchi.ruler.debug/com.zhunchi.ruler.MainActivity`），并在 `am start` 输出含 `Error`/`does not exist` 时判失败（exit 1），不再误报 `LAUNCHED`。release 包若安装，同理不传 `-Activity`。

## 2. 快速开始

```powershell
Set-Location F:\ruler_app
$qa = '.\tools\qa\qa.ps1'

# 状态总览（serial/系统/分辨率/密度/方向/焦点/唤醒/启动记录）
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa status

# 首次环境（已就绪，一般无需再执行）
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa start -Wait   # 已在线/已有进程时不会重复启动
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa wait -Timeout 240

# 截图 / UI dump（-Out 省略时默认 artifacts\screen.png、artifacts\ui.xml）
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa shot -Out tools\qa\artifacts\boot.png
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa dump -Out tools\qa\artifacts\home_ui.xml
```

成功输出示例：`SHOT_OK path=... bytes=1378806 size=1080x2400`、`UI_DUMP_OK path=... bytes=13186 nodes=32`、`TAP_OK x=540 y=1363`。

## 3. 命令速查

统一形式：`powershell.exe -NoProfile -ExecutionPolicy Bypass -File tools\qa\qa.ps1 <命令> [参数]`（下文简写为 `qa.ps1 <命令>`）。退出码 0=成功，1=脚本报错，2=`status` 未检测到在线设备。

| 命令 | 参数 | 说明 |
|---|---|---|
| `status` | — | 打印 AVD/进程、serial、Android 版本/SDK/ABI、wm size/density、方向、唤醒、当前焦点与 top activity、boot_completed、启动耗时记录 |
| `start` / `start-emulator` | `-Wait`、`-Avd lh_android`、`-Gpu swiftshader_indirect` | 若已有在线设备或模拟器进程则**只报告、不重复启动**；否则 headless 后台启动并写 `emulator-start.txt`/`emulator.log`；`-Wait` 等待 boot_completed=1 |
| `wait` / `wait-boot` | `-Timeout 240` | 等待设备 `device` 且 `sys.boot_completed=1`，记录 `boot-completed.json`；默认最多 240 s |
| `devices` | — | `adb devices` |
| `stop` | — | `adb emu kill` 优雅关闭（一般不要用；Lead 若要保留环境请勿执行） |
| `shot` / `screenshot` | `-Out <png>` | **二进制安全**截图（`adb exec-out screencap -p`），校验 PNG 魔数并输出宽高/字节数；默认 `artifacts/screen.png` |
| `dump` / `uiautomator` | `-Out <xml>` | `uiautomator dump`（自动重试 4 次）+ `adb pull`，校验 `<hierarchy>` 并统计 `<node>` 数；默认 `artifacts/ui.xml` |
| `tap` | `-X <px> -Y <px>` | `input tap`；在当前屏幕方向下用像素坐标 |
| `swipe` | `-X1 -Y1 -X2 -Y2 [-Duration 300]` | `input swipe`，Duration 单位 ms |
| `rotate` | `-Rotation 0|1|2|3` | 0=竖屏，1=横屏 90°（2/3 未实测）。执行 `wm fixed-to-user-rotation enabled` + `settings put system accelerometer_rotation 0` + `settings put system user_rotation N`，1.2 s 后回读并打印 `display_mRotation`。**测完用 `-Rotation 0` 复位** |
| `launch` | `-Package <pkg> [-Activity .MainActivity]` | `am start -W -n`；省略 `-Activity` 时自动 `cmd package resolve-activity -c LAUNCHER` 解析；打印 Status/TotalTime 并输出 `LAUNCHED component=...` |
| `install` | `-Apk <path>` | `adb install -r -t <apk>`；APK 不存在会直接报错，不尝试伪造安装 |
| `errors` / `logcat-errors` / `logcat` | `[-Out <log>] [-Full] [-Lines N] [-Clear]` | 默认导出 `main+system+crash` 的 `*:E`（E/F 级）到 `artifacts/logcat-errors.log`，只回显最后 6 行；`-Full` 导出全量 `*:V`；`-Lines N` 只保留最后 N 行；`-Clear` 清空 logcat 缓冲（清空后不写文件） |
| `crashes` / `crashlog` | `[-Out <log>]` | 导出 crash buffer（无过滤）到 `artifacts/logcat-crash.log`，回显最后 15 行；无崩溃时文件为 0 行 |
| `key` | `-Key 3`（HOME）/`4`（BACK）/`26`（电源）/`82`（MENU）等 | `input keyevent`，默认 82 |
| `text` | `-Text "abc def"` | `input text`（空格自动转 `%s`；仅 ASCII 安全，中文/特殊字符不可靠） |
| `unlock` | — | `KEYCODE_WAKEUP` + `wm dismiss-keyguard` + `MENU`（本次启动未用到；设备无锁屏） |
| `shell` | `-Text "<单条 shell 命令>"` | 透传 `adb shell`；复杂管道/引号容易在 Windows→adb 二次解析中丢失引号，优先在宿主机过滤输出 |

> `install` 与 `text` 在拿到 APK 前未做实机验证（其余命令均已实测）；`install` 的“APK 不存在”路径已验证会明确报错退出。

## 4. 端到端测试推荐流程（APK 就绪后）

```powershell
$qa = '.\tools\qa\qa.ps1'
$pkg = 'com.zhunchi.ruler.debug'   # release 为 com.zhunchi.ruler；以实际 APK 为准
$art = 'tools\qa\artifacts'

powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa status
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa logcat -Clear
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa install -Apk app\build\outputs\apk\debug\app-debug.apk
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa launch -Package $pkg   # 不要传 -Activity .MainActivity；脚本自动解析为 com.zhunchi.ruler.debug/com.zhunchi.ruler.MainActivity
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa shot -Out "$art\01-launch.png"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa dump -Out "$art\01-launch_ui.xml"
# …按用例 tap/swipe/rotate，每步截图 + 需要时 dump…
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa crashes -Out "$art\logcat-crash.log"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File $qa errors  -Out "$art\logcat-errors.log"
Select-String -Path "$art\logcat-errors.log","$art\logcat-crash.log" -Pattern 'zhunchi|AndroidRuntime|FATAL|Ruler'
```

- 应用测试基线：`artifacts/logcat-errors.log` 是**未装 App 时**采集的系统噪声基线（~3966 行），e2e 的新日志请用 `-Clear` 后的文件或在结果中按包名/关键 tag 过滤。
- 查看 UI：`home_ui.xml`、`rotate1c_ui.xml`；常用节点属性 `text`、`content-desc`、`resource-id`、`bounds`（Compose 应用可能只有少量语义节点，坐标以截图为准）。
- 横屏验证：`rotate -Rotation 1` → `shot` 应为 `2400x1080` → `rotate -Rotation 0` → `shot` 恢复 `1080x2400`。

## 5. 本目录产物说明（artifacts/）

| 文件 | 说明 |
|---|---|
| `boot.png` | 模拟器就绪后的桌面截图，1080x2400，有效 PNG（1378806 B） |
| `anr-dialog.png` / `anr-dialog_ui.xml` | 开机后 SystemUI ANR 弹窗证据（`System UI isn't responding` / `Close app` / `Wait`） |
| `home_ui.xml` | 桌面干净状态的 uiautomator dump（32 nodes） |
| `rotate1c.png` / `rotate1c_ui.xml` | 横屏旋转验证：截图 2400x1080、`mRotation=1`、UI dump 27 nodes |
| `settings.png` | `launch -Package com.android.settings -Activity .Settings` 冒烟截图（验证 launch/tap 链路） |
| `logcat-errors.log` | 未装 App 的基线错误日志（`*:E`，3966 行，含 SystemUI ANR 栈，勿与 App 缺陷混淆） |
| `emulator.log` / `emulator.err.log` | 本次 emulator 标准输出/错误；`emulator-start.txt` 启动时间戳 |
| `boot-completed.json` | 本次启动耗时：`elapsed_seconds=57.5`（启动→`boot_progress_enable_screen`/`FinishBooting`） |
| `logcat-crash.log` | `crashes` 输出（当前基线 0 崩溃；文件在首次执行 `crashes` 后生成） |
| `round1/` | 第一轮 debug APK smoke + 视觉检查的全部截图/XML/日志与 `REPORT.md`（见 §6） |
| `round2/` | 完整校准闭环：微调 +10/−2、拖动把手、重置、参照切换、保存、toast、About、持久化、翻转、5 单位、清除、引导卡、`measure-*.json` 像素校验、`debug-prefs-*.xml`（run-as 落盘） |
| `round3/` | 062209 构建复验：内联保存反馈、重置保留参照、a11y 分隔符、横屏单位、小提示 bug 复现（`30-16c`）等 |
| `round4/` | **最终包 0FD3504C 复验**：`40-01`…`40-25` 截图/XML、`timing/` 逐帧计时、`installed-release-base.apk`、`measure-final-*.json`、`round4-crash.log`/`round4-errors.log`、**最终总报告 `REPORT.md`** |

## 6. Round 1 实测记录（2026-12-29 22:09–22:15）

- 完整报告：[`artifacts/round1/REPORT.md`](artifacts/round1/REPORT.md)（节点坐标表、单位切换对照、问题清单、首屏评价）。
- 结论：**无崩溃 / 无 ANR / 无点击无响应**；`round1-crash.log` 0 行，`round1-errors.log` 全程 100 行均为系统噪声（无 `zhunchi`/`AndroidRuntime`/`FATAL EXCEPTION`/`ANR in`）。
- 已验证路径：安装 → 清 logcat → 启动首屏（未校准竖屏）→ 点顶部未校准胶囊 (713,202) 进入校准页 → 横屏校准 (2400x1080) → BACK 返回直尺页横屏 → 横屏依次切换 mm/in/ft/mil → 恢复竖屏切回 cm → 打开 About（滚动到底 + 「完成」/右上角 X 两种关闭）→ 回到直尺页。校准保存/重置/拖动/微调/翻转零点/参考物 chip 切换未测（按要求留给后续轮次）。
- 关键实测坐标（见报告 §3）：竖屏「未校准」胶囊 (713,202)、About (996,202)、底部「校准刻度」(899,2250)、竖屏 cm (148,2108)；横屏单位 mm (830,788)、in (1265,788)、ft (1699,788)、mil (2133,788)；校准页竖屏「返回直尺」(84,191)、「保存校准」(887,2251)；About 关闭 X (959,233)、「完成」(897,2219)。
- 发现 2 处轻微视觉/可发现性观察项：① 竖屏校准页第 4 个 chip「直尺 10 cm · 需横屏」初始贴右缘被裁（该行可横滑，滑后完整，证据 `02` vs `02b`）；② 横屏直尺页首次引导卡遮住部分刻度（可点「稍后」关闭）。均非阻断，详见报告 §5。
- 调试经验：首次 `am start -W` COLD TotalTime 6582 ms，之后 warm 即时；`uiautomator dump` 全程稳定。测试后已恢复系统默认旋转设置（`user_rotation=0`、`accelerometer_rotation=1`、`wm fixed-to-user-rotation=default`），App 仍在直尺页前台，未保存校准。

## 7. Round 2–4 最终结果摘要（详见 `artifacts/round4/REPORT.md`）

- **最终包**：SHA-256 `0FD3504C…AE4EA675`（release 与 dist 一致；设备内 base.apk 拉取校验一致）；`com.zhunchi.ruler` v1.0.0；**冷启动 1725 ms**（pm clear 后 COLD；force-stop 后 1727 ms；范围 1.6–1.9 s）。
- **修复项全部 PASS**：① 保存反馈改为底部内联「校准已保存 · 16.735 px/mm」（约 2.6s，不遮挡顶栏；逐帧采样 0.1/1.2/2.2s 仍显示、约 3.3s 恢复）；② 重置只回 16.535、保留「直尺 5 cm」参照（徽标仍 50.00 mm）；③ 横屏引导卡「系统报告的 DPI 只是估算」+「先用估算」（无「稍后」）；④ 小提示→校准→系统 BACK 连续两次仍保持小提示，横竖屏切换保持；完整引导卡→开始校准→BACK 仍回完整引导卡；⑤ a11y desc「参照：直尺 5 cm，50.00 mm」。
- **校准**：初始 16.535；+10 → 16.735（+0.020/次）；−2 → 16.695；拖动把手 200px → 13.218（有效位移约 173px）；别处拖动无效；银行卡短边 53.98mm → 条形 892.5px（理论 892.6）且居中；保存后 About「16.735 px/mm · 1 cm = 167.4 px」「参照：直尺 5 cm · 50.00 mm」；force-stop 重启仍已校准且单位保留；清除校准后回未校准、About 变未校准文案、单位保留。
- **像素校验**（`measure_ticks.py`，存储值 16.735435）：竖屏 0→5cm = **837.00 px**（理论 836.77，+0.23；1→5、5→9、0→9 均 ≤0.42px）；横屏 5→10cm = **836.50**（−0.27）、0→10cm = **1673.50**（−0.04）、10→13cm = 502.00；未校准竖屏 16.535 的 0→5/5→10/0→10 = 827.00/826.50/1653.50，全部在 ±2px 内 PASS。**竖屏 16.735 时 10cm 标签被底部面板遮挡**（可读到 9cm；横屏 0–13cm 可读）。
- **debug run-as**：`px_per_mm=16.735435`、`reference_mm=50.0`、`reference_label=直尺 5 cm · 50.00 mm`、`display_signature=1080x2400@420/420x420`、`unit` cm→mil 随切换更新（`round2/debug-prefs-*.xml`、`round3/debug-prefs-latest.xml`）。
- **稳定性**：`round4-crash.log` 0 行；E+ 日志全为系统噪声，app 相关仅 `Not starting debugger…` 与 force-stop 后的 `InputDispatcher channel … disposed`，无 `AndroidRuntime`/`FATAL`/`ANR`。
- **遗留（P3）**：① 竖屏 16.735 校准态 10cm 被底部面板遮挡；② 已校准后重进校准默认选中「银行卡长边」而非上次的「直尺 5 cm」；③ 引导卡仍遮部分尺面；④ 内联提示无 ✓ 图标（橙点+文字）；⑤ 未测「先点先用估算后 force-stop 再开（未校准）」的 dismiss 持久性。无阻断缺陷。
- **最终态**：release 前台已校准 16.735、竖屏、cm；系统旋转设置已恢复 AVD 默认（`user_rotation=0`、`accelerometer_rotation=1`、`wm fixed-to-user-rotation=default`）；模拟器保持运行。最终截图 `round4/40-25-FINAL-state.png`。

> 脚本/README 变更范围仅限 `tools/qa/`；`app/`、Gradle、Manifest 未做任何修改。
