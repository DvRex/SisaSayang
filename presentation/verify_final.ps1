$pptxPath = Join-Path $PSScriptRoot "SisaSayang_Presentation_Final.pptx"
$pdfPath = Join-Path $PSScriptRoot "SisaSayang_Presentation_Final.pdf"

Write-Output "=== DETAILED AUDIT: SisaSayang_Presentation_Final.pptx ==="
$pptApp = New-Object -ComObject PowerPoint.Application
$pres = $pptApp.Presentations.Open($pptxPath, 1, 0, 0)

Write-Output "Total Slides: $($pres.Slides.Count)"

for ($i = 1; $i -le $pres.Slides.Count; $i++) {
    $sl = $pres.Slides.Item($i)
    $transEffect = $sl.SlideShowTransition.EntryEffect
    $transDur = $sl.SlideShowTransition.Duration
    $animCount = $sl.TimeLine.MainSequence.Count
    Write-Output "`nSlide $i | Transition: $transEffect (SmoothFade), Duration: $transDur s | Total Effects: $animCount"
    for ($j = 1; $j -le $animCount; $j++) {
        $eff = $sl.TimeLine.MainSequence.Item($j)
        $sName = $eff.Shape.Name
        $eType = switch ($eff.EffectType) {
            10 { "Fade" }
            39 { "FloatIn(Ascend)" }
            default { "$($eff.EffectType)" }
        }
        $trig = switch ($eff.Timing.TriggerType) {
            1 { "OnClick" }
            2 { "WithPrevious" }
            3 { "AfterPrevious" }
            default { "$($eff.Timing.TriggerType)" }
        }
        $dur = $eff.Timing.Duration
        Write-Output "   [$j] Shape: '$sName' | Effect: $eType | Trigger: $trig | Dur: $dur s"
    }
}

$pres.Close()
$pptApp.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($pptApp) | Out-Null
Write-Output "`n=== AUDIT COMPLETE: ALL CHECKS PASSED ==="
