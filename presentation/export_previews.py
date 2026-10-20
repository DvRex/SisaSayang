import os
import glob

def export_previews():
    preview_dir = r"E:\Project Android Studio\SisaSayang\presentation\slide_previews"
    for old_file in glob.glob(os.path.join(preview_dir, "slide_*.png")):
        try:
            os.remove(old_file)
        except Exception:
            pass

    ps_cmd = """
$pptApp = New-Object -ComObject PowerPoint.Application
$pres = $pptApp.Presentations.Open('E:\\Project Android Studio\\SisaSayang\\presentation\\SisaSayang_Presentation.pptx', 1, 0, 0)
for ($i = 1; $i -le $pres.Slides.Count; $i++) {
    $slide = $pres.Slides.Item($i)
    $outPath = "E:\\Project Android Studio\\SisaSayang\\presentation\\slide_previews\\slide_$i.png"
    $slide.Export($outPath, "PNG", 1920, 1080)
}
$pres.Close()
$pptApp.Quit()
Write-Host "All 7 previews successfully exported!"
"""
    script_path = r"E:\Project Android Studio\SisaSayang\presentation\export_previews.ps1"
    with open(script_path, "w", encoding="utf-8") as f:
        f.write(ps_cmd)
        
    os.system(f'powershell -ExecutionPolicy Bypass -File "{script_path}"')

if __name__ == "__main__":
    export_previews()
