# 准尺 · 产品网页

`site/` 是准尺的独立静态官网：深墨色「夜里的制图桌」主题、真实 App 截图、一个可校准的网页版直尺，以及下载 / SHA-256 / 隐私 / FAQ。全部内容都是本地 HTML、CSS、JS、图片和字体无关的系统字体，**没有第三方脚本、分析、广告或字体 CDN**。

## 本地预览

需要 Node.js 18+：

```powershell
cd site
node serve.mjs
# 打开 http://127.0.0.1:4173/
```

或 `npm run serve`。请通过 HTTP 预览，不要直接双击 `index.html`：页面使用 ES Modules，`file://` 下浏览器会拦截模块脚本；`serve.mjs` 也会为 `.webp`、`.js`、`.apk` 返回正确的 MIME 类型。

## 页面里有什么

- **Hero**：中文主标语「每一格，都算数。」、真实 App 截图与下载 / 在线试尺入口；中英文切换。
- **功能 Bento**：实物校准示意、绘制公式、五种单位、横竖屏、零点翻转、离线无广告。
- **三步校准**：三步卡片 + 横屏实拍截图。
- **在线试尺（网页版）**：Canvas 绘制，cm / mm / in / ft / mil 五种单位；用银行卡长边、短边或真实直尺 3 / 5 / 10 cm 校准；支持拖动橙色端点、滑块、±1 px 微调、翻转零点、保存到 `localStorage`、清除校准。浏览器缩放或 DPR 变化会让旧校准失效并提示重新校准。
- **界面预览**：8 张真实截图，支持分类筛选、灯箱放大、键盘 ← → / Esc、打开灯箱时切换语言。
- **下载**：内置 [`download/zhunchi-1.0.0.apk`](download/zhunchi-1.0.0.apk)，SHA-256 复制按钮、安装/签名/校验说明。
- **隐私与 FAQ**：0 广告、无网络权限、本地存储、唯一一条 AndroidX 签名级内部权限的说明；9 个常见问题，包括「真的准吗」「为什么英尺是十进制」。
- **双语**：默认中文，右上角切换 EN；`?lang=en` 可直接分享英文页面，选择会记在 `localStorage`。

## 文件结构

```text
site/
├── index.html               # 语义化页面；文案节点带 data-i18n 键
├── serve.mjs                # 零依赖本地预览服务器（正确 MIME）
├── site.webmanifest
├── download/
│   └── zhunchi-1.0.0.apk    # 与 dist/ 同一文件（1,027,826 B）
├── assets/
│   ├── css/styles.css       # 全部样式（含响应式与 reduced-motion）
│   ├── img/
│   │   ├── mark.svg, favicon-32.png, apple-touch-icon.png, icon-192.png, icon-512.png
│   │   ├── og-cover.jpg     # 1200×630 社交分享图
│   │   └── screens/*.webp   # 从 QA 实拍 PNG 压缩而来
│   └── js/
│       ├── strings.js       # 中英文字典（纯数据）
│       ├── i18n.js          # 语言状态、data-i18n 应用、meta 更新
│       ├── ruler-core.js    # 纯函数：单位、刻度、校准数学（Node 可测）
│       ├── ruler-demo.js    # Canvas 直尺 / 校准面板 / 持久化
│       └── app.js           # 导航、画廊灯箱、复制按钮、初始化
├── tests/                   # node:test 测试：刻度数学 + 文案/资源/安全约束
├── package.json
└── README.md
```

## 测试

```powershell
cd site
npm test
```

共 19 个测试：

- `ruler-core.test.mjs`：刻度规则、标签、边界、长量程、校准互逆/钳制、参照物适配。
- `site-content.test.mjs`：中英字典键集一致；HTML 和 JS 引用的全部 `data-i18n` 键存在；本地资源链接存在；无内联脚本、无远程资源、无内联事件；图片都有 alt；ID 唯一；参照物与单位按钮齐全。

浏览器端 QA（需本机 Chrome + Puppeteer，见 `docs/WEBSITE_QA.md`）：78 项检查覆盖桌面 / 移动布局、中英文、在线试尺单位/翻转/校准/持久化/清除、DPR 变化后校准失效/恢复、画廊筛选/灯箱/键盘/翻译、复制 SHA、APK 下载完整性与哈希、移动菜单、320–1440 px 无横向溢出；axe-core 在桌面中文/英文/校准态与移动端均为 **0 violations**。

## 更新 APK 版本时

1. 把新的 APK 复制到 `download/`，同时更新 `dist/`。
2. 修改 `index.html` 中所有 SHA-256 出现处（`sha__value` 文本、`data-copy` 属性）和大小文案（`download.size` 的中英文字典键）。
3. 更新版本号文案：`v1.0.0`、`download.version`、`hero.versionNote` 等；中英文都要改。
4. 运行 `npm test`；本地预览核对下载按钮与校验值。

`site/assets/js/strings.js` 是全部文案的唯一来源；页面默认中文写在 HTML 里（为了无 JS 时也能读），修改文案时请同步 `index.html` 与字典。

## 部署到 GitHub Pages

仓库自带 [`.github/workflows/pages.yml`](../.github/workflows/pages.yml)：

1. 把仓库推到 GitHub（当前分支为 `master`；workflow 同时监听 `main` 与 `master`）。
2. 仓库 **Settings → Pages → Build and deployment → Source** 选择 **GitHub Actions**。
3. 推送 `site/**` 的改动，或手动运行 **Deploy 准尺 site to GitHub Pages**。工作流只发布 `index.html + assets + download + site.webmanifest`，不会把测试与 `package.json` 发布出去。
4. 部署地址形如 `https://<用户名>.github.io/<仓库名>/`。所有链接均为相对路径，放在子路径或根路径都能工作。

如果想把它放到个人站根路径（例如 `https://m-y-chen.github.io/`），把 `site/` 中 `index.html`、`assets/`、`download/`、`site.webmanifest` 复制到个人站仓库根目录即可；注意这不会自动合并/替换现有站点的其他页面。

发布前建议把 `<head>` 中的 `og:image` 改为部署后的绝对 URL（例如 `https://<用户名>.github.io/<仓库名>/assets/img/og-cover.jpg`），因为多数社交平台抓取相对路径时不可靠；`<link rel="canonical">` 也可按最终域名补上。目前没有写死仓库地址或 GitHub 链接，避免出现不可用的按钮。

## 网页版直尺的边界

- 浏览器只能读取 CSS 像素，无法知道真实屏幕 DPI；必须用实物校准。
- 校准与 CSS 像素/缩放绑定：保存时记录 `devicePixelRatio` 与 `visualViewport.scale`；浏览器缩放（Ctrl +/-）、页面捏合或拖到不同 DPI 显示器后，旧校准会失效并提示重新校准。
- 网页版提供直尺 3 / 5 / 10 cm 参照；窄屏会自动选放得下的最短可用参照，并禁用「放不下」的选项（带提示）。
- 网页版刻度位置同样由 `offsetMm × pxPerMm` 计算，精度校验见 `docs/WEBSITE_QA.md`；但受浏览器缩放与屏幕 DPI 映射影响，**只适合体验与粗略测量**，精密测量请用 Android App 并实物复核。
- 网页版校准存在浏览器 `localStorage` 的 `zhunchi.web.ruler.v1`；清除站点数据或点「清除校准」即可删除；不上传任何地方。
