# 准尺 · 发布签名说明（本地私密，不要提交）

本目录保存 **准尺 Android 正式发布密钥**。密钥文件和密码**不在 Git 仓库中**（`.gitignore` 已排除 `*.jks` 与根目录 `keystore.properties`）。

## 文件

| 文件 | 位置 | 说明 |
|---|---|---|
| 密钥库 | `keystore/zhunchi-release.jks` | PKCS12；RSA 4096；别名 `zhunchi`；有效期 10000 天 |
| 签名配置 | `keystore.properties`（项目根目录） | 含 storeFile / storePassword / keyAlias / keyPassword；**切勿提交或外发** |
| 本说明 | `keystore/README.md` | 可提交；不含任何密码 |

## 证书信息（公开信息，可写入商店/软著材料）

- 主题（DN）：`CN=cmy, OU=Zhunchi, O=cmy, C=CN`（v1.2.0 起沿用的历史密钥标识；应用开发者在 v1.2.1 起为实名陈名洋。证书主题不随商店开发者显示名改变，**不要为此重新生成密钥**）
- 证书 SHA-256：`8DEFCDDACF465BF36462157AA3C4179BA4B24006106E17285100F1562DD7D118`
- 证书 SHA-1：`C21A5EC4B19BF4B73662FAE3F9F26D0AF512FFC6`
- 证书 MD5：`614C99F7C89F8CD15001C36DF6553CA4`
- 首次用于：准尺 v1.2.0（versionCode 4，2026-12-30）；v1.2.1（versionCode 5）与 **v1.3.0（versionCode 6，2027-01-01）**沿用同一密钥

> 以上指纹可用 `apksigner verify --print-certs dist/zhunchi-1.3.0.apk` 复核。

## 必须做的备份

1. 将 `keystore/zhunchi-release.jks` 与 `keystore.properties` **一起**复制到至少两个离线安全位置（如加密 U 盘、密码管理器附件、离线硬盘），确保只有你本人可访问。
2. **不要**提交到 GitHub、公开网盘、聊天群或发给他人；不要截图密码。
3. 不要修改或重新生成密钥来「覆盖」旧密钥。后续所有版本必须继续用这一把密钥签名；丢失后将无法更新已上架应用（通常只能换包名重新上架）。
4. 若怀疑密钥/密码泄露，立即更换签名并联系应用商店说明；已发布版本无法追溯更换。

## 构建方式

- 构建机需存在 `keystore.properties` 与密钥文件，且密码与你备份的一致。`assembleRelease` 会读取它们并使用正式签名；**缺少配置时 release 不再回退到 debug 签名**（会产出未签名包，避免误传）。
- v1.3.0（2027-01-01）的构建与验证：
  ```powershell
  .\gradlew.bat testDebugUnitTest lintDebug assembleRelease
  apksigner verify --print-certs app\build\outputs\apk\release\app-release.apk
  ```
- v1.1.1 及更早的 APK 是调试证书签名，与 v1.2.x/v1.3.0 不兼容升级；旧安装需先卸载。v1.2.0、v1.2.1 与 v1.3.0 使用同一正式密钥，可覆盖升级。

## 重新生成（仅当灾难恢复且确认要换新密钥时）

```powershell
keytool -genkeypair -v -keystore keystore\zhunchi-release.jks -storetype PKCS12 `
  -alias zhunchi -keyalg RSA -keysize 4096 -validity 10000 `
  -dname "CN=cmy, OU=Zhunchi, O=cmy, C=CN"
```
随后重新填写 `keystore.properties`。**注意：换新密钥会导致无法覆盖安装旧版本、也无法更新已上架应用。**
