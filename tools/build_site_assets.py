from PIL import Image, ImageDraw
from pathlib import Path
import shutil

ROOT = Path(r"F:\ruler_app")
QA = ROOT / "tools/qa/artifacts"
SITE = ROOT / "site"
IMG = SITE / "assets/img"
SCR = IMG / "screens"
for d in [IMG, SCR, SITE / "download", SITE / "assets/css", SITE / "assets/js", SITE / "tests"]:
    d.mkdir(parents=True, exist_ok=True)

shots = {
    "ruler-calibrated.webp": QA / "round4/40-25-FINAL-state.png",
    "ruler-landscape.webp": QA / "round4/40-11-final-calibrated-landscape.png",
    "first-run.webp": QA / "round4/40-01-fresh-first-run.png",
    "guide-landscape.webp": QA / "round4/40-04-guide-card-landscape.png",
    "save-feedback.webp": QA / "round4/40-06-save-inline-immediate.png",
    "calibration.webp": QA / "round2/02-calibration-portrait.png",
    "unit-mil.webp": QA / "round2/09-mil-portrait.png",
    "unit-inch.webp": QA / "round2/09-in-portrait.png",
    "unit-foot.webp": QA / "round2/09-ft-portrait.png",
    "unit-mm.webp": QA / "round2/09-mm-portrait.png",
    "flipped.webp": QA / "round2/08-flipped-portrait.png",
    "about.webp": QA / "round2/06-calibrated-about.png",
}
for name, src in shots.items():
    if not src.exists():
        print("MISSING", src)
        continue
    im = Image.open(src).convert("RGB")
    im.save(SCR / name, "WEBP", quality=88, method=6)
    print(name, im.size, (SCR / name).stat().st_size)

# copy APK for static download
apk = ROOT / "dist/zhunchi-1.0.0.apk"
shutil.copy2(apk, SITE / "download/zhunchi-1.0.0.apk")

# raster brand mark + icons matching the in-app tile
def draw_mark(size, radius_ratio=0.29):
    scale = 4
    S = size * scale
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    r = int(S * radius_ratio)
    d.rounded_rectangle((0, 0, S - 1, S - 1), radius=r, fill=(228, 87, 46, 255))
    cream = (252, 248, 240, 255)
    stroke = S * 0.062
    base_y = S * 0.385
    x0, x1 = S * 0.235, S * 0.765
    def line(x1_, y1_, x2_, y2_, w):
        d.line((x1_, y1_, x2_, y2_), fill=cream, width=max(1, int(round(w))))
        rr = w / 2
        for (x_, y_) in ((x1_, y1_), (x2_, y2_)):
            d.ellipse((x_ - rr, y_ - rr, x_ + rr, y_ + rr), fill=cream)
    line(x0, base_y, x1, base_y, stroke)
    for fx, fe in [(0.235, 0.60), (0.323, 0.50), (0.412, 0.55), (0.50, 0.47), (0.588, 0.55), (0.677, 0.50), (0.765, 0.60)]:
        x = S * fx
        line(x, base_y, x, S * fe, stroke * 0.82)
    rr = S * 0.04
    d.ellipse((S * 0.765 - rr, S * 0.265 - rr, S * 0.765 + rr, S * 0.265 + rr), fill=(252, 248, 240, 235))
    return im.resize((size, size), Image.LANCZOS)

for name, size in [("favicon-32.png", 32), ("apple-touch-icon.png", 180), ("icon-192.png", 192), ("icon-512.png", 512)]:
    draw_mark(size).save(IMG / name)
    print(name, (IMG / name).stat().st_size)

# standalone mark for <img> usage / favicon.svg rendered to png for consistent look
mark = draw_mark(512, 0.29)
mark.save(IMG / "mark-512.png")
print("mark-512.png", (IMG / "mark-512.png").stat().st_size)
