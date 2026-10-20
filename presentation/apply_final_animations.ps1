# PowerPoint COM Final Animation & Verification Script
# Applies native slide transitions and entrance animations to SisaSayang_Presentation_Final.pptx
# and exports the presentation to SisaSayang_Presentation_Final.pdf

$ErrorActionPreference = "Stop"

$dir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$pptxPath = Join-Path $dir "SisaSayang_Presentation_Final.pptx"
$pdfPath = Join-Path $dir "SisaSayang_Presentation_Final.pdf"

Write-Output "Opening PowerPoint COM Application..."
$pptApp = New-Object -ComObject PowerPoint.Application
$pptApp.Visible = [Microsoft.Office.Core.MsoTriState]::msoTrue

Write-Output "Opening presentation: $pptxPath"
$pres = $pptApp.Presentations.Open($pptxPath)

# Helper function to find a shape by name on a slide
function Get-SlideShape($slide, $name) {
    for ($i = 1; $i -le $slide.Shapes.Count; $i++) {
        $s = $slide.Shapes.Item($i)
        if ($s.Name -eq $name) {
            return $s
        }
    }
    return $null
}

# Helper function to add entrance effect
function Add-Anim($slide, $shapeName, $effectType, $triggerType, $duration) {
    $s = Get-SlideShape $slide $shapeName
    if ($s -ne $null) {
        $eff = $slide.TimeLine.MainSequence.AddEffect($s, $effectType, 0, $triggerType)
        $eff.Timing.Duration = $duration
        return $eff
    } else {
        Write-Warning "Shape not found: $shapeName on slide $($slide.SlideIndex)"
        return $null
    }
}

# Constants
$msoAnimEffectFade = 10
$msoAnimEffectAscend = 39     # Float In
$msoAnimTriggerOnClick = 1
$msoAnimTriggerWithPrevious = 2
$msoAnimTriggerAfterPrevious = 3
$ppEffectFadeSmoothly = 3849  # Office 365 smooth fade

Write-Output "Configuring slide transitions..."
for ($i = 1; $i -le $pres.Slides.Count; $i++) {
    $sl = $pres.Slides.Item($i)
    $sl.SlideShowTransition.EntryEffect = $ppEffectFadeSmoothly
    $sl.SlideShowTransition.Duration = 0.6
    $sl.SlideShowTransition.AdvanceOnClick = [Microsoft.Office.Core.MsoTriState]::msoTrue
    $sl.SlideShowTransition.AdvanceOnTime = [Microsoft.Office.Core.MsoTriState]::msoFalse
}

# ----------------------------------------------------
# SLIDE 1: COVER
# ----------------------------------------------------
Write-Output "Animating Slide 1 (Cover)..."
$s1 = $pres.Slides.Item(1)
Add-Anim $s1 "s1_logo" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s1 "s1_badge" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s1 "s1_title_box" $msoAnimEffectAscend $msoAnimTriggerAfterPrevious 0.6 | Out-Null

# Click 1: Project Focus Card
Add-Anim $s1 "s1_focus_card" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null

# Click 2: Phone Mockup
Add-Anim $s1 "s1_phone_frame" $msoAnimEffectAscend $msoAnimTriggerOnClick 0.6 | Out-Null
Add-Anim $s1 "s1_phone_img" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.6 | Out-Null
Add-Anim $s1 "s1_phone_lbl" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.6 | Out-Null

# ----------------------------------------------------
# SLIDE 2: IDE DAN TUJUAN
# ----------------------------------------------------
Write-Output "Animating Slide 2 (Ide & Tujuan)..."
$s2 = $pres.Slides.Item(2)
# Click 1: Masalah
Add-Anim $s2 "s2_c1_bg" $msoAnimEffectAscend $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s2 "s2_c1_badge" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s2 "s2_c1_txt" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 2: Solusi
Add-Anim $s2 "s2_c2_bg" $msoAnimEffectAscend $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s2 "s2_c2_badge" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s2 "s2_c2_txt" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 3: Tujuan
Add-Anim $s2 "s2_c3_bg" $msoAnimEffectAscend $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s2 "s2_c3_badge" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s2 "s2_c3_txt" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# ----------------------------------------------------
# SLIDE 3: FITUR UTAMA
# ----------------------------------------------------
Write-Output "Animating Slide 3 (Fitur Utama)..."
$s3 = $pres.Slides.Item(3)
# Click 1: Beranda
Add-Anim $s3 "s3_c1_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s3 "s3_c1_num" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s3 "s3_c1_badge" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s3 "s3_c1_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 2: Inventaris
Add-Anim $s3 "s3_c2_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s3 "s3_c2_num" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s3 "s3_c2_badge" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s3 "s3_c2_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 3: Rescue Meal
Add-Anim $s3 "s3_c3_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s3 "s3_c3_num" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s3 "s3_c3_badge" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s3 "s3_c3_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 4: Buku Riwayat
Add-Anim $s3 "s3_c4_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s3 "s3_c4_num" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s3 "s3_c4_badge" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s3 "s3_c4_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# ----------------------------------------------------
# SLIDE 4: DESAIN TAMPILAN ASLI
# ----------------------------------------------------
Write-Output "Animating Slide 4 (Desain Tampilan Asli - Hero & Supporting)..."
$s4 = $pres.Slides.Item(4)
# Click 1: Primary Header & Hero Mockup 1 Beranda
Add-Anim $s4 "s4_lbl_pri" $msoAnimEffectFade $msoAnimTriggerOnClick 0.4 | Out-Null
Add-Anim $s4 "s4_c1_frame" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s4 "s4_c1_img" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s4 "s4_c1_lbl" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 2: Hero Mockup 2 Inventaris
Add-Anim $s4 "s4_c2_frame" $msoAnimEffectAscend $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s4 "s4_c2_img" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s4 "s4_c2_lbl" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 3: Supporting Header & Supporting Mockup 3 Rescue Meal
Add-Anim $s4 "s4_lbl_sup" $msoAnimEffectFade $msoAnimTriggerOnClick 0.4 | Out-Null
Add-Anim $s4 "s4_c3_frame" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s4 "s4_c3_img" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s4 "s4_c3_lbl" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 4: Supporting Mockup 4 Riwayat
Add-Anim $s4 "s4_c4_frame" $msoAnimEffectAscend $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s4 "s4_c4_img" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s4 "s4_c4_lbl" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# ----------------------------------------------------
# SLIDE 5: ALUR PENGGUNAAN
# ----------------------------------------------------
Write-Output "Animating Slide 5 (Alur Penggunaan)..."
$s5 = $pres.Slides.Item(5)
# Click 1: Langkah 1
Add-Anim $s5 "s5_c1_bg" $msoAnimEffectAscend $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s5 "s5_c1_badge" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s5 "s5_c1_txt" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 2: Panah 1 + Langkah 2
Add-Anim $s5 "s5_arr1" $msoAnimEffectFade $msoAnimTriggerOnClick 0.3 | Out-Null
Add-Anim $s5 "s5_c2_bg" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s5 "s5_c2_badge" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s5 "s5_c2_txt" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 3: Panah 2 + Langkah 3
Add-Anim $s5 "s5_arr2" $msoAnimEffectFade $msoAnimTriggerOnClick 0.3 | Out-Null
Add-Anim $s5 "s5_c3_bg" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s5 "s5_c3_badge" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s5 "s5_c3_txt" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 4: Panah 3 + Langkah 4
Add-Anim $s5 "s5_arr3" $msoAnimEffectFade $msoAnimTriggerOnClick 0.3 | Out-Null
Add-Anim $s5 "s5_c4_bg" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s5 "s5_c4_badge" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s5 "s5_c4_txt" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 5: Bottom Summary Card
Add-Anim $s5 "s5_sum_card" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null

# ----------------------------------------------------
# SLIDE 6: DATABASE LOKAL
# ----------------------------------------------------
Write-Output "Animating Slide 6 (Database Lokal Android)..."
$s6 = $pres.Slides.Item(6)
# Click 1: Blok 1 UI
Add-Anim $s6 "s6_b1_box" $msoAnimEffectAscend $msoAnimTriggerOnClick 0.5 | Out-Null

# Click 2: Panah 1 + Blok 2 Pengelola
Add-Anim $s6 "s6_flow_arr1" $msoAnimEffectFade $msoAnimTriggerOnClick 0.3 | Out-Null
Add-Anim $s6 "s6_b2_box" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 3: Panah 2 + Blok 3 Database
Add-Anim $s6 "s6_flow_arr2" $msoAnimEffectFade $msoAnimTriggerOnClick 0.3 | Out-Null
Add-Anim $s6 "s6_b3_box" $msoAnimEffectAscend $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 4: Detail 1 (Penyimpanan di Perangkat)
Add-Anim $s6 "s6_c1_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s6 "s6_c1_badge" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s6 "s6_c1_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 5: Detail 2 (Pembaruan Langsung)
Add-Anim $s6 "s6_c2_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s6 "s6_c2_badge" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s6 "s6_c2_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 6: Detail 3 (Data Tetap Tersimpan)
Add-Anim $s6 "s6_c3_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s6 "s6_c3_badge" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s6 "s6_c3_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# ----------------------------------------------------
# SLIDE 7: KESIMPULAN & PENUTUP
# ----------------------------------------------------
Write-Output "Animating Slide 7 (Kesimpulan & Penutup)..."
$s7 = $pres.Slides.Item(7)
# Click 1: Kesimpulan 1
Add-Anim $s7 "s7_c1_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s7 "s7_c1_num" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s7 "s7_c1_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 2: Kesimpulan 2
Add-Anim $s7 "s7_c2_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s7 "s7_c2_num" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s7 "s7_c2_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 3: Kesimpulan 3
Add-Anim $s7 "s7_c3_bg" $msoAnimEffectFade $msoAnimTriggerOnClick 0.5 | Out-Null
Add-Anim $s7 "s7_c3_num" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null
Add-Anim $s7 "s7_c3_txt" $msoAnimEffectFade $msoAnimTriggerWithPrevious 0.5 | Out-Null

# Click 4: Callout Terima Kasih & Q&A
Add-Anim $s7 "s7_qa_card" $msoAnimEffectAscend $msoAnimTriggerOnClick 0.6 | Out-Null

# ----------------------------------------------------
# SAVE & EXPORT
# ----------------------------------------------------
Write-Output "Saving final presentation to: $pptxPath"
$pres.Save()

Write-Output "Exporting to PDF: $pdfPath"
$pres.SaveAs($pdfPath, 32) # 32 = ppSaveAsPDF

Write-Output "Exporting slide preview PNGs..."
$prevDir = Join-Path $dir "slide_previews"
if (!(Test-Path $prevDir)) { New-Item -ItemType Directory -Path $prevDir | Out-Null }
for ($i = 1; $i -le $pres.Slides.Count; $i++) {
    $sl = $pres.Slides.Item($i)
    $outPng = Join-Path $prevDir "slide_final_$i.png"
    $sl.Export($outPng, "PNG", 1920, 1080)
}

# ----------------------------------------------------
# VALIDATION: RUN SLIDESHOW TEST ON POWERPOINT DESKTOP
# ----------------------------------------------------
Write-Output "Testing slideshow playback engine on PowerPoint desktop..."
try {
    $ssWin = $pres.SlideShowSettings.Run()
    Start-Sleep -Milliseconds 800
    if ($ssWin -ne $null) {
        Write-Output "Slideshow playback engine initialized successfully (Active: $($ssWin.IsActive))"
        $ssWin.View.Exit()
    }
} catch {
    Write-Warning "Slideshow window test note: $($_.Exception.Message)"
}

Write-Output "Closing presentation and quitting PowerPoint..."
$pres.Close()
$pptApp.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($pptApp) | Out-Null

Write-Output "SUCCESS: Final presentation, animations, PDF, and previews generated successfully!"
