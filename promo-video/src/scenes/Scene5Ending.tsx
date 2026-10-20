// src/scenes/Scene5Ending.tsx — Scene 5: Impact & Branded Ending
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

const WREATH_ITEMS = [
  { Comp: TomatoSticker, angle: -90, size: 76, delay: 12 },
  { Comp: EggSticker, angle: -45, size: 74, delay: 16 },
  { Comp: CarrotSticker, angle: -5, size: 78, delay: 20 },
  { Comp: MushroomSticker, angle: 35, size: 72, delay: 24 },
  { Comp: RiceSticker, angle: -135, size: 76, delay: 28 },
  { Comp: SpinachSticker, angle: -175, size: 74, delay: 32 },
  { Comp: CarrotSticker, angle: 145, size: 76, delay: 36 },
];

const SPARKLE_BURST = [
  { angle: 25, dist: 380, size: 44, color: colors.butterYellow, delay: 68 },
  { angle: 70, dist: 420, size: 36, color: colors.freshGreenLight, delay: 72 },
  { angle: 115, dist: 390, size: 40, color: colors.tomatoCoral, delay: 70 },
  { angle: 160, dist: 430, size: 38, color: colors.butterYellow, delay: 75 },
  { angle: 205, dist: 400, size: 42, color: colors.freshGreenLight, delay: 71 },
  { angle: 250, dist: 440, size: 36, color: colors.tomatoCoral, delay: 74 },
  { angle: 295, dist: 390, size: 42, color: colors.butterYellow, delay: 69 },
  { angle: 340, dist: 430, size: 38, color: colors.freshGreenLight, delay: 73 },
];

export const Scene5Ending: React.FC = () => {
  const frame = useCurrentFrame();
  const { fps } = useVideoConfig();

  // Background settle (Frame 0 - 30)
  const bgOpacity = interpolate(frame, [0, 25], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Center Logo Spring entrance (Frame 30 - 65)
  const logoSpring = spring({
    frame: frame - 30,
    fps,
    config: { damping: 11, mass: 0.65, stiffness: 105 },
  });

  // Radial Green & Butter Glow behind logo
  const glowScale = interpolate(
    frame,
    [30, 80],
    [0.7, 1.3],
    { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: Easing.out(Easing.ease) }
  );
  const glowBreath = 1 + Math.sin(frame / 16) * 0.05;

  // Tagline Entrance: "Save food. Make it matter." (Frame 50 - 80)
  const taglineSpring = spring({
    frame: frame - 50,
    fps,
    config: { damping: 14, mass: 0.65, stiffness: 95 },
  });
  const taglineY = interpolate(taglineSpring, [0, 1], [35, 0]);
  const taglineOpacity = interpolate(frame, [50, 70], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // App CTA & Google Play Badge (Frame 68 - 95)
  const ctaSpring = spring({
    frame: frame - 68,
    fps,
    config: { damping: 13, mass: 0.6, stiffness: 100 },
  });
  const ctaY = interpolate(ctaSpring, [0, 1], [30, 0]);
  const ctaOpacity = interpolate(frame, [68, 86], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Subtle slow cinematic zoom in during the final 40 frames (Frames 170 - 210)
  const finalZoom = interpolate(frame, [170, 210], [1, 1.03], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.25, 0.1, 0.25, 1),
  });

  const wreathRadius = 320;

  return (
    <AbsoluteFill
      style={{
        backgroundColor: colors.deepOlive,
        opacity: bgOpacity,
        transform: `scale(${finalZoom})`,
        overflow: "hidden",
        fontFamily: "'Nunito', sans-serif",
      }}
    >
      <style>
        {`@import url('https://fonts.googleapis.com/css2?family=Nunito:wght@300;400;500;600;700;800;900&display=swap');`}
      </style>

      {/* Warm green radial glow at center */}
      <div
        style={{
          position: "absolute",
          left: "50%",
          top: "40%",
          transform: `translate(-50%, -50%) scale(${glowScale * glowBreath})`,
          width: 800,
          height: 800,
          borderRadius: "50%",
          background: `radial-gradient(circle, rgba(110, 170, 120, 0.32) 0%, rgba(255, 217, 114, 0.12) 40%, rgba(41, 61, 50, 0) 70%)`,
          pointerEvents: "none",
        }}
      />

      {/* Decorative concentric dashed rings */}
      <div
        style={{
          position: "absolute",
          left: "50%",
          top: "40%",
          transform: `translate(-50%, -50%) rotate(${frame * 0.2}deg)`,
          width: 660,
          height: 660,
          borderRadius: "50%",
          border: `2px dashed rgba(110, 170, 120, 0.25)`,
          pointerEvents: "none",
        }}
      />

      {/* Center Stage: Wreath, Logo, Burst Sparkles, Tagline */}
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
        {/* Logo and Circular Wreath Garland */}
        <div
          style={{
            position: "relative",
            width: 400,
            height: 400,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
          }}
        >
          {/* Sparkle Burst Animation (Frame 70 - 105) */}
          {SPARKLE_BURST.map((sp, idx) => {
            const spProgress = interpolate(
              frame,
              [sp.delay, sp.delay + 28],
              [0, 1],
              {
                extrapolateLeft: "clamp",
                extrapolateRight: "clamp",
                easing: Easing.bezier(0.16, 1, 0.3, 1),
              }
            );
            const currentDist = interpolate(spProgress, [0, 1], [40, sp.dist]);
            const currentScale = interpolate(
              spProgress,
              [0, 0.4, 0.8, 1],
              [0, 1.25, 1, 0.9]
            );
            const rad = (sp.angle * Math.PI) / 180;
            const x = Math.cos(rad) * currentDist;
            const y = Math.sin(rad) * currentDist;

            return (
              <div
                key={idx}
                style={{
                  position: "absolute",
                  left: "50%",
                  top: "50%",
                  transform: `translate(calc(-50% + ${x}px), calc(-50% + ${y}px)) scale(${currentScale}) rotate(${frame * 1.5 + sp.angle}deg)`,
                  opacity: spProgress > 0 ? 1 : 0,
                  pointerEvents: "none",
                  zIndex: 10,
                }}
              >
                <SparkleSticker size={sp.size} color={sp.color} />
              </div>
            );
          })}

          {/* SisaSayang Brand Logo — Center (larger than scene 2: 240px) */}
          <div
            style={{
              transform: `scale(${logoSpring})`,
              opacity: logoSpring,
              zIndex: 30,
              filter: `drop-shadow(0 16px 36px rgba(0, 0, 0, 0.45))`,
            }}
          >
            <SisaSayangLogo size={240} showBadge={true} />
          </div>

          {/* Circular Wreath of 8 Food Stickers converging from edges */}
          {WREATH_ITEMS.map((item, idx) => {
            const convergeSpring = spring({
              frame: frame - item.delay,
              fps,
              config: { damping: 13, mass: 0.7, stiffness: 90 },
            });

            // Start far out, converge to wreathRadius
            const rad = (item.angle * Math.PI) / 180;
            const currentRadius = interpolate(convergeSpring, [0, 1], [620, wreathRadius]);
            const x = Math.cos(rad) * currentRadius;
            const y = Math.sin(rad) * currentRadius;
            const gentleFloat = Math.sin((frame + idx * 30) / 15) * 4;

            return (
              <div
                key={idx}
                style={{
                  position: "absolute",
                  left: "50%",
                  top: "50%",
                  transform: `translate(calc(-50% + ${x}px), calc(-50% + ${y + gentleFloat}px)) scale(${convergeSpring}) rotate(${item.angle + 90}deg)`,
                  opacity: convergeSpring,
                  zIndex: 25,
                  pointerEvents: "none",
                }}
              >
                <item.Comp size={item.size} />
              </div>
            );
          })}
        </div>

        {/* Wordmark & Tagline: "Save food. Make it matter." */}
        <div
          style={{
            marginTop: 52,
            textAlign: "center",
            transform: `translateY(${taglineY}px)`,
            opacity: taglineOpacity,
            zIndex: 40,
          }}
        >
          {/* Main Headline */}
          <div
            style={{
              fontSize: 54,
              fontWeight: 900,
              color: colors.white,
              letterSpacing: "-0.02em",
              textShadow: "0 6px 24px rgba(0, 0, 0, 0.4)",
            }}
          >
            Save food. Make it matter.
          </div>

          {/* Subtitle */}
          <div
            style={{
              fontSize: 24,
              fontWeight: 700,
              color: colors.butterYellow,
              marginTop: 10,
              letterSpacing: "0.02em",
              textShadow: "0 4px 16px rgba(0, 0, 0, 0.35)",
            }}
          >
            Mulai hemat makanan kosanmu bersama SisaSayang
          </div>
        </div>

        {/* Segera Hadir Primary Hero Badge with Subtle "Coming Soon" Washi Accent */}
        <div
          style={{
            marginTop: 34,
            transform: `translateY(${ctaY}px) scale(${ctaSpring})`,
            opacity: ctaOpacity,
            zIndex: 40,
            position: "relative",
            display: "inline-flex",
          }}
        >
          {/* Main "SEGERA HADIR" Hero Badge */}
          <div
            style={{
              backgroundColor: "rgba(255, 255, 255, 0.09)",
              backdropFilter: "blur(14px)",
              color: colors.white,
              padding: "14px 42px 14px 30px",
              borderRadius: 42,
              display: "flex",
              alignItems: "center",
              gap: 16,
              boxShadow: "0 10px 36px rgba(0, 0, 0, 0.45)",
              border: `2px solid ${colors.freshGreen}`,
            }}
          >
            <div
              style={{
                width: 44,
                height: 44,
                borderRadius: "50%",
                backgroundColor: colors.freshGreen,
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                boxShadow: `0 0 20px rgba(110, 170, 120, 0.6)`,
              }}
            >
              <SparkleSticker size={24} color={colors.butterYellow} />
            </div>
            <div style={{ textAlign: "left" }}>
              <div
                style={{
                  fontSize: 11,
                  fontWeight: 800,
                  color: colors.freshGreenLight,
                  letterSpacing: 1.4,
                  textTransform: "uppercase",
                }}
              >
                Aplikasi Android • Offline-First
              </div>
              <div
                style={{
                  fontSize: 24,
                  fontWeight: 900,
                  color: colors.white,
                  letterSpacing: 0.8,
                  lineHeight: 1.15,
                }}
              >
                SEGERA HADIR
              </div>
            </div>
          </div>

          {/* Secondary Washi Tape Accent: "COMING SOON" */}
          <div
            style={{
              position: "absolute",
              top: -12,
              right: 18,
              backgroundColor: colors.butterYellow,
              color: colors.deepOlive,
              padding: "3px 12px",
              borderRadius: 6,
              display: "flex",
              alignItems: "center",
              gap: 5,
              boxShadow: "0 3px 10px rgba(0, 0, 0, 0.28)",
              border: `1px solid rgba(41, 61, 50, 0.25)`,
              transform: "rotate(3.5deg)",
              pointerEvents: "none",
            }}
          >
            <span style={{ fontSize: 11 }}>🍳</span>
            <span
              style={{
                fontSize: 10.5,
                fontWeight: 900,
                letterSpacing: 0.8,
                textTransform: "uppercase",
              }}
            >
              COMING SOON
            </span>
          </div>
        </div>
      </div>
    </AbsoluteFill>
  );
};

export default Scene5Ending;
