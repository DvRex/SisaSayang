#!/usr/bin/env python3
import os
import subprocess
from PIL import Image

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
LOGO_DIR = os.path.join(BASE_DIR, "logo")
os.makedirs(LOGO_DIR, exist_ok=True)

CHROME_PATH = r"C:\Program Files\Google\Chrome\Application\chrome.exe"

SVG_BADGE = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120" width="1024" height="1024">
  <!-- Outer soft badge background -->
  <path fill="#E8F4EB" d="M60 8 C88.7 8 112 31.3 112 60 C112 88.7 88.7 112 60 112 C31.3 112 8 88.7 8 60 C8 31.3 31.3 8 60 8 Z" />

  <!-- Delicate badge outline -->
  <path fill="none" stroke="#6EAA78" stroke-width="2.5" stroke-linecap="round" d="M60 10 C87.6 10 110 32.4 110 60 C110 87.6 87.6 110 60 110 C32.4 110 10 87.6 10 60 C10 32.4 32.4 10 60 10 Z" />

  <!-- Inner bowl / cooking pot body -->
  <path fill="#6EAA78" d="M32 60 C32 77 44.5 91 60 91 C75.5 91 88 77 88 60 L32 60 Z" />

  <!-- Pot rim -->
  <path fill="#4A7D53" d="M28 55 C28 53.3 29.3 52 31 52 L89 52 C90.7 52 92 53.3 92 55 C92 56.7 90.7 58 89 58 L31 58 C29.3 58 28 56.7 28 55 Z" />

  <!-- Pot handles -->
  <path fill="none" stroke="#4A7D53" stroke-width="3.5" stroke-linecap="round" d="M28 62 C22 62 22 70 28 70" />
  <path fill="none" stroke="#4A7D53" stroke-width="3.5" stroke-linecap="round" d="M92 62 C98 62 98 70 92 70" />

  <!-- Fresh plant sprout rising from pot -->
  <!-- Left Leaf -->
  <path fill="#8EC497" d="M59 48 C50 47 44 38 47 30 C54 30 60 37 59 48 Z" />
  <!-- Right Leaf -->
  <path fill="#6EAA78" d="M61 46 C69 44 74 35 70 28 C64 28 59 36 61 46 Z" />
  <!-- Stem -->
  <path fill="none" stroke="#4A7D53" stroke-width="2.8" stroke-linecap="round" d="M60 52 C60 45 60 38 60 32" />

  <!-- Warm heart / love sticker accent (Sayang) -->
  <path fill="#F47C68" d="M60 78 C59 78 48 71 48 65 C48 61.7 50.7 59 54 59 C56.5 59 58.7 60.5 60 62 C61.3 60.5 63.5 59 66 59 C69.3 59 72 61.7 72 65 C72 71 61 78 60 78 Z" />

  <!-- Playful Sparkle / Star top right (Butter Yellow) -->
  <path fill="#FFD972" d="M88 32 L90 26 L96 24 L90 22 L88 16 L86 22 L80 24 L86 26 Z" />

  <!-- Playful Sparkle top left small -->
  <path fill="#FFD972" d="M30 38 L31.5 33.5 L36 32 L31.5 30.5 L30 26 L28.5 30.5 L24 32 L28.5 33.5 Z" />
</svg>"""

SVG_NO_BADGE = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120" width="1024" height="1024">
  <!-- Inner bowl / cooking pot body -->
  <path fill="#6EAA78" d="M32 60 C32 77 44.5 91 60 91 C75.5 91 88 77 88 60 L32 60 Z" />

  <!-- Pot rim -->
  <path fill="#4A7D53" d="M28 55 C28 53.3 29.3 52 31 52 L89 52 C90.7 52 92 53.3 92 55 C92 56.7 90.7 58 89 58 L31 58 C29.3 58 28 56.7 28 55 Z" />

  <!-- Pot handles -->
  <path fill="none" stroke="#4A7D53" stroke-width="3.5" stroke-linecap="round" d="M28 62 C22 62 22 70 28 70" />
  <path fill="none" stroke="#4A7D53" stroke-width="3.5" stroke-linecap="round" d="M92 62 C98 62 98 70 92 70" />

  <!-- Fresh plant sprout rising from pot -->
  <!-- Left Leaf -->
  <path fill="#8EC497" d="M59 48 C50 47 44 38 47 30 C54 30 60 37 59 48 Z" />
  <!-- Right Leaf -->
  <path fill="#6EAA78" d="M61 46 C69 44 74 35 70 28 C64 28 59 36 61 46 Z" />
  <!-- Stem -->
  <path fill="none" stroke="#4A7D53" stroke-width="2.8" stroke-linecap="round" d="M60 52 C60 45 60 38 60 32" />

  <!-- Warm heart / love sticker accent (Sayang) -->
  <path fill="#F47C68" d="M60 78 C59 78 48 71 48 65 C48 61.7 50.7 59 54 59 C56.5 59 58.7 60.5 60 62 C61.3 60.5 63.5 59 66 59 C69.3 59 72 61.7 72 65 C72 71 61 78 60 78 Z" />

  <!-- Playful Sparkle / Star top right (Butter Yellow) -->
  <path fill="#FFD972" d="M88 32 L90 26 L96 24 L90 22 L88 16 L86 22 L80 24 L86 26 Z" />

  <!-- Playful Sparkle top left small -->
  <path fill="#FFD972" d="M30 38 L31.5 33.5 L36 32 L31.5 30.5 L30 26 L28.5 30.5 L24 32 L28.5 33.5 Z" />
</svg>"""

def render_svg_to_png(svg_str, output_png, width=1024, height=1024, bg_color="transparent"):
    html_file = os.path.join(LOGO_DIR, "_temp.html")
    html_content = f"""<!DOCTYPE html>
<html>
<head>
<style>
  * {{ margin: 0; padding: 0; box-sizing: border-box; }}
  html, body {{
    width: {width}px;
    height: {height}px;
    background: {bg_color};
    overflow: hidden;
    display: flex;
    align-items: center;
    justify-content: center;
  }}
  svg {{
    width: {width}px;
    height: {height}px;
  }}
</style>
</head>
<body>
{svg_str}
</body>
</html>"""
    with open(html_file, "w", encoding="utf-8") as f:
        f.write(html_content)

    cmd = [
        CHROME_PATH,
        "--headless",
        "--disable-gpu",
        "--default-background-color=00000000" if bg_color == "transparent" else f"--default-background-color={bg_color.lstrip('#')}",
        f"--screenshot={output_png}",
        f"--window-size={width},{height}",
        html_file
    ]
    subprocess.run(cmd, check=True)
    if os.path.exists(html_file):
        os.remove(html_file)
    print(f"Rendered: {output_png} ({width}x{height})")

def main():
    print("=== Generating SisaSayang Logos (PNG & JPG) ===")

    # 1. Official SisaSayang Logo with Badge (1024x1024 PNG Transparent)
    p1 = os.path.join(LOGO_DIR, "sisasayang_logo_badge_1024.png")
    render_svg_to_png(SVG_BADGE, p1, 1024, 1024, "transparent")

    # 2. 512x512 PNG Transparent
    p2 = os.path.join(LOGO_DIR, "sisasayang_logo_badge_512.png")
    render_svg_to_png(SVG_BADGE, p2, 512, 512, "transparent")

    # 3. 256x256 PNG Transparent
    p3 = os.path.join(LOGO_DIR, "sisasayang_logo_badge_256.png")
    render_svg_to_png(SVG_BADGE, p3, 256, 256, "transparent")

    # 4. Standard name: sisasayang_logo.png (1024x1024 Transparent)
    p_std = os.path.join(LOGO_DIR, "sisasayang_logo.png")
    render_svg_to_png(SVG_BADGE, p_std, 1024, 1024, "transparent")

    # 5. Logo without badge (Just cooking pot, sprout, heart, stars)
    p_nobadge = os.path.join(LOGO_DIR, "sisasayang_logo_symbol_only.png")
    render_svg_to_png(SVG_NO_BADGE, p_nobadge, 1024, 1024, "transparent")

    # 6. JPG Versions (High quality on white background & warm cream background)
    im_badge = Image.open(p1).convert("RGBA")
    
    # JPG on Pure White
    jpg_white = Image.new("RGB", (1024, 1024), (255, 255, 255))
    jpg_white.paste(im_badge, (0, 0), im_badge)
    j1 = os.path.join(LOGO_DIR, "sisasayang_logo_badge_white_bg.jpg")
    jpg_white.save(j1, "JPEG", quality=95)
    print(f"Saved JPG (White BG): {j1}")

    # Standard name: sisasayang_logo.jpg
    j_std = os.path.join(LOGO_DIR, "sisasayang_logo.jpg")
    jpg_white.save(j_std, "JPEG", quality=95)
    print(f"Saved JPG (Standard): {j_std}")

    # JPG on Brand Warm Cream (#FFF9EF)
    jpg_cream = Image.new("RGB", (1024, 1024), (255, 249, 239))
    jpg_cream.paste(im_badge, (0, 0), im_badge)
    j2 = os.path.join(LOGO_DIR, "sisasayang_logo_badge_cream_bg.jpg")
    jpg_cream.save(j2, "JPEG", quality=95)
    print(f"Saved JPG (Cream BG): {j2}")

    # Also copy to presentation/assets/ for convenience
    pres_assets_logo = os.path.join(BASE_DIR, "presentation", "assets", "sisasayang_logo.png")
    im_badge.save(pres_assets_logo, "PNG")
    print(f"Copied to presentation assets: {pres_assets_logo}")

    print("\n=== All logo formats (PNG & JPG) generated successfully! ===")

if __name__ == "__main__":
    main()
