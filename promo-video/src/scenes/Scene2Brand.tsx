// src/scenes/Scene2Brand.tsx — Scene 2: Brand Reveal
import React from "react";
import {
  AbsoluteFill,
  useCurrentFrame,
  useVideoConfig,
  interpolate,
  spring,
  Easing,
} from "remotion";
import {
  SisaSayangLogo,
  TomatoSticker,
  CarrotSticker,
  EggSticker,
  RiceSticker,
  MushroomSticker,
  SpinachSticker,
  SparkleSticker,
} from "../components/SvgIllustrations";
import { colors } from "../design-tokens";

const WORDMARK = "SisaSayang";

export const Scene2Brand: React.FC = () => {
  const frame = useCurrentFrame();
  const { fps } = useVideoConfig();

  // Background crossfade from cream to deep olive (Frame 0 - 20)
  const bgProgress = interpolate(frame, [0, 20], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.16, 1, 0.3, 1),
  });

  // Scene exit transition (Frame 150 - 180)
  const exitProgress = interpolate(frame, [150, 180], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.4, 0, 0.2, 1),
  });
  const sceneScale = interpolate(exitProgress, [0, 1], [1, 0.95]);
  const sceneOpacity = interpolate(exitProgress, [0, 1], [1, 0]);

  // Logo Spring entrance (Frame 15 - 50) with elastic overshoot
  const logoSpring = spring({
    frame: frame - 15,
    fps,
    config: { damping: 11, mass: 0.65, stiffness: 105 },
  });

  // Logo Halo pulse ring (Frame 25 - 65, repeating pulse afterwards)
  const haloScale = interpolate(
    frame,
    [25, 60],
    [0.6, 1.4],
    { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: Easing.out(Easing.ease) }
  );
  const haloOpacity = interpolate(
    frame,
    [25, 45, 65],
    [0, 0.45, 0.2],
    { extrapolateLeft: "clamp", extrapolateRight: "clamp" }
  );
  const haloBreath = 1 + Math.sin(frame / 15) * 0.05;

  // Orbiting food stickers (6 stickers, starting frame 30 with 6-frame stagger)
  const orbitRadius = 290;
  const stickers = [
    { Comp: TomatoSticker, angle: -60, delay: 30, size: 76 },
    { Comp: CarrotSticker, angle: 0, delay: 36, size: 78 },
    { Comp: EggSticker, angle: 60, delay: 42, size: 74 },
    { Comp: RiceSticker, angle: 120, delay: 48, size: 80 },
    { Comp: MushroomSticker, angle: 180, delay: 54, size: 72 },
    { Comp: SpinachSticker, angle: 240, delay: 60, size: 76 },
  ];

  // Butter Yellow divider line (Frame 70 - 95)
  const dividerSpring = spring({
    frame: frame - 70,
    fps,
    config: { damping: 14, mass: 0.6, stiffness: 90 },
  });

  // Tagline Entrance (Frame 80 - 110)
  const taglineSpring = spring({
    frame: frame - 80,
    fps,
    config: { damping: 14, mass: 0.65, stiffness: 85 },
  });
  const taglineY = interpolate(taglineSpring, [0, 1], [24, 0]);
  const taglineOpacity = interpolate(frame, [80, 100], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Sparkles
  const sp1 = spring({ frame: frame - 40, fps, config: { damping: 10, mass: 0.5 } });
  const sp2 = spring({ frame: frame - 55, fps, config: { damping: 10, mass: 0.5 } });
  const sp3 = spring({ frame: frame - 70, fps, config: { damping: 10, mass: 0.5 } });
  const sp4 = spring({ frame: frame - 85, fps, config: { damping: 10, mass: 0.5 } });

  return (
    <AbsoluteFill
      style={{
        backgroundColor: colors.deepOlive,
        opacity: sceneOpacity,
        transform: `scale(${sceneScale})`,
        overflow: "hidden",
        fontFamily: "'Nunito', sans-serif",
      }}
    >
      <style>
        {`@import url('https://fonts.googleapis.com/css2?family=Nunito:wght@300;400;500;600;700;800;900&display=swap');`}
      </style>

      {/* Crossfade background layer */}
      <div
        style={{
          position: "absolute",
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          backgroundColor: colors.warmCream,
          opacity: 1 - bgProgress,
          pointerEvents: "none",
        }}
      />

      {/* Subtle radial glow in background */}
      <div
        style={{
          position: "absolute",
          left: "50%",
          top: "42%",
          transform: "translate(-50%, -50%)",
          width: 900,
          height: 900,
          borderRadius: "50%",
          background: `radial-gradient(circle, rgba(110, 170, 120, 0.22) 0%, rgba(41, 61, 50, 0) 70%)`,
          pointerEvents: "none",
        }}
      />

      {/* Decorative Sparkles */}
      <div
        style={{
          position: "absolute",
          top: 160,
          left: 420,
          transform: `scale(${sp1}) rotate(${frame * 1.2}deg)`,
          opacity: sp1,
        }}
      >
        <SparkleSticker size={46} color={colors.butterYellow} />
      </div>

      <div
        style={{
          position: "absolute",
          top: 210,
          right: 440,
          transform: `scale(${sp2}) rotate(${-frame * 1.1}deg)`,
          opacity: sp2,
        }}
      >
        <SparkleSticker size={42} color={colors.freshGreenLight} />
      </div>

      <div
        style={{
          position: "absolute",
          bottom: 220,
          left: 360,
          transform: `scale(${sp3}) rotate(${frame}deg)`,
          opacity: sp3,
        }}
      >
        <SparkleSticker size={38} color={colors.tomatoCoral} />
      </div>

      <div
        style={{
          position: "absolute",
          bottom: 240,
          right: 390,
          transform: `scale(${sp4}) rotate(${-frame * 0.9}deg)`,
          opacity: sp4,
        }}
      >
        <SparkleSticker size={40} color={colors.butterYellow} />
      </div>

      {/* Center Stage: Logo, Halo, Orbiters, Typography */}
      <div
        style={{
          position: "absolute",
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          display: "flex",
          flexDirection: "column",
          alignItems: "center",
          justifyContent: "center",
          paddingBottom: 40,
        }}
      >
        {/* Logo and Orbit Container */}
        <div
          style={{
            position: "relative",
            width: 320,
            height: 320,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
          }}
        >
          {/* Glowing Halo Ring */}
          <div
            style={{
              position: "absolute",
              width: 260,
              height: 260,
              borderRadius: "50%",
              border: `3px solid ${colors.freshGreenLight}`,
              backgroundColor: "rgba(110, 170, 120, 0.16)",
              transform: `scale(${haloScale * haloBreath})`,
              opacity: haloOpacity,
              boxShadow: `0 0 50px rgba(110, 170, 120, 0.45)`,
              pointerEvents: "none",
            }}
          />

          {/* SisaSayang Brand Logo */}
          <div
            style={{
              transform: `scale(${logoSpring})`,
              opacity: logoSpring,
              zIndex: 20,
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
            }}
          >
            <SisaSayangLogo size={190} showBadge={true} />
          </div>

          {/* Orbiting Food Stickers */}
          {stickers.map((item, idx) => {
            const s = spring({
              frame: frame - item.delay,
              fps,
              config: { damping: 13, mass: 0.7, stiffness: 95 },
            });

            // Smooth orbit rotation angle over time
            const dynamicAngle = item.angle + (frame - item.delay) * 0.35;
            const rad = (dynamicAngle * Math.PI) / 180;
            const currentRadius = interpolate(s, [0, 1], [0, orbitRadius]);
            const x = Math.cos(rad) * currentRadius;
            const y = Math.sin(rad) * currentRadius;
            const floatOffset = Math.sin((frame + idx * 25) / 14) * 4;

            return (
              <div
                key={idx}
                style={{
                  position: "absolute",
                  left: "50%",
                  top: "50%",
                  transform: `translate(calc(-50% + ${x}px), calc(-50% + ${y + floatOffset}px)) scale(${s}) rotate(${dynamicAngle * 0.5}deg)`,
                  opacity: s,
                  zIndex: 15,
                  pointerEvents: "none",
                }}
              >
                <item.Comp size={item.size} />
              </div>
            );
          })}
        </div>

        {/* Wordmark: "SisaSayang" Letter-by-Letter Staggered Reveal */}
        <div
          style={{
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            marginTop: 44,
            zIndex: 25,
          }}
        >
          {WORDMARK.split("").map((char, index) => {
            const charDelay = 48 + index * 3.5;
            const charSpring = spring({
              frame: frame - charDelay,
              fps,
              config: { damping: 14, mass: 0.5, stiffness: 120 },
            });
            const charY = interpolate(charSpring, [0, 1], [30, 0]);
            const charOpacity = interpolate(
              frame,
              [charDelay, charDelay + 8],
              [0, 1],
              { extrapolateLeft: "clamp", extrapolateRight: "clamp" }
            );

            const isAccent = index >= 4; // "Sayang" in fresh green/butter yellow highlight

            return (
              <span
                key={index}
                style={{
                  display: "inline-block",
                  fontSize: 78,
                  fontWeight: 900,
                  color: isAccent ? colors.butterYellow : colors.white,
                  letterSpacing: "-0.02em",
                  transform: `translateY(${charY}px) scale(${charSpring})`,
                  opacity: charOpacity,
                  textShadow: isAccent
                    ? `0 6px 20px rgba(255, 217, 114, 0.4)`
                    : `0 6px 20px rgba(0, 0, 0, 0.3)`,
                }}
              >
                {char}
              </span>
            );
          })}
        </div>

        {/* Butter Yellow Divider Accent Line */}
        <div
          style={{
            width: interpolate(dividerSpring, [0, 1], [0, 260]),
            height: 4,
            backgroundColor: colors.butterYellow,
            borderRadius: 2,
            marginTop: 18,
            marginBottom: 20,
            boxShadow: `0 0 16px rgba(255, 217, 114, 0.5)`,
            zIndex: 25,
          }}
        />

        {/* Tagline: "Jangan sampai makanan terbuang sia-sia." */}
        <div
          style={{
            fontSize: 29,
            fontWeight: 700,
            color: colors.warmCream,
            letterSpacing: "0.01em",
            transform: `translateY(${taglineY}px)`,
            opacity: taglineOpacity,
            zIndex: 25,
            textAlign: "center",
            textShadow: "0 4px 16px rgba(0, 0, 0, 0.35)",
            display: "flex",
            alignItems: "center",
            gap: 10,
          }}
        >
          <span>Jangan sampai makanan terbuang sia-sia.</span>
        </div>
      </div>
    </AbsoluteFill>
  );
};

export default Scene2Brand;
