from pptx import Presentation
from pptx.enum.shapes import MSO_SHAPE_TYPE

prs = Presentation(r'E:\Project Android Studio\SisaSayang\presentation\SisaSayang_Presentation_Final.pptx')
for idx, slide in enumerate(prs.slides, 1):
    pics = [s for s in slide.shapes if s.shape_type == MSO_SHAPE_TYPE.PICTURE]
    print(f"Slide {idx}: {len(slide.shapes)} shapes total, {len(pics)} pictures:")
    for p in pics:
        print(f"   - Picture: name='{p.name}', left={p.left.inches:.2f}\", top={p.top.inches:.2f}\", w={p.width.inches:.2f}\", h={p.height.inches:.2f}\"")
