"""Build the Huawei AppGallery Android-track store assets for 准尺 v1.3.0.

Run with the bundled Python (Pillow required):
    python tools/make_huawei_store_assets.py

Huawei's Android-app requirements (not the HarmonyOS-app track):
    * icon: 216x216 PNG, at most 2 MB; a full square, no self-cut rounded corners
      or transparent border. A 1024x1024 copy is also produced as a fallback for
      upload pages that ask for a larger square icon.
    * screenshots: 3-5 images, 450x800 portrait (or 800x450 landscape), at most
      2 MB each. The 1080x1920 originals are kept as a high-resolution fallback.

The icon is a full-bleed version of the launcher artwork (the store applies its
own mask). Screenshots are downscaled from the five 1080x1920 release captures in
screenshots-source/, without crops: toolbox, ruler, decibel, magnetic, level.
"""
from __future__ import annotations

import shutil
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(r"F:\ruler_app")
OUT = ROOT / "store" / "huawei"
SHOTS_OUT = OUT / "screenshots"
HIRES_OUT = OUT / "screenshots-hires"
SRC_SHOTS = OUT / "screenshots-source"

S = 4096
SCALE = S / 108.0
ACCENT = (228, 87, 46, 255)
CREAM = (251, 247, 238, 255)
INK = (29, 36, 31, 255)


def P(x: float, y: float) -> tuple[float, float]:
    return (x * SCALE, y * SCALE)


def build_icon_master() -> Image.Image:
    # Opaque, full-bleed square. Huawei's store masks the corners itself.
    bg = Image.new("RGBA", (S, S), ACCENT)

    fg = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    fd = ImageDraw.Draw(fg)
    # warm paper ruler tile
    fd.rounded_rectangle((*P(29, 33), *P(79, 75)), radius=int(8 * SCALE), fill=CREAM)
    # baseline
    fd.line((*P(38, 45), *P(70, 45)), fill=INK, width=max(1, int(round(2.8 * SCALE))))
    r = 2.8 * SCALE / 2
    for x, y in [(38, 44.6), (70, 44.6)]:
        fd.ellipse(
            (*P(x - r / SCALE, y - r / SCALE), *P(x + r / SCALE, y + r / SCALE)),
            fill=INK,
        )
    # graduation ticks
    real_ticks = [38, 43.3, 48.7, 54, 59.3, 64.7, 70]
    bottoms = [55, 50, 52.5, 50, 52.5, 50, 55]
    for x, y2 in zip(real_ticks, bottoms):
        fd.line((*P(x, 45), *P(x, y2)), fill=INK, width=max(1, int(round(2.2 * SCALE))))
        rr = 2.2 * SCALE / 2
        cx, cy = P(x, y2)
        fd.ellipse((cx - rr, cy - rr, cx + rr, cy + rr), fill=INK)
    # vermilion index dot
    cx, cy = P(70, 39)
    rr = 2.4 * SCALE
    fd.ellipse((cx - rr, cy - rr, cx + rr, cy + rr), fill=ACCENT)
    # rotate the whole group by -8 degrees about the 108dp centre
    fg = fg.rotate(-8, resample=Image.BICUBIC, center=(S / 2, S / 2))
    return Image.alpha_composite(bg, fg)


def main() -> None:
    SHOTS_OUT.mkdir(parents=True, exist_ok=True)
    HIRES_OUT.mkdir(parents=True, exist_ok=True)

    master = build_icon_master()
    for size in (216, 1024):
        icon = master.resize((size, size), Image.LANCZOS).convert("RGB")
        path = OUT / f"icon-{size}.png"
        icon.save(path, "PNG", optimize=True)
        print(f"icon -> {path.name} {icon.size} {path.stat().st_size} B")

    sources = sorted(SRC_SHOTS.glob("*.png"))
    if len(sources) != 5:
        raise SystemExit(f"expected 5 source screenshots, found {len(sources)}")
    for src in sources:
        with Image.open(src) as im:
            if im.size != (1080, 1920):
                raise SystemExit(f"unexpected source size for {src.name}: {im.size}")
            shot = im.convert("RGB").resize((450, 800), Image.LANCZOS)
        dest = SHOTS_OUT / src.name
        shot.save(dest, "PNG", optimize=True)
        shutil.copyfile(src, HIRES_OUT / src.name)
        print(f"shot -> {dest.name} {shot.size} {dest.stat().st_size} B (hires copied)")
    print("Huawei store assets generated")


if __name__ == "__main__":
    main()
