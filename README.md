# 准尺 · 屏幕直尺

> 把手机屏幕，变成一把准确、克制的直尺。

准尺是一款**离线、无广告、无统计**的原生 Android 直尺 App。它不靠厂商随手填写的 DPI 碰运气：用一张银行卡/身份证或一把真实直尺对照屏幕上的两条标线，约 20 秒就能得到这台设备专属的 `px/mm`。之后每一格都按真实像素位置绘制，支持 **厘米、毫米、英寸、英尺、密尔** 五种单位。

![准尺总览](docs/screenshots/hero.png)

## 功能亮点

- **实物校准，而不是相信系统 DPI**：支持 ISO/IEC 7810 ID-1 银行卡/身份证长边（85.60 mm）、短边（53.98 mm）和直尺 5 cm / 10 cm 四种参照；拖动橙色端点对齐，或按 1 px 微调。
- **按物理像素绘图**：刻度位置 = 毫米偏移 × 校准后的 px/mm，不使用 dp 或系统密度换算；横竖屏刻度一致。
- **五种单位，各有完整分度**：cm、mm、in、ft、mil；英寸细分到 1/16，密尔细分到 10 mil。
- **两种摆放方式**：竖屏沿左侧纵向读数，横屏沿顶部横向读数；旋转手机自动切换，量程随长边展开。
- **可翻转零点**：从右端或底端开始测量，不必挪动物体。
- **全屏、无打扰**：没有广告位、弹窗、账号、登录、积分或推荐；测量时屏幕保持常亮。
- **校准只属于这台屏幕**：切换屏幕、分辨率或折叠屏内外屏后，旧校准会自动失效并提示重新校准，不会悄悄沿用旧数值。
- **隐私优先**：无网络权限、无广告 SDK、无统计 SDK；不申请任何用户权限。校准和偏好只写入应用私有目录，并关闭了系统备份。
- **原生 Kotlin + Jetpack Compose**：release APK 约 1 MB，最低支持 Android 8.0（API 26）。

## 立即安装

可安装的 release APK：[`dist/zhunchi-1.0.0.apk`](dist/zhunchi-1.0.0.apk)（1,027,826 字节）
SHA-256：`0FD3504CD77E71E74405D5BC2D006533F28F5C21C77D27FB3E507B42AE4EA675`

```powershell
# 手机开启 USB 调试后（或直接把 APK 传到手机点击安装）
adb install -r dist/zhunchi-1.0.0.apk
```

```powershell
# 也可以用 Android Studio 打开仓库根目录并运行，或自行构建：
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
```

**系统要求**：Android 8.0（API 26）及以上；自适应图标在 Android 8+ 均可显示。APK 内含 `arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64` 四种 ABI，覆盖真机与模拟器。

> **签名说明**：`dist/` 中的 APK 用本机 Android 调试证书签名，适合直接侧载体验与自用，不是应用商店发布签名。要发布到应用商店或长期维护升级，请按[配置自己的发布签名](#配置自己的发布签名)生成并保管自己的 keystore。应用商店上架时还需自行创建开发者账号、隐私政策与商品资料。

## 产品网页（官网）

**已上线：<https://m-y-chen.github.io/zhunchi/>**  
源码仓库：<https://github.com/M-Y-chen/zhunchi>

官网位于 [`site/`](site/)，已通过 GitHub Actions 发布到独立项目路径（不影响 LearnHarness 的 `m-y-chen.github.io` 主页）。它参考了 [m-y-chen.github.io](https://m-y-chen.github.io/) 的产品主页结构（固定导航、Hero、数据条、功能、实拍截图、下载与校验、隐私、FAQ），但使用准尺自己的深墨 + 朱砂橙 + 暖纸视觉，并额外加入了一个**可以真正校准和切换单位的网页版直尺**。

![准尺官网桌面端](docs/screenshots/website-desktop.png)

- **中 / EN 双语**：默认中文，右上角切换英文；`?lang=en` 可直接分享英文页面。
- **在线试尺**：Canvas 绘制；cm / mm / in / ft / mil；支持银行卡长边/短边与直尺 3 / 5 / 10 cm 参照，可拖动橙色端点、滑块、±1 px 微调，保存到浏览器 `localStorage`，并能在缩放或 DPR 变化后提示重新校准。
- **真实截图与灯箱**：8 张测试构建实拍；筛选、灯箱放大、键盘操作、切换语言时同步翻译。
- **下载与校验**：站内自带同一份 `zhunchi-1.0.0.apk`，SHA-256 复制、Windows / macOS / Linux 校验方法、调试签名与未知来源说明。
- **隐私承诺一致**：本站不加载分析、广告、第三方字体或 CDN；文案明确区分「无网络权限 / 无用户权限」与唯一一条 AndroidX 签名级内部权限。
- **自动部署**：自带 [`.github/workflows/pages.yml`](.github/workflows/pages.yml)；每次推送 `site/**` 到 `main` 都会自动重新发布 Pages。也支持本地预览或复制到个人站根目录。

本地预览：

```powershell
cd site
node serve.mjs          # http://127.0.0.1:4173/
npm test                # 20 个站点测试
```

截图与说明：[官网桌面端](docs/screenshots/website-desktop.png) · [在线试尺](docs/screenshots/website-demo.png) · [手机端](docs/screenshots/website-mobile.png) · 详细说明见 [`site/README.md`](site/README.md) 与 [`docs/WEBSITE_QA.md`](docs/WEBSITE_QA.md)。

> 官网页面已通过浏览器自动化 78 项检查、axe-core 无障碍扫描 0 违规；发布步骤、OG/canonical 与 APK 版本更新方法见 [`site/README.md`](site/README.md)。线上地址已配置 canonical、OG 图片与 GitHub 仓库入口，部署后做了 HTTP 与下载校验（见 [`docs/WEBSITE_QA.md`](docs/WEBSITE_QA.md)）。

## 怎么用

### 1. 先校准

首次打开会看到「先校准，再测量」卡片；也可随时点顶部的「未校准 / 已校准」胶囊或底部「校准刻度」。

1. 选一个参照物（页面上方标签）：默认优先用**银行卡/身份证长边 85.60 mm**。竖屏放不下更长参照时，会自动提供放得下的选项，并提示「横屏可用更长参照」；旋转到横屏即可看到全部四种参照。
2. 把实物贴齐屏幕上的两条标线：深色线是起点，橙色线是可拖动的终点。例如选「银行卡长边」时，让卡片长边两端分别落在两条标线上。
3. 拖动橙色圆形把手，或点底部的「− / +」按 **1 px** 微调，直到两条标线与实物边缘完全重合。
4. 点「保存校准」，顶部状态变为「已校准」。

小技巧：

- 参照物越长，相对对位误差越小。横屏且屏幕放得下时，优先用**直尺 10 cm** 或**银行卡长边**。
- 校准后，About（右上角 ⓘ）会显示实际使用的 `px/mm`、`1 cm = ? px` 与参照物，便于记录或复核。
- 「重置」会把当前调整恢复为系统估算值（尚未保存前可随时退出）；About 里的「清除校准数据」会删除已保存的校准，恢复未校准状态。

### 2. 读数

- **竖屏**：标尺沿左侧纵向展开，把物体边缘对齐橙色 `0` 线，物体位于标尺右侧，读它另一端落在哪一条刻度上。
- **横屏**：标尺沿顶部横向展开，把物体边缘对齐橙色 `0` 线，物体位于标尺下方，读另一端刻度。
- 右上角**翻转按钮**可以把零点换到另一端（竖屏：顶部 ↔ 底部；横屏：左侧 ↔ 右侧）。虚线是零点基准线，读数以它为准，而不是屏幕物理圆角边缘。
- 橙色 `0` 标线始终是计量基准；屏幕的圆角、挖孔通过系统安全区避开，不影响刻度比例。

### 3. 单位

底部胶囊可随时切换单位；当前单位、最小分度会显示在左下方，About 中会标记「当前」单位。

| 单位 | 符号 | 小刻度 | 标注 | 说明 |
|---|---|---|---|---|
| 厘米 | `cm` | 1 mm | 每 1 cm 标数字 | 1 小格 1 mm，5 mm 中刻度 |
| 毫米 | `mm` | 1 mm | 每 10 mm 标数字 | 与 cm 同样的刻度密度，方便直接读毫米 |
| 英寸 | `in` | 1/16 in | 每 1 in 标数字 | 1/16、1/8、1/4、1/2、1 in 五级长度 |
| 英尺 | `ft` | 0.01 ft | 每 0.1 ft 标数字 | **十进制英尺**；1 ft = 304.8 mm |
| 密尔 | `mil` | 10 mil | 每 500 mil 标数字 | 1 mil = 0.001 in = 0.0254 mm；50 / 100 / 500 mil 分级 |

> 想找英制细分刻度时请选「英寸（in）」；「英尺（ft）」是十进制英尺标尺，因此会显示 `0.1、0.2 …` 英尺，而不是 `x' y"` 的英尺-英寸记法。二者同时提供，避免歧义。

## 精度是怎么保证的

### 核心公式

1. 校准阶段在屏幕上画出一条像素长度为 `spanPx` 的参照条。用户把它和真实长度为 `referenceMm` 的物体对齐后：

   `pxPerMm = spanPx / referenceMm`

2. 标尺绘制阶段，任意毫米偏移 `offsetMm` 对应的像素位置是：

   `positionPx = zeroPx ± offsetMm × pxPerMm`

   这条公式只使用原始屏幕像素，不经过 `dp`、`densityDpi` 或系统字体缩放。比如校准得到 `16.735 px/mm`，那么 1 cm 就必须是 `167.35 px`，5 cm 必须是 `836.77 px`。

3. 未校准时使用系统 `xdpi / 25.4` 作为初始估算，并在界面明确标记「未校准 / 系统估算」。很多厂商的 `xdpi` 并不准确，所以**只把系统值当作起点，不当作精度承诺**。

### 已做的校验

- **纯函数单元测试**：52 个 JUnit 测试覆盖各单位刻度数量/层级/标签、边界容差、`pxPerMm` 换算与非法输入、参照物适配等，全部通过。其中核心刻度引擎 46 个，参照物适配 6 个（详见[验证结果](#验证结果)）。
- **校准闭环**：在 Android 16 / API 36 模拟器（1080×2400、420 dpi）上实测了拖动、1 px 微调、切换参照、保存、旋转、冷启动后持久化、清除校准。
- **像素测量**：对校准后的截图做暗像素峰值检测，测量主刻度线间距，与 `px/mm × 10` 的理论值对照（见[验证结果](#验证结果)）。

### 精度边界（请如实看待）

- 这是一把**屏幕直尺**，不是计量级量具。误差主要来自：参照物本身是否准确、手指对位（±1 px 已经很小，但仍是误差）、屏幕玻璃/钢化膜造成的视差、显示像素排列和抗锯齿。
- 校准假设同一屏幕横向与纵向像素密度一致。几乎所有手机和平板都满足；若设备有异常非方形像素，本版本未做双轴校准。
- 屏幕被物理遮挡的部分（圆角、挖孔、屏下摄像头）不可见；应用通过安全区避开它们，零点在可见的橙色 `0` 线上，读数不依赖被遮挡的物理边缘。
- 屏幕切换、分辨率/显示大小改变、折叠屏内外屏切换后，应用会提示重新校准。若系统上报的物理参数没有变化而硬件实际变化，应用无法自动感知，此时请手动重新校准。
- 本仓库的自动化验证在模拟器完成；**没有在真实手机 + 真实银行卡/钢尺上做物理精度标定**。正式用于精密测量前，请在你的手机上重新校准，并用一把已知钢尺或卡片复核。
- 未校准状态下不保证精度；系统 `xdpi` 有时偏差明显。建议每次换设备后先校准，并优先用更长参照。

## 隐私与「无广告」

- 没有广告 SDK、分析 SDK、崩溃上报 SDK、推送 SDK、账号系统或网络请求代码。
- Manifest 未声明 `INTERNET` 或任何用户权限。唯一一条自动合并的权限是 AndroidX 的签名级内部权限 `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`（仅用于系统动态接收器的安全隔离，不向用户申请，也不涉及网络或数据收集）。
- 所有校准和偏好只保存在应用私有 `SharedPreferences`（`zhunchi_prefs`）。
- `android:allowBackup="false"`：不参与系统自动备份/恢复。
- 应用可完全离线使用；首次启动后不再需要任何网络。
- 可在 About 中一键「清除校准数据」。

## 截图

| 直尺 · 厘米（竖屏） | 实物校准 | 直尺 · 横屏 |
|---|---|---|
| ![竖屏直尺](docs/screenshots/ruler-cm-portrait.png) | ![校准页](docs/screenshots/calibration-card-portrait.png) | ![横屏直尺](docs/screenshots/ruler-cm-landscape.png) |

| 英制 1/16 英寸 | 密尔 10 mil | 关于与精度说明 |
|---|---|---|
| ![英寸](docs/screenshots/unit-inch-portrait.png) | ![密尔](docs/screenshots/unit-mil-portrait.png) | ![关于](docs/screenshots/about.png) |

## 验证结果

> 详细报告：[docs/QA_REPORT.md](docs/QA_REPORT.md)（含每一步坐标、截图清单、异常排查与原始产物路径）。

### 自动化单元测试

```text
> Task :app:testDebugUnitTest
52 tests, 0 failures, 0 errors, 0 skipped
```

| 测试类 | 用例数 | 内容 |
|---|---|---|
| `RulerEngineTest` | 15 | 五种单位完整刻度序列、标签、层级 |
| `RulerEngineBoundaryTest` | 14 | 边界/容差、无重复无越界、长量程 |
| `CalibrationMathTest` | 12 | 默认比例、span/scale 互逆、非法输入、钳制 |
| `RulerUnitTest` | 5 | 单位枚举与 `fromKey` |
| `CalibrationReferenceTest` | 6 | 参照物尺寸、适配判断、偏好顺序 |

### 模拟器端到端（release APK）

```text
设备：Android 16 / API 36，x86_64，1080×2400，420 dpi（AVD lh_android）
包名：com.zhunchi.ruler；版本：1.0.0
```

<!-- QA_RESULTS_START -->
**结论：通过。** 最终 release 包（SHA-256 `0FD3504C…4EA675`）在 Android 16 / API 36 模拟器上完成完整校准闭环与回归；52 个单元测试全部通过；全程无崩溃、无 ANR。详细步骤、坐标与证据索引见 [docs/QA_REPORT.md](docs/QA_REPORT.md)。

- **启动**：最终包冷启动约 **1.7–1.9 s**（`pm clear` 后首次 1725 ms；force-stop 后 1727 ms）；首版首次安装后的一次性初始化冷启动为 3069 ms（模拟器软件渲染环境）。
- **校准读数**：系统估算 16.535 px/mm → 直尺 5 cm 参照下 +1 px 得 16.555 → +10 px 得 **16.735** → −2 px 得 16.695；重置回到 16.535 且保留所选参照；拖动把手与「别处拖动不影响数值」均验证通过。调试包落盘值：`px_per_mm=16.735435`、`reference_mm=50.0`、`display_signature=1080x2400@420/420x420`。
- **校准保存与持久化**：保存后状态「已校准」、提示「校准已保存 · 16.735 px/mm」；force-stop 后重启仍保持校准与单位；About 显示 `16.735 px/mm · 1 cm = 167.4 px`、参照「直尺 5 cm · 50.00 mm」。
- **旋转/翻转/单位**：横竖屏自动切换标尺方向且校准保持有效；两端零点翻转正确；cm / mm / in / ft / mil 全部切换正常，1/16 英寸与 10 mil 分度无标签重叠；About 的「当前」标记跟随。
- **清除与引导**：About 清除校准后恢复未校准、引导卡/小提示按是否曾选择「先用估算」正确回归；「先用估算」后点小提示进入校准，再按系统 BACK 仍保持小提示（横竖屏切换亦然）；横屏紧凑引导卡文案与按钮已与竖屏统一；系统 BACK 丢弃未保存改动。
- **像素级校验**（[`tools/qa/measure_ticks.py`](tools/qa/measure_ticks.py)）：保存值 16.735435 px/mm 下，竖屏 0→5 cm 实测 837.00 px（理论 836.77 px，+0.23 px）；横屏 0→5 cm 837.00 px（+0.23 px）、0→10 cm 1673.50 px（**−0.04 px**）；全部检查误差 ≤0.42 px，全部 PASS。
<!-- QA_RESULTS_END -->

### 构建与静态检查

- `assembleDebug`、`assembleRelease`、`testDebugUnitTest` 均成功。
- `lintDebug`：0 errors（13 条 warning 为版本提示、图标密度、资源精简、`allowBackup` 弃用提示等非阻断项）。
- Release 经过 R8 压缩与资源裁剪，未启用 `debuggable`。

## 开发与构建

### 技术栈

- Kotlin 2.2.21、Jetpack Compose（BOM 2025.11.01：Compose UI 1.9.5 / Material 3 1.4.0）、AndroidX Activity Compose 1.11.0、Lifecycle 2.9.4
- Android Gradle Plugin 8.13.2、Gradle 8.14.3、JDK 17
- `compileSdk = 36`、`targetSdk = 36`、`minSdk = 26`
- 无第三方 UI 库、无广告库、无网络库

### 本机构建

前置条件：

- JDK 17（设置 `JAVA_HOME`）
- Android SDK Platform 36 与 Build-Tools 36.0.0（设置 `ANDROID_HOME`，或在仓库根目录创建 `local.properties`，内容形如 `sdk.dir=/path/to/android-sdk`）
- 首次使用 Gradle Wrapper 时需要联网下载 Gradle 8.14.3 与依赖

> 为适配国内网络，`gradle/wrapper/gradle-wrapper.properties` 默认从腾讯云镜像下载 Gradle 8.14.3，并使用官方 SHA-256 校验（`bd7110…3531`）。如果想改用官方源，把 `distributionUrl` 改回 `https\://services.gradle.org/distributions/gradle-8.14.3-bin.zip` 即可；也可以直接使用本机已安装的 Gradle 8.14.3。

```powershell
.\gradlew.bat testDebugUnitTest      # 52 个单元测试
.\gradlew.bat assembleDebug          # debug APK（包名带 .debug 后缀）
.\gradlew.bat assembleRelease        # release APK
.\gradlew.bat lintDebug              # Android Lint
```

生成物：

- Debug：`app/build/outputs/apk/debug/app-debug.apk`，包名 `com.zhunchi.ruler.debug`
- Release：`app/build/outputs/apk/release/app-release.apk`，包名 `com.zhunchi.ruler`

### 配置自己的发布签名

仓库里带有 [`keystore.properties.example`](keystore.properties.example)。复制为 `keystore.properties`，生成并填写自己的 keystore：

```powershell
keytool -genkeypair -v -keystore keystore/zhunchi-release.jks -alias zhunchi `
  -keyalg RSA -keysize 4096 -validity 10000
Copy-Item keystore.properties.example keystore.properties
# 编辑 keystore.properties 填入 storeFile / storePassword / keyAlias / keyPassword
.\gradlew.bat assembleRelease
```

`keystore.properties` 与 `*.jks` 已在 `.gitignore` 中，不会被提交。存在 `keystore.properties` 时，release 构建自动使用其中的签名；不存在时回退到本机 debug 签名（方便直接侧载，不适合上架）。更换签名后，已安装的旧签名版本需要先卸载再装新包。

### 项目结构

```text
app/src/main/java/com/zhunchi/ruler/
├── MainActivity.kt              # 入口：edge-to-edge、常亮、Compose 内容
├── RulerViewModel.kt            # 单位/校准状态与持久化
├── core/
│   ├── RulerEngine.kt           # 单位定义 + 刻度生成（纯 Kotlin，不依赖 Android）
│   └── CalibrationMath.kt       # px/mm 与 span 的换算、合法范围
├── data/
│   ├── DisplayInfo.kt           # 物理分辨率/DPI 与屏幕签名
│   ├── CalibrationStore.kt      # SharedPreferences 存储
│   └── CalibrationReference.kt  # 银行卡/直尺参照物及适配判断
└── ui/
    ├── RulerApp.kt              # 页面切换、保存提示、About
    ├── RulerScreen.kt           # 直尺页（顶栏、工作区卡片、单位坞）
    ├── RulerCanvas.kt           # 标尺绘制（纯像素刻度、标签防重叠、翻转）
    ├── CalibrationScreen.kt     # 校准页（拖动把手、微调、参照选择）
    ├── AboutSheet.kt            # 关于、单位说明、当前校准、隐私
    ├── UnitCopy.kt              # 单位中文说明
    ├── components/              # 自绘图标、按钮、品牌标
    └── theme/                   # 配色与纸张背景
app/src/test/java/...            # 52 个 JUnit 测试
tools/qa/                        # 模拟器 + adb QA 脚本、报告、截图/XML 产物
site/                            # 可部署的产品官网（静态 HTML/CSS/JS + 网页版直尺 + 内置 APK）
.github/workflows/pages.yml      # GitHub Pages 自动部署工作流
dist/zhunchi-1.0.0.apk           # 可安装的 release APK
docs/                            # 截图与 QA 报告
```

### 设计说明

- **为什么用自绘画布而不是一堆 Compose 文本/分割线？** 标尺的核心是精确的像素位置；Canvas 直接按 `pxPerMm` 定位，避免 dp 取整、字体度量、布局约束带来的累计偏差。
- **为什么刻度标签不随密度变化？** 刻度线位置严格按物理像素；只有线宽、长度、字号用 dp/sp 保证可读性。标签在测量后用 `TextMeasurer` 防碰撞，放不下时略去文字但保留刻度线。
- **为什么没有「保留屏幕常亮」开关？** 直尺正在使用时屏幕熄灭会打断测量；该行为不申请权限，也不影响退出应用后的系统行为。
- **为什么没有「分享/评分/推荐」入口？** 这是一把工具，不是流量入口。

## 已知限制与后续可做

- 未在真实手机上完成实物标定验证；首次使用请按引导校准并自行复核。
- 不支持折叠屏双屏同时显示或副屏独立校准（按当前展示屏记录 signature，切换后提示重新校准）。
- 英制只提供 1/16 英寸分度，没有 1/32、1/64；英尺为十进制。
- 字体缩放特别大时，标尺数字可能因防重叠而减少标注数量，但刻度线位置不变；底部控件在极小屏幕或极端字体缩放下可能拥挤。
- 若未来需要：1/32 与 1/64 英寸、双轴独立校准、校准历史记录、量角器/水平仪、真实 AR 标定等。
- 已校准后重新进入校准页时，参照物会重新从当前屏幕放得下的首选开始（通常为银行卡长边），已保存的 px/mm 会代入；About 中「参照」描述的是最近一次保存的校准。若想更新参照记录，重新选择并保存即可。
- 未校准状态下选择的「先用估算」会在旋转和页面往返中保持，但冷启动后会再次显示校准引导（有意提醒尚未校准）。

## 许可与使用

本仓库为你的个人项目从零搭建，未附加开源许可证；在发布或分发前请按你的需要补充许可证与署名。APK 内未使用任何第三方广告、统计或闭源 SDK。
