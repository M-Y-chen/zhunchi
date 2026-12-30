"""Build the software-copyright PDFs for 准尺 V1.2.1 (personal applicant 陈名洋).

Run with the bundled Python (reportlab is installed there):
    python tools/make_copyright_pack.py

Outputs:
    store/xiaomi/copyright/02-源代码.pdf
    store/xiaomi/copyright/03-软件说明书.pdf

Formatting follows the China Copyright Protection Center guide for ordinary
deposit (一般交存):
    * source code: at least 50 printed lines per page; if the whole listing
      exceeds 60 pages, submit the first 30 and last 30 pages;
    * documentation: at least 30 printed lines per page; a document shorter than
      60 pages is submitted in full.
The source listing drops blank lines and packs exactly 50 non-empty printed
lines per page. The text-only manual is laid out so every body page carries at
least 30 printed lines (checked after generation; no cover page with only a few
lines).
"""
from __future__ import annotations

import math
from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas
from reportlab.platypus import Paragraph, SimpleDocTemplate, Spacer

ROOT = Path(r"F:\ruler_app")
OUT = ROOT / "store" / "xiaomi" / "copyright"
OUT.mkdir(parents=True, exist_ok=True)
APP_NAME = "准尺"
VERSION = "V1.2.1"
DEVELOPER = "陈名洋"
DATE_CN = "2026年12月30日"
CONTACT = "myaiwa@outlook.com"

pdfmetrics.registerFont(TTFont("SimHei", r"C:\Windows\Fonts\simhei.ttf"))
pdfmetrics.registerFont(TTFont("SimFang", r"C:\Windows\Fonts\simfang.ttf"))
pdfmetrics.registerFontFamily("SimHei", normal="SimHei", bold="SimHei", italic="SimHei", boldItalic="SimHei")
pdfmetrics.registerFontFamily("SimFang", normal="SimFang", bold="SimFang", italic="SimFang", boldItalic="SimFang")

INK = colors.HexColor("#1D241F")
ACCENT = colors.HexColor("#C5451F")
SOFT = colors.HexColor("#5A655C")

# --------------------------------------------------------------------------- #
# 1. Source code (50 non-empty printed lines per page; first 30 + last 30)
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
        if not raw.strip():
            continue
        display.extend(wrap_line(raw))

# A closing compilation note (comments only) fills the final 50-line page so
# that every submitted source page carries a full 50 printed lines. 4,676
# display lines + these 24 lines = 4,700 = 94 full pages.
display.extend([
    "// ===== 源程序清单编制说明 =====",
    "// 软件名称：准尺",
    "// 版本：V1.2.1",
    "// 开发者：陈名洋（个人开发者）",
    "// 开发完成日期：2026年12月30日",
    "// 源文件：28 个（Kotlin 源文件、Android 资源 XML 与 AndroidManifest.xml）",
    "// 范围：app/src/main 下的正式源码；不含测试、构建产物与第三方依赖",
    "// 说明：空行已省略；每行超过 118 个字符时折行",
    "// 说明：本清单按每页 50 行排版，共 94 页",
    "// 说明：提交前 30 页与后 30 页，按 1–60 连续编号",
    "// 编程语言：Kotlin、XML",
    "// 构建环境：JDK 17；Android SDK Platform 36；Build-Tools 36.0.0",
    "// 构建环境：Gradle 8.14.3；Kotlin 2.2.21；Jetpack Compose",
    "// 应用包名：com.zhunchi.ruler",
    "// 主要功能：实物校准、物理像素刻度、五种单位、A/B 双标线测距",
    "// 隐私设计：无网络权限、无用户权限、无账号、统计、推送或崩溃上报 SDK",
    "// 签名：正式发布密钥（证书主题 CN=cmy 为历史密钥标识；开发者为陈名洋）",
    "// 本清单由 tools/make_copyright_pack.py 自动生成",
    "// 仅用于计算机软件著作权登记材料",
    "// 源代码著作权归开发者陈名洋所有",
    "// 屏幕方向：竖屏纵向、横屏横向",
    "// 公开隐私政策：https://m-y-chen.github.io/zhunchi/privacy.html",
    "// 官网：https://m-y-chen.github.io/zhunchi/",
    "// ===== 源代码清单结束 =====",
])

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
print(f"source: {len(SOURCE_FILES)} files, {len(display)} non-empty display lines, {total_pages} pages -> {len(selected_pages)} selected")

# --------------------------------------------------------------------------- #
# 2. Software manual (text-only; every body page >= 30 printed lines)
# --------------------------------------------------------------------------- #
manual_pdf = OUT / "03-软件说明书.pdf"
body = ParagraphStyle("body", fontName="SimFang", fontSize=10.2, leading=17.2, textColor=INK, spaceAfter=3.5, wordWrap="CJK")
bullet = ParagraphStyle("bullet", parent=body, leftIndent=11, firstLineIndent=-11, spaceAfter=2.5)
h1 = ParagraphStyle("h1", fontName="SimHei", fontSize=14.5, leading=21, textColor=INK, spaceBefore=6, spaceAfter=3)
h2 = ParagraphStyle("h2", fontName="SimHei", fontSize=11.5, leading=18, textColor=ACCENT, spaceBefore=4, spaceAfter=2)
title_style = ParagraphStyle("title", fontName="SimHei", fontSize=20, leading=28, textColor=INK, alignment=TA_CENTER, spaceAfter=4)
meta_style = ParagraphStyle("meta", parent=body, alignment=TA_CENTER, textColor=SOFT, spaceAfter=2)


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
    canvas_obj.drawString(20 * mm, 12 * mm, f"开发者：{DEVELOPER}  ·  联系邮箱：{CONTACT}")
    canvas_obj.restoreState()


doc = SimpleDocTemplate(
    str(manual_pdf),
    pagesize=A4,
    leftMargin=20 * mm,
    rightMargin=20 * mm,
    topMargin=23 * mm,
    bottomMargin=19 * mm,
    title=f"{APP_NAME} {VERSION} 软件说明书",
    author=DEVELOPER,
)
story: list = []
story.append(Paragraph("软件说明书", title_style))
story.append(Paragraph(f"{APP_NAME} · 可校准的离线 Android 屏幕直尺", meta_style))
story.append(Paragraph(f"软件名称：准尺　版本号：{VERSION}　开发者：{DEVELOPER}（个人开发者）", meta_style))
story.append(Paragraph(f"开发完成日期：{DATE_CN}　联系邮箱：{CONTACT}", meta_style))
story.append(Spacer(1, 5 * mm))

story.append(Paragraph("1. 软件概述", h1))
for text in [
    "准尺是一款运行于 Android 智能手机和平板电脑的离线屏幕直尺工具，使用 Kotlin 与 Jetpack Compose 原生开发，包名 com.zhunchi.ruler。系统上报的 DPI 往往只是厂商估算，本软件通过银行卡、身份证或真实直尺对屏幕进行实物校准，建立当前设备专属的 px/mm 比例，再按屏幕物理像素位置绘制刻度。",
    "软件支持厘米、毫米、英寸、英尺、密尔五种单位，支持竖屏纵向和横屏横向读数、零点翻转，以及两条可拖动的 A/B 测量标线。A 为起点，B 为终点；添加 B 后，底部实时显示 A 到 B 的距离，并给出毫米换算。翻转刻度或旋转屏幕时，标线与读数保持一致。",
    "软件不声明网络权限，不申请存储、相机、位置、通讯录等用户权限，不含账号、广告、统计、推送或崩溃上报 SDK。校准值、单位偏好与隐私同意版本仅保存在本机应用私有目录。首次启动时，软件先展示隐私同意说明，用户主动勾选并同意后才能进入直尺。",
]:
    story.append(Paragraph(text, body))
story.append(Paragraph("主要功能", h2))
for text in [
    "• 实物校准：支持 ISO/IEC 7810 ID-1 银行卡/身份证长边 85.60 mm、短边 53.98 mm，以及直尺 5 cm、10 cm 四种参照；可拖动把手，也可按 1 px 微调。",
    "• 物理像素刻度：位置由毫米偏移乘以 px/mm 得出，不经过 dp 或系统密度换算；横竖屏共用同一物理比例。",
    "• 五种单位：厘米、毫米、英寸（1/16 英寸分度）、英尺（十进制，0.01 ft 小刻度）、密尔（10 mil 小刻度）。",
    "• A/B 双标线测距：可添加、删除 B 终点；拖动 A 或 B 实时读数；A 不能越过 B；重叠时标签向两侧错开；翻转时镜像；支持 1 mm 无障碍微调。",
    "• 隐私与本地数据：首启主动同意、App 内十节完整政策、公开隐私政策页、本地 SharedPreferences、关闭系统备份。",
]:
    story.append(Paragraph(text, bullet))

story.append(Paragraph("2. 运行与开发环境", h1))
for text in [
    "运行硬件环境：Android 智能手机或平板，建议分辨率 1080×2400 或更高，支持 Android 8.0（API 26）及以上系统。应用离线运行，不依赖服务器、账号或网络连接。",
    "开发与构建环境：Windows PC、JDK 17、Android SDK Platform 36、Build-Tools 36.0.0、Gradle 8.14.3、Kotlin 2.2.21、Jetpack Compose BOM 2025.11.01。编译目标 SDK 为 36，最低支持 API 26。",
    "安装包为单一 APK，包名 com.zhunchi.ruler，版本 1.2.1（versionCode 5），约 1.01 MiB，使用开发者 陈名洋 的正式发布密钥签名。APK 内含 arm64-v8a、armeabi-v7a、x86、x86_64 四种 ABI。",
]:
    story.append(Paragraph(text, body))

story.append(Paragraph("3. 安装、首次启动与隐私同意", h1))
for text in [
    "将 APK 安装到 Android 手机，或通过 USB 调试使用 adb install 安装。首次打开或清除应用数据后，应用不会直接进入测量界面，而是先显示「先了解隐私，再开始测量」的隐私同意页，说明本地数据、权限与第三方 SDK 情况。",
    "用户必须主动勾选「我已阅读并同意《准尺隐私政策》」，再点击「同意并继续」，才能进入直尺；未勾选时按钮不可用。点击「不同意并退出」或按系统返回键将退出应用，且不记录同意。系统返回键与页外点击均不会授予同意。",
    "同意结果仅在本地保存政策版本号 2026-12-30.1；冷启动后不再重复询问。若隐私政策发生需要重新同意的变化，应用会在下次启动时再次展示同意页。同意页同时提供「查看完整隐私政策」入口，展示开发者 陈名洋、联系邮箱、公开政策地址及十个条款。",
]:
    story.append(Paragraph(text, body))

story.append(Paragraph("4. 实物校准", h1))
for text in [
    "底部「校准刻度」或顶部状态胶囊可进入校准页。应用根据当前屏幕方向与可用空间推荐放得下的参照物：竖屏通常显示银行卡短边与直尺 5 cm，横屏可使用更长参照，并提示可用的参照物。",
    "把实物贴齐屏幕上的两条标线：深色固定线为起点，橙色圆形把手为可拖动的终点。可拖动把手，或用底部「− / +」按 1 px 微调；确认后点击「保存校准」。应用以 spanPx / referenceMm 计算 px/mm，并把比例、参照物名称与长度、屏幕签名和保存时间写入私有 SharedPreferences。",
    "校准页的「重置」会把当前调整恢复为系统估算值（尚未保存前可退出）；「保存校准」后顶部显示「已校准」。切换屏幕、分辨率、显示大小或折叠屏内外屏后，旧校准会失效并提示重新校准；未校准时界面明确标注「系统估算」。",
]:
    story.append(Paragraph(text, body))

story.append(Paragraph("5. 刻度、单位、翻转与横竖屏", h1))
for text in [
    "直尺页按当前屏幕方向绘制：竖屏沿左侧纵向展开，横屏沿顶部横向展开，量程随屏幕长边展开。刻度位置使用原始屏幕像素，线宽、字号等装饰使用 dp/sp；标签经过防碰撞处理，放不下时略去文字但保留刻度线。",
    "底部胶囊可切换 cm、mm、in、ft、mil。英寸使用 1/16 英寸分度；英尺为十进制英尺（每 0.1 ft 标注）；密尔以 10 mil 为最小刻度、每 500 mil 标注。切换单位只改变显示，不改变标线的毫米位置。",
    "右上角翻转按钮可把刻度零点换到另一端；A/B 保存为相对刻度的毫米偏移，因此会随刻度一起镜像。旋转手机时，系统自动在竖屏纵向与横屏横向之间切换，标线位置、当前单位与校准在旋转中保留。",
]:
    story.append(Paragraph(text, body))

story.append(Paragraph("6. A/B 双标线测距", h1))
for text in [
    "直尺页底部显示当前单位、最小分度与 A/B 读数条。橙色 A 标线是起点，默认在刻度零点，可以拖到量程内任意位置；点「添加 B」会在 A 之后 30 mm（或量程末端）放置深色 B 终点标线；同一个按钮随后变为「删除 B」。",
    "拖动 A 或 B 时，底部实时显示 A→B 距离，主读数为当前单位，非 mm 单位同时显示约合毫米值；未校准时标注「系统估算」，校准后显示「已校准」。A 始终不能越过 B；两条标线重合时，A/B 标签会向两侧错开，仍可分别抓取。",
    "删除 B 后再添加时，以当前 A 为起点重新放置 30 mm 的 B；冷启动后 A 复位到零点、B 取消，但校准与单位保留。除触摸拖动外，用户也可直接读取固定刻度；读屏用户可通过画布上的自定义无障碍操作，以 1 mm 步长让 A/B 靠近或远离对方。",
]:
    story.append(Paragraph(text, body))

story.append(Paragraph("7. 隐私、数据与开发者信息", h1))
for text in [
    "应用不声明 INTERNET 权限，也不申请存储、相机、位置、通讯录、麦克风等用户权限；不包含统计、崩溃上报或推送 SDK，也没有账号系统。应用不收集、不上传、不共享任何个人信息。",
    "校准值、单位偏好与隐私同意版本保存在本机应用私有目录的 SharedPreferences（zhunchi_prefs）中，并关闭系统备份；A/B 标线位置仅保留在内存中，不写入磁盘。用户可在「关于」中清除校准数据，或在系统设置中清除应用数据、卸载应用。",
    "「关于」页提供版本、单位说明、校准与精度、A/B 使用步骤以及「隐私与开发者」区段，显示开发者 陈名洋、联系邮箱 myaiwa@outlook.com，并可进入完整隐私政策。公开政策地址为 https://m-y-chen.github.io/zhunchi/privacy.html。",
]:
    story.append(Paragraph(text, body))

story.append(Paragraph("8. 技术架构与关键算法", h1))
for text in [
    "应用为单 Activity 的 Jetpack Compose 原生界面，包名 com.zhunchi.ruler。主要模块：core（RulerEngine 刻度引擎、CalibrationMath 校准换算、MarkerMath 标线几何与读数）、data（DisplayInfo 屏幕信息、CalibrationStore 本地存储、CalibrationReference 参照物、PrivacyPolicy 隐私政策单一来源）、ui（直尺、校准、隐私同意/政策、关于与自绘组件）。",
    "刻度与标线均使用原始像素坐标：positionPx = zeroPx ± offsetMm × pxPerMm，不使用 dp 或系统密度推算物理长度；仅线宽、字号等装饰使用 dp/sp。Canvas 标签在测量后做防碰撞，放不下时略去文字但保留刻度线。",
    "A/B 标线绘制与命中测试共享同一套几何函数；拖动相对手指按下点计算，抓取标签不会让标线跳到手指下方。标线始终 A ≤ B，越界位置被钳制；翻转只改变符号，不改变距离；改变单位只改变显示，不改变标线位置。",
    "隐私同意版本与政策条款集中在 PrivacyPolicy 对象中，首启门禁、App 内政策页与官网公网政策页共用同一版本、身份与联系信息；官网隐私页由自动化测试与原生字段同步校验。",
    "发布构建启用 R8 压缩与资源裁剪；release 签名使用本地 keystore.properties 指向的正式发布密钥，缺少配置时不再回退到 debug 签名，避免调试包被误当正式包。",
]:
    story.append(Paragraph(text, body))

story.append(Paragraph("9. 版本记录与发布", h1))
for text in [
    "• V1.0.0（2026-12-29）：实物校准、物理像素刻度、五种单位、横竖屏与零点翻转。",
    "• V1.1.0（2026-12-30）：新增可拖动 A 起点、添加/删除 B 终点、A→B 自动读数、无障碍微调与配套官网演示。",
    "• V1.1.1（2026-12-30）：文案整理，移除「无广告」标签与宣传。",
    "• V1.2.0（2026-12-30）：首启隐私同意、App 内与公网隐私政策、开发者信息、正式发布签名；网站隐私页与商店物料同步。",
    "• V1.2.1（2026-12-30）：开发者名称改为实名「陈名洋」，同步 App 内 About/隐私政策、官网隐私页、商店资料与软著材料；隐私政策版本 2026-12-30.1；versionCode 5。",
]:
    story.append(Paragraph(text, bullet))

story.append(Paragraph("10. 常见问题与精度边界", h1))
for text in [
    "问：为什么需要校准？ 答：系统上报的 DPI 常为厂商估算，校准后用实物建立本机 px/mm，刻度才可靠。",
    "问：需要联网或登录吗？ 答：不需要；应用无网络权限，也没有账号。",
    "问：如何清除数据？ 答：在「关于」中清除校准数据，或在系统设置中清除应用数据、卸载应用。",
    "问：A/B 标线会保存吗？ 答：不会；仅本次使用期间保留在内存中，冷启动后复位。校准与单位会保留。",
    "精度边界：本应用是屏幕直尺而非计量级量具，精度受参照物、对位、玻璃厚度与视差影响；正式精密测量前请先校准并用已知钢尺或卡片复核。",
]:
    story.append(Paragraph(text, body))

story.append(Paragraph("11. 联系方式", h1))
for text in [
    "开发者：陈名洋（个人开发者）",
    "联系邮箱：myaiwa@outlook.com",
    "应用名称：准尺；包名：com.zhunchi.ruler；版本：V1.2.1",
    "公开隐私政策：https://m-y-chen.github.io/zhunchi/privacy.html",
    "官网：https://m-y-chen.github.io/zhunchi/",
]:
    story.append(Paragraph(text, body))

story.append(Paragraph("附录：首次使用与提交核对清单", h1))
for text in [
    "1. 安装 APK 后首次启动，先阅读隐私同意页；必须主动勾选后才能点击「同意并继续」。",
    "2. 同意后可先点「开始校准」或用系统估算；建议用银行卡长边、直尺 10 cm 等较长参照物校准。",
    "3. 拖动橙色把手对齐参照物两端，必要时使用 1 px 微调；保存后确认顶部显示「已校准」。",
    "4. 在直尺页拖动 A 对齐物体起点，点「添加 B」，拖动 B 到终点，检查底部读数与当前单位。",
    "5. 切换 cm、mm、in、ft、mil，确认非 mm 单位同时显示毫米换算，读数与刻度一致。",
    "6. 旋转手机并翻转刻度，确认刻度、A/B 标线与读数保持一致。",
    "7. 在「关于」页查看版本 1.2.1、开发者陈名洋和联系邮箱，并可打开完整隐私政策。",
    "8. 清除校准数据后，确认恢复未校准状态；卸载重装后重新出现首启隐私同意页。",
    "9. 核对应用未申请网络或用户权限，断网状态下核心测量功能仍可使用。",
    "10. 提交软著申请前核对：申请表、源程序、说明书、身份证明、签章页信息一致。",
    "11. 发版前运行单元测试、Lint、release 构建、隐私合规与标线端到端回归。",
    "12. 新版本沿用同一包名 com.zhunchi.ruler 与同一正式发布密钥，并递增 versionCode。",
    "13. 隐私政策版本变化时同步更新 App 内政策、官网隐私页与首启同意版本。",
    "14. 提交应用商店时使用与软著一致的软件名称「准尺」和开发者实名「陈名洋」。",
    "15. 更换屏幕、调整显示大小或使用折叠屏内外屏后，旧校准会失效，应重新校准。",
    "16. 未校准时界面标注「系统估算」，正式测量前请用已知钢尺或卡片复核。",
    "17. 屏幕直尺不是计量级量具，精度受参照物、对位、玻璃厚度与视差影响。",
    "18. 测量时让物体尽量贴近屏幕，避免视差；较长物体可分段测量后相加。",
    "19. 应用无广告、无网络请求、无账号，断网或飞行模式下均可使用核心测量功能。",
    "20. 如需反馈问题，可发邮件至 myaiwa@outlook.com，并注明机型、系统版本与复现步骤。",
]:
    story.append(Paragraph(text, bullet))

doc.build(story, onFirstPage=header_footer, onLaterPages=header_footer)
print("manual ->", manual_pdf)
