/**
 * 准尺 Web — pure ruler math, shared by the browser demo and Node tests.
 *
 * Everything here works in CSS pixels. CSS pixels are calibrated against a
 * physical object (an ID-1 card edge or a real ruler span) to obtain
 * `pxPerMm`; tick positions are then derived from that value only.
 *
 * The A/B measurement markers reuse the same scale: both are physical
 * millimetre offsets from the scale zero and map to the surface with
 * `zeroPx + sign * offsetMm * scale`, exactly like ticks. Flipping the zero
 * therefore mirrors ticks and markers together while the A→B distance stays
 * unchanged.
 */

export const UNIT_ORDER = ["cm", "mm", "in", "ft", "mil"];

/** Base step and labels follow the same rules as the Android app. */
export const UNITS = {
  cm: { symbol: "cm", baseStepMm: 1.0, labelEvery: 10, mmPerUnit: 10, distanceDecimals: 2 },
  mm: { symbol: "mm", baseStepMm: 1.0, labelEvery: 10, mmPerUnit: 1, distanceDecimals: 1 },
  in: { symbol: "in", baseStepMm: 1.5875, labelEvery: 16, mmPerUnit: 25.4, distanceDecimals: 3 },
  ft: { symbol: "ft", baseStepMm: 3.048, labelEvery: 10, mmPerUnit: 304.8, distanceDecimals: 3 },
  mil: { symbol: "mil", baseStepMm: 0.254, labelEvery: 50, mmPerUnit: 0.0254, distanceDecimals: 0 },
};

export const DEFAULT_SCALE = 96 / 25.4;
export const MIN_SCALE = 1.2;
export const MAX_SCALE = 20;

export const REFERENCES = [
  {
    id: "card-long",
    mm: 85.6,
    valueLabel: "85.60 mm",
    nameKey: "demo.ref.cardLong",
    instructionKey: "demo.cal.instr.cardLong",
  },
  {
    id: "card-short",
    mm: 53.98,
    valueLabel: "53.98 mm",
    nameKey: "demo.ref.cardShort",
    instructionKey: "demo.cal.instr.cardShort",
  },
  {
    id: "ruler-10",
    mm: 100.0,
    valueLabel: "100.00 mm",
    nameKey: "demo.ref.ruler10",
    instructionKey: "demo.cal.instr.ruler10",
  },
  {
    id: "ruler-5",
    mm: 50.0,
    valueLabel: "50.00 mm",
    nameKey: "demo.ref.ruler5",
    instructionKey: "demo.cal.instr.ruler5",
  },
  {
    id: "ruler-3",
    mm: 30.0,
    valueLabel: "30.00 mm",
    nameKey: "demo.ref.ruler3",
    instructionKey: "demo.cal.instr.ruler3",
  },
];

export const REFERENCE_PREFERENCE = ["card-long", "ruler-10", "card-short", "ruler-5", "ruler-3"];

export function referenceById(id) {
  return REFERENCES.find((reference) => reference.id === id) || null;
}

export function clampScale(scale) {
  if (!Number.isFinite(scale)) return DEFAULT_SCALE;
  return Math.min(MAX_SCALE, Math.max(MIN_SCALE, scale));
}

export function isPlausibleScale(scale) {
  return Number.isFinite(scale) && scale >= MIN_SCALE && scale <= MAX_SCALE;
}

export function spanFromScale(scale, referenceMm) {
  return scale * referenceMm;
}

export function scaleFromSpan(spanPx, referenceMm) {
  return spanPx / referenceMm;
}

function tickLevel(unit, index) {
  switch (unit) {
    case "cm":
    case "mm":
      if (index % 10 === 0) return 4;
      if (index % 5 === 0) return 2;
      return 0;
    case "in":
      if (index % 16 === 0) return 4;
      if (index % 8 === 0) return 3;
      if (index % 4 === 0) return 2;
      if (index % 2 === 0) return 1;
      return 0;
    case "ft":
      if (index % 10 === 0) return 4;
      if (index % 5 === 0) return 2;
      return 0;
    case "mil":
      if (index % 50 === 0) return 4;
      if (index % 10 === 0) return 3;
      if (index % 5 === 0) return 2;
      return 0;
    default:
      return 0;
  }
}

/** Decimal feet, label only on 0.1 ft marks; zero stays "0". */
function footLabel(index) {
  if (index === 0) return "0";
  const tenths = Math.round(index / 10);
  const whole = Math.floor(tenths / 10);
  return `${whole}.${tenths % 10}`;
}

function tickLabel(unit, index) {
  switch (unit) {
    case "cm":
      return String(index / 10);
    case "mm":
      return String(index);
    case "in":
      return String(index / 16);
    case "ft":
      return footLabel(index);
    case "mil":
      return String(index * 10);
    default:
      return "";
  }
}

/**
 * All graduations from zero up to `visibleMm`.
 * Returns `{ offsetMm, level, label }`, sorted, without duplicates.
 */
export function generateTicks(unit, visibleMm) {
  const spec = UNITS[unit];
  if (!spec || !Number.isFinite(visibleMm) || visibleMm <= 0) return [];

  const step = spec.baseStepMm;
  const tolerance = 1e-7;
  let maxIndex = Math.floor((visibleMm + tolerance) / step + tolerance);
  if (maxIndex < 0) return [];
  // Correct any division rounding at exact boundaries.
  while ((maxIndex + 1) * step <= visibleMm + tolerance) maxIndex += 1;
  while (maxIndex > 0 && maxIndex * step > visibleMm + tolerance) maxIndex -= 1;

  const ticks = [];
  for (let index = 0; index <= maxIndex; index += 1) {
    const level = tickLevel(unit, index);
    ticks.push({
      offsetMm: index * step,
      level,
      label: level === 4 ? tickLabel(unit, index) : null,
    });
  }
  return ticks;
}

/** Which reference fits the on-screen calibration stage at a given scale? */
export function referenceFits(reference, scale, availableSpanPx) {
  return Boolean(reference) && spanFromScale(scale, reference.mm) <= availableSpanPx + 0.5;
}

/**
 * Pick the first preferred reference that fits at `scale`. Always returns a
 * reference: if none fit (very narrow screen), fall back to the shortest one.
 */
export function pickInitialReference(scale, availableSpanPx, preferredId = null) {
  const preferred = referenceById(preferredId);
  if (preferred && referenceFits(preferred, scale, availableSpanPx)) return preferred;
  for (const id of REFERENCE_PREFERENCE) {
    const reference = referenceById(id);
    if (referenceFits(reference, scale, availableSpanPx)) return reference;
  }
  return REFERENCES.reduce((shortest, reference) => (reference.mm < shortest.mm ? reference : shortest), REFERENCES[0]);
}

/* --------------------------------------------------------------------------
 * A/B movable markers
 *
 * `aMm` is the physical offset of the start marker from the scale zero;
 * `bMm` is the end marker's offset, or null while B has not been added. Both
 * live in offset space, so 0 <= aMm <= bMm and flipping the scale never
 * changes them or the measured distance. These helpers mirror the Android
 * app's MarkerMath so both surfaces behave identically.
 * ------------------------------------------------------------------------ */

/** Physical A→B span used when B is added. */
export const DEFAULT_MARKER_SPAN_MM = 30;

/** Initial state: A on the scale zero, B absent. */
export function initialMarkers() {
  return { aMm: 0, bMm: null };
}

/** Visible physical length (mm) between the scale origin and its end padding. */
export function visibleRangeMm(availablePx, scale) {
  if (!Number.isFinite(availablePx) || !Number.isFinite(scale) || availablePx <= 0 || scale <= 0) return 0;
  return availablePx / scale;
}

/**
 * Physical marker offset → CSS px on the scale surface. `sign` is -1 when the
 * zero is flipped, so the marker mirrors with the ticks; `zeroPx` is the
 * current (possibly right-hand) zero.
 */
export function markerAxisPx(offsetMm, { zeroPx = 0, sign = 1, scale = 1 } = {}) {
  const direction = sign < 0 ? -1 : 1;
  if (!Number.isFinite(offsetMm) || !Number.isFinite(zeroPx) || !Number.isFinite(scale)) return zeroPx;
  return zeroPx + direction * offsetMm * scale;
}

/** CSS px → physical marker offset; the inverse of `markerAxisPx` (drag mapping). */
export function markerOffsetFromPx(px, { zeroPx = 0, sign = 1, scale = 1 } = {}) {
  const direction = sign < 0 ? -1 : 1;
  if (!Number.isFinite(px) || !Number.isFinite(zeroPx) || !Number.isFinite(scale) || scale === 0) return 0;
  return (px - zeroPx) / direction / scale;
}

function markerMax(maxMm) {
  return Number.isFinite(maxMm) && maxMm > 0 ? maxMm : 0;
}

function markerValue(valueMm, maxMm) {
  if (!Number.isFinite(valueMm)) return 0;
  return Math.min(maxMm, Math.max(0, valueMm));
}

/** Clamp one marker offset to [0, maxMm]; non-finite values fall back to zero. */
export function clampMarkerMm(valueMm, maxMm) {
  return markerValue(valueMm, markerMax(maxMm));
}

/** A→B distance in mm, or null while B is absent. */
export function markerDistanceMm(aMm, bMm) {
  if (!Number.isFinite(aMm) || !Number.isFinite(bMm)) return null;
  return Math.abs(bMm - aMm);
}

/**
 * Keep both markers on the visible scale and A <= B. Mirrors the Android
 * clamp order: B is clamped first, then A against B; a shrink therefore pins
 * the pair at the right edge without ever reordering them.
 */
export function clampMarkers(markers, maxMm) {
  const max = markerMax(maxMm);
  const hasB = markers != null && Number.isFinite(markers.bMm);
  const end = hasB ? markerValue(markers.bMm, max) : max;
  const aMm = markerValue(markers?.aMm, end);
  return { aMm, bMm: hasB ? Math.max(aMm, markerValue(markers.bMm, max)) : null };
}

/** Move A or B to an absolute offset while keeping 0 <= A <= B <= maxMm. */
export function moveMarker(markers, which, valueMm, maxMm) {
  const current = clampMarkers(markers, maxMm);
  const max = markerMax(maxMm);
  if (which === "a") {
    const limit = current.bMm === null ? max : current.bMm;
    return { aMm: markerValue(valueMm, limit), bMm: current.bMm };
  }
  if (which === "b") {
    if (current.bMm === null) return current;
    return { aMm: current.aMm, bMm: Math.max(current.aMm, markerValue(valueMm, max)) };
  }
  return current;
}

/**
 * Choose the pair when B is added: B sits 30 mm after A, clamped to the
 * visible scale. If that leaves less than 1 mm of room (A parked against the
 * right edge), A is moved left so the pair starts with a usable span — the
 * same rule as the Android app.
 */
export function addMarkerB(aMm, maxMm) {
  const max = markerMax(maxMm);
  let a = markerValue(aMm, max);
  let b = Math.min(a + DEFAULT_MARKER_SPAN_MM, max);
  if (b - a < 1) {
    a = Math.max(0, max - DEFAULT_MARKER_SPAN_MM);
    b = max;
  }
  return { aMm: a, bMm: b };
}

/** Remove B while keeping A (clamped to the visible scale). */
export function removeMarkerB(markers, maxMm) {
  return clampMarkers({ aMm: markers?.aMm, bMm: null }, maxMm);
}

/**
 * Primary readout in the selected unit, with its unit symbol. Precision
 * follows the ruler's practical resolution: cm 0.01, mm 0.1, in 0.001,
 * ft 0.001, mil 1. Invalid input yields "".
 */
export function formatDistance(distanceMm, unit) {
  const spec = UNITS[unit];
  if (!spec || !Number.isFinite(distanceMm) || distanceMm < 0) return "";
  const value = distanceMm / spec.mmPerUnit;
  return `${value.toFixed(spec.distanceDecimals)} ${spec.symbol}`;
}

/** Millimetre equivalent, always one decimal. */
export function formatMillimeters(distanceMm) {
  if (!Number.isFinite(distanceMm) || distanceMm < 0) return "";
  return `${distanceMm.toFixed(1)} mm`;
}

/**
 * Secondary millimetre readout for units other than mm (the UI prefixes it
 * with "≈"); null when mm is already the primary unit or the unit is unknown.
 */
export function secondaryMillimeters(distanceMm, unit) {
  if (!UNITS[unit] || unit === "mm") return null;
  return formatMillimeters(distanceMm) || null;
}
