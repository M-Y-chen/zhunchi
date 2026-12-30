# 准尺产品官网 · 验证记录

- 验证日期：2026-12-30（Asia/Shanghai）
- 站点目录：[`site/`](../site/)
- 线上地址：<https://m-y-chen.github.io/zhunchi/> · 仓库：<https://github.com/M-Y-chen/zhunchi>
- 本地服务器：`node site/serve.mjs` → `http://127.0.0.1:4173/`
- 浏览器：Google Chrome 158（headless，桌面 1440×1000 / 1280 / 1024 / 820 / 768；移动 390 / 360 / 320，DPR 2）
- 自动化：Puppeteer Core 24、`@axe-core/puppeteer`、Node 24；另含站点自带的 Node 单元/内容测试
- 原始输出：
  - [`docs/qa/website-browser-qa.txt`](qa/website-browser-qa.txt)（既有 78 项回归）
  - [`docs/qa/website-markers-browser-qa.txt`](qa/website-markers-browser-qa.txt)（A/B 标线与移动端 152 项）
  - [`docs/qa/website-axe.txt`](qa/website-axe.txt)（12 个状态的 axe 结果）
- 本次发布：v1.1.1 · APK 1,044,206 字节 · SHA-256 `5E6F9F7B67A41D5A21272E5777523A5E10CCA49F74316C1C0CC2A1FDDC1186A1`

## 结论

**通过。**

| 检查 | 结果 |
|---|---|
| `cd site && npm test` | **32 / 32** 通过（ruler-core 19 + site-content 13） |
| 既有浏览器回归（`existing-qa.mjs`） | **78 / 78** 通过，0 console / page / request error |
| A/B 标线与移动端专项（5 个套件） | **152 / 152** 通过（desktop 66、flow 29、extra 17、synthetic 6、mobile 34） |
| 浏览器端到端合计 | **230 / 230** 通过，0 console error / pageerror / requestfailed |
| axe-core（WCAG 2 A/AA + 2.1 A/AA + best-practice） | **12 个状态均为 0 violations**（含 320 px 英文移动端） |
| 页面横向溢出（320–1440 px，中英文） | 无 |
| APK 下载文件完整性（本地 + 线上） | 1,044,206 字节；ZIP；MIME 正确；SHA-256 与页面展示一致 |
| 「无广告 / ad-free」文案与截图清理 | 当前 App UI、官网 HTML/文案/翻译/FAQ/隐私/OG 图与新截图中均不再出现；历史 QA 原始记录除外 |
| 公开文案中的测试/QA 表述 | 已移除：首页不再展示「68 个单元测试，全部通过」，也不在画廊、下载区、FAQ 中出现「测试构建 / 站点测试 / QA 报告 / 模拟器校验」|
| GitHub Pages 自动部署 | run #4 全部步骤成功（`deploy` job success），部署提交 `9d65964` |
| 线上地址 HTTPS 访问 | 200；HTTP 自动 301 跳转 HTTPS；页面、CSS/JS/WebP/OG 图与 APK 全部 200 |

> 浏览器 QA 依赖本机 Chrome 与 `puppeteer-core`，脚本放在 `tools/webqa/`（本地工具目录，不随仓库发布；`site/tests/` 中的 32 个测试无需浏览器和第三方依赖，可随时运行）。

## 1. 站点自带测试（32）

```text
cd site
npm test
```

- `ruler-core.test.mjs`（19）：五种单位的刻度规则、标签、边界与长量程、校准互逆/钳制、参照物适配；A/B 标线默认值、可见范围换算、拖动钳制（0 ≤ A ≤ B ≤ 可见范围）、添加 B 的 30 mm / 右边缘规则、移除 B、翻转镜像与拖动反算；cm / mm / in / ft / mil 距离格式与单小数 mm 换算。
- `site-content.test.mjs`（13）：中英字典键集一致；英文无空值；HTML 与 JS 中引用的全部 `data-i18n` 键存在；全部本地资源路径存在；无内联脚本、无远程第三方资源、无内联事件；绝对 URL 仅允许本站与 GitHub 仓库；canonical / OG / Twitter 图片指向线上 HTTPS 地址；图片均有 `alt`；ID 唯一；参照物与单位按钮齐全；标线读数、添加/删除按钮与 aria 结构齐全；标线不进入校准存储；标线播报复用既有 polite live region。

## 2. 浏览器端到端（230）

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

A/B 行为要点：

- A 起点初始在刻度零点；B 默认在 A 后 30 mm（或量程末端），右边缘不足 1 mm 时把 A 左移保证可用跨度；始终 A ≤ B。
- 鼠标/触摸/键盘（方向键调 B，Shift + 方向键调 A）都能调整；指针按下不移动标线，拖动相对抓取点计算。
- 读数为主单位 + 非 mm 时的 `≈ mm`；未校准标注「系统估算」，已校准由下方状态行显示「已校准」；A/B 不写入 `localStorage`，刷新回到 A = 0、无 B；刷新后校准仍保留。
- 翻转时 A/B 随刻度镜像、读数不变；拖动方向随之取反。
- 320 px 下读数条、标签、提示、按钮全部留在卡片内；无横向溢出。

## 3. axe-core 无障碍

在以下 12 个状态运行 `wcag2a / wcag2aa / wcag21a / wcag21aa / best-practice`，全部 **0 violations**：

```text
desktop zh: 0 violations
desktop en: 0 violations
desktop zh (calibration mode): 0 violations
mobile zh: 0 violations
axe desktop zh idle (A only): 0 violations
axe desktop zh with A+B: 0 violations
axe desktop en with A+B: 0 violations
axe desktop zh calibration mode: 0 violations
axe desktop zh calibrated with A+B: 0 violations
axe desktop en calibrated with A+B: 0 violations
axe mobile 390 zh with A+B: 0 violations
axe mobile 320 en with A+B: 0 violations
```

首轮（v1.0.0）扫描发现并修复的项（均复测为 0）：

| 问题 | 修复 |
|---|---|
| `.ruler-hint` / `.ruler-note` 小号灰字对比度 4.22–4.32（低于 4.5） | 将 `--faint` 从 `#7b786e` 提亮为 `#908d82`，所有次级小字更清晰 |
| 页脚栏目标题 `<h4>` 跳过 `<h3>`，标题层级不连续 | 改为 `<h3>`，保持视觉样式不变 |
| 画廊按钮内图片 `alt` 与下方 caption 文本重复 | 缩略图改为 `alt=""`，按钮的可访问名称由 caption 提供；灯箱图片打开时动态使用当前 caption 作为 alt |
| 顶栏/页脚品牌链接 `aria-label="准尺首页"` 未包含可见文字，label in name 不匹配 | 移除覆盖式 `aria-label`，直接用可见品牌文字作为链接名 |

v1.1.0 修复：

| 问题 | 修复 |
|---|---|
| 320 px 下 `.formula__code` 与 `.cmd` 可横向滚动但不可聚焦（`scrollable-region-focusable`） | 为两处代码块加 `tabindex="0"`，键盘可聚焦并横向滚动；320 px 中文/英文移动端复测 0 violations |

## 4. 本轮（v1.1.0 → v1.1.1）变更新增

**v1.1.0（功能）**

- 在线试尺新增 A/B 双标线、读数条、添加/删除按钮、键盘操作与 ARIA 播报；详见 [`site/README.md`](../site/README.md)。
- 新增 `i-markers` 图标与功能卡，Hero 文案、FAQ（新增「A/B 标线怎么用」）、下载说明、统计已同步。
- 新增 v1.1.0 APK、大小、SHA-256、文件名与下载/校验命令。

**v1.1.1（文案整理）**

- App 顶栏副标题由「屏幕直尺 · 无广告」改为「屏幕直尺」；About 隐私段不再出现广告相关措辞；版本 1.1.1（versionCode 3）。
- 官网移除「无广告 / ad-free / No ads / 0 广告」表述：品牌徽标改为「离线 · 本地存储」，Hero 改为「离线、不追踪」，隐私标题改为「0 追踪，0 账号」，FAQ 改为「离线能用吗？需要联网或登录吗？」；原「0 广告」数据位改为「2 条可拖动标线，自动读出距离」。
- 中英文 meta title/description、OG/Twitter 文案、CTA、下载说明同步更新。
- 全部 9 张网站 App 实拍与 README 总览图重新用 v1.1.1 构建拍摄，画面中不再出现「无广告」；`og-cover.jpg` 同步重绘，元数据仍为 1200×630。
- 新 APK SHA-256 `5E6F…86A1`、大小 1,044,206 字节，所有下载与验证命令已更新。
- 官网首页数据条改为「5 种单位 / 4 种校准参照 / 2 条可拖动标线 / 0 网络权限」；画廊文案改为「真实 App 的实拍截图」，下载来源说明只保留源码与构建说明，FAQ 中的单元测试数量、测试构建和模拟器校验数字全部去掉。测试仍保留在仓库与内部 QA 记录中，只是不作为公开宣传文案。

## 5. 截图

| 文件 | 内容 |
|---|---|
| [`website-desktop.png`](screenshots/website-desktop.png) | 桌面端 1440×1000 首屏（中文，v1.1.1，数据条为 5 / 4 / 2 / 0） |
| [`website-demo.png`](screenshots/website-demo.png) | 在线试尺，已校准 + A/B 双标线，`3.00 cm / ≈ 30.0 mm` |
| [`website-mobile.png`](screenshots/website-mobile.png) | 移动端 390 CSS px 首屏（DPR 2） |
| [`website-mobile-demo.png`](screenshots/website-mobile-demo.png) | 移动端在线试尺，已校准 + A/B 双标线 |
| [`markers-portrait.png`](screenshots/markers-portrait.png) / [`markers-landscape.png`](screenshots/markers-landscape.png) | App v1.1.1 的 A/B 标线实拍（竖屏 / 横屏） |
| [`first-run.png`](screenshots/first-run.png) / [`about.png`](screenshots/about.png) | v1.1.1 首次启动 / About（版本 1.1.1） |

## 6. 线上部署验收（v1.1.1 · 公开文案最终版）

- **仓库**：`M-Y-chen/zhunchi`（公开，默认分支 `main`），主页字段 `https://m-y-chen.github.io/zhunchi/`。
- **部署提交**：`9d65964`（`chore(site): remove test counts and QA claims from public copy`）；上一版 `0e0a41c` 已移除「无广告」并更新 APK，本提交只改公开文案与截图。
- **部署工作流**：<https://github.com/M-Y-chen/zhunchi/actions/runs/52684212009>（run #4；`Set up job`、`Checkout`、`Configure Pages`、`Assemble the static site`、`Upload Pages artifact`、`Deploy to GitHub Pages` 全部 success）。Pages 构建类型 `workflow`，`https_enforced=true`。
- **页面**：`https://m-y-chen.github.io/zhunchi/` → HTTP 200，`text/html; charset=utf-8`，**55,383 字节**，`Last-Modified: Wed, 30 Dec 2026 05:07:57 GMT`；`http://` 自动 `301` 跳转 HTTPS。HTML 包含「每一格」「A/B 双标线」「当前版本 v1.1.1」「A/B 标线怎么用」「离线 · 本地存储」「种校准参照」「条可拖动标线」「0 追踪，0 账号」、canonical、绝对 OG 图、GitHub 链接、`zhunchi-1.1.1.apk` 与完整 SHA-256；**不包含「无广告」「0 广告」「ad-free」，也不包含「单元测试」「全部通过」「测试构建」「站点测试」「QA 报告」「模拟器」等内部测试表述**。
- **资源**：

  | 资源 | 状态 | 类型 / 大小 |
  |---|---|---|
  | `assets/css/styles.css` | 200 | `text/css` / 61,354 B |
  | `assets/js/app.js` | 200 | `application/javascript` / 7,028 B |
  | `assets/js/ruler-demo.js` | 200 | `application/javascript` / 40,334 B |
  | `assets/js/ruler-core.js` | 200 | `application/javascript` / 11,139 B |
  | `assets/js/strings.js` | 200 | `application/javascript` / 40,498 B |
  | `assets/img/og-cover.jpg` | 200 | `image/jpeg` / 90,685 B |
  | `assets/img/screens/ruler-calibrated.webp` | 200 | `image/webp` / 40,208 B |
  | `assets/img/screens/ruler-landscape.webp` | 200 | `image/webp` / 37,412 B |
  | `assets/img/screens/first-run.webp` | 200 | `image/webp` / 62,870 B |
  | `assets/img/screens/about.webp` | 200 | `image/webp` / 143,952 B |
  | `site.webmanifest` | 200 | `application/manifest+json` / 563 B |

- **APK**：`https://m-y-chen.github.io/zhunchi/download/zhunchi-1.1.1.apk` → 200，`application/vnd.android.package-archive`，**1,044,206 字节**，SHA-256 `5E6F9F7B67A41D5A21272E5777523A5E10CCA49F74316C1C0CC2A1FDDC1186A1`，与下载区展示一致。
- **旧链接**：`…/download/zhunchi-1.1.0.apk` 与 `…/zhunchi-1.0.0.apk` 均返回 404；站内不再有旧版本链接。
- **线上浏览器冒烟**：Chrome 158 打开线上页面，四条数据为「5 种单位 / 4 种校准参照 / 2 条可拖动标线 / 0 网络权限」，APK 文件名 `zhunchi-1.1.1.apk`、版本 `v1.1.1`；页面正文中「单元测试 / 全部通过 / 测试构建 / 站点测试 / QA 报告 / 模拟器」检测均为 false；下载来源说明为「源码与构建说明随仓库提供」，画廊说明为「真实 App 的实拍截图」，FAQ 第一条不再包含 0.42 px 等内部校验数字；console/page/request 错误为 0。
- **部署后文档**：本次验收记录通过 docs-only 提交补充，不触发 Pages 重新部署；线上页面仍是 `9d65964` 的内容。

## 7. 已知限制与未覆盖

- 仅在本机 **Chrome 158** 上做浏览器自动化验证；未跑 Safari、Firefox、Edge 真机矩阵。实现使用标准 Canvas 2D、ES Modules、`<dialog>`、CSS `aspect-ratio`/`backdrop-filter` 等现代能力；目标为近几年的常青浏览器。
- 网页版直尺依赖浏览器 CSS 像素；浏览器缩放、系统 DPR 映射与捏合缩放会改变物理尺寸。保存时会记录 DPR 与 visualViewport 缩放，失效时显示「显示缩放已变化，请重新校准」，但它仍是体验工具，不能替代 App 的物理像素绘制。
- 未在真实手机上配合真实银行卡/直尺校准网页版；这不影响页面逻辑，但实际物理精度需自行验证。
- 页面截图中的 App 界面为中文；英文页面翻译的是网站文案，不翻译 App 实拍图内的文字（符合「真实截图」的定位）。
- 线上地址是 GitHub Pages **项目路径** `https://m-y-chen.github.io/zhunchi/`，不是独立自定义域名；`https://m-y-chen.github.io/` 根路径仍属于 LearnHarness 站点。如需独立域名，需要自有域名 + DNS/CNAME 配置，并同步更新 canonical / OG 地址（步骤见 [`site/README.md`](../site/README.md)）。
- 自定义域名、CDN、访问统计等未配置（统计明确不做）；部署仅依赖 GitHub Pages 官方 HTTPS。
- A/B 标线只在页面内存中保留，刷新后回到 A = 0、B 未添加；校准与单位偏好仍通过 `localStorage` 持久化。
- 站点测试和浏览器 QA 不替代真实用户可用性测试；文案中的精度数字来自 Android App 侧模拟器验证（见 [QA_REPORT.md](QA_REPORT.md) 与 [QA_MARKERS.md](QA_MARKERS.md)），不是浏览器端物理测量结论。
