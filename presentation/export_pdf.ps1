
    $pptApp = New-Object -ComObject PowerPoint.Application
    $pres = $pptApp.Presentations.Open('E:\Project Android Studio\SisaSayang\presentation\SisaSayang_Presentation.pptx', 1, 0, 0)
    $pres.SaveAs('E:\Project Android Studio\SisaSayang\presentation\SisaSayang_Presentation.pdf', 32)
    $pres.Close()
    $pptApp.Quit()
    