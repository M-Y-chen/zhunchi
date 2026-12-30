import test from "node:test";
import assert from "node:assert/strict";
import {
  DEFAULT_SCALE,
  DEFAULT_MARKER_SPAN_MM,
  MAX_SCALE,
  MIN_SCALE,
  REFERENCES,
  REFERENCE_PREFERENCE,
  addMarkerB,
  clampMarkerMm,
  clampMarkers,
  clampScale,
  formatDistance,
  formatMillimeters,
  generateTicks,
  initialMarkers,
  isPlausibleScale,
  markerAxisPx,
  markerDistanceMm,
  markerOffsetFromPx,
  moveMarker,
  pickInitialReference,
  referenceById,
  referenceFits,
  removeMarkerB,
  scaleFromSpan,
  secondaryMillimeters,
  spanFromScale,
  visibleRangeMm,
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

test("A/B markers start with A on the zero and B absent; default span is 30 mm", () => {
  const markers = initialMarkers();
  assert.deepEqual(markers, { aMm: 0, bMm: null });
  assert.equal(DEFAULT_MARKER_SPAN_MM, 30);
  // Fresh objects every time so callers can never share marker state.
  assert.notEqual(initialMarkers(), markers);
  markers.aMm = 42;
  assert.deepEqual(initialMarkers(), { aMm: 0, bMm: null });
});

test("distance readout uses the Android decimals for every unit", () => {
  // cm 2, mm 1, in 3, ft 3, mil 0 — always with the unit symbol.
  assert.equal(formatDistance(30, "cm"), "3.00 cm");
  assert.equal(formatDistance(30, "mm"), "30.0 mm");
  assert.equal(formatDistance(30, "in"), "1.181 in");
  assert.equal(formatDistance(30, "ft"), "0.098 ft");
  assert.equal(formatDistance(30, "mil"), "1181 mil");
  assert.equal(formatDistance(0, "cm"), "0.00 cm");
  assert.equal(formatDistance(0, "mm"), "0.0 mm");
  assert.equal(formatDistance(0, "in"), "0.000 in");
  assert.equal(formatDistance(0, "ft"), "0.000 ft");
  assert.equal(formatDistance(0, "mil"), "0 mil");
  assert.equal(formatDistance(1, "cm"), "0.10 cm");
  assert.equal(formatDistance(1, "mm"), "1.0 mm");
  assert.equal(formatDistance(1, "in"), "0.039 in");
  assert.equal(formatDistance(1, "ft"), "0.003 ft");
  assert.equal(formatDistance(1, "mil"), "39 mil");
  assert.equal(formatDistance(25.4, "in"), "1.000 in");
  assert.equal(formatDistance(304.8, "ft"), "1.000 ft");
  assert.equal(formatDistance(12.7, "mil"), "500 mil");
  assert.equal(formatDistance(123.4, "cm"), "12.34 cm");
  assert.equal(formatDistance(123.4, "mm"), "123.4 mm");
  assert.equal(formatDistance(123.4, "in"), "4.858 in");
  assert.equal(formatDistance(123.4, "ft"), "0.405 ft");
  assert.equal(formatDistance(123.4, "mil"), "4858 mil");
});

test("millimetre equivalents are one decimal and only accompany other units", () => {
  assert.equal(formatMillimeters(30), "30.0 mm");
  assert.equal(formatMillimeters(0.04), "0.0 mm");
  assert.equal(formatMillimeters(123.456), "123.5 mm");
  assert.equal(secondaryMillimeters(30, "cm"), "30.0 mm");
  assert.equal(secondaryMillimeters(30, "in"), "30.0 mm");
  assert.equal(secondaryMillimeters(30, "ft"), "30.0 mm");
  assert.equal(secondaryMillimeters(30, "mil"), "30.0 mm");
  assert.equal(secondaryMillimeters(30, "mm"), null);
  assert.equal(secondaryMillimeters(30, "nope"), null);
  // Invalid input never renders a fake value.
  assert.equal(formatDistance(-1, "cm"), "");
  assert.equal(formatDistance(Number.NaN, "cm"), "");
  assert.equal(formatDistance(30, "nope"), "");
  assert.equal(formatMillimeters(-1), "");
  assert.equal(formatMillimeters(Number.NaN), "");
  assert.equal(secondaryMillimeters(Number.NaN, "cm"), null);
});

test("visible range converts px at the active scale and rejects degenerate input", () => {
  assert.ok(Math.abs(visibleRangeMm(1140, DEFAULT_SCALE) - 1140 / DEFAULT_SCALE) < 1e-9);
  assert.ok(Math.abs(visibleRangeMm(254, 5.6) - 254 / 5.6) < 1e-9);
  assert.equal(visibleRangeMm(0, 3.779), 0);
  assert.equal(visibleRangeMm(-10, 3.779), 0);
  assert.equal(visibleRangeMm(100, 0), 0);
  assert.equal(visibleRangeMm(100, -1), 0);
  assert.equal(visibleRangeMm(Number.NaN, 3.779), 0);
  assert.equal(visibleRangeMm(100, Number.NaN), 0);
});

test("marker clamping keeps 0 <= A <= B <= maxMm, pinning to the right edge", () => {
  assert.equal(clampMarkerMm(-5, 100), 0);
  assert.equal(clampMarkerMm(50, 100), 50);
  assert.equal(clampMarkerMm(500, 100), 100);
  assert.equal(clampMarkerMm(Number.NaN, 100), 0);
  assert.equal(clampMarkerMm(50, 0), 0);
  assert.deepEqual(clampMarkers({ aMm: 20, bMm: 30 }, 100), { aMm: 20, bMm: 30 });
  assert.deepEqual(clampMarkers({ aMm: 10, bMm: 200 }, 100), { aMm: 10, bMm: 100 });
  // A shrink pins the pair at the right edge, matching Android's clamp order.
  assert.deepEqual(clampMarkers({ aMm: 60, bMm: 67 }, 50), { aMm: 50, bMm: 50 });
  assert.deepEqual(clampMarkers({ aMm: 150, bMm: 200 }, 100), { aMm: 100, bMm: 100 });
  assert.deepEqual(clampMarkers({ aMm: 80, bMm: 30 }, 100), { aMm: 30, bMm: 30 });
  assert.deepEqual(clampMarkers({ aMm: 150, bMm: null }, 100), { aMm: 100, bMm: null });
  assert.deepEqual(clampMarkers({ aMm: Number.NaN, bMm: Number.NaN }, 100), { aMm: 0, bMm: null });
  assert.deepEqual(clampMarkers(null, 100), { aMm: 0, bMm: null });
});

test("moving A or B enforces A <= B and stays inside the visible range", () => {
  const base = { aMm: 0, bMm: 30 };
  assert.deepEqual(moveMarker(base, "a", 12.5, 100), { aMm: 12.5, bMm: 30 });
  // A can meet B but never pass it.
  assert.deepEqual(moveMarker(base, "a", 50, 100), { aMm: 30, bMm: 30 });
  assert.deepEqual(moveMarker(base, "a", -5, 100), { aMm: 0, bMm: 30 });
  assert.deepEqual(moveMarker(base, "a", 500, 100), { aMm: 30, bMm: 30 });
  // B can meet A but never pass it.
  assert.deepEqual(moveMarker(base, "b", -10, 100), { aMm: 0, bMm: 0 });
  assert.deepEqual(moveMarker(base, "b", 12.5, 100), { aMm: 0, bMm: 12.5 });
  assert.deepEqual(moveMarker(base, "b", 500, 100), { aMm: 0, bMm: 100 });
  assert.deepEqual(moveMarker({ aMm: 20, bMm: 30 }, "b", 20, 100), { aMm: 20, bMm: 20 });
  // Without B only A moves; asking to move B is a no-op.
  assert.deepEqual(moveMarker({ aMm: 20, bMm: null }, "a", 50, 100), { aMm: 50, bMm: null });
  assert.deepEqual(moveMarker({ aMm: 20, bMm: null }, "a", 500, 100), { aMm: 100, bMm: null });
  assert.deepEqual(moveMarker({ aMm: 20, bMm: null }, "b", 50, 100), { aMm: 20, bMm: null });
  // A degenerate range collapses everything to zero; unknown markers are ignored.
  assert.deepEqual(moveMarker({ aMm: 20, bMm: 30 }, "b", 50, 0), { aMm: 0, bMm: 0 });
  assert.deepEqual(moveMarker(base, "nope", 50, 100), { aMm: 0, bMm: 30 });
  // Inputs are never mutated.
  assert.deepEqual(base, { aMm: 0, bMm: 30 });
});

test("adding B uses A + 30 mm and only shifts A when the span would nearly vanish", () => {
  assert.deepEqual(addMarkerB(0, 300), { aMm: 0, bMm: 30 });
  assert.deepEqual(addMarkerB(10, 300), { aMm: 10, bMm: 40 });
  // Near the right edge there is still usable room, so A stays put.
  assert.deepEqual(addMarkerB(280, 300), { aMm: 280, bMm: 300 });
  assert.deepEqual(addMarkerB(60, 67), { aMm: 60, bMm: 67 });
  // Less than 1 mm left: A moves left and the pair gets the full 30 mm span.
  assert.deepEqual(addMarkerB(66.5, 67), { aMm: 37, bMm: 67 });
  assert.deepEqual(addMarkerB(299.5, 300), { aMm: 270, bMm: 300 });
  // A out of range is clamped first, then the same collapse rule applies.
  assert.deepEqual(addMarkerB(500, 300), { aMm: 270, bMm: 300 });
  // A short scale clamps B to the end without inventing off-screen space.
  assert.deepEqual(addMarkerB(0, 20), { aMm: 0, bMm: 20 });
  assert.deepEqual(addMarkerB(10, 20), { aMm: 10, bMm: 20 });
  assert.deepEqual(addMarkerB(19.5, 20), { aMm: 0, bMm: 20 });
  assert.deepEqual(addMarkerB(0, 0), { aMm: 0, bMm: 0 });
  assert.deepEqual(addMarkerB(Number.NaN, 100), { aMm: 0, bMm: 30 });
});

test("removing B keeps A; distance is absolute and null while B is absent", () => {
  assert.deepEqual(removeMarkerB({ aMm: 25, bMm: 60 }, 100), { aMm: 25, bMm: null });
  assert.deepEqual(removeMarkerB({ aMm: 150, bMm: 200 }, 100), { aMm: 100, bMm: null });
  assert.equal(markerDistanceMm(0, 30), 30);
  assert.equal(markerDistanceMm(30, 0), 30);
  assert.equal(markerDistanceMm(12, 12), 0);
  assert.equal(markerDistanceMm(0, null), null);
  assert.equal(markerDistanceMm(0, Number.NaN), null);
  assert.equal(markerDistanceMm(Number.NaN, 30), null);
});

test("flip mirrors markers with the ticks while the A→B distance stays unchanged", () => {
  const normal = { zeroPx: 20, sign: 1, scale: 4 };
  const flipped = { zeroPx: 1020, sign: -1, scale: 4 };
  // A sits on the current zero, whichever side that is.
  assert.equal(markerAxisPx(0, normal), 20);
  assert.equal(markerAxisPx(0, flipped), 1020);
  // 30 mm at 4 px/mm appears 120 px to the right normally and 120 px left when flipped.
  assert.equal(markerAxisPx(30, normal), 140);
  assert.equal(markerAxisPx(30, flipped), 900);
  assert.equal(markerAxisPx(0, normal) - markerAxisPx(30, normal), -120);
  assert.equal(markerAxisPx(0, flipped) - markerAxisPx(30, flipped), 120);
  // Drag mapping is the exact inverse in both orientations.
  assert.equal(markerOffsetFromPx(140, normal), 30);
  assert.equal(markerOffsetFromPx(900, flipped), 30);
  const layout = { zeroPx: 40, sign: -1, scale: 5.6 };
  assert.ok(Math.abs(markerOffsetFromPx(markerAxisPx(17.5, layout), layout) - 17.5) < 1e-9);
  // Flipping never touches offset state, so the readout is identical.
  const markers = { aMm: 0, bMm: 30 };
  assert.equal(markerDistanceMm(markers.aMm, markers.bMm), 30);
  assert.equal(formatDistance(30, "cm"), "3.00 cm");
  // Degenerate input falls back to the zero side instead of NaN.
  assert.equal(markerAxisPx(30, { zeroPx: 20, sign: 1, scale: 0 }), 20);
  assert.equal(markerAxisPx(Number.NaN, { zeroPx: 20, sign: 1, scale: 4 }), 20);
  assert.equal(markerOffsetFromPx(100, { zeroPx: 20, sign: 1, scale: 0 }), 0);
  assert.equal(markerOffsetFromPx(Number.NaN, normal), 0);
});
