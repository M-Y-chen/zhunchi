# 准尺 · 华为应用市场上架清单（Android 应用 · 个人开发者 陈名洋）

> 本清单按 2026-12-30 可查的华为公开文档与开发者问答整理；平台字段、素材规格和审核政策可能调整，提交时以 AppGallery Connect 实际页面与审核意见为准。  
> **路线**：华为应用市场的 **Android 应用** 区；个人开发者，不需要公司/营业执照。**版本 v1.2.1（versionCode 5）**，开发者已由 cmy 更名为实名 **陈名洋**，App/隐私/官网/软著/商店素材均已同步。  
> **覆盖范围**：仍兼容 Android APK 的华为设备（鸿蒙 4.x / 4.3 及以下、EMUI 等）；**纯血鸿蒙 5 及以上（HarmonyOS NEXT）不运行 APK，不在本次范围**。  
> **当前进度**：华为个人开发者账号已注册并实名（开发者名称：陈名洋）；**应用已提交审核，当前审核中（开发者反馈，2026-12-30），尚无审核结果**。第 3 节保留作复审/更新参考，不要对同一版本重复提交。

官方参考：

- [应用文件要求（Android 应用：图标 216×216、截图 3–5 张 450×800/800×450）](https://developer.huawei.com/consumer/cn/doc/AppGallery-connect-References/agcapi-file-requirement-0000001158365071)
- [应用审核 Checklist（单机应用无需 APP 备案）](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50170)
- [应用审核指南（APK 属于 Android 应用）](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50104)
- [华为开发者信息维护（个人开发者名称对应本人实名）](https://developer.huawei.com/consumer/cn/doc/app/agc-help-devinfo-modification-0000002765479879)
- [华为开发者问答：个人开发者显示名称不能用昵称、需与账号实名一致](https://developer.huawei.com/consumer/cn/forum/topic/0203219420397546168?fid=0109140870620153026)
- [华为开发者问答：个人普通应用如何上架、17 字简介与 8000 字介绍等](https://developer.huawei.com/consumer/cn/forum/topic/0203230677466090518?fid=0101271690375130218)
- [华为开发者问答：个人单机应用无需备案、普通应用软著非必须（客服答复，2025-11-21）](https://developer.huawei.com/consumer/cn/forum/topic/0214199080938383376?fid=0109140870620153026)
- [上架检测 FAQ：应用图标不要自行裁圆角、不要透明内边距](https://developer.huawei.com/consumer/cn/forum/topic/0203209383550841435?fid=0102104600515103427)

## 0. 已经准备好的东西

| 项目 | 状态 / 文件 |
|---|---|
| 正式发布 APK | [`dist/zhunchi-1.2.1.apk`](../../dist/zhunchi-1.2.1.apk)（1,060,594 B；SHA-256 `C3908109C9E262F9B313DA1B3C27700E64F8728FF3E8EC012C89FC18AA121E8A`） |
| 发布签名 | 沿用 v1.2.0 起的同一把正式发布密钥；证书主题 `CN=cmy`（历史密钥标识；SHA-256 `8DEFCDDA…D7D118`）；APK Signature Scheme v2。**不要上传 debug 包，也不要更换密钥** |
| 应用名称 / 包名 | 准尺 / `com.zhunchi.ruler` |
| 版本 | 1.2.1（versionCode 5）；minSdk 26 / targetSdk 36 |
| 开发者信息 | 陈名洋（个人开发者）；邮箱 myaiwa@outlook.com；与 App 内 About、隐私政策、官网及商店文案一致 |
| 首启隐私同意 / App 内政策 | 已实现：全屏同意页，主动勾选后“同意并继续”；不同意可退出；完整十节政策；政策版本 2026-12-30.1；同意版本存本机 |
| 公网隐私政策 | <https://m-y-chen.github.io/zhunchi/privacy.html>（版本 2026-12-30.1；开发者陈名洋；中英双语） |
| 权限 | 无 `INTERNET`、无任何用户权限；仅 AndroidX 签名级内部权限 `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` |
| 应用图标 | [`icon-216.png`](icon-216.png)（主上传，全方形无圆角）；[`icon-1024.png`](icon-1024.png)（备用） |
| 应用截图 | [`screenshots/`](screenshots/) 5 张 450×800 PNG（第 5 张 About 显示陈名洋）；[`screenshots-hires/`](screenshots-hires/) 为 1080×1920 备用 |
| 文案 | [`LISTING.md`](LISTING.md)（17 字简介、534 字介绍、关键词、更新说明、单机说明、隐私填写参考） |
| 软著 | 尚未取得；按华为客服公开答复，普通应用当前非必须；建议后补。个人软著素材已更新为陈名洋 / V1.2.1，见 [`../xiaomi/copyright/`](../xiaomi/copyright/README.md)；申请步骤见[申请操作指南](../xiaomi/copyright/申请操作指南.md) |
| 测试账号 | 不需要（无账号、无登录） |
| 华为账号 | 已由开发者本人注册并实名，开发者名称陈名洋；应用未提交 |

## 1. 账号与前置确认

- [x] **华为个人开发者账号已注册并实名**（开发者名称：陈名洋）；无需企业/营业执照。请登录后确认 AGC 显示的开发者/供应商名称确为陈名洋。
- [x] **App 内开发者名称已同步**：v1.2.1 的 About、首启同意页与完整隐私政策均为陈名洋；App 版本 1.2.1，隐私政策版本 2026-12-30.1。v1.2.0 曾使用 cmy，不能再用旧包提审。
- [x] **官网与软著已同步**：`site/privacy.html` 中英文、首页相关文案、软著申请素材与 PDF 均为陈名洋；官网当前版本 v1.2.1。
- [ ] 保持公网隐私政策 URL 可访问；提交前打开确认开发者陈名洋、邮箱、版本 2026-12-30.1、十条政策与 App 内一致。
- [ ] 备份发布密钥（见 [`../../keystore/README.md`](../../keystore/README.md)）。本次不需要重新生成密钥；后续升级沿用同一把密钥。
- [ ] 如后台要求软著或其他资质（普通应用当前非必须），先用陈名洋名义办理并上传；不要编造、借用或买资质。

## 2. 提交前本地检查（当前 APK 已通过，可复跑）

```powershell
# 1) 校验当前 release APK（应为 1,060,594 B；SHA-256 c3908109…121e8a）
certutil -hashfile dist\zhunchi-1.2.1.apk SHA256

# 2) 包名、版本、签名、权限
$env:JAVA_HOME = 'F:\Study\toolchains\jdk-17.0.2'
F:\Study\toolchains\android-sdk\build-tools\36.0.0\apksigner.bat verify --print-certs dist\zhunchi-1.2.1.apk
F:\Study\toolchains\android-sdk\build-tools\36.0.0\aapt2.exe dump badging dist\zhunchi-1.2.1.apk
F:\Study\toolchains\android-sdk\build-tools\36.0.0\aapt2.exe dump permissions dist\zhunchi-1.2.1.apk

# 3) 线上隐私政策（应为 200，开发者陈名洋、版本 2026-12-30.1）
curl.exe -sI https://m-y-chen.github.io/zhunchi/privacy.html

# 4) 重新生成华为版图标/截图（可选；当前文件已生成）
python tools\make_huawei_store_assets.py
```

- [x] APK：1,060,594 B；`package com.zhunchi.ruler`；versionCode 5 / versionName 1.2.1；`application-label:'准尺'`；minSdk 26 / targetSdk 36。
- [x] 签名：`CN=cmy, OU=Zhunchi, O=cmy, C=CN`，非 Android Debug 证书；`apksigner verify` 通过；这是 v1.2.0 起沿用的正式发布密钥，主题中的 cmy 是历史标识，不改变商店/应用内开发者实名陈名洋。
- [x] 权限：仅 `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`；无 `INTERNET`、无用户权限。
- [x] 华为版图标：216×216 PNG，全方形橙底、无圆角、无透明像素；另有 1024×1024 备用。
- [x] 华为版截图：5 张 450×800 PNG；1080×1920 原图在 `screenshots-hires/` 备用；第 5 张 About 显示陈名洋。
- [x] 文案：一句话 17 字；介绍 534 字（上限按开发者问答整理为 17 字 / 8000 字，实际以后台字段为准）。
- [x] 当前 release 技术验证：JUnit 72/72；隐私合规 50/50；A/B 标线 57/57；Lint 0 errors、16 warnings；官网 46/46、浏览器 230/230、axe 14 状态 0 违规。

## 3. 华为 AppGallery Connect 提审步骤（已提交，保留作复审参考）

> 以下以 Android 应用为例；不同账号/时间的后台菜单名可能略有不同，以实际页面为准。

1. 用已实名的个人开发者账号登录 AppGallery Connect（由[华为开发者联盟](https://developer.huawei.com/consumer/cn/)进入），确认开发者/供应商名称为 **陈名洋**。
2. 创建应用：
   - 平台/类型选 **Android 应用**（不是 HarmonyOS 应用）；
   - 应用名称 **准尺**；包名 **com.zhunchi.ruler**（必须与 APK 完全一致）；
   - 设备选手机；分类选工具/实用工具；如可选，发布地区按实际选择（中国大陆）。
3. 上传 APK：选择 `dist/zhunchi-1.2.1.apk`；等待解析，核对包名、versionCode 5、versionName 1.2.1、签名与权限。**不要上传 debug APK 或 v1.2.0 旧包**。
4. 应用基础信息（用 [`LISTING.md`](LISTING.md)）：
   - 应用一句话简介：`可实物校准、自动读数的离线屏幕直尺`（17 字）；
   - 应用介绍：复制 534 字版；
   - 应用图标：上传 `icon-216.png`；如果页面要求 1024，使用 `icon-1024.png`；
   - 应用截图：按顺序上传 `screenshots/` 5 张 450×800；如果页面要求 1080×1920，使用 `screenshots-hires/`；
   - 开发者名称：陈名洋（与华为实名一致）；客服/联系邮箱 myaiwa@outlook.com；分类工具/实用工具；免费。
5. 隐私、权限与合规：
   - 隐私政策 URL：`https://m-y-chen.github.io/zhunchi/privacy.html`（版本 2026-12-30.1）；
   - 是否收集个人信息：否；数据仅本机；
   - 是否申请权限：否（仅内部签名权限；按实际解析填写）；
   - 广告：否；账号：无；测试账号：无需；
   - 年龄分级/内容分级：按工具类、无受限内容如实填写（以后台问卷为准）；
   - 应用内隐私同意：已实现首启主动同意与完整政策；如需补充证明，可附[首启同意截图](../../docs/screenshots/android-consent-gate.png) 与[App 内政策截图](../../docs/screenshots/android-privacy-policy.png)（不占商店 5 张截图名额）。
6. 备案信息：选择“**您的APP为单机APP**”（单机应用无需 APP 备案）。若页面没有该选项或仍要求备案材料，先联系华为客服说明纯离线单机情况；**不要填写虚假备案号**。
7. 资质：普通工具应用当前软著非必须；如页面允许跳过则先提交审核；如审核要求补充，使用陈名洋的软著/电子版权申请（素材在 [`../xiaomi/copyright/`](../xiaomi/copyright/README.md)）。无需企业营业执照。
8. 提交审核；留意 AGC 消息与邮箱。若被驳回，按审核意见修改后重新提交；不要反复盲提。

## 4. 审核常见驳回点与应对

| 可能的驳回/问题 | 处理 |
|---|---|
| 开发者名称/隐私政策与华为实名不一致 | v1.2.1 已统一为陈名洋；若后台显示的不是陈名洋，先核对账号实名与 AGC 项目，不要用旧 v1.2.0 包 |
| 图标不是 216×216 / 有透明圆角 / 自己切了圆角 / 图标与安装后不一致 | 使用 `icon-216.png`（或后台上传页明确要求 1024 时用 `icon-1024.png`）；全方形、无圆角；与当前自适应图标同一设计 |
| 截图尺寸/比例/数量不符 | 主上传 `screenshots/` 5 张 450×800；若页面要求更大用 `screenshots-hires/` 1080×1920；不要混用两种尺寸 |
| 一句话简介超长 | 使用 17 字版：`可实物校准、自动读数的离线屏幕直尺` |
| 应用名称/包名/版本与 APK 不一致 | 名称“准尺”、包名 `com.zhunchi.ruler`、版本 1.2.1（5）；上传前用 aapt2 复核 |
| 使用 debug 包或签名校验失败 | 上传 `dist/zhunchi-1.2.1.apk`（正式发布密钥）；不要上传 `app-debug.apk` 或 v1.2.0 |
| 隐私政策打不开 / 与 App 内不一致 | 确认公网 `privacy.html` 200；开发者陈名洋、邮箱、版本 2026-12-30.1、十条政策与 App 内一致 |
| 未提供隐私同意 / 默认同意 / 未同意即进入测量 | 已有首启全屏同意页与主动勾选；不同意可退出；未经同意不进入直尺；可在审核备注附说明 |
| 声明了“单机 APP”却被认为存在联网 | 当前 Manifest 无 `INTERNET` 权限；App 无联网 SDK；隐私页 URL 仅文本展示；可在审核备注粘贴 [`LISTING.md`](LISTING.md#6-单机应用说明可复制到审核备注)的单机说明 |
| 要求 APP 备案 / ICP 证明 | 纯单机按华为审核 Checklist 可免备案；选择“您的APP为单机APP”；如仍被要求，联系客服说明并按其指引提供真实材料，不要编造 |
| 要求软著或版权证明 | 普通应用当前非必须；若被要求，用陈名洋名义申请软著/电子版权后补交（素材包已更新） |
| 应用功能过于简单 / 截图与实际功能不符 | 强调实物校准 + 物理像素刻度 + A/B 双标线 + 五种单位；截图来自当前 release，勿使用旧版或 web 页面截图 |
| 在纯血鸿蒙 5+ 搜不到/装不上 | 这是 Android APK 路线的预期边界，不是本包上传错误；如要覆盖纯血鸿蒙，需另做鸿蒙原生应用 |

## 5. 审核通过后

- [ ] 在真实且兼容安卓的华为设备上安装一次 v1.2.1，核对首启隐私同意、完整政策、About 显示陈名洋、校准、A/B 标线、旋转、翻转、卸载重装。
- [ ] 保留 `keystore/zhunchi-release.jks` 与 `keystore.properties` 的离线备份；后续版本沿用同一签名与包名，递增 `versionCode`。
- [ ] 每次发版重新跑：JUnit、Lint、release 构建、隐私合规 50 项、标线 57 项、站点测试与浏览器 QA；同步更新截图与软著/隐私版本（如有变化）。
- [ ] 保持官网隐私政策 URL 长期可访问；如未来加入联网、账号、云同步、统计、广告或推送，必须重新评估备案、隐私政策与同意流程。
- [ ] 建议补办陈名洋的个人软著，便于以后投 vivo/荣耀等；若未来要做纯血鸿蒙，单独立项开发鸿蒙原生版。

## 6. 本次未完成 / 边界

- **应用当前审核中**：华为个人账号已注册并实名陈名洋，应用已由开发者提交（2026-12-30 反馈）；尚无审核结论。若被驳回，按审核意见处理后再提交新版本；若通过，转为在架维护。
- **纯血鸿蒙 5 及以上不覆盖**：本次只上 Android APK 应用；没有开发 HAP/APP 鸿蒙原生包。
- **软著证书/APP 备案号尚未取得**：华为普通工具应用当前软著非必须、纯单机可免备案；以后台实际审核为准。若未来做联网功能或投其他渠道，需再办。
- **未在真实华为手机上验证**：现有技术 QA 在 Android 16 模拟器完成；提交前建议在兼容安卓的华为真机复核。
- **素材/字段存在版本差异**：华为 Android 文件要求与部分 HarmonyOS 入口的图表（如 216 vs 1024、450×800 vs 1080×1920）不同；本包主上传按 Android 文件要求，并备有高分辨率/大图标备用。以后台上传页的实际提示为准。
- 不要用“借营业执照/买账号/PS 资质/代上架”等方式绕过主体要求；华为这条个人路线不需要这些。
