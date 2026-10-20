#!/usr/bin/env python3
import os
from PIL import Image, ImageDraw, ImageFilter

def create_phone_mockup(screenshot_path, output_path, is_hero=False, corner_radius_screen=48, corner_radius_bezel=64, bezel_width=24):
    """
    Takes an Android screenshot, crops if needed, applies silky antialiased rounded corners,
    and wraps it in a sleek Android phone chassis with subtle edge stroke and punch-hole camera.
    Output is an RGBA PNG with 100% transparent background outside the phone body.
    """
    # 1. Load screenshot
    im = Image.open(screenshot_path).convert("RGBA")
    
    # Ensure it's cropped from iOS status bar (0..115) and home indicator (2360..2424) if original 1080x2424
    if im.size == (1080, 2424):
        im = im.crop((0, 115, 1080, 2360))
    elif im.size == (1080, 2245):
        pass # Already cropped
        
    sw, sh = im.size # 1080, 2245
    
    # 2. Apply rounded corners to screenshot with 4x supersampling for ultra-smooth antialiasing
    scale = 4
    mask_large = Image.new("L", (sw * scale, sh * scale), 0)
    draw_large = ImageDraw.Draw(mask_large)
    draw_large.rounded_rectangle(
        (0, 0, sw * scale, sh * scale),
        radius=corner_radius_screen * scale,
        fill=255
    )
    mask = mask_large.resize((sw, sh), Image.Resampling.LANCZOS)
    im.putalpha(mask)
    
    # 3. Create Phone Chassis (Bezel)
    # Total phone dimensions
    pw = sw + (bezel_width * 2)
    ph = sh + (bezel_width * 2)
    
    phone_large = Image.new("RGBA", (pw * scale, ph * scale), (0, 0, 0, 0))
    pdraw_large = ImageDraw.Draw(phone_large)
    
    # Body color: Crisp White/Slate with elegant outline
    body_fill = (255, 255, 255, 255)
    border_color = (110, 170, 120, 255) if is_hero else (200, 190, 175, 255)
    border_thickness = 4 * scale if is_hero else 3 * scale
    
    # Draw outer phone chassis
    pdraw_large.rounded_rectangle(
        (0, 0, pw * scale, ph * scale),
        radius=corner_radius_bezel * scale,
        fill=body_fill,
        outline=border_color,
        width=border_thickness
    )
    
    # Camera punch hole (subtle top center dot, 12px radius)
    cam_r = 10 * scale
    cam_x = (pw * scale) // 2
    cam_y = (bezel_width // 2) * scale
    pdraw_large.ellipse(
        (cam_x - cam_r, cam_y - cam_r, cam_x + cam_r, cam_y + cam_r),
        fill=(50, 65, 55, 220)
    )
    
    phone = phone_large.resize((pw, ph), Image.Resampling.LANCZOS)
    
    # 4. Paste screen into phone chassis
    phone.paste(im, (bezel_width, bezel_width), im)
    
    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    phone.save(output_path, "PNG")
    print(f"Created phone mockup: {output_path} (size={phone.size})")
    return phone

if __name__ == "__main__":
    assets = [
        ("screen_home.png", True),
        ("screen_inventory.png", True),
        ("screen_rescue_dialog.png", False),
        ("screen_history.png", False),
    ]
    for a, hero in assets:
        in_p = os.path.join(r"E:\Project Android Studio\SisaSayang\presentation\assets\cropped", a)
        out_p = os.path.join(r"E:\Project Android Studio\SisaSayang\presentation\assets\mockups", a)
        create_phone_mockup(in_p, out_p, is_hero=hero)
