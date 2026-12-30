/**
 * 准尺 Web — pure ruler math, shared by the browser demo and Node tests.
 *
 * Everything here works in CSS pixels. CSS pixels are calibrated against a
 * physical object (an ID-1 card edge or a real ruler span) to obtain
 * `pxPerMm`; tick positions are then derived from that value only.
 */

export const UNIT_ORDER = ["cm", "mm", "in", "ft", "mil"];

/** Base step and labels follow the same rules as the Android app. */
export const UNITS = {
  cm: { symbol: "cm", baseStepMm: 1.0, labelEvery: 10 },
  mm: { symbol: "mm", baseStepMm: 1.0, labelEvery: 10 },
  in: { symbol: "in", baseStepMm: 1.5875, labelEvery: 16 },
  ft: { symbol: "ft", baseStepMm: 3.048, labelEvery: 10 },
  mil: { symbol: "mil", baseStepMm: 0.254, labelEvery: 50 },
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
