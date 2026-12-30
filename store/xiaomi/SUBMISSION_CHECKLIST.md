# 准尺 · 小米应用商店提审清单（个人开发者 cmy）

> 本清单按 2026-12-30 的小米开放平台公开要求与本次 v1.2.0 构建整理；平台规则和后台字段可能变化，提审时以开发者后台实际页面与官方文档为准。  
> 官方参考：
> - [应用商店上架要求](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1322)
> - [应用资质 FAQ](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=2251)
> - [移动应用程序（APP）备案指引](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1739)
> - [应用创建操作指南](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1072)
> - [开发者账号注册流程](https://dev.mi.com/docs/appsmarket/distribution/account_register/)

## 0. 当前已准备好的东西

| 项目 | 状态 / 文件 |
|---|---|
| 正式发布 APK | [`dist/zhunchi-1.2.0.apk`](../../dist/zhunchi-1.2.0.apk)（1,060,594 B；SHA-256 `718B4C19…6169D4`） |
| 正式发布签名 | 已用个人发布密钥签名；证书 `CN=cmy`，SHA-256 `8DEFCDDA…D7D118`；密钥在本地 `keystore/`（不提交） |
| 首启隐私同意 | 已实现；未勾选不能继续；拒绝退出；同意后只存版本号；政策升级会重新同意 |
| App 内完整隐私政策 | 已实现；关于 → 隐私与开发者 → 查看完整隐私政策；开发者 cmy / myaiwa@outlook.com |
| 公网隐私政策 | `site/privacy.html` → 部署后 `https://m-y-chen.github.io/zhunchi/privacy.html` |
| 应用名称 / 包名 | 准尺 / `com.zhunchi.ruler`（包名创建后不可改） |
| 版本 | 1.2.0（versionCode 4）；targetSdk 36，minSdk 26 |
| 权限 | 无 INTERNET、无任何用户权限；仅 AndroidX 签名级内部权限 |
| 图标 | [`icon-512.png`](icon-512.png)（512×512 PNG） |
| 商店截图 | [`screenshots/`](screenshots/) 5 张，均为 1080×1920 PNG（约 0.28–0.33 MB） |
| 文案 | [`LISTING.md`](LISTING.md)（介绍、一句话简介、关键词、更新说明） |
| 软著材料 | [`copyright/`](copyright/)（申请信息、60 页源代码 PDF、10 页软件说明书 PDF、截图） |
| 测试账号 | 不需要（无账号/登录） |

## 1. 需要你本人完成的前置事项

- [ ] **注册/使用小米账号**，在[小米开放平台](https://dev.mi.com/xiaomihyperos/console/)选择**个人开发者**，填写真实姓名、身份证信息并完成实名认证（通常 1–3 个工作日）。
- [ ] 开发者显示名称填 **cmy**，联系邮箱填 **myaiwa@outlook.com**（与隐私政策、App 内 About、商店资料保持一致）。若后台要求填写真实姓名/地址/电话，请填你本人真实信息；这些没有写进本仓库素材。
- [ ] **软件著作权**：以「准尺」为软件名称、V1.2.0 为版本申请（或小米接受的 APP 电子版权认证 / 软件著作权认证）。小米资质 FAQ 明确不能以「办理中」代替证书，请等证书下来再提交。可使用 [`copyright/`](copyright/) 材料，按受理机构要求填写身份证号、地址等。
- [ ] **APP 备案**：小米资质 FAQ 的通用措辞是「所有应用需要」，但[小米 APP 备案指引](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1739)列出「纯单机、不联网、无自有域名/广告服务」等可无需备案的情形。准尺无网络权限、无服务器、无账号、无广告 SDK，属于纯离线单机工具；**建议先在后台按实际填写，若后台强制校验备案号，联系小米单应用客服说明纯单机情形**；若仍要求备案，请本人通过工信部备案系统/接入服务商完成，**不要填写或编造不存在的备案号**。
- [ ] **备份发布密钥**（见 `keystore/README.md`）。密钥或密码丢失后无法再以同一开发者身份更新已上架应用。
- [ ] 准备**软著证书/电子版权证书**扫描件、个人身份证件等后台要求的资质文件。

## 2. 提审前本地检查（已完成，可复跑）

```powershell
# 1) APK 包名、版本、签名、权限
F:\Study\toolchains\android-sdk\build-tools\36.0.0\apksigner.bat verify --print-certs dist\zhunchi-1.2.0.apk
F:\Study\toolchains\android-sdk\build-tools\36.0.0\aapt2.exe dump badging dist\zhunchi-1.2.0.apk
F:\Study\toolchains\android-sdk\build-tools\36.0.0\aapt2.exe dump permissions dist\zhunchi-1.2.0.apk

# 2) 线上隐私政策必须 200 且内容为当前版本
curl.exe -sI https://m-y-chen.github.io/zhunchi/privacy.html
# 页面应出现：cmy / myaiwa@outlook.com / 2026-12-30 / 10 个条款

# 3) 校验 APK 哈希
certutil -hashfile dist\zhunchi-1.2.0.apk SHA256
# 应为 718b4c194e5de70b4861ab6ddb7320bb3c16b7e451c93295cedba7ce336169d4
```

- [x] 版本：1.2.0 / versionCode 4；`application-label:'准尺'`；`minSdk 26` / `targetSdk 36`。
- [x] 签名：`CN=cmy, OU=Zhunchi, O=cmy, C=CN`，**非** Android Debug 证书；证书 SHA-256 `8DEFCDDA…D7D118`。
- [x] 权限：只有 `com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`（签名级内部权限），无 INTERNET / 无用户权限。
- [x] 单元测试：72 / 72；Android Lint：0 errors；`assembleRelease` 成功。
- [x] 模拟器合规回归：`tools/qa/compliance.mjs`（release）50 / 50；`tools/qa/markers.mjs`（release）57 / 57。
- [x] 官网：46 项站点测试；230 项浏览器检查；12 个 axe 状态 0 违规；隐私页 axe 0 违规。
- [x] 隐私政策 URL 已在公网可访问（部署后复核）；并随 `site/privacy.html` 进入 Pages 产物。

## 3. 小米后台创建应用（按顺序）

1. 登录[小米澎湃OS开发者平台](https://dev.mi.com/xiaomihyperos/console/) → 应用管理 → 创建应用。
2. 应用名称填 **准尺**；包名填 **com.zhunchi.ruler**。包名创建后不可改，请核对。
3. 上传 APK：选择 `dist/zhunchi-1.2.0.apk`。上传后核对系统解析出的包名、版本、签名与权限。
4. 填基础信息：
   - 应用分类：工具 → 实用工具；免费。
   - 一句话简介、应用介绍、关键词、版本更新说明：复制 [`LISTING.md`](LISTING.md)（一句话 24 字；关键词 8 个）。
   - 联系邮箱：myaiwa@outlook.com；开发者显示名称：cmy（与账号资料一致）。
5. 上传图标：`icon-512.png`；上传 5 张截图（按 `LISTING.md` 的顺序）。
6. 隐私与权限：
   - 隐私政策 URL：`https://m-y-chen.github.io/zhunchi/privacy.html`
   - 权限说明：应用不申请用户权限、不联网；仅内部签名级权限（按实际解析结果填写）。
   - 是否采集个人信息：否；数据仅本地 SharedPreferences。
   - 是否含广告：否（如实填写）。
   - 测试账号：无需填写。
7. 资质：上传软著证书（或小米认可的电子版权认证），按后台要求上传身份证/实名信息；若后台要求 APP 备案号，按第 1 节说明处理，**不要编造**。
8. 提交审核。小米开发者身份审核与 App 审核通常各 1–3 个工作日；实际以平台为准。审核期间保持隐私政策 URL 可访问、邮箱可收信。

## 4. 审核常见驳回点与应对

| 可能的驳回 | 处理 |
|---|---|
| App 名称与软著/商店名称不一致 | 软著、商店标题、桌面标签统一为「准尺」；若软著写「准尺屏幕直尺」，请与受理机构确认改名或与后台沟通，不要 P 图 |
| 隐私政策无法访问 / 内容与 App 不一致 | 确认 `privacy.html` 在线；政策条款、版本 2026-12-30、开发者 cmy、邮箱、权限说明与 App 内完全一致；可附本仓库测试与截图说明 |
| 未提供隐私同意弹窗 / 默认同意 | 已实现：首次启动必须先勾选再点击「同意并继续」；不同意可退出；未经同意不进入测量界面；附首启截图与 `tools/qa` 记录 |
| 使用调试证书签名 | 已改用个人正式发布密钥；证书 `CN=cmy`；提交前用 `apksigner verify --print-certs` 复核 |
| 截图尺寸/数量不符合 | 已提供 5 张 1080×1920 PNG（每张 <5 MB）；上传时原图上传，不要裁切成 1080×2400 |
| 权限与隐私说明不符 | 实际只有内部签名级权限；如后台要求填写权限说明，按实际填写「不申请用户权限/不联网；AndroidX 内部签名权限用于动态接收器隔离」 |
| APP 备案要求 | 纯离线单机应用，按小米备案指引与客服确认；若必须备案，再走正规备案，不填写虚假备案号 |
| 旧包签名冲突 | 小米侧不会遇到；本机若装过调试签名旧版，需先卸载再装 v1.2.0 |
| 应用市场认为功能过于简单/同质 | 强调实物校准 + 物理像素刻度 + A/B 双标线 + 五种单位；可附官网与说明书；如被要求补充功能，再按反馈调整 |

## 5. 审核通过后

- [ ] 保留 `keystore/zhunchi-release.jks` 与 `keystore.properties` 的离线备份，不要上传 GitHub、网盘公开链接或聊天工具。
- [ ] 任何后续版本沿用同一签名与包名，并递增 `versionCode`；同步更新 `PrivacyPolicy.VERSION`（若政策变化）、官网隐私页与商店隐私链接。
- [ ] 每次发版重新跑：`testDebugUnitTest`、`lintDebug`、`assembleRelease`、`tools/qa/compliance.mjs`、`tools/qa/markers.mjs`、站点 `npm test` 与浏览器 QA。
- [ ] 在真实小米手机上安装一次 v1.2.0，核对首启同意、隐私页、校准、A/B 标线、旋转、卸载重装与低版本 Android（如可用）。
- [ ] 若未来加入联网、账号、云端同步、统计或广告 SDK，必须重新评估 APP 备案、隐私政策与同意流程。

## 6. 本次未完成 / 需注意

- **小米后台提交本身**需要你本人登录、实名认证、上传证件并点击提交；本仓库不包含你的身份证号、地址、电话、小米账号密码或验证码。
- **软著证书/APP 备案号尚未取得**；素材包可供申请使用，但不能代替官方证书或备案。若后台硬性要求，需等证书/备案完成后再提审。
- 真实小米手机上的物理精度需实机复核；模拟器 QA 不能替代实物称量。
- 商店规则、字段名和资质要求可能调整，请以提交当天后台与官方页面为准。
