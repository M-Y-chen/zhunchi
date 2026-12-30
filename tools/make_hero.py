from PIL import Image, ImageDraw, ImageFont, ImageFilter
import random, math

W, H = 2400, 1500
PAPER = (242, 236, 221)
INK = (29, 36, 31)
INK_SOFT = (90, 101, 92)
ACCENT = (228, 87, 46)
ACCENT_DEEP = (197, 69, 31)
RAISED = (252, 248, 240)
HAIR = (218, 209, 190)

img = Image.new("RGB", (W, H), PAPER)
# subtle warm wash top-right
wash = Image.new("RGBA", (W, H), (0, 0, 0, 0))
wd = ImageDraw.Draw(wash)
for r in range(900, 0, -12):
    a = int(16 * (1 - r / 900) ** 2)
    wd.ellipse((W - r * 1.1, -r * 0.9, W + r * 1.1, r * 1.1), fill=(228, 87, 46, a))
img = Image.alpha_composite(img.convert("RGBA"), wash).convert("RGB")

# blueprint dots
d = ImageDraw.Draw(img, "RGBA")
for y in range(24, H, 48):
    for x in range(24, W, 48):
        d.ellipse((x - 2, y - 2, x + 2, y + 2), fill=(29, 36, 31, 22))

def font(name, size, bold=False):
    path = "C:/Windows/Fonts/msyhbd.ttc" if bold else "C:/Windows/Fonts/msyh.ttc"
    if name == "mono":
        path = "C:/Windows/Fonts/consolab.ttf"
    elif name == "mono-r":
        path = "C:/Windows/Fonts/consola.ttf"
    return ImageFont.truetype(path, size)

# brand mark
bx, by, bs = 112, 132, 94
d.rounded_rectangle((bx, by, bx + bs, by + bs), radius=28, fill=ACCENT)
sx0, sx1 = bx + bs * 0.235, bx + bs * 0.765
base_y = by + bs * 0.385
d.line((sx0, base_y, sx1, base_y), fill=RAISED, width=6)
for fx, fe in [(0.235, 0.60), (0.323, 0.50), (0.412, 0.55), (0.5, 0.47), (0.588, 0.55), (0.677, 0.50), (0.765, 0.60)]:
    x = bx + bs * fx
    d.line((x, base_y, x, by + bs * fe), fill=RAISED, width=5)
d.ellipse((bx + bs * 0.73, by + bs * 0.23, bx + bs * 0.80, by + bs * 0.30), fill=RAISED)

# title block
d.text((230, 118), "准尺", font=font("", 112, True), fill=INK)
d.text((236, 260), "屏幕直尺 · 无广告", font=font("", 27), fill=INK_SOFT)

# tagline
d.text((112, 356), "把手机屏幕，", font=font("", 64, True), fill=INK)
d.text((112, 438), "变成一把准尺。", font=font("", 64, True), fill=INK)
# short accent rule
d.rounded_rectangle((112, 550, 206, 558), radius=4, fill=ACCENT)

d.text((112, 596), "用银行卡或真实直尺校准，", font=font("", 28), fill=INK_SOFT)
d.text((112, 638), "刻度按物理像素绘制，A/B 距离自动读。", font=font("", 28), fill=INK_SOFT)

# feature pills
pills = ["实物校准", "5 种单位", "A/B 测距", "离线无广告"]
px = 112
py = 730
for label in pills:
    f = font("", 24, True)
    tw = d.textlength(label, font=f)
    w = int(tw + 44)
    d.rounded_rectangle((px, py, px + w, py + 54), radius=27, fill=RAISED, outline=HAIR, width=2)
    d.ellipse((px + 18, py + 23, px + 26, py + 31), fill=ACCENT)
    d.text((px + 34, py + 10), label, font=f, fill=INK)
    px += w + 14

# left-bottom metadata
d.text((112, 1338), "Android 8.0+   ·   Kotlin + Jetpack Compose", font=font("mono-r", 23), fill=INK_SOFT)
d.text((112, 1378), "release APK ≈ 1 MB   ·   无网络权限   ·   本地存储", font=font("", 23), fill=INK_SOFT)

# phone screenshots with shadows + rounded corners
shots = [
    ("docs/screenshots/markers-portrait.png", "01", "直尺 · A/B 测距"),
    ("docs/screenshots/calibration-card-portrait.png", "02", "实物校准"),
    ("docs/screenshots/unit-mil-portrait.png", "03", "密尔 · 10 mil"),
]
sw = 500
sh = int(sw * 2400 / 1080)
gap = 30
start_x = 800
top = 160
radius = 46

for i, (path, num, caption) in enumerate(shots):
    x = start_x + i * (sw + gap)
    # shadow layer
    shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    sd.rounded_rectangle((x + 4, top + 20, x + sw - 4, top + sh + 26), radius=radius + 6, fill=(20, 25, 20, 90))
    shadow = shadow.filter(ImageFilter.GaussianBlur(26))
    img = Image.alpha_composite(img.convert("RGBA"), shadow).convert("RGB")
    d = ImageDraw.Draw(img, "RGBA")
    # screenshot masked
    shot = Image.open(path).convert("RGB").resize((sw, sh), Image.LANCZOS)
    mask = Image.new("L", (sw, sh), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, sw - 1, sh - 1), radius=radius, fill=255)
    img.paste(shot, (x, top), mask)
    d = ImageDraw.Draw(img, "RGBA")
    d.rounded_rectangle((x, top, x + sw, top + sh), radius=radius, outline=(205, 196, 177, 255), width=2)
    # caption
    cap_font = font("", 27, True)
    cw = d.textlength(caption, font=cap_font)
    d.text((x + sw / 2 - cw / 2, top + sh + 34), caption, font=cap_font, fill=INK)
    num_font = font("mono", 20)
    nw = d.textlength(num, font=num_font)
    d.text((x + sw / 2 - nw / 2, top + sh + 78), num, font=num_font, fill=ACCENT_DEEP)

img.save("docs/screenshots/hero.png", optimize=True)
print("saved", img.size)
