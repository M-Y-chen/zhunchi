# 准尺 · 华为应用市场上架包（Android 应用 · 个人开发者 陈名洋）

> **当前状态：v1.2.1 物料已准备；华为个人开发者账号已注册并实名（开发者名称：陈名洋）；应用已提交审核，当前审核中（开发者反馈，2026-12-30），尚无审核结果。**  
> **路线**：华为应用市场的 **Android 应用** 区，通过 APK 覆盖仍兼容安卓的华为设备（鸿蒙 4.x / 4.3 及以下、EMUI 等）。**不覆盖纯血鸿蒙 5 及以上（HarmonyOS NEXT）**；后者需要另行开发鸿蒙原生应用，不在本包范围内。  
> **App 无需再为鸿蒙改造**：v1.2.1 已把 App 内 About、隐私政策、官网与商店素材统一为实名「陈名洋」，沿用现有 Android 工程、包名与签名；本次不需要再改 Kotlin 代码或移植鸿蒙。

> 华为之后的个人渠道顺序（vivo / 荣耀 / OPPO / 酷安等）与个人软著前置见 [`../README.md`](../README.md)。

应用名称：**准尺** · 开发者：**陈名洋**（个人开发者） · 联系邮箱：**myaiwa@outlook.com**  
包名：`com.zhunchi.ruler` · 版本：`1.2.1`（versionCode `5`） · 公开隐私政策：<https://m-y-chen.github.io/zhunchi/privacy.html>（版本 `2026-12-30.1`）

## 开发者实名同步（v1.2.0 → v1.2.1）

华为个人开发者账号对外展示的是**本人实名**，不能使用 `cmy` 这类昵称；官方[开发者信息维护](https://developer.huawei.com/consumer/cn/doc/app/agc-help-devinfo-modification-0000002765479879)只允许在公安机关正式更名后申请同步更名，[开发者问答](https://developer.huawei.com/consumer/cn/forum/topic/0203219420397546168?fid=0109140870620153026)也明确应用详情页的“开发者/供应商”显示真实姓名，应用展示信息须与账号实名一致。

v1.2.0 的 App/隐私政策/官网曾使用 `cmy`；v1.2.1 已统一改为 **陈名洋**：

- App 内 About 的开发者、同意页/完整政策中的开发者、App 版本号（1.2.1 / versionCode 5）；
- 官网 `privacy.html` 中英文、首页隐私卡片与签名/FAQ 文案；
- 华为版图标、文案与第 5 张 About 截图；个人软著申请（操作指南、PDF 与申请信息）；
- 隐私政策版本递增为 **2026-12-30.1**（生效与更新日期仍为 2026-12-30），因此老用户升级后需要重新确认一次隐私政策。

**发布签名证书**：仍沿用 v1.2.0 起的同一把正式发布密钥（证书主题 `CN=cmy`、SHA-256 `8DEFCDDA…D7D118`）。这是历史密钥标识，**不能更换**（否则已安装 v1.2.0 的设备无法覆盖升级）；商店展示和 App 内展示的开发者名称是陈名洋，以账号实名、隐私政策和商店资料为准。Android 应用使用自签名 APK 即可，不需要像 HarmonyOS 应用那样在 AGC 重新生成华为签名证书。

## 交付物

| 物料 | 位置 | 说明 |
|---|---|---|
| 正式签名 APK | [`../../dist/zhunchi-1.2.1.apk`](../../dist/zhunchi-1.2.1.apk) | 1,060,594 B；SHA-256 `C3908109…121E8A`；APK Signature Scheme v2；无 `INTERNET` / 用户权限 |
| 手机图标（主上传） | [`icon-216.png`](icon-216.png) | 216×216 PNG，7,932 B；**全方形橙底、无圆角、无透明像素**，由商店自行套用圆角遮罩 |
| 大尺寸图标（备用） | [`icon-1024.png`](icon-1024.png) | 1024×1024 PNG，40,211 B；如果上传页要求或允许更大图标时使用 |
| 手机截图（主上传） | [`screenshots/`](screenshots/) | 5 张，均为 **450×800 PNG**；第 5 张 About 已显示陈名洋 |
| 高分辨率截图（备用） | [`screenshots-hires/`](screenshots-hires/) | 同 5 张的 1080×1920 PNG 原图；用于后台要求更大尺寸时替换，不是首选规格 |
| 隐私合规实拍（补充材料） | [首启同意](../../docs/screenshots/android-consent-gate.png) · [完整政策](../../docs/screenshots/android-privacy-policy.png) | 可用于审核备注或补交隐私证明；不占商店 5 张截图名额 |
| 上架文案 | [`LISTING.md`](LISTING.md) | 17 字一句话简介、534 字介绍、关键词、更新说明、5 张截图顺序、可复制的单机说明与隐私填写参考 |
| 提审清单与常见驳回 | [`SUBMISSION_CHECKLIST.md`](SUBMISSION_CHECKLIST.md) | 华为个人账号、AGC 创建 Android 应用、单机 APP 选择、逐项填写与驳回应对 |
| 生成脚本 | [`../../tools/make_huawei_store_assets.py`](../../tools/make_huawei_store_assets.py) | 从当前图标设计/截图生成华为 Android 版图标与截图；可复跑 |
| 个人软著申请 | [`../xiaomi/copyright/`](../xiaomi/copyright/README.md) | 已更新为陈名洋、V1.2.1；含[申请操作指南](../xiaomi/copyright/申请操作指南.md)。华为普通工具应用当前非强制，但建议办理，也便于以后投 vivo/荣耀 |

## 上架华为 Android 应用 ≠ 移植鸿蒙

华为应用市场同时存在两条移动应用链路：

- **Android 应用**：上传 APK/AAB，面向仍兼容安卓的华为/鸿蒙 4.x 及以下设备；
- **HarmonyOS 应用**：上传 APP/HAP，面向纯血鸿蒙 5 及以上（HarmonyOS NEXT）。

我们选的是第一条：在 AppGallery Connect 创建 **Android 应用**，上传 Android APK。因此**不需要移植鸿蒙、不需要改 Kotlin 代码，包名和签名也保持不变**；需要重做的是华为商店侧的图标、简介、截图和提审资料（v1.2.1 中已完成）。 

**要特别避免**：不要把这个 APK 传到“HarmonyOS 应用”入口，也不要期待它在纯血鸿蒙 5 及以上设备上出现或安装。华为[应用审核指南](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50104)明确列出 APK 属于 Android 应用；[发布应用（APK）](https://developer.huawei.com/consumer/cn/doc/app/agc-help-releaseapkrpk-0000001106463276)面向 HarmonyOS 3.1/4.0 及以下链路；纯血鸿蒙需要单独的鸿蒙工程。

## 华为版与小米版物料的关键差异

华为 Android 应用与小米的素材规范不同，不能直接把小米版整套上传：

- **图标**：华为 Android 要求 **216×216 PNG**（≤2 MB），且要求方形、不要在图片里自己裁圆角。`store/xiaomi/icon-512.png` 带圆角，不适合直接用于华为 Android；请用本目录的全方形 [icon-216.png](icon-216.png)（或后台上传页要求更大时用 [icon-1024.png](icon-1024.png)）。
- **截图**：官方 Android 文件要求是 **450×800 竖图 3–5 张**（每张 ≤2 MB）；小米版是 1080×1920。本目录已生成 450×800 主上传版，1080×1920 原图放在 `screenshots-hires/` 备用，内容与当前 release 一致、没有裁切。
- **一句话简介**：压到 **17 字**：`可实物校准、自动读数的离线屏幕直尺`（小米版为 24 字，超出）。
- **图标/截图实际规格以后台上传页为准**：华为不同入口/更新时间的字段曾出现 216/1024 图标、450×800/1080×1920 截图的差异；本包两套都备有，主上传按当前 Android 文件要求（216 图标、450×800 截图）。若页面只接受更大的尺寸，直接换 `icon-1024.png` / `screenshots-hires/`，无需改图内容。

## 提审关键口径

- **个人主体即可**：不需要公司或营业执照；账号已用本人身份完成华为开发者个人实名，开发者名称为 **陈名洋**。App 内 About、隐私政策、官网、软著与商店文案均已同步为实名。
- **单机 APP**：华为[应用审核Checklist](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50170)将“单机应用”列为无需 APP 备案的类型。准尺 Manifest 未声明 `INTERNET` 或任何用户权限，无账号、无联网 SDK；提审时在备案信息处选择/勾选“您的APP为单机APP”（按后台上传页实际选项）。若后台仍要求备案材料，先联系华为客服说明纯单机。
- **软著**：按华为客服在官方开发者问答中的公开答复，普通应用当前软著为**非必须**，工具类通常不会因此被卡；仍建议后续补办。若审核要求，使用现有软著素材包申请（开发者名称应为陈名洋）。
- **隐私合规**：首启隐私同意、App 内完整隐私政策、公开隐私政策 URL 都已具备；隐私政策中的“个人开发者 陈名洋”、邮箱和 App 内 About 保持一致。
- **单机说明**：App 内 About/隐私页显示公开隐私政策 URL 为纯文本，不发起网络请求；Manifest 无 `INTERNET`，断网时全部核心功能可用。完整可复制的审核备注见 [`LISTING.md`](LISTING.md#6-单机应用说明可复制到审核备注)。

## 下一步顺序（已提交，保留作复审 / 更新参考）

1. 确认华为账号已登录且显示开发者名称 **陈名洋**；
2. 进入 AppGallery Connect，创建 **Android 应用**，上传 `dist/zhunchi-1.2.1.apk`；
3. 按 [`LISTING.md`](LISTING.md) 填名称、17 字简介、534 字介绍、分类、开发者信息；上传 `icon-216.png` 与 `screenshots/` 的 5 张图；
4. 填隐私政策 URL，权限/数据/广告/测试账号按实际填写；备案信息选择“单机 APP”；
5. 按 [`SUBMISSION_CHECKLIST.md`](SUBMISSION_CHECKLIST.md) 检查后提交审核。

开发者反馈已于 **2026-12-30** 提交审核；当前**审核中**，尚无审核结论或软著证书，不要对同一版本重复提交。审核通过后，请在真实且兼容安卓的华为设备上复核安装、首启同意、校准、A/B 标线与隐私页；同时保留官网直装作为不依赖商店的分发入口。若被驳回，按审核意见修改并递增 versionCode 后重新提交。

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
