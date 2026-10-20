#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
SisaSayang Simple & Professional Presentation Generator (7 Slides)
Designed for clear, non-technical academic presentation.

Generates:
  1. presentation/SisaSayang_Presentation.pptx
  2. presentation/SisaSayang_Presentation.pdf (via PowerPoint COM Automation)
"""

import os
import sys
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE

# ==========================================
# CONSTANTS & PALETTE
# ==========================================
SLIDE_WIDTH = Inches(13.333)
SLIDE_HEIGHT = Inches(7.5)

# Brand Color Palette (SisaSayang Playful Journal)
WARM_CREAM = RGBColor(0xFF, 0xF9, 0xEF)       # #FFF9EF - Slide Background
PURE_WHITE = RGBColor(0xFF, 0xFF, 0xFF)       # #FFFFFF - Card Background
DEEP_OLIVE = RGBColor(0x29, 0x3D, 0x32)       # #293D32 - Dark Headings
DEEP_OLIVE_MUTED = RGBColor(0x5A, 0x6F, 0x62) # #5A6F62 - Subtitles & Secondary Text
FRESH_GREEN = RGBColor(0x4A, 0x7D, 0x53)      # #4A7D53 - Primary Green Accent
LIGHT_SAGE = RGBColor(0xEB, 0xF5, 0xEE)       # #EBF5EE - Light Mint Card / Container
BUTTER_YELLOW = RGBColor(0xFD, 0xCE, 0x54)    # #FDCE54 - Warm Yellow
SOFT_YELLOW = RGBColor(0xFF, 0xF6, 0xD9)      # #FFF6D9 - Light Yellow Container
TOMATO_CORAL = RGBColor(0xF4, 0x7C, 0x68)     # #F47C68 - Warm Coral Accent
SOFT_CORAL = RGBColor(0xFD, 0xEE, 0xEA)       # #FDEEEA - Light Coral Container
BORDER_LIGHT = RGBColor(0xE2, 0xD9, 0xC4)     # #E2D9C4 - Subtle Card Outline
BORDER_GREEN = RGBColor(0x8E, 0xC4, 0x97)     # #8EC497 - Green Border

FONT_HEADER = "Segoe UI"
FONT_BODY = "Segoe UI"

ASSETS_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "assets")


# ==========================================
# HELPER FUNCTIONS
# ==========================================
def set_slide_background(slide, color=WARM_CREAM):
    background = slide.background
    fill = background.fill
    fill.solid()
    fill.fore_color.rgb = color


def add_header(slide, tag_text, title_text, subtitle_text):
    """Adds standard header with a tag badge, bold title, and subtitle."""
    # Tag Badge
    badge_left = Inches(0.8)
    badge_top = Inches(0.4)
    badge_w = Inches(len(tag_text) * 0.12 + 0.6)
    badge_h = Inches(0.3)
    
    badge = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, badge_left, badge_top, badge_w, badge_h)
    badge.fill.solid()
    badge.fill.fore_color.rgb = SOFT_YELLOW
    badge.line.color.rgb = BUTTER_YELLOW
    badge.line.width = Pt(1)
    
    tf = badge.text_frame
    tf.word_wrap = False
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    p = tf.paragraphs[0]
    p.text = tag_text
    p.font.name = FONT_HEADER
    p.font.size = Pt(10)
    p.font.bold = True
    p.font.color.rgb = DEEP_OLIVE
    p.alignment = PP_ALIGN.CENTER

    # Main Title
    title_box = slide.shapes.add_textbox(Inches(0.8), Inches(0.78), Inches(11.733), Inches(0.55))
    tf_t = title_box.text_frame
    tf_t.word_wrap = True
    tf_t.margin_left = tf_t.margin_top = tf_t.margin_right = tf_t.margin_bottom = 0
    p_t = tf_t.paragraphs[0]
    p_t.text = title_text
    p_t.font.name = FONT_HEADER
    p_t.font.size = Pt(24)
    p_t.font.bold = True
    p_t.font.color.rgb = DEEP_OLIVE

    # Subtitle
    sub_box = slide.shapes.add_textbox(Inches(0.8), Inches(1.36), Inches(11.733), Inches(0.35))
    tf_s = sub_box.text_frame
    tf_s.word_wrap = True
    tf_s.margin_left = tf_s.margin_top = tf_s.margin_right = tf_s.margin_bottom = 0
    p_s = tf_s.paragraphs[0]
    p_s.text = subtitle_text
    p_s.font.name = FONT_BODY
    p_s.font.size = Pt(12.5)
    p_s.font.italic = True
    p_s.font.color.rgb = DEEP_OLIVE_MUTED


def add_card(slide, left, top, width, height, bg_color=PURE_WHITE, border_color=BORDER_LIGHT, border_width=1):
    """Draws a clean rounded rectangle container."""
    card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    card.fill.solid()
    card.fill.fore_color.rgb = bg_color
    if border_color:
        card.line.color.rgb = border_color
        card.line.width = Pt(border_width)
    else:
        card.line.fill.background()
    return card


def add_phone_frame(slide, img_name, left, top, width, height, title_label=None, note_text=None):
    """Draws a phone mock frame and places the screenshot inside with optional caption."""
    frame_pad = Inches(0.06)
    
    # Calculate image height based on whether labels are present
    label_h = Inches(0.65) if (title_label or note_text) else 0
    img_h = height - label_h - (frame_pad * 2)

    # Frame shape
    frame = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    frame.fill.solid()
    frame.fill.fore_color.rgb = PURE_WHITE
    frame.line.color.rgb = BORDER_LIGHT
    frame.line.width = Pt(1.5)
    
    # Image
    img_path = os.path.join(ASSETS_DIR, img_name)
    if os.path.exists(img_path):
        slide.shapes.add_picture(
            img_path,
            left + frame_pad,
            top + frame_pad,
            width - (frame_pad * 2),
            img_h
        )
    
    # Labels at bottom
    if title_label or note_text:
        box = slide.shapes.add_textbox(left + Inches(0.08), top + height - label_h, width - Inches(0.16), label_h)
        tf = box.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0
        
        if title_label:
            p1 = tf.paragraphs[0]
            p1.text = title_label
            p1.font.name = FONT_HEADER
            p1.font.size = Pt(11)
            p1.font.bold = True
            p1.font.color.rgb = FRESH_GREEN
            p1.alignment = PP_ALIGN.CENTER
            
        if note_text:
            p2 = tf.add_paragraph() if title_label else tf.paragraphs[0]
            p2.text = note_text
            p2.font.name = FONT_BODY
            p2.font.size = Pt(9.5)
            p2.font.color.rgb = DEEP_OLIVE
            p2.alignment = PP_ALIGN.CENTER
            p2.space_before = Pt(2)


# ==========================================
# SLIDE BUILDERS (7 SLIDES)
# ==========================================

def build_slide_1_cover(prs):
    """Slide 1: Cover Slide"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)

    # Background frame container
    bg_card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(0.8), Inches(11.733), Inches(5.9))
    bg_card.fill.solid()
    bg_card.fill.fore_color.rgb = PURE_WHITE
    bg_card.line.color.rgb = BORDER_LIGHT
    bg_card.line.width = Pt(1.5)

    # App Logo & Category Badge
    logo_path = os.path.join(ASSETS_DIR, "app_logo.png")
    if os.path.exists(logo_path):
        slide.shapes.add_picture(logo_path, Inches(1.4), Inches(1.3), Inches(0.9), Inches(0.9))

    badge = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(2.45), Inches(1.55), Inches(3.6), Inches(0.4))
    badge.fill.solid()
    badge.fill.fore_color.rgb = SOFT_YELLOW
    badge.line.color.rgb = BUTTER_YELLOW
    badge.line.width = Pt(1)
    tf_b = badge.text_frame
    tf_b.vertical_anchor = MSO_ANCHOR.MIDDLE
    pb = tf_b.paragraphs[0]
    pb.text = "PRESENTASI APLIKASI ANDROID (STI)"
    pb.font.name = FONT_HEADER
    pb.font.size = Pt(11)
    pb.font.bold = True
    pb.font.color.rgb = DEEP_OLIVE
    pb.alignment = PP_ALIGN.CENTER

    # Main Title & Tagline
    t_box = slide.shapes.add_textbox(Inches(1.4), Inches(2.35), Inches(7.0), Inches(2.3))
    tf_t = t_box.text_frame
    tf_t.word_wrap = True
    tf_t.margin_left = tf_t.margin_top = tf_t.margin_right = tf_t.margin_bottom = 0
    
    p1 = tf_t.paragraphs[0]
    p1.text = "SisaSayang"
    p1.font.name = FONT_HEADER
    p1.font.size = Pt(46)
    p1.font.bold = True
    p1.font.color.rgb = FRESH_GREEN

    p2 = tf_t.add_paragraph()
    p2.text = "“Jangan sampai makanan terbuang sia-sia.”"
    p2.font.name = FONT_HEADER
    p2.font.size = Pt(19)
    p2.font.bold = True
    p2.font.color.rgb = TOMATO_CORAL
    p2.space_before = Pt(8)

    p3 = tf_t.add_paragraph()
    p3.text = "Aplikasi pintar untuk mencatat persediaan makanan, memantau batas aman simpan, dan menemukan ide masakan lezat sebelum bahan dapur rusak."
    p3.font.name = FONT_BODY
    p3.font.size = Pt(13)
    p3.font.color.rgb = DEEP_OLIVE_MUTED
    p3.space_before = Pt(12)

    # Simple Summary Card (Bottom Left)
    sum_card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(1.4), Inches(4.7), Inches(7.0), Inches(1.5))
    sum_card.fill.solid()
    sum_card.fill.fore_color.rgb = LIGHT_SAGE
    sum_card.line.color.rgb = BORDER_GREEN
    sum_card.line.width = Pt(1)

    tf_c = sum_card.text_frame
    tf_c.word_wrap = True
    tf_c.margin_left = Inches(0.25)
    tf_c.margin_top = Inches(0.2)
    
    cp1 = tf_c.paragraphs[0]
    cp1.text = "FOKUS UTAMA PROYEK"
    cp1.font.name = FONT_HEADER
    cp1.font.size = Pt(11)
    cp1.font.bold = True
    cp1.font.color.rgb = FRESH_GREEN

    features_summary = [
        "Pengelolaan inventaris makanan yang mudah dan cepat (<30 detik)",
        "Rekomendasi resep 'Rescue Meal' sesuai bahan yang ada di kulkas",
        "Penyimpanan data 100% luring (offline) langsung di memori perangkat"
    ]
    for feat in features_summary:
        cp = tf_c.add_paragraph()
        cp.text = f"✔  {feat}"
        cp.font.name = FONT_BODY
        cp.font.size = Pt(11)
        cp.font.color.rgb = DEEP_OLIVE
        cp.space_before = Pt(3)

    # Right Column: Visual Preview (Clean, Large Phone Mockup)
    add_phone_frame(slide, "screen_home.png", Inches(8.9), Inches(1.3), Inches(2.9), Inches(5.0),
                    "Tampilan Beranda", "Radar kondisi persediaan makanan")


def build_slide_2_ide_dan_tujuan(prs):
    """Slide 2: Ide dan Tujuan Aplikasi"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "IDE & TUJUAN", "Mengapa SisaSayang Diciptakan?",
               "Membantu anak kos dan keluarga mengelola bahan makanan agar tidak berakhir di tempat sampah.")

    cards = [
        {
            "badge": "MASALAH",
            "badge_bg": SOFT_CORAL,
            "badge_border": TOMATO_CORAL,
            "title": "Makanan Sering Terlupakan",
            "title_color": TOMATO_CORAL,
            "points": [
                "Bahan segar (sayur, tempe, tahu) di kulkas lorong kos sering terlupakan hingga berjamur.",
                "Tidak ada pengingat batas simpan, sehingga makanan baru disadari saat sudah basi.",
                "Uang saku bulanan terbuang sia-sia karena harus membeli ulang bahan makanan."
            ]
        },
        {
            "badge": "SOLUSI",
            "badge_bg": SOFT_YELLOW,
            "badge_border": BUTTER_YELLOW,
            "title": "Catat & Pantau Praktis",
            "title_color": DEEP_OLIVE,
            "points": [
                "Mencatat persediaan bahan makanan dengan mudah langsung setelah belanja.",
                "Menampilkan status bahan makanan yang harus segera diolah sebelum rusak.",
                "Memantau seluruh isi kulkas tanpa harus membongkarnya satu per satu."
            ]
        },
        {
            "badge": "TUJUAN",
            "badge_bg": LIGHT_SAGE,
            "badge_border": BORDER_GREEN,
            "title": "Selamatkan Bahan Pangan",
            "title_color": FRESH_GREEN,
            "points": [
                "Membantu pengguna menghabiskan bahan makanan secara terencana dan tepat waktu.",
                "Menghemat pengeluaran makan sehari-hari anak kos secara nyata.",
                "Mencegah pemborosan makanan (food waste) mulai dari skala dapur sendiri."
            ]
        }
    ]

    card_w = Inches(3.64)
    card_h = Inches(4.85)
    top_pos = Inches(1.9)

    for i, c_data in enumerate(cards):
        left_pos = Inches(0.8) + i * Inches(4.04)
        add_card(slide, left_pos, top_pos, card_w, card_h, PURE_WHITE, BORDER_LIGHT, 1.2)

        # Header Badge
        b = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left_pos + Inches(0.25), top_pos + Inches(0.25), Inches(1.8), Inches(0.32))
        b.fill.solid()
        b.fill.fore_color.rgb = c_data["badge_bg"]
        b.line.color.rgb = c_data["badge_border"]
        b.line.width = Pt(1)
        tf_b = b.text_frame
        tf_b.vertical_anchor = MSO_ANCHOR.MIDDLE
        pb = tf_b.paragraphs[0]
        pb.text = c_data["badge"]
        pb.font.name = FONT_HEADER
        pb.font.size = Pt(10)
        pb.font.bold = True
        pb.font.color.rgb = DEEP_OLIVE
        pb.alignment = PP_ALIGN.CENTER

        # Content Box
        tbox = slide.shapes.add_textbox(left_pos + Inches(0.25), top_pos + Inches(0.75), card_w - Inches(0.5), card_h - Inches(0.95))
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        pt = tf.paragraphs[0]
        pt.text = c_data["title"]
        pt.font.name = FONT_HEADER
        pt.font.size = Pt(17)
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


def build_slide_3_fitur_utama(prs):
    """Slide 3: Fitur Utama Aplikasi"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "FITUR UTAMA", "4 Fitur Penting SisaSayang",
               "Dirancang sederhana agar siapa saja dapat mengelola persediaan makanan dengan nyaman.")

    features = [
        {
            "num": "01",
            "name": "Beranda (Home)",
            "color": FRESH_GREEN,
            "badge_bg": LIGHT_SAGE,
            "title": "Melihat Ringkasan Kondisi Stok",
            "desc": "Menampilkan status bahan makanan secara cepat. Bahan yang mendekati batas simpan langsung disorot pada kartu 'Siaga Penyelamatan' agar segera dimasak."
        },
        {
            "num": "02",
            "name": "Inventaris (Inventory)",
            "color": BUTTER_YELLOW,
            "badge_bg": SOFT_YELLOW,
            "title": "Mencatat & Mengelola Makanan",
            "desc": "Menambah, mencari, mengubah, dan menghapus data bahan makanan. Dilengkapi penyaringan lokasi simpan: Kulkas Bawah, Freezer, atau Suhu Ruang."
        },
        {
            "num": "03",
            "name": "Rescue Meal",
            "color": TOMATO_CORAL,
            "badge_bg": SOFT_CORAL,
            "title": "Menemukan Ide Masakan",
            "desc": "Memberi saran resep praktis sesuai bahan yang tersedia di kulkas. Tombol masak langsung memotong jumlah stok bahan secara otomatis."
        },
        {
            "num": "04",
            "name": "Buku Riwayat",
            "color": FRESH_GREEN,
            "badge_bg": LIGHT_SAGE,
            "title": "Catatan Penggunaan & Penghematan",
            "desc": "Merekam jejak makanan yang berhasil dimasak, dikonsumsi, atau terbuang, serta menampilkan estimasi nilai uang belanja yang terselamatkan."
        }
    ]

    card_w = Inches(5.65)
    card_h = Inches(2.25)

    positions = [
        (Inches(0.8), Inches(1.9)),
        (Inches(6.88), Inches(1.9)),
        (Inches(0.8), Inches(4.5)),
        (Inches(6.88), Inches(4.5))
    ]

    for i, feat in enumerate(features):
        left, top = positions[i]
        add_card(slide, left, top, card_w, card_h, PURE_WHITE, BORDER_LIGHT, 1.2)

        # Number Badge
        num_box = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left + Inches(0.25), top + Inches(0.25), Inches(0.65), Inches(0.35))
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
        fn_box = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left + Inches(1.0), top + Inches(0.25), Inches(2.2), Inches(0.35))
        fn_box.fill.solid()
        fn_box.fill.fore_color.rgb = feat["badge_bg"]
        fn_box.line.color.rgb = feat["color"]
        fn_box.line.width = Pt(1)
        tf_fn = fn_box.text_frame
        tf_fn.vertical_anchor = MSO_ANCHOR.MIDDLE
        pfn = tf_fn.paragraphs[0]
        pfn.text = feat["name"]
        pfn.font.name = FONT_HEADER
        pfn.font.size = Pt(10)
        pfn.font.bold = True
        pfn.font.color.rgb = DEEP_OLIVE
        pfn.alignment = PP_ALIGN.CENTER

        # Text Content
        tbox = slide.shapes.add_textbox(left + Inches(0.25), top + Inches(0.72), card_w - Inches(0.5), card_h - Inches(0.8))
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        p1 = tf.paragraphs[0]
        p1.text = feat["title"]
        p1.font.name = FONT_HEADER
        p1.font.size = Pt(14)
        p1.font.bold = True
        p1.font.color.rgb = DEEP_OLIVE

        p2 = tf.add_paragraph()
        p2.text = feat["desc"]
        p2.font.name = FONT_BODY
        p2.font.size = Pt(11.5)
        p2.font.color.rgb = DEEP_OLIVE_MUTED
        p2.space_before = Pt(4)


def build_slide_4_desain_tampilan(prs):
    """Slide 4: Desain Tampilan Aplikasi"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "DESAIN TAMPILAN", "Tampilan Antarmuka Asli Aplikasi",
               "Gaya visual jurnal dapur yang hangat, ramah, dan nyaman digunakan sehari-hari.")

    screens = [
        ("screen_home.png", "1. Beranda", "Ringkasan stok aktif dan siaga bahan darurat."),
        ("screen_inventory.png", "2. Inventaris", "Daftar bahan makanan lengkap dengan pencarian."),
        ("screen_rescue_dialog.png", "3. Rescue Meal", "Pilihan resep masakan dan tombol potong stok."),
        ("screen_history.png", "4. Riwayat", "Catatan bahan terselamatkan dan nominal hemat.")
    ]

    card_w = Inches(2.7)
    card_h = Inches(4.8)
    top_pos = Inches(1.9)

    for i, (img, title, note) in enumerate(screens):
        left_pos = Inches(0.8) + i * Inches(3.0)
        add_phone_frame(slide, img, left_pos, top_pos, card_w, card_h, title, note)


def build_slide_5_cara_menggunakan(prs):
    """Slide 5: Cara Menggunakan Aplikasi"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "ALUR PENGGUNAAN", "Bagaimana Cara Menggunakan SisaSayang?",
               "Empat langkah mudah untuk menyelamatkan makanan agar tidak terbuang percuma.")

    steps = [
        {
            "step": "Langkah 1",
            "title": "Tambah Makanan",
            "badge_bg": SOFT_YELLOW,
            "border_c": BUTTER_YELLOW,
            "points": [
                "Masukkan nama bahan makanan yang dibeli.",
                "Pilih kategori, jumlah porsi/satuan, dan lokasi simpan.",
                "Proses pencatatan sangat cepat (< 30 detik)."
            ]
        },
        {
            "step": "Langkah 2",
            "title": "Lihat Stok",
            "badge_bg": LIGHT_SAGE,
            "border_c": BORDER_GREEN,
            "points": [
                "Buka Beranda atau Inventaris kapan saja.",
                "Periksa bahan yang diberi tanda peringatan siaga.",
                "Ketahui bahan mana yang harus segera diolah duluan."
            ]
        },
        {
            "step": "Langkah 3",
            "title": "Pilih Masakan",
            "badge_bg": SOFT_CORAL,
            "border_c": TOMATO_CORAL,
            "points": [
                "Buka halaman Rescue Meal untuk mencari ide.",
                "Pilih resep praktis yang cocok dengan bahan kulkas.",
                "Tekan tombol 'Masak Menu Ini'."
            ]
        },
        {
            "step": "Langkah 4",
            "title": "Catat Hasil",
            "badge_bg": LIGHT_SAGE,
            "border_c": BORDER_GREEN,
            "points": [
                "Stok bahan otomatis berkurang di inventaris.",
                "Riwayat mencatat bahan yang berhasil terselamatkan.",
                "Pantau berapa rupiah belanja yang berhasil dihemat."
            ]
        }
    ]

    card_w = Inches(2.65)
    card_h = Inches(3.85)
    top_pos = Inches(1.9)

    for i, s_data in enumerate(steps):
        left_pos = Inches(0.8) + i * Inches(3.03)
        add_card(slide, left_pos, top_pos, card_w, card_h, PURE_WHITE, s_data["border_c"], 1.2)

        # Step Badge
        b = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left_pos + Inches(0.2), top_pos + Inches(0.2), card_w - Inches(0.4), Inches(0.32))
        b.fill.solid()
        b.fill.fore_color.rgb = s_data["badge_bg"]
        b.line.color.rgb = s_data["border_c"]
        b.line.width = Pt(1)
        tf_b = b.text_frame
        tf_b.vertical_anchor = MSO_ANCHOR.MIDDLE
        pb = tf_b.paragraphs[0]
        pb.text = s_data["step"]
        pb.font.name = FONT_HEADER
        pb.font.size = Pt(10)
        pb.font.bold = True
        pb.font.color.rgb = DEEP_OLIVE
        pb.alignment = PP_ALIGN.CENTER

        # Content Box
        tbox = slide.shapes.add_textbox(left_pos + Inches(0.2), top_pos + Inches(0.65), card_w - Inches(0.4), card_h - Inches(0.8))
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        pt = tf.paragraphs[0]
        pt.text = s_data["title"]
        pt.font.name = FONT_HEADER
        pt.font.size = Pt(15)
        pt.font.bold = True
        pt.font.color.rgb = DEEP_OLIVE
        pt.space_after = Pt(10)

        for pt_text in s_data["points"]:
            pi = tf.add_paragraph()
            pi.text = f"•  {pt_text}"
            pi.font.name = FONT_BODY
            pi.font.size = Pt(11)
            pi.font.color.rgb = DEEP_OLIVE
            pi.space_after = Pt(8)

        # Arrow indicator between cards (except last)
        if i < 3:
            arrow_left = left_pos + card_w + Inches(0.08)
            arrow_box = slide.shapes.add_textbox(arrow_left, top_pos + Inches(1.6), Inches(0.25), Inches(0.4))
            tf_a = arrow_box.text_frame
            tf_a.margin_left = tf_a.margin_top = tf_a.margin_right = tf_a.margin_bottom = 0
            pa = tf_a.paragraphs[0]
            pa.text = "➔"
            pa.font.name = FONT_HEADER
            pa.font.size = Pt(18)
            pa.font.bold = True
            pa.font.color.rgb = FRESH_GREEN
            pa.alignment = PP_ALIGN.CENTER

    # Bottom Summary Callout
    bot_card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(5.95), Inches(11.733), Inches(0.85))
    bot_card.fill.solid()
    bot_card.fill.fore_color.rgb = LIGHT_SAGE
    bot_card.line.color.rgb = BORDER_GREEN
    bot_card.line.width = Pt(1)

    tf_bot = bot_card.text_frame
    tf_bot.word_wrap = True
    tf_bot.margin_left = Inches(0.3)
    tf_bot.margin_top = Inches(0.15)
    
    p_bot = tf_bot.paragraphs[0]
    p_bot.text = "✨  SIKLUS MUDAH & HEMAT: Belanja ➔ Pantau ➔ Masak ➔ Hemat!"
    p_bot.font.name = FONT_HEADER
    p_bot.font.size = Pt(12)
    p_bot.font.bold = True
    p_bot.font.color.rgb = FRESH_GREEN

    p_bot2 = tf_bot.add_paragraph()
    p_bot2.text = "Seluruh bahan pangan termanfaatkan dengan baik tanpa ada yang terlupakan hingga membusuk di sudut kulkas."
    p_bot2.font.name = FONT_BODY
    p_bot2.font.size = Pt(10.5)
    p_bot2.font.color.rgb = DEEP_OLIVE
    p_bot2.space_before = Pt(2)


def build_slide_6_database_lokal(prs):
    """Slide 6: Database Lokal Android"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "DATABASE LOKAL", "Penyimpanan Mandiri di Perangkat HP",
               "Data tersimpan aman di HP pengguna menggunakan Room Database berbasis SQLite (100% Offline).")

    # Top Card: Simple Visual Flow Diagram
    diag_card = add_card(slide, Inches(0.8), Inches(1.85), Inches(11.733), Inches(1.9), PURE_WHITE, BORDER_GREEN, 1.2)

    diag_header = slide.shapes.add_textbox(Inches(1.1), Inches(1.95), Inches(11.0), Inches(0.3))
    tf_dh = diag_header.text_frame
    tf_dh.margin_left = tf_dh.margin_top = tf_dh.margin_right = tf_dh.margin_bottom = 0
    pdh = tf_dh.paragraphs[0]
    pdh.text = "DIAGRAM ALUR PENYIMPANAN DATA SEDERHANA"
    pdh.font.name = FONT_HEADER
    pdh.font.size = Pt(11)
    pdh.font.bold = True
    pdh.font.color.rgb = FRESH_GREEN

    # 3 Flow Blocks inside Diagram Card
    blocks = [
        {
            "step": "1. TAMPILAN APLIKASI",
            "desc": "Layar yang dilihat dan disentuh oleh pengguna.",
            "tech": "Komponen UI (Jetpack Compose)",
            "bg": SOFT_YELLOW,
            "border": BUTTER_YELLOW
        },
        {
            "step": "2. PENGELOLA DATA",
            "desc": "Mengatur alur proses simpan, ubah, dan baca data.",
            "tech": "ViewModel & Repository",
            "bg": LIGHT_SAGE,
            "border": BORDER_GREEN
        },
        {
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
        bx = Inches(1.1) + i * Inches(3.85)
        by = Inches(2.35)
        
        b_box = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, bx, by, bw, bh)
        b_box.fill.solid()
        b_box.fill.fore_color.rgb = b_data["bg"]
        b_box.line.color.rgb = b_data["border"]
        b_box.line.width = Pt(1)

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

        # Arrow between blocks
        if i < 2:
            ax = bx + bw + Inches(0.12)
            abox = slide.shapes.add_textbox(ax, by + Inches(0.35), Inches(0.4), Inches(0.4))
            tf_a = abox.text_frame
            tf_a.margin_left = tf_a.margin_top = tf_a.margin_right = tf_a.margin_bottom = 0
            pa = tf_a.paragraphs[0]
            pa.text = "➔"
            pa.font.name = FONT_HEADER
            pa.font.size = Pt(18)
            pa.font.bold = True
            pa.font.color.rgb = FRESH_GREEN
            pa.alignment = PP_ALIGN.CENTER

    # Bottom 3 Explanation Cards
    explains = [
        {
            "badge": "100% DI PERANGKAT",
            "title": "Bisa Dipakai Tanpa Internet",
            "desc": "Seluruh data makanan disimpan langsung di dalam memori HP pengguna. Tidak memerlukan kuota internet, sinyal, ataupun server online."
        },
        {
            "badge": "PEMBARUAN CEPAT",
            "title": "Otomatis & Seketika",
            "desc": "Saat Anda menambah, mengedit, atau menghapus makanan, database lokal langsung diperbarui saat itu juga tanpa proses menunggu."
        },
        {
            "badge": "DATA AMAN",
            "title": "Tetap Ada Saat Dibuka Lagi",
            "desc": "Ketika aplikasi ditutup atau HP dimatikan, semua catatan persediaan tetap tersimpan utuh dan langsung tampil kembali saat aplikasi dibuka."
        }
    ]

    ew = Inches(3.64)
    eh = Inches(2.7)
    ey = Inches(3.95)

    for i, e_data in enumerate(explains):
        ex = Inches(0.8) + i * Inches(4.04)
        add_card(slide, ex, ey, ew, eh, PURE_WHITE, BORDER_LIGHT, 1.2)

        # Badge
        b = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, ex + Inches(0.2), ey + Inches(0.2), Inches(2.2), Inches(0.3))
        b.fill.solid()
        b.fill.fore_color.rgb = SOFT_YELLOW
        b.line.color.rgb = BUTTER_YELLOW
        b.line.width = Pt(1)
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
        tbox = slide.shapes.add_textbox(ex + Inches(0.2), ey + Inches(0.65), ew - Inches(0.4), eh - Inches(0.8))
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        p1 = tf.paragraphs[0]
        p1.text = e_data["title"]
        p1.font.name = FONT_HEADER
        p1.font.size = Pt(14)
        p1.font.bold = True
        p1.font.color.rgb = FRESH_GREEN
        p1.space_after = Pt(8)

        p2 = tf.add_paragraph()
        p2.text = e_data["desc"]
        p2.font.name = FONT_BODY
        p2.font.size = Pt(11.5)
        p2.font.color.rgb = DEEP_OLIVE
        p2.space_before = Pt(4)


def build_slide_7_kesimpulan(prs):
    """Slide 7: Kesimpulan & Tanya Jawab"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_background(slide, WARM_CREAM)
    add_header(slide, "KESIMPULAN", "Ringkasan Proyek SisaSayang",
               "Solusi praktis dan cerdas untuk mencegah makanan terbuang sia-sia.")

    conclusions = [
        {
            "num": "01",
            "title": "Kelola Stok Lebih Mudah",
            "desc": "Membantu pengguna memantau kondisi bahan makanan di kulkas agar tidak ada yang terlewat atau terlupakan.",
            "color": FRESH_GREEN
        },
        {
            "num": "02",
            "title": "Ide Masak Penyelamat",
            "desc": "Fitur Rescue Meal membantu menemukan inspirasi masakan dari bahan yang tersedia sebelum rusak.",
            "color": TOMATO_CORAL
        },
        {
            "num": "03",
            "title": "Database Lokal Cepat & Mandiri",
            "desc": "Data tersimpan langsung di dalam perangkat dengan Room Database, cepat digunakan tanpa kuota internet.",
            "color": BUTTER_YELLOW
        }
    ]

    card_w = Inches(3.64)
    card_h = Inches(2.25)
    top_pos = Inches(1.9)

    for i, c_data in enumerate(conclusions):
        left_pos = Inches(0.8) + i * Inches(4.04)
        add_card(slide, left_pos, top_pos, card_w, card_h, PURE_WHITE, BORDER_LIGHT, 1.2)

        # Number Tag
        num_box = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left_pos + Inches(0.25), top_pos + Inches(0.2), Inches(0.6), Inches(0.32))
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
        tf = tbox.text_frame
        tf.word_wrap = True
        tf.margin_left = tf.margin_top = tf.margin_right = tf.margin_bottom = 0

        p1 = tf.paragraphs[0]
        p1.text = c_data["title"]
        p1.font.name = FONT_HEADER
        p1.font.size = Pt(13)
        p1.font.bold = True
        p1.font.color.rgb = DEEP_OLIVE

        p2 = tf.add_paragraph()
        p2.text = c_data["desc"]
        p2.font.name = FONT_BODY
        p2.font.size = Pt(11)
        p2.font.color.rgb = DEEP_OLIVE_MUTED
        p2.space_before = Pt(4)

    # Big Q&A Callout Card at Bottom
    qa_card = add_card(slide, Inches(0.8), Inches(4.45), Inches(11.733), Inches(2.35), LIGHT_SAGE, BORDER_GREEN, 1.5)
    
    tf_qa = qa_card.text_frame
    tf_qa.word_wrap = True
    tf_qa.margin_left = Inches(0.4)
    tf_qa.margin_top = Inches(0.3)

    qp1 = tf_qa.paragraphs[0]
    qp1.text = "TERIMA KASIH"
    qp1.font.name = FONT_HEADER
    qp1.font.size = Pt(28)
    qp1.font.bold = True
    qp1.font.color.rgb = FRESH_GREEN
    qp1.alignment = PP_ALIGN.CENTER

    qp2 = tf_qa.add_paragraph()
    qp2.text = "Sesi Tanya Jawab & Diskusi"
    qp2.font.name = FONT_HEADER
    qp2.font.size = Pt(17)
    qp2.font.bold = True
    qp2.font.color.rgb = TOMATO_CORAL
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
# MAIN EXECUTION (7 SLIDES)
# ==========================================
def main():
    print("=" * 60)
    print("SisaSayang Simplified Presentation Generator (7 Slides)")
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

    print("[4/7] Building Slide 4: Desain Tampilan...")
    build_slide_4_desain_tampilan(prs)

    print("[5/7] Building Slide 5: Cara Menggunakan Aplikasi...")
    build_slide_5_cara_menggunakan(prs)

    print("[6/7] Building Slide 6: Database Lokal Android...")
    build_slide_6_database_lokal(prs)

    print("[7/7] Building Slide 7: Kesimpulan & Tanya Jawab...")
    build_slide_7_kesimpulan(prs)

    out_dir = os.path.dirname(os.path.abspath(__file__))
    pptx_path = os.path.join(out_dir, "SisaSayang_Presentation.pptx")
    pdf_path = os.path.join(out_dir, "SisaSayang_Presentation.pdf")

    print(f"\nSaving PPTX to: {pptx_path}")
    prs.save(pptx_path)
    print(f"PPTX successfully generated ({len(prs.slides)} slides).")

    # Export to PDF via PowerPoint COM Automation
    print(f"\nExporting to PDF: {pdf_path}")
    ps_cmd = f"""
    $pptApp = New-Object -ComObject PowerPoint.Application
    $pres = $pptApp.Presentations.Open('{pptx_path}', 1, 0, 0)
    $pres.SaveAs('{pdf_path}', 32)
    $pres.Close()
    $pptApp.Quit()
    """
    
    ps_script = os.path.join(out_dir, "export_pdf.ps1")
    with open(ps_script, "w", encoding="utf-8") as f:
        f.write(ps_cmd)
        
    ret = os.system(f'powershell -ExecutionPolicy Bypass -File "{ps_script}"')
    if ret == 0 and os.path.exists(pdf_path):
        print(f"PDF successfully exported via PowerPoint COM! Size: {os.path.getsize(pdf_path):,} bytes")
    else:
        print(f"Warning: PDF export returned code {ret}")

    print("=" * 60)
    print("Completed successfully!")
    print(f"PPTX: {pptx_path}")
    print(f"PDF:  {pdf_path}")
    print("=" * 60)

if __name__ == "__main__":
    main()
