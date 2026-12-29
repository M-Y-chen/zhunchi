#!/usr/bin/env python3
"""Pixel-level ruler tick spacing measurement for the Zhunchi Android app.

Usage (bundled Python has Pillow + numpy):
  python tools/qa/measure_ticks.py --image tools/qa/artifacts/round2/05-calibrated-ruler-portrait.png \
      --orientation portrait --px-per-mm 16.735

Method
------
* Ruler ticks are dark lines; the zero line is orange.
* Portrait, zero at top: the 0 line is the orange horizontal line near the top-left
  (rows y where orange pixels span x 45..105). Major (1 cm) ticks are darker
  horizontal lines that reach x 86..108; minor/half ticks are shorter, and the
  numeric labels start at x >= ~118, so a dark-pixel count in x 86..108 per row
  isolates the 1 cm ticks. Adjacent dark rows are clustered; cluster mean = tick y.
* Landscape, zero at left: the 0 line is the orange vertical line near x 168..171.
  Major ticks reach y 282..302; a dark-pixel count in that y window per column
  isolates the 1 cm ticks (minor ticks stop above y=280, labels start near y=340).
* Expected distance for n cm = n * 10 * px_per_mm. Measured distance uses the
  orange zero-line centre and the detected major tick centres.
* The 10 cm tick is hidden behind the bottom panel in the calibrated portrait
  screenshot (16.735 px/mm) but visible in the uncalibrated portrait (16.535)
  and in the calibrated landscape screenshot, which are used for 5->10 cm checks.

Exit code 0 if every checked distance is within --tolerance px, else 1.
"""
import argparse
import json
import os
import sys

import numpy as np
from PIL import Image


def clusters_of(indices, gap=2):
    out = []
    for i in indices:
        if out and i - out[-1][-1] <= gap:
            out[-1].append(int(i))
        else:
            out.append([int(i)])
    return out


def centres(clusters):
    return [round(sum(c) / len(c), 2) for c in clusters]


def analyze(image, orientation, px_per_mm, tolerance, sample=None):
    im = Image.open(image).convert("RGB")
    a = np.asarray(im).astype(int)
    h, w, _ = a.shape
    r, g, b = a[:, :, 0], a[:, :, 1], a[:, :, 2]
    lum = 0.299 * r + 0.587 * g + 0.114 * b
    dark = lum < 120
    orange = (r > 180) & (g > 40) & (g < 140) & (b < 110) & ((r - g) > 80)
    cm = 10.0  # mm per major tick
    spacing = cm * px_per_mm
    res = {
        "image": image,
        "orientation": orientation,
        "image_size": [w, h],
        "px_per_mm": px_per_mm,
        "expected_cm_spacing_px": round(spacing, 3),
        "tolerance_px": tolerance,
    }

    if orientation == "portrait":
        # 1) zero line (orange) near the top-left
        zero_rows = [y for y in range(275, min(h, 420)) if orange[y, 45:105].sum() > 30]
        if not zero_rows:
            raise SystemExit("Could not find orange zero line (portrait, top).")
        zero = round(sum(zero_rows) / len(zero_rows), 2)
        res["zero_axis"] = "y"
        res["zero_center"] = zero
        res["zero_pixels"] = [min(zero_rows), max(zero_rows)]
        # 2) major tick rows: dark pixels in a window only long ticks reach
        if sample is None:
            sample = (86, 108)
        x0, x1 = sample
        y_min = int(round(zero)) + 10
        # The ruler view ends around y=2018; the bottom panel (unit tabs / buttons) starts
        # near y=2000 and contains unrelated dark glyphs, so stop before it.
        y_rule_end = 2005
        rows = [y for y in range(y_min, min(h, y_rule_end)) if dark[y, x0:x1].sum() >= 10]
        tick_centres = centres(clusters_of(rows))
        if len(tick_centres) < 5:
            raise SystemExit("Too few major ticks detected (%d); adjust --sample." % len(tick_centres))
        # sort ascending: 1 cm, 2 cm, ...; drop outliers separated by a gap > 1.8 cm
        tick_centres = sorted(tick_centres)
        kept = [tick_centres[0]]
        for t in tick_centres[1:]:
            if t - kept[-1] > 1.8 * spacing:
                break
            kept.append(t)
        tick_centres = kept
        measured = [round(t - zero, 2) for t in tick_centres]
    elif orientation == "landscape":
        zero_cols = [x for x in range(100, 300) if orange[195:365, x].sum() > 30]
        if not zero_cols:
            raise SystemExit("Could not find orange zero line (landscape, left).")
        zero = round(sum(zero_cols) / len(zero_cols), 2)
        res["zero_axis"] = "x"
        res["zero_center"] = zero
        res["zero_pixels"] = [min(zero_cols), max(zero_cols)]
        if sample is None:
            sample = (282, 302)
        y0, y1 = sample
        x_min = int(round(zero)) + 10
        cols = [x for x in range(x_min, min(w, 2395)) if dark[y0:y1, x].sum() >= 10]
        tick_centres = centres(clusters_of(cols))
        if len(tick_centres) < 5:
            raise SystemExit("Too few major ticks detected (%d); adjust --sample." % len(tick_centres))
        tick_centres = sorted(tick_centres)
        kept = [tick_centres[0]]
        for t in tick_centres[1:]:
            if t - kept[-1] > 1.8 * spacing:
                break
            kept.append(t)
        tick_centres = kept
        measured = [round(t - zero, 2) for t in tick_centres]
    else:
        raise SystemExit("orientation must be portrait or landscape")

    res["sample_window"] = list(sample)
    res["ticks_detected"] = len(tick_centres)
    res["major_tick_centres"] = tick_centres
    # expected distance from zero for tick index i (1-based cm)
    res["ticks"] = []
    for i, (c, d) in enumerate(zip(tick_centres, measured), start=1):
        exp = round(i * spacing, 2)
        res["ticks"].append({
            "cm": i,
            "center_px": c,
            "measured_from_zero_px": d,
            "expected_from_zero_px": exp,
            "error_px": round(d - exp, 2),
        })

    # distance checks
    def dist(a_cm, b_cm):
        # measured centre for cm mark a/b; 0 means zero line
        if a_cm == 0:
            ca = zero
        else:
            if a_cm > len(tick_centres):
                return None
            ca = tick_centres[a_cm - 1]
        if b_cm > len(tick_centres):
            return None
        cb = tick_centres[b_cm - 1]
        return round(cb - ca, 2)

    checks = []
    for a_cm, b_cm in [(0, 5), (5, 10), (0, 10), (1, 5), (5, 9), (0, 9), (10, 13)]:
        d = dist(a_cm, b_cm)
        if d is None:
            continue
        exp = round((b_cm - a_cm) * spacing, 2)
        err = round(d - exp, 2)
        checks.append({
            "range_cm": "%d->%d" % (a_cm, b_cm),
            "measured_px": d,
            "expected_px": exp,
            "error_px": err,
            "within_tolerance": abs(err) <= tolerance,
        })
    res["checks"] = checks
    # mean per-cm spacing and implied px/mm
    if len(tick_centres) >= 2:
        span = tick_centres[-1] - tick_centres[0]
        n = len(tick_centres) - 1
        res["mean_cm_spacing_from_ticks_px"] = round(span / n, 4)
        res["implied_px_per_mm_from_ticks"] = round(span / n / cm, 5)
    if len(tick_centres) >= 1:
        res["implied_px_per_mm_from_zero_and_last"] = round((tick_centres[-1] - zero) / (len(tick_centres) * cm), 5)
    res["all_checks_pass"] = all(c["within_tolerance"] for c in checks)
    return res


def main():
    ap = argparse.ArgumentParser(description="Measure ruler tick spacing in a screenshot.")
    ap.add_argument("--image", required=True)
    ap.add_argument("--orientation", required=True, choices=["portrait", "landscape"])
    ap.add_argument("--px-per-mm", type=float, required=True)
    ap.add_argument("--tolerance", type=float, default=2.0)
    ap.add_argument("--sample", type=int, nargs=2, default=None,
                    help="pixel window isolating major ticks, e.g. --sample 86 108 (portrait x) or 282 302 (landscape y)")
    ap.add_argument("--json", default=None, help="write full result as JSON")
    ap.add_argument("--label", default="")
    args = ap.parse_args()
    res = analyze(args.image, args.orientation, args.px_per_mm, args.tolerance, tuple(args.sample) if args.sample else None)
    if args.label:
        res["label"] = args.label
    print("== %s ==" % (args.label or os.path.basename(args.image)))
    print("image: %s  size: %dx%d  orientation: %s" % (res["image"], res["image_size"][0], res["image_size"][1], res["orientation"]))
    print("configured px/mm: %.4f  expected 1 cm spacing: %.3f px  (tolerance +/-%.1f px)" % (res["px_per_mm"], res["expected_cm_spacing_px"], res["tolerance_px"]))
    print("zero line (%s) centre: %.2f  pixels %s" % (res["zero_axis"], res["zero_center"], res["zero_pixels"]))
    print("major ticks detected: %d (1 cm .. %d cm)" % (res["ticks_detected"], res["ticks_detected"]))
    for t in res["ticks"]:
        print("  %2d cm: centre=%8.2f  from zero=%8.2f  expected=%8.2f  err=%+.2f" % (
            t["cm"], t["center_px"], t["measured_from_zero_px"], t["expected_from_zero_px"], t["error_px"]))
    print("distance checks:")
    for c in res["checks"]:
        print("  %-7s measured=%8.2f  expected=%8.2f  err=%+.2f  %s" % (
            c["range_cm"], c["measured_px"], c["expected_px"], c["error_px"], "PASS" if c["within_tolerance"] else "FAIL"))
    if "mean_cm_spacing_from_ticks_px" in res:
        print("mean per-cm spacing (first tick -> last tick): %.4f px -> implied %.5f px/mm" % (
            res["mean_cm_spacing_from_ticks_px"], res["implied_px_per_mm_from_ticks"]))
    print("ALL_CHECKS_PASS=%s" % res["all_checks_pass"])
    if args.json:
        with open(args.json, "w", encoding="utf-8") as f:
            json.dump(res, f, ensure_ascii=False, indent=2)
        print("json: %s" % args.json)
    return 0 if res["all_checks_pass"] else 1


if __name__ == "__main__":
    sys.exit(main())
