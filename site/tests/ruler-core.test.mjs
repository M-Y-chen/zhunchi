import test from "node:test";
import assert from "node:assert/strict";
import {
  DEFAULT_SCALE,
  MAX_SCALE,
  MIN_SCALE,
  REFERENCES,
  REFERENCE_PREFERENCE,
  clampScale,
  generateTicks,
  isPlausibleScale,
  pickInitialReference,
  referenceById,
  referenceFits,
  scaleFromSpan,
  spanFromScale,
} from "../assets/js/ruler-core.js";

test("default browser estimate is 96 dpi expressed as CSS px/mm", () => {
  assert.ok(Math.abs(DEFAULT_SCALE - 3.779527559) < 1e-6);
});

test("cm ticks: 1 mm base, 5 mm medium, 1 cm labelled", () => {
  const ticks = generateTicks("cm", 30);
  assert.equal(ticks.length, 31);
  assert.equal(ticks[0].label, "0");
  assert.equal(ticks[0].level, 4);
  assert.equal(ticks[5].level, 2);
  assert.equal(ticks[10].level, 4);
  assert.equal(ticks[10].label, "1");
  assert.equal(ticks[30].label, "3");
  assert.ok(ticks.every((tick, index) => tick.offsetMm === index));
});

test("mm labels are millimetres, not centimetres", () => {
  const labels = generateTicks("mm", 30)
    .filter((tick) => tick.label !== null)
    .map((tick) => tick.label);
  assert.deepEqual(labels, ["0", "10", "20", "30"]);
});

test("inch ticks use 1/16 in with five level classes", () => {
  const ticks = generateTicks("in", 25.4);
  assert.equal(ticks.length, 17);
  assert.equal(ticks[1].level, 0); // 1/16
  assert.equal(ticks[2].level, 1); // 1/8
  assert.equal(ticks[4].level, 2); // 1/4
  assert.equal(ticks[8].level, 3); // 1/2
  assert.equal(ticks[16].level, 4); // 1 in
  assert.equal(ticks[16].label, "1");
  assert.ok(Math.abs(ticks[2].offsetMm - 3.175) < 1e-9);
});

test("foot ticks are decimal feet with one decimal place", () => {
  const ticks = generateTicks("ft", 30.48);
  assert.equal(ticks.length, 11);
  assert.equal(ticks[0].label, "0");
  assert.equal(ticks[5].level, 2);
  assert.equal(ticks[10].level, 4);
  assert.equal(ticks[10].label, "0.1");
  const labels = generateTicks("ft", 304.8)
    .filter((tick) => tick.label !== null)
    .map((tick) => tick.label);
  assert.deepEqual(labels.slice(0, 4), ["0", "0.1", "0.2", "0.3"]);
  assert.ok(labels.includes("1.0"));
  assert.ok(!labels.includes("1"));
});

test("mil ticks: 10 mil base, 100 mil major, 500 mil labels", () => {
  const ticks = generateTicks("mil", 25.4);
  assert.equal(ticks.length, 101);
  assert.equal(ticks[1].level, 0);
  assert.equal(ticks[5].level, 2); // 50 mil
  assert.equal(ticks[10].level, 3); // 100 mil, no label
  assert.equal(ticks[10].label, null);
  assert.equal(ticks[50].label, "500");
  assert.equal(ticks[50].level, 4);
  assert.equal(ticks[100].label, "1000");
});

test("long ranges stay ordered and free of duplicates", () => {
  const ticks = generateTicks("mil", 2000);
  assert.equal(ticks.length, 7875);
  for (let index = 1; index < ticks.length; index += 1) {
    assert.ok(ticks[index].offsetMm > ticks[index - 1].offsetMm);
  }
  const labels = ticks.filter((tick) => tick.label !== null);
  assert.equal(labels.length, 158);
  assert.equal(labels[0].label, "0");
  assert.equal(labels.at(-1).label, "78500");
});

test("boundaries and invalid visible lengths", () => {
  assert.equal(generateTicks("cm", 0).length, 0);
  assert.equal(generateTicks("cm", -5).length, 0);
  assert.equal(generateTicks("cm", Number.NaN).length, 0);
  assert.equal(generateTicks("nope", 100).length, 0);
  assert.equal(generateTicks("cm", 10).at(-1).label, "1");
  assert.equal(generateTicks("in", 25.399).at(-1).label, null);
  assert.equal(generateTicks("ft", 30.48).at(-1).label, "0.1");
  assert.equal(generateTicks("mil", 500 * 0.0254).at(-1).label, "500");
});

test("calibration math round-trips and clamps", () => {
  for (const reference of REFERENCES) {
    for (const scale of [1.5, 2.54, 3.779527559, 5.6, 12.3]) {
      const span = spanFromScale(scale, reference.mm);
      assert.ok(Math.abs(scaleFromSpan(span, reference.mm) - scale) < 1e-9);
    }
  }
  assert.equal(clampScale(0.1), MIN_SCALE);
  assert.equal(clampScale(999), MAX_SCALE);
  assert.equal(clampScale(Number.NaN), DEFAULT_SCALE);
  assert.equal(isPlausibleScale(MIN_SCALE), true);
  assert.equal(isPlausibleScale(MAX_SCALE), true);
  assert.equal(isPlausibleScale(MAX_SCALE + 0.01), false);
});

test("reference preference, fitting, and fallbacks", () => {
  assert.equal(REFERENCES.length, 5);
  for (const id of REFERENCE_PREFERENCE) assert.ok(referenceById(id), id);
  const cardLong = referenceById("card-long");
  const cardShort = referenceById("card-short");
  // Desktop stage fits everything at the default estimate.
  assert.equal(pickInitialReference(DEFAULT_SCALE, 900).id, "card-long");
  // On a narrow phone at default estimate card-long (324 px) does not fit.
  assert.equal(pickInitialReference(DEFAULT_SCALE, 300).id, "card-short");
  // At a real phone-like scale, a short stage must fall back to 3 cm ruler.
  assert.equal(pickInitialReference(5.6, 180).id, "ruler-3");
  assert.equal(referenceFits(cardLong, DEFAULT_SCALE, 400), true);
  assert.equal(referenceFits(cardLong, DEFAULT_SCALE, 300), false);
  assert.equal(referenceFits(cardShort, DEFAULT_SCALE, 300), true);
  // A saved/previous reference is honoured when it still fits.
  assert.equal(pickInitialReference(DEFAULT_SCALE, 900, "ruler-5").id, "ruler-5");
  assert.equal(pickInitialReference(DEFAULT_SCALE, 300, "ruler-10").id, "card-short");
});
