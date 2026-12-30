# 准尺 · 产品网页

**线上地址：<https://m-y-chen.github.io/zhunchi/>** · **仓库：<https://github.com/M-Y-chen/zhunchi>**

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
- **功能 Bento**：实物校准示意、绘制公式、五种单位、横竖屏、A/B 双标线自动读数（含翻转镜像）、离线无广告。
- **三步校准**：三步卡片 + 横屏实拍截图。
- **在线试尺（网页版）**：Canvas 绘制，cm / mm / in / ft / mil 五种单位；用银行卡长边、短边或真实直尺 3 / 5 / 10 cm 校准；支持拖动橙色端点、滑块、±1 px 微调、翻转零点、保存到 `localStorage`、清除校准。直尺上的橙色 A 线是可拖动的起点，点「添加 B」加入青色终点 B 后，控制区实时读出 A→B 距离（当前单位 + 非 mm 时的 `≈ mm` 换算；未校准时标注「系统估算」，校准后由下方状态行显示「已校准」）。A/B 可用鼠标、触摸或键盘方向键（Shift + 方向键调 A）微调，始终 A ≤ B；翻转零点时 A/B 随刻度一起镜像，距离不变。A/B 位置不写入 `localStorage`，刷新后回到 A = 0、B 未添加。浏览器缩放或 DPR 变化会让旧校准失效并提示重新校准，但不会丢失 A/B。
- **界面预览**：8 张真实截图，支持分类筛选、灯箱放大、键盘 ← → / Esc、打开灯箱时切换语言。
- **下载**：内置 [`download/zhunchi-1.1.0.apk`](download/zhunchi-1.1.0.apk)，SHA-256 复制按钮、安装/签名/校验说明。
- **隐私与 FAQ**：0 广告、无网络权限、本地存储、唯一一条 AndroidX 签名级内部权限的说明；10 个常见问题，包括「真的准吗」「为什么英尺是十进制」「A/B 标线怎么用」。
- **双语**：默认中文，右上角切换 EN；`?lang=en` 可直接分享英文页面，选择会记在 `localStorage`。

## 文件结构

```text
site/
├── index.html               # 语义化页面；文案节点带 data-i18n 键
├── serve.mjs                # 零依赖本地预览服务器（正确 MIME）
├── site.webmanifest
├── download/
│   └── zhunchi-1.1.0.apk    # 与 dist/ 同一文件（1,044,210 B）
├── assets/
│   ├── css/styles.css       # 全部样式（含响应式与 reduced-motion）
│   ├── img/
│   │   ├── mark.svg, favicon-32.png, apple-touch-icon.png, icon-192.png, icon-512.png
│   │   ├── og-cover.jpg     # 1200×630 社交分享图
│   │   └── screens/*.webp   # 从 QA 实拍 PNG 压缩而来
│   └── js/
│       ├── strings.js       # 中英文字典（纯数据）
│       ├── i18n.js          # 语言状态、data-i18n 应用、meta 更新
│       ├── ruler-core.js    # 纯函数：单位、刻度、校准数学、A/B 标线几何与读数格式（Node 可测）
│       ├── ruler-demo.js    # Canvas 直尺 / A/B 标线绘制与拖动 / 校准面板 / 持久化
│       └── app.js           # 导航、画廊灯箱、复制按钮、初始化
├── tests/                   # node:test 测试：刻度/标线数学 + 文案/资源/安全约束
├── package.json
└── README.md
```

## 测试

```powershell
cd site
npm test
```

共 32 个测试：

- `ruler-core.test.mjs`（19）：刻度规则、标签、边界、长量程、校准互逆/钳制、参照物适配；A/B 标线默认值、可见范围换算、拖动钳制（0 ≤ A ≤ B ≤ 可见范围）、添加 B 的 30 mm / 右边缘规则、移除 B、翻转镜像与拖动反算；cm / mm / in / ft / mil 距离格式与单小数 mm 换算。
- `site-content.test.mjs`（13）：中英字典键集一致；HTML 和 JS 引用的全部 `data-i18n` 键存在；本地资源链接存在；无内联脚本、无远程第三方资源、无内联事件；外部绝对 URL 只允许指向本站与 GitHub 仓库；canonical / Open Graph / Twitter 图片指向线上 HTTPS 地址；图片都有 alt；ID 唯一；参照物与单位按钮齐全；标线读数、添加/删除按钮与 aria 结构齐全；标线不进入校准存储；标线播报复用既有 polite live region。

浏览器端 QA（需本机 Chrome + Puppeteer，见 `docs/WEBSITE_QA.md`）：既有 78 项回归（桌面 / 移动布局、中英文、在线试尺单位/翻转/校准/持久化/清除、DPR 变化后校准失效/恢复、画廊筛选/灯箱/键盘/翻译、复制 SHA、APK 下载完整性与哈希、移动菜单、320–1440 px 无横向溢出）全部通过；A/B 标线专项再覆盖 desktop 66、校准/键盘 29、边缘/标签 17、合成指针 6、移动/320 px 34 项，合计 **230 项全部通过**。axe-core 在桌面中文/英文/校准/标线状态与 390/320 px 移动端共 **12 个状态 0 violations**（同时修复了 320 px 下公式与命令代码块不可聚焦的既有问题）。原始输出见 `docs/qa/website-markers-browser-qa.txt`、`docs/qa/website-axe.txt`。

## 更新 APK 版本时

1. 把新的 APK 复制到 `download/`，同时更新 `dist/`。
2. 修改 `index.html` 中所有 SHA-256 出现处（`sha__value` 文本、`data-copy` 属性）和大小文案（`download.size` 的中英文字典键）。
3. 更新版本号文案：`v1.1.0`、`download.version`、`hero.versionNote` 等；中英文都要改。
4. 运行 `npm test`；本地预览核对下载按钮与校验值。

`site/assets/js/strings.js` 是全部文案的唯一来源；页面默认中文写在 HTML 里（为了无 JS 时也能读），修改文案时请同步 `index.html` 与字典。

## 部署到 GitHub Pages

官网已通过仓库自带的 [`.github/workflows/pages.yml`](../.github/workflows/pages.yml) 发布在独立项目路径：**<https://m-y-chen.github.io/zhunchi/>**（仓库 `M-Y-chen/zhunchi`，默认分支 `main`）。发布源为 **GitHub Actions**，不要改回 Deploy from a branch。

更新流程：

1. 修改 `site/**` 后提交并推送到 `main`；工作流会自动运行并重新部署。也可以在 GitHub **Actions** 里手动运行 **Deploy 准尺 site to GitHub Pages**。
2. 工作流只发布 `index.html + assets + download + site.webmanifest` 到 `_site/`，不会把测试、`package.json` 或 `serve.mjs` 发布出去。
3. 等待 Actions 中的 `deploy` job 完成，访问 **<https://m-y-chen.github.io/zhunchi/>** 验证页面与 APK 下载。

- 当前 `<link rel="canonical">`、`og:url`、`og:image`、`twitter:image` 都已指向 `https://m-y-chen.github.io/zhunchi/` 的绝对地址。
- 导航、移动菜单、下载区与页脚都已链接到 `https://github.com/M-Y-chen/zhunchi`（仓库名变更时搜索替换即可）。
- 如果以后迁到个人站根路径（`https://m-y-chen.github.io/`）或自定义域名，需要同步更新 `<head>` 里的 canonical / OG 地址；把 `site/` 的生产文件复制到目标仓库即可，但注意不要覆盖 LearnHarness 主页。
- 如果未来迁到自己的域名：在本仓库 Settings → Pages → Custom domain 填入域名并保存，GitHub 会创建 `CNAME`；在 DNS 提供商处添加 CNAME 记录指向 `m-y-chen.github.io`（根域名用 A 记录指向 GitHub Pages IP），等待校验后开启 HTTPS。`site/` 不需要改路径，只需更新 canonical / OG。

## 网页版直尺的边界

- 浏览器只能读取 CSS 像素，无法知道真实屏幕 DPI；必须用实物校准。
- 校准与 CSS 像素/缩放绑定：保存时记录 `devicePixelRatio` 与 `visualViewport.scale`；浏览器缩放（Ctrl +/-）、页面捏合或拖到不同 DPI 显示器后，旧校准会失效并提示重新校准。
- 网页版提供直尺 3 / 5 / 10 cm 参照；窄屏会自动选放得下的最短可用参照，并禁用「放不下」的选项（带提示）。
- 网页版刻度位置同样由 `offsetMm × pxPerMm` 计算，精度校验见 `docs/WEBSITE_QA.md`；但受浏览器缩放与屏幕 DPI 映射影响，**只适合体验与粗略测量**，精密测量请用 Android App 并实物复核。
- 网页版校准存在浏览器 `localStorage` 的 `zhunchi.web.ruler.v1`；清除站点数据或点「清除校准」即可删除；不上传任何地方。
- A/B 标线以相对刻度零点的物理毫米偏移保存在当前页面内存中，**不写入 `localStorage`**；刷新后恢复 A = 0、B 未添加。未校准或校准因缩放/DPR 变化失效时，A/B 留在原毫米位置，读数标注「系统估算」；校准保存/清除不会移动标线。
- 键盘微调只在画布本身获得焦点时生效：B 存在时方向键移动 B，Shift + 方向键移动 A；B 不存在时方向键移动 A。校准模式下方向键仍只调整校准端点。
