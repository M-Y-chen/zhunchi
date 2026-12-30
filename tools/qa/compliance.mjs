// Xiaomi / privacy compliance E2E for 准尺.
//
// Covers the first-launch consent gate, the full in-app privacy policy, the
// About developer block, consent persistence and the decline-and-exit path.
//
// Usage:
//   node tools/qa/compliance.mjs                          # debug package
//   $env:QA_PACKAGE='com.zhunchi.ruler'; node tools/qa/compliance.mjs
//
// The script clears app data first and finishes in a consented state so the
// marker QA can be run straight afterwards.

import { execFileSync } from "node:child_process";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..", "..");
const ADB =
  process.env.QA_ADB ||
  path.join(process.env.ANDROID_HOME || "F:\\Study\\toolchains\\android-sdk", "platform-tools", "adb.exe");
const SERIAL = process.env.QA_SERIAL || "emulator-5554";
const PACKAGE = process.env.QA_PACKAGE || "com.zhunchi.ruler.debug";
const ACTIVITY = `${PACKAGE}/com.zhunchi.ruler.MainActivity`;
const OUT = path.join(ROOT, "tools", "qa", "artifacts", "compliance");
const REMOTE_UI = "/sdcard/zhunchi-compliance-ui.xml";
const REMOTE_SHOT = "/sdcard/zhunchi-compliance-shot.png";
fs.mkdirSync(OUT, { recursive: true });

let pass = 0;
let fail = 0;
const failures = [];
const DEV = "陈名洋";
const EMAIL = "myaiwa@outlook.com";
const POLICY_VERSION = "2026-12-30.1";
const PUBLIC_URL = "https://m-y-chen.github.io/zhunchi/privacy.html";

function adb(...args) {
  return execFileSync(ADB, ["-s", SERIAL, ...args], {
    encoding: "utf8",
    stdio: ["ignore", "pipe", "pipe"],
    timeout: 90000,
  });
}
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));
const log = (line) => console.log(line);

function decode(value) {
  return value.replaceAll("&quot;", '"').replaceAll("&apos;", "'").replaceAll("&lt;", "<").replaceAll("&gt;", ">").replaceAll("&amp;", "&");
}

function parseNodes(xml) {
  const nodes = [];
  for (const match of xml.matchAll(/<node\b([^>]*?)\/?>/g)) {
    const attrs = {};
    for (const item of match[1].matchAll(/([\w-]+)="([^"]*)"/g)) attrs[item[1]] = decode(item[2]);
    const b = /^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$/.exec(attrs.bounds || "");
    if (b) nodes.push({ text: attrs.text || "", desc: attrs["content-desc"] || "", x1: +b[1], y1: +b[2], x2: +b[3], y2: +b[4] });
  }
  return nodes;
}

async function dumpNodes() {
  for (let attempt = 0; attempt < 8; attempt++) {
    try {
      adb("shell", "rm", "-f", REMOTE_UI);
      const out = adb("shell", "uiautomator", "dump", REMOTE_UI);
      if (!/dumped/i.test(out)) throw new Error(out.trim());
      adb("pull", REMOTE_UI, path.join(OUT, "ui-latest.xml"));
      return parseNodes(fs.readFileSync(path.join(OUT, "ui-latest.xml"), "utf8"));
    } catch {
      await sleep(350);
    }
  }
  throw new Error("uiautomator dump failed");
}
const hasText = (nodes, text) => nodes.some((n) => n.text === text);
const hasDesc = (nodes, desc) => nodes.some((n) => n.desc === desc);
const allText = (nodes) => nodes.map((n) => n.text || n.desc).filter(Boolean).join(" | ");
const canvasNode = (nodes) => nodes.find((n) => n.desc.includes("直尺") && n.desc.includes("刻度零点"));

async function waitFor(predicate, label, timeoutMs = 20000) {
  const deadline = Date.now() + timeoutMs;
  let nodes = [];
  while (Date.now() < deadline) {
    if ((await topPackage()) !== PACKAGE) {
      await ensureForeground();
      await sleep(500);
    }
    nodes = await dumpNodes();
    if (predicate(nodes)) return nodes;
    await sleep(300);
  }
  throw new Error(`Timed out waiting for ${label}. Screen: ${allText(nodes).slice(0, 900)}`);
}

function check(condition, label, detail = "") {
  if (condition) {
    pass += 1;
    log(`PASS  ${label}${detail ? ` :: ${detail}` : ""}`);
  } else {
    fail += 1;
    failures.push(label);
    log(`FAIL  ${label}${detail ? ` :: ${detail}` : ""}`);
    throw new Error(`Check failed: ${label}`);
  }
}

async function topPackage() {
  const out = adb("shell", "dumpsys", "activity", "activities");
  const match = /topResumedActivity=ActivityRecord\{[^}]*?u0 ([\w.]+)\//.exec(out);
  return match ? match[1] : "";
}

function startApp() {
  try {
    adb("shell", "am", "start", "-n", ACTIVITY);
  } catch {
    // The shared emulator occasionally has the release package switched to the
    // disabled-user state by another test harness. Re-enable, then relaunch.
    adb("shell", "pm", "enable", PACKAGE);
    adb("shell", "am", "start", "-n", ACTIVITY);
  }
}

async function ensureForeground() {
  if ((await topPackage()) !== PACKAGE) {
    startApp();
    await sleep(900);
  }
}

async function launchApp() {
  startApp();
  await sleep(800);
  for (let attempt = 0; attempt < 8; attempt++) {
    await ensureForeground();
    try {
      const nodes = await dumpNodes();
      if (hasText(nodes, "准尺")) return nodes;
    } catch {
      // Splash transition.
    }
    await sleep(500);
  }
  return waitFor((n) => hasText(n, "准尺"), "app screen");
}

function center(node) {
  return { x: Math.round((node.x1 + node.x2) / 2), y: Math.round((node.y1 + node.y2) / 2) };
}

async function tap(node, label) {
  await ensureForeground();
  const { x, y } = center(node);
  adb("shell", "input", "tap", String(x), String(y));
  await sleep(350);
  log(`tap ${label} @ ${x},${y}`);
}

async function tapText(text, label = text) {
  for (let attempt = 0; attempt < 3; attempt++) {
    await ensureForeground();
    const nodes = await dumpNodes();
    const node = nodes.find((n) => n.text === text);
    if (!node) {
      await waitFor((n) => hasText(n, text), `text ${text}`);
      continue;
    }
    await tap(node, label);
    await sleep(250);
    if ((await topPackage()) === PACKAGE) return;
    // Another app stole window focus during the tap. Bring Zhunchi back; if the
    // control is still on screen the tap did not register, so try again.
    await ensureForeground();
    await sleep(550);
    const after = await dumpNodes();
    if (!hasText(after, text)) return;
  }
  throw new Error(`Could not deliver tap on "${text}"`);
}
async function tapDesc(desc, label = desc) {
  for (let attempt = 0; attempt < 3; attempt++) {
    await ensureForeground();
    const nodes = await dumpNodes();
    const node = nodes.find((n) => n.desc === desc);
    if (!node) {
      await waitFor((n) => hasDesc(n, desc), `desc ${desc}`);
      continue;
    }
    await tap(node, label);
    await sleep(250);
    if ((await topPackage()) === PACKAGE) return;
    await ensureForeground();
    await sleep(550);
    const after = await dumpNodes();
    if (!hasDesc(after, desc)) return;
  }
  throw new Error(`Could not deliver tap on "${desc}"`);
}

async function shot(name) {
  adb("shell", "screencap", "-p", REMOTE_SHOT);
  adb("pull", REMOTE_SHOT, path.join(OUT, `${name}.png`));
  log(`shot ${name}`);
}

async function waitForConsentGate(label = "privacy gate") {
  return waitFor((n) => hasText(n, "同意并继续") && hasText(n, "不同意并退出") && hasText(n, "隐私与权限"), label);
}

async function waitForRuler(label = "ruler screen") {
  return waitFor((n) => !!canvasNode(n) && hasDesc(n, "添加 B 标线"), label);
}

async function checkPolicyScreen(label, shotName) {
  let nodes = await waitFor((n) => hasText(n, "准尺隐私政策") && hasText(n, "隐私政策"), label);
  if (shotName) await shot(shotName);
  let text = allText(nodes);
  // Only visible nodes appear in the accessibility tree; scroll to the bottom
  // and accumulate the text before asserting all ten sections exist.
  for (let i = 0; i < 12; i++) {
    await ensureForeground();
    adb("shell", "input", "swipe", "540", "1950", "540", "550", "380");
    await sleep(450);
    if ((await topPackage()) !== PACKAGE) {
      await ensureForeground();
      await sleep(550);
    }
    nodes = await dumpNodes();
    text += " | " + allText(nodes);
    if (text.includes("十、联系我们") && text.includes("15 个工作日")) break;
  }
  for (const needle of [
    `个人开发者 ${DEV}`,
    EMAIL,
    PUBLIC_URL,
    POLICY_VERSION,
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
    "应用不集成广告、统计、推送、崩溃上报",
  ]) {
    check(text.includes(needle), `${label}: policy contains ${needle}`);
  }
  check(hasDesc(nodes, "返回"), `${label}: has a back control`);
  return nodes;
}

async function main() {
  log("=== 准尺 · 隐私同意与开发者信息 QA ===");
  log(`device=${SERIAL} package=${PACKAGE}`);
  const devices = adb("devices");
  check(new RegExp(`^${SERIAL.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")}\\s+device`, "m").test(devices), "emulator is online");
  adb("shell", "input", "keyevent", "KEYCODE_WAKEUP");
  adb("shell", "wm", "dismiss-keyguard");
  adb("shell", "settings", "put", "system", "user_rotation", "0");
  adb("shell", "pm", "clear", PACKAGE);

  // 1. Fresh launch: gate, explicit choice, policy content.
  await launchApp();
  let nodes = await waitForConsentGate();
  const gateText = allText(nodes);
  check(gateText.includes("先了解隐私"), "first launch shows the privacy gate before the ruler");
  check(gateText.includes(`开发者：${DEV}`) && gateText.includes(EMAIL), "gate shows developer and contact email");
  check(gateText.includes(`隐私政策版本：${POLICY_VERSION}`), "gate shows the policy version");
  check(!canvasNode(nodes), "ruler is not available before consent");
  check(hasDesc(nodes, "我已阅读并同意《准尺隐私政策》"), "gate has an explicit agreement checkbox");
  await shot("01-consent-gate");

  // 2. Tapping the disabled agree button must not pass the gate.
  const agree = nodes.find((n) => n.text === "同意并继续");
  await tap(agree, "disabled agree button");
  await sleep(700);
  nodes = await dumpNodes();
  check(hasText(nodes, "同意并继续") && !canvasNode(nodes), "agree button does nothing until the checkbox is ticked");

  // 3. Full policy from the gate, then back to the gate.
  await tapText("查看完整隐私政策 →", "open full policy from gate");
  await checkPolicyScreen("policy from gate", "02-policy-from-gate");
  await ensureForeground();
  adb("shell", "input", "keyevent", "4");
  await sleep(700);
  nodes = await waitForConsentGate("return to gate from policy");
  check(!canvasNode(nodes), "back from the policy returns to the gate, not the ruler");

  // 4. Explicit checkbox + agree -> ruler; consent version stored.
  await tapDesc("我已阅读并同意《准尺隐私政策》", "consent checkbox");
  await sleep(350);
  await tapText("同意并继续", "agree and continue");
  nodes = await waitForRuler("ruler after consent");
  check(hasDesc(nodes, "添加 B 标线"), "ticking the box and agreeing enters the ruler");
  check(!hasText(nodes, "同意并继续"), "consent gate is gone after agreement");
  if (PACKAGE.endsWith(".debug")) {
    const prefs = adb("shell", "run-as", PACKAGE, "cat", "shared_prefs/zhunchi_prefs.xml");
    check(prefs.includes(`<string name="privacy_consent_version">${POLICY_VERSION}</string>`), "consent version is stored locally", POLICY_VERSION);
  }
  await shot("03-after-consent-ruler");

  // 5. Consent persists across a cold start.
  adb("shell", "am", "force-stop", PACKAGE);
  await sleep(500);
  await launchApp();
  nodes = await waitForRuler("ruler on relaunch");
  check(!hasText(nodes, "同意并继续"), "cold start after consent skips the gate");
  await shot("04-relaunch-ruler");

  // 6. About -> developer block -> full policy -> back.
  await tapDesc("关于与精度说明", "open About");
  nodes = await waitFor((n) => hasText(n, "屏幕直尺 · 版本 1.2.1"), "About version 1.2.1");
  check(hasText(nodes, "屏幕直尺 · 版本 1.2.1"), "About displays version 1.2.1");
  for (let i = 0; i < 4; i++) {
    await ensureForeground();
    adb("shell", "input", "swipe", "540", "1900", "540", "500", "420");
    await sleep(420);
    if ((await topPackage()) !== PACKAGE) {
      await ensureForeground();
      await sleep(500);
    }
  }
  nodes = await waitFor(
    (n) => hasText(n, "隐私与开发者") && hasText(n, DEV) && hasText(n, EMAIL) && hasText(n, "查看完整隐私政策 →"),
    "About privacy/developer block",
  );
  check(hasText(nodes, "隐私与开发者"), "About has a privacy and developer section");
  check(hasText(nodes, DEV), "About shows developer 陈名洋");
  check(hasText(nodes, EMAIL), "About shows contact email");
  await shot("05-about-developer");
  await tapText("查看完整隐私政策 →", "open policy from About");
  await checkPolicyScreen("policy from About", "05b-policy-from-about");
  await ensureForeground();
  adb("shell", "input", "keyevent", "4");
  nodes = await waitForRuler("return to ruler from About policy");
  check(hasDesc(nodes, "添加 B 标线"), "back from About policy returns to the ruler");

  // 7. Decline path: fresh data, decline exits; relaunch shows gate again.
  adb("shell", "pm", "clear", PACKAGE);
  await launchApp();
  nodes = await waitForConsentGate("gate before decline");
  // Use a raw tap here: leaving the app is the expected outcome, so the normal
  // focus-recovery wrapper (which keeps Zhunchi in front) must not run.
  await tap(nodes.find((n) => n.text === "不同意并退出"), "decline and exit");
  let exited = false;
  for (let i = 0; i < 15; i++) {
    await sleep(300);
    if ((await topPackage()) !== PACKAGE) {
      exited = true;
      break;
    }
  }
  check(exited, "declining exits the app without entering the ruler");
  await launchApp();
  nodes = await waitForConsentGate("gate after decline");
  check(hasText(nodes, "同意并继续") && !canvasNode(nodes), "relaunch after declining shows the gate again");

  // 8. Finish in a consented state so marker QA can follow without clearing.
  await tapDesc("我已阅读并同意《准尺隐私政策》", "consent checkbox");
  await sleep(350);
  await tapText("同意并继续", "final consent");
  await waitForRuler("final ruler state");
  await shot("06-final-ruler");

  log("");
  log(`SUMMARY: ${pass}/${pass + fail} checks passed; failures=${fail}`);
}

main()
  .then(() => {
    if (fail > 0) process.exitCode = 1;
  })
  .catch((error) => {
    log("");
    log(`ABORTED: ${error.message}`);
    log(`SUMMARY: ${pass}/${pass + fail} checks passed; failures=${fail + 1}`);
    process.exitCode = 1;
  });
