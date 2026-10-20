$pptApp = New-Object -ComObject PowerPoint.Application
$pres = $pptApp.Presentations.Open('E:\Project Android Studio\SisaSayang\presentation\SisaSayang_Presentation_Animated.pptx', 1, 0, 0)
for ($i = 1; $i -le $pres.Slides.Count; $i++) {
    $slide = $pres.Slides.Item($i)
    $outPath = "E:\Project Android Studio\SisaSayang\presentation\slide_previews\slide_$i.png"
    $slide.Export($outPath, "PNG", 1920, 1080)
}
$pres.Close()
$pptApp.Quit()
Write-Host "All 7 previews successfully exported from Animated PPTX!"
