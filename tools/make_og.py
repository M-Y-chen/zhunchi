from PIL import Image, ImageDraw, ImageFont, ImageFilter
from pathlib import Path
W, H = 1200, 630
BG=(10,11,9); TEXT=(244,239,227); SOFT=(214,209,196); MUTED=(163,158,146); ACCENT=(255,107,69); PAPER=(242,236,221)
img = Image.new("RGB",(W,H),BG)
# warm glow right
glow = Image.new("RGBA",(W,H),(0,0,0,0)); gd=ImageDraw.Draw(glow)
for r in range(650, 0, -10):
    a=int(46*(1-r/650)**2)
    gd.ellipse((980-r, 250-r*0.85, 980+r, 250+r*0.85), fill=(255,107,69,a))
img=Image.alpha_composite(img.convert("RGBA"), glow).convert("RGB")
d=ImageDraw.Draw(img,"RGBA")
for y in range(18,H,24):
    for x in range(18,W,24):
        d.ellipse((x-1,y-1,x+1,y+1), fill=(244,239,227,20))

def font(size, bold=True, mono=False):
    if mono:
        return ImageFont.truetype("C:/Windows/Fonts/consolab.ttf", size)
    return ImageFont.truetype("C:/Windows/Fonts/msyhbd.ttc" if bold else "C:/Windows/Fonts/msyh.ttc", size)

def draw_mark(x, y, s):
    im = Image.new("RGBA",(s*4,s*4),(0,0,0,0)); m=ImageDraw.Draw(im); S=s*4
    m.rounded_rectangle((0,0,S-1,S-1), radius=int(S*0.29), fill=(228,87,46,255))
    cream=(252,248,240,255)
    def line(a,b,c,dd,w):
        m.line((a,b,c,dd), fill=cream, width=max(1,int(round(w))))
        rr=w/2
        for (px,py) in ((a,b),(c,dd)): m.ellipse((px-rr,py-rr,px+rr,py+rr), fill=cream)
    base=S*0.385
    line(S*0.235,base,S*0.765,base,S*0.062)
    for fx,fe in [(0.235,0.60),(0.323,0.50),(0.412,0.55),(0.50,0.47),(0.588,0.55),(0.677,0.50),(0.765,0.60)]:
        line(S*fx,base,S*fx,S*fe,S*0.062*0.82)
    rr=S*0.04; m.ellipse((S*0.765-rr,S*0.265-rr,S*0.765+rr,S*0.265+rr), fill=(252,248,240,235))
    img.paste(im.resize((s,s), Image.LANCZOS), (x,y), im.resize((s,s), Image.LANCZOS))

# brand row
draw_mark(64, 52, 58)
d.text((138, 44), "准尺", font=font(38), fill=TEXT)
d.text((140, 92), "屏幕直尺 · 离线 · 本地存储", font=font(17, False), fill=MUTED)

# headline
d.text((62, 146), "每一格，", font=font(86), fill=TEXT)
x=62; y=250
for txt, color in [("都", TEXT), ("算数", ACCENT), ("。", TEXT)]:
    d.text((x,y), txt, font=font(86), fill=color)
    x += d.textlength(txt, font=font(86))
# accent rule
d.rounded_rectangle((64, 372, 156, 379), radius=4, fill=ACCENT)

# lead
d.text((64, 404), "用银行卡或真实直尺校准，", font=font(26, False), fill=SOFT)
d.text((64, 445), "刻度按物理像素绘制，A/B 距离自动读。", font=font(26, False), fill=SOFT)
d.text((64, 520), "Android 8.0+   ·   约 1.04 MB   ·   离线 · 无网络权限", font=font(19, False), fill=MUTED)

# phone images
def phone(path, x, y, h, radius, angle=0, shadow=True):
    im=Image.open(path).convert("RGB"); w=int(round(h*im.width/im.height)); im=im.resize((w,h), Image.LANCZOS)
    pad=8
    frame=Image.new("RGBA",(w+pad*2,h+pad*2),(0,0,0,0)); fd=ImageDraw.Draw(frame)
    fd.rounded_rectangle((0,0,w+pad*2-1,h+pad*2-1), radius=radius+pad, fill=(11,13,10,255), outline=(255,255,255,38), width=1)
    mask=Image.new("L",(w,h),0); ImageDraw.Draw(mask).rounded_rectangle((0,0,w-1,h-1), radius=radius, fill=255)
    frame.paste(im,(pad,pad),mask)
    if angle: frame=frame.rotate(angle, expand=True, resample=Image.BICUBIC)
    if shadow:
        sh=Image.new("RGBA",(W,H),(0,0,0,0)); sd=ImageDraw.Draw(sh)
        sd.rounded_rectangle((x+4,y+16,x+frame.width-4,y+frame.height+18), radius=radius+10, fill=(0,0,0,150))
        sh=sh.filter(ImageFilter.GaussianBlur(22))
        img.paste(Image.alpha_composite(img.convert("RGBA"), sh).convert("RGB"), (0,0))
    img.paste(frame,(x,y),frame)

phone("F:/ruler_app/site/assets/img/screens/calibration.webp", 792, 138, 432, 26, angle=4)
phone("F:/ruler_app/site/assets/img/screens/ruler-calibrated.webp", 884, 44, 548, 30)
# calibrated chip
chip_w=244; chip_h=34; cx=782; cy=70
d.rounded_rectangle((cx,cy,cx+chip_w,cy+chip_h), radius=17, fill=(16,18,14,235), outline=(244,239,227,38), width=1)
d.ellipse((cx+14,cy+13,cx+22,cy+21), fill=(82,211,164,255))
d.text((cx+30,cy+8), "已校准 · 16.735 px/mm", font=font(13, False), fill=TEXT)
# bottom tick strip
for i in range(0, W, 24):
    h = 16 if (i//24) % 5 == 0 else 9
    d.line((i, H, i, H-h), fill=(244,239,227,30), width=1)

img.save("F:/ruler_app/site/assets/img/og-cover.jpg", "JPEG", quality=90, optimize=True, progressive=True)
print("saved og", img.size)
