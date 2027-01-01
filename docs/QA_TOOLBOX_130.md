# 准尺 v1.3.0「现场测量工具箱」验证记录

- 验证日期：2027-01-01（Asia/Shanghai）
- 目标构建：**release v1.3.0**（`versionCode 6`，1,129,690 字节，SHA-256 `006487BAE969E3C5F63B7A699C8D83F1679F3639BDF88A62F005944A14D8C3F0`）
- 开发者：**陈名洋**（个人开发者）；隐私政策版本 **2027-01-01.1**（生效/更新 2027-01-01）
- 签名：沿用 v1.2.0 起的同一把正式发布密钥 `CN=cmy, OU=Zhunchi, O=cmy, C=CN`（历史密钥标识，不随开发者显示名更换），证书 SHA-256 `8DEFCDDA…D7D118`，非调试证书
- 包名：`com.zhunchi.ruler`；`minSdk 26` / `targetSdk 36` / `compileSdk 36`
- 设备：Android 16 / API 36 模拟器（AVD `lh_fresh`，`emulator-5554`，x86_64；默认 1080×2400 / 420 dpi，华为截图时临时切 1080×1920，结束后已恢复 1080×2400）
- 本记录的目的：回应华为对 v1.2.1 的《审核指南》3.5 驳回，记录 v1.3.0 新功能与原有直尺的本地验证；**不替代华为审核，也不代表已完成真机验证**。

## 1. 本次改动摘要

| 模块 | 改动 | 关键文件 |
|---|---|---|
| 工具箱首页 | 首屏改为「现场测量工具箱」；四工具卡片 + 最近记录入口 | `ui/RulerApp.kt`、`ui/ToolboxHomeScreen.kt`、`ui/ToolboxChrome.kt` |
| 分贝计 | `AudioRecord` 48 kHz/16 bit/单声道实时计算 dBFS 与峰值；平均/峰值/趋势、暂停/继续、校准偏移 ±、保存；权限拒绝后的重新授权/系统设置入口；离开页面停止并释放 | `ui/SoundLevelScreen.kt`、`data/SoundLevelRecorder.kt`、`core/SoundLevelMath.kt` |
| 磁场计 | 磁力计三轴、合成 μT、峰值、趋势、强弱提示、保存；无传感器降级 | `ui/MagneticFieldScreen.kt`、`core/MagneticFieldMath.kt` |
| 水平仪 | 气泡、倾角、左右/前后、归零/清除、保存；无加速度计降级 | `ui/LevelScreen.kt`、`core/LevelMath.kt` |
| 测量记录 | 四种工具读数保存；最多 100 条；逐条删除、清空确认、空状态；Base64 二进制编码存于私有 `SharedPreferences` | `ui/HistoryScreen.kt`、`data/MeasurementRecord.kt`、`data/MeasurementLogCodec.kt`、`data/MeasurementLogStore.kt` |
| 直尺兼容 | 保留原有校准/单位/翻转/A-B；新增保存当前读数入口；返回工具箱 | `ui/RulerScreen.kt`、`ui/RulerApp.kt` |
| 首页/隐私/权限 | 隐私政策 2027-01-01.1；About/同意页/隐私页文案；Manifest 新增 `RECORD_AUDIO`（仍无 `INTERNET`、存储、相机、位置、通讯录） | `data/PrivacyPolicy.kt`、`ui/AboutSheet.kt`、`ui/PrivacyScreens.kt`、`AndroidManifest.xml` |
| 版本 | `versionCode 6` / `versionName "1.3.0"` | `app/build.gradle.kts` |

## 2. 自动化与构建

| 检查 | 命令 | 结果 |
|---|---|---|
| 单元测试 | `.\gradlew.bat testDebugUnitTest --console=plain` | **99/99 通过**，11 个测试类；新增 `SoundLevelMathTest`、`MagneticFieldMathTest`、`LevelMathTest`、`MeasurementLogCodecTest`，更新 `PrivacyPolicyTest` |
| 静态检查 | `.\gradlew.bat lintDebug --console=plain` | **0 errors / 22 warnings / 3 hints**（`lint-results-debug.txt`）；警告为既有或低风险：`UseKtx`×10、`UnusedResources`×3、`MonochromeLauncherIcon`×2、`ModifierParameter`×2，以及 `RedundantLabel`、`GradleDependency`、`ConfigurationScreenWidthHeight`、`DataExtractionRules`、`ObsoleteSdkInt` 各 1；hints 为 `AutoboxingStateCreation`×3 |
| Release 构建 | `.\gradlew.bat assembleRelease --console=plain` | 成功；`app/build/outputs/apk/release/app-release.apk` 1,129,690 B；复制到 `dist/zhunchi-1.3.0.apk` 与 `site/download/zhunchi-1.3.0.apk`，三者 SHA-256 均为 `006487…C3F0` |
| 签名验证 | `apksigner verify --print-certs dist/zhunchi-1.3.0.apk` | 通过；证书 DN `CN=cmy, OU=Zhunchi, O=cmy, C=CN`；SHA-256 `8defcdda…d7d118`（与 v1.2.x 一致） |
| 元数据 | `aapt2 dump badging dist/zhunchi-1.3.0.apk` | `package name='com.zhunchi.ruler' versionCode='6' versionName='1.3.0'`；minSdk 26 / targetSdk 36；`uses-permission: RECORD_AUDIO`、`com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`；无 `INTERNET` |
| 官网测试 | `cd site; npm test` | **46/46 通过**（含隐私政策 2027-01-01.1、麦克风/传感器/记录关键词、与 `PrivacyPolicy.kt` 同步、Pages 工作流等） |

测试/构建原始输出在本次执行时保存在临时日志中，随后已清理（`.gitignore` 忽略 `*.log`）；以上数字与产物哈希已复核。Lint/测试 XML 每次运行会重新生成在 `app/build/reports/` 与 `app/build/test-results/`（未入库）。

> 未重跑：v1.2.1 的 50 项合规、57 项标线自动化（`tools/qa/compliance.mjs`、`tools/qa/markers.mjs`），浏览器 230 项与 axe 14 状态；它们针对 v1.2.1 的界面/流程编写，未迁移到 v1.3.0，不能作为本版结果引用。

## 3. 模拟器端到端（release v1.3.0）

安装与启动：

```powershell
adb install -r dist\zhunchi-1.3.0.apk
adb shell pm clear com.zhunchi.ruler
adb shell am start -n com.zhunchi.ruler/com.zhunchi.ruler.MainActivity
```

UI 文本与坐标通过 `uiautomator dump` 读取，截图通过 `screencap` 获取；原始 XML/截图保存在本机 `tools/qa/artifacts/`（被 `.gitignore` 忽略），代表截图已归档到 `docs/screenshots/`。

| # | 流程 | 实际观察 | 结果 |
|---|---|---|---|
| 1 | 首启隐私同意 | 同意页版本 **2027-01-01.1**、生效日期 2027年1月1日；未勾选时「同意并继续」不可用；勾选同意后进入工具箱 | 通过 |
| 2 | 工具箱首页 | 标题「准尺 / 现场测量工具箱」；四张工具卡片（直尺、分贝计、磁场计、水平仪）与各自说明/状态；测量记录入口与条数；权限说明（麦克风按需、磁场/水平不需要） | 通过 |
| 3 | 直尺校准 | 进入直尺 →「先校准，再测量」→ 开始校准 → 默认「银行卡长边 85.60 mm」标线（16.535 px/mm）→ 保存校准 → 状态「已校准」 | 通过 |
| 4 | 直尺 A/B 与保存 | 点「添加 B」→「A → B 距离 3.00 cm」→ 点保存图标 → 返回工具箱，记录数增加 | 通过 |
| 5 | 分贝计首次授权与实时 | 点「开始测量」→ 系统弹窗「Allow 准尺 to record audio?」→ 选择「While using the app」→ 页面「测量中」，约 20.6 dB（后续观察 20.8 dB）；峰值 27.8 dB、平均 21.7 dB；趋势图更新 | 通过 |
| 6 | 分贝计暂停/继续/保存 | 点「暂停测量」→ 顶部「已暂停」、按钮变「继续测量」，峰值/平均保留；再点「继续测量」→ 恢复「测量中」；点「保存读数」→ 记录数增加 | 通过 |
| 7 | 磁场计 | `adb emu sensor set magnetic-field 28:31:30` → 显示 **51.4 μT**；三轴 `X 28.0 · Y 31.0 · Z 30.0 μT`；峰值 51.4 μT；点保存 → 记录出现 | 通过 |
| 8 | 水平仪 | `adb emu sensor set acceleration 0:0:9.81` → 0.0°「水平」；改为 `0.6:0.4:9.78` → 合成倾角 **4.2°**（左右 +3.5°、前后 +2.3°）「略有倾斜」；点「归零校准」→ 0.0°、「已归零」；点保存；测试后恢复 `0:0:9.81` | 通过 |
| 9 | 测量记录 | 列表显示已保存记录（直尺 3.00 cm、分贝 20.7 dB、磁场 51.4 μT、水平 0.0° 等）与时间、补充信息；删除一条后计数减少（5 → 4）；点「清空全部」出现确认弹窗（说明将删除 4 条记录、不影响校准与偏好）→ 确认后显示「还没有测量记录」空状态 | 通过 |
| 10 | 关于与版本 | About 显示「现场测量工具箱 · 版本 1.3.0」及新工具/隐私章节 | 通过 |
| 11 | 麦克风拒绝（debug 全新数据） | `pm clear` 后进入分贝计 → 点开始 → 系统弹窗选「Don’t allow」→ 状态「待机」、主读数「暂时无法测量」、提示「未获得麦克风权限，无法开始分贝测量。分贝计只在你点击开始后使用麦克风。」及「重新授权」「打开系统设置」按钮；无崩溃 | 通过（debug） |
| 12 | 官网 | `cd site; npm test` 46/46；截图与文案已更新；push 后 Pages 部署成功，线上主页、隐私页、APK 哈希已核对 | 通过（见 §5） |

说明：

- 第 5–8 项的数值来自模拟器音频/传感器注入，**只能证明数据链路与界面更新正确**，不能代表真实测量精度。模拟器以 `-no-audio` 启动时仍采集到约 20 dB 的底噪。
- 第 11 项是在 **debug v1.3.0** 全新应用数据下验证的拒绝流程（release 的授权流程已覆盖；在运行中 `pm revoke` 后系统对已打开录音会话的回收存在延迟，未把它当作干净的拒绝路径）。debug 与 release 共用同一套 UI/权限请求代码。
- 界面文本摘录：[`docs/qa/android-toolbox-130.txt`](qa/android-toolbox-130.txt)（各关键界面的 `text` / `content-desc` 原文，便于复核上述结果）。
- 截图归档（1080×2400，release，v1.3.0）：[`android-toolbox-130.png`](screenshots/android-toolbox-130.png)、[`android-ruler-130.png`](screenshots/android-ruler-130.png)、[`android-sound-130.png`](screenshots/android-sound-130.png)、[`android-magnetic-130.png`](screenshots/android-magnetic-130.png)、[`android-level-130.png`](screenshots/android-level-130.png)、[`android-history-130.png`](screenshots/android-history-130.png)。
- 合规补充实拍（release v1.3.0，`pm clear` 后重新走首启同意再截取）：[`android-consent-gate-130.png`](screenshots/android-consent-gate-130.png)（同意前，版本 2027-01-01.1，按钮禁用）、[`android-privacy-policy-130.png`](screenshots/android-privacy-policy-130.png)（完整政策首屏，含版本/日期/开发者与麦克风说明）、[`android-about-130.png`](screenshots/android-about-130.png)（About 顶部「版本 1.3.0」）、[`android-about-privacy-130.png`](screenshots/android-about-privacy-130.png)（About「隐私与开发者」及完整政策入口）、[`android-toolbox-empty-130.png`](screenshots/android-toolbox-empty-130.png)（清空数据后首次进入工具箱，记录空状态）。本次重启后已再次接受隐私政策，App 恢复可用。
- 华为 450×800 截图与 1080×1920 备用原图：`store/huawei/screenshots/` 与 `store/huawei/screenshots-hires/`（5 张：工具箱、直尺、分贝、磁场、水平）；源图在 `store/huawei/screenshots-source/`，由 `tools/make_huawei_store_assets.py` 生成。

## 4. 官网（site）本版验证

- `npm test`：**46/46**（`ruler-core.test.mjs` 19、`site-content.test.mjs` 13、`privacy-policy.test.mjs` 14）。
- 内容抽查：`index.html` 与 `strings.js` 已同步中英文的标题/描述、功能卡片、FAQ（新增 q11 分贝权限/霍尔传感器）、下载区 v1.3.0/大小/哈希、权限/隐私/记录文案、13 张截图与「工具箱」筛选、页脚版本日期；`privacy.html` 中英双语更新到 2027-01-01.1 并新增麦克风/磁力计/加速度计/本地记录说明；`site/tests/privacy-policy.test.mjs` 已同步关键词断言。
- 新截图 WebP：`toolbox.webp`、`sound-meter.webp`、`magnetic-field.webp`、`level.webp`、`measurement-log.webp`，并更新 `ruler-calibrated.webp`、`first-run.webp`；均为 release 1080×2400 实拍，无裁剪，质量 84。
- 旧 APK `site/download/zhunchi-1.2.1.apk` 已删除；页面中已无 v1.2.1 下载引用（`index.html` 无旧版本/旧哈希残留）。
- **未做**：v1.3.0 浏览器自动化/axe/320–1440 px 逐屏检查未重跑；v1.3.0 线上部署与 APK 下载哈希校验见 §5。

## 5. 部署与线上核对

提交 `9f6dffd` 并推送 `main` 后，GitHub Actions「Deploy 准尺 site to GitHub Pages」运行 **run [`53110728821`](https://github.com/M-Y-chen/zhunchi/actions/runs/53110728821)**，`head_sha` 为 `9f6dffd04f938d800a7e049af74220829a2bb7db`，状态 `completed` / `success`（2027-01-01 16:05 Asia/Shanghai 左右完成）。随后在线核对：

| 检查 | 结果 |
|---|---|
| <https://m-y-chen.github.io/zhunchi/> | HTTP **200**，63,342 字节；`<title>` 为「准尺 — 直尺、分贝计、磁场计与水平仪组成的离线现场测量工具箱」；包含「现场测量工具箱」「v1.3.0」「zhunchi-1.3.0.apk」「2027-01-01.1」「分贝计」「磁场计」「水平仪」；**不含** `v1.2.1`、`zhunchi-1.2.1.apk`、`2026-12-30.1` |
| <https://m-y-chen.github.io/zhunchi/privacy.html> | HTTP **200**，37,941 字节；包含版本 `2027-01-01.1`、日期 `2027年1月1日`、「准尺隐私政策」、`RECORD_AUDIO`、磁力计、加速度计与 100 条记录说明 |
| <https://m-y-chen.github.io/zhunchi/download/zhunchi-1.3.0.apk> | HTTP **200**；下载 1,129,690 字节；下载文件 SHA-256 = `006487BAE969E3C5F63B7A699C8D83F1679F3639BDF88A62F005944A14D8C3F0`，与本地 release、`dist/`、`site/download/` 一致 |

> 说明：核对时间约为 2027-01-01 16:07 Asia/Shanghai（Actions 完成后数分钟）。本次仅验证了页面内容、HTTP 状态与 APK 哈希，未在 v1.3.0 线上页重跑浏览器布局/可访问性自动化（见 §6）。

## 6. 未验证项与边界

- **真机未验证**：所有 App 流程在 Android 16 模拟器完成；未在华为真机或其他真机测试麦克风/磁力计/加速度计的真实表现。提审前建议在兼容 Android 的华为手机复测一遍（尤其分贝授权提示、真实声级、磁力计读数与水平仪放置）。
- **精度未标定**：分贝计是未计权参考读数，未与专业声级计比对校准；磁场计读的是磁力计合成值，受机身/保护壳/环境干扰，不识别方向或材质，也**不是霍尔传感器直读**；水平仪为日常参考，不是专业水平仪；直尺物理精度沿用 v1.0.0/v1.2.1 基线与校准方法，未新增真机标定。
- **权限拒绝**：release 上验证了授权与使用流程；拒绝流程在 debug 全新数据下验证。运行中通过 `adb pm revoke` 撤销后的即时行为受系统录音会话回收时机影响，未作为通过依据。
- **记录容量**：100 条上限与编码/容错由 JUnit 覆盖（`MeasurementLogCodecTest`），模拟器只做了小规模保存/删除/清空；未做 100 条满载的端到端压力测试。
- **旋转/折叠屏/多窗口**：v1.3.0 新页面未做横屏、折叠屏、分屏与字体缩放专项测试；直尺沿用既有横竖屏与校准失效逻辑。
- **旧自动化**：v1.2.1 的 50/57/230/axe 14 未重跑；官网 v1.3.0 未做浏览器视觉/可访问性回归。
- **华为审核**：v1.3.0 尚未上传/提交；目前仅有问题1的驳回意见，如有问题2/3 需一并处理；3.5 为主观审核，不保证通过。
- **软著**：个人实名认证审核中，尚未提交申请、无证书；现有软著素材仍为 V1.2.1，若提交软著前已发布 v1.3.0，需先按 V1.3.0 重新生成（源代码/说明书 PDF、申请信息、版本与页数）。
- **未改动范围**：v1.2.1 的 `store/xiaomi`、`store/xiaomi/copyright` 文档与素材仍是历史准备稿（V1.2.1），不应当作 v1.3.0 商店/软著材料直接提交；`store/xiaomi/README.md` 与 `store/xiaomi/copyright/README.md` 已加注说明。
