import { LANG_EVENT, t } from "./i18n.js";
import {
  DEFAULT_SCALE,
  MAX_SCALE,
  MIN_SCALE,
  REFERENCES,
  UNITS,
  UNIT_ORDER,
  addMarkerB,
  clampMarkerMm,
  clampMarkers,
  clampScale,
  formatDistance,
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
  visibleRangeMm,
} from "./ruler-core.js";

const STORAGE_KEY = "zhunchi.web.ruler.v1";
const CAL_PAD = 24;
const INK = "#1D241F";
const ACCENT = "#E4572E";
const MARKER_B = "#1E5E64";
const MARKER_A_TAG_INK = "#1F0C06";
const PAPER = "#FCF8F0";
// Geometry shared by drawing and hit testing. `available` is measured from the
// fixed physical left origin to the reserved end padding; the same span is
// mirrored from the right when the zero is flipped.
const RULER_ORIGIN = 20;
const RULER_END_PAD = 14;
// Half-width of the draggable band around a marker line, in CSS px.
const MARKER_HIT_RADIUS = 24;
// Keyboard nudge step in physical mm.
const MARKER_STEP_MM = 1;
// Compact canvas drag-handle tags (letter + grip bars).
const MARKER_TAG_W = 38;
const MARKER_TAG_H = 22;
const MARKER_TAG_MARGIN = 4;
const MARKER_TAG_GAP = 6;
const MARKER_TAG_BOTTOM = 11;
const MONO = 'ui-monospace, "SFMono-Regular", "Cascadia Code", "Cascadia Mono", Consolas, "Liberation Mono", monospace';
const SANS = '-apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Noto Sans SC", sans-serif';

function currentDpr() {
  return window.devicePixelRatio || 1;
}

function currentZoom() {
  return window.visualViewport ? window.visualViewport.scale || 1 : 1;
}

function loadSaved() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    const data = JSON.parse(raw);
    if (!data || typeof data !== "object") return null;
    const reference = referenceById(data.refId);
    if (!reference || !isPlausibleScale(Number(data.scale))) return null;
    return {
      scale: Number(data.scale),
      refId: reference.id,
      dpr: Number(data.dpr) || 1,
      zoom: Number(data.zoom) || 1,
      savedAt: Number(data.savedAt) || 0,
    };
  } catch {
    return null;
  }
}

function persistSaved(value) {
  try {
    if (value) localStorage.setItem(STORAGE_KEY, JSON.stringify(value));
    else localStorage.removeItem(STORAGE_KEY);
  } catch {
    // Private mode / storage disabled: calibration still works for this view.
  }
}

export function initRulerDemo() {
  const root = document.getElementById("ruler-demo");
  const canvas = document.getElementById("ruler-canvas");
  if (!root || !canvas) return;
  const ctx = canvas.getContext("2d");
  if (!ctx) return;

  const normalPanel = document.getElementById("ruler-normal");
  const calPanel = document.getElementById("ruler-cal");
  const statusEl = document.getElementById("ruler-status");
  const statusText = document.getElementById("ruler-status-text");
  const unitButtons = Array.from(root.querySelectorAll("[data-unit]"));
  const flipBtn = document.getElementById("ruler-flip");
  const calibrateBtn = document.getElementById("ruler-calibrate");
  const calibrateLabel = calibrateBtn ? calibrateBtn.querySelector("[data-cal-label]") : null;
  const clearBtn = document.getElementById("ruler-clear");
  const refButtons = Array.from(root.querySelectorAll("[data-ref]"));
  const instructionEl = document.getElementById("cal-instruction");
  const readoutEl = document.getElementById("cal-readout");
  const rangeEl = document.getElementById("cal-range");
  const minusBtn = document.getElementById("cal-minus");
  const plusBtn = document.getElementById("cal-plus");
  const saveBtn = document.getElementById("cal-save");
  const cancelBtn = document.getElementById("cal-cancel");
  const liveEl = document.getElementById("ruler-live");
  const measureReadoutEl = document.getElementById("ruler-readout");
  const distanceLabelEl = document.getElementById("ruler-distance-label");
  const distanceEl = document.getElementById("ruler-distance");
  const distanceAltEl = document.getElementById("ruler-distance-alt");
  const markerHintEl = document.getElementById("ruler-marker-hint-text");
  const markerToggleBtn = document.getElementById("ruler-marker-toggle");
  const markerToggleLabel = document.getElementById("ruler-marker-toggle-label");
  const markerToggleIcon = markerToggleBtn ? markerToggleBtn.querySelector("use") : null;

  const state = {
    unit: "cm",
    flipped: false,
    calibrating: false,
    saved: loadSaved(),
    calRef: null,
    calSpan: 0,
    dragging: false,
    pointerId: null,
    width: 0,
    height: 0,
    // A/B positions are physical mm offsets from the scale zero, alive only for
    // this page view. They are deliberately never written to localStorage.
    markers: initialMarkers(),
    // { pointerId, marker, startMm, startPointerMm, moved } while dragging.
    markerDrag: null,
  };

  const isSavedUsable = () => {
    if (!state.saved) return false;
    return (
      isPlausibleScale(state.saved.scale) &&
      Math.abs(state.saved.dpr - currentDpr()) <= 0.01 &&
      Math.abs(state.saved.zoom - currentZoom()) <= 0.01
    );
  };

  const calibrationState = () => {
    if (!state.saved) return "uncalibrated";
    return isSavedUsable() ? "calibrated" : "zoomed";
  };

  const effectiveScale = () => (calibrationState() === "calibrated" ? state.saved.scale : DEFAULT_SCALE);

  const announce = (message) => {
    if (liveEl) liveEl.textContent = message;
  };

  /* ------------------------------------------------------------------------
   * A/B movable markers
   *
   * Positions live in physical mm offset space from the scale zero, so every
   * action below mirrors the Android MarkerMath helpers. The flip direction
   * and the (possibly right-hand) zero are applied only when converting an
   * offset to screen coordinates or back while dragging.
   * ---------------------------------------------------------------------- */

  function markerLayout() {
    const w = state.width;
    const h = state.height;
    const scale = effectiveScale();
    const available = Math.max(0, w - RULER_ORIGIN - RULER_END_PAD);
    const zero = state.flipped ? w - RULER_ORIGIN : RULER_ORIGIN;
    const sign = state.flipped ? -1 : 1;
    return {
      w,
      h,
      scale,
      available,
      zero,
      sign,
      maxMm: visibleRangeMm(available, scale),
      compact: w < 560,
      baselineY: w < 560 ? 16 : 18,
    };
  }

  /** Screen x for a marker at its current (clamped) offset. */
  function markerAxis(marker, layout) {
    const raw = marker === "a" ? state.markers.aMm : state.markers.bMm;
    const offset = raw === null || raw === undefined ? 0 : clampMarkerMm(raw, layout.maxMm);
    return markerAxisPx(offset, { zeroPx: layout.zero, sign: layout.sign, scale: layout.scale });
  }

  /** Bottom drag-handle rects; B is lifted one row when the two would overlap. */
  function markerTagRects(layout) {
    const half = MARKER_TAG_W / 2;
    const baseTop = layout.h - MARKER_TAG_BOTTOM - MARKER_TAG_H;
    const rectAt = (axis, top) => {
      const minCenter = Math.min(layout.w / 2, MARKER_TAG_MARGIN + half);
      const maxCenter = Math.max(layout.w / 2, layout.w - MARKER_TAG_MARGIN - half);
      const center = Math.min(maxCenter, Math.max(minCenter, axis));
      return { x: center - half, y: top, w: MARKER_TAG_W, h: MARKER_TAG_H };
    };
    const a = rectAt(markerAxis("a", layout), baseTop);
    let b = null;
    if (state.markers.bMm !== null) {
      b = rectAt(markerAxis("b", layout), baseTop);
      if (Math.abs(b.x - a.x) < MARKER_TAG_W + MARKER_TAG_GAP) {
        b = { ...b, y: baseTop - MARKER_TAG_H - MARKER_TAG_GAP };
      }
    }
    return { a, b };
  }

  /** Which marker (if any) is under a client point: handles first, then lines. */
  function markerAtPoint(clientX, clientY) {
    const rect = canvas.getBoundingClientRect();
    const x = clientX - rect.left;
    const y = clientY - rect.top;
    const layout = markerLayout();
    if (layout.available <= 0 || layout.maxMm <= 0) return null;
    const tags = markerTagRects(layout);
    const inTag = (tag) =>
      Boolean(tag) && x >= tag.x - 4 && x <= tag.x + tag.w + 4 && y >= tag.y - 4 && y <= tag.y + tag.h + 4;
    if (inTag(tags.b)) return "b";
    if (inTag(tags.a)) return "a";
    const aDistance = Math.abs(x - markerAxis("a", layout));
    const bDistance = state.markers.bMm === null ? Number.POSITIVE_INFINITY : Math.abs(x - markerAxis("b", layout));
    const aHit = aDistance <= MARKER_HIT_RADIUS;
    const bHit = bDistance <= MARKER_HIT_RADIUS;
    // When both lines are inside the band, the nearest wins; a tie goes to B so
    // a zero-width A=B span can be opened by dragging B out of it.
    if (aHit && bHit) return bDistance <= aDistance ? "b" : "a";
    if (aHit) return "a";
    if (bHit) return "b";
    return null;
  }

  /** Pointer x → physical mm offset, inverted through the current flip. */
  function pointerMarkerMm(clientX, layout) {
    const rect = canvas.getBoundingClientRect();
    return markerOffsetFromPx(clientX - rect.left, {
      zeroPx: layout.zero,
      sign: layout.sign,
      scale: layout.scale,
    });
  }

  function markerSourceLabel() {
    return t(calibrationState() === "calibrated" ? "demo.measure.sourceCalibrated" : "demo.measure.sourceEstimated");
  }

  function markerAnnouncement() {
    const { aMm, bMm } = state.markers;
    const source = markerSourceLabel();
    if (bMm === null) {
      return t("demo.measure.liveOnlyA", { a: formatDistance(aMm, "mm"), source });
    }
    const distance = markerDistanceMm(aMm, bMm) ?? 0;
    return t("demo.measure.liveWithB", {
      a: formatDistance(aMm, "mm"),
      b: formatDistance(bMm, "mm"),
      distance: formatDistance(distance, state.unit),
      source,
    });
  }

  const announceMarkers = () => announce(markerAnnouncement());

  /**
   * Refresh every marker-dependent DOM node from state. Called on unit/flip/
   * language/calibration changes (through updateNormalUi) and on every drag
   * move, so the readout tracks the handles immediately.
   */
  function updateMarkerUi() {
    const { aMm, bMm } = state.markers;
    const hasB = bMm !== null;
    const calibrated = calibrationState() === "calibrated";
    const distance = hasB ? markerDistanceMm(aMm, bMm) : null;
    if (measureReadoutEl) measureReadoutEl.dataset.state = calibrated ? "calibrated" : "estimated";
    if (distanceLabelEl) {
      const label = t(hasB ? "demo.measure.labelDistance" : "demo.measure.labelIdle");
      // Android wording: " · 系统估算" is appended only while uncalibrated;
      // "已校准" already lives on the status line right below.
      distanceLabelEl.textContent = calibrated ? label : `${label} · ${t("demo.measure.sourceEstimated")}`;
    }
    if (distanceEl) {
      if (distance === null) {
        distanceEl.textContent = t("demo.measure.idleText");
        distanceEl.classList.add("is-placeholder");
      } else {
        distanceEl.textContent = formatDistance(distance, state.unit);
        distanceEl.classList.remove("is-placeholder");
      }
    }
    if (distanceAltEl) {
      const secondary = distance === null ? null : secondaryMillimeters(distance, state.unit);
      distanceAltEl.hidden = !secondary;
      distanceAltEl.textContent = secondary ? `≈ ${secondary}` : "";
    }
    if (markerHintEl) markerHintEl.textContent = t(hasB ? "demo.measure.hintMeasuring" : "demo.measure.hintIdle");
    if (markerToggleBtn) {
      markerToggleBtn.dataset.state = hasB ? "remove" : "add";
      markerToggleBtn.setAttribute("aria-label", t(hasB ? "demo.measure.removeBAria" : "demo.measure.addBAria"));
      if (markerToggleLabel) markerToggleLabel.textContent = t(hasB ? "demo.measure.removeB" : "demo.measure.addB");
      if (markerToggleIcon) markerToggleIcon.setAttribute("href", hasB ? "#i-minus" : "#i-plus");
    }
  }

  /** Add B at A+30 mm (clamped), or remove B and keep A. */
  function toggleMarkerB() {
    const layout = markerLayout();
    if (state.markers.bMm === null) {
      if (layout.maxMm <= 0) return;
      state.markers = addMarkerB(state.markers.aMm, layout.maxMm);
    } else {
      state.markers = removeMarkerB(state.markers, layout.maxMm);
    }
    draw();
    updateMarkerUi();
    announceMarkers();
  }

  function calPad() {
    return CAL_PAD;
  }

  function maxSpan() {
    return Math.max(80, state.width - calPad() * 2);
  }

  function spanRange(reference) {
    const max = maxSpan();
    const min = Math.min(max, Math.max(24, Math.ceil(reference.mm * MIN_SCALE)));
    const upper = Math.max(min, Math.min(max, Math.floor(reference.mm * MAX_SCALE)));
    return { min, max: upper };
  }

  function clampCalSpan(value, reference = state.calRef) {
    if (!reference) return 0;
    const { min, max } = spanRange(reference);
    return Math.min(max, Math.max(min, Math.round(value)));
  }

  function resizeCanvas() {
    const rect = canvas.getBoundingClientRect();
    const width = Math.max(1, Math.round(rect.width));
    const height = Math.max(1, Math.round(rect.height));
    const dpr = currentDpr();
    state.width = width;
    state.height = height;
    const pixelWidth = Math.round(width * dpr);
    const pixelHeight = Math.round(height * dpr);
    if (canvas.width !== pixelWidth || canvas.height !== pixelHeight) {
      canvas.width = pixelWidth;
      canvas.height = pixelHeight;
    }
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }

  function updateNormalUi() {
    const status = calibrationState();
    const calibrated = status === "calibrated";
    // Resizing the canvas, saving/clearing calibration or a DPR/zoom change can
    // all change the visible range (and therefore maxMm): pull the markers back
    // into it before painting. A zero-width canvas is ignored so a transient
    // layout pass can never wipe the positions.
    const bounds = markerLayout();
    if (bounds.maxMm > 0) state.markers = clampMarkers(state.markers, bounds.maxMm);
    if (statusEl) statusEl.dataset.state = status;
    if (statusText) {
      if (status === "calibrated") {
        statusText.textContent = t("demo.statusCalibrated", { scale: state.saved.scale.toFixed(3) });
      } else if (status === "zoomed") {
        statusText.textContent = t("demo.statusZoomed");
      } else {
        statusText.textContent = t("demo.statusUncalibrated");
      }
    }
    if (calibrateLabel) calibrateLabel.textContent = t(state.saved ? "demo.recalibrate" : "demo.calibrate");
    if (clearBtn) clearBtn.hidden = !state.saved;
    if (flipBtn) flipBtn.setAttribute("aria-label", t(state.flipped ? "demo.flipReset" : "demo.flip"));
    unitButtons.forEach((button) => {
      const active = button.getAttribute("data-unit") === state.unit;
      button.classList.toggle("is-active", active);
      button.setAttribute("aria-checked", active ? "true" : "false");
      button.tabIndex = active ? 0 : -1;
    });
    if (status === "zoomed" && !calibrated && state.saved) {
      // Keep the saved value; validity is re-checked whenever zoom/DPR changes.
    }
    updateMarkerUi();
  }

  function updateAria() {
    if (state.calibrating) {
      canvas.setAttribute("aria-label", t("demo.cal.gripAria"));
      canvas.setAttribute("role", "img");
    } else {
      const unitName = t(`demo.unit.${state.unit}`);
      const side = t(state.flipped ? "demo.ariaRight" : "demo.ariaLeft");
      const status = t(calibrationState() === "calibrated" ? "demo.ariaCalibrated" : "demo.ariaUncalibrated");
      const base = t("demo.ariaRuler", { unit: unitName, side, status });
      const { aMm, bMm } = state.markers;
      const hasB = bMm !== null;
      const keys = t(hasB ? "demo.ariaKeysB" : "demo.ariaKeysA");
      const markerText = hasB
        ? t("demo.ariaMarkers", {
            distance: formatDistance(markerDistanceMm(aMm, bMm) ?? 0, state.unit),
            source: markerSourceLabel(),
            keys,
          })
        : t("demo.ariaMarkerOnly", { keys });
      canvas.setAttribute("aria-label", `${base} ${markerText}`);
    }
  }

  function drawNormal() {
    const w = state.width;
    const h = state.height;
    if (w < 2 || h < 2) return;
    const layout = markerLayout();
    const { scale, compact, available, zero, sign, baselineY } = layout;
    const origin = RULER_ORIGIN;
    const tickLengths = compact ? [5, 8, 11, 15, 20] : [6, 9, 13, 18, 24];
    const tickWidths = compact ? [0.8, 0.9, 1.1, 1.35, 1.7] : [0.85, 1.0, 1.2, 1.45, 1.85];
    const tickAlphas = [0.4, 0.54, 0.7, 0.84, 0.96];
    const maxTick = tickLengths[4];
    const labelGap = 6;
    const labelOffset = maxTick + labelGap;
    const fontSize = compact ? 11 : 12;
    const watermarkSize = compact ? 42 : 54;
    if (available <= 0) return;

    ctx.clearRect(0, 0, w, h);

    // Large, quiet unit watermark in the workspace corner.
    ctx.save();
    ctx.font = `700 ${watermarkSize}px ${MONO}`;
    ctx.textAlign = "right";
    ctx.textBaseline = "top";
    ctx.fillStyle = "rgba(29, 36, 31, 0.06)";
    const wmX = w - (compact ? 14 : 20);
    const wmY = Math.min(h - watermarkSize - 4, baselineY + labelOffset + fontSize + (compact ? 18 : 22));
    ctx.fillText(UNITS[state.unit].symbol, wmX, wmY);
    ctx.restore();

    // The run of the ruler.
    ctx.strokeStyle = "rgba(29, 36, 31, 0.34)";
    ctx.lineWidth = 1.15;
    ctx.lineCap = "round";
    ctx.beginPath();
    ctx.moveTo(origin, baselineY);
    ctx.lineTo(w - 10, baselineY);
    ctx.stroke();

    const visibleMm = available / scale;
    const ticks = generateTicks(state.unit, visibleMm);

    // Movable marker lines sit under the graduations (like the old fixed zero
    // datum) so ticks and labels stay readable where a marker crosses them.
    drawMarkerLines(layout);

    // Ticks.
    for (const tick of ticks) {
      const level = Math.max(0, Math.min(4, tick.level));
      const pos = zero + sign * tick.offsetMm * scale;
      const isZero = tick.offsetMm === 0;
      ctx.strokeStyle = isZero ? ACCENT : `rgba(29, 36, 31, ${tickAlphas[level]})`;
      ctx.lineWidth = isZero ? 2 : tickWidths[level];
      ctx.lineCap = "round";
      ctx.beginPath();
      ctx.moveTo(pos, baselineY);
      ctx.lineTo(pos, baselineY + (isZero ? maxTick : tickLengths[level]));
      ctx.stroke();
    }

    // Labels in spatial order so the collision guard works when flipped.
    ctx.save();
    ctx.font = `600 ${fontSize}px ${MONO}`;
    ctx.textBaseline = "top";
    // A quiet paper halo keeps a graduation readable where a marker line runs
    // through it (most visibly the orange zero label under marker A at 0 mm).
    const markerXs = [markerAxis("a", layout)];
    if (state.markers.bMm !== null) markerXs.push(markerAxis("b", layout));
    let lastRight = Number.NEGATIVE_INFINITY;
    const labelTicks = state.flipped ? ticks.slice().reverse() : ticks;
    for (const tick of labelTicks) {
      if (tick.label === null) continue;
      const pos = zero + sign * tick.offsetMm * scale;
      const width = ctx.measureText(tick.label).width;
      const left = pos - width / 2;
      const top = baselineY + labelOffset;
      if (left < 2 || left + width > w - 2) continue;
      if (left < lastRight + 5) continue;
      if (markerXs.some((x) => Math.abs(x - pos) < width / 2 + 4)) {
        ctx.strokeStyle = "rgba(252, 248, 240, 0.96)";
        ctx.lineWidth = 4;
        ctx.lineJoin = "round";
        ctx.strokeText(tick.label, left, top);
      }
      ctx.fillStyle = tick.offsetMm === 0 ? ACCENT : INK;
      ctx.fillText(tick.label, left, top);
      lastRight = left + width;
    }
    ctx.restore();

    // Origin marker.
    ctx.fillStyle = ACCENT;
    ctx.beginPath();
    ctx.arc(zero, baselineY, 2.4, 0, Math.PI * 2);
    ctx.fill();

    // A/B drag handles are drawn last so they stay legible over everything.
    drawMarkerTags(layout);
  }

  /** Solid A and B lines from the ruler baseline to the bottom of the field. */
  function drawMarkerLines(layout) {
    const active = state.markerDrag ? state.markerDrag.marker : null;
    const paint = (marker, color) => {
      const x = markerAxis(marker, layout);
      ctx.save();
      ctx.strokeStyle = color;
      ctx.lineWidth = active === marker ? 2.8 : 2;
      ctx.lineCap = "round";
      ctx.beginPath();
      ctx.moveTo(x, layout.baselineY);
      ctx.lineTo(x, layout.h - 8);
      ctx.stroke();
      ctx.restore();
    };
    paint("a", ACCENT);
    if (state.markers.bMm !== null) paint("b", MARKER_B);
  }

  /**
   * Pill handles with the A/B letter and a three-bar grip, so both lines read
   * as draggable. Both keep a paper halo over lines, ticks and the watermark.
   */
  function drawMarkerTags(layout) {
    const rects = markerTagRects(layout);
    const active = state.markerDrag ? state.markerDrag.marker : null;
    const paint = (marker, rect, color, ink) => {
      ctx.save();
      // Paper halo.
      ctx.fillStyle = "rgba(252, 248, 240, 0.97)";
      roundRect(ctx, rect.x - 2, rect.y - 2, rect.w + 4, rect.h + 4, (rect.h + 4) / 2);
      ctx.fill();
      ctx.fillStyle = color;
      roundRect(ctx, rect.x, rect.y, rect.w, rect.h, rect.h / 2);
      ctx.fill();
      if (active === marker) {
        ctx.strokeStyle = "rgba(29, 36, 31, 0.34)";
        ctx.lineWidth = 1.5;
        roundRect(ctx, rect.x - 3.5, rect.y - 3.5, rect.w + 7, rect.h + 7, (rect.h + 7) / 2);
        ctx.stroke();
      }
      ctx.fillStyle = ink;
      ctx.font = `800 11px ${MONO}`;
      ctx.textAlign = "left";
      ctx.textBaseline = "middle";
      ctx.fillText(marker.toUpperCase(), rect.x + 9, rect.y + rect.h / 2 + 0.5);
      // Three grip bars: the tag doubles as the drag affordance.
      ctx.strokeStyle = ink;
      ctx.lineWidth = 1.4;
      ctx.lineCap = "round";
      const gx = rect.x + 23;
      const gy = rect.y + rect.h / 2;
      for (const dy of [-3.1, 0, 3.1]) {
        ctx.beginPath();
        ctx.moveTo(gx, gy + dy);
        ctx.lineTo(gx + 6, gy + dy);
        ctx.stroke();
      }
      ctx.restore();
    };
    paint("a", rects.a, ACCENT, MARKER_A_TAG_INK);
    if (rects.b && state.markers.bMm !== null) paint("b", rects.b, MARKER_B, PAPER);
  }

  function drawCalibration() {
    const w = state.width;
    const h = state.height;
    if (w < 2 || h < 2 || !state.calRef) return;
    const ref = state.calRef;
    const compact = w < 560;
    const startX = calPad();
    const endX = startX + state.calSpan;
    const centerY = h / 2;
    const capHalf = compact ? 30 : 36;
    const band = compact ? 22 : 26;
    const outerR = state.dragging ? 26 : 23;
    const innerR = state.dragging ? 21 : 18.5;

    ctx.clearRect(0, 0, w, h);

    // Soft band between the two datum lines.
    ctx.fillStyle = "rgba(228, 87, 46, 0.12)";
    roundRect(ctx, startX, centerY - band / 2, Math.max(0, state.calSpan), band, band / 2);
    ctx.fill();

    // Dashed axis.
    ctx.save();
    ctx.strokeStyle = "rgba(228, 87, 46, 0.5)";
    ctx.lineWidth = 1.2;
    ctx.setLineDash([3, 5]);
    ctx.beginPath();
    ctx.moveTo(startX, centerY);
    ctx.lineTo(endX, centerY);
    ctx.stroke();
    ctx.restore();

    // Start cap and end cap.
    ctx.strokeStyle = INK;
    ctx.lineWidth = 2.5;
    ctx.lineCap = "round";
    ctx.beginPath();
    ctx.moveTo(startX, centerY - capHalf);
    ctx.lineTo(startX, centerY + capHalf);
    ctx.stroke();
    ctx.strokeStyle = ACCENT;
    ctx.lineWidth = 3;
    ctx.beginPath();
    ctx.moveTo(endX, centerY - capHalf);
    ctx.lineTo(endX, centerY + capHalf);
    ctx.stroke();

    // Reference-length pill.
    ctx.save();
    ctx.font = `700 13px ${MONO}`;
    const label = ref.valueLabel;
    const textWidth = ctx.measureText(label).width;
    const pillW = textWidth + 22;
    const pillH = 28;
    let pillX = startX + state.calSpan / 2 - pillW / 2;
    let pillY = centerY - pillH / 2;
    if (state.calSpan < pillW + 32) {
      pillX = Math.min(w - pillW - 8, Math.max(8, startX + state.calSpan / 2 - pillW / 2));
      pillY = Math.max(8, centerY - band / 2 - pillH - 14);
    }
    ctx.fillStyle = INK;
    roundRect(ctx, pillX, pillY, pillW, pillH, pillH / 2);
    ctx.fill();
    ctx.fillStyle = PAPER;
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillText(label, pillX + pillW / 2, pillY + pillH / 2 + 0.5);
    ctx.restore();

    // Handle (draggable endpoint).
    const hx = endX;
    const hy = centerY;
    ctx.fillStyle = "rgba(29, 36, 31, 0.1)";
    ctx.beginPath();
    ctx.arc(hx, hy + 2, outerR + 1.5, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = PAPER;
    ctx.beginPath();
    ctx.arc(hx, hy, outerR, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = "#DAD1BE";
    ctx.lineWidth = 1;
    ctx.stroke();
    ctx.fillStyle = ACCENT;
    ctx.beginPath();
    ctx.arc(hx, hy, innerR, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = PAPER;
    ctx.lineWidth = 2;
    ctx.lineCap = "round";
    for (const offset of [-4.5, 0, 4.5]) {
      ctx.beginPath();
      ctx.moveTo(hx - 5.5, hy + offset);
      ctx.lineTo(hx + 5.5, hy + offset);
      ctx.stroke();
    }
  }

  function roundRect(context, x, y, width, height, radius) {
    const r = Math.min(radius, Math.abs(width) / 2, Math.abs(height) / 2);
    context.beginPath();
    context.moveTo(x + r, y);
    context.arcTo(x + width, y, x + width, y + height, r);
    context.arcTo(x + width, y + height, x, y + height, r);
    context.arcTo(x, y + height, x, y, r);
    context.arcTo(x, y, x + width, y, r);
    context.closePath();
  }

  function draw() {
    if (state.width < 2 || state.height < 2) resizeCanvas();
    if (state.calibrating) drawCalibration();
    else drawNormal();
    updateAria();
  }

  function updateCalUi() {
    if (!state.calibrating || !state.calRef) return;
    const ref = state.calRef;
    const scale = state.calSpan / ref.mm;
    const { min, max } = spanRange(ref);
    if (instructionEl) instructionEl.textContent = t(ref.instructionKey);
    if (readoutEl) readoutEl.textContent = t("demo.cal.readout", { value: ref.valueLabel, scale: scale.toFixed(3) });
    if (rangeEl) {
      rangeEl.min = String(min);
      rangeEl.max = String(Math.max(min + 1, max));
      rangeEl.value = String(state.calSpan);
    }

    refButtons.forEach((button) => {
      const id = button.getAttribute("data-ref");
      const reference = referenceById(id);
      const selected = id === ref.id;
      const fits = selected || referenceFits(reference, scale, maxSpan());
      button.classList.toggle("is-active", selected);
      button.setAttribute("aria-checked", selected ? "true" : "false");
      button.disabled = !fits;
      button.title = fits ? "" : t("demo.cal.tooLongTitle");
      const note = button.querySelector("[data-ref-note]");
      if (note) {
        note.hidden = fits;
        note.textContent = fits ? "" : t("demo.cal.tooLong");
      }
    });
  }

  function setCalSpan(value) {
    if (!state.calRef) return;
    const next = clampCalSpan(value);
    if (next === state.calSpan) return;
    state.calSpan = next;
    updateCalUi();
    drawCalibration();
    updateAria();
  }

  function enterCalibration() {
    const scale = effectiveScale();
    const available = maxSpan();
    const preferredId = state.saved ? state.saved.refId : null;
    const reference = pickInitialReference(scale, available, preferredId);
    state.calibrating = true;
    state.calRef = reference;
    state.calSpan = clampCalSpan(Math.round(scale * reference.mm), reference);
    // A calibration trip hides the normal panel; drop any marker drag/hover so
    // its pointer capture and cursor state cannot leak into calibration mode.
    state.markerDrag = null;
    if (normalPanel) normalPanel.hidden = true;
    if (calPanel) calPanel.hidden = false;
    canvas.classList.remove("is-marker-dragging", "is-over-marker");
    canvas.classList.add("is-calibrating");
    updateCalUi();
    drawCalibration();
    updateAria();
    if (rangeEl) rangeEl.focus({ preventScroll: true });
  }

  function exitCalibration({ focusCalibrate = false } = {}) {
    state.calibrating = false;
    state.dragging = false;
    state.pointerId = null;
    canvas.classList.remove("is-calibrating");
    if (normalPanel) normalPanel.hidden = false;
    if (calPanel) calPanel.hidden = true;
    updateNormalUi();
    draw();
    if (focusCalibrate && calibrateBtn) calibrateBtn.focus({ preventScroll: true });
  }

  function saveCalibration() {
    if (!state.calibrating || !state.calRef) return;
    const scale = scaleFromSpan(state.calSpan, state.calRef.mm);
    if (!isPlausibleScale(scale)) return;
    state.saved = {
      scale: clampScale(scale),
      refId: state.calRef.id,
      dpr: currentDpr(),
      zoom: currentZoom(),
      savedAt: Date.now(),
    };
    persistSaved(state.saved);
    announce(t("demo.cal.saved"));
    exitCalibration();
  }

  function clearCalibration() {
    state.saved = null;
    state.dragging = false;
    persistSaved(null);
    announce(t("demo.cal.cleared"));
    updateNormalUi();
    draw();
  }

  /** Switch unit tabs from click or arrow keys; A/B offsets stay untouched. */
  function selectUnit(next) {
    if (!next || !UNIT_ORDER.includes(next) || next === state.unit) return false;
    state.unit = next;
    updateNormalUi();
    draw();
    // The distance string changes unit, so announce it when a value is shown.
    if (state.markers.bMm !== null) announceMarkers();
    return true;
  }

  // Unit tabs.
  unitButtons.forEach((button) => {
    button.addEventListener("click", () => {
      selectUnit(button.getAttribute("data-unit"));
    });
    button.addEventListener("keydown", (event) => {
      if (!["ArrowLeft", "ArrowRight", "ArrowUp", "ArrowDown"].includes(event.key)) return;
      event.preventDefault();
      const current = UNIT_ORDER.indexOf(state.unit);
      const dir = event.key === "ArrowRight" || event.key === "ArrowDown" ? 1 : -1;
      const nextUnit = UNIT_ORDER[(current + dir + UNIT_ORDER.length) % UNIT_ORDER.length];
      if (selectUnit(nextUnit)) {
        const activeButton = unitButtons.find((item) => item.getAttribute("data-unit") === nextUnit);
        if (activeButton) activeButton.focus();
      }
    });
  });

  if (flipBtn) {
    flipBtn.addEventListener("click", () => {
      state.flipped = !state.flipped;
      updateNormalUi();
      draw();
    });
  }

  if (calibrateBtn) calibrateBtn.addEventListener("click", enterCalibration);
  if (clearBtn) clearBtn.addEventListener("click", clearCalibration);
  if (cancelBtn) cancelBtn.addEventListener("click", () => exitCalibration({ focusCalibrate: true }));
  if (saveBtn) saveBtn.addEventListener("click", saveCalibration);
  if (markerToggleBtn) markerToggleBtn.addEventListener("click", toggleMarkerB);
  if (minusBtn) minusBtn.addEventListener("click", () => setCalSpan(state.calSpan - 1));
  if (plusBtn) plusBtn.addEventListener("click", () => setCalSpan(state.calSpan + 1));
  if (rangeEl) {
    rangeEl.addEventListener("input", () => setCalSpan(Number(rangeEl.value)));
  }

  refButtons.forEach((button) => {
    button.addEventListener("click", () => {
      const id = button.getAttribute("data-ref");
      const nextRef = referenceById(id);
      if (!state.calibrating || !nextRef || button.disabled) return;
      const currentScale = state.calRef ? state.calSpan / state.calRef.mm : effectiveScale();
      state.calRef = nextRef;
      state.calSpan = clampCalSpan(Math.round(currentScale * nextRef.mm), nextRef);
      updateCalUi();
      drawCalibration();
      updateAria();
    });
  });

  // Pointer dragging of the orange handle.
  canvas.addEventListener("pointerdown", (event) => {
    if (!state.calibrating) return;
    const rect = canvas.getBoundingClientRect();
    const x = event.clientX - rect.left;
    const y = event.clientY - rect.top;
    const hx = calPad() + state.calSpan;
    const hy = state.height / 2;
    if (Math.hypot(x - hx, y - hy) > 38) return;
    event.preventDefault();
    state.dragging = true;
    state.pointerId = event.pointerId;
    canvas.setPointerCapture?.(event.pointerId);
    drawCalibration();
  });
  canvas.addEventListener("pointermove", (event) => {
    if (!state.calibrating || !state.dragging || event.pointerId !== state.pointerId) return;
    const rect = canvas.getBoundingClientRect();
    setCalSpan(event.clientX - rect.left - calPad());
    event.preventDefault();
  });
  const endDrag = (event) => {
    if (event.pointerId !== state.pointerId) return;
    state.dragging = false;
    state.pointerId = null;
    if (state.calibrating) drawCalibration();
  };
  canvas.addEventListener("pointerup", endDrag);
  canvas.addEventListener("pointercancel", endDrag);

  // Pointer dragging of the A/B markers (mouse, pen and touch). A press alone
  // never moves a marker: its offset only changes once the pointer travels,
  // relative to the down point, so a line never jumps to the touch position.
  canvas.addEventListener("pointerdown", (event) => {
    if (state.calibrating) return;
    if (event.pointerType === "mouse" && event.button !== 0) return;
    const marker = markerAtPoint(event.clientX, event.clientY);
    if (!marker) return;
    const currentMm = marker === "a" ? state.markers.aMm : state.markers.bMm;
    if (currentMm === null) return;
    event.preventDefault();
    // Keep keyboard nudging available right after grabbing a marker.
    canvas.focus({ preventScroll: true });
    const layout = markerLayout();
    state.markerDrag = {
      pointerId: event.pointerId,
      marker,
      startMm: currentMm,
      startPointerMm: pointerMarkerMm(event.clientX, layout),
      moved: false,
    };
    canvas.classList.add("is-marker-dragging");
    canvas.classList.remove("is-over-marker");
    try {
      canvas.setPointerCapture?.(event.pointerId);
    } catch {
      // Synthetic or already-released pointers: dragging still works while the
      // pointer stays over the canvas.
    }
  });

  canvas.addEventListener("pointermove", (event) => {
    if (state.calibrating) return;
    const drag = state.markerDrag;
    if (drag) {
      if (event.pointerId !== drag.pointerId) return;
      event.preventDefault();
      const layout = markerLayout();
      const target = drag.startMm + (pointerMarkerMm(event.clientX, layout) - drag.startPointerMm);
      const next = moveMarker(state.markers, drag.marker, target, layout.maxMm);
      if (next.aMm !== state.markers.aMm || next.bMm !== state.markers.bMm) {
        state.markers = next;
        drag.moved = true;
        drawNormal();
        updateMarkerUi();
      }
      return;
    }
    if (event.pointerType === "touch") return;
    canvas.classList.toggle("is-over-marker", Boolean(markerAtPoint(event.clientX, event.clientY)));
  });

  const endMarkerDrag = (event) => {
    const drag = state.markerDrag;
    if (!drag || (event && event.pointerId !== drag.pointerId)) return;
    state.markerDrag = null;
    canvas.classList.remove("is-marker-dragging", "is-over-marker");
    draw();
    updateMarkerUi();
    if (drag.moved) announceMarkers();
  };
  // Listen on window for the release so a drag also ends when the pointer is
  // lifted outside the canvas (or the browser cancels it to start scrolling).
  // The canvas listeners also cover synthetic events that do not bubble.
  canvas.addEventListener("pointerup", endMarkerDrag);
  canvas.addEventListener("pointercancel", endMarkerDrag);
  window.addEventListener("pointerup", endMarkerDrag);
  window.addEventListener("pointercancel", endMarkerDrag);
  canvas.addEventListener("lostpointercapture", endMarkerDrag);
  canvas.addEventListener("pointerleave", () => {
    if (!state.markerDrag) canvas.classList.remove("is-over-marker");
  });

  // Keyboard fine-tuning while the canvas is focused in calibration mode.
  canvas.addEventListener("keydown", (event) => {
    if (!state.calibrating) return;
    if (event.key === "ArrowLeft" || event.key === "ArrowDown") {
      event.preventDefault();
      setCalSpan(state.calSpan - 1);
    } else if (event.key === "ArrowRight" || event.key === "ArrowUp") {
      event.preventDefault();
      setCalSpan(state.calSpan + 1);
    } else if (event.key === "Home") {
      event.preventDefault();
      setCalSpan(spanRange(state.calRef).min);
    } else if (event.key === "End") {
      event.preventDefault();
      setCalSpan(spanRange(state.calRef).max);
    }
  });

  // Keyboard nudge for the focused canvas in normal mode only: plain arrows
  // adjust B when it exists (or A before B is added); Shift + arrows always
  // adjusts A. Arrows follow the visual direction, so offset direction is
  // inverted while the zero is flipped. The listener is on the canvas itself,
  // so it never fires for focus in another control or during calibration.
  canvas.addEventListener("keydown", (event) => {
    if (state.calibrating) return;
    if (event.key !== "ArrowLeft" && event.key !== "ArrowRight") return;
    if (event.defaultPrevented || event.altKey || event.ctrlKey || event.metaKey) return;
    const layout = markerLayout();
    if (layout.maxMm <= 0) return;
    const hasB = state.markers.bMm !== null;
    const which = event.shiftKey || !hasB ? "a" : "b";
    const current = which === "a" ? state.markers.aMm : state.markers.bMm;
    if (current === null) return;
    event.preventDefault();
    const direction = event.key === "ArrowRight" ? 1 : -1;
    const target = current + direction * layout.sign * MARKER_STEP_MM;
    const next = moveMarker(state.markers, which, target, layout.maxMm);
    if (next.aMm === state.markers.aMm && next.bMm === state.markers.bMm) return;
    state.markers = next;
    draw();
    updateMarkerUi();
    announceMarkers();
  });

  // Re-layout on resize, orientation change, zoom changes.
  let frame = 0;
  const scheduleResize = () => {
    if (frame) return;
    frame = window.requestAnimationFrame(() => {
      frame = 0;
      resizeCanvas();
      if (state.calibrating && state.calRef) {
        state.calSpan = clampCalSpan(state.calSpan, state.calRef);
        updateCalUi();
      }
      updateNormalUi();
      draw();
    });
  };
  if (typeof ResizeObserver === "function") {
    const observer = new ResizeObserver(scheduleResize);
    observer.observe(canvas);
  }
  window.addEventListener("resize", scheduleResize, { passive: true });
  window.addEventListener("orientationchange", scheduleResize, { passive: true });
  window.visualViewport?.addEventListener("resize", scheduleResize);
  window.visualViewport?.addEventListener("scroll", scheduleResize);

  // devicePixelRatio can change without a window resize (browser zoom, moving
  // between displays). Re-arm a resolution media query each time it changes so
  // a stale calibration is surfaced immediately.
  let dprQuery = null;
  function onDprChange() {
    dprQuery?.removeEventListener("change", onDprChange);
    armDprWatch();
    scheduleResize();
  }
  function armDprWatch() {
    dprQuery = window.matchMedia(`(resolution: ${currentDpr()}dppx)`);
    dprQuery.addEventListener("change", onDprChange);
  }
  armDprWatch();

  // Belt and braces: some embedded/headless browsers do not emit a resize or
  // matchMedia change when DPR/viewport scale changes. Poll cheaply so a stale
  // calibration can never stay "calibrated" after zooming.
  let lastSeenDpr = currentDpr();
  let lastSeenZoom = currentZoom();
  function checkEnvironmentChange() {
    const dpr = currentDpr();
    const zoom = currentZoom();
    if (Math.abs(dpr - lastSeenDpr) > 0.001 || Math.abs(zoom - lastSeenZoom) > 0.001) {
      lastSeenDpr = dpr;
      lastSeenZoom = zoom;
      scheduleResize();
    }
  }
  window.setInterval(checkEnvironmentChange, 400);
  document.addEventListener("visibilitychange", checkEnvironmentChange);
  window.addEventListener("focus", checkEnvironmentChange);

  window.addEventListener(LANG_EVENT, () => {
    updateNormalUi();
    if (state.calibrating) updateCalUi();
    updateAria();
    if (state.calibrating) drawCalibration();
    else drawNormal();
  });

  resizeCanvas();
  updateNormalUi();
  draw();
}
