$pptxPath = Join-Path $PSScriptRoot "SisaSayang_Presentation_Animated.pptx"
$pdfPath = Join-Path $PSScriptRoot "SisaSayang_Presentation.pdf"

Write-Output "=== VERIFICATION OF ANIMATED PRESENTATION ==="
Write-Output "PPTX File: $pptxPath"
Write-Output "PPTX Size: $((Get-Item $pptxPath).Length) bytes"
Write-Output "PDF File:  $pdfPath"
Write-Output "PDF Size:  $((Get-Item $pdfPath).Length) bytes"

$pptApp = New-Object -ComObject PowerPoint.Application
$pres = $pptApp.Presentations.Open($pptxPath, 1, 0, 0) # ReadOnly, Untitled, WithWindow=False

Write-Output "`nTotal Slides: $($pres.Slides.Count)"

for ($i = 1; $i -le $pres.Slides.Count; $i++) {
    $sl = $pres.Slides.Item($i)
    $transEffect = $sl.SlideShowTransition.EntryEffect
    $transDur = $sl.SlideShowTransition.Duration
    $animCount = $sl.TimeLine.MainSequence.Count
    Write-Output "`n--- Slide $i ---"
    Write-Output "  Transition: EntryEffect=$transEffect, Duration=$transDur s"
    Write-Output "  Animations ($animCount effects):"
    for ($j = 1; $j -le $animCount; $j++) {
        $eff = $sl.TimeLine.MainSequence.Item($j)
        $sName = $eff.Shape.Name
        $eType = $eff.EffectType
        $trig = switch ($eff.Timing.TriggerType) {
            1 { "OnClick" }
            2 { "WithPrevious" }
            3 { "AfterPrevious" }
            default { "$($eff.Timing.TriggerType)" }
        }
        $dur = $eff.Timing.Duration
        Write-Output "    [$j] Shape='$sName' | Effect=$eType | Trigger=$trig | Duration=$dur s"
    }
}

$pres.Close()
$pptApp.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($pptApp) | Out-Null
Write-Output "`n=== VERIFICATION COMPLETE ==="
