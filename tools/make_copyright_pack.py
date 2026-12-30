"""Build the software-copyright PDFs (source code + user manual) for 准尺 V1.2.1.

Run with the bundled Python (reportlab is installed there):
    python tools/make_copyright_pack.py

Outputs:
    store/xiaomi/copyright/02-源代码.pdf
    store/xiaomi/copyright/03-软件说明书.pdf

Source-code format follows the common CNIPA practice: 50 lines per page; if the
whole listing exceeds 60 pages, submit the first 30 and last 30 pages. Headers
carry the software name, version and page number.
"""
from __future__ import annotations

import math
from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas
from reportlab.platypus import (
    Image,
    KeepTogether,
    PageBreak,
    Paragraph,
    SimpleDocTemplate,
    Spacer,
)

ROOT = Path(r"F:\ruler_app")
OUT = ROOT / "store" / "xiaomi" / "copyright"
OUT.mkdir(parents=True, exist_ok=True)
APP_NAME = "准尺"
VERSION = "V1.2.1"
DEVELOPER = "陈名洋"
DATE_CN = "2026年12月30日"
SCREENSHOTS = ROOT / "store" / "xiaomi" / "screenshots"
DOC_SHOTS = ROOT / "docs" / "screenshots"

pdfmetrics.registerFont(TTFont("SimHei", r"C:\Windows\Fonts\simhei.ttf"))
pdfmetrics.registerFont(TTFont("SimFang", r"C:\Windows\Fonts\simfang.ttf"))
pdfmetrics.registerFontFamily("SimHei", normal="SimHei", bold="SimHei", italic="SimHei", boldItalic="SimHei")
pdfmetrics.registerFontFamily("SimFang", normal="SimFang", bold="SimFang", italic="SimFang", boldItalic="SimFang")

INK = colors.HexColor("#1D241F")
ACCENT = colors.HexColor("#C5451F")
SOFT = colors.HexColor("#5A655C")

# --------------------------------------------------------------------------- #
# 1. Source code
# --------------------------------------------------------------------------- #
SOURCE_FILES: list[Path] = []
SOURCE_FILES += sorted((ROOT / "app" / "src" / "main" / "java" / "com" / "zhunchi" / "ruler").rglob("*.kt"))
SOURCE_FILES += sorted((ROOT / "app" / "src" / "main" / "res").rglob("*.xml"))
SOURCE_FILES += [ROOT / "app" / "src" / "main" / "AndroidManifest.xml"]

MAX_COLS = 118
LINES_PER_PAGE = 50


def wrap_line(line: str) -> list[str]:
    line = line.rstrip("\n").rstrip("\r")
    if len(line) <= MAX_COLS:
        return [line]
    return [line[i : i + MAX_COLS] for i in range(0, len(line), MAX_COLS)]


display: list[str] = []
for path in SOURCE_FILES:
    rel = path.relative_to(ROOT).as_posix()
    marker = "<!-- " if path.suffix == ".xml" else "// "
    close = " -->" if path.suffix == ".xml" else ""
    display.append(f"{marker}===== {rel} ====={close}")
    for raw in path.read_text(encoding="utf-8").splitlines():
        display.extend(wrap_line(raw))
    display.append("")

total_pages = math.ceil(len(display) / LINES_PER_PAGE)
all_pages = [display[i * LINES_PER_PAGE : (i + 1) * LINES_PER_PAGE] for i in range(total_pages)]
if total_pages > 60:
    selected_pages = all_pages[:30] + all_pages[-30:]
    selection_note = f"共 {total_pages} 页，提交前 30 页与后 30 页（本文件按 1–60 连续编号）"
else:
    selected_pages = all_pages
    selection_note = f"共 {total_pages} 页，提交全部"

source_pdf = OUT / "02-源代码.pdf"
c = canvas.Canvas(str(source_pdf), pagesize=A4)
c.setTitle(f"{APP_NAME} {VERSION} 源代码")
c.setAuthor(DEVELOPER)
page_w, page_h = A4
font_size = 7.8
line_h = 12.6
left = 38
top_y = page_h - 74
for idx, page in enumerate(selected_pages, start=1):
    c.setFillColor(INK)
    c.setFont("SimHei", 9.5)
    c.drawString(38, page_h - 42, f"{APP_NAME} {VERSION} 源代码")
    c.setFont("SimFang", 8.5)
    c.drawRightString(page_w - 38, page_h - 42, f"第 {idx} 页 / 共 {len(selected_pages)} 页")
    c.setStrokeColor(colors.HexColor("#DAD1BE"))
    c.setLineWidth(0.5)
    c.line(38, page_h - 49, page_w - 38, page_h - 49)
    c.setFont("SimFang", font_size)
    c.setFillColor(INK)
    y = top_y
    for line in page:
        c.drawString(left, y, line)
        y -= line_h
    c.setFont("SimFang", 8)
    c.setFillColor(SOFT)
    c.drawString(38, 26, f"申请人：{DEVELOPER}  ·  开发完成日期：{DATE_CN}  ·  {selection_note}")
    c.showPage()
c.save()
print(f"source: {len(SOURCE_FILES)} files, {len(display)} display lines, {total_pages} pages -> {len(selected_pages)} selected")

# --------------------------------------------------------------------------- #
# 2. User manual
# --------------------------------------------------------------------------- #
manual_pdf = OUT / "03-软件说明书.pdf"
body = ParagraphStyle(
    "body", fontName="SimFang", fontSize=10.5, leading=18, textColor=INK, spaceAfter=6, wordWrap="CJK"
)
body_small = ParagraphStyle(
    "body_small", parent=body, fontSize=9.5, leading=16, textColor=SOFT
)
h1 = ParagraphStyle("h1", fontName="SimHei", fontSize=16, leading=24, textColor=INK, spaceBefore=10, spaceAfter=8)
h2 = ParagraphStyle("h2", fontName="SimHei", fontSize=12.5, leading=20, textColor=ACCENT, spaceBefore=8, spaceAfter=4)
caption = ParagraphStyle(
    "caption", fontName="SimFang", fontSize=9, leading=14, textColor=SOFT, alignment=TA_CENTER, spaceBefore=4
)
cover_title = ParagraphStyle("cover_title", fontName="SimHei", fontSize=30, leading=44, textColor=INK, alignment=TA_CENTER)
cover_sub = ParagraphStyle("cover_sub", fontName="SimHei", fontSize=17, leading=30, textColor=ACCENT, alignment=TA_CENTER)


def image_flow(path: Path, width_mm: float = 78, caption_text: str = "") -> list:
    from PIL import Image as PILImage

    w, h = PILImage.open(path).size
    width = width_mm * mm
    height = width * h / w
    items = [Image(str(path), width=width, height=height)]
    if caption_text:
        items.append(Paragraph(caption_text, caption))
    return items


def make_table_of_images(items: list[tuple[Path, str]], width_mm: float = 76) -> KeepTogether:
    from PIL import Image as PILImage

    cells = []
    for path, cap in items:
        w, h = PILImage.open(path).size
        width = width_mm * mm
        height = width * h / w
        cells.append([Image(str(path), width=width, height=height), Paragraph(cap, caption)])
    # two side-by-side columns
    from reportlab.platypus import Table

    rows = []
    for i in range(0, len(cells), 2):
        row = []
        for cell in cells[i : i + 2]:
            row.append([cell[0], cell[1]])
        if len(row) == 1:
            row.append("")
        rows.append(row)
    table = Table(rows, colWidths=[86 * mm, 86 * mm], hAlign="CENTER")
    return KeepTogether([table])


def header_footer(canvas_obj, doc):
    canvas_obj.saveState()
    canvas_obj.setFillColor(INK)
    canvas_obj.setFont("SimHei", 9)
    canvas_obj.drawString(20 * mm, A4[1] - 15 * mm, f"{APP_NAME} {VERSION} 软件说明书")
    canvas_obj.setFont("SimFang", 8.5)
    canvas_obj.drawRightString(A4[0] - 20 * mm, A4[1] - 15 * mm, f"第 {doc.page} 页")
    canvas_obj.setStrokeColor(colors.HexColor("#DAD1BE"))
    canvas_obj.setLineWidth(0.5)
    canvas_obj.line(20 * mm, A4[1] - 17 * mm, A4[0] - 20 * mm, A4[1] - 17 * mm)
    canvas_obj.setFont("SimFang", 8)
    canvas_obj.setFillColor(SOFT)
    canvas_obj.drawString(20 * mm, 12 * mm, f"开发者：{DEVELOPER}  ·  联系邮箱：myaiwa@outlook.com")
    canvas_obj.restoreState()


doc = SimpleDocTemplate(
    str(manual_pdf),
    pagesize=A4,
    leftMargin=20 * mm,
    rightMargin=20 * mm,
    topMargin=24 * mm,
    bottomMargin=20 * mm,
    title=f"{APP_NAME} {VERSION} 软件说明书",
    author=DEVELOPER,
)
story: list = []

# Cover
story.append(Spacer(1, 45 * mm))
story.append(Paragraph("软件说明书", cover_title))
story.append(Spacer(1, 8 * mm))
story.append(Paragraph(f"{APP_NAME} · 可校准的离线 Android 屏幕直尺", cover_sub))
story.append(Spacer(1, 22 * mm))
story.append(Paragraph("软件名称：准尺", ParagraphStyle("cover_meta", fontName="SimHei", fontSize=13, leading=26, alignment=TA_CENTER, textColor=INK)))
story.append(Paragraph("版本号：V1.2.1", ParagraphStyle("cover_meta2", fontName="SimHei", fontSize=13, leading=26, alignment=TA_CENTER, textColor=INK)))
story.append(Paragraph("开发者：陈名洋（个人开发者）", ParagraphStyle("cover_meta3", fontName="SimHei", fontSize=13, leading=26, alignment=TA_CENTER, textColor=INK)))
story.append(Paragraph("完成日期：2026年12月30日", ParagraphStyle("cover_meta4", fontName="SimHei", fontSize=13, leading=26, alignment=TA_CENTER, textColor=INK)))
story.append(Spacer(1, 18 * mm))
story.append(Paragraph("本说明书用于软件著作权登记及应用商店资料说明，介绍准尺 V1.2.1 的功能、运行环境、操作流程、技术特点与隐私设计。", body_small))
story.append(PageBreak())

# 1 Overview
story.append(Paragraph("1. 软件概述", h1))
story.append(Paragraph(
    "准尺是一款运行于 Android 手机的离线屏幕直尺工具，使用 Kotlin 与 Jetpack Compose 原生开发。它用银行卡/身份证或真实直尺对屏幕进行实物校准，得到当前设备专属的 px/mm 比例；此后刻度按物理像素位置绘制，并可在厘米、毫米、英寸、英尺、密尔五种单位间切换。",
    body,
))
story.append(Paragraph(
    "V1.2.1 在直尺基础上提供两条可拖动的测量标线：橙色 A 起点可移动，底部按钮可添加/删除深色 B 终点，A/B 之间的距离按当前单位自动读出，翻转刻度时两条标线一起镜像、读数不变。应用不声明网络权限或任何用户权限，校准、单位偏好与隐私同意版本只保存在本机应用私有目录。",
    body,
))
story.append(Paragraph("主要功能", h2))
for line in [
    "• 实物校准：银行卡/身份证长边 85.60 mm、短边 53.98 mm，或直尺 5 cm / 10 cm 参照；支持拖动与 1 px 微调。",
    "• 物理像素刻度：刻度位置 = 毫米偏移 × 校准后的 px/mm，不经过 dp 或系统密度换算。",
    "• 五种单位：cm、mm、in（1/16 分度）、ft（十进制）、mil（10 mil 分度）。",
    "• A/B 双标线测距：添加/删除 B、拖动 A/B 实时读数、A ≤ B 钳制、标签错开、翻转镜像、1 mm 无障碍微调。",
    "• 横竖屏自适应：竖屏沿左侧纵向、横屏沿顶部横向显示；旋转自动切换。",
    "• 隐私同意与政策：首次启动先展示隐私同意说明；App 内可查看完整隐私政策；About 中展示开发者 陈名洋 与联系邮箱。",
]:
    story.append(Paragraph(line, body))

# 2 Environment
story.append(Paragraph("2. 运行环境", h1))
story.append(Paragraph(
    "硬件环境：Android 智能手机或平板，建议 1080×2400 或更高分辨率屏幕；开发与构建使用 Windows PC。",
    body,
))
story.append(Paragraph(
    "软件环境：Android 8.0（API 26）及以上；应用完全离线运行，不依赖服务器、账号或网络。开发环境为 JDK 17、Android SDK Platform 36、Build-Tools 36.0.0、Gradle 8.14.3、Kotlin 2.2.21、Jetpack Compose BOM 2025.11.01。",
    body,
))
story.append(Paragraph(
    "安装包：单一 APK（约 1.01 MiB），包名 com.zhunchi.ruler，版本 1.2.1（versionCode 5），使用开发者 陈名洋 的正式发布密钥签名。",
    body,
))

# 3 Install & first launch
story.append(Paragraph("3. 安装与首次启动", h1))
story.append(Paragraph(
    "将 APK 安装到 Android 手机。首次打开时，应用不会直接进入测量界面，而是先展示「先了解隐私，再开始测量」的隐私同意页，说明本地数据、权限与第三方 SDK 情况。",
    body,
))
story.append(Paragraph(
    "用户必须主动勾选「我已阅读并同意《准尺隐私政策》」，再点击「同意并继续」，才能进入直尺；未勾选时按钮不可用。点击「不同意并退出」或按系统返回键将退出应用且不记录同意。同意结果仅在本地保存政策版本号（2026-12-30.1），下次启动不再重复询问；政策发生需要重新同意的变更时会再次展示。",
    body,
))
story.append(Paragraph(
    "同意页同时提供「查看完整隐私政策」入口，展示开发者 陈名洋、联系邮箱 myaiwa@outlook.com、公开政策地址及十个条款。",
    body,
))
story.append(PageBreak())
story.append(Paragraph("图 1  首次启动的隐私同意页", h2))
story.extend(image_flow(DOC_SHOTS / "first-run.png", 82, "首次打开先阅读隐私说明并主动勾选同意"))
story.append(PageBreak())

# 4 Calibration
story.append(Paragraph("4. 实物校准", h1))
story.append(Paragraph(
    "底部「校准刻度」或顶部状态胶囊可进入校准页。应用根据当前屏幕方向与可用空间推荐放得下的参照物：竖屏通常显示银行卡短边与直尺 5 cm，横屏可使用更长参照。",
    body,
))
story.append(Paragraph(
    "把实物贴齐屏幕上的两条标线：深色固定线为起点，橙色圆形把手为可拖动的终点。可拖动把手，或用底部「− / +」按 1 px 微调；确认后点击「保存校准」。应用以 spanPx / referenceMm 计算 px/mm，并把比例、参照物、屏幕签名与保存时间写入私有 SharedPreferences。切换屏幕、分辨率或折叠屏内外屏后，旧校准会失效并提示重新校准。",
    body,
))
story.append(Paragraph("图 2  校准页面（银行卡短边参照）", h2))
story.extend(image_flow(SCREENSHOTS / "03-calibration.png", 82, "校准页面：对齐实物、微调并保存"))
story.append(PageBreak())

# 5 A/B markers
story.append(Paragraph("5. 读数与 A/B 双标线测距", h1))
story.append(Paragraph(
    "直尺页底部显示当前单位、最小分度与 A/B 读数条。橙色 A 标线是起点，默认在刻度零点，可以拖到量程内任意位置；点「添加 B」会在 A 之后 30 mm（或量程末端）放置深色 B 终点标线；同一个按钮随后变为「删除 B」。",
    body,
))
story.append(Paragraph(
    "拖动 A 或 B 时，底部实时显示 A→B 距离，主读数为当前单位，非 mm 单位同时显示约合毫米值；未校准时标注「系统估算」，校准后显示「已校准」。A 始终不能越过 B；两条标线重合时，A/B 标签会向两侧错开，仍可分别抓取。翻转刻度方向时，A/B 随刻度镜像，读数保持不变。",
    body,
))
story.append(Paragraph(
    "除触摸拖动外，用户也可直接读取固定刻度；读屏用户可通过画布上的自定义无障碍操作，以 1 mm 步长让 A/B 靠近或远离对方。",
    body,
))
story.append(make_table_of_images([
    (SCREENSHOTS / "01-measure-cm.png", "图 3  A/B 标线在厘米单位下的读数"),
    (SCREENSHOTS / "02-units-mil.png", "图 4  切换到密尔后，同一对标的线显示 1181 mil"),
]))
story.append(PageBreak())

# 6 Units / flip
story.append(Paragraph("6. 单位、翻转与横竖屏", h1))
story.append(Paragraph(
    "底部胶囊可切换 cm / mm / in / ft / mil。英寸使用 1/16 英寸分度；英尺为十进制英尺（每 0.1 ft 标注）；密尔以 10 mil 为最小刻度、每 500 mil 标注。切换单位只改变显示，不改变标线的毫米位置。",
    body,
))
story.append(Paragraph(
    "右上角翻转按钮可把刻度零点换到另一端；A/B 保存为相对刻度的毫米偏移，因此会随刻度一起镜像。旋转手机时，系统自动在竖屏纵向与横屏横向之间切换，标线位置、当前单位与校准在旋转中保留。",
    body,
))
story.append(Paragraph("图 5  翻转刻度方向后的 A/B 标线（读数仍为 3.00 cm）", h2))
story.extend(image_flow(SCREENSHOTS / "04-flipped.png", 82, "翻转后零点位于底部，A/B 随刻度镜像，距离不变"))
story.append(PageBreak())

# 7 Privacy & About
story.append(Paragraph("7. 隐私、数据与开发者信息", h1))
story.append(Paragraph(
    "应用不声明 INTERNET 权限，也不申请存储、相机、位置、通讯录、麦克风等用户权限；不包含统计、崩溃上报或推送 SDK，也没有账号系统。校准值、单位偏好与隐私同意版本保存在本机应用私有目录的 SharedPreferences（zhunchi_prefs），并关闭系统备份；A/B 标线位置仅保留在内存中。",
    body,
))
story.append(Paragraph(
    "「关于」页提供版本、单位说明、校准与精度、A/B 使用步骤以及「隐私与开发者」区段，显示开发者 陈名洋、联系邮箱 myaiwa@outlook.com，并可进入完整隐私政策；用户也可在此清除校准数据。",
    body,
))
story.append(make_table_of_images([
    (SCREENSHOTS / "05-privacy-developer.png", "图 6  About 中的隐私与开发者信息"),
    (DOC_SHOTS / "first-run.png", "图 7  首启隐私同意页"),
]))
story.append(PageBreak())

# 8 Technical architecture
story.append(Paragraph("8. 技术架构与实现要点", h1))
for paragraph in [
    "应用为单 Activity 的 Jetpack Compose 原生界面，包名 com.zhunchi.ruler。主要模块：core（RulerEngine 刻度引擎、CalibrationMath 校准换算、MarkerMath 标线几何与读数）、data（DisplayInfo 屏幕信息、CalibrationStore 本地存储、CalibrationReference 参照物、PrivacyPolicy 隐私政策单一来源）、ui（直尺、校准、隐私同意/政策、关于与自绘组件）。",
    "刻度与标线均使用原始像素坐标：positionPx = zeroPx ± offsetMm × pxPerMm，不使用 dp 或系统密度推算物理长度；仅线宽、字号等装饰使用 dp/sp。Canvas 标签在测量后做防碰撞，放不下时略去文字但保留刻度线。",
    "A/B 标线绘制与命中测试共享同一套几何函数；拖动相对手指按下点计算，抓取标签不会让标线跳到手指下方。画布语义包含当前距离，并为读屏提供 1 mm 自定义调整动作。",
    "隐私同意版本与政策条款集中在 PrivacyPolicy 对象中，首启门禁、App 内政策页与官网公网政策页共用同一版本、身份与联系信息；官网隐私页由自动化测试与原生字段同步校验。",
    "发布构建启用 R8 压缩与资源裁剪；release 签名使用本地 keystore.properties 指向的正式发布密钥，缺少密钥时不再回退到 debug 签名。",
]:
    story.append(Paragraph(paragraph, body))

# 9 Version history
story.append(Paragraph("9. 版本记录", h1))
for line in [
    "• V1.0.0（2026-12-29）：实物校准、物理像素刻度、五种单位、横竖屏与零点翻转。",
    "• V1.1.0（2026-12-30）：新增可拖动 A 起点、添加/删除 B 终点、A→B 自动读数、无障碍微调与配套官网演示。",
    "• V1.1.1（2026-12-30）：文案整理，移除「无广告」标签与宣传。",
    "• V1.2.0（2026-12-30）：首启隐私同意、App 内与公网隐私政策、开发者信息、正式发布签名；网站隐私页与商店物料同步。",
    "• V1.2.1（2026-12-30）：开发者名称改为实名「陈名洋」，同步 App 内 About/隐私政策、官网隐私页与商店资料；隐私政策版本 2026-12-30.1；版本号 5。",
]:
    story.append(Paragraph(line, body))

# 10 FAQ & boundaries
story.append(Paragraph("10. 常见问题与精度边界", h1))
for line in [
    "问：为什么需要校准？ 答：系统上报的 DPI 常为厂商估算，校准后用实物建立本机 px/mm，刻度才可靠。",
    "问：需要联网或登录吗？ 答：不需要；应用无网络权限，也没有账号。",
    "问：如何清除数据？ 答：在「关于」中清除校准数据，或在系统设置中清除应用数据/卸载应用。",
    "问：A/B 标线会保存吗？ 答：不会；仅本次使用期间保留在内存中，冷启动后复位。校准与单位会保留。",
    "精度边界：本应用是屏幕直尺而非计量级量具，精度受参照物、对位、玻璃厚度与视差影响；正式精密测量前请先校准并用已知钢尺或卡片复核。",
]:
    story.append(Paragraph(line, body))

# 11 Contact
story.append(Paragraph("11. 联系方式", h1))
story.append(Paragraph("开发者：陈名洋（个人开发者）", body))
story.append(Paragraph("联系邮箱：myaiwa@outlook.com", body))
story.append(Paragraph("应用名称：准尺；包名：com.zhunchi.ruler；版本：V1.2.1", body))
story.append(Paragraph("公开隐私政策：https://m-y-chen.github.io/zhunchi/privacy.html", body))
story.append(Paragraph("官网：https://m-y-chen.github.io/zhunchi/", body))

doc.build(story, onFirstPage=header_footer, onLaterPages=header_footer)
print("manual ->", manual_pdf)
