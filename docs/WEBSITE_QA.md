# 准尺产品官网 · 验证记录

> **历史版本记录（v1.2.1，2026-12-30）**：本文记录的 230 项浏览器检查、axe 14 状态与线上核对针对 v1.2.1 站点。v1.3.0 官网只运行了 `npm test`（46/46），**未重跑浏览器自动化/axe**；当前状态见 [`QA_TOOLBOX_130.md`](QA_TOOLBOX_130.md) 与 [`../site/README.md`](../site/README.md)。

- 验证日期：2026-12-30（Asia/Shanghai）
- 站点目录：[`site/`](../site/)
- 线上地址：<https://m-y-chen.github.io/zhunchi/> · 隐私政策：<https://m-y-chen.github.io/zhunchi/privacy.html> · 仓库：<https://github.com/M-Y-chen/zhunchi>
- 本地服务器：`node site/serve.mjs` → `http://127.0.0.1:4173/`（隐私页 `http://127.0.0.1:4173/privacy.html`）
- 浏览器：Google Chrome 158（headless，桌面 1440×1000 / 1280 / 1024 / 820 / 768；移动 390 / 360 / 320，DPR 2）
- 自动化：Puppeteer Core 24、`@axe-core/puppeteer`、Node 24；另含站点自带的 Node 单元/内容/隐私政策测试
- 原始输出：
  - [`docs/qa/website-browser-qa.txt`](qa/website-browser-qa.txt)（既有 78 项回归）
  - [`docs/qa/website-markers-browser-qa.txt`](qa/website-markers-browser-qa.txt)（A/B 标线与移动端 152 项）
  - [`docs/qa/website-privacy-qa.txt`](qa/website-privacy-qa.txt)（隐私政策页与首页入口）
  - [`docs/qa/website-axe.txt`](qa/website-axe.txt)（14 个状态的 axe 结果）
- 本次发布：v1.2.1 · 开发者陈名洋 / Chen Mingyang · 隐私政策版本 2026-12-30.1 · APK 1,060,594 字节 · SHA-256 `C3908109C9E262F9B313DA1B3C27700E64F8728FF3E8EC012C89FC18AA121E8A`

## 结论

**通过。**

| 检查 | 结果 |
|---|---|
| `cd site && npm test` | **46 / 46** 通过（ruler-core 19 + site-content 13 + privacy-policy 14） |
| 既有浏览器回归（`existing-qa.mjs`） | **78 / 78** 通过，0 console / page / request error |
| A/B 标线与移动端专项（5 个套件） | **152 / 152** 通过（desktop 66、flow 29、extra 17、synthetic 6、mobile 34） |
| 浏览器端到端合计 | **230 / 230** 通过，0 console error / pageerror / requestfailed |
| 隐私政策页（`privacy.html`） | HTTP 200；中英文各 10 个条款；开发者陈名洋 / Chen Mingyang；版本 2026-12-30.1；无脚本、无远程资源；320–1440 px 无横向溢出；首页入口可跳转；axe 桌面/移动 **0 violations** |
| axe-core（WCAG 2 A/AA + 2.1 A/AA + best-practice） | **14 个状态均为 0 violations**（含 320 px 英文移动端与隐私政策页） |
| 页面横向溢出（320–1440 px，中英文） | 无 |
| APK 下载文件完整性（本地 + 线上） | 1,060,594 字节；ZIP；MIME 正确；SHA-256 与页面展示一致 |
| 「无广告 / ad-free」及测试/QA 宣传清理 | 当前官网页脚/正文/截图/OG 中无「无广告」「单元测试」「全部通过」「测试构建」「站点测试」「QA 报告」「模拟器」等公开宣传表述（历史 QA 原始记录除外） |
| 签名说明与包一致 | 官网说明为「开发者 陈名洋 的正式发布密钥」；APK 证书为 v1.2.0 起沿用的同一把密钥（主题 `CN=cmy`，历史密钥标识；非 debug）；旧调试签名版本提示先卸载。 |
| GitHub Pages 自动部署 | run #7 全部步骤成功（`deploy` job success），部署提交 `3cf71e8` |
| 线上地址 HTTPS 访问 | 200；HTTP 自动 301 跳转 HTTPS；首页、隐私页、CSS/JS/WebP/OG 图与 APK 全部 200；旧版 zhunchi-1.2.0.apk 返回 404 |

> 浏览器 QA 依赖本机 Chrome 与 `puppeteer-core`，脚本放在 `tools/webqa/`（本地工具目录，不随仓库发布；`site/tests/` 中的 46 个测试无需浏览器和第三方依赖，可随时运行）。

## 1. 站点自带测试（46）

```text
cd site
npm test
```

- `ruler-core.test.mjs`（19）：五种单位的刻度规则、标签、边界与长量程、校准互逆/钳制、参照物适配；A/B 标线默认值、可见范围换算、拖动钳制（0 ≤ A ≤ B ≤ 可见范围）、添加 B 的 30 mm / 右边缘规则、移除 B、翻转镜像与拖动反算；cm / mm / in / ft / mil 距离格式与单小数 mm 换算。
- `site-content.test.mjs`（13）：中英字典键集一致；英文无空值；HTML 与 JS 中引用的全部 `data-i18n` 键存在；本地资源存在；无内联脚本、无远程第三方资源；绝对 URL 仅允许本站与 GitHub 仓库；canonical / OG / Twitter 图片指向线上 HTTPS 地址；图片均有 `alt`；ID 唯一；标线与校准按钮齐全；标线播报复用既有 live region。
- `privacy-policy.test.mjs`（14）：`privacy.html` 独立可索引；开发者陈名洋 / Chen Mingyang、邮箱、版本 2026-12-30.1、日期、包名、公开 URL；中英文各 10 个条款标题与关键披露；无脚本、无内联样式、无远程资源、外链仅限本站与 `mailto:`；语义与锚点；首页 `#privacy` 保留并新增完整政策入口与页脚链接；与原生 `PrivacyPolicy.kt` 的条款、摘要、版本、日期、身份字段同步；Pages 工作流复制 `privacy.html`；不虚构备案号/公司名/地址/电话。

## 2. 浏览器端到端（230）与隐私页检查

### 2.1 既有 78 项回归（全部通过）

覆盖：默认中文与语言切换、标题/元信息/唯一 `<h1>`、按钮可访问名称；Canvas 尺寸与 aria；五种单位切换；翻转；校准面板（参照切换、滑块、±1 px、拖动端点、保存、刷新持久化、清除）；DPR 变化（1 → 2 → 1）使校准失效并恢复；画廊 8 张筛选、灯箱、键盘操作和翻译；复制 SHA；APK 下载 200/MIME/大小/哈希/ZIP；320–1440 px 无横向溢出；移动菜单。

### 2.2 A/B 标线专项 152 项（全部通过）

| 套件 | 通过 | 覆盖 |
|---|---|---|
| `desktop.mjs` | 66 / 66 | 初始 A-only、添加/删除 B、鼠标拖动 A/B、读数、五种单位、翻转镜像、窗口缩放钳制、中英切换、axe |
| `flow.mjs` | 29 / 29 | 校准保存/清除、DPR 失效（A/B 不丢）、键盘微调（A / B、翻转方向）、无 B 时键盘移动 A 后再添加 B |
| `extra.mjs` | 17 / 17 | 标签优先命中、重叠错开、拖出画布、校准后刷新、已校准状态的 A/B 与中英文案、axe |
| `synthetic.mjs` | 6 / 6 | 不冒泡的 `pointerup` / `pointercancel` 仍正确落位并播报 |
| `mobile.mjs` | 34 / 34 | 触摸拖动、点按不位移、390/360/320 px 中英文布局、最长读数 `1181 mil`、按钮不被遮挡、axe |

### 2.3 隐私政策页（`privacy.html`）

- HTTP 200；`<title>`、`h1` 唯一；中文 `#zh` 与英文 `#en` 各 10 个条款；开发者陈名洋 / Chen Mingyang、邮箱、版本 2026-12-30.1、生效/更新日期 2026-12-30、包名、公开 URL、`mailto:` 均在页面中；无脚本、无内联样式、无远程图片/字体；CSS 与图标均为本地资源。
- 首页隐私区底部「阅读完整隐私政策」与页脚「隐私政策」可进入 `privacy.html`；浏览器自动化点击入口成功跳转。
- 320 / 390 / 768 / 1024 / 1440 px 下 `scrollWidth <= innerWidth`；重定向/锚点、长 URL 与权限名换行正常；无控制台或请求错误。
- axe 桌面与移动：**0 violations**（隐私页品牌链接移除覆盖式 `aria-label`，保留可见文字作为可访问名称）。

## 3. axe-core 无障碍

以下 **14 个状态**运行 `wcag2a / wcag2aa / wcag21a / wcag21aa / best-practice`，全部 **0 violations**：

```text
=== desktop zh: 0 violations ===
=== desktop en: 0 violations ===
=== desktop zh calibration mode: 0 violations ===
=== mobile zh: 0 violations ===
=== axe desktop zh idle (A only): 0 violations ===
=== axe desktop zh with A+B: 0 violations ===
=== axe desktop en with A+B: 0 violations ===
=== axe desktop zh calibration mode: 0 violations ===
=== axe desktop zh calibrated with A+B: 0 violations ===
=== axe desktop en calibrated with A+B: 0 violations ===
=== axe mobile 390 zh with A+B: 0 violations ===
=== axe mobile 320 en with A+B: 0 violations ===
=== axe privacy desktop: 0 ===
=== axe privacy mobile: 0 ===
```

首轮（v1.0.0）修复：小字对比度、页脚标题层级、画廊缩略图 alt 重复、品牌链接 label-in-name。  
v1.1.0 修复：320 px 下 `.formula__code` / `.cmd` 可横向滚动但不可聚焦（加 `tabindex="0"`）。  
v1.2.0 修复：隐私页品牌链接移除覆盖式 `aria-label`，让可见文字成为可访问名称。  
v1.2.1：无新增 axe 问题；隐私页开发者与版本更新后重新扫描桌面/移动，仍为 0 violations。

## 4. 本轮（v1.2.1）变更

- **开发者实名同步**：App、App 内隐私政策、官网隐私页与首页相关文案由 `cmy` 统一改为 **陈名洋 / Chen Mingyang**；与华为个人开发者账号实名一致。
- **隐私政策版本**：`2026-12-30` → `2026-12-30.1`；生效/更新日期仍为 2026-12-30；页面 facts、中英文正文、页脚与首页卡片同步；老用户升级 App 后会重新确认政策。
- **APK 与下载**：`zhunchi-1.2.1.apk`（1,060,594 字节，SHA-256 `C3908109…121E8A`）；旧 1.2.0 链接 404；官网签名/FAQ 文案改为开发者陈名洋的正式发布密钥。
- **截图**：`first-run.webp`、`about.webp` 使用 v1.2.1 新实拍（About 显示陈名洋）；`privacy-policy.png` / `privacy-policy-mobile.png` 更新为新版本页面；网站桌面/移动实拍重新拍摄。
- **测试同步**：站点隐私测试与原生 `PrivacyPolicy.kt` 字段继续自动比对（版本、日期、开发者、邮箱、条款）；46 项站点测试、230 项浏览器检查、14 个 axe 状态全部通过。
- **公开文案边界**：继续不展示单元测试数量、测试构建或 QA 报告；不写「无广告」宣传语。

## 5. 截图

| 文件 | 内容 |
|---|---|
| [`website-desktop.png`](screenshots/website-desktop.png) | 桌面端 1440×1000 首屏（中文，v1.2.1） |
| [`website-demo.png`](screenshots/website-demo.png) | 在线试尺，已校准 + A/B 双标线 |
| [`website-mobile.png`](screenshots/website-mobile.png) | 移动端 390 CSS px 首屏（DPR 2） |
| [`website-mobile-demo.png`](screenshots/website-mobile-demo.png) | 移动端在线试尺，已校准 + A/B 双标线 |
| [`privacy-policy.png`](screenshots/privacy-policy.png) / [`privacy-policy-mobile.png`](screenshots/privacy-policy-mobile.png) | 公网隐私政策页桌面 / 移动（v1.2.1，开发者陈名洋，版本 2026-12-30.1） |
| [`first-run.png`](screenshots/first-run.png) / [`about.png`](screenshots/about.png) | App v1.2.1 首启隐私同意页 / About 隐私与开发者（陈名洋） |
| [`markers-portrait.png`](screenshots/markers-portrait.png) / [`markers-landscape.png`](screenshots/markers-landscape.png) | App 的 A/B 标线实拍（竖屏 / 横屏） |

## 6. 线上部署验收（v1.2.1）

- **仓库**：`M-Y-chen/zhunchi`（公开，默认分支 `main`），主页字段 `https://m-y-chen.github.io/zhunchi/`。
- **部署提交**：`3cf71e8`（`feat: release v1.2.1 with real-name developer identity`）。
- **部署工作流**：<https://github.com/M-Y-chen/zhunchi/actions/runs/52701535006>（run #7；`Set up job`、`Checkout`、`Configure Pages`、`Assemble the static site`、`Upload Pages artifact`、`Deploy to GitHub Pages`、`Post Checkout`、`Complete job` 全部 success）。Pages 构建类型 `workflow`，`https_enforced=true`。
- **首页**：`https://m-y-chen.github.io/zhunchi/` → HTTP 200，`text/html; charset=utf-8`，**56,236 字节**，`Last-Modified: Wed, 30 Dec 2026 07:16:42 GMT`；`http://` 自动 `301` 跳转 HTTPS。HTML 包含「当前版本 v1.2.1」「zhunchi-1.2.1.apk」、完整 SHA-256、「开发者 陈名洋」、版本 2026-12-30.1 与 `privacy.html` 入口；不含 v1.2.0、旧 APK/hash 或开发者 cmy。线上 HTML 与本地 `site/index.html` 一致。
- **隐私政策**：`https://m-y-chen.github.io/zhunchi/privacy.html` → HTTP 200，`text/html; charset=utf-8`，**32,736 字节**，`Last-Modified: Wed, 30 Dec 2026 07:16:40 GMT`；包含「准尺隐私政策」、陈名洋、Chen Mingyang、myaiwa@outlook.com、版本 2026-12-30.1、十个条款与 `script-src 'none'`；`http://` 301 跳转 HTTPS。线上文件与本地 `site/privacy.html` 一致。
- **资源**：

  | 资源 | 状态 | 类型 / 大小 |
  |---|---|---|
  | `assets/css/styles.css` | 200 | `text/css` / 74,876 B |
  | `assets/js/app.js` | 200 | `application/javascript` / 7,028 B |
  | `assets/js/ruler-demo.js` | 200 | `application/javascript` / 40,334 B |
  | `assets/js/ruler-core.js` | 200 | `application/javascript` / 11,139 B |
  | `assets/js/strings.js` | 200 | `application/javascript` / 41,253 B |
  | `assets/img/og-cover.jpg` | 200 | `image/jpeg` / 90,685 B |
  | `assets/img/screens/ruler-calibrated.webp` | 200 | `image/webp` / 40,208 B |
  | `assets/img/screens/ruler-landscape.webp` | 200 | `image/webp` / 37,412 B |
  | `assets/img/screens/first-run.webp` | 200 | `image/webp` / 89,682 B |
  | `assets/img/screens/about.webp` | 200 | `image/webp` / 133,764 B |
  | `privacy.html` | 200 | `text/html` / 32,736 B |
  | `site.webmanifest` | 200 | `application/manifest+json` / 563 B |

- **APK**：`https://m-y-chen.github.io/zhunchi/download/zhunchi-1.2.1.apk` → 200，`application/vnd.android.package-archive`，**1,060,594 字节**，SHA-256 `C3908109C9E262F9B313DA1B3C27700E64F8728FF3E8EC012C89FC18AA121E8A`，与页面展示一致。
- **旧链接**：`…/download/zhunchi-1.2.0.apk` 返回 404；站内不再有旧版本链接。
- **部署后文档**：本次验收记录与 README/QA_REPORT 通过 docs-only 提交补充，不触发 Pages 重新部署；线上仍是 run #7 部署的 `3cf71e8` 站点产物。

## 7. 已知限制与未覆盖

- 仅在本机 **Chrome 158** 上做浏览器自动化验证；未跑 Safari、Firefox、Edge 真机矩阵。目标为近几年的常青浏览器。
- 网页版直尺依赖浏览器 CSS 像素；缩放、DPR 映射与捏合会改变物理尺寸；保存时记录 DPR/visualViewport 缩放，失效时提示重新校准；网页版只是体验工具。
- 未在真实手机上配合真实银行卡/直尺校准网页版；实际物理精度需实机复核。
- 页面截图中的 App 界面为中文；英文页面翻译网站文案，不翻译 App 实拍图内文字（符合「真实截图」定位）。
- 隐私政策页为无 JS 的双语同页设计：从英文首页进入后顶部仍是中文，使用页内「English」链接跳到 `#en`；不自动切换语言，这是为了在禁用 JS 时仍完整可读。
- 线上地址是 GitHub Pages **项目路径** `https://m-y-chen.github.io/zhunchi/`，不是独立自定义域名；自定义域名需自有域名 + DNS/CNAME 并更新 canonical/OG。
- 站点测试和浏览器 QA 不替代真实用户可用性测试；文案中的精度数字来自 Android App 侧模拟器验证（见 [QA_REPORT.md](QA_REPORT.md) 与 [QA_MARKERS.md](QA_MARKERS.md)），不是浏览器端物理测量结论。
- 隐私政策中的 APP 备案号未填写（本应用为纯离线工具，是否需要备案以华为/小米后台与客服确认为准；不要编造）。
