# 准尺 · 小米应用商店上架包（v1.2.0）

开发者：**cmy**（个人开发者） · 联系邮箱：**myaiwa@outlook.com** · 应用名称：**准尺**  
包名：`com.zhunchi.ruler` · 版本：`1.2.0`（versionCode `4`） · 隐私政策：<https://m-y-chen.github.io/zhunchi/privacy.html>

| 交付物 | 位置 |
|---|---|
| 正式签名 APK | [`../../dist/zhunchi-1.2.0.apk`](../../dist/zhunchi-1.2.0.apk)（1,060,594 B；SHA-256 `718B4C19…6169D4`） |
| 512 图标 | [`icon-512.png`](icon-512.png) |
| 5 张 1080×1920 截图 | [`screenshots/`](screenshots/) |
| 上架文案（介绍/一句话/关键词/更新说明） | [`LISTING.md`](LISTING.md) |
| 提审清单与常见驳回 | [`SUBMISSION_CHECKLIST.md`](SUBMISSION_CHECKLIST.md) |
| 软著素材包 | [`copyright/`](copyright/)（源代码 60 页 PDF、说明书 10 页 PDF、申请信息） |
| 发布密钥备份说明 | [`../../keystore/README.md`](../../keystore/README.md)（密钥不在仓库） |
| 合规与标线 QA 记录 | [`../../docs/QA_MARKERS.md`](../../docs/QA_MARKERS.md)；复跑脚本 `tools/qa/compliance.mjs`、`tools/qa/markers.mjs` |

## 当前状态

- 应用已完成合规改造：首启隐私同意、App 内完整隐私政策、About 开发者信息、公网隐私政策页、生产签名。
- **尚未提交小米审核**：需要你本人登录小米开发者后台、完成个人实名认证，并使用软著证书（或小米认可的电子版权认证）与后台要求的资质材料提交。
- APP 备案：本应用无网络权限、无服务器，按小米备案指引属于可能无需备案的纯单机工具；以后台校验和客服确认结果为准，勿填写虚假备案号。
- 软著证书/备案号尚未取得；本包提供申请材料，不替代官方证书。

## 重要提醒

1. **发布密钥**：`keystore/zhunchi-release.jks` 与根目录 `keystore.properties` 是后续更新的唯一凭据，已 gitignore；请离线备份两份，不要上传仓库/聊天工具。丢失后无法以同一开发者身份更新已上架应用。
2. **旧版安装**：v1.1.1 及更早 APK 使用调试证书签名，与 v1.2.0 正式签名不一致；手机上如装过旧版，需先卸载再安装 v1.2.0。
3. **截图尺寸**：商店上传请用 `store/xiaomi/screenshots/` 的 1080×1920 PNG，不要直接上传 1080×2400 的文档截图。
4. **文案**：官网与商店文案不写「无广告」；如后台有广告字段，按事实填「否」。
