import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync, existsSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { STRINGS } from "../assets/js/strings.js";
import { REFERENCES } from "../assets/js/ruler-core.js";

const here = dirname(fileURLToPath(import.meta.url));
const siteRoot = resolve(here, "..");
const html = readFileSync(join(siteRoot, "index.html"), "utf8");
const jsFiles = ["app.js", "i18n.js", "ruler-demo.js", "ruler-core.js", "strings.js"].map(
  (name) => ({
    name,
    source: readFileSync(join(siteRoot, "assets/js", name), "utf8"),
  }),
);

test("Chinese and English dictionaries cover exactly the same keys", () => {
  const zhKeys = Object.keys(STRINGS.zh).sort();
  const enKeys = Object.keys(STRINGS.en).sort();
  assert.deepEqual(enKeys, zhKeys);
  assert.ok(zhKeys.length > 100);
});

test("no dictionary value is empty in English except intentional title fragments", () => {
  const allowedEmpty = new Set(["hero.title2"]);
  for (const [key, value] of Object.entries(STRINGS.en)) {
    if (allowedEmpty.has(key)) continue;
    assert.ok(typeof value === "string" && value.trim().length > 0, `empty English string for ${key}`);
  }
  for (const [key, value] of Object.entries(STRINGS.zh)) {
    assert.ok(typeof value === "string" && value.trim().length > 0, `empty Chinese string for ${key}`);
  }
});

test("every data-i18n key in index.html exists in both languages", () => {
  const attr = "data-i18n(?:-aria-label|-title|-alt|-placeholder)?";
  const regex = new RegExp(`${attr}="([^"]+)"`, "g");
  const keys = [...html.matchAll(regex)].map((match) => match[1]);
  assert.ok(keys.length > 80);
  for (const key of keys) {
    assert.ok(key in STRINGS.zh, `missing zh key: ${key}`);
    assert.ok(key in STRINGS.en, `missing en key: ${key}`);
  }
});

test("every i18n key referenced from JS exists in both dictionaries", () => {
  const regex =
    /["']((?:demo|meta|nav|brand|gallery|download|faq|hero|feat|features|steps|privacy|cta|footer|a11y|stats)\.[A-Za-z0-9.]+)["']/g;
  const keys = new Set();
  for (const file of jsFiles) {
    for (const match of file.source.matchAll(regex)) keys.add(match[1]);
  }
  assert.ok(keys.size > 25);
  for (const key of keys) {
    assert.ok(key in STRINGS.zh, `missing zh key used in JS: ${key}`);
    assert.ok(key in STRINGS.en, `missing en key used in JS: ${key}`);
  }
});

test("local href/src links resolve to real files", () => {
  const regex = /\b(?:href|src)="([^"]+)"/g;
  let count = 0;
  for (const match of html.matchAll(regex)) {
    const target = match[1];
    if (target.startsWith("#") || target.startsWith("http") || target.startsWith("data:") || target.startsWith("mailto:")) {
      continue;
    }
    count += 1;
    const file = target.split("#")[0].split("?")[0];
    assert.ok(existsSync(join(siteRoot, file)), `missing local asset: ${target}`);
  }
  assert.ok(count > 15);
});

test("the page has no inline scripts or remote third-party resources", () => {
  assert.equal(/<script(?![^>]*\bsrc=)[^>]*>/i.test(html), false, "inline script found");
  assert.equal(/<(?:script|img)[^>]+src="https?:\/\//i.test(html), false, "remote script or image found");
  assert.equal(/<link[^>]+rel="stylesheet"[^>]+href="https?:\/\//i.test(html), false, "remote stylesheet found");
  assert.equal(/\son[a-z]+\s*=/i.test(html), false, "inline event handler found");
  // Absolute URLs are allowed only for metadata / links back to our own
  // canonical site and GitHub repository (never third-party assets).
  const absolute = [...html.matchAll(/(?:src|href)="(https?:\/\/[^"]+)"/g)].map((match) => match[1]);
  assert.ok(absolute.length >= 5);
  assert.ok(
    absolute.every(
      (url) =>
        url.startsWith("https://m-y-chen.github.io/zhunchi/") ||
        url.startsWith("https://github.com/M-Y-chen/zhunchi"),
    ),
    `unexpected external URL: ${absolute.filter((url) => !url.startsWith("https://m-y-chen.github.io/zhunchi/") && !url.startsWith("https://github.com/M-Y-chen/zhunchi"))}`,
  );
});

test("canonical, Open Graph and Twitter image point at the live HTTPS site", () => {
  assert.ok(html.includes('<link rel="canonical" href="https://m-y-chen.github.io/zhunchi/">'));
  assert.ok(html.includes('<meta property="og:url" content="https://m-y-chen.github.io/zhunchi/">'));
  assert.match(html, /<meta property="og:image" content="https:\/\/m-y-chen\.github\.io\/zhunchi\/assets\/img\/og-cover\.jpg">/);
  assert.match(html, /<meta name="twitter:image" content="https:\/\/m-y-chen\.github\.io\/zhunchi\/assets\/img\/og-cover\.jpg">/);
  assert.ok(html.includes('https://github.com/M-Y-chen/zhunchi'));
});

test("all images declare alt text", () => {
  const images = [...html.matchAll(/<img\b[^>]*>/g)].map((match) => match[0]);
  assert.ok(images.length > 10);
  for (const image of images) {
    assert.ok(/\balt="/.test(image), `missing alt: ${image.slice(0, 90)}`);
  }
});

test("IDs are unique", () => {
  const ids = [...html.matchAll(/\bid="([^"]+)"/g)].map((match) => match[1]);
  const duplicates = ids.filter((id, index) => ids.indexOf(id) !== index);
  assert.deepEqual([...new Set(duplicates)], []);
});

test("all calibration reference IDs are present in the markup", () => {
  for (const reference of REFERENCES) {
    assert.ok(html.includes(`data-ref="${reference.id}"`), `missing reference button: ${reference.id}`);
  }
  for (const unit of ["cm", "mm", "in", "ft", "mil"]) {
    assert.ok(html.includes(`data-unit="${unit}"`), `missing unit button: ${unit}`);
  }
});
