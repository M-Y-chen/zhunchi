# 准尺产品官网 · 验证记录

- 验证日期：2026-12-30（Asia/Shanghai）
- 站点目录：[`site/`](../site/)
- 线上地址：<https://m-y-chen.github.io/zhunchi/> · 仓库：<https://github.com/M-Y-chen/zhunchi>
- 本地服务器：`node site/serve.mjs` → `http://127.0.0.1:4173/`
- 浏览器：Google Chrome 158（headless，桌面 1440×1000 / 1280 / 1024 / 820 / 768；移动 390 / 360 / 320，DPR 2）
- 自动化：Puppeteer Core 24、`@axe-core/puppeteer`、Node 24；另含站点自带的 Node 单元/内容测试
- 原始输出：[`docs/qa/website-browser-qa.txt`](qa/website-browser-qa.txt)、[`docs/qa/website-axe.txt`](qa/website-axe.txt)

## 结论

**通过。**

| 检查 | 结果 |
|---|---|
| `cd site && npm test` | **20 / 20** 通过 |
| 浏览器端到端脚本（`tools/webqa/qa.mjs`） | **78 / 78** 通过，0 console error / pageerror / requestfailed |
| axe-core（WCAG 2 A/AA + 2.1 A/AA + best-practice；桌面中文、英文、校准态、移动中文） | **0 violations** |
| 页面横向溢出（320–1440 px，中英文） | 无 |
| APK 下载文件完整性 | HTTP 200；1,027,826 字节；SHA-256 与页面展示一致 |
| GitHub Pages 自动部署 | Actions run #1 全部步骤成功（`deploy` job success） |
| 线上地址 HTTPS 访问 | 200；HTTP 自动 301 跳转 HTTPS；页面、CSS/JS/WebP/OG 图与 APK 全部 200 |

> 浏览器 QA 脚本依赖本机 Chrome 与 `puppeteer-core`，放在 `tools/webqa/`（本地工具目录，不随仓库发布；`site/tests/` 中的 20 个测试无需浏览器和第三方依赖，可随时运行）。

## 1. 站点自带测试（20）

```text
cd site
npm test
```

- `ruler-core.test.mjs`（10）：五种单位刻度规则、标签格式、边界与长量程、校准互逆、钳制、参照物偏好与适配。
- `site-content.test.mjs`（10）：中英字典键完全一致；英文无空值；HTML 与 JS 中引用的所有 `data-i18n` 键都存在；全部本地资源路径存在；无内联脚本、无远程第三方资源、无内联事件；绝对 URL 仅允许本站与 GitHub 仓库；canonical / OG / Twitter 图片指向线上 HTTPS 地址；所有图片有 `alt`；ID 唯一；校准参照与单位按钮齐全。

## 2. 浏览器端到端（78）

覆盖内容：

**文档、语言与可访问性基础**

- 默认中文（`zh-CN`）、标题、唯一 `<h1>`、所有按钮/链接具备可访问名称、无未翻译的字典键。
- 切换 EN：标题、`html lang`、Hero 文案、导航、元信息更新；切回中文恢复。
- 所有图片解码成功；无控制台错误、页面异常或请求失败。

**在线试尺（网页版）**

- 初始状态为未校准；Canvas 实际像素尺寸与 CSS 尺寸正确；`aria-label` 描述单位、零点方向与状态。
- cm / mm / in / ft / mil 切换（测试覆盖 mil 与 cm 的 aria、选中态；其余由核心测试覆盖刻度规则）。
- 翻转零点：Canvas aria、按钮 aria 与状态同步；再次点击恢复。
- 校准面板：只选中一个参照；滑块 min/max 合理；说明文案对应参照；Canvas aria 提及拖动端点。
- 「+1 px」5 次使参照跨度精确 +5 px，读数按 `span / refMm` 更新。
- 鼠标拖动橙色端点 −30 px → 跨度减少约 30 px（允许 ±2 px 取整误差）。
- 保存：返回直尺、状态「已校准」、`localStorage` 中 scale 与 `span / refMm` 一致、记录 `refId/dpr/zoom`、出现「重新校准」与「清除校准」、aria 反映已校准。
- 刷新后校准持久化；切换 EN 后状态、按钮、清除链接、Canvas aria 同步翻译。
- 清除校准：状态回「系统估算，尚未校准」，`localStorage` 清空，按钮与标签恢复。
- DPR 变化（模拟浏览器缩放 / 换到不同 DPI 显示器）：DPR 从 1 变 2 后显示「显示缩放已变化，请重新校准」，状态不再是已校准；DPR 恢复为 1 后又自动恢复原校准。实现上用 `matchMedia("(resolution: …dppx)")` 监听 + 轻量环境轮询，兼容不触发 resize 的浏览器。
- 移动端窄屏：自动选择放得下的参照（实测选「银行卡短边」，禁用「银行卡长边」与「直尺 10 cm」并显示「放不下」）；触摸拖动把手有效；保存后状态与本地存储正确。

**画廊与灯箱**

- 8 张截图默认全部可见；「单位」筛选后剩 3 张。
- 打开灯箱：标题/计数/图片/alt 正确；「下一张」只在筛选后的集合内移动。
- 灯箱打开时切换语言：标题与关闭按钮 aria 同步翻译。
- Esc、关闭按钮均可关闭；「全部」筛选恢复 8 张。

**下载、复制与响应式**

- 复制按钮反馈「已复制」，剪贴板内容与页面 SHA-256 一致（大小写不敏感比对）。
- APK 链接返回 200、MIME 为 Android 安装包类型；文件为 ZIP；大小 1,027,826 字节；SHA-256 与页面一致（`0fd3504c…4ea675`）。
- 1440 / 1280 / 1024 / 820 / 768 / 390 / 360 / 320 px 均无横向溢出（中英文）。
- 移动菜单：可打开；含语言切换与下载 CTA；语言切换生效；点击链接或再次点击按钮后关闭，`aria-expanded` 更新。

## 3. axe-core 无障碍

在以下 4 个状态运行 `wcag2a / wcag2aa / wcag21a / wcag21aa / best-practice`：

```text
desktop zh: 0 violations
desktop en: 0 violations
desktop zh (calibration mode): 0 violations
mobile zh: 0 violations
```

首轮扫描发现并修复的项（均复测为 0）：

| 问题 | 修复 |
|---|---|
| `.ruler-hint` / `.ruler-note` 小号灰字对比度 4.22–4.32（低于 4.5） | 将 `--faint` 从 `#7b786e` 提亮为 `#908d82`，所有次级小字更清晰 |
| 页脚栏目标题 `<h4>` 跳过 `<h3>`，标题层级不连续 | 改为 `<h3>`，保持视觉样式不变 |
| 画廊按钮内图片 `alt` 与下方 caption 文本重复 | 缩略图改为 `alt=""`，按钮的可访问名称由 caption 提供；灯箱图片打开时动态使用当前 caption 作为 alt |
| 顶栏/页脚品牌链接 `aria-label="准尺首页"` 未包含可见文字，label in name 不匹配 | 移除覆盖式 `aria-label`，直接用可见品牌文字作为链接名 |

其余检查（颜色对比、按钮/链接名称、表单控件标签、对话框名称、区域标签、语言属性、目标尺寸等）无违规。

## 4. 验证过程中发现并修复的问题

- **移动菜单里语言切换不见**：最初在 ≤980 px 隐藏了 `.site-header .lang-switch`，连菜单内的那份也隐藏了。改为只隐藏 `.site-header__actions .lang-switch`，菜单内语言切换正常显示。
- **移动菜单只占半屏**：给移动菜单设置 `height: calc(100dvh - var(--header-h))` 与内部滚动，打开后占满剩余视口。
- **已校准后「清除校准」呈系统灰色按钮**：`<button>` 继承浏览器默认按钮底色；为 `button.textlink` 重置边框/背景，现为透明文字按钮。
- **小字对比度、标题层级、画廊 alt 重复、品牌链接 label 不匹配**：见上一节；修复后 axe 全绿。

## 5. 截图

| 文件 | 内容 |
|---|---|
| [`website-desktop.png`](screenshots/website-desktop.png) | 桌面端 1440×1000 首屏（中文） |
| [`website-demo.png`](screenshots/website-demo.png) | 在线试尺，已校准态（`3.785 px/mm`） |
| [`website-mobile.png`](screenshots/website-mobile.png) | 移动端 390 CSS px 首屏（DPR 2） |
| [`website-mobile-demo.png`](screenshots/website-mobile-demo.png) | 移动端在线试尺，已校准态 |

## 6. 线上部署验收（GitHub Pages）

- **仓库**：`M-Y-chen/zhunchi`（公开，默认分支 `main`），主页字段设为 `https://m-y-chen.github.io/zhunchi/`，Topics 已设置。
- **部署工作流**：<https://github.com/M-Y-chen/zhunchi/actions/runs/52668703826>（run #1；`Checkout`、`Configure Pages`、`Assemble the static site`、`Upload Pages artifact`、`Deploy to GitHub Pages` 全部成功）。
- **部署提交**：`78c9c3e5c7eee6115d1e248499d8c2a9d3b30d51`；Pages 构建类型 `workflow`，`https_enforced=true`。
- **页面**：`https://m-y-chen.github.io/zhunchi/` → HTTP 200（52,951 字节 HTML，`text/html; charset=utf-8`）；`http://` 自动 `301` 跳转 HTTPS。HTML 中包含「每一格」、canonical、绝对 `og:image`、GitHub 仓库链接与 APK 文件名。
- **资源**：

  | 资源 | 状态 | 类型 / 大小 |
  |---|---|---|
  | `assets/css/styles.css` | 200 | `text/css` / 58,077 B |
  | `assets/js/app.js` | 200 | `application/javascript` / 7,028 B |
  | `assets/js/ruler-demo.js` | 200 | `application/javascript` / 23,167 B |
  | `assets/img/og-cover.jpg` | 200 | `image/jpeg` / 87,356 B |
  | `assets/img/screens/ruler-calibrated.webp` | 200 | `image/webp` / 44,366 B |
  | `site.webmanifest` | 200 | `application/manifest+json` / 563 B |

- **APK**：`https://m-y-chen.github.io/zhunchi/download/zhunchi-1.0.0.apk` → 200，`application/vnd.android.package-archive`，**1,027,826 字节**，SHA-256 `0fd3504cd77e71e74405d5bc2d006533f28f5c21c77d27fb3e507b42ae4ea675`，与下载区展示一致。
- **注意**：线上验收完成后仅再更新了 `docs/`（不会触发 `site/**` 的部署路径过滤）；线上页面与上表为当前部署内容。后续任何 `site/**` 推送都会自动重新部署，建议再次按本表复核。

## 7. 已知限制与未覆盖

- 仅在本机 **Chrome 158** 上做浏览器自动化验证；未跑 Safari、Firefox、Edge 真机矩阵。实现使用标准 Canvas 2D、ES Modules、`<dialog>`、CSS `aspect-ratio`/`backdrop-filter` 等现代能力；目标为近几年的常青浏览器。
- 网页版直尺依赖浏览器 CSS 像素；浏览器缩放、系统 DPR 映射与捏合缩放会改变物理尺寸。保存时会记录 DPR 与 visualViewport 缩放，失效时显示「显示缩放已变化，请重新校准」，但它仍是体验工具，不能替代 App 的物理像素绘制。
- 未在真实手机上配合真实银行卡/直尺校准网页版；这不影响页面逻辑，但实际物理精度需自行验证。
- 页面截图中的 App 界面为中文；英文页面翻译的是网站文案，不翻译 App 实拍图内的文字（符合「真实截图」的定位）。
- 线上地址是 GitHub Pages **项目路径** `https://m-y-chen.github.io/zhunchi/`，不是独立自定义域名；`https://m-y-chen.github.io/` 根路径仍属于 LearnHarness 站点。如需独立域名，需要自有域名 + DNS/CNAME 配置，并同步更新 canonical / OG 地址（步骤见 [`site/README.md`](../site/README.md)）。
- 自定义域名、CDN、访问统计等未配置（统计明确不做）；部署仅依赖 GitHub Pages 官方 HTTPS。
- 站点测试和浏览器 QA 不替代真实用户可用性测试；文案中的精度数字来自 Android App 侧模拟器验证（见 [QA_REPORT.md](QA_REPORT.md)），不是浏览器端物理测量结论。
