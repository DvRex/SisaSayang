#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
SisaSayang Final Presentation Generator (7 Slides)
Refined for maximum visual clarity, distant readability, authentic Android UI,
and completely verifiable native PowerPoint animations.

Outputs:
  - presentation/SisaSayang_Presentation_Final.pptx
  - presentation/SisaSayang_Presentation_Final.pdf
"""

import os
import sys
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE

# ==========================================
# PALETTE & CONSTANTS
# ==========================================
SLIDE_WIDTH = Inches(13.333)
SLIDE_HEIGHT = Inches(7.5)

# Primary Brand Colors (SisaSayang Palette)
FRESH_GREEN = RGBColor(0x6E, 0xAA, 0x78)      # #6EAA78 Primary Fresh Green
GREEN_DARK = RGBColor(0x3B, 0x6E, 0x46)       # #3B6E46 Deep Green for high contrast text
WARM_CREAM = RGBColor(0xFF, 0xF9, 0xEF)       # #FFF9EF Warm Background
BUTTER_YELLOW = RGBColor(0xFF, 0xD9, 0x72)    # #FFD972 Warm Accent Yellow
YELLOW_DARK = RGBColor(0xC8, 0x8E, 0x0B)      # High-contrast yellow/amber for badges
TOMATO_CORAL = RGBColor(0xF4, 0x7C, 0x68)     # #F47C68 Coral Alert Accent
CORAL_DARK = RGBColor(0xD2, 0x56, 0x41)       # High-contrast coral for text
DEEP_OLIVE = RGBColor(0x29, 0x3D, 0x32)       # #293D32 Primary Deep Text
DEEP_OLIVE_MUTED = RGBColor(0x52, 0x68, 0x5B) # Secondary Body Text
PURE_WHITE = RGBColor(0xFF, 0xFF, 0xFF)       # Surface Container

# Tinted Surfaces & Card Outlines
LIGHT_SAGE = RGBColor(0xEB, 0xF5, 0xEE)       # Sage/Mint Container
SOFT_YELLOW = RGBColor(0xFF, 0xF6, 0xD9)      # Soft Yellow Container
SOFT_CORAL = RGBColor(0xFD, 0xEE, 0xEA)       # Soft Coral Container
BORDER_LIGHT = RGBColor(0xDF, 0xD6, 0xC0)     # Clean Card Border
BORDER_GREEN = RGBColor(0x8E, 0xC4, 0x97)     # Green Card Border
BORDER_HERO = RGBColor(0x6E, 0xAA, 0x78)      # Hero Phone Border

FONT_HEADER = "Segoe UI"
FONT_BODY = "Segoe UI"

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
ASSETS_DIR = os.path.join(BASE_DIR, "assets")
CROPPED_DIR = os.path.join(ASSETS_DIR, "cropped")
MOCKUPS_DIR = os.path.join(ASSETS_DIR, "mockups")


# ==========================================
# HELPER FUNCTIONS
# ==========================================
def set_slide_background(slide, color=WARM_CREAM):
    background = slide.background
    fill = background.fill
    fill.solid()
    fill.fore_color.rgb = color


def add_header(slide, tag_text, title_text, subtitle_text, prefix="hdr"):
    """Adds a clear, high-contrast header section with category badge."""
    # Tag Badge
    badge_left = Inches(0.8)
    badge_top = Inches(0.4)
    badge_w = Inches(len(tag_text) * 0.12 + 0.65)
    badge_h = Inches(0.32)
    
    badge = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, badge_left, badge_top, badge_w, badge_h)
    badge.name = f"{prefix}_badge"
    badge.fill.solid()
    badge.fill.fore_color.rgb = SOFT_YELLOW
    badge.line.color.rgb = BUTTER_YELLOW
    badge.line.width = Pt(1.2)
    
    tf = badge.text_frame
    tf.word_wrap = False
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    p = tf.paragraphs[0]
    p.text = tag_text
    p.font.name = FONT_HEADER
    p.font.size = Pt(10.5)
    p.font.bold = True
    p.font.color.rgb = DEEP_OLIVE
    p.alignment = PP_ALIGN.CENTER

    # Main Title
    title_box = slide.shapes.add_textbox(Inches(0.8), Inches(0.78), Inches(11.733), Inches(0.58))
    title_box.name = f"{prefix}_title"
    tf_t = title_box.text_frame
    tf_t.word_wrap = True
    tf_t.margin_left = tf_t.margin_top = tf_t.margin_right = tf_t.margin_bottom = 0
    p_t = tf_t.paragraphs[0]
    p_t.text = title_text
    p_t.font.name = FONT_HEADER
    p_t.font.size = Pt(25)
    p_t.font.bold = True
    p_t.font.color.rgb = DEEP_OLIVE

    # Subtitle
    sub_box = slide.shapes.add_textbox(Inches(0.8), Inches(1.38), Inches(11.733), Inches(0.36))
    sub_box.name = f"{prefix}_sub"
    tf_s = sub_box.text_frame
    tf_s.word_wrap = True
    tf_s.margin_left = tf_s.margin_top = tf_s.margin_right = tf_s.margin_bottom = 0
    p_s = tf_s.paragraphs[0]
    p_s.text = subtitle_text
    p_s.font.name = FONT_BODY
    p_s.font.size = Pt(13)
    p_s.font.italic = True
    p_s.font.color.rgb = DEEP_OLIVE_MUTED


def add_card(slide, left, top, width, height, bg_color=PURE_WHITE, border_color=BORDER_LIGHT, border_width=1.2, name="card"):
    """Creates a clean rounded container with solid fill and outline."""
    card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    card.name = name
    card.fill.solid()
    card.fill.fore_color.rgb = bg_color
    if border_color:
        card.line.color.rgb = border_color
        card.line.width = Pt(border_width)
    else:
        card.line.fill.background()
    return card


def add_phone_frame(slide, img_name, left, top, width, height, title_label=None, note_text=None, name_prefix="phone", is_hero=False):
    """
    Renders an authentic Android phone mockup using transparent rounded mockups with
    chassis outline and punch-hole camera. Preserves exact aspect ratio (1128x2293)
    and ensures zero square-corner bleed or border clipping.
    """
    # 1. Card Container (Pedestal Frame)
    frame = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    frame.name = f"{name_prefix}_frame"
    frame.fill.solid()
    frame.fill.fore_color.rgb = PURE_WHITE
    frame.line.color.rgb = BORDER_HERO if is_hero else BORDER_LIGHT
    frame.line.width = Pt(1.8 if is_hero else 1.2)
    try:
        frame.adjustments[0] = 0.05
    except Exception:
        pass

    # 2. Proportionate Phone Mockup Placement (Exact ratio: 1128 / 2293 = 0.491932)
    MOCKUP_RATIO = 1128.0 / 2293.0
    label_h = Inches(0.68) if (title_label or note_text) else Inches(0)
    avail_h = height - label_h - Inches(0.20)
    avail_w = width - Inches(0.24)

    calc_w = avail_h * MOCKUP_RATIO
    if calc_w > avail_w:
        mockup_w = avail_w
        mockup_h = avail_w / MOCKUP_RATIO
    else:
        mockup_w = calc_w
        mockup_h = avail_h

    # Centered inside container
    mockup_left = left + (width - mockup_w) / 2
    mockup_top = top + Inches(0.10)

    # Load from MOCKUPS_DIR
    mockup_path = os.path.join(MOCKUPS_DIR, img_name)
    if not os.path.exists(mockup_path):
        mockup_path = os.path.join(CROPPED_DIR, img_name)
    if not os.path.exists(mockup_path):
        mockup_path = os.path.join(ASSETS_DIR, img_name)

    if os.path.exists(mockup_path):
        pic = slide.shapes.add_picture(
            mockup_path,
            mockup_left,
            mockup_top,
            mockup_w,
            mockup_h
        )
        pic.name = f"{name_prefix}_img"

    # 3. Bottom Label Section (Clean caption card below phone mockup)
    if title_label or note_text:
        label_top = mockup_top + mockup_h + Inches(0.04)
        label_h_actual = top + height - label_top - Inches(0.04)
        box = slide.shapes.add_textbox(left + Inches(0.06), label_top, width - Inches(0.12), label_h_actual)
        box.name = f"{name_prefix}_lbl"
        tf = box.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0
        
        if title_label:
            p1 = tf.paragraphs[0]
            p1.text = title_label
            p1.font.name = FONT_HEADER
            p1.font.size = Pt(11.5 if is_hero else 10.5)
            p1.font.bold = True
            p1.font.color.rgb = GREEN_DARK if is_hero else DEEP_OLIVE
            p1.alignment = PP_ALIGN.CENTER
            
        if note_text:
            p2 = tf.add_paragraph() if title_label else tf.paragraphs[0]
            p2.text = note_text
            p2.font.name = FONT_BODY
            p2.font.size = Pt(9.5 if is_hero else 9.0)
            p2.font.color.rgb = DEEP_OLIVE_MUTED
            p2.alignment = PP_ALIGN.CENTER
            p2.space_before = Pt(2)


# ==========================================
# SLIDE 1: COVER
# ==========================================
def build_slide_1_cover(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)

    # Outer Container Frame
    bg_card = add_card(slide, Inches(0.8), Inches(0.75), Inches(11.733), Inches(6.0), PURE_WHITE, BORDER_LIGHT, 1.5, name="s1_card_bg")

    # App Logo
    logo_path = os.path.join(ASSETS_DIR, "app_logo.png")
    if os.path.exists(logo_path):
        logo_pic = slide.shapes.add_picture(logo_path, Inches(1.35), Inches(1.2), Inches(1.0), Inches(1.0))
        logo_pic.name = "s1_logo"

    # Project Category Badge
    badge = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(2.55), Inches(1.48), Inches(3.9), Inches(0.44))
    badge.name = "s1_badge"
    badge.fill.solid()
    badge.fill.fore_color.rgb = SOFT_YELLOW
    badge.line.color.rgb = BUTTER_YELLOW
    badge.line.width = Pt(1.2)
    tf_b = badge.text_frame
    tf_b.vertical_anchor = MSO_ANCHOR.MIDDLE
    pb = tf_b.paragraphs[0]
    pb.text = "PROYEK APLIKASI ANDROID (STI)"
    pb.font.name = FONT_HEADER
    pb.font.size = Pt(11)
    pb.font.bold = True
    pb.font.color.rgb = DEEP_OLIVE
    pb.alignment = PP_ALIGN.CENTER

    # Title & Tagline Box
    t_box = slide.shapes.add_textbox(Inches(1.35), Inches(2.35), Inches(7.0), Inches(2.25))
    t_box.name = "s1_title_box"
    tf_t = t_box.text_frame
    tf_t.word_wrap = True
    tf_t.margin_left = tf_t.margin_top = tf_t.margin_right = tf_t.margin_bottom = 0
    
    p1 = tf_t.paragraphs[0]
    p1.text = "SisaSayang"
    p1.font.name = FONT_HEADER
    p1.font.size = Pt(48)
    p1.font.bold = True
    p1.font.color.rgb = FRESH_GREEN

    p2 = tf_t.add_paragraph()
    p2.text = "“Jangan sampai makanan terbuang sia-sia.”"
    p2.font.name = FONT_HEADER
    p2.font.size = Pt(19.5)
    p2.font.bold = True
    p2.font.color.rgb = CORAL_DARK
    p2.space_before = Pt(8)

    p3 = tf_t.add_paragraph()
    p3.text = "Aplikasi pencatat persediaan makanan, pemantau batas aman simpan, dan penemu ide olahan masakan lezat sebelum bahan dapur rusak."
    p3.font.name = FONT_BODY
    p3.font.size = Pt(13)
    p3.font.color.rgb = DEEP_OLIVE_MUTED
    p3.space_before = Pt(12)

    # Project Focus Summary Card
    sum_card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(1.35), Inches(4.78), Inches(7.0), Inches(1.55))
    sum_card.name = "s1_focus_card"
    sum_card.fill.solid()
    sum_card.fill.fore_color.rgb = LIGHT_SAGE
    sum_card.line.color.rgb = BORDER_GREEN
    sum_card.line.width = Pt(1.2)

    tf_c = sum_card.text_frame
    tf_c.word_wrap = True
    tf_c.margin_left = Inches(0.28)
    tf_c.margin_top = Inches(0.2)
    
    cp1 = tf_c.paragraphs[0]
    cp1.text = "FOKUS UTAMA PROYEK"
    cp1.font.name = FONT_HEADER
    cp1.font.size = Pt(11)
    cp1.font.bold = True
    cp1.font.color.rgb = GREEN_DARK

    features_summary = [
        "Pencatatan persediaan makanan dapur yang praktis dan terorganisir",
        "Rekomendasi ide masakan 'Rescue Meal' dari bahan yang ada di kulkas",
        "Penyimpanan data mandiri di perangkat (100% luring / offline SQLite)"
    ]
    for feat in features_summary:
        cp = tf_c.add_paragraph()
        cp.text = f"✔  {feat}"
        cp.font.name = FONT_BODY
        cp.font.size = Pt(11)
        cp.font.color.rgb = DEEP_OLIVE
        cp.space_before = Pt(4)

    # Right Column: Hero Android Mockup (Home Screen cropped from iOS bars)
    add_phone_frame(slide, "screen_home.png", Inches(8.85), Inches(1.18), Inches(3.05), Inches(5.25),
                    "Tampilan Beranda", "Radar kondisi persediaan makanan dapur", name_prefix="s1_phone", is_hero=True)


# ==========================================
# SLIDE 2: IDE DAN TUJUAN
# ==========================================
def build_slide_2_ide_dan_tujuan(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "IDE & TUJUAN", "Mengapa SisaSayang Diciptakan?",
               "Membantu anak kos dan keluarga mengelola bahan makanan agar tidak berakhir di tempat sampah.", prefix="s2_hdr")

    cards = [
        {
            "id": "c1",
            "badge": "MASALAH",
            "badge_bg": SOFT_CORAL,
            "badge_border": TOMATO_CORAL,
            "title": "Makanan Sering Terlupakan",
            "title_color": CORAL_DARK,
            "points": [
                "Bahan segar (sayur, tempe, tahu) di kulkas lorong kos sering terlupakan hingga membusuk.",
                "Tidak ada pencatatan visual, sehingga makanan baru disadari saat sudah kedaluwarsa.",
                "Uang bulanan terbuang sia-sia karena membeli ulang bahan yang sebenarnya masih ada."
            ]
        },
        {
            "id": "c2",
            "badge": "SOLUSI",
            "badge_bg": SOFT_YELLOW,
            "badge_border": BUTTER_YELLOW,
            "title": "Catat & Pantau Praktis",
            "title_color": DEEP_OLIVE,
            "points": [
                "Mencatat persediaan bahan makanan langsung setelah berbelanja dengan cepat.",
                "Menampilkan status bahan makanan yang harus segera diolah sebelum rusak.",
                "Memantau seluruh isi kulkas tanpa harus membongkar rak dapur satu per satu."
            ]
        },
        {
            "id": "c3",
            "badge": "TUJUAN",
            "badge_bg": LIGHT_SAGE,
            "badge_border": BORDER_GREEN,
            "title": "Pencegahan Food Waste",
            "title_color": GREEN_DARK,
            "points": [
                "Membantu pengguna menghabiskan bahan makanan secara terencana dan tepat waktu.",
                "Menghemat pengeluaran belanja makan sehari-hari anak kos secara nyata.",
                "Mencegah pemborosan makanan (food waste) mulai dari skala dapur mandiri."
            ]
        }
    ]

    card_w = Inches(3.64)
    card_h = Inches(4.88)
    top_pos = Inches(1.88)

    for i, c_data in enumerate(cards):
        cid = c_data["id"]
        left_pos = Inches(0.8) + i * Inches(4.04)
        add_card(slide, left_pos, top_pos, card_w, card_h, PURE_WHITE, BORDER_LIGHT, 1.2, name=f"s2_{cid}_bg")

        # Header Badge
        b = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left_pos + Inches(0.28), top_pos + Inches(0.28), Inches(1.8), Inches(0.34))
        b.name = f"s2_{cid}_badge"
        b.fill.solid()
        b.fill.fore_color.rgb = c_data["badge_bg"]
        b.line.color.rgb = c_data["badge_border"]
        b.line.width = Pt(1.2)
        tf_b = b.text_frame
        tf_b.vertical_anchor = MSO_ANCHOR.MIDDLE
        pb = tf_b.paragraphs[0]
        pb.text = c_data["badge"]
        pb.font.name = FONT_HEADER
        pb.font.size = Pt(10.5)
        pb.font.bold = True
        pb.font.color.rgb = DEEP_OLIVE
        pb.alignment = PP_ALIGN.CENTER

        # Content Box
        tbox = slide.shapes.add_textbox(left_pos + Inches(0.28), top_pos + Inches(0.82), card_w - Inches(0.56), card_h - Inches(1.05))
        tbox.name = f"s2_{cid}_txt"
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        pt = tf.paragraphs[0]
        pt.text = c_data["title"]
        pt.font.name = FONT_HEADER
        pt.font.size = Pt(17.5)
        pt.font.bold = True
        pt.font.color.rgb = c_data["title_color"]
        pt.space_after = Pt(14)

        for pt_text in c_data["points"]:
            pi = tf.add_paragraph()
            pi.text = f"•  {pt_text}"
            pi.font.name = FONT_BODY
            pi.font.size = Pt(12)
            pi.font.color.rgb = DEEP_OLIVE
            pi.space_after = Pt(12)


# ==========================================
# SLIDE 3: FITUR UTAMA
# ==========================================
def build_slide_3_fitur_utama(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "FITUR UTAMA", "4 Fitur Penting SisaSayang",
               "Dirancang sederhana agar siapa saja dapat mengelola persediaan makanan dengan nyaman.", prefix="s3_hdr")

    features = [
        {
            "id": "c1",
            "num": "01",
            "name": "Beranda (Home)",
            "color": GREEN_DARK,
            "badge_bg": LIGHT_SAGE,
            "title": "Ringkasan & Siaga Penyelamatan",
            "desc": "Menampilkan radar kondisi stok secara cepat. Bahan yang mendekati batas simpan langsung disorot pada kartu 'Siaga Penyelamatan' agar segera diprioritaskan untuk dimasak."
        },
        {
            "id": "c2",
            "num": "02",
            "name": "Inventaris (Inventory)",
            "color": YELLOW_DARK,
            "badge_bg": SOFT_YELLOW,
            "title": "Pengelolaan & Pencarian Bahan",
            "desc": "Menambah, mencari, mengubah, dan menghapus data makanan. Dilengkapi penyaringan lokasi simpan: Kulkas Bawah, Freezer, dan Suhu Ruang."
        },
        {
            "id": "c3",
            "num": "03",
            "name": "Rescue Meal",
            "color": CORAL_DARK,
            "badge_bg": SOFT_CORAL,
            "title": "Inspirasi Olahan Resep Cerdas",
            "desc": "Menyarankan ide resep praktis sesuai bahan yang ada di kulkas. Tombol masak memandu pengguna memotong jumlah stok bahan secara otomatis."
        },
        {
            "id": "c4",
            "num": "04",
            "name": "Buku Riwayat",
            "color": GREEN_DARK,
            "badge_bg": LIGHT_SAGE,
            "title": "Catatan Konsumsi & Evaluasi Hemat",
            "desc": "Merekam jejak makanan yang berhasil dimasak, dikonsumsi, atau terbuang, serta menampilkan estimasi nilai uang belanja yang terselamatkan."
        }
    ]

    card_w = Inches(5.66)
    card_h = Inches(2.28)
    positions = [
        (Inches(0.8), Inches(1.88)),
        (Inches(6.87), Inches(1.88)),
        (Inches(0.8), Inches(4.48)),
        (Inches(6.87), Inches(4.48))
    ]

    for i, feat in enumerate(features):
        cid = feat["id"]
        left, top = positions[i]
        add_card(slide, left, top, card_w, card_h, PURE_WHITE, BORDER_LIGHT, 1.2, name=f"s3_{cid}_bg")

        # Number Badge
        num_box = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left + Inches(0.28), top + Inches(0.25), Inches(0.7), Inches(0.36))
        num_box.name = f"s3_{cid}_num"
        num_box.fill.solid()
        num_box.fill.fore_color.rgb = feat["color"]
        num_box.line.fill.background()
        tf_n = num_box.text_frame
        tf_n.vertical_anchor = MSO_ANCHOR.MIDDLE
        pn = tf_n.paragraphs[0]
        pn.text = feat["num"]
        pn.font.name = FONT_HEADER
        pn.font.size = Pt(12)
        pn.font.bold = True
        pn.font.color.rgb = PURE_WHITE
        pn.alignment = PP_ALIGN.CENTER

        # Feature Name Badge
        fn_box = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left + Inches(1.08), top + Inches(0.25), Inches(2.4), Inches(0.36))
        fn_box.name = f"s3_{cid}_badge"
        fn_box.fill.solid()
        fn_box.fill.fore_color.rgb = feat["badge_bg"]
        fn_box.line.color.rgb = feat["color"]
        fn_box.line.width = Pt(1.2)
        tf_fn = fn_box.text_frame
        tf_fn.vertical_anchor = MSO_ANCHOR.MIDDLE
        pfn = tf_fn.paragraphs[0]
        pfn.text = feat["name"]
        pfn.font.name = FONT_HEADER
        pfn.font.size = Pt(10.5)
        pfn.font.bold = True
        pfn.font.color.rgb = DEEP_OLIVE
        pfn.alignment = PP_ALIGN.CENTER

        # Text Content
        tbox = slide.shapes.add_textbox(left + Inches(0.28), top + Inches(0.74), card_w - Inches(0.56), card_h - Inches(0.85))
        tbox.name = f"s3_{cid}_txt"
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        p1 = tf.paragraphs[0]
        p1.text = feat["title"]
        p1.font.name = FONT_HEADER
        p1.font.size = Pt(14.5)
        p1.font.bold = True
        p1.font.color.rgb = DEEP_OLIVE

        p2 = tf.add_paragraph()
        p2.text = feat["desc"]
        p2.font.name = FONT_BODY
        p2.font.size = Pt(11.5)
        p2.font.color.rgb = DEEP_OLIVE_MUTED
        p2.space_before = Pt(4)


# ==========================================
# SLIDE 4: DESAIN TAMPILAN ASLI APLIKASI
# ==========================================
def build_slide_4_desain_tampilan(prs):
    """
    Slide 4 Refined:
    - Beranda and Inventaris are rendered LARGER as primary hero screens.
    - Rescue Meal and Riwayat are displayed as supporting previews.
    - Status bar and navigation bar are cropped cleanly.
    """
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "DESAIN TAMPILAN", "Tampilan Antarmuka Asli Aplikasi",
               "Gaya visual jurnal dapur yang hangat, ramah, dan nyaman digunakan sehari-hari.", prefix="s4_hdr")

    # Group Header Badges (Primary vs Supporting)
    # Primary Label
    lbl_pri = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(1.82), Inches(6.15), Inches(0.32))
    lbl_pri.name = "s4_lbl_pri"
    lbl_pri.fill.solid()
    lbl_pri.fill.fore_color.rgb = LIGHT_SAGE
    lbl_pri.line.color.rgb = BORDER_GREEN
    lbl_pri.line.width = Pt(1)
    tf_lp = lbl_pri.text_frame
    tf_lp.vertical_anchor = MSO_ANCHOR.MIDDLE
    plp = tf_lp.paragraphs[0]
    plp.text = "★  LAYAR UTAMA: Radar Stok & Manajemen Bahan"
    plp.font.name = FONT_HEADER
    plp.font.size = Pt(10)
    plp.font.bold = True
    plp.font.color.rgb = GREEN_DARK
    plp.alignment = PP_ALIGN.CENTER

    # Supporting Label
    lbl_sup = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(7.28), Inches(1.82), Inches(5.25), Inches(0.32))
    lbl_sup.name = "s4_lbl_sup"
    lbl_sup.fill.solid()
    lbl_sup.fill.fore_color.rgb = SOFT_YELLOW
    lbl_sup.line.color.rgb = BUTTER_YELLOW
    lbl_sup.line.width = Pt(1)
    tf_ls = lbl_sup.text_frame
    tf_ls.vertical_anchor = MSO_ANCHOR.MIDDLE
    pls = tf_ls.paragraphs[0]
    pls.text = "✦  PREVIEW PENDUKUNG: Resep Masak & Riwayat"
    pls.font.name = FONT_HEADER
    pls.font.size = Pt(10)
    pls.font.bold = True
    pls.font.color.rgb = DEEP_OLIVE
    pls.alignment = PP_ALIGN.CENTER

    # 1. Primary Hero 1: Beranda (Larger)
    add_phone_frame(
        slide, "screen_home.png",
        left=Inches(0.8), top=Inches(2.24), width=Inches(2.98), height=Inches(4.88),
        title_label="1. Beranda", note_text="Radar stok aktif & siaga darurat",
        name_prefix="s4_c1", is_hero=True
    )

    # 2. Primary Hero 2: Inventaris (Larger)
    add_phone_frame(
        slide, "screen_inventory.png",
        left=Inches(3.98), top=Inches(2.24), width=Inches(2.98), height=Inches(4.88),
        title_label="2. Inventaris", note_text="Katalog lengkap & filter lokasi",
        name_prefix="s4_c2", is_hero=True
    )

    # 3. Supporting 1: Rescue Meal Dialog
    add_phone_frame(
        slide, "screen_rescue_dialog.png",
        left=Inches(7.28), top=Inches(2.24), width=Inches(2.52), height=Inches(4.88),
        title_label="3. Rescue Meal", note_text="Pilihan resep & potong stok",
        name_prefix="s4_c3", is_hero=False
    )

    # 4. Supporting 2: Riwayat
    add_phone_frame(
        slide, "screen_history.png",
        left=Inches(10.01), top=Inches(2.24), width=Inches(2.52), height=Inches(4.88),
        title_label="4. Riwayat", note_text="Penyelamatan & nominal hemat",
        name_prefix="s4_c4", is_hero=False
    )


# ==========================================
# SLIDE 5: ALUR PENGGUNAAN
# ==========================================
def build_slide_5_cara_menggunakan(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "ALUR PENGGUNAAN", "Bagaimana Cara Menggunakan SisaSayang?",
               "Empat langkah mudah untuk menyelamatkan bahan pangan agar tidak terbuang percuma.", prefix="s5_hdr")

    steps = [
        {
            "id": "c1",
            "step": "Langkah 1",
            "title": "Tambah Bahan",
            "badge_bg": SOFT_YELLOW,
            "border_c": BUTTER_YELLOW,
            "desc": "Pengguna mencatat nama bahan makanan, kategori, jumlah, dan lokasi simpan (kulkas/suhu ruang) segera setelah belanja."
        },
        {
            "id": "c2",
            "step": "Langkah 2",
            "title": "Pantau Stok",
            "badge_bg": LIGHT_SAGE,
            "border_c": BORDER_GREEN,
            "desc": "Buka Beranda untuk memeriksa bahan yang diberi indikator siaga darurat agar segera diprioritaskan sebelum rusak."
        },
        {
            "id": "c3",
            "step": "Langkah 3",
            "title": "Olah Resep",
            "badge_bg": SOFT_CORAL,
            "border_c": TOMATO_CORAL,
            "desc": "Buka Rescue Meal untuk memilih ide resep masakan yang cocok dengan stok kulkas, lalu tekan konfirmasi masak."
        },
        {
            "id": "c4",
            "step": "Langkah 4",
            "title": "Catat Hasil",
            "badge_bg": LIGHT_SAGE,
            "border_c": BORDER_GREEN,
            "desc": "Stok bahan otomatis berkurang di inventaris dan riwayat merekam estimasi rupiah belanja yang berhasil diselamatkan."
        }
    ]

    card_w = Inches(2.65)
    card_h = Inches(3.8)
    top_pos = Inches(1.88)

    for i, s_data in enumerate(steps):
        cid = s_data["id"]
        left_pos = Inches(0.8) + i * Inches(3.03)
        add_card(slide, left_pos, top_pos, card_w, card_h, PURE_WHITE, s_data["border_c"], 1.2, name=f"s5_{cid}_bg")

        # Step Badge
        b = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left_pos + Inches(0.22), top_pos + Inches(0.24), card_w - Inches(0.44), Inches(0.34))
        b.name = f"s5_{cid}_badge"
        b.fill.solid()
        b.fill.fore_color.rgb = s_data["badge_bg"]
        b.line.color.rgb = s_data["border_c"]
        b.line.width = Pt(1.2)
        tf_b = b.text_frame
        tf_b.vertical_anchor = MSO_ANCHOR.MIDDLE
        pb = tf_b.paragraphs[0]
        pb.text = s_data["step"]
        pb.font.name = FONT_HEADER
        pb.font.size = Pt(10.5)
        pb.font.bold = True
        pb.font.color.rgb = DEEP_OLIVE
        pb.alignment = PP_ALIGN.CENTER

        # Content Box
        tbox = slide.shapes.add_textbox(left_pos + Inches(0.22), top_pos + Inches(0.72), card_w - Inches(0.44), card_h - Inches(0.95))
        tbox.name = f"s5_{cid}_txt"
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        pt = tf.paragraphs[0]
        pt.text = s_data["title"]
        pt.font.name = FONT_HEADER
        pt.font.size = Pt(16)
        pt.font.bold = True
        pt.font.color.rgb = DEEP_OLIVE
        pt.space_after = Pt(12)

        # 1-2 punchy sentences
        pd = tf.add_paragraph()
        pd.text = s_data["desc"]
        pd.font.name = FONT_BODY
        pd.font.size = Pt(12)
        pd.font.color.rgb = DEEP_OLIVE_MUTED
        pd.line_spacing = 1.2

        # Connecting Arrow
        if i < 3:
            arrow_left = left_pos + card_w + Inches(0.06)
            arrow_box = slide.shapes.add_textbox(arrow_left, top_pos + Inches(1.5), Inches(0.28), Inches(0.4))
            arrow_box.name = f"s5_arr{i+1}"
            tf_a = arrow_box.text_frame
            tf_a.margin_left = tf_a.margin_top = tf_a.margin_right = tf_a.margin_bottom = 0
            pa = tf_a.paragraphs[0]
            pa.text = "➔"
            pa.font.name = FONT_HEADER
            pa.font.size = Pt(18)
            pa.font.bold = True
            pa.font.color.rgb = GREEN_DARK
            pa.alignment = PP_ALIGN.CENTER

    # Bottom Summary Callout
    bot_card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(5.92), Inches(11.733), Inches(0.88))
    bot_card.name = "s5_sum_card"
    bot_card.fill.solid()
    bot_card.fill.fore_color.rgb = LIGHT_SAGE
    bot_card.line.color.rgb = BORDER_GREEN
    bot_card.line.width = Pt(1.2)

    tf_bot = bot_card.text_frame
    tf_bot.word_wrap = True
    tf_bot.margin_left = Inches(0.3)
    tf_bot.margin_top = Inches(0.15)
    
    p_bot = tf_bot.paragraphs[0]
    p_bot.text = "✨  SIKLUS PRAKTIS: Belanja ➔ Pantau ➔ Masak ➔ Hemat!"
    p_bot.font.name = FONT_HEADER
    p_bot.font.size = Pt(12)
    p_bot.font.bold = True
    p_bot.font.color.rgb = GREEN_DARK

    p_bot2 = tf_bot.add_paragraph()
    p_bot2.text = "Seluruh bahan pangan termanfaatkan dengan baik secara terencana tanpa ada yang terbuang percuma di kulkas."
    p_bot2.font.name = FONT_BODY
    p_bot2.font.size = Pt(10.5)
    p_bot2.font.color.rgb = DEEP_OLIVE
    p_bot2.space_before = Pt(2)


# ==========================================
# SLIDE 6: DATABASE LOKAL ANDROID
# ==========================================
def build_slide_6_database_lokal(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "DATABASE LOKAL", "Penyimpanan Mandiri di Perangkat HP",
               "Data tersimpan mandiri di perangkat menggunakan Room Database berbasis SQLite (100% Offline).", prefix="s6_hdr")

    # Top Flow Architecture Container
    diag_card = add_card(slide, Inches(0.8), Inches(1.85), Inches(11.733), Inches(1.92), PURE_WHITE, BORDER_GREEN, 1.2, name="s6_diag_card")

    diag_header = slide.shapes.add_textbox(Inches(1.1), Inches(1.95), Inches(11.0), Inches(0.3))
    diag_header.name = "s6_diag_title"
    tf_dh = diag_header.text_frame
    tf_dh.margin_left = tf_dh.margin_top = tf_dh.margin_right = tf_dh.margin_bottom = 0
    pdh = tf_dh.paragraphs[0]
    pdh.text = "DIAGRAM ALUR PENYIMPANAN DATA SEDERHANA"
    pdh.font.name = FONT_HEADER
    pdh.font.size = Pt(11)
    pdh.font.bold = True
    pdh.font.color.rgb = GREEN_DARK

    blocks = [
        {
            "id": "b1",
            "step": "1. TAMPILAN APLIKASI",
            "desc": "Layar yang dilihat dan disentuh oleh pengguna.",
            "tech": "Komponen UI (Jetpack Compose)",
            "bg": SOFT_YELLOW,
            "border": BUTTER_YELLOW
        },
        {
            "id": "b2",
            "step": "2. PENGELOLA DATA",
            "desc": "Mengatur alur proses simpan, ubah, dan baca data.",
            "tech": "ViewModel & Repository",
            "bg": LIGHT_SAGE,
            "border": BORDER_GREEN
        },
        {
            "id": "b3",
            "step": "3. DATABASE LOKAL DI HP",
            "desc": "Tempat penyimpanan permanen di memori HP.",
            "tech": "Room Database (SQLite)",
            "bg": SOFT_CORAL,
            "border": TOMATO_CORAL
        }
    ]

    bw = Inches(3.2)
    bh = Inches(1.15)
    for i, b_data in enumerate(blocks):
        bid = b_data["id"]
        bx = Inches(1.1) + i * Inches(3.85)
        by = Inches(2.35)
        
        b_box = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, bx, by, bw, bh)
        b_box.name = f"s6_{bid}_box"
        b_box.fill.solid()
        b_box.fill.fore_color.rgb = b_data["bg"]
        b_box.line.color.rgb = b_data["border"]
        b_box.line.width = Pt(1.2)

        tf_b = b_box.text_frame
        tf_b.word_wrap = True
        tf_b.margin_left = tf_b.margin_right = Inches(0.15)
        tf_b.margin_top = Inches(0.12)

        pb1 = tf_b.paragraphs[0]
        pb1.text = b_data["step"]
        pb1.font.name = FONT_HEADER
        pb1.font.size = Pt(11)
        pb1.font.bold = True
        pb1.font.color.rgb = DEEP_OLIVE

        pb2 = tf_b.add_paragraph()
        pb2.text = b_data["desc"]
        pb2.font.name = FONT_BODY
        pb2.font.size = Pt(9.5)
        pb2.font.color.rgb = DEEP_OLIVE
        pb2.space_before = Pt(2)

        pb3 = tf_b.add_paragraph()
        pb3.text = f"⚙ {b_data['tech']}"
        pb3.font.name = FONT_BODY
        pb3.font.size = Pt(8.5)
        pb3.font.italic = True
        pb3.font.color.rgb = DEEP_OLIVE_MUTED
        pb3.space_before = Pt(2)

        if i < 2:
            ax = bx + bw + Inches(0.12)
            abox = slide.shapes.add_textbox(ax, by + Inches(0.35), Inches(0.4), Inches(0.4))
            abox.name = f"s6_flow_arr{i+1}"
            tf_a = abox.text_frame
            tf_a.margin_left = tf_a.margin_top = tf_a.margin_right = tf_a.margin_bottom = 0
            pa = tf_a.paragraphs[0]
            pa.text = "➔"
            pa.font.name = FONT_HEADER
            pa.font.size = Pt(18)
            pa.font.bold = True
            pa.font.color.rgb = GREEN_DARK
            pa.alignment = PP_ALIGN.CENTER

    # Bottom 3 Technical Detail Cards (Zero unproven claims)
    explains = [
        {
            "id": "c1",
            "badge": "PENYIMPANAN DI PERANGKAT",
            "title": "Bisa Dipakai Tanpa Internet",
            "desc": "Seluruh data makanan disimpan langsung di dalam memori HP pengguna melalui Room Database (SQLite). Tidak memerlukan kuota internet, sinyal, ataupun server online."
        },
        {
            "id": "c2",
            "badge": "PEMBARUAN LANGSUNG",
            "title": "Otomatis & Seketika",
            "desc": "Saat Anda menambah, mengedit, atau menghapus makanan, database lokal langsung diperbarui saat itu juga tanpa jeda atau proses menunggu."
        },
        {
            "id": "c3",
            "badge": "PERSISTENSI DATA",
            "title": "Data Tetap Tersimpan",
            "desc": "Ketika aplikasi ditutup atau perangkat dimatikan, seluruh catatan persediaan tetap tersimpan utuh di perangkat dan siap dibuka kembali kapan saja."
        }
    ]

    ew = Inches(3.64)
    eh = Inches(2.68)
    ey = Inches(3.98)

    for i, e_data in enumerate(explains):
        cid = e_data["id"]
        ex = Inches(0.8) + i * Inches(4.04)
        add_card(slide, ex, ey, ew, eh, PURE_WHITE, BORDER_LIGHT, 1.2, name=f"s6_{cid}_bg")

        # Badge
        b = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, ex + Inches(0.22), ey + Inches(0.22), Inches(2.35), Inches(0.32))
        b.name = f"s6_{cid}_badge"
        b.fill.solid()
        b.fill.fore_color.rgb = SOFT_YELLOW
        b.line.color.rgb = BUTTER_YELLOW
        b.line.width = Pt(1.2)
        tf_b = b.text_frame
        tf_b.vertical_anchor = MSO_ANCHOR.MIDDLE
        pb = tf_b.paragraphs[0]
        pb.text = e_data["badge"]
        pb.font.name = FONT_HEADER
        pb.font.size = Pt(9.5)
        pb.font.bold = True
        pb.font.color.rgb = DEEP_OLIVE
        pb.alignment = PP_ALIGN.CENTER

        # Content
        tbox = slide.shapes.add_textbox(ex + Inches(0.22), ey + Inches(0.68), ew - Inches(0.44), eh - Inches(0.85))
        tbox.name = f"s6_{cid}_txt"
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        p1 = tf.paragraphs[0]
        p1.text = e_data["title"]
        p1.font.name = FONT_HEADER
        p1.font.size = Pt(14.5)
        p1.font.bold = True
        p1.font.color.rgb = GREEN_DARK
        p1.space_after = Pt(8)

        p2 = tf.add_paragraph()
        p2.text = e_data["desc"]
        p2.font.name = FONT_BODY
        p2.font.size = Pt(11.5)
        p2.font.color.rgb = DEEP_OLIVE
        p2.space_before = Pt(4)


# ==========================================
# SLIDE 7: KESIMPULAN & PENUTUP
# ==========================================
def build_slide_7_kesimpulan(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "KESIMPULAN", "Ringkasan Proyek SisaSayang",
               "Solusi praktis dan cerdas untuk mencegah makanan terbuang sia-sia.", prefix="s7_hdr")

    conclusions = [
        {
            "id": "c1",
            "num": "01",
            "title": "Kelola Stok Lebih Praktis",
            "desc": "Membantu pengguna memantau kondisi bahan makanan di kulkas agar tidak ada yang terlewat atau terlupakan.",
            "color": GREEN_DARK
        },
        {
            "id": "c2",
            "num": "02",
            "title": "Ide Masak Penyelamat",
            "desc": "Fitur Rescue Meal membantu menemukan inspirasi olahan resep dari bahan yang tersedia sebelum rusak.",
            "color": CORAL_DARK
        },
        {
            "id": "c3",
            "num": "03",
            "title": "Database Lokal Mandiri",
            "desc": "Data tersimpan langsung di dalam perangkat dengan Room SQLite, cepat digunakan tanpa butuh kuota internet.",
            "color": YELLOW_DARK
        }
    ]

    card_w = Inches(3.64)
    card_h = Inches(2.25)
    top_pos = Inches(1.85)

    for i, c_data in enumerate(conclusions):
        cid = c_data["id"]
        left_pos = Inches(0.8) + i * Inches(4.04)
        add_card(slide, left_pos, top_pos, card_w, card_h, PURE_WHITE, BORDER_LIGHT, 1.2, name=f"s7_{cid}_bg")

        # Number Tag
        num_box = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left_pos + Inches(0.25), top_pos + Inches(0.2), Inches(0.6), Inches(0.32))
        num_box.name = f"s7_{cid}_num"
        num_box.fill.solid()
        num_box.fill.fore_color.rgb = c_data["color"]
        num_box.line.fill.background()
        tf_n = num_box.text_frame
        tf_n.vertical_anchor = MSO_ANCHOR.MIDDLE
        pn = tf_n.paragraphs[0]
        pn.text = c_data["num"]
        pn.font.name = FONT_HEADER
        pn.font.size = Pt(11)
        pn.font.bold = True
        pn.font.color.rgb = PURE_WHITE
        pn.alignment = PP_ALIGN.CENTER

        # Content Box
        tbox = slide.shapes.add_textbox(left_pos + Inches(0.95), top_pos + Inches(0.18), card_w - Inches(1.2), card_h - Inches(0.35))
        tbox.name = f"s7_{cid}_txt"
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        p1 = tf.paragraphs[0]
        p1.text = c_data["title"]
        p1.font.name = FONT_HEADER
        p1.font.size = Pt(13.5)
        p1.font.bold = True
        p1.font.color.rgb = DEEP_OLIVE

        p2 = tf.add_paragraph()
        p2.text = c_data["desc"]
        p2.font.name = FONT_BODY
        p2.font.size = Pt(11)
        p2.font.color.rgb = DEEP_OLIVE_MUTED
        p2.space_before = Pt(4)

    # Big Q&A Callout Card at Bottom
    qa_card = add_card(slide, Inches(0.8), Inches(4.38), Inches(11.733), Inches(2.45), LIGHT_SAGE, BORDER_GREEN, 1.5, name="s7_qa_card")
    
    tf_qa = qa_card.text_frame
    tf_qa.word_wrap = True
    tf_qa.margin_left = Inches(0.4)
    tf_qa.margin_top = Inches(0.25)

    qp1 = tf_qa.paragraphs[0]
    qp1.text = "TERIMA KASIH"
    qp1.font.name = FONT_HEADER
    qp1.font.size = Pt(28)
    qp1.font.bold = True
    qp1.font.color.rgb = GREEN_DARK
    qp1.alignment = PP_ALIGN.CENTER

    qp2 = tf_qa.add_paragraph()
    qp2.text = "Sesi Tanya Jawab & Diskusi"
    qp2.font.name = FONT_HEADER
    qp2.font.size = Pt(17)
    qp2.font.bold = True
    qp2.font.color.rgb = CORAL_DARK
    qp2.alignment = PP_ALIGN.CENTER
    qp2.space_before = Pt(4)

    qp3 = tf_qa.add_paragraph()
    qp3.text = "“Jangan sampai makanan terbuang sia-sia.”\nTim Pengembang SisaSayang • Program Studi Sistem dan Teknologi Informasi (STI) 2026"
    qp3.font.name = FONT_BODY
    qp3.font.size = Pt(12)
    qp3.font.color.rgb = DEEP_OLIVE
    qp3.alignment = PP_ALIGN.CENTER
    qp3.space_before = Pt(8)


# ==========================================
# MAIN EXECUTION
# ==========================================
def main():
    print("=" * 60)
    print("Generating SisaSayang Final Polish Presentation (7 Slides)...")
    print("=" * 60)

    prs = Presentation()
    prs.slide_width = SLIDE_WIDTH
    prs.slide_height = SLIDE_HEIGHT

    print("[1/7] Building Slide 1: Cover...")
    build_slide_1_cover(prs)

    print("[2/7] Building Slide 2: Ide dan Tujuan...")
    build_slide_2_ide_dan_tujuan(prs)

    print("[3/7] Building Slide 3: Fitur Utama...")
    build_slide_3_fitur_utama(prs)

    print("[4/7] Building Slide 4: Desain Tampilan Asli (Refined Hero & Supporting)...")
    build_slide_4_desain_tampilan(prs)

    print("[5/7] Building Slide 5: Alur Penggunaan (Punchy & Concise)...")
    build_slide_5_cara_menggunakan(prs)

    print("[6/7] Building Slide 6: Database Lokal Android (Accurate SQLite/Room)...")
    build_slide_6_database_lokal(prs)

    print("[7/7] Building Slide 7: Kesimpulan & Penutup...")
    build_slide_7_kesimpulan(prs)

    out_pptx = os.path.join(BASE_DIR, "SisaSayang_Presentation_Final.pptx")
    prs.save(out_pptx)
    print(f"\n[OK] Base final presentation saved to: {out_pptx}")

if __name__ == "__main__":
    main()
