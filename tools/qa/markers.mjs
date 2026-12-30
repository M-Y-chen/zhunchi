// End-to-end QA for the A/B movable-marker measurement feature.
//
// Requires: an online emulator (default emulator-5554), adb, Node 18+.
// Usage:    node tools/qa/markers.mjs
//
// The script drives the *debug* build (com.zhunchi.ruler.debug), clears its data
// first, and then checks: initial state, add/delete B, live readouts while
// dragging A and B, clamping, fanned tags, unit conversion, flip, rotation,
// calibration round-trip, About copy, and cold-start behaviour.
//
// uiautomator is used (rather than Compose test APIs) because it verifies the
// same accessibility tree that a real user / TalkBack sees, and needs no
// instrumentation build. Screenshots and the last UI dump go to
// tools/qa/artifacts/markers/ (git-ignored).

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
const OUT = path.join(ROOT, "tools", "qa", "artifacts", "markers");
const REMOTE_UI = "/sdcard/zhunchi-markers-ui.xml";
const REMOTE_SHOT = "/sdcard/zhunchi-markers-shot.png";

fs.mkdirSync(OUT, { recursive: true });

let pass = 0;
let fail = 0;
const failures = [];

function adb(...args) {
  return execFileSync(ADB, ["-s", SERIAL, ...args], {
    encoding: "utf8",
    stdio: ["ignore", "pipe", "pipe"],
    timeout: 90000,
  });
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function log(line) {
  console.log(line);
}

function decodeXml(value) {
  return value
    .replaceAll("&quot;", '"')
    .replaceAll("&apos;", "'")
    .replaceAll("&lt;", "<")
    .replaceAll("&gt;", ">")
    .replaceAll("&amp;", "&");
}

function parseNodes(xml) {
  const nodes = [];
  for (const match of xml.matchAll(/<node\b([^>]*?)\/?>/g)) {
    const attrs = {};
    for (const a of match[1].matchAll(/([\w-]+)="([^"]*)"/g)) {
      attrs[a[1]] = decodeXml(a[2]);
    }
    const b = /^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$/.exec(attrs.bounds || "");
    if (!b) continue;
    nodes.push({
      text: attrs.text || "",
      desc: attrs["content-desc"] || "",
      clickable: attrs.clickable === "true",
      x1: Number(b[1]),
      y1: Number(b[2]),
      x2: Number(b[3]),
      y2: Number(b[4]),
    });
  }
  return nodes;
}

function allText(nodes) {
  return nodes
    .map((n) => n.text || n.desc)
    .filter(Boolean)
    .join(" | ");
}

async function dumpNodes() {
  for (let attempt = 0; attempt < 8; attempt++) {
    try {
      adb("shell", "rm", "-f", REMOTE_UI);
      const result = adb("shell", "uiautomator", "dump", REMOTE_UI);
      if (!/dumped/i.test(result)) throw new Error(`uiautomator: ${result.trim()}`);
      adb("pull", REMOTE_UI, path.join(OUT, "ui-latest.xml"));
      const xml = fs.readFileSync(path.join(OUT, "ui-latest.xml"), "utf8");
      return parseNodes(xml);
    } catch (error) {
      await sleep(350);
      if (attempt === 7) throw error;
    }
  }
  return [];
}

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

function hasText(nodes, text) {
  return nodes.some((n) => n.text === text);
}

function hasDesc(nodes, desc) {
  return nodes.some((n) => n.desc === desc);
}

function canvasNode(nodes) {
  return nodes.find((n) => n.desc.includes("直尺") && n.desc.includes("刻度零点"));
}

function addButton(nodes) {
  return nodes.find((n) => n.desc === "添加 B 标线");
}

function deleteButton(nodes) {
  return nodes.find((n) => n.desc === "删除 B 标线");
}

function centerOf(node) {
  return { x: Math.round((node.x1 + node.x2) / 2), y: Math.round((node.y1 + node.y2) / 2) };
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
    await sleep(700);
  }
}

async function launchApp() {
  startApp();
  await sleep(600);
  for (let attempt = 0; attempt < 6; attempt++) {
    await ensureForeground();
    try {
      const nodes = await dumpNodes();
      if (hasText(nodes, "准尺")) return nodes;
    } catch {
      // Splash / transition; try again.
    }
    await sleep(500);
  }
  return waitFor((nodes) => hasText(nodes, "准尺"), "ruler screen");
}

async function tapNode(node, label) {
  await ensureForeground();
  const { x, y } = centerOf(node);
  adb("shell", "input", "tap", String(x), String(y));
  await sleep(280);
  if ((await topPackage()) !== PACKAGE) {
    throw new Error(`Focus stolen while tapping ${label}`);
  }
}

async function tapAndWait(finder, predicate, label, timeoutMs = 15000) {
  let lastError = null;
  for (let attempt = 0; attempt < 2; attempt++) {
    try {
      await ensureForeground();
      const nodes = await dumpNodes();
      const node = finder(nodes);
      if (!node) throw new Error(`control not found for ${label}`);
      await tapNode(node, label);
      return await waitFor(predicate, label, timeoutMs);
    } catch (error) {
      lastError = error;
      // Retry only when the tap itself did not reach the app because another
      // window took focus. A state-changing tap whose wait timed out is not
      // repeated, otherwise an add could turn into a delete.
      // Retry only when the tap itself did not reach the app (focus stolen or
      // the control was missing from a transient UI dump). Never repeat a
      // state-changing tap whose confirmation wait timed out.
      if ((!/Focus stolen|control not found/.test(error.message)) || attempt === 1) throw error;
      await sleep(900);
    }
  }
  throw lastError;
}

async function swipe(x1, y1, x2, y2, duration = 700) {
  await ensureForeground();
  adb("shell", "input", "swipe", String(Math.round(x1)), String(Math.round(y1)), String(Math.round(x2)), String(Math.round(y2)), String(duration));
}

/**
 * Wait for a readout, then correct a short drag if adb's injected swipe ended
 * early. The emulator occasionally drops motion samples (especially on a busy
 * host), so a single 200 px swipe may only deliver 130 px. The retry re-grabs
 * the marker from its current position and drags only the remaining distance;
 * a marker that did not move at all still produces the same total motion.
 */
async function ensureReadout(expectedMm, toleranceMm, label, retry, attempts = 3) {
  let lastError = null;
  for (let attempt = 0; attempt < attempts; attempt++) {
    try {
      return await waitForReadout(expectedMm, toleranceMm, label, 7000);
    } catch (error) {
      lastError = error;
      const current = readout(await dumpNodes());
      if (!current || !retry) throw error;
      const moved = await retry(current, attempt);
      if (!moved) throw error;
      log(`INFO  ${label}: read ${current.primary}${current.mmText ? " / " + current.mmText : ""}; corrective drag ${attempt + 1}`);
    }
  }
  throw lastError || new Error(`Timed out waiting for ${label}`);
}

async function shot(name) {
  adb("shell", "screencap", "-p", REMOTE_SHOT);
  adb("pull", REMOTE_SHOT, path.join(OUT, `${name}.png`));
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

async function rotateTo(rotation, expectZeroPlace) {
  adb("shell", "wm", "fixed-to-user-rotation", "enabled");
  adb("shell", "settings", "put", "system", "accelerometer_rotation", "0");
  adb("shell", "settings", "put", "system", "user_rotation", String(rotation));
  const deadline = Date.now() + 30000;
  while (Date.now() < deadline) {
    await sleep(500);
    await ensureForeground();
    try {
      const nodes = await dumpNodes();
      const canvas = canvasNode(nodes);
      if (canvas && canvas.desc.includes(`刻度零点在${expectZeroPlace}`)) return nodes;
    } catch {
      // Rotation transitions can interrupt uiautomator; retry.
    }
  }
  throw new Error(`Timed out waiting for rotation ${rotation} (${expectZeroPlace})`);
}

function fmt(unit, mm) {
  switch (unit) {
    case "cm":
      return `${(mm / 10).toFixed(2)} cm`;
    case "mm":
      return `${mm.toFixed(1)} mm`;
    case "in":
      return `${(mm / 25.4).toFixed(3)} in`;
    case "ft":
      return `${(mm / 304.8).toFixed(3)} ft`;
    case "mil":
      return `${(mm / 0.0254).toFixed(0)} mil`;
    default:
      throw new Error(`unknown unit ${unit}`);
  }
}

const secondary = (mm) => `${mm.toFixed(1)} mm`;
const UNIT_TO_MM = { cm: 10, mm: 1, in: 25.4, ft: 304.8, mil: 0.0254 };

/**
 * Parse the visible readout pair: primary unit text and the "≈ x mm" secondary.
 * Gesture injection is not pixel-perfect (a 300 px swipe typically lands 1–3 px
 * short), so assertions compare millimetres with a small tolerance instead of
 * demanding a specific last digit.
 */
function readout(nodes) {
  const primaryNode = nodes.find((n) => /^[0-9.]+ (cm|mm|in|ft|mil)$/.test(n.text));
  if (!primaryNode) return null;
  const parsed = /^([0-9.]+) (cm|mm|in|ft|mil)$/.exec(primaryNode.text);
  const value = Number.parseFloat(parsed[1]);
  const unit = parsed[2];
  const mmNode = nodes.find((n) => /^≈ [0-9.]+ mm$/.test(n.text));
  const mmSecondary = mmNode ? Number.parseFloat(/^≈ ([0-9.]+) mm$/.exec(mmNode.text)[1]) : null;
  return {
    primary: primaryNode.text,
    unit,
    value,
    mm: value * UNIT_TO_MM[unit],
    mmSecondary,
    mmText: mmNode?.text || "",
  };
}

function waitForReadout(expectedMm, toleranceMm, label, timeoutMs = 12000) {
  return waitFor((nodes) => {
    const r = readout(nodes);
    return r !== null && Math.abs(r.mm - expectedMm) <= toleranceMm && canvasNode(nodes) !== undefined;
  }, label, timeoutMs);
}

async function main() {
  log("=== 准尺 A/B 标线测距 · 模拟器端到端 QA ===");
  log(`device=${SERIAL} package=${PACKAGE}`);
  const devices = adb("devices");
  check(new RegExp(`^${SERIAL.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")}\\s+device`, "m").test(devices), "emulator is online");
  adb("shell", "input", "keyevent", "KEYCODE_WAKEUP");
  adb("shell", "wm", "dismiss-keyguard");

  // Fresh app state.
  adb("shell", "pm", "clear", PACKAGE);
  adb("shell", "settings", "put", "system", "user_rotation", "0");
  adb("shell", "wm", "fixed-to-user-rotation", "enabled");
  adb("shell", "settings", "put", "system", "accelerometer_rotation", "0");
  let nodes = await launchApp();
  if (!canvasNode(nodes)) {
    nodes = await waitFor((n) => hasText(n, "同意并继续"), "first-run privacy gate");
    const checkbox = nodes.find((n) => n.desc === "我已阅读并同意《准尺隐私政策》");
    check(!!checkbox, "first launch shows the privacy consent gate with an unchecked agreement box");
    check(hasText(nodes, "不同意并退出"), "privacy gate offers an explicit decline-and-exit choice");
    await tapNode(checkbox, "consent checkbox");
    await sleep(450);
    nodes = await tapAndWait(
      (n) => n.find((x) => x.text === "同意并继续"),
      (n) => !!canvasNode(n),
      "accept privacy policy",
    );
  }
  await waitFor((n) => hasText(n, "准尺") && canvasNode(n), "fresh ruler screen");
  await shot("01-fresh");

  // Read the actual default px/mm from the calibration screen instead of
  // assuming the emulator's xdpi. Dismiss without saving.
  nodes = await tapAndWait(
    (n) => n.find((x) => x.text === "开始校准"),
    (n) => hasText(n, "保存校准"),
    "open calibration",
  );
  const scaleText = nodes.find((n) => /^[0-9.]+ px\/mm$/.test(n.text));
  check(!!scaleText, "calibration screen reports a starting scale", scaleText?.text);
  const pxPerMm = Number.parseFloat(scaleText.text);
  check(pxPerMm > 1 && pxPerMm < 200, "default px/mm is plausible", scaleText.text);
  nodes = await tapAndWait(
    (n) => n.find((x) => x.desc === "返回直尺"),
    (n) => !!canvasNode(n) && hasText(n, "标线测距 · 系统估算"),
    "return from calibration",
  );
  const densityText = adb("shell", "wm", "density");
  const dpi = Number.parseFloat(/Physical density: ([0-9.]+)/.exec(densityText)?.[1] || "420");
  const dp = dpi / 160;
  log(`pxPerMm=${pxPerMm} densityDpi=${dpi} densityScale=${dp}`);

  // --- 1. Initial state ------------------------------------------------------
  check(hasDesc(nodes, "添加 B 标线"), "fresh state has the add-B control");
  check(hasText(nodes, "标线测距 · 系统估算"), "fresh state shows the idle readout");
  check(hasText(nodes, "点 ＋ 添加终点 B"), "idle readout explains how to add B");
  let canvas = canvasNode(nodes);
  check(canvas.desc.includes("可拖动 A 标线定位起点"), "canvas semantics mentions draggable A", canvas.desc);
  check(!canvas.desc.includes("标记 A 到 B 距离"), "fresh state has no A→B distance");
  check(!hasDesc(nodes, "删除 B 标线"), "fresh state has no delete-B control");

  // --- 2. Add B --------------------------------------------------------------
  nodes = await tapAndWait(
    addButton,
    (n) => hasText(n, fmt("cm", 30)) && hasDesc(n, "删除 B 标线"),
    "add B",
  );
  check(hasText(nodes, "3.00 cm"), "adding B gives the default 3.00 cm span");
  check(hasText(nodes, "≈ 30.0 mm"), "readout includes the millimetre equivalent", "≈ 30.0 mm");
  check(hasText(nodes, "A → B 距离 · 系统估算"), "uncalibrated readout is labelled as an estimate");
  canvas = canvasNode(nodes);
  check(canvas.desc.includes("标记 A 到 B 距离 3.00 cm"), "canvas semantics carries the live distance", canvas.desc);
  await shot("02-added-b");

  // --- 3. Drag B (portrait: horizontal lines move on Y) ----------------------
  let bounds = { left: canvas.x1, top: canvas.y1, right: canvas.x2, bottom: canvas.y2 };
  const centerX = (bounds.left + bounds.right) / 2;
  const originPx = 16 * dp;
  const endPadPx = 14 * dp;
  const zeroTop = bounds.top + originPx;
  const zeroBottom = bounds.bottom - originPx;
  const maxPortraitMm = (bounds.bottom - bounds.top - originPx - endPadPx) / pxPerMm;
  log(`portrait canvas=${bounds.right - bounds.left}x${bounds.bottom - bounds.top} maxSpan=${maxPortraitMm.toFixed(2)} mm`);
  // Drag B down by 300 px => +300/pxPerMm mm.
  const expectedAfterB = 30 + 300 / pxPerMm;
  const bStartY = zeroTop + 30 * pxPerMm;
  await swipe(centerX, bStartY, centerX, bStartY + 300);
  nodes = await ensureReadout(expectedAfterB, 4.0, "B drag readout", async (current) => {
    const targetB = expectedAfterB;
    if (Math.abs(targetB - current.mm) < 0.2) return false;
    await swipe(centerX, zeroTop + current.mm * pxPerMm, centerX, zeroTop + targetB * pxPerMm);
    return true;
  });
  let reading = readout(nodes);
  check(
    Math.abs(reading.mm - expectedAfterB) <= 4.0,
    "dragging B updates the readout live",
    `${reading.primary} / ${reading.mmText} (expected ≈ ${fmt("cm", expectedAfterB)})`,
  );
  check(
    reading.mmSecondary !== null && Math.abs(reading.mm - reading.mmSecondary) <= 0.12,
    "primary and millimetre readouts agree",
    `${reading.primary} vs ${reading.mmText}`,
  );
  check(reading.primary === fmt("cm", reading.mm), "primary cm readout matches the measured span", reading.primary);
  const bAfterDrag = reading.mm;
  await shot("03-drag-b");

  // --- 4. Drag A -------------------------------------------------------------
  // A starts at zero; drag it down by 200 px. Distance = 30 mm + (300-200) px.
  const aYPx = zeroTop;
  const expectedAfterA = bAfterDrag - 200 / pxPerMm;
  await swipe(centerX, aYPx, centerX, aYPx + 200);
  nodes = await ensureReadout(expectedAfterA, 3.5, "A drag readout", async (current) => {
    const currentA = bAfterDrag - current.mm;
    const targetA = bAfterDrag - expectedAfterA;
    if (Math.abs(targetA - currentA) < 0.2) return false;
    await swipe(centerX, zeroTop + currentA * pxPerMm, centerX, zeroTop + targetA * pxPerMm);
    return true;
  });
  reading = readout(nodes);
  check(
    Math.abs(reading.mm - expectedAfterA) <= 3.5,
    "dragging A updates the readout live",
    `${reading.primary} / ${reading.mmText} (expected ≈ ${fmt("cm", expectedAfterA)})`,
  );
  check(
    reading.mmSecondary !== null && Math.abs(reading.mm - reading.mmSecondary) <= 0.12,
    "A drag keeps both readout lines consistent",
    `${reading.primary} vs ${reading.mmText}`,
  );
  const aAfterDrag = bAfterDrag - reading.mm;
  await shot("04-drag-a");

  // --- 5. Clamp A at B + fanned tags ----------------------------------------
  await swipe(centerX, zeroTop + aAfterDrag * pxPerMm, centerX, zeroTop + bAfterDrag * pxPerMm + 300);
  nodes = await ensureReadout(0, 0.05, "A clamped at B", async (current) => {
    const currentA = bAfterDrag - current.mm;
    if (bAfterDrag - currentA < 0.05) return false;
    await swipe(centerX, zeroTop + currentA * pxPerMm, centerX, zeroTop + bAfterDrag * pxPerMm + 300);
    return true;
  });
  check(hasText(nodes, "0.00 cm") && hasText(nodes, "≈ 0.0 mm"), "A cannot cross B; the span bottoms out at zero");
  await shot("05-clamped-fanned-tags");

  // Both tags are fanned 28 dp either side of the shared line. Touch the A tag
  // (left one) and drag up 50 px: A must move (red line above the teal line).
  const sharedAxisY = zeroTop + bAfterDrag * pxPerMm;
  const fanA = { x: bounds.right - 50 * dp, y: sharedAxisY };
  const expectedAfterFanA = 50 / pxPerMm;
  await swipe(fanA.x, fanA.y, fanA.x, fanA.y - 50);
  nodes = await ensureReadout(expectedAfterFanA, 2.2, "A tag drag after overlap", async (current) => {
    const currentA = bAfterDrag - current.mm;
    const targetA = bAfterDrag - expectedAfterFanA;
    if (Math.abs(targetA - currentA) < 0.2) return false;
    await swipe(fanA.x, zeroTop + currentA * pxPerMm, fanA.x, zeroTop + targetA * pxPerMm);
    return true;
  });
  reading = readout(nodes);
  check(
    Math.abs(reading.mm - expectedAfterFanA) <= 2.2,
    "the fanned A tag is still individually draggable",
    `${reading.primary} / ${reading.mmText} (expected ≈ ${fmt("cm", expectedAfterFanA)})`,
  );
  const fanDistance = reading.mm;
  const aAfterFan = bAfterDrag - fanDistance;
  await shot("06-drag-fanned-a");

  // --- 6. Delete B and re-add ------------------------------------------------
  nodes = await tapAndWait(
    deleteButton,
    (n) => hasText(n, "标线测距 · 系统估算") && hasDesc(n, "添加 B 标线"),
    "delete B",
  );
  check(hasText(nodes, "点 ＋ 添加终点 B"), "deleting B returns to the idle readout");
  check(!canvasNode(nodes).desc.includes("标记 A 到 B 距离"), "canvas semantics drops the distance after deletion");
  await shot("07-b-deleted");

  nodes = await tapAndWait(
    addButton,
    (n) => hasText(n, fmt("cm", 30)) && hasDesc(n, "删除 B 标线"),
    "re-add B",
  );
  check(hasText(nodes, "3.00 cm"), "re-adding B restores the default 3.00 cm span");
  await shot("08-b-readded");

  // --- 7. Units --------------------------------------------------------------
  // A is now at its fanned position (45.119 mm); B just re-added at A + 30 mm.
  for (const [unit, label, text] of [
    ["mm", "mm", "30.0 mm"],
    ["in", "in", "1.181 in"],
    ["mil", "mil", "1181 mil"],
    ["ft", "ft", "0.098 ft"],
    ["cm", "cm", "3.00 cm"],
  ]) {
    nodes = await tapAndWait(
      (n) => n.find((x) => x.text === label && x.x1 !== x.x2),
      (n) => hasText(n, text),
      `unit ${unit}`,
    );
    check(hasText(nodes, text), `unit ${unit} readout uses ${text}`, text);
    if (unit !== "mm") {
      check(hasText(nodes, `≈ ${secondary(30)}`), `unit ${unit} keeps the mm equivalent`, secondary(30));
    }
  }

  // --- 8. Flip: markers mirror with the scale; distance unchanged -----------
  const aAfterRead = aAfterFan;
  const bAfterRead = aAfterFan + 30;
  nodes = await tapAndWait(
    (n) => n.find((x) => x.desc === "翻转刻度方向"),
    (n) => canvasNode(n)?.desc.includes("刻度零点在底部"),
    "flip scale",
  );
  check(canvasNode(nodes).desc.includes("标记 A 到 B 距离 3.00 cm"), "flip keeps the readout unchanged", canvasNode(nodes).desc);
  await shot("09-flipped");
  // In flipped portrait B is drawn at zeroBottom - offset*px. Drag it UP 100 px
  // => offset +100/px, so the span grows by 100/px.
  const bFlippedY = zeroBottom - bAfterRead * pxPerMm;
  const expectedAfterFlipDrag = 30 + 100 / pxPerMm;
  await swipe(centerX, bFlippedY, centerX, bFlippedY - 100);
  nodes = await ensureReadout(expectedAfterFlipDrag, 2.5, "B drag while flipped", async (current) => {
    const currentB = aAfterFan + current.mm;
    const targetB = aAfterFan + expectedAfterFlipDrag;
    if (Math.abs(targetB - currentB) < 0.2) return false;
    await swipe(centerX, zeroBottom - currentB * pxPerMm, centerX, zeroBottom - targetB * pxPerMm);
    return true;
  });
  reading = readout(nodes);
  check(
    Math.abs(reading.mm - expectedAfterFlipDrag) <= 2.5,
    "dragging B under flip moves in the mirrored direction",
    `${reading.primary} / ${reading.mmText} (expected ≈ ${fmt("cm", expectedAfterFlipDrag)})`,
  );
  const distanceAfterFlipDrag = reading.mm;
  const flipDragMm = distanceAfterFlipDrag - 30;
  nodes = await tapAndWait(
    (n) => n.find((x) => x.desc === "恢复默认刻度方向"),
    (n) => canvasNode(n)?.desc.includes("刻度零点在顶部"),
    "unflip",
  );
  check(canvasNode(nodes).desc.includes(`标记 A 到 B 距离 ${reading.primary}`), "unflipping preserves the span", reading.primary);
  await shot("10-unflipped");

  // --- 9. Rotation -----------------------------------------------------------
  const bBeforeRotate = aAfterFan + 30 + flipDragMm;
  nodes = await rotateTo(1, "左侧");
  check(canvasNode(nodes).desc.includes(`标记 A 到 B 距离 ${reading.primary}`), "rotating to landscape preserves the span", reading.primary);
  check(hasText(nodes, "A → B 距离 · 系统估算"), "landscape uses the compact A→B readout label");
  check(hasDesc(nodes, "删除 B 标线"), "landscape keeps the delete-B control");
  canvas = canvasNode(nodes);
  bounds = { left: canvas.x1, top: canvas.y1, right: canvas.x2, bottom: canvas.y2 };
  const landZeroX = bounds.left + 16 * dp;
  const landCenterY = (bounds.top + bounds.bottom) / 2;
  const bLandX = landZeroX + bBeforeRotate * pxPerMm;
  const expectedLandscapeDrag = distanceAfterFlipDrag + 100 / pxPerMm;
  await swipe(bLandX, landCenterY, bLandX + 100, landCenterY);
  nodes = await ensureReadout(expectedLandscapeDrag, 2.5, "B drag in landscape", async (current) => {
    const currentB = aAfterFan + current.mm;
    const targetB = aAfterFan + expectedLandscapeDrag;
    if (Math.abs(targetB - currentB) < 0.2) return false;
    await swipe(landZeroX + currentB * pxPerMm, landCenterY, landZeroX + targetB * pxPerMm, landCenterY);
    return true;
  });
  reading = readout(nodes);
  check(
    Math.abs(reading.mm - expectedLandscapeDrag) <= 2.5,
    "dragging B horizontally in landscape updates the readout",
    `${reading.primary} / ${reading.mmText} (expected ≈ ${fmt("cm", expectedLandscapeDrag)})`,
  );
  const landscapeReading = { ...reading };
  await shot("11-landscape-markers");

  // Rotate back; the new B offset still fits the portrait workspace.
  nodes = await rotateTo(0, "顶部");
  const backReading = readout(nodes);
  check(
    backReading !== null && backReading.primary === landscapeReading.primary,
    "rotating back to portrait preserves the span",
    `${landscapeReading.primary} -> ${backReading?.primary}`,
  );
  const finalPrimary = backReading.primary;
  await shot("12-portrait-again");

  // --- 10. Calibration round-trip with markers present ----------------------
  nodes = await tapAndWait(
    (n) => n.find((x) => x.text === "校准刻度" || x.text === "重新校准"),
    (n) => hasText(n, "保存校准"),
    "open calibration with markers",
  );
  nodes = await tapAndWait(
    (n) => n.find((x) => x.text === "直尺 5 cm"),
    (n) => hasText(n, "直尺 5 cm") && hasText(n, "50.00 mm"),
    "select 5 cm reference",
  );
  nodes = await tapAndWait(
    (n) => n.find((x) => x.desc === "伸长标线 1 像素"),
    (n) => hasText(n, "50.00 mm") && !!n.find((x) => /px\/mm$/.test(x.text)),
    "nudge span +1 px",
  );
  const beforeSaveScale = nodes.find((x) => /^[0-9.]+ px\/mm$/.test(x.text))?.text;
  check(!!beforeSaveScale && beforeSaveScale !== scaleText.text, "nudging +1 px changes the calibration scale", `${scaleText.text} -> ${beforeSaveScale}`);
  nodes = await tapAndWait(
    (n) => n.find((x) => x.text === "保存校准"),
    (n) => hasText(n, "已校准") && !!canvasNode(n),
    "save calibration",
  );
  check(hasText(nodes, "已校准"), "calibration is saved");
  check(!hasText(nodes, "A → B 距离 · 系统估算"), "readout is no longer marked as an estimate");
  check(hasText(nodes, "A → B 距离"), "calibrated readout uses the clean A→B label");
  check(canvasNode(nodes).desc.includes("已校准"), "canvas semantics reports calibrated");
  check(canvasNode(nodes).desc.includes(`标记 A 到 B 距离 ${finalPrimary}`), "markers and span survive the calibration round-trip", finalPrimary);
  nodes = await waitFor((n) => hasText(n, "已按实物校准"), "saved notice clears", 8000);
  check(hasText(nodes, "已按实物校准"), "calibration status row is updated after the saved notice clears");
  await shot("13-calibrated-markers");

  // --- 11. About copy / version ---------------------------------------------
  nodes = await tapAndWait(
    (n) => n.find((x) => x.desc === "关于与精度说明"),
    (n) => hasText(n, "屏幕直尺 · 版本 1.2.1"),
    "open About",
  );
  check(hasText(nodes, "屏幕直尺 · 版本 1.2.1"), "About displays version 1.2.1");
  let aboutText = allText(nodes);
  check(aboutText.includes("量程内任意两点都能测"), "About explains the movable A/B markers");
  check(aboutText.includes("添加并拖动 B"), "About includes the new how-to step");
  nodes = await tapAndWait(
    (n) => n.find((x) => x.desc === "关闭说明"),
    (n) => !!canvasNode(n),
    "close About",
  );

  // --- 12. Cold start: calibration persists; markers are intentionally ephemeral
  adb("shell", "am", "force-stop", PACKAGE);
  await sleep(500);
  nodes = await launchApp();
  nodes = await waitFor(
    (n) => hasText(n, "已校准") && hasText(n, "标线测距") && !!canvasNode(n),
    "cold start",
  );
  check(hasText(nodes, "已校准"), "cold start keeps the saved calibration");
  check(hasText(nodes, "点 ＋ 添加终点 B"), "cold start starts with no B marker");
  check(hasDesc(nodes, "添加 B 标线"), "cold start restores the add-B control");
  check(!canvasNode(nodes).desc.includes("标记 A 到 B 距离"), "cold start has no stale A→B measurement");
  check(canvasNode(nodes).desc.includes("可拖动 A 标线定位起点"), "A is ready to drag after cold start");
  await shot("14-cold-start");

  log("");
  log(`SUMMARY: ${pass}/${pass + fail} checks passed; failures=${fail}`);
  if (fail > 0) log(`FAILED: ${failures.join(", ")}`);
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
