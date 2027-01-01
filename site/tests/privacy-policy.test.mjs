import test from "node:test";
import assert from "node:assert/strict";
import { existsSync, readFileSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { STRINGS } from "../assets/js/strings.js";

const here = dirname(fileURLToPath(import.meta.url));
const siteRoot = resolve(here, "..");
const repoRoot = resolve(siteRoot, "..");
const privacyPath = join(siteRoot, "privacy.html");
const privacyExists = existsSync(privacyPath);
const privacy = privacyExists ? readFileSync(privacyPath, "utf8") : "";
const indexHtml = readFileSync(join(siteRoot, "index.html"), "utf8");
const workflow = readFileSync(join(repoRoot, ".github/workflows/pages.yml"), "utf8");
const styles = readFileSync(join(siteRoot, "assets/css/styles.css"), "utf8");

/**
 * The privacy page ships without JavaScript, so these tests read it as text.
 * Tags are stripped for content checks; character entities are decoded.
 */
const text = privacy
  .replace(/<script[\s\S]*?<\/script>/gi, " ")
  .replace(/<style[\s\S]*?<\/style>/gi, " ")
  .replace(/<[^>]+>/g, " ")
  .replace(/&amp;/g, "&")
  .replace(/&lt;/g, "<")
  .replace(/&gt;/g, ">")
  .replace(/&quot;/g, '"')
  .replace(/&#39;/g, "'")
  .replace(/\s+/g, " ")
  .trim();

const escapeRegExp = (value) => value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

const VERSION = "2027-01-01.1";
const EFFECTIVE_ZH = "2027年1月1日";
const EFFECTIVE_EN = "January 1, 2027";
const DEVELOPER = "陈名洋";
const DEVELOPER_EN = "Chen Mingyang";
const EMAIL = "myaiwa@outlook.com";
const APP_NAME = "准尺";
const PACKAGE = "com.zhunchi.ruler";
const PUBLIC_URL = "https://m-y-chen.github.io/zhunchi/privacy.html";
const HOME_URL = "https://m-y-chen.github.io/zhunchi/";
const PERMISSION = "com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION";

// Mirrors PrivacyPolicy.sections in app/src/main/java/com/zhunchi/ruler/data/PrivacyPolicy.kt.
const ZH_TITLES = [
  "一、我们收集哪些信息",
  "二、仅在设备本地保存的数据",
  "三、权限说明",
  "四、第三方 SDK 与对外提供",
  "五、数据安全与留存",
  "六、你的权利",
  "七、未成年人保护",
  "八、政策更新",
  "九、官网与网页版试尺",
  "十、联系我们",
];
const EN_TITLES = [
  "1. Information we collect",
  "2. Data stored only on your device",
  "3. Permissions",
  "4. Third-party SDKs and disclosure to others",
  "5. Data security and retention",
  "6. Your rights",
  "7. Protection of minors",
  "8. Policy updates",
  "9. Website and browser demo",
  "10. Contact us",
];

const ZH_DISCLOSURES = [
  "纯离线的现场测量工具箱",
  "不收集、不保存、不上传、不共享任何个人信息",
  "也不要求你注册或登录账号",
  "设备标识符、位置、通讯录、短信、照片、文件或相机",
  "麦克风权限",
  "RECORD_AUDIO",
  "不录音",
  "磁力计",
  "加速度计",
  "测量记录",
  "最多 100 条",
  "SharedPreferences",
  "zhunchi_prefs",
  "px/mm",
  "参照物名称与长度",
  "屏幕签名",
  "保存时间",
  "当前单位偏好",
  "隐私政策同意版本",
  "A/B 标线的位置只在本次使用期间保留在内存中",
  "不写入持久化存储",
  "冷启动后复位",
  "allowBackup=false",
  "云备份或设备迁移",
  "我们没有任何服务器",
  "不声明",
  "INTERNET",
  "签名级内部权限",
  PERMISSION,
  "不集成广告、统计、推送、崩溃上报、登录、支付、地图或社交分享 SDK",
  "也没有任何第三方追踪代码",
  "不会出售、出租、交换",
  "Android 应用沙箱",
  "本地数据会保留到",
  "无需申请账号删除",
  "清除校准数据",
  "未成年人",
  "再次展示隐私同意说明",
  "浏览器 localStorage",
  "zhunchi.web.ruler.v1",
  "zhunchi.lang",
  "GitHub Pages",
  "常规访问日志",
  "IP 地址、请求时间",
  "通常不超过 15 个工作日",
  "2027-01-01",
  EFFECTIVE_ZH,
  DEVELOPER,
  EMAIL,
  PACKAGE,
  PERMISSION,
];

const EN_DISCLOSURES = [
  "fully offline field-measurement toolbox",
  "do not collect, save, upload, or share any personal information",
  "do not ask you to register or sign in",
  "device identifiers, location, contacts, SMS, photos, files, or camera data",
  "microphone permission",
  "RECORD_AUDIO",
  "never recorded",
  "magnetometer",
  "accelerometer",
  "measurement records",
  "maximum of 100 records",
  "no behavioural analytics, personalised recommendations, or automated decision-making",
  "SharedPreferences",
  "zhunchi_prefs",
  "px/mm",
  "reference object name and length",
  "screen signature",
  "time saved",
  "unit preference",
  "privacy policy consent version",
  "A/B marker positions are kept only in memory for the current session",
  "not written to persistent storage",
  "reset after a cold start",
  "allowBackup=false",
  "cloud backup or device migration",
  "do not have any servers",
  "does not declare",
  "INTERNET",
  "signature-level internal permission",
  PERMISSION,
  "no advertising, analytics, push, crash-reporting, sign-in, payment, maps, or social-sharing SDKs",
  "no third-party tracking code",
  "do not sell, rent, exchange",
  "Android app sandbox",
  "uninstalling causes the system to delete the app's private directory",
  "no account-deletion request is needed",
  "Clear calibration data",
  "children or minors",
  "show the privacy consent notice again on next launch",
  "browser's localStorage",
  "zhunchi.web.ruler.v1",
  "zhunchi.lang",
  "GitHub Pages",
  "standard access logs",
  "IP address and request time",
  "within 15 business days",
  "2027-01-01",
  EFFECTIVE_EN,
  DEVELOPER_EN,
  EMAIL,
  PACKAGE,
  PERMISSION,
];

test("privacy.html exists as a standalone, indexable static document", () => {
  assert.ok(privacyExists, "missing site/privacy.html");
  assert.ok(privacy.length > 12000, "privacy.html looks too thin to be a complete policy");
  assert.match(privacy, /^<!DOCTYPE html>\s*<html lang="zh-CN">/);
  assert.match(privacy, /<meta charset="utf-8">/);
  assert.match(privacy, /<meta name="viewport" content="width=device-width, initial-scale=1">/);
  assert.match(privacy, /<meta name="description" content="[^"]+">/);
  assert.match(privacy, /<meta name="robots" content="index, follow">/);
  assert.ok(privacy.includes(`<link rel="canonical" href="${PUBLIC_URL}">`));
  assert.ok(privacy.includes('<meta property="og:url" content="https://m-y-chen.github.io/zhunchi/privacy.html">'));
  assert.ok(privacy.includes('<meta property="og:image" content="https://m-y-chen.github.io/zhunchi/assets/img/og-cover.jpg">'));
  assert.ok(privacy.includes("default-src 'self'"));
  assert.ok(privacy.includes("script-src 'none'"));
});

test("the page identifies the app, developer, version, dates, email and public URL", () => {
  assert.ok(text.includes("准尺隐私政策"), "missing Chinese policy title");
  assert.ok(text.includes("Zhunchi Privacy Policy"), "missing English policy title");
  assert.ok(text.includes(APP_NAME), "missing app name");
  assert.ok(text.includes(PACKAGE), "missing package name");
  assert.ok(text.includes(DEVELOPER), "missing Chinese developer name");
  assert.ok(text.includes(DEVELOPER_EN), "missing English developer name");
  assert.ok(text.includes(EMAIL), "missing contact email");
  assert.ok(text.includes(PUBLIC_URL), "missing public policy URL");

  // Effective date, last-updated date and policy version, in both languages.
  assert.ok(text.includes(VERSION), "missing policy version");
  assert.ok(text.includes(EFFECTIVE_ZH), "missing Chinese date");
  assert.ok(text.includes(EFFECTIVE_EN), "missing English date");
  for (const label of ["版本", "生效日期", "更新日期", "Version", "Effective date", "Last updated"]) {
    assert.ok(text.includes(label), `missing date label: ${label}`);
  }
  assert.ok(privacy.includes('<time datetime="2027-01-01">'), "dates should use machine-readable <time> elements");

  // Full email as selectable link text plus a mailto: link.
  assert.ok(
    privacy.includes(`<a href="mailto:${EMAIL}">${EMAIL}</a>`),
    "contact email must be visible link text with a mailto: target",
  );
  assert.ok(privacy.includes(`<dt>联系邮箱</dt>`));
  assert.ok(privacy.includes(`<dt>Email</dt>`));
  assert.ok(privacy.includes(`<dt>开发者</dt>`));
  assert.ok(privacy.includes(`<dt>Developer</dt>`));
});

test("the Chinese policy contains all ten native section headings in order with a table of contents", () => {
  assert.equal(ZH_TITLES.length, 10);
  ZH_TITLES.forEach((title, index) => {
    const number = index + 1;
    assert.ok(
      privacy.includes(`<h3 id="zh-${number}-title">${title}</h3>`),
      `missing Chinese heading ${number}: ${title}`,
    );
    assert.ok(
      privacy.includes(`<a href="#zh-${number}">${title}</a>`),
      `missing Chinese table-of-contents link ${number}: ${title}`,
    );
    assert.ok(
      privacy.includes(`<section class="legal-section" id="zh-${number}" aria-labelledby="zh-${number}-title">`),
      `missing Chinese section wrapper ${number}`,
    );
  });
  assert.equal([...privacy.matchAll(/<section class="legal-section" id="zh-\d+"/g)].length, 10);
});

test("the English policy contains all ten section headings in order with a table of contents", () => {
  assert.equal(EN_TITLES.length, 10);
  EN_TITLES.forEach((title, index) => {
    const number = index + 1;
    const safe = escapeRegExp(title);
    assert.ok(
      privacy.includes(`<h3 id="en-${number}-title">${title}</h3>`),
      `missing English heading ${number}: ${title}`,
    );
    assert.ok(
      new RegExp(`<a href="#en-${number}">${safe}</a>`).test(privacy),
      `missing English table-of-contents link ${number}: ${title}`,
    );
    assert.ok(
      privacy.includes(`<section class="legal-section" id="en-${number}" aria-labelledby="en-${number}-title">`),
      `missing English section wrapper ${number}`,
    );
  });
  assert.equal([...privacy.matchAll(/<section class="legal-section" id="en-\d+"/g)].length, 10);
});

test("the Chinese text mirrors the native data-practice disclosures", () => {
  for (const token of ZH_DISCLOSURES) {
    assert.ok(text.includes(token), `missing Chinese disclosure: ${token}`);
  }
  // No fabricated filing number, company, street address or phone number.
  for (const pattern of [/ICP备|ICP证|备案号|公网安备/, /有限公司|有限责任公司|股份有限公司|Co\.,?\s*Ltd/i, /Inc\.|\bLLC\b/, /电话[:：]|热线|\btel:/i]) {
    assert.equal(pattern.test(text), false, `unexpected invented business detail: ${pattern}`);
  }
});

test("the English text mirrors the same data-practice disclosures", () => {
  for (const token of EN_DISCLOSURES) {
    assert.ok(text.includes(token), `missing English disclosure: ${token}`);
  }
});

test("the policy page has no scripts, inline handlers, inline styles or remote resources", () => {
  assert.equal(privacyExists, true);
  assert.equal(/<script\b/i.test(privacy), false, "privacy.html must not contain any <script>");
  assert.equal(/\son[a-z]+\s*=/i.test(privacy), false, "inline event handler found");
  assert.equal(/\sstyle\s*=/i.test(privacy), false, "inline style attribute found");
  assert.equal(
    /<(?:img|iframe|video|audio|source|embed|object)[^>]+src="https?:\/\//i.test(privacy),
    false,
    "remote media found",
  );
  assert.equal(
    /<link[^>]+rel="stylesheet"[^>]+href="https?:\/\//i.test(privacy),
    false,
    "remote stylesheet found",
  );
  // The page must stay readable and fully functional with JavaScript disabled.
  assert.equal(/<noscript\b/i.test(privacy), false, "no-JS fallback should not be needed because there is no JS");
  // CSS load remains local so the page is self-contained.
  assert.ok(privacy.includes('<link rel="stylesheet" href="assets/css/styles.css">'));
  assert.equal(existsSync(join(siteRoot, "assets/css/styles.css")), true);
  // Page-specific styles exist and include narrow-screen adjustments.
  assert.ok(styles.includes(".legal-hero") && styles.includes(".legal-toc") && styles.includes(".legal-section"));
  assert.ok(/@media \(max-width: 640px\)[\s\S]*?\.legal-/.test(styles), "missing mobile rules for the legal page");
});

test("local links resolve and every external link is limited to the project's own site or email", () => {
  const hrefs = [...privacy.matchAll(/\bhref="([^"]+)"/g)].map((match) => match[1]);
  assert.ok(hrefs.length > 20, "expected navigation, content and contact links");
  let localCount = 0;
  for (const target of hrefs) {
    if (target.startsWith("#")) continue;
    if (target.startsWith("mailto:")) {
      assert.equal(target, `mailto:${EMAIL}`, `unexpected mailto target: ${target}`);
      continue;
    }
    if (target.startsWith("http")) {
      assert.ok(
        target.startsWith(HOME_URL),
        `external link must stay on the project site: ${target}`,
      );
      assert.equal(target.startsWith("http://"), false, `insecure external link: ${target}`);
      continue;
    }
    localCount += 1;
    const file = target.split("#")[0].split("?")[0];
    assert.ok(existsSync(join(siteRoot, file)), `missing local asset: ${target}`);
  }
  assert.ok(localCount >= 5, "expected local CSS, manifest and icon links");

  const sources = [...privacy.matchAll(/\bsrc="([^"]+)"/g)].map((match) => match[1]);
  assert.ok(sources.length >= 2, "expected local brand images");
  for (const target of sources) {
    assert.equal(/^https?:\/\//.test(target), false, `remote src not allowed: ${target}`);
    assert.ok(existsSync(join(siteRoot, target)), `missing local image: ${target}`);
    assert.ok(target.startsWith("assets/"), `unexpected src: ${target}`);
  }

  // No remote social/icon/font URLs hiding in meta tags or CSS imports.
  assert.equal(/\burl\(\s*["']?https?:\/\//i.test(privacy), false);
  assert.equal(/<link[^>]+href="https?:\/\/(?!m-y-chen\.github\.io\/zhunchi\/)/i.test(privacy), false);
});

test("the document is semantic and bilingual, with unique IDs and no broken in-page anchors", () => {
  assert.equal([...privacy.matchAll(/<main\b/g)].length, 1);
  assert.ok(privacy.includes('<main id="main">'));
  assert.ok(privacy.includes('<a class="skip-link" href="#main">'), "missing skip link to #main");
  assert.ok(privacy.includes('<html lang="zh-CN">'));
  assert.ok(privacy.includes('<section class="legal-body" id="zh" lang="zh-CN"'));
  assert.ok(privacy.includes('<section class="legal-body legal-body--alt" id="en" lang="en"'));
  assert.ok(privacy.includes('<h2 id="zh-title">准尺隐私政策</h2>'));
  assert.ok(privacy.includes('<h2 id="en-title">Zhunchi Privacy Policy</h2>'));

  // One h1; the two complete language versions each start with an h2.
  assert.equal([...privacy.matchAll(/<h1\b/g)].length, 1);
  const h1 = privacy.match(/<h1\b[^>]*>([\s\S]*?)<\/h1>/)?.[1] || "";
  assert.ok(h1.includes("准尺隐私政策") && h1.includes("Zhunchi Privacy Policy"), "h1 should carry both titles");

  const ids = [...privacy.matchAll(/\bid="([^"]+)"/g)].map((match) => match[1]);
  const duplicates = [...new Set(ids.filter((id, index) => ids.indexOf(id) !== index))];
  assert.deepEqual(duplicates, [], `duplicate IDs: ${duplicates.join(", ")}`);

  // Every href="#..." (including SVG <use> references) must have a target ID.
  const fragments = [...privacy.matchAll(/\bhref="#([^"]+)"/g)].map((match) => match[1]);
  assert.ok(fragments.includes("zh") && fragments.includes("en") && fragments.includes("en-10"));
  for (const id of fragments) {
    assert.ok(ids.includes(id), `anchor target missing: #${id}`);
  }
  // aria-labelledby references must resolve too.
  for (const match of privacy.matchAll(/\baria-labelledby="([^"]+)"/g)) {
    for (const id of match[1].trim().split(/\s+/)) {
      assert.ok(ids.includes(id), `aria-labelledby target missing: ${id}`);
    }
  }
});

test("the page links back to the site home and the download section", () => {
  const homeLinks = [...privacy.matchAll(new RegExp(`href="${escapeRegExp(HOME_URL)}"`, "g"))];
  assert.ok(homeLinks.length >= 3, "expected home links in header, contact and closing sections");
  assert.ok(privacy.includes(`href="${HOME_URL}#download"`), "missing link to the download section");
  assert.ok(privacy.includes(`href="${HOME_URL}#privacy"`), "missing link to the privacy section on the home page");
  assert.ok(text.includes("返回准尺官网"));
  assert.ok(text.includes("Back to Zhunchi home"));
  assert.ok(text.includes("下载 Android APK"));
  assert.ok(privacy.includes(`href="${PUBLIC_URL}"`), "missing self-canonical link in policy facts");
});

test("index.html exposes the full policy while keeping the #privacy anchor and its content intact", () => {
  assert.equal(indexHtml.includes('id="privacy"'), true, "#privacy anchor was removed");
  assert.equal(indexHtml.includes('id="privacy-title"'), true, "privacy section heading was removed");
  assert.equal(indexHtml.includes('class="privacy-grid"'), true, "privacy cards were removed");
  assert.equal(indexHtml.includes('href="#privacy"'), true, "in-page privacy links were removed");

  const privacySection = indexHtml.slice(indexHtml.indexOf('id="privacy"'), indexHtml.indexOf('id="faq"'));
  assert.ok(privacySection.includes('href="privacy.html"'), "privacy section needs a link to privacy.html");
  assert.ok(privacySection.includes('data-i18n="privacy.policyLink"'));
  for (const key of ["privacy.trackTitle", "privacy.netTitle", "privacy.localTitle", "privacy.permTitle", "privacy.footnote"]) {
    assert.ok(privacySection.includes(`data-i18n="${key}"`), `existing privacy copy changed: ${key}`);
  }
  assert.ok(
    indexHtml.includes('<a href="privacy.html" data-i18n="footer.linkPolicy">隐私政策</a>'),
    "footer needs a visible link to the full privacy policy",
  );
  assert.ok(indexHtml.includes('href="download/zhunchi-1.3.0.apk"'), "download link must stay untouched");

  const newKeys = ["privacy.policyTitle", "privacy.policyMeta", "privacy.policyLink", "footer.linkPolicy"];
  for (const lang of ["zh", "en"]) {
    for (const key of newKeys) {
      assert.ok(
        typeof STRINGS[lang][key] === "string" && STRINGS[lang][key].trim().length > 0,
        `missing ${lang} string: ${key}`,
      );
    }
  }
  assert.ok(STRINGS.zh["privacy.policyLink"].includes("隐私政策"));
  assert.ok(STRINGS.en["privacy.policyLink"].toLowerCase().includes("privacy policy"));
  // Chinese source text in HTML should agree with the dictionary used after switching language.
  for (const key of newKeys) {
    const match = indexHtml.match(new RegExp(`data-i18n="${escapeRegExp(key)}">([^<]+)<`));
    assert.ok(match, `markup missing data-i18n node: ${key}`);
    assert.equal(match[1], STRINGS.zh[key], `Chinese fallback copy drifted for ${key}`);
  }
});

test("the public policy stays in sync with the native PrivacyPolicy.kt source of truth", (t) => {
  const nativePath = join(
    repoRoot,
    "app/src/main/java/com/zhunchi/ruler/data/PrivacyPolicy.kt",
  );
  if (!existsSync(nativePath)) {
    t.skip("native PrivacyPolicy.kt is not present in this checkout");
    return;
  }
  const native = readFileSync(nativePath, "utf8");
  const field = (name) => native.match(new RegExp(`const val ${name} = "([^"]+)"`))?.[1];
  const nativeTitles = [...native.matchAll(/PolicySection\(\s*title = "([^"]+)"/g)].map((m) => m[1]);
  assert.deepEqual(nativeTitles, ZH_TITLES, "Chinese section list drifted from PrivacyPolicy.sections");
  assert.equal(nativeTitles.length, 10);

  assert.equal(field("VERSION"), VERSION);
  assert.equal(field("DEVELOPER_NAME"), DEVELOPER);
  assert.equal(field("CONTACT_EMAIL"), EMAIL);
  assert.equal(field("PUBLIC_URL"), PUBLIC_URL);
  assert.equal(field("APP_NAME"), APP_NAME);
  assert.equal(field("PACKAGE_NAME"), PACKAGE);
  assert.equal(field("EFFECTIVE_DATE"), EFFECTIVE_ZH);
  assert.equal(field("UPDATED_DATE"), EFFECTIVE_ZH);

  // Every native summary bullet should still be visible in the Chinese page.
  const summaryBlock = native.match(/val summary: List<String> = listOf\(([\s\S]*?)\n    \)/)?.[1] || "";
  const summaryLines = [...summaryBlock.matchAll(/"([^"]+)"/g)].map((m) => m[1]);
  assert.equal(summaryLines.length, 5);
  for (const line of summaryLines) {
    assert.ok(text.includes(line), `native summary bullet missing from the page: ${line}`);
  }
});

test("the GitHub Pages workflow copies site/privacy.html into the _site artifact", () => {
  const copyLines = workflow.split(/\r?\n/).filter((line) => /\bcp\b/.test(line));
  assert.ok(
    copyLines.some(
      (line) => /site\/index\.html/.test(line) && /site\/privacy\.html/.test(line) && /_site\//.test(line),
    ),
    "the assemble step must copy privacy.html next to index.html",
  );
  assert.ok(
    copyLines.some((line) => /site\/assets/.test(line) && /site\/download/.test(line) && /_site\//.test(line)),
    "assets and download copying must stay unchanged",
  );
  // Only deployable files belong in the artifact: never tests, the preview server or package metadata.
  for (const forbidden of ["site/tests", "site/package.json", "site/serve.mjs", "site/README.md"]) {
    assert.equal(workflow.includes(forbidden), false, `workflow must not publish ${forbidden}`);
  }
  assert.ok(workflow.includes('- "site/**"'), "site changes should still trigger deployment");
  assert.ok(workflow.includes("upload-pages-artifact@v3") && workflow.includes("deploy-pages@v4"));
});

test("markup is balanced for the document's block and inline elements", () => {
  assert.equal(privacyExists, true);
  const paired = [
    "html",
    "head",
    "body",
    "title",
    "header",
    "main",
    "footer",
    "nav",
    "section",
    "aside",
    "div",
    "dl",
    "dt",
    "dd",
    "ol",
    "ul",
    "li",
    "p",
    "h1",
    "h2",
    "h3",
    "a",
    "span",
    "code",
    "time",
    "svg",
    "symbol",
  ];
  for (const tag of paired) {
    const open = [...privacy.matchAll(new RegExp(`<${tag}(?=[\\s>/])`, "g"))].length;
    const close = [...privacy.matchAll(new RegExp(`</${tag}>`, "g"))].length;
    assert.equal(open, close, `unbalanced <${tag}>: ${open} open vs ${close} close`);
  }
});
