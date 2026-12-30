# 准尺 · 华为应用市场上架清单（Android 应用 · 个人开发者 cmy）

> 本清单按 2026-12-30 可查的华为公开文档与开发者问答整理；平台字段、素材规格和审核政策可能调整，提交时以 AppGallery Connect 实际页面与审核意见为准。  
> **路线**：华为应用市场的 **Android 应用** 区；**不需要公司/营业执照**，个人开发者实名即可。若实名就是 cmy，可直接使用现有 APK；若实名不同，需先改 App/隐私/官网并重新出包（见下）。  
> **覆盖范围**：仍兼容 Android APK 的华为设备（鸿蒙 4.x / 4.3 及以下、EMUI 等）；**纯血鸿蒙 5 及以上（HarmonyOS NEXT）不运行 APK，不在本次范围**。
> **开发者实名**：华为个人开发者对外展示本人实名，不能使用 cmy 这类昵称。当前 App/隐私政策/官网写的是 cmy；若你的实名不是 cmy，**必须先改 App、隐私政策与官网并重新出包**，不能直接上传现有 APK。详见 [`README.md`](README.md#先确认华为个人开发者显示实名重要)。

官方参考：

- [应用文件要求（Android 应用：图标 216×216、截图 3–5 张 450×800/800×450）](https://developer.huawei.com/consumer/cn/doc/AppGallery-connect-References/agcapi-file-requirement-0000001158365071)
- [应用审核 Checklist（单机应用无需 APP 备案）](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50170)
- [应用审核指南（APK 属于 Android 应用）](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50104)
- [华为开发者问答：个人普通应用如何上架、17 字简介与 8000 字介绍等](https://developer.huawei.com/consumer/cn/forum/topic/0203230677466090518?fid=0101271690375130218)
- [华为开发者问答：个人单机应用无需备案、普通应用软著非必须（客服答复，2025-11-21）](https://developer.huawei.com/consumer/cn/forum/topic/0214199080938383376?fid=0109140870620153026)
- [上架检测 FAQ：应用图标不要自行裁圆角、不要透明内边距](https://developer.huawei.com/consumer/cn/forum/topic/0203209383550841435?fid=0102104600515103427)

## 0. 已经准备好的东西

| 项目 | 状态 / 文件 |
|---|---|
| 正式发布 APK | [`dist/zhunchi-1.2.0.apk`](../../dist/zhunchi-1.2.0.apk)（1,060,594 B；SHA-256 `718B4C19…6169D4`） |
| 发布签名 | 个人正式发布密钥；证书 `CN=cmy`；APK Signature Scheme v2；**不要上传 debug 包** |
| 应用名称 / 包名 | 准尺 / `com.zhunchi.ruler` |
| 版本 | 1.2.0（versionCode 4）；minSdk 26 / targetSdk 36 |
| 开发者信息 | 当前 App 内为 cmy（个人开发者）；邮箱 myaiwa@outlook.com。**须与华为实名一致**；若实名不是 cmy，需先改 App/隐私政策/官网并重新出包 |
| 首启隐私同意 / App 内政策 | 已实现：全屏同意页，主动勾选后“同意并继续”；不同意可退出；完整十节政策；同意版本存本机 |
| 公网隐私政策 | <https://m-y-chen.github.io/zhunchi/privacy.html>（页面在线、无脚本、中英双语） |
| 权限 | 无 `INTERNET`、无任何用户权限；仅 AndroidX 签名级内部权限 `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` |
| 应用图标 | [`icon-216.png`](icon-216.png)（主上传，全方形无圆角）；[`icon-1024.png`](icon-1024.png)（备用） |
| 应用截图 | [`screenshots/`](screenshots/) 5 张 450×800 PNG；[`screenshots-hires/`](screenshots-hires/) 为 1080×1920 备用 |
| 文案 | [`LISTING.md`](LISTING.md)（17 字简介、534 字介绍、关键词、更新说明、单机说明、隐私填写参考） |
| 软著 | 尚未取得；按华为客服公开答复，普通应用当前非必须；建议后补，个人 cmy 素材见 [`../xiaomi/copyright/`](../xiaomi/copyright/README.md) |
| 测试账号 | 不需要（无账号、无登录） |

## 1. 需要你本人完成的前置事项

- [ ] 注册/登录[华为开发者联盟](https://developer.huawei.com/consumer/cn/)账号，选择**个人开发者**并完成实名认证（身份证等按华为要求；不需要营业执照）。
- [ ] **先确认实名与 App 一致**：华为个人开发者对外的开发者/供应商名称为本人实名，不是昵称；当前 App/隐私/官网为 cmy。**如果实名不是 cmy，先停下来，按 README 更新 App/隐私/官网并重新出包（同一发布密钥）后再继续**。
- [ ] 开发者显示名称以华为账号实名为准（个人开发者通常显示本人实名，不是 cmy 这类昵称）；联系邮箱填 **myaiwa@outlook.com**；若后台要求填写真实姓名/地址/电话，按本人真实信息填写。若实名不是 cmy，先按 README 同步 App/隐私/官网后再继续。
- [ ] 确认进入 **Android 应用** 通道，不是 HarmonyOS 应用通道；本次不制作鸿蒙原生包。
- [ ] 保持公网隐私政策 URL 可访问；确认隐私页中的开发者 cmy、邮箱、版本 2026-12-30、十条政策与 App 内一致。
- [ ] 备份发布密钥（见 [`../../keystore/README.md`](../../keystore/README.md)）；若实名就是 cmy，本次不需要重新签名或重新生成 APK；若实名不同，App 改版后仍需用同一把发布密钥重新构建签名。
- [ ] 如后台要求软著或其他资质（普通应用当前非必须），先用个人 cmy 名义办理并上传；不要编造、借用或买资质。

## 2. 提交前本地检查（当前 APK 已通过，可复跑）

```powershell
# 1) 校验当前 release APK（应为 1,060,594 B；SHA-256 718b4c19…6169d4）
certutil -hashfile dist\zhunchi-1.2.0.apk SHA256

# 2) 包名、版本、签名、权限
$env:JAVA_HOME = 'F:\Study\toolchains\jdk-17.0.2'
F:\Study\toolchains\android-sdk\build-tools\36.0.0\apksigner.bat verify --print-certs dist\zhunchi-1.2.0.apk
F:\Study\toolchains\android-sdk\build-tools\36.0.0\aapt2.exe dump badging dist\zhunchi-1.2.0.apk
F:\Study\toolchains\android-sdk\build-tools\36.0.0\aapt2.exe dump permissions dist\zhunchi-1.2.0.apk

# 3) 线上隐私政策（应为 200）
curl.exe -sI https://m-y-chen.github.io/zhunchi/privacy.html

# 4) 重新生成华为版图标/截图（可选；当前文件已生成）
python tools\make_huawei_store_assets.py
```

- [x] APK：1,060,594 B；`package com.zhunchi.ruler`；versionCode 4 / versionName 1.2.0；`application-label:'准尺'`；minSdk 26 / targetSdk 36。
- [x] 签名：`CN=cmy, OU=Zhunchi, O=cmy, C=CN`，非 Android Debug 证书；`apksigner verify` 通过。
- [x] 权限：仅 `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`；无 `INTERNET`、无用户权限。
- [x] 华为版图标：216×216 PNG，全方形橙底、无圆角、无透明像素；另有 1024×1024 备用。
- [x] 华为版截图：5 张 450×800 PNG（官方 Android 要求 3–5 张、每张 ≤2 MB）；1080×1920 原图在 `screenshots-hires/` 备用。
- [x] 文案：一句话 17 字；介绍 534 字（华为上限按开发者问答整理为 17 字 / 8000 字，实际以后台字段为准）。
- [x] 当前 release 技术验证：JUnit 72/72；合规 50/50；A/B 标线 57/57；Lint 0 errors；官网 46/46、浏览器 230/230、axe 14 状态 0 违规。

## 3. 华为 AppGallery Connect 提审步骤

> 以下以 Android 应用为例；不同账号/时间的后台菜单名可能略有不同，以实际页面为准。

1. 用个人开发者账号登录 AppGallery Connect（由[华为开发者联盟](https://developer.huawei.com/consumer/cn/)进入），确认已完成实名。
2. 创建应用：
   - 平台/类型选 **Android 应用**（不是 HarmonyOS 应用）；
   - 应用名称 **准尺**；包名 **com.zhunchi.ruler**（必须与 APK 完全一致）；
   - 设备选手机；分类选工具/实用工具；如可选，发布地区按实际选择（中国大陆）。
3. 上传 APK：选择 `dist/zhunchi-1.2.0.apk`；等待解析，核对包名、versionCode 4、versionName 1.2.0、签名与权限。**不要上传 debug APK**。
4. 应用基础信息（用 [`LISTING.md`](LISTING.md)）：
   - 应用一句话简介：`可实物校准、自动读数的离线屏幕直尺`（17 字）；
   - 应用介绍：复制 534 字版；
   - 应用图标：上传 `icon-216.png`；如果页面要求 1024，使用 `icon-1024.png`；
   - 应用截图：按顺序上传 `screenshots/` 5 张 450×800；如果页面要求 1080×1920，使用 `screenshots-hires/`；
   - 开发者名称：华为实名（个人账号通常显示实名，不一定是 cmy；若实名不同，必须先完成 App/隐私/官网名称同步）；客服/联系邮箱 myaiwa@outlook.com；分类工具/实用工具；免费。
5. 隐私、权限与合规：
   - 隐私政策 URL：`https://m-y-chen.github.io/zhunchi/privacy.html`；
   - 是否收集个人信息：否；数据仅本机；
   - 是否申请权限：否（仅内部签名权限；按实际解析填写）；
   - 广告：否；账号：无；测试账号：无需；
   - 年龄分级/内容分级：按工具类、无受限内容如实填写（以后台问卷为准）；
   - 应用内隐私同意：已实现首启主动同意与完整政策；如需补充证明，可附[首启同意截图](../../docs/screenshots/android-consent-gate.png) 与[App 内政策截图](../../docs/screenshots/android-privacy-policy.png)（不占商店 5 张截图名额）。
6. 备案信息：选择“**您的APP为单机APP**”（单机应用无需 APP 备案）。若页面没有该选项或仍要求备案材料，先联系华为客服说明纯离线单机情况；**不要填写虚假备案号**。
7. 资质：普通工具应用当前软著非必须；如页面允许跳过则先提交审核；如审核要求补充，使用个人 cmy 软著/电子版权申请（素材在 [`../xiaomi/copyright/`](../xiaomi/copyright/README.md)）。无需企业营业执照。
8. 提交审核；留意 AGC 消息与邮箱。若被驳回，按审核意见修改后重新提交；不要反复盲提。

## 4. 审核常见驳回点与应对

| 可能的驳回/问题 | 处理 |
|---|---|
| 图标不是 216×216 / 有透明圆角 / 自己切了圆角 / 图标与安装后不一致 | 使用 `icon-216.png`（或后台上传页明确要求 1024 时用 `icon-1024.png`）；全方形、无圆角；与当前自适应图标同一设计 |
| 截图尺寸/比例/数量不符 | 主上传 `screenshots/` 5 张 450×800；若页面要求更大用 `screenshots-hires/` 1080×1920；不要混用两种尺寸 |
| 一句话简介超长 | 使用 17 字版：`可实物校准、自动读数的离线屏幕直尺` |
| 应用名称/包名/版本与 APK 不一致 | 名称“准尺”、包名 `com.zhunchi.ruler`、版本 1.2.0（4）；上传前用 aapt2 复核 |
| 使用 debug 包或签名校验失败 | 上传 `dist/zhunchi-1.2.0.apk`（正式发布密钥）；不要上传 `app-debug.apk` |
| App 内 About/隐私政策写 cmy，但华为个人账号实名不是 cmy | 提交前先统一开发者名称：改 App 内 About、App 内政策、官网隐私页/首页相关文案，递增 versionCode 重新出包、重跑 QA、更新官网与第 5 张截图/软著/商店文案；不能只改商店字段 |
| 隐私政策打不开 / 与 App 内不一致 | 确认公网 `privacy.html` 200；开发者名称（实名或 cmy）、邮箱、版本 2026-12-30、十条政策与 App 内一致 |
| 未提供隐私同意 / 默认同意 / 未同意即进入测量 | 已有首启全屏同意页与主动勾选；不同意可退出；未经同意不进入直尺；可在审核备注附说明 |
| 声明了“单机 APP”却被认为存在联网 | 当前 Manifest 无 `INTERNET` 权限；App 无联网 SDK；隐私页 URL 仅文本展示；可在审核备注粘贴 [`LISTING.md`](LISTING.md#6-单机应用说明可复制到审核备注)的单机说明 |
| 要求 APP 备案 / ICP 证明 | 纯单机按华为审核 Checklist 可免备案；选择“您的APP为单机APP”；如仍被要求，联系客服说明并按其指引提供真实材料，不要编造 |
| 要求软著或版权证明 | 普通应用当前非必须；若被要求，用个人 cmy 名义申请软著/电子版权后补交（素材包可复用） |
| 应用功能过于简单 / 截图与实际功能不符 | 强调实物校准 + 物理像素刻度 + A/B 双标线 + 五种单位；截图来自当前 release，勿使用旧版或 web 页面截图 |
| 在纯血鸿蒙 5+ 搜不到/装不上 | 这是 Android APK 路线的预期边界，不是本包上传错误；如要覆盖纯血鸿蒙，需另做鸿蒙原生应用 |

## 5. 审核通过后

- [ ] 在真实且兼容安卓的华为设备上安装一次 v1.2.0，核对首启隐私同意、完整政策、校准、A/B 标线、旋转、翻转、卸载重装。
- [ ] 保留 `keystore/zhunchi-release.jks` 与 `keystore.properties` 的离线备份；后续版本沿用同一签名与包名，递增 `versionCode`。
- [ ] 每次发版重新跑：JUnit、Lint、release 构建、合规 50 项、标线 57 项、站点测试与浏览器 QA；同步更新截图与软著/隐私版本（如有变化）。
- [ ] 保持官网隐私政策 URL 长期可访问；如未来加入联网、账号、云同步、统计、广告或推送，必须重新评估备案、隐私政策与同意流程。
- [ ] 建议补办个人软著，便于以后投 vivo/荣耀等；若未来要做纯血鸿蒙，单独立项开发鸿蒙原生版。

## 6. 本次未完成 / 边界

- **华为开发者账号尚未注册/实名，应用尚未提交审核**；需要你本人完成账号注册、实名、填写资料和点击提交。
- **开发者实名一致性待你确认**：华为个人账号显示本人实名；当前 App/隐私/官网为 cmy。**若实名不是 cmy，当前 APK 不能直接使用**，需先同步改 App/隐私/官网并重新出包；若你不想公开真实姓名，个人华为路线可能不适合，需另选渠道或企业主体。
- **纯血鸿蒙 5 及以上不覆盖**：本次只上 Android APK 应用；没有开发 HAP/APP 鸿蒙原生包。
- **软著证书/APP 备案号尚未取得**：华为普通工具应用当前软著非必须、纯单机可免备案；以后台实际审核为准。若未来做联网功能或投其他渠道，需再办。
- **未在真实华为手机上验证**：现有技术 QA 在 Android 16 模拟器完成；提交前建议在兼容安卓的华为真机复核。
- **素材/字段存在版本差异**：华为 Android 文件要求与部分 HarmonyOS 入口的图表（如 216 vs 1024、450×800 vs 1080×1920）不同；本包主上传按 Android 文件要求，并备有高分辨率/大图标备用。以后台上传页的实际提示为准。
- 不要用“借营业执照/买账号/PS 资质/代上架”等方式绕过主体要求；华为这条个人路线不需要这些。
