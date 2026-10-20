// src/Root.tsx — Remotion Composition Root for SisaSayang Promo Video
import { Composition } from "remotion";
import { SisaSayangPromo } from "./SisaSayangPromo";

export const RemotionRoot: React.FC = () => {
  return (
    <Composition
      id="SisaSayangPromo"
      component={SisaSayangPromo}
      durationInFrames={990} // 33 seconds @ 30fps
      fps={30}
      width={1920}
      height={1080}
    />
  );
};
