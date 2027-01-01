# 准尺 · 现场测量工具箱

> 把手机，变成随身的现场测量工具箱。

准尺是一款**离线、无账号、数据只留本机**的 Android 现场测量工具箱。它从一把可实物校准的屏幕直尺出发，v1.3.0 新增 **分贝计、磁场计、水平仪** 与 **本地测量记录**：直尺继续用银行卡/身份证或真实直尺得到这台设备专属的 `px/mm`，A/B 双标线自动读出距离；分贝计按需申请麦克风，实时显示参考声级、峰值、平均与趋势；磁场计读取三轴磁感应强度与合成 μT；水平仪显示气泡、倾角与归零校准；四种工具的读数都可一键保存到本机，最多 100 条。

![准尺 v1.3.0 现场测量工具箱](docs/screenshots/android-toolbox-130.png)

> **当前状态（2027-01-01）**：v1.2.1 已被华为应用市场以《审核指南》3.5「应用功能较为简单、核心仅为屏幕直尺测量，使用场景有限」驳回（开发者反馈，目前只看到问题1）。**v1.3.0「现场测量工具箱」已构建并通过本地验证，尚未重新提交华为审核**；需要你本人登录 AGC 上传新 APK、更新截图与文案后重新提审。开发者：**陈名洋**（个人开发者） · 联系邮箱：`myaiwa@outlook.com`。

## 现场测量工具箱

| 工具 | 能做什么 | 权限 / 传感器 |
|---|---|---|
| **直尺** | 实物校准（银行卡/身份证长边 85.60 mm、短边 53.98 mm、直尺 5 cm / 10 cm）；cm / mm / in / ft / mil 五种单位；横竖屏、翻转零点；A/B 双标线实时测距并可保存读数 | 无 |
| **分贝计** | 实时参考声级、峰值、平均、最近趋势图；暂停/继续；± 校准偏移（可保存）；保存读数；拒绝麦克风后的重新授权/系统设置入口 | 按需申请 `RECORD_AUDIO`；音频只在内存中实时计算，**不录音、不保存、不上传** |
| **磁场计** | 磁力计三轴分量与合成磁感应强度（μT）、峰值、趋势、强弱提示、保存读数；设备无磁力计时降级提示 | 磁力计传感器，无需权限 |
| **水平仪** | 气泡水平、合成倾角、左右/前后倾角、归零校准/清除、保存读数；无加速度计时降级提示 | 加速度计，无需权限 |
| **测量记录** | 查看四种工具保存的读数与时间；逐条删除、清空全部（带确认）；空状态提示；最多 100 条，超出时丢弃最旧记录 | 仅应用私有存储 |

工具说明：磁场计读取的是手机内置**磁力计（magnetometer）**，不是独立的霍尔传感器读数；普通手机通常不向应用开放霍尔原件。分贝计为未加权参考读数，不是计量级声级计；磁场计与水平仪用于日常参考，不是专业仪器。界面中均有相应边界说明。

## 立即安装

**当前版本：v1.3.0**（versionCode **6**），开发者实名「陈名洋」，沿用既有正式发布密钥签名，非调试证书。

- Release APK：[`dist/zhunchi-1.3.0.apk`](dist/zhunchi-1.3.0.apk)（**1,129,690 字节**）
- 官网同文件：[`site/download/zhunchi-1.3.0.apk`](site/download/zhunchi-1.3.0.apk)
- SHA-256：`006487BAE969E3C5F63B7A699C8D83F1679F3639BDF88A62F005944A14D8C3F0`
- 校验：`Get-FileHash .\dist\zhunchi-1.3.0.apk -Algorithm SHA256`（macOS/Linux 用 `shasum -a 256` / `sha256sum`）
- 签名证书：`CN=cmy, OU=Zhunchi, O=cmy, C=CN`（v1.2.0 起沿用的历史密钥标识，SHA-256 `8DEFCDDA…D7D118`；不要为此更换密钥）
- 系统要求：Android 8.0（API 26）及以上；targetSdk 36；包名 `com.zhunchi.ruler`

```powershell
# 手机开启 USB 调试后（或直接把 APK 传到手机点击安装）
adb install -r .\dist\zhunchi-1.3.0.apk
```

v1.2.1（versionCode 5）已被 v1.3.0 取代，旧 APK 已从仓库移除；v1.3.0 可覆盖升级 v1.2.x（同一签名）。v1.1.1 及更早为调试签名，需先卸载。

## 华为审核进展与 v1.3.0 的回应

**v1.2.1 审核意见（问题1，开发者提供）**：《审核指南》3.5——「应用功能较为简单，核心功能仅为屏幕直尺测量（含校准、单位切换、添加测量点），使用场景暂时还比较有限」，建议围绕核心创作理念丰富内容或功能、优化体验。

v1.3.0 的对应改动：

- 保留屏幕直尺的全部能力，新增 **分贝计、磁场计、水平仪** 三种可实际交互的现场测量工具，首页改为「现场测量工具箱」；
- 每个工具都有实时读数、辅助统计/趋势、状态提示、校准或归零、异常降级，不只是静态读数页；
- 新增 **本地测量记录**，把四种工具的读数串成「测量 → 保存 → 查看/删除」的完整闭环（最多 100 条）；
- 官方定位、隐私政策、官网、商店文案与 5 张截图全部更新为 v1.3.0 现场测量工具箱；隐私政策版本升至 **2027-01-01.1**，新增麦克风、磁力计、加速度计与本地记录说明。

**边界**：3.5 属于主观价值审核，本次是实质性扩展但**不能保证通过**；目前只知道问题1，若还有其他驳回问题（问题2/3）需一并处理后再提审。提审步骤、可复制审核备注与检查项见 [`store/huawei/README.md`](store/huawei/README.md)、[`store/huawei/LISTING.md`](store/huawei/LISTING.md)、[`store/huawei/SUBMISSION_CHECKLIST.md`](store/huawei/SUBMISSION_CHECKLIST.md)。

## 权限与隐私

- **无网络权限**：Manifest 不声明 `INTERNET`，没有账号、统计、崩溃上报、推送或广告 SDK，也不含任何联网请求代码。
- **麦克风按需**：唯一申请的用户权限是 `android.permission.RECORD_AUDIO`，仅在分贝计页面点击「开始测量」后申请；拒绝后显示说明并提供重新授权/打开系统设置入口。使用 `AudioRecord`（48 kHz / 16 bit / 单声道）实时计算 dBFS 与峰值，**音频不写入文件、不上传**，离开页面自动停止并释放。
- **传感器**：磁场计与水平仪分别读取磁力计、加速度计，不需要额外权限；无对应传感器时页面会降级并说明。
- **本地数据**：直尺校准、单位偏好、分贝校准偏移、水平归零值、隐私同意版本与最多 100 条测量记录保存在应用私有 `SharedPreferences`（`zhunchi_prefs`）；`android:allowBackup="false"`，不参与系统备份/恢复；卸载或清除应用数据会删除全部记录与设置。
- **先同意再使用**：首次启动显示隐私同意页，必须主动勾选并同意才能进入；政策版本升级后需重新确认。完整十节政策可在 App 内与官网查看。
- **当前隐私政策版本**：`2027-01-01.1`，生效与更新日期 2027年1月1日；公开地址：<https://m-y-chen.github.io/zhunchi/privacy.html>（中英双语、无脚本；2027-01-01 已部署并核对线上版本）。
- 除 `RECORD_AUDIO` 外，APK 只有一条 AndroidX 自动合并的签名级内部权限 `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`（系统动态接收器安全隔离，不向用户申请）；没有存储、相机、位置、通讯录、电话等权限。
- 官网无分析、无第三方脚本、无远程字体/图片；页面与 APK 仅加载本站静态资源。

## 产品网页（官网）

- 线上地址：<https://m-y-chen.github.io/zhunchi/> · 隐私政策：<https://m-y-chen.github.io/zhunchi/privacy.html>
- 本版已更新并部署（2027-01-01，Actions run `53110728821` 成功）：首页标题/描述、工具箱与 4 个新工具功能卡片、5 张新实拍截图（`toolbox` / `sound-meter` / `magnetic-field` / `level` / `measurement-log.webp`）、下载区 v1.3.0 与校验值、权限/隐私/FAQ/页脚文案、隐私政策 2027-01-01.1 中英全文；线上主页、隐私页与 APK 哈希均已复核。
- 本地预览：`cd site; npm run serve` → <http://127.0.0.1:4173/>；站点测试：`cd site; npm test`（当前 **46/46 通过**）。
- 主页仍保留可校准的网页版直尺（体验用），其校准只写入浏览器 `localStorage`；网页版不包含分贝、磁场、水平与 App 内记录功能。
- 详细站点说明与更新步骤见 [`site/README.md`](site/README.md)。v1.2.1 的浏览器 230 项、axe 14 状态与线上核对见 [`docs/WEBSITE_QA.md`](docs/WEBSITE_QA.md)（**历史记录，v1.3.0 未重跑这些浏览器自动化**）。

## 验证结果（v1.3.0）

完整记录与原始产物索引见 [`docs/QA_TOOLBOX_130.md`](docs/QA_TOOLBOX_130.md)；此前的 v1.2.1 记录见 [`docs/QA_MARKERS.md`](docs/QA_MARKERS.md)、[`docs/QA_REPORT.md`](docs/QA_REPORT.md)、[`docs/WEBSITE_QA.md`](docs/WEBSITE_QA.md)，仅说明历史版本。

| 检查 | 结果 |
|---|---|
| 单元测试 `testDebugUnitTest` | **99/99 通过**，11 个测试类（含新增 `SoundLevelMathTest`、`MagneticFieldMathTest`、`LevelMathTest`、`MeasurementLogCodecTest` 与更新后的 `PrivacyPolicyTest`） |
| 静态检查 `lintDebug` | **0 errors / 22 warnings / 3 hints**（均为既有或低风险项，如 `UseKtx`、`GradleDependency`、`UnusedResources` 等） |
| Release 构建 `assembleRelease` | 成功；`app-release.apk` 1,129,690 B，与 `dist/zhunchi-1.3.0.apk` 逐字节一致 |
| 签名与元数据 | `apksigner verify` 通过，沿用原正式证书；`aapt2` 确认包名 `com.zhunchi.ruler`、versionCode 6、versionName 1.3.0、minSdk 26、targetSdk 36、仅 `RECORD_AUDIO` + AndroidX 内部权限，无 `INTERNET` |
| 官网测试 `npm test` | **46/46 通过**（含隐私政策与 `PrivacyPolicy.kt` 同步检查） |
| 模拟器实机流程 | Android 16 / API 36 AVD `lh_fresh`，**release v1.3.0** 逐项操作通过：首启同意 → 工具箱 → 直尺校准/A+B/保存 → 分贝授权/实时/暂停继续/保存 → 磁场计合成值与三轴/保存 → 水平仪倾斜/归零/保存 → 记录删除/清空/空状态 → About 版本 → 麦克风拒绝流程；详见 QA 文档 |

**没有做/不要误读**：

- 上述流程在**模拟器**完成，**未在真实华为手机或其他真机上验证**；麦克风与磁力计/加速度计的真实数值表现需要真机复核（模拟器分贝读数约为 20 dB 底噪、磁场为 `emu sensor set` 注入值，均不代表真实精度）。
- v1.3.0 **未重跑** v1.2.1 的 50 项合规、57 项标线自动化、230 项浏览器检查与 axe 14 状态扫描；这些数字只属于 v1.2.1 历史记录，不作为 v1.3.0 证据。
- 分贝计未计权、未经声级计比对，只作参考；磁场计受设备与附近铁磁物/磁铁影响，不是霍尔传感器直读；水平仪不是专业水平仪。

## 截图

| 工具箱（含记录） | 直尺 A/B | 分贝计 | 磁场计 | 水平仪 | 测量记录 |
|---|---|---|---|---|---|
| ![工具箱](docs/screenshots/android-toolbox-130.png) | ![直尺](docs/screenshots/android-ruler-130.png) | ![分贝计](docs/screenshots/android-sound-130.png) | ![磁场计](docs/screenshots/android-magnetic-130.png) | ![水平仪](docs/screenshots/android-level-130.png) | ![记录](docs/screenshots/android-history-130.png) |

合规补充实拍（release v1.3.0）：[首启隐私同意](docs/screenshots/android-consent-gate-130.png)（版本 2027-01-01.1）、[完整隐私政策首屏](docs/screenshots/android-privacy-policy-130.png)、[About 版本 1.3.0](docs/screenshots/android-about-130.png)、[About 隐私与开发者](docs/screenshots/android-about-privacy-130.png)、[清空数据后的工具箱空状态](docs/screenshots/android-toolbox-empty-130.png)。以上均为 1080×2400 实拍；华为提审用 450×800 版本见 [`store/huawei/screenshots/`](store/huawei/screenshots/)。

## 开发与构建

### 技术栈

Kotlin + Jetpack Compose（Material 3）单 Activity；`minSdk 26` / `targetSdk 36` / `compileSdk 36`；Gradle Kotlin DSL。无第三方统计、推送、广告或网络 SDK。

### 本机构建

```powershell
$env:JAVA_HOME = 'F:\Study\toolchains\jdk-17.0.2'
$env:ANDROID_HOME = 'F:\Study\toolchains\android-sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
.\gradlew.bat testDebugUnitTest lintDebug assembleRelease --console=plain
```

输出：`app/build/outputs/apk/release/app-release.apk`（1,129,690 B / SHA-256 `006487…C3F0`）。发布构建需要根目录 `keystore.properties` 与 `keystore/zhunchi-release.jks`（均未提交，见 [`keystore/README.md`](keystore/README.md)）；缺少配置时 release 不会回退到 debug 签名。

### 项目结构

```text
app/src/main/java/com/zhunchi/ruler/
├── MainActivity.kt
├── RulerViewModel.kt          # UiState、工具/记录/校准/设置
├── core/                      # 纯函数：SoundLevelMath、MagneticFieldMath、LevelMath、标尺/校准/单位
├── data/                      # PrivacyPolicy、MeasurementRecord/Codec/Store、ToolSettingsStore、
│                              # SoundLevelRecorder、RulerPreferences/CalibrationStore 等
└── ui/                        # RulerApp（导航/首启门禁）、ToolboxHomeScreen、ToolboxChrome、
                               # RulerScreen、SoundLevelScreen、MagneticFieldScreen、LevelScreen、
                               # HistoryScreen、AboutSheet、PrivacyScreens、Glyphs
app/src/test/java/com/zhunchi/ruler/   # 11 个 JUnit 测试类（99 项）
site/                          # 静态官网（index/privacy/assets/tests）
tools/                         # 华为素材脚本、软著 PDF 脚本、QA 脚本与 artifacts
store/                         # 华为/小米素材、个人软著草稿
docs/                          # QA 记录与截图
dist/                          # 正式签名发布 APK
```

### 设计说明

- **数学与界面分离**：分贝 dBFS→dB 换算、峰值/均值、磁场合成与强弱阈值、水平倾角与归零等为纯 Kotlin 函数，先由 JUnit 覆盖，再接到 Compose 状态；传感器/麦克风生命周期在 composable 的 `DisposableEffect` 中管理，离开页面即停止。
- **记录格式**：`MeasurementLogCodec` 以 Base64 编码二进制条目存入 `SharedPreferences`，有最大 100 条上限与损坏容错；`MeasurementLogCodecTest` 覆盖往返、上限与容错。
- **直尺精度**：刻度位置 = 毫米偏移 × 校准后的 `px/mm`，不使用 dp 或系统密度换算；校准与当前屏幕签名绑定，屏幕/分辨率/折叠屏切换后失效并要求重新校准。
- **克制的权限**：麦克风只在点击开始时申请、只做实时计算；没有因为新增工具而引入网络、存储或后台服务。

## 多渠道与资质现状（2027-01-01）

- **华为应用市场**：v1.2.1 已驳回（3.5）；**v1.3.0 已备好，待你本人上传重提**。只需 Android 应用入口；纯血鸿蒙 5+ 不运行 APK，不在本次范围。普通工具应用当前软著非强制、纯单机可免 APP 备案（以后台口径为准）。
- **个人软著**：陈名洋个人账号**实名认证审核中**（开发者反馈），尚未填报 R11、尚未提交申请、尚无证书；现有素材 ([`store/xiaomi/copyright/`](store/xiaomi/copyright/README.md)) 仍是 **V1.2.1**（60 页源代码 PDF + 4 页说明书 PDF）。如正式提交软著前已发布 v1.3.0，需要按 v1.3.0 重新生成 PDF 与申请信息，不能直接沿用旧版本。
- **vivo**：单机只免 APP 备案、**不免版权资质**（软著/电子版权认证/软著认证三选一），且个人通道按受邀/分阶段开放，普通工具类能否走个人通道需先在后台确认；软著证书下来后再优先尝试。
- **小米**：不接受个人开发者；当前个人版素材不可提交，需企业主体并统一企业信息，未提交。
- **酷安**：已无应用中心，上架包已撤回，不再作为渠道。
- **应用汇 / Google Play**：免国内软著候选，但需先确认平台/完成测试者要求，仅作备选。
- 完整比较与官方依据见 [`store/README.md`](store/README.md)；小米/软著材料目录目前仍为 v1.2.1 历史准备稿，见 [`store/xiaomi/README.md`](store/xiaomi/README.md)。

## 已知限制与后续

- **真机未验**：直尺物理精度基线来自 v1.0.0/v1.2.1，v1.3.0 新工具仅在模拟器验证；首次用于重要测量前，请在真机上对照实物/专业仪器复核。
- **分贝计**：未计权参考读数，不是计量级声级计；麦克风频响因机型而异；可对照专业声级计调校准偏移（仅本机保存）。测量时请留意系统麦克风隐私指示。
- **磁场计**：手机磁力计易受保护壳磁铁、扬声器、电流与附近金属干扰；不同机型校准差异较大；只显示磁感应强度，不识别磁场方向或材质。
- **水平仪**：手机背面不完全平整时请取稳定放置方式；归零值仅本机保存；不是专业水平仪。
- **记录**：只保存在本机，不跨设备同步、不参与系统备份；卸载/清除数据会丢失；最多 100 条（超出时丢最旧）；分贝、磁场、水平记录只存读数与补充信息，不存原始音频/传感器波形。
- **直尺**：单轴校准假设横纵像素密度一致；不支持 1/32、1/64 英寸；A/B 仅两点，标线位置不落盘；精度受参照物、对位与视差影响。
- **v1.3.0 尚未提交华为**：需要你本人在 AGC 完成上传/文案/截图更新并提交；若还有其他驳回问题需一并处理；不保证通过 3.5 主观审核。
- **后续可做**：真机（尤其华为）复测与分贝/磁场校准建议、旧自动化套件迁移到 v1.3.0、软著材料按 v1.3.0 重新生成、vivo 资格确认、iOS/鸿蒙原生等（不在当前范围）。

## 许可与使用

本仓库为个人项目，未附加开源许可证；在发布或分发前请按你的需要补充许可证与署名。APK 不包含第三方统计、推送或闭源 SDK。应用与文档中的测量数据、精度与边界说明请如实对外表述，不要将参考级工具宣称为计量级仪器。
