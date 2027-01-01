# 准尺 · 华为应用市场重新提审清单（v1.3.0 · 个人开发者 陈名洋）

> **当前状态**：v1.2.1 已被华为以《审核指南》3.5「功能较简单、使用场景有限」驳回（开发者反馈，2027-01-01）；**v1.3.0 已构建，待你本人上传新版本重新提审，尚未提交**。  
> **版本**：v1.3.0（versionCode 6） · **路线**：华为应用市场 Android 应用 · **覆盖**：兼容 Android APK 的华为设备；纯血鸿蒙 5+ 不运行 APK。  
> 本清单以 2027-01-01 可查的公开要求与实际构建为依据；后台字段和审核口径可能调整，提交时以 AppGallery Connect 实际页面为准。若还收到问题2/3，请一并处理，不要只改问题1就再提。

官方参考：

- [华为应用审核指南（含 3.5）](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50104#section13514749112717)
- [应用文件要求（Android 应用：图标 216×216、截图 3–5 张 450×800）](https://developer.huawei.com/consumer/cn/doc/AppGallery-connect-References/agcapi-file-requirement-0000001158365071)
- [应用审核 Checklist（单机应用无需 APP 备案）](https://developer.huawei.com/consumer/cn/doc/doccenter-submission/50170)
- [华为开发者问答：普通应用软著非必须、单机应用无需备案（客服答复，2025-11-21）](https://developer.huawei.com/consumer/cn/forum/topic/0214199080938383376?fid=0109140870620153026)

## 0. 当前进度与准备情况

| 项目 | 状态 / 文件 |
|---|---|
| 华为账号 | 个人开发者账号已注册并实名 **陈名洋** |
| v1.2.1 审核结果 | **已驳回**：功能较简单、核心仅直尺、使用场景有限；引用《审核指南》3.5（开发者反馈，2027-01-01）。只看到问题1，如有其他问题需一并处理 |
| 新版本 | **v1.3.0（versionCode 6）**：新增分贝计、磁场计、水平仪、本地测量记录，首页为「现场测量工具箱」 |
| 正式签名 APK | [`dist/zhunchi-1.3.0.apk`](../../dist/zhunchi-1.3.0.apk)（**1,129,690 B**；SHA-256 `006487BAE969E3C5F63B7A699C8D83F1679F3639BDF88A62F005944A14D8C3F0`） |
| 签名 | 沿用 v1.2.0 起的同一把正式发布密钥（证书主题 `CN=cmy` 为历史密钥标识；SHA-256 `8DEFCDDA…D7D118`）；`apksigner verify` 通过，非 debug |
| 应用名 / 包名 | 准尺 / `com.zhunchi.ruler`；minSdk 26 / targetSdk 36 |
| 权限 | `RECORD_AUDIO`（仅分贝计按需申请）；无 `INTERNET`、无存储/相机/位置/通讯录权限；另有 AndroidX 内部签名权限一条。详见下方 |
| 首启隐私同意 / App 内政策 | 已更新：隐私政策版本 **2027-01-01.1**，新增麦克风/传感器/本地记录说明；同意版本变化会让老用户重新确认 |
| 公网隐私政策 | <https://m-y-chen.github.io/zhunchi/privacy.html>（2027-01-01.1 版本，**已于 2027-01-01 部署并核对线上**；提审前可再刷新确认） |
| 图标 | [`icon-216.png`](icon-216.png) 主上传；[`icon-1024.png`](icon-1024.png) 备用 |
| 截图 | [`screenshots/`](screenshots/) 5 张 450×800；[`screenshots-hires/`](screenshots-hires/) 1080×1920 备用；来源 `screenshots-source/` |
| 文案 | [`LISTING.md`](LISTING.md)：17 字简介、完整介绍、关键词、更新说明、截图顺序、单机说明、权限/隐私填写参考 |
| 软著 | 尚未取得；实名认证审核中。华为普通工具类非必须；如审核要求再申请/补交（素材当前为 V1.2.1） |
| 测试账号 | 无（无账号、无登录） |

## 1. 本次变更摘要（回应 3.5）

- **从单一直尺扩展为「现场测量工具箱」**：直尺、分贝计、磁场计、水平仪，首页可切换。
- **每个工具都有完整闭环**，不是只多两个读数：
  - 分贝计：实时参考声级、峰值、平均、趋势、校准偏移、保存；麦克风按需申请。
  - 磁场计：三轴分量、合成 μT、峰值、趋势、强弱提示、保存；无磁力计机型会提示不支持。
  - 水平仪：气泡、倾角、左右/前后读数、归零校准、保存。
  - 测量记录：四种工具读数一键保存到本机，最多 100 条，可逐条删除/清空。
- **隐私与权限同步**：只有分贝计在用户点击开始时申请麦克风；音频不录音、不上传；磁场计/水平仪无需额外权限；隐私政策、官网、首启同意同步更新。
- **文案与截图同步**：定位改为现场测量工具箱；5 张华为截图全部重拍，包含首页与三种新工具。

## 2. 提交前本地核对（当前构建已通过）

```powershell
# 1) 文件与 SHA-256（应为 1,129,690 B；006487ba…d8c3f0）
certutil -hashfile dist\zhunchi-1.3.0.apk SHA256

# 2) 包名、版本与权限
$env:JAVA_HOME = 'F:\Study\toolchains\jdk-17.0.2'
F:\Study\toolchains\android-sdk\build-tools\36.0.0\apksigner.bat verify --print-certs dist\zhunchi-1.3.0.apk
F:\Study\toolchains\android-sdk\build-tools\36.0.0\aapt2.exe dump badging dist\zhunchi-1.3.0.apk
F:\Study\toolchains\android-sdk\build-tools\36.0.0\aapt2.exe dump permissions dist\zhunchi-1.3.0.apk

# 3) 线上隐私政策与 APK（部署后应为 200、版本 2027-01-01.1）
curl.exe -sI https://m-y-chen.github.io/zhunchi/privacy.html
curl.exe -sI https://m-y-chen.github.io/zhunchi/download/zhunchi-1.3.0.apk
```

已核对结果：

- [x] APK：`com.zhunchi.ruler`，versionCode **6** / versionName **1.3.0**；`application-label:'准尺'`；1,129,690 B；SHA-256 见上。
- [x] 签名：`CN=cmy, OU=Zhunchi, O=cmy, C=CN`，非 debug；SHA-256 指纹沿用 `8DEFCDDA…D7D118`；未更换密钥。
- [x] 权限：`android.permission.RECORD_AUDIO` + `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`；**无 `INTERNET`、无其他用户权限**。
- [x] `AndroidManifest`：`allowBackup=false`；首启同意版本已递增为 2027-01-01.1。
- [x] 图标：216×216 全方形无圆角；5 张 450×800 截图均为 v1.3.0 release 实拍（新截图见 `screenshots/`）。
- [x] 文案：17 字简介「可校准直尺、分贝计、磁场计与水平仪」；完整介绍见 `LISTING.md`；不写“最准/100%/计量级/无广告”。
- [x] 构建验证：`assembleDebug`、`testDebugUnitTest`、`lintDebug`、`assembleRelease` 成功；**JUnit 99/99 通过，Lint 0 errors / 22 warnings**；官网 `npm test` **46/46** 通过。
- [x] v1.3.0 模拟器实机流程（release 包，adb 操作）：首启隐私同意 → 工具箱 → 直尺校准与 A/B 保存 → 分贝计麦克风授权、实时数值、暂停/继续、保存 → 磁场计三轴与峰值、保存 → 水平仪水平/归零界面、保存 → 测量记录显示 4 类读数、可删除/清空 → About 版本 1.3.0 与隐私说明。
- [ ] **真实华为手机 + 实物复测**尚未完成；分贝计/磁场计读数与真实传感器相关，建议你提交前用真机确认麦克风权限、读数变化与传感器可用性。
- [ ] 旧 v1.2.1 的自动化脚本（50 项隐私、57 项标线）未作为 v1.3.0 的验收依据；当前新功能以 JUnit、构建、lint 与模拟器手动流程为准。如需要，可继续补写/更新自动化脚本后再跑。

## 3. 重新提审步骤

1. 登录 AppGallery Connect，确认开发者/供应商仍为 **陈名洋**，应用为 **Android 应用**，包名 `com.zhunchi.ruler`。
2. 在应用版本管理中选择**升级/新建版本**（不要重复提交已驳回的 1.2.1）；上传 **`dist/zhunchi-1.3.0.apk`**。
3. 等待解析，核对 versionCode **6**、versionName **1.3.0**、签名、权限（应显示麦克风权限；无网络权限）。
4. 按 [`LISTING.md`](LISTING.md) 更新应用信息：
   - 应用名：**准尺**；一句话简介：`可校准直尺、分贝计、磁场计与水平仪`（17 字）；
   - 应用介绍：使用 `LISTING.md` 第 2 节新文案；关键词：`屏幕直尺`、`分贝计`、`磁场检测`、`水平仪`、`测量工具`、`校准`、`噪声检测`、`实用工具`；
   - 图标：`icon-216.png`（如后台要求更大用 `icon-1024.png`）；
   - 截图：按顺序上传 `screenshots/01-toolbox.png`、`02-ruler.png`、`03-decibel.png`、`04-magnetic.png`、`05-level.png`；如要求 1080×1920，用同名 `screenshots-hires/` 文件；
   - 版本更新说明：使用 `LISTING.md` 第 4 节。
5. 隐私与权限：
   - 隐私政策 URL：`https://m-y-chen.github.io/zhunchi/privacy.html`（确认线上为 2027-01-01.1）；
   - **是否申请权限：是，仅麦克风**。说明：分贝计在用户点击「开始测量」时申请 `RECORD_AUDIO`，音频只在本机实时计算，不保存、不上传；拒绝后其他工具可用；磁场计/水平仪使用本机传感器，无需权限；
   - 是否收集个人信息：否；第三方 SDK：无；广告：无；账号：无；测试账号：无需；
   - 应用内已实现首启主动同意与完整十节政策；App 内 About 显示版本 1.3.0、开发者陈名洋、联系邮箱。
6. 备案信息：仍按「您的APP为单机APP」处理（无 INTERNET、无联网 SDK，麦克风仅本机实时输入）；若后台仍要求备案材料，先联系华为客服说明纯离线、无联网、无账号；**不填写虚假备案号**。
7. 资质：普通工具应用当前非必须；如页面允许跳过则提交；如审核要求软著/电子版权，再按陈名洋名义办理并补充（现有软著素材为 V1.2.1，正式提交前需按 V1.3.0 更新）。
8. 在审核备注中粘贴 [`README.md`](README.md) 的「可复制的审核备注」，提交审核。
9. 留意 AGC 消息、站内信与邮箱。若再被驳回，按新意见修改并递增 versionCode 后再提交；不要重复提交同一版本。

## 4. 常见问题 / 驳回应对

| 问题 | 处理 |
|---|---|
| **仍被指功能简单（3.5）** | 本次已扩展为四工具 + 本地记录，并有独立工具箱首页。提交时说明每个工具的完整功能与隐私边界；若审核仍认为某项过浅，优先把更多真实使用场景/工具交互做深，而不是继续堆无关功能 |
| 为何申请麦克风权限 | 仅分贝计需要；只在点击「开始测量」时申请；音频不录音、不上传；停止/离开/后台即停止。可在权限说明中按 `LISTING.md` 第 7 节填写 |
| 是否联网 / 是否单机 | Manifest 无 INTERNET，无联网 SDK；只有分贝计使用本机麦克风实时计算，仍为纯离线单机工具；备案按单机 APP |
| 截图与实际功能不符 / 仍用旧截图 | 使用 v1.3.0 新的 5 张截图；不要上传 v1.2.1 的直尺/校准/隐私旧图 |
| 隐私政策版本不一致 | 确认公网页为 2027-01-01.1（含麦克风、磁力计、加速度计、测量记录），App 内首启版本相同；如未部署先部署 |
| 开发者名称不一致 | 应为陈名洋；签名证书主题 `CN=cmy` 只是历史密钥标识，不能换密钥导致无法升级 |
| 版本/包名不一致 | 名称准尺、包名 `com.zhunchi.ruler`、versionCode 6 / versionName 1.3.0；上传前用 aapt2 核对 |
| 要求软著/APP 备案号 | 普通工具类软著非必须、单机可免备案；不编造；如后台强要求，先向客服说明纯单机并按其指引提供真实材料 |
| 在纯血鸿蒙 5+ 搜不到/装不上 | 本路线是 Android APK，纯血鸿蒙 5+ 不兼容 Android APK；需另做鸿蒙原生应用 |

## 5. 审核通过后

- [ ] 用真实且兼容 Android 的华为手机安装 `dist/zhunchi-1.3.0.apk`，核对：首启同意、About 版本/开发者、直尺校准与 A/B、分贝计麦克风授权与停止、磁场计/水平仪读数、记录保存/删除。
- [ ] 保留 `keystore/zhunchi-release.jks` 与 `keystore.properties` 离线备份；后续沿用同一签名与包名，递增 versionCode。
- [ ] 每次发版重新跑：JUnit、Lint、release 构建、关键流程与站点测试；同步更新截图、隐私政策与商店材料。
- [ ] 继续办理个人软著（目前实名认证审核中），便于 vivo 等渠道；若软著申请时已发布 V1.3.0，需将软著材料更新到同版本。

## 6. 本次未完成 / 边界

- **v1.3.0 尚未重新提交华为审核**：需要你本人登录 AGC 上传并提交；目前只有问题1的审核意见，如有其他问题需一并处理。
- **真实华为真机未验证**：当前验证在 Android 16 模拟器（`lh_fresh`，1080×1920 与 1080×2400）完成；传感器与麦克风实际数值表现需在真机上复核。
- **软著证书未取得**：实名认证审核中；本包不包含证书，软著材料当前为 V1.2.1。
- **未运行旧版 50/57 自动化套件**：它们针对 v1.2.1 设计，未作为 v1.3.0 证据；新功能以现有 JUnit 99 项、构建、lint、官网 46 项与模拟器手动流程为准。
- **不保证通过**：3.5 是主观价值审核；本次扩展是实质性回应，但最终由华为决定。
