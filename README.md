# 准尺 · 屏幕直尺

> 把手机屏幕，变成一把准确、克制的直尺。

准尺是一款**离线、本地存储、无统计**的原生 Android 直尺 App。它不靠厂商随手填写的 DPI 碰运气：用一张银行卡/身份证或一把真实直尺对照屏幕上的两条标线，约 20 秒就能得到这台设备专属的 `px/mm`。之后每一格都按真实像素位置绘制，支持 **厘米、毫米、英寸、英尺、密尔** 五种单位。它还带两条可拖动的测量标线：0 点的 A 起点可以移动，点一下「添加 B」再加一条终点标线，A/B 之间的距离实时自动读出。

![准尺总览](docs/screenshots/hero.png)

## 功能亮点

- **实物校准，而不是相信系统 DPI**：支持 ISO/IEC 7810 ID-1 银行卡/身份证长边（85.60 mm）、短边（53.98 mm）和直尺 5 cm / 10 cm 四种参照；拖动橙色端点对齐，或按 1 px 微调。
- **按物理像素绘图**：刻度位置 = 毫米偏移 × 校准后的 px/mm，不使用 dp 或系统密度换算；横竖屏刻度一致。
- **五种单位，各有完整分度**：cm、mm、in、ft、mil；英寸细分到 1/16，密尔细分到 10 mil。
- **两种摆放方式**：竖屏沿左侧纵向读数，横屏沿顶部横向读数；旋转手机自动切换，量程随长边展开。
- **可翻转零点**：从右端或底端开始测量，不必挪动物体。
- **A/B 双标线，自动读距离**：拖动橙色 A 起点对齐物体一端，点底部「添加 B」加上深色终点标线并拖到另一端，读数会按当前单位实时显示（同时给出 `≈ mm`）；「删除 B」收起终点标线。两条标线始终 A ≤ B，重叠时标签会向两侧错开，仍可分别拖动。翻转刻度方向时 A/B 随刻度一起镜像，读数不变。
- **全屏、无打扰**：没有弹窗、账号、登录、积分或推荐；测量时屏幕保持常亮。
- **校准只属于这台屏幕**：切换屏幕、分辨率或折叠屏内外屏后，旧校准会自动失效并提示重新校准，不会悄悄沿用旧数值。
- **隐私优先，先同意再使用**：首次启动先展示隐私同意页，必须主动勾选才能继续，不同意可直接退出；同意版本只保存在本机，政策更新后需重新确认。完整十节隐私政策可在 App 内（同意页、About）与官网公开查看。应用无网络权限、无统计或推送 SDK，不申请任何用户权限；校准和偏好只写入应用私有目录，并关闭了系统备份。
- **原生 Kotlin + Jetpack Compose**：release APK 约 1 MB，最低支持 Android 8.0（API 26）。

## 立即安装

**当前版本：v1.2.1**（versionCode 5），开发者实名「陈名洋」，正式发布密钥签名。可安装的 release APK：[`dist/zhunchi-1.2.1.apk`](dist/zhunchi-1.2.1.apk)（1,060,594 字节）
SHA-256：`C3908109C9E262F9B313DA1B3C27700E64F8728FF3E8EC012C89FC18AA121E8A`

```powershell
# 手机开启 USB 调试后（或直接把 APK 传到手机点击安装）
adb install -r dist/zhunchi-1.2.1.apk
```

```powershell
# 也可以用 Android Studio 打开仓库根目录并运行，或自行构建：
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
```

**系统要求**：Android 8.0（API 26）及以上；自适应图标在 Android 8+ 均可显示。APK 内含 `arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64` 四种 ABI，覆盖真机与模拟器。

> **签名说明**：v1.2.0 起，`dist/` 中的 APK 使用同一把正式发布密钥（证书主题 `CN=cmy`，SHA-256 `8DEFCDDA…D7D118`；这是历史密钥标识，不能更换）签名，v1.2.1 及后续升级沿用同一签名；私钥与密码只保存在本机（均已被 `.gitignore` 排除），**请按 [`keystore/README.md`](keystore/README.md) 离线备份**。缺少 `keystore.properties` 时 release 构建不会回退到 debug 签名，而是产出未签名包。v1.1.1 及更早的 APK 为调试证书签名，与 v1.2.x 签名不一致，手机上如装过旧版必须先卸载再装 v1.2.1。**小米应用商店目前不接受个人开发者账号**，当前按个人开发者陈名洋准备的版本不能直接提交；若要走小米，需要企业主体并同步改造软著、隐私政策与 App 开发者信息，详见[小米应用商店上架说明](store/xiaomi/README.md)。个人开发者路线已改为 [华为应用市场 Android 上架包](store/huawei/README.md)：v1.2.1 的 App、隐私政策、官网和软著均已同步为华为实名「陈名洋」，可直接用于华为 Android 应用提审（不需要移植鸿蒙），详见[华为上架说明](store/huawei/README.md)。

## 华为应用市场上架材料（Android 应用 · 个人开发者 陈名洋）

面向个人开发者陈名洋的华为版物料已整理在 [`store/huawei/`](store/huawei/README.md)。**华为个人开发者账号已注册并实名（开发者名称：陈名洋）；应用已提交审核，当前审核中（开发者反馈，2026-12-30）；尚无审核结果**。  
路线是**华为应用市场的 Android 应用区**，不需要为鸿蒙移植而改代码；v1.2.1 已将 App 内 About、隐私政策、官网、截图和软著统一为实名「陈名洋」，覆盖仍兼容安卓的华为设备（鸿蒙 4.x / 4.3 及以下、EMUI 等）。**不覆盖纯血鸿蒙 5 及以上（HarmonyOS NEXT）**——后者需要另行开发鸿蒙原生应用。

多商店顺序与个人软著办理建议见 [`store/README.md`](store/README.md)：华为审核期间，**先上酷安**（普通工具类通常不要求软著，以后台为准）；个人软著实名认证正在审核中，拿到证书后 **vivo 是首选下一站**（vivo/荣耀/OPPO/联想通常需要个人自有软著或认可电子版权）。**怎么申请软著**：操作步骤见[个人软著申请操作指南](store/xiaomi/copyright/申请操作指南.md)（中国版权保护中心官网注册、实名、逐字段填写、签章页、领证），申请信息对照表见[软著申请信息](store/xiaomi/copyright/01-软著申请信息.md)。

| 材料 | 位置 |
|---|---|
| 正式签名 APK v1.2.1（1,060,594 B；SHA-256 `C3908109…121E8A`） | [`dist/zhunchi-1.2.1.apk`](dist/zhunchi-1.2.1.apk) |
| 全方形应用图标 216×216（主上传）/ 1024×1024（备用） | [`store/huawei/icon-216.png`](store/huawei/icon-216.png) · [`store/huawei/icon-1024.png`](store/huawei/icon-1024.png) |
| 5 张 450×800 截图（主上传）/ 1080×1920 备用 | [`store/huawei/screenshots/`](store/huawei/screenshots/) · [`store/huawei/screenshots-hires/`](store/huawei/screenshots-hires/) |
| 华为版文案（17 字简介、534 字介绍、单机审核备注） | [`store/huawei/LISTING.md`](store/huawei/LISTING.md) |
| 提审步骤、个人实名、单机 APP 与常见驳回 | [`store/huawei/SUBMISSION_CHECKLIST.md`](store/huawei/SUBMISSION_CHECKLIST.md) |
| 物料生成脚本 | [`tools/make_huawei_store_assets.py`](tools/make_huawei_store_assets.py) |

华为 Android 要求与小米侧不同：图标应为 [全方形、无圆角、无透明的 216×216](store/huawei/icon-216.png)，截图主上传为 450×800、3–5 张；不能直接沿用小米的圆角 512 图标和 1080×1920 截图，因此已单独重做，并保留 1024 图标与 1080×1920 截图备用。单机应用提审可选择“单机 APP”，按华为审核 Checklist 无需 APP 备案；普通工具类应用软著当前非强制，仍建议后补。软著素材已更新为陈名洋 / V1.2.1。

## 酷安上架材料（个人开发者 · 软著审核期间先行）

面向个人开发者陈名洋的酷安版准备包在 [`store/coolapk/`](store/coolapk/README.md)。**当前状态：素材已备，待本人登录酷安、完成个人开发者认证并提交；尚未创建酷安应用、尚未提交审核**。酷安对普通工具类应用通常不强制软著（特殊类目/最终以 Coolapk 后台与审核为准），因此可在软著实名认证审核期间先推进；若后台硬性要求软著或备案，按实际要求处理，不编造证书号或备案号。

| 材料 | 位置 |
|---|---|
| 正式签名 APK v1.2.1（1,060,594 B；SHA-256 `C3908109…121E8A`） | [`dist/zhunchi-1.2.1.apk`](dist/zhunchi-1.2.1.apk) |
| 512×512 PNG 图标 | [`store/coolapk/icon-512.png`](store/coolapk/icon-512.png) |
| 5 张 1080×1920 截图（第 5 张显示开发者陈名洋） | [`store/coolapk/screenshots/`](store/coolapk/screenshots/) |
| 酷安版简介、完整介绍、标签、更新说明、单机与隐私说明 | [`store/coolapk/LISTING.md`](store/coolapk/LISTING.md) |
| 个人认证、创建应用、逐项填写与常见问题 | [`store/coolapk/SUBMISSION_CHECKLIST.md`](store/coolapk/SUBMISSION_CHECKLIST.md) |

具体流程：你本人打开 [酷安开发者中心](https://developer.coolapk.com/) 用手机验证码/账号登录 → 完成个人开发者认证 → 创建应用并填写 **准尺**、包名 `com.zhunchi.ruler`、版本 `1.2.1` → 上传 APK、图标和截图 → 填隐私政策 URL → 提交审核。不会的页面发我脱敏截图，我按实际界面带你填。

## 小米应用商店上架材料（个人通道当前不可用）

面向个人开发者陈名洋的 v1.2.1 素材已整理在 [`store/xiaomi/`](store/xiaomi/README.md)，但截至 2026-12-30，小米官方[《开发者账号注册标准》](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1731)明确“**小米应用商店暂不接受个人开发者账号申请**”。同时[《应用商店上架要求》](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1322)要求软著/ICP 等资质主体与开发者企业信息一致，隐私政策中的开发者信息也需与注册信息一致。因此：

- **当前按个人陈名洋准备的 v1.2.1 不能提交小米应用商店**，并未上架，也未取得软著/备案；App 内 About、隐私政策与官网写的是“个人开发者 陈名洋”。
- 现有图标、截图、介绍文案、源代码/说明书 PDF 可继续使用，也可用于官网直装或其他仍接受个人开发者的渠道。
- 若坚持上小米，需要先注册企业主体（有限公司最稳妥；个体工商户能否按企业开发者受理，现行官方页面未明确，须先向小米客服确认），再以该企业名义申请软著、更新 App/官网/隐私政策并重新出包。具体见[小米上架说明](store/xiaomi/README.md)。

| 材料 | 位置 |
|---|---|
| 正式签名 APK（1,060,594 B，同华为版） | [`dist/zhunchi-1.2.1.apk`](dist/zhunchi-1.2.1.apk) |
| 512×512 应用图标 | [`store/xiaomi/icon-512.png`](store/xiaomi/icon-512.png) |
| 5 张 1080×1920 商店截图（cm、mil、校准、翻转、隐私与开发者） | [`store/xiaomi/screenshots/`](store/xiaomi/screenshots/) |
| 应用名称、一句话简介、534 字介绍、8 个关键词、更新说明 | [`store/xiaomi/LISTING.md`](store/xiaomi/LISTING.md) |
| 提审步骤、资质说明、后台填写与常见驳回 | [`store/xiaomi/SUBMISSION_CHECKLIST.md`](store/xiaomi/SUBMISSION_CHECKLIST.md) |
| 个人软著申请：操作指南、申请信息草稿、60 页源代码 PDF（每页 50 行）、4 页纯文字说明书 PDF（每页≥30 行）、备用截图 | [`store/xiaomi/copyright/`](store/xiaomi/copyright/README.md) |
| 公网隐私政策（当前为个人陈名洋版本，2026-12-30.1；企业主体需同步改版） | <https://m-y-chen.github.io/zhunchi/privacy.html> |

**若要走小米，只能由你本人完成的前置事项**：确定并注册企业主体、完成企业开发者认证；以该企业为著作权人申请软著（或小米认可的电子版权认证）；按后台要求准备 ICP/APP 备案材料（本应用纯离线、无网络权限，按[备案指引](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1739)可能符合纯单机无需备案情形，但须经后台/客服确认，且不得填写虚假备案号）；最后以企业账号提交。个人身份无法提交小米应用商店；不打算注册企业主体的，可继续使用官网直装，或走已准备的[华为个人开发者路线](store/huawei/README.md)及其他对个人开放的渠道。

## 产品网页（官网）

**已上线：<https://m-y-chen.github.io/zhunchi/>** · 公开隐私政策：<https://m-y-chen.github.io/zhunchi/privacy.html>  
源码仓库：<https://github.com/M-Y-chen/zhunchi>

官网位于 [`site/`](site/)，已通过 GitHub Actions 发布到独立项目路径（不影响 LearnHarness 的 `m-y-chen.github.io` 主页）。它参考了 [m-y-chen.github.io](https://m-y-chen.github.io/) 的产品主页结构（固定导航、Hero、数据条、功能、实拍截图、下载与校验、隐私、FAQ），但使用准尺自己的深墨 + 朱砂橙 + 暖纸视觉，并额外加入了一个**可以真正校准和切换单位的网页版直尺**。

![准尺官网桌面端](docs/screenshots/website-desktop.png)

- **中 / EN 双语**：默认中文，右上角切换英文；`?lang=en` 可直接分享英文页面。
- **在线试尺**：Canvas 绘制；cm / mm / in / ft / mil；支持银行卡长边/短边与直尺 3 / 5 / 10 cm 参照，可拖动橙色端点、滑块、±1 px 微调，保存到浏览器 `localStorage`，并能在缩放或 DPR 变化后提示重新校准。网页版同样支持可拖动 A 起点、添加/删除 B 终点与实时距离读数；支持鼠标、触摸和键盘方向键，翻转时 A/B 随刻度镜像。
- **真实截图与灯箱**：8 张真实 App 实拍，其中首启隐私同意页与 About 的隐私/开发者信息已更新为 v1.2.1；筛选、灯箱放大、键盘操作、切换语言时同步翻译。
- **下载与校验**：站内自带同一份 `zhunchi-1.2.1.apk`，SHA-256 复制、Windows / macOS / Linux 校验方法、个人正式发布密钥签名说明与旧版调试签名卸载提示。
- **隐私政策独立页**：`privacy.html` 为无脚本、无远程资源的中英双语全文（10 个条款），包含版本 2026-12-30.1、开发者 陈名洋 / Chen Mingyang、联系邮箱、包名与公开 URL；首页隐私区与页脚均有入口。
- **隐私承诺一致**：本站不加载分析、第三方字体或 CDN；文案明确区分「无网络权限 / 无用户权限」与唯一一条 AndroidX 签名级内部权限。
- **自动部署**：自带 [`.github/workflows/pages.yml`](.github/workflows/pages.yml)；每次推送 `site/**` 到 `main` 都会自动重新发布 Pages。也支持本地预览或复制到个人站根目录。

本地预览：

```powershell
cd site
node serve.mjs          # http://127.0.0.1:4173/
npm test                # 46 个站点测试（ruler-core 19 + site-content 13 + privacy-policy 14）
```

截图与说明：[官网桌面端](docs/screenshots/website-desktop.png) · [在线试尺](docs/screenshots/website-demo.png) · [手机端](docs/screenshots/website-mobile.png) · 详细说明见 [`site/README.md`](site/README.md) 与 [`docs/WEBSITE_QA.md`](docs/WEBSITE_QA.md)。

> v1.2.1 官网已部署成功（Actions run #7，提交 `3cf71e8`），线上主页 56,236 B、隐私政策页 32,736 B，资源与 APK 1,060,594 B / SHA-256 均复核通过；页面通过浏览器自动化 **230 项**检查（78 项既有回归 + 152 项 A/B 标线与移动端专项），隐私政策页另做 320–1440 px 检查与桌面/移动 axe 扫描；axe-core 在 **14 个状态**下 **0 违规**。官网公开文案仍不展示单元测试数量、测试构建或 QA 报告；发布步骤、OG/canonical 与 APK 版本更新方法见 [`site/README.md`](site/README.md)，线上与本地验收细节见 [`docs/WEBSITE_QA.md`](docs/WEBSITE_QA.md)。

## 怎么用

### 0. 首次打开：先同意隐私政策

首次安装或清除应用数据后打开，会先看到「先了解隐私，再开始测量」页，直尺功能此时不可用。

1. 阅读摘要，可点「查看完整隐私政策」阅读十节全文；返回后仍停留在同意页。
2. 主动勾选「我已阅读并同意《准尺隐私政策》」后，「同意并继续」才会生效；未勾选时点击不会进入直尺。
3. 同意后只在本机保存政策版本 `2026-12-30.1`，之后冷启动不再重复询问；若未来政策版本更新，会再次展示同意页。
4. 点「不同意并退出」会直接退出应用，不写入同意版本；下次启动仍会看到同意页。

同意后随时可在右上角 ⓘ →「隐私与开发者」查看完整政策、开发者陈名洋与联系邮箱 `myaiwa@outlook.com`。公网版本：<https://m-y-chen.github.io/zhunchi/privacy.html>。

### 1. 先校准

同意隐私政策后首次进入直尺页，会看到「先校准，再测量」卡片；也可随时点顶部的「未校准 / 已校准」胶囊或底部「校准刻度」。

1. 选一个参照物（页面上方标签）：默认优先用**银行卡/身份证长边 85.60 mm**。竖屏放不下更长参照时，会自动提供放得下的选项，并提示「横屏可用更长参照」；旋转到横屏即可看到全部四种参照。
2. 把实物贴齐屏幕上的两条标线：深色线是起点，橙色线是可拖动的终点。例如选「银行卡长边」时，让卡片长边两端分别落在两条标线上。
3. 拖动橙色圆形把手，或点底部的「− / +」按 **1 px** 微调，直到两条标线与实物边缘完全重合。
4. 点「保存校准」，顶部状态变为「已校准」。

小技巧：

- 参照物越长，相对对位误差越小。横屏且屏幕放得下时，优先用**直尺 10 cm** 或**银行卡长边**。
- 校准后，About（右上角 ⓘ）会显示实际使用的 `px/mm`、`1 cm = ? px` 与参照物，便于记录或复核。
- 「重置」会把当前调整恢复为系统估算值（尚未保存前可随时退出）；About 里的「清除校准数据」会删除已保存的校准，恢复未校准状态。

### 2. 读数

- **直接读刻度**：竖屏标尺沿左侧纵向展开，横屏沿顶部横向展开。把物体边缘对齐刻度零点，读另一端落在哪一格。
- **A/B 双标线测距**：橙色 `A` 是起点标线，默认在刻度零点，也可以拖到量程内任意位置。点底部 **添加 B**，会在 A 之后 30 mm（或量程末端）放下深色 `B` 终点标线；拖动 A 或 B，底部会按当前单位实时显示两者距离，并附 `≈ mm` 换算（mm 单位下不重复显示）。
- **增删与顺序**：底部的同一个按钮在「添加 B / 删除 B」之间切换；删除 B 后再添加会从当前 A 重新放一条 30 mm 的 B。A 不能越过 B（A ≤ B），刻度本身固定不动。两条标线重叠时，A/B 标签会向两侧错开，仍可分别抓取；点击选中的标签或标线即可拖动。
- **翻转**：右上角翻转按钮把刻度零点换到另一端（竖屏：顶部 ↔ 底部；横屏：左侧 ↔ 右侧）。A/B 存储为相对刻度的毫米偏移，因此会随刻度一起镜像，A→B 读数保持不变。
- **辅助功能**：读屏会朗读当前 A→B 距离；在画布上还可通过自定义无障碍操作把 A/B 以 1 mm 为步长靠近或远离对方。
- **状态边界**：A/B 位置在当前会话、旋转屏幕、校准页往返和切到后台时保留；冷启动后回到 A = 0、未添加 B。校准与单位偏好仍会持久化。读取时要区分「系统估算」与「已校准」——未校准时读数条会标注「系统估算」。
- 屏幕的圆角、挖孔通过系统安全区避开，不影响刻度比例。测量时点「添加 B」或拖动标线会自动收起首次校准引导卡；顶栏的校准状态胶囊仍然可用。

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

3. A/B 标线保存为相对刻度零点的毫米偏移，绘制时走同一条 `positionPx = zeroPx ± offsetMm × pxPerMm`；读数取 `|B − A|` 后按当前单位换算。因此翻转只改变符号，不改变距离；改变单位只改变显示，不改变标线位置。

4. 未校准时使用系统 `xdpi / 25.4` 作为初始估算，并在界面明确标记「未校准 / 系统估算」。很多厂商的 `xdpi` 并不准确，所以**只把系统值当作起点，不当作精度承诺**。

### 已做的校验

- **纯函数单元测试**：72 个 JUnit 测试覆盖各单位刻度数量/层级/标签、边界容差、`pxPerMm` 换算与非法输入、参照物适配、A/B 标线的增删/钳制/距离与五种单位读数格式，以及隐私政策的版本、日期、开发者、公开 URL 与条款完整性，全部通过。其中刻度/校准/参照物 52 个，A/B 标线 16 个，隐私政策 4 个（详见[验证结果](#验证结果)）。
- **校准闭环**：在 Android 16 / API 36 模拟器（1080×2400、420 dpi）上实测了拖动、1 px 微调、切换参照、保存、旋转、冷启动后持久化、清除校准。
- **像素测量**：对校准后的截图做暗像素峰值检测，测量主刻度线间距，与 `px/mm × 10` 的理论值对照（见[验证结果](#验证结果)）。

### 精度边界（请如实看待）

- 这是一把**屏幕直尺**，不是计量级量具。误差主要来自：参照物本身是否准确、手指对位（±1 px 已经很小，但仍是误差）、屏幕玻璃/钢化膜造成的视差、显示像素排列和抗锯齿。
- 校准假设同一屏幕横向与纵向像素密度一致。几乎所有手机和平板都满足；若设备有异常非方形像素，本版本未做双轴校准。
- 屏幕被物理遮挡的部分（圆角、挖孔、屏下摄像头）不可见；应用通过安全区避开它们，零点在可见的橙色 `0` 线上，读数不依赖被遮挡的物理边缘。
- 屏幕切换、分辨率/显示大小改变、折叠屏内外屏切换后，应用会提示重新校准。若系统上报的物理参数没有变化而硬件实际变化，应用无法自动感知，此时请手动重新校准。
- 本仓库的自动化验证在模拟器完成；**没有在真实手机 + 真实银行卡/钢尺上做物理精度标定**。正式用于精密测量前，请在你的手机上重新校准，并用一把已知钢尺或卡片复核。
- 未校准状态下不保证精度；系统 `xdpi` 有时偏差明显。建议每次换设备后先校准，并优先用更长参照。

## 隐私与离线

- **先同意再使用**：首次启动由隐私同意门禁拦截；必须主动勾选并确认才能进入直尺，「不同意并退出」不会授予同意。
- **同意版本本地保存**：只记录 `privacy_consent_version`（当前 `2026-12-30`）；政策版本升级后需重新同意。
- **完整政策两处可达**：同意页与 About →「隐私与开发者」均可打开 App 内十节全文；官网提供无脚本双语全文 <https://m-y-chen.github.io/zhunchi/privacy.html>。
- **开发者信息**：开发者陈名洋，联系邮箱 `myaiwa@outlook.com`；无账号系统，也不收集账号或联系方式。
- 没有统计 SDK、崩溃上报 SDK、推送 SDK、账号系统或网络请求代码。
- Manifest 未声明 `INTERNET` 或任何用户权限。唯一一条自动合并的权限是 AndroidX 的签名级内部权限 `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`（仅用于系统动态接收器的安全隔离，不向用户申请，也不涉及网络或数据收集）。
- 校准值、单位偏好与隐私同意版本只保存在应用私有 `SharedPreferences`（`zhunchi_prefs`）；A/B 标线位置不落盘。
- `android:allowBackup="false"`：不参与系统自动备份/恢复。
- 应用可完全离线使用；首次启动后不再需要任何网络。
- 可在 About 中一键「清除校准数据」；校准、单位偏好与同意版本各自独立，清除校准不会撤销已给的隐私同意。

## 截图

| A/B 双标线 · 3.00 cm 读数（竖屏） | 实物校准 | A/B 双标线 · 横屏 |
|---|---|---|
| ![A/B 标线竖屏](docs/screenshots/markers-portrait.png) | ![校准页](docs/screenshots/calibration-card-portrait.png) | ![A/B 标线横屏](docs/screenshots/markers-landscape.png) |

| 英制 1/16 英寸 | 密尔 10 mil | 关于与精度说明 |
|---|---|---|
| ![英寸](docs/screenshots/unit-inch-portrait.png) | ![密尔](docs/screenshots/unit-mil-portrait.png) | ![关于](docs/screenshots/about.png) |

重叠时标签错开、翻转镜像与校准后保留标线的实拍见 [`android-markers-fanned-tags.png`](docs/screenshots/android-markers-fanned-tags.png)、[`android-markers-flipped.png`](docs/screenshots/android-markers-flipped.png) 与 [`android-markers-qa-calibrated.png`](docs/screenshots/android-markers-qa-calibrated.png)。

首启隐私同意、App 内完整政策与 About 开发者信息：[`android-consent-gate.png`](docs/screenshots/android-consent-gate.png)、[`android-privacy-policy.png`](docs/screenshots/android-privacy-policy.png)、[`android-about-developer.png`](docs/screenshots/android-about-developer.png)；官网页面的桌面/移动实拍见 [`privacy-policy.png`](docs/screenshots/privacy-policy.png)、[`privacy-policy-mobile.png`](docs/screenshots/privacy-policy-mobile.png)。

## 验证结果

> 详细报告：[docs/QA_MARKERS.md](docs/QA_MARKERS.md)（v1.2.1：开发者实名同步、隐私合规 50 项 + A/B 标线 57 项 release 端到端、签名权限、截图与边界）；[docs/WEBSITE_QA.md](docs/WEBSITE_QA.md)（官网 46 个站点测试、230 项浏览器检查、14 个 axe 状态与线上复核）；[docs/QA_REPORT.md](docs/QA_REPORT.md)（包含 v1.2.1 当前交付摘要与 v1.0.0 刻度/校准历史基线：逐步坐标、截图清单、异常排查与原始产物路径）。

### 自动化单元测试

```text
> Task :app:testDebugUnitTest
72 tests, 0 failures, 0 errors, 0 skipped
```

| 测试类 | 用例数 | 内容 |
|---|---|---|
| `RulerEngineTest` | 15 | 五种单位完整刻度序列、标签、层级 |
| `RulerEngineBoundaryTest` | 14 | 边界/容差、无重复无越界、长量程 |
| `CalibrationMathTest` | 12 | 默认比例、span/scale 互逆、非法输入、钳制 |
| `RulerUnitTest` | 5 | 单位枚举与 `fromKey` |
| `CalibrationReferenceTest` | 6 | 参照物尺寸、适配判断、偏好顺序 |
| `MarkerMathTest` | 16 | A/B 增删默认值、A≤B 与量程钳制、非法输入、距离、五种单位读数格式与 Locale 无关性 |
| `PrivacyPolicyTest` | 4 | 隐私政策版本/日期、开发者与联系邮箱、公开 URL、十条条款与摘要完整性 |

### 模拟器端到端（release APK）

#### v1.2.1 · 开发者实名同步、隐私合规与 A/B 标线（当前 release）

```text
设备：Android 16 / API 36，x86_64，1080×2400，420 dpi（独立 AVD zhunchi_qa）
包名：com.zhunchi.ruler；版本：1.2.1（versionCode 5）；minSdk 26 / targetSdk 36
APK：1,060,594 字节；SHA-256 C3908109C9E262F9B313DA1B3C27700E64F8728FF3E8EC012C89FC18AA121E8A
签名：沿用 v1.2.0 起的正式发布密钥（证书主题 CN=cmy, OU=Zhunchi, O=cmy, C=CN；历史密钥标识，不随开发者实名更换）；证书 SHA-256 8DEFCDDA…D7D118
```

**结论：通过。** 正式签名 release 上，隐私与开发者合规脚本 **50/50** 通过，A/B 标线脚本（含首启同意引导）**57/57** 通过；无崩溃、无 ANR。复跑脚本：[`tools/qa/compliance.mjs`](tools/qa/compliance.mjs)、[`tools/qa/markers.mjs`](tools/qa/markers.mjs)；原始输出：[`docs/qa/android-compliance-release.txt`](docs/qa/android-compliance-release.txt)、[`docs/qa/android-markers-release.txt`](docs/qa/android-markers-release.txt)；完整说明见 [`docs/QA_MARKERS.md`](docs/QA_MARKERS.md)。

- **首启同意门禁**：清空数据后先显示「先了解隐私，再开始测量」，直尺不可用；必须主动勾选同意项，「同意并继续」才生效；未勾选点击不会进入直尺。系统 BACK 与点击页外都不会授予同意。
- **完整政策与返回**：同意页和 About →「隐私与开发者」都能打开十节全文，含开发者陈名洋、邮箱 `myaiwa@outlook.com`、版本 `2026-12-30.1`、公开 URL；返回后分别回到同意页或直尺。
- **同意持久化**：同意后本机仅写入 `privacy_consent_version=2026-12-30.1`，冷启动跳过同意页；政策版本变化会重新要求同意。v1.2.0 的旧同意版本 `2026-12-30` 升级后会重新展示同意页。
- **拒绝并退出**：未同意时点「不同意并退出」直接退出，不进入直尺；再次启动仍显示同意页。
- **About**：显示版本 `1.2.1`、「隐私与开发者」、开发者 `陈名洋`、邮箱与「查看完整隐私政策 →」入口。
- **A/B 标线回归**：首启同意后添加 B 得 `3.00 cm / ≈ 30.0 mm`；拖动 B 实测 `4.73 cm`、拖动 A 实测 `3.53 cm`；A 拖过 B 被钳制到 `0.00 cm`，标签扇形错开后仍可单独抓取 A（`0.30 cm`）；删除 B 后语义清空，重新添加恢复 30 mm 跨度；mm/in/mil/ft/cm 读数与翻转、旋转、校准往返、冷启动复位均通过。
- **签名与权限**：`apksigner verify --print-certs` 为非调试证书（主题 `CN=cmy`，历史密钥标识；应用内开发者已为陈名洋）；`aapt2 dump permissions` 仅有 AndroidX 签名级内部权限，无 `INTERNET` 或任何用户权限。
- **构建**：`assembleDebug`、`assembleRelease`、`testDebugUnitTest`、`lintDebug` 均成功；release 经 R8 压缩与资源裁剪；`lintDebug` 为 0 errors、16 warnings（非阻断）。

> 历史说明：v1.1.1 的 A/B 标线首次验收为 release 55/55 通过，但该版本使用调试证书签名，已被取代；v1.1.1 及更早 APK 无法覆盖安装到 v1.2.x，需先卸载。v1.2.0 的 App 内开发者名为 cmy；v1.2.1 升级为陈名洋并同步隐私政策、官网与软著。当前验收以 v1.2.1 的 50 + 57 项、JUnit 72 项和官网记录为准。

#### v1.0.0 基线：校准、持久化、像素间距

以下为 v1.0.0 的原始基线记录；刻度与校准代码在 v1.1.x 中未改动，A/B 标线只在其上增加了一层移动标线与读数。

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
- `lintDebug`：0 errors（16 条 warning 为版本提示、图标密度、资源精简、`allowBackup` 弃用提示等非阻断项）。
- Release 经过 R8 压缩与资源裁剪，未启用 `debuggable`；v1.2.1 交付包已用个人正式发布密钥签名并通过 `apksigner verify`，不是调试证书。

## 开发与构建

### 技术栈

- Kotlin 2.2.21、Jetpack Compose（BOM 2025.11.01：Compose UI 1.9.5 / Material 3 1.4.0）、AndroidX Activity Compose 1.11.0、Lifecycle 2.9.4
- Android Gradle Plugin 8.13.2、Gradle 8.14.3、JDK 17
- `compileSdk = 36`、`targetSdk = 36`、`minSdk = 26`
- 无第三方 UI 库、无网络库

### 本机构建

前置条件：

- JDK 17（设置 `JAVA_HOME`）
- Android SDK Platform 36 与 Build-Tools 36.0.0（设置 `ANDROID_HOME`，或在仓库根目录创建 `local.properties`，内容形如 `sdk.dir=/path/to/android-sdk`）
- 首次使用 Gradle Wrapper 时需要联网下载 Gradle 8.14.3 与依赖

> 为适配国内网络，`gradle/wrapper/gradle-wrapper.properties` 默认从腾讯云镜像下载 Gradle 8.14.3，并使用官方 SHA-256 校验（`bd7110…3531`）。如果想改用官方源，把 `distributionUrl` 改回 `https\://services.gradle.org/distributions/gradle-8.14.3-bin.zip` 即可；也可以直接使用本机已安装的 Gradle 8.14.3。

```powershell
.\gradlew.bat testDebugUnitTest      # 72 个单元测试
.\gradlew.bat assembleDebug          # debug APK（包名带 .debug 后缀）
.\gradlew.bat assembleRelease        # release APK
.\gradlew.bat lintDebug              # Android Lint
```

生成物：

- Debug：`app/build/outputs/apk/debug/app-debug.apk`，包名 `com.zhunchi.ruler.debug`
- Release：`app/build/outputs/apk/release/app-release.apk`，包名 `com.zhunchi.ruler`

### 发布签名

v1.2.0 起使用同一把个人正式发布密钥签名（证书主题 CN=cmy，为历史密钥标识；v1.2.1 的应用开发者为实名陈名洋，不更换密钥）；证书信息、密钥备份与轮换注意事项见 [`keystore/README.md`](keystore/README.md)。发布密钥与签名配置**不在仓库中**：`keystore/zhunchi-release.jks` 与根目录 `keystore.properties` 均已被 `.gitignore` 排除，请离线备份，不要提交、上传网盘或外发。

如需在另一台构建机上重建，可使用仓库里的 [`keystore.properties.example`](keystore.properties.example) 作为模板（**已有发布密钥时必须继续使用原密钥**；只有全新生成时才用下面的命令）：

```powershell
keytool -genkeypair -v -keystore keystore/zhunchi-release.jks -alias zhunchi `
  -keyalg RSA -keysize 4096 -validity 10000
Copy-Item keystore.properties.example keystore.properties
# 编辑 keystore.properties 填入 storeFile / storePassword / keyAlias / keyPassword
.\gradlew.bat assembleRelease
```

`assembleRelease` 会读取 `keystore.properties` 中的 `storeFile`、`storePassword`、`keyAlias`、`keyPassword` 并使用其中指定的 keystore；**任何一项缺失都会报错，且不会再回退到 debug 签名**。若整个 `keystore.properties` 不存在，release 构建产出未签名包，避免把调试签名的包误当正式包上传。

> v1.1.1 及更早的 APK 用调试证书签名，与 v1.2.x 正式签名不一致：手机上如装过旧版，必须先卸载再安装 v1.2.1；这也意味着旧版调试包无法通过覆盖安装升级。v1.2.0 与 v1.2.1 使用同一正式密钥，可覆盖升级。发布密钥一旦丢失，已上架应用将无法以同一签名更新，请务必按 [`keystore/README.md`](keystore/README.md) 完成至少两份离线备份。

### 项目结构

```text
app/src/main/java/com/zhunchi/ruler/
├── MainActivity.kt              # 入口：edge-to-edge、常亮、Compose 内容
├── RulerViewModel.kt            # 单位/校准状态与持久化
├── core/
│   ├── RulerEngine.kt           # 单位定义 + 刻度生成（纯 Kotlin，不依赖 Android）
│   ├── CalibrationMath.kt       # px/mm 与 span 的换算、合法范围
│   └── MarkerMath.kt            # A/B 标线钳制、增删默认值、距离与单位读数（纯 Kotlin）
├── data/
│   ├── DisplayInfo.kt           # 物理分辨率/DPI 与屏幕签名
│   ├── CalibrationStore.kt      # SharedPreferences 存储（校准、单位、隐私同意版本）
│   ├── PrivacyPolicy.kt         # 隐私政策单一来源：版本、日期、开发者、十条条款
│   └── CalibrationReference.kt  # 银行卡/直尺参照物及适配判断
└── ui/
    ├── RulerApp.kt              # 首启隐私门禁、页面切换、A/B 状态、保存提示、About
    ├── RulerScreen.kt           # 直尺页（顶栏、标线状态与钳制、工作区、单位坞）
    ├── RulerCanvas.kt           # 标尺与 A/B 标线绘制、手势命中、无障碍自定义操作
    ├── MarkerControls.kt        # A→B 读数条与添加/删除 B 按钮
    ├── CalibrationScreen.kt     # 校准页（拖动把手、微调、参照选择）
    ├── PrivacyScreens.kt        # 首次隐私同意页 + App 内十节隐私政策页
    ├── AboutSheet.kt            # 关于、单位说明、当前校准、隐私与开发者信息
    ├── UnitCopy.kt              # 单位中文说明
    ├── components/              # 自绘图标、按钮、品牌标
    └── theme/                   # 配色与纸张背景
app/src/test/java/...            # 72 个 JUnit 测试（含 PrivacyPolicyTest）
tools/qa/compliance.mjs          # 隐私同意、政策、About、开发者与签名合规端到端
tools/qa/markers.mjs             # A/B 标线端到端（含首启同意引导）
tools/qa/                        # 模拟器 + adb QA 脚本、报告、截图/XML 产物
tools/make_copyright_pack.py     # 生成软著源代码/说明书 PDF（需 reportlab 与本机中文字体）
tools/make_store_icon.py         # 生成 512×512 小米商店图标
tools/make_huawei_store_assets.py # 生成华为 Android 版 216/1024 图标与 450×800 截图
site/                            # 可部署的产品官网（含 privacy.html、网页版直尺、内置 APK 与测试）
store/huawei/                    # 华为 Android 上架包：全方形图标、450×800 截图、17 字简介、提审清单
store/coolapk/                   # 酷安上架包：512 图标、1080×1920 截图、文案、个人认证与提审清单
store/xiaomi/                    # 小米上架包：图标、5 张 1080×1920 截图、文案、提审清单、软著素材
store/README.md                  # 个人开发者多商店路线图、软著前置与建议顺序
keystore/README.md               # 发布密钥证书信息、备份与构建说明（私钥不在仓库）
.github/workflows/pages.yml      # GitHub Pages 自动部署工作流
dist/zhunchi-1.2.1.apk           # 当前正式签名 release APK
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
- A/B 测距目前只有「一条起点 + 一条终点」两个标线，不支持多点连续测距或保存历史；标线位置不参与冷启动持久化（校准、单位仍持久化），且 A ≤ B 不提供反向交叉。
- A/B 的物理精度仍取决于屏幕校准、手指对位和参照物；它读的是标线间的物理距离，不会自动识别物体边缘。网页版同样只是体验工具。
- 若未来需要：1/32 与 1/64 英寸、双轴独立校准、校准历史记录、量角器/水平仪、真实 AR 标定等。
- 已校准后重新进入校准页时，参照物会重新从当前屏幕放得下的首选开始（通常为银行卡长边），已保存的 px/mm 会代入；About 中「参照」描述的是最近一次保存的校准。若想更新参照记录，重新选择并保存即可。
- 未校准状态下选择的「先用估算」会在旋转和页面往返中保持，但冷启动后会再次显示校准引导（有意提醒尚未校准）。
- **上架状态**：小米应用商店目前不接受个人开发者账号，当前按个人陈名洋准备的版本不能提交；尚未上架，软著证书与 APP 备案号亦未取得。若走小米需先注册企业主体，并以企业名义重做软著、隐私政策与 App 开发者信息后再提交；项目中的商店素材仅用于准备，不代替官方证书或平台审核结果。商店规则和后台字段可能变化，提交时请以官方页面为准。
- **华为上架状态**：v1.2.1 已把 App、隐私政策、官网与软著统一为华为实名「陈名洋」；华为个人开发者账号已注册并实名（开发者名称：陈名洋），**应用已提交审核，当前审核中（开发者反馈，2026-12-30），尚无审核结果**。华为 Android 应用版物料（216 图标、450×800 截图、17 字简介与提审清单）已备齐，见 [`store/huawei/`](store/huawei/README.md)。本路线只覆盖仍兼容 Android 的华为设备，**纯血鸿蒙 5 及以上（HarmonyOS NEXT）不运行 APK**，需另做鸿蒙原生版；普通应用软著当前非强制、纯单机可免 APP 备案，最终以华为后台审核为准。
- **真实设备**：v1.2.1 自动化验收在 Android 16 模拟器（独立 AVD `zhunchi_qa`，1080×2400 / 420 dpi）完成（物理精度基线见 v1.0.0 报告）；没有在真实华为/小米手机 + 实物的组合上验证，首次提交前建议实机复核首启同意、隐私页、校准与 A/B 标线。

## 许可与使用

本仓库为你的个人项目从零搭建，未附加开源许可证；在发布或分发前请按你的需要补充许可证与署名。APK 内未使用任何第三方统计、推送或闭源 SDK。
