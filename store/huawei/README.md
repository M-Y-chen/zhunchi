# 准尺 · 华为应用市场上架包（Android 应用 · 个人开发者）

> **当前状态：物料已准备，尚未注册华为开发者账号、尚未提交审核。**  
> **路线**：华为应用市场的 **Android 应用** 区，通过 APK 覆盖仍兼容安卓的华为设备（鸿蒙 4.x / 4.3 及以下、EMUI 等）。**不覆盖纯血鸿蒙 5 及以上（HarmonyOS NEXT）**；后者需要另行开发鸿蒙原生应用，不在本包范围内。  
> **App 改动取决于实名**：若你的华为个人开发者实名（对外展示名）就是 `cmy`，可沿用现有 [`dist/zhunchi-1.2.0.apk`](../../dist/zhunchi-1.2.0.apk)，不改代码、包名、版本与签名；**若实名不是 `cmy`，需先按下一节更新 App 内 About、隐私政策与官网的开发者名称并重新出包**，不能直接用当前 APK。

应用名称：**准尺** · 当前开发者：**cmy**（个人） · 联系邮箱：**myaiwa@outlook.com**  
包名：`com.zhunchi.ruler` · 版本：`1.2.0`（versionCode `4`） · 公开隐私政策：<https://m-y-chen.github.io/zhunchi/privacy.html>

## 先确认：华为个人开发者显示实名（重要）

华为个人开发者账号对外展示的是**本人实名**，不是 `cmy` 这样的昵称；官方[开发者信息维护](https://developer.huawei.com/consumer/cn/doc/app/agc-help-devinfo-modification-0000002765479879)只允许在公安机关正式更名后申请同步更名，[开发者问答](https://developer.huawei.com/consumer/cn/forum/topic/0203219420397546168?fid=0109140870620153026)也明确个人开发者的应用详情页“开发者/供应商”显示真实姓名、不能改昵称，且应用展示信息须与账号实名一致。

当前 App 内 About、App 内隐私政策、官网 `privacy.html` 和软著草稿都写的是“个人开发者 cmy”。因此：

- **你的实名就是 cmy**：现有 APK、隐私政策与官网可直接使用；本包的图标、截图、文案在名称上均一致，按清单提交即可。
- **你的实名不是 cmy**：需要把 App 内 About、App 内十节隐私政策、官网隐私政策（以及首页相关文案）、软著申请中的开发者名称统一改为你的实名，重新出包（递增 versionCode、隐私政策版本/日期按实际变更）、重跑 QA、更新官网 APK 与隐私页，再重拍第 5 张 About 截图并更新本包文案；这些属于 App/官网改动，不是鸿蒙移植，但也不属于“完全不用改代码”。
- **你不想公开真实姓名**：华为个人路线可能不适合；可以考虑不展示个人实名的渠道（官网直装、公司主体等），或使用企业主体以公司名义展示（需要公司/营业执照）。

在确认这一点前，不要把当前写有 cmy 的 APK 直接提交到你的实名华为账号；审核很可能因应用内开发者信息与账号实名不一致而驳回。

## 交付物

| 物料 | 位置 | 说明 |
|---|---|---|
| 正式签名 APK | [`../../dist/zhunchi-1.2.0.apk`](../../dist/zhunchi-1.2.0.apk) | 1,060,594 B；SHA-256 `718B4C19…6169D4`；APK Signature Scheme v2；无 `INTERNET` / 用户权限 |
| 手机图标（主上传） | [`icon-216.png`](icon-216.png) | 216×216 PNG，7,932 B；**全方形橙底、无圆角、无透明像素**，由商店自行套用圆角遮罩 |
| 大尺寸图标（备用） | [`icon-1024.png`](icon-1024.png) | 1024×1024 PNG，40,211 B；如果上传页要求或允许更大图标时使用 |
| 手机截图（主上传） | [`screenshots/`](screenshots/) | 5 张，均为 **450×800 PNG**，每张 0.11–0.18 MB（官方 Android 要求竖向 450×800、3–5 张、每张 ≤2 MB）；第 5 张 About 当前显示 cmy，若实名不同需重拍 |
| 高分辨率截图（备用） | [`screenshots-hires/`](screenshots-hires/) | 同 5 张的 1080×1920 PNG 原图；用于后台要求更大尺寸时替换，不是首选规格 |
| 隐私合规实拍（补充材料） | [首启同意](../../docs/screenshots/android-consent-gate.png) · [完整政策](../../docs/screenshots/android-privacy-policy.png) | 可用于审核备注或补交隐私证明；不占商店 5 张截图名额 |
| 上架文案 | [`LISTING.md`](LISTING.md) | 17 字一句话简介、534 字介绍、关键词、更新说明、5 张截图顺序、可复制的单机说明与隐私填写参考 |
| 提审清单与常见驳回 | [`SUBMISSION_CHECKLIST.md`](SUBMISSION_CHECKLIST.md) | 个人开发者注册/认证、AGC 创建 Android 应用、单机 APP 选择、逐项填写与驳回应对 |
| 生成脚本 | [`../../tools/make_huawei_store_assets.py`](../../tools/make_huawei_store_assets.py) | 从当前图标设计/截图生成华为 Android 版图标与截图；可复跑 |
| 个人软著素材（可选后补） | [`../xiaomi/copyright/`](../xiaomi/copyright/README.md) | 现有个人 cmy 草稿；华为普通工具应用当前非强制，但建议办理，也便于以后投 vivo/荣耀 |

## 上架华为 Android 应用 ≠ 移植鸿蒙

华为应用市场同时存在两条移动应用链路：

- **Android 应用**：上传 APK/AAB，面向仍兼容安卓的华为/鸿蒙 4.x 及以下设备；
- **HarmonyOS 应用**：上传 APP/HAP，面向纯血鸿蒙 5 及以上（HarmonyOS NEXT）。

我们选的是第一条：在 AppGallery Connect 创建 **Android 应用**，上传 Android APK。因此**不需要移植鸿蒙、不需要改 Kotlin 代码，包名和签名也可保持不变**；需要重做的是华为商店侧的图标、简介、截图和提审资料。若实名就是 cmy，可直接上传现有 APK；若实名不同，只需按上一节同步开发者名称并重新出包，这不涉及鸿蒙适配。

**要特别避免**：不要把这个 APK 传到“HarmonyOS 应用”入口，也不要期待它在纯血鸿蒙 5 及以上设备上出现或安装。华为[应用审核指南](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50104)明确列出 APK 属于 Android 应用；[发布应用（APK）](https://developer.huawei.com/consumer/cn/doc/app/agc-help-releaseapkrpk-0000001106463276)面向 HarmonyOS 3.1/4.0 及以下链路；纯血鸿蒙需要单独的鸿蒙工程。

## 华为版与小米版物料的关键差异

华为 Android 应用与小米的素材规范不同，不能直接把小米版整套上传：

- **图标**：华为 Android 要求 **216×216 PNG**（≤2 MB），且要求方形、不要在图片里自己裁圆角。现有 `store/xiaomi/icon-512.png` 带圆角，不适合直接用于华为 Android；请用本目录的全方形 [icon-216.png](icon-216.png)（或后台上传页要求更大时用 [icon-1024.png](icon-1024.png)）。
- **截图**：官方 Android 文件要求是 **450×800 竖图 3–5 张**（每张 ≤2 MB）；现有小米版是 1080×1920。本目录已生成 450×800 主上传版，1080×1920 原图放在 `screenshots-hires/` 备用，内容与当前 release 一致、没有裁切。
- **一句话简介**：压到 **17 字**：`可实物校准、自动读数的离线屏幕直尺`（现小米版为 24 字，超出）。
- **图标/截图实际规格以后台上传页为准**：华为不同入口/更新时间的字段曾出现 216/1024 图标、450×800/1080×1920 截图的差异；本包两套都备有，主上传按当前 Android 文件要求（216 图标、450×800 截图）。若页面只接受更大的尺寸，直接换 `icon-1024.png` / `screenshots-hires/`，无需改图内容（如开发者名称变化，截图 5 需按新名称重拍）。

## 提审关键口径

- **个人主体即可**：不需要公司或营业执照；你用本人身份完成华为开发者个人实名。**但昵称不能作为个人开发者展示名**：若实名不是 cmy，需按“先确认”一节统一改 App/隐私/官网后再提交；若实名就是 cmy，则 App/官网无需改动。
- **单机 APP**：华为[应用审核Checklist](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50170)将“单机应用”列为无需 APP 备案的类型。准尺 Manifest 未声明 `INTERNET` 或任何用户权限，无账号、无联网 SDK；提审时在备案信息处选择/勾选“您的APP为单机APP”（按后台上传页实际选项）。若后台仍要求备案材料，先联系华为客服说明纯单机。
- **软著**：按华为客服在官方开发者问答中的公开答复，普通应用当前软著为**非必须**，工具类通常不会因此被卡；仍建议后续补办。若审核要求，使用个人软著素材包申请（开发者名称应为华为实名）。
- **隐私合规**：首启隐私同意、App 内完整隐私政策、公开隐私政策 URL 都已具备；隐私政策中的“个人开发者 cmy”、邮箱和 App 内 About 保持一致（若实名不是 cmy，先按上一节同步为实名）。
- **单机说明**：App 内 About/隐私页显示公开隐私政策 URL 为纯文本，不发起网络请求；Manifest 无 `INTERNET`，断网时全部核心功能可用。完整可复制的审核备注见 [`LISTING.md`](LISTING.md#6-单机应用说明可复制到审核备注)。

## 下一步顺序

1. **先确认实名**：若实名不是 cmy，先让我把 App/隐私政策/官网统一改为你的实名并重新出包；若实名就是 cmy，现有包可直接使用，继续第 2 步；
2. 用你本人身份注册[华为开发者联盟](https://developer.huawei.com/consumer/cn/)账号，完成**个人开发者实名认证**；
3. 进入 AppGallery Connect，创建 **Android 应用**，上传可用的 `dist/zhunchi-1.2.0.apk`（名称已同步）或新版 APK；
4. 按 [`LISTING.md`](LISTING.md) 填名称、17 字简介、534 字介绍、分类、开发者信息（实名）；上传 `icon-216.png` 与 `screenshots/` 的 5 张图（第 5 张若涉及名称变化需重拍）；
5. 填隐私政策 URL，权限/数据/广告/测试账号按实际填写；备案信息选择“单机 APP”；
6. 按 [`SUBMISSION_CHECKLIST.md`](SUBMISSION_CHECKLIST.md) 检查后提交审核。

目前**尚未提交**，也还没有华为审核结论或软著证书。审核通过后，请在真实且兼容安卓的华为设备上复核安装、首启同意、校准、A/B 标线与隐私页；同时保留官网直装作为不依赖商店的分发入口。

## 参考（2026-12-30 查询）

- [华为应用文件要求（Android 应用：图标 216×216、截图 3–5 张 450×800/800×450）](https://developer.huawei.com/consumer/cn/doc/AppGallery-connect-References/agcapi-file-requirement-0000001158365071)
- [华为应用审核 Checklist（单机应用无需 APP 备案）](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50170)
- [华为应用审核指南（APK 属于 Android 应用）](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50104)
- [华为开发者信息维护（个人开发者名称对应本人实名）](https://developer.huawei.com/consumer/cn/doc/app/agc-help-devinfo-modification-0000002765479879)
- [华为开发者问答：个人开发者显示名称不能用昵称、需与账号实名一致](https://developer.huawei.com/consumer/cn/forum/topic/0203219420397546168?fid=0109140870620153026)
- [华为开发者问答：个人普通应用上架、17 字简介与 8000 字介绍等整理](https://developer.huawei.com/consumer/cn/forum/topic/0203230677466090518?fid=0101271690375130218)
- [华为开发者问答：单机应用无需备案、普通应用软著非必须（客服答复，2025-11-21）](https://developer.huawei.com/consumer/cn/forum/topic/0214199080938383376?fid=0109140870620153026)
- [华为上架检测 FAQ：应用图标不要自行裁圆角、不要透明内边距](https://developer.huawei.com/consumer/cn/forum/topic/0203209383550841435?fid=0102104600515103427)

> 说明：华为字段、素材规格和审核政策可能调整；上述链接是准备时的公开依据，正式提交以 AppGallery Connect 当时的页面、字段提示和审核意见为准。
