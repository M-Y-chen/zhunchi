# 准尺 v1.2.0 · 标线测距与合规验证记录

- 验证日期：2026-12-30（Asia/Shanghai）
- 目标构建：release v1.2.0（`versionCode 4`，1,060,594 字节，SHA-256 `718B4C194E5DE70B4861AB6DDB7320BB3C16B7E451C93295CEDBA7CE336169D4`）
- 签名：个人发布密钥 `CN=cmy, OU=Zhunchi, O=cmy, C=CN`，证书 SHA-256 `8DEFCDDA…D7D118`（非调试证书）
- 设备：Android 16 / API 36 模拟器（AVD `lh_android`，1080×2400 / 420 dpi；商店截图临时切 1080×1920）；包名 `com.zhunchi.ruler`
- 自动化脚本：[`tools/qa/compliance.mjs`](../tools/qa/compliance.mjs)、[`tools/qa/markers.mjs`](../tools/qa/markers.mjs)（Node 24 + adb + uiautomator dump）
- 原始输出：[`docs/qa/android-compliance-release.txt`](qa/android-compliance-release.txt)、[`docs/qa/android-markers-release.txt`](qa/android-markers-release.txt)
- 界面截图：[`first-run.png`](screenshots/first-run.png)、[`about.png`](screenshots/about.png)、[`markers-portrait.png`](screenshots/markers-portrait.png)、[`markers-landscape.png`](screenshots/markers-landscape.png)、[`android-consent-gate.png`](screenshots/android-consent-gate.png)、[`android-privacy-policy.png`](screenshots/android-privacy-policy.png)、[`android-markers-fanned-tags.png`](screenshots/android-markers-fanned-tags.png)、[`android-markers-flipped.png`](screenshots/android-markers-flipped.png)

## 结论

**通过。**

| 检查 | 结果 |
|---|---|
| Android JUnit（刻度/校准/参照物 52 + A/B 标线 16 + 隐私政策 4） | **72 / 72** 通过 |
| release 端到端 · 隐私与开发者（`compliance.mjs`） | **50 / 50** 通过 |
| release 端到端 · A/B 标线（`markers.mjs`，含首启同意引导） | **57 / 57** 通过 |
| Android Lint | 0 errors，16 warnings（非阻断） |
| APK 签名 / 权限 | 正式发布证书 `CN=cmy`；仅 1 条 AndroidX 签名级内部权限，无 INTERNET / 用户权限 |
| 首启同意 / 拒绝 / 持久化 / App 内政策 / About / 开发者信息 | 均通过；无崩溃、无 ANR |

> v1.1.1 及更早的 APK 使用调试证书签名，与 v1.2.0 正式签名不兼容；旧安装需先卸载。v1.2.0 起不再回退到 debug 签名：缺少 `keystore.properties` 时 release 产出未签名包，避免误传。

## 1. 首启隐私同意与开发者信息（50 项）

脚本：`QA_PACKAGE=com.zhunchi.ruler node tools/qa/compliance.mjs`；原始记录：[`docs/qa/android-compliance-release.txt`](qa/android-compliance-release.txt)。

- **首次启动门禁**：清空数据后启动，先显示「先了解隐私，再开始测量」隐私同意页；此时直尺不可用。
- **显式同意**：必须勾选「我已阅读并同意《准尺隐私政策》」，「同意并继续」才生效；未勾选时点击该按钮不会进入直尺。
- **完整政策（同意页与 About 两处入口）**：均包含开发者 `cmy`、邮箱 `myaiwa@outlook.com`、版本 `2026-12-30`、公开地址 `https://m-y-chen.github.io/zhunchi/privacy.html`、十项条款、无网络/用户权限、无第三方统计/推送/崩溃 SDK 等说明；从政策页返回可回到同意页或直尺。
- **同意结果**：仅在本机保存 `privacy_consent_version=2026-12-30`；冷启动不再询问。政策版本变化会重新展示同意页。
- **拒绝并退出**：未同意时点击「不同意并退出」退出应用，不进入直尺；再次启动重新显示同意页。
- **About**：版本 `1.2.0`；滚动至「隐私与开发者」，显示 `cmy`、`myaiwa@outlook.com`、「查看完整隐私政策 →」；入口可打开完整政策，返回后回到直尺。
- **截图**：[`android-consent-gate.png`](screenshots/android-consent-gate.png)、[`android-privacy-policy.png`](screenshots/android-privacy-policy.png)、[`android-about-developer.png`](screenshots/android-about-developer.png)。

## 2. A/B 标线测距（57 项）

脚本：`QA_PACKAGE=com.zhunchi.ruler node tools/qa/markers.mjs`；原始记录：[`docs/qa/android-markers-release.txt`](qa/android-markers-release.txt)。脚本会先清空数据，并在首启同意页勾选、同意后继续。

### 功能口径

- **A 起点**：原固定橙色 0 线改为可拖动的 A 标线，默认在刻度零点，可在量程内任意移动；刻度本身固定。
- **添加 / 删除 B**：底部同一个按钮在「添加 B / 删除 B」间切换。添加时 B 位于 A 之后 30 mm；靠近末端则放末端；剩余不足 1 mm 时 A 左移到 `max − 30 mm`。删除 B 后再添加从当前 A 重新放下 B。
- **拖动与读数**：A、B 都可拖动，读数实时更新；主读数为当前单位，非 mm 同时显示 `≈ mm`（cm 两位、mm 一位、in/ft 三位、mil 整数）。
- **顺序与重叠**：始终 A ≤ B；A 拖过 B 停在 B 处，读数为 0。两线重叠时标签各外移 28 dp、仍可分别抓取；拖动相对按下点计算，不跳变。
- **翻转**：标线保存为相对刻度零点的毫米偏移；翻转时刻度与 A/B 一起镜像，读数不变；翻转态拖动方向随符号取反。
- **旋转 / 校准**：A/B 状态提升在 `RulerApp`，进出校准页、旋转、切后台保留；量程缩小越界自动钳制。校准保存只改变 px/mm，不改变标线毫米位置；校准失效时标注「系统估算」。
- **冷启动**：A/B 不持久化，冷启动复位为 A = 0、无 B；校准与单位保留。
- **可发现性**：未校准时保留引导卡；点「添加 B」或首次抓取标线自动收起引导卡；已校准且 B 未添加时显示「拖动 A 对齐起点，点 ＋ 添加 B」小提示（翻转或移动 A 后隐藏）。
- **无障碍**：Canvas 语义含 A→B 距离；读屏可用 1 mm 自定义操作让 A/B 靠近或远离；添加/删除按钮独立可读。

### 实测结果（release）

| 步骤 | 实测结果 |
|---|---|
| 首启 | 隐私同意页 → 勾选同意 → 直尺；无需重新同意即可继续测试 |
| 初始状态 | 读数为「标线测距 · 系统估算」/「点 ＋ 添加终点 B」；无删除按钮；画布语义说明 A 可拖动、添加 B 后自动读距离 |
| 添加 B | `3.00 cm`、`≈ 30.0 mm`；按钮变为「删除 B」；画布语义带 `距离 3.00 cm` |
| 竖屏拖动 B | `4.73 cm / ≈ 47.3 mm`（目标约 48.1 mm，adb 手势落点有像素误差）；主/副读数一致 |
| 竖屏拖动 A | `3.53 cm / ≈ 35.3 mm`；B 保持不动，距离实时减小 |
| A 拖过 B | 被钳制到同一点；`0.00 cm / ≈ 0.0 mm`；标签扇形错开 |
| 抓取错开的 A 标签 | A 单独上移，读数 `0.30 cm / ≈ 3.0 mm` |
| 删除 B | 回到空态；画布语义不再包含 A→B 距离；A 位置保留 |
| 重新添加 B | A 位置保留，B 在 A 之后 30 mm；`3.00 cm / ≈ 30.0 mm` |
| 单位 | mm `30.0 mm`；in `1.181 in`；mil `1181 mil`；ft `0.098 ft`；cm `3.00 cm`；非 mm 均有 `≈ 30.0 mm` |
| 翻转 | 读数保持 `3.00 cm`；翻转态向上拖 B 后约 `35.8 mm`；翻回保持 |
| 旋转 | 横屏保持跨度；横屏拖动后约 `41.4 mm`；转回竖屏保持同一读数 |
| 带标线进入校准 | 选「直尺 5 cm」并 +1 px：`16.535 → 16.555 px/mm`；保存后状态「已校准」、读数标题去掉「系统估算」，跨度保留（`4.18 cm`），A/B 位置保留 |
| About | 「屏幕直尺 · 版本 1.2.0」；包含 A/B 使用说明与新的「怎么读」步骤 |
| 冷启动 | 仍「已校准」；计数回到空态，A 可重新拖动；无残留 A→B 距离 |

> 测试过程发现共享模拟器上的 adb 注入偶发丢帧；`markers.mjs` 会读取当前读数并从当前标线位置补齐剩余距离，避免误报；脚本还带窗口焦点恢复与瞬时控件重试。该补偿只影响测试手势，不改变 App 行为。

## 3. 构建、签名与权限

- `assembleDebug`、`assembleRelease`、`testDebugUnitTest`、`lintDebug` 均成功；release 经 R8 压缩与资源裁剪。
- `apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk`：`CN=cmy, OU=Zhunchi, O=cmy, C=CN`；证书 SHA-256 `8DEFCDDACF465BF36462157AA3C4179BA4B24006106E17285100F1562DD7D118`。
- `aapt2 dump badging`：包名 `com.zhunchi.ruler`，versionCode 4，versionName 1.2.0，`application-label:'准尺'`，minSdk 26，targetSdk 36。
- `aapt2 dump permissions`：仅 `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`（自动合并的 AndroidX 签名级内部权限）；无 INTERNET、无任何用户权限。
- 发布密钥：`keystore/zhunchi-release.jks` + 根目录 `keystore.properties`（均 gitignored）；备份说明见 [`keystore/README.md`](../keystore/README.md)。证书指纹与商店/软著材料一致。

## 4. 已知边界

- 只有 A/B 两个标线，不支持多点连续测距、多段累加或历史记录。
- A/B 位置不参与冷启动持久化；校准、单位与隐私同意版本持久化。
- 精度仍取决于屏幕校准与对位；标线读的是「线到线」的物理距离，不会识别物体边缘。
- 本轮在模拟器上验证；真实手机 + 真实物体上的体验与物理精度需实机复核。
- **小米应用商店目前不接受个人开发者账号**；本包 App、隐私政策与软著底稿按个人 cmy 准备，不能直接提交或用于小米企业账号。若走小米，需先注册企业主体，以企业名义重做软著、隐私政策/About 与商店资料后再提交。软件著作权证书、APP 备案（如适用）与后台提交均需开发者本人办理；本仓库只准备材料与构建，不代表已上架或已取得证书。
- 商店截图在 1080×1920 逻辑分辨率下拍摄（`wm size 1080x1920`），拍完已恢复模拟器物理 1080×2400；截图见 [`store/xiaomi/screenshots/`](../store/xiaomi/screenshots/)。
