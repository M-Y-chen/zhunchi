from PIL import Image, ImageDraw
from pathlib import Path

S = 2048
SCALE = S / 108.0
ACCENT = (228, 87, 46, 255)
CREAM = (251, 247, 238, 255)
INK = (29, 36, 31, 255)

def P(x, y):
    return (x * SCALE, y * SCALE)

# rounded-square orange background
bg = Image.new("RGBA", (S, S), (0, 0, 0, 0))
d = ImageDraw.Draw(bg)
d.rounded_rectangle((0, 0, S - 1, S - 1), radius=int(S * 0.225), fill=ACCENT)

# foreground artwork in the 108dp adaptive-icon viewport
fg = Image.new("RGBA", (S, S), (0, 0, 0, 0))
fd = ImageDraw.Draw(fg)
# warm paper ruler tile
fd.rounded_rectangle((*P(29, 33), *P(79, 75)), radius=int(8 * SCALE), fill=CREAM)
# baseline
fd.line((*P(38, 45), *P(70, 45)), fill=INK, width=max(1, int(round(2.8 * SCALE))))
# round caps for baseline
r = 2.8 * SCALE / 2
for x, y in [(38, 44.6), (70, 44.6)]:
    fd.ellipse((*P(x - r / SCALE, y - r / SCALE), *P(x + r / SCALE, y + r / SCALE)), fill=INK)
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
out = Image.alpha_composite(bg, fg).resize((512, 512), Image.LANCZOS)
out.save(r"F:\ruler_app\store\xiaomi\icon-512.png", "PNG", optimize=True)
print("icon saved", out.size)
