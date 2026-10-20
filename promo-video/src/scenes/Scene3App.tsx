// src/scenes/Scene3App.tsx — Scene 3: Meet the App
import React from "react";
import {
  AbsoluteFill,
  useCurrentFrame,
  useVideoConfig,
  interpolate,
  spring,
  Easing,
} from "remotion";
import { PhoneMockup } from "../components/PhoneMockup";
import { HomeScreen, InventoryScreen } from "../components/AppScreens";
import {
  TomatoSticker,
  SparkleSticker,
  DottedCircle,
} from "../components/SvgIllustrations";
import { colors } from "../design-tokens";

export const Scene3App: React.FC = () => {
  const frame = useCurrentFrame();
  const { fps } = useVideoConfig();

  // Scene exit transition (Frame 175 - 210)
  const exitProgress = interpolate(frame, [175, 210], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.4, 0, 0.2, 1),
  });
  const sceneScale = interpolate(exitProgress, [0, 1], [1, 0.95]);
  const sceneOpacity = interpolate(exitProgress, [0, 1], [1, 0]);

  // Phone spring entrance from bottom (Frame 0 - 45)
  const phoneSpring = spring({
    frame,
    fps,
    config: { damping: 14, mass: 0.75, stiffness: 90 },
  });
  const phoneY = interpolate(phoneSpring, [0, 1], [650, 0]);

  // Phone 3D tilt perspective (Frame 90 - 130) — subtle tilt so UI text remains distortion-free
  const tiltProgress = interpolate(frame, [90, 130], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.16, 1, 0.3, 1),
  });
  const phoneRotateY = interpolate(tiltProgress, [0, 1], [0, -1.8]);
  const phoneRotateZ = interpolate(tiltProgress, [0, 1], [0, 0.6]);

  // Subtle focal punch-in zoom during InventoryScreen showcase (Frames 65 - 150)
  const phoneFocalZoom = interpolate(
    frame,
    [65, 88, 145, 175],
    [1, 1.07, 1.07, 1],
    {
      extrapolateLeft: "clamp",
      extrapolateRight: "clamp",
      easing: Easing.bezier(0.25, 0.1, 0.25, 1),
    }
  );

  // Gentle continuous floating (Frame 110+)
  const phoneFloat = Math.sin((frame - 110) / 18) * 4;

  // Screen transition inside the phone: HomeScreen -> InventoryScreen (Frame 55 - 75)
  const screenTransition = interpolate(frame, [55, 75], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.25, 0.1, 0.25, 1),
  });

  // Right-side Text Entrances:
  // Headline & Feature Pill (Frame 30 - 55)
  const headSpring = spring({
    frame: frame - 30,
    fps,
    config: { damping: 13, mass: 0.6, stiffness: 95 },
  });
  const headX = interpolate(headSpring, [0, 1], [60, 0]);
  const headOpacity = interpolate(frame, [30, 48], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Benefit Card 1: Koleksi Dapur (Frame 55 - 80)
  const card1Spring = spring({
    frame: frame - 55,
    fps,
    config: { damping: 13, mass: 0.6, stiffness: 95 },
  });
  const card1X = interpolate(card1Spring, [0, 1], [60, 0]);
  const card1Opacity = interpolate(frame, [55, 72], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Benefit Card 2: Radar Kedaluwarsa (Frame 80 - 105)
  const card2Spring = spring({
    frame: frame - 80,
    fps,
    config: { damping: 13, mass: 0.6, stiffness: 95 },
  });
  const card2X = interpolate(card2Spring, [0, 1], [60, 0]);
  const card2Opacity = interpolate(frame, [80, 98], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Subtle decorative accents in corners only
  const sSparkle1 = spring({ frame: frame - 40, fps, config: { damping: 10, mass: 0.5 } });
  const sTomato = spring({ frame: frame - 70, fps, config: { damping: 12, mass: 0.6 } });

  return (
    <AbsoluteFill
      style={{
        backgroundColor: colors.warmCream,
        opacity: sceneOpacity,
        transform: `scale(${sceneScale})`,
        overflow: "hidden",
        fontFamily: "'Nunito', sans-serif",
      }}
    >
      <style>
        {`@import url('https://fonts.googleapis.com/css2?family=Nunito:wght@300;400;500;600;700;800;900&display=swap');`}
      </style>

      {/* Subtle organic green radial glow in background */}
      <div
        style={{
          position: "absolute",
          left: 450,
          top: "50%",
          transform: "translate(-50%, -50%)",
          width: 850,
          height: 850,
          borderRadius: "50%",
          background: `radial-gradient(circle, rgba(110, 170, 120, 0.22) 0%, rgba(255, 249, 239, 0) 70%)`,
          pointerEvents: "none",
        }}
      />

      {/* Background Dotted Ornament */}
      <div
        style={{
          position: "absolute",
          top: 80,
          right: 180,
          transform: `rotate(${frame * 0.15}deg)`,
          opacity: 0.28,
        }}
      >
        <DottedCircle size={240} strokeColor={colors.freshGreen} />
      </div>

      {/* Left / Center-Left: Phone Mockup Container */}
      <div
        style={{
          position: "absolute",
          left: 335,
          top: "50%",
          transform: `translate(-50%, -50%) translateY(${phoneY + (frame > 110 ? phoneFloat : 0)}px) scale(${phoneFocalZoom}) perspective(1200px) rotateY(${phoneRotateY}deg) rotateZ(${phoneRotateZ}deg)`,
          zIndex: 20,
        }}
      >
        <PhoneMockup width={400} height={820}>
          {/* Screen 1: HomeScreen (fading out) */}
          <div
            style={{
              position: "absolute",
              top: 0,
              left: 0,
              width: "100%",
              height: "100%",
              opacity: 1 - screenTransition,
              transform: `translateX(${-screenTransition * 40}px)`,
              pointerEvents: "none",
            }}
          >
            <HomeScreen />
          </div>

          {/* Screen 2: InventoryScreen (fading in) */}
          <div
            style={{
              position: "absolute",
              top: 0,
              left: 0,
              width: "100%",
              height: "100%",
              opacity: screenTransition,
              transform: `translateX(${(1 - screenTransition) * 40}px)`,
              pointerEvents: "none",
            }}
          >
            <InventoryScreen />
          </div>
        </PhoneMockup>
      </div>

      {/* Right Side: Clean Typography Hierarchy (Single Dominant Headline + 2 Benefit Cards) */}
      <div
        style={{
          position: "absolute",
          left: 690,
          right: 140,
          top: "50%",
          transform: "translateY(-50%)",
          display: "flex",
          flexDirection: "column",
          gap: 28,
          zIndex: 30,
        }}
      >
        {/* Top Feature Pill */}
        <div
          style={{
            backgroundColor: colors.butterYellowContainer,
            color: colors.butterYellowDark,
            border: `1.5px solid ${colors.butterYellow}`,
            padding: "8px 20px",
            borderRadius: 30,
            fontSize: 15,
            fontWeight: 800,
            letterSpacing: 1.2,
            textTransform: "uppercase",
            width: "fit-content",
            boxShadow: "0 4px 12px rgba(255, 217, 114, 0.25)",
            opacity: headOpacity,
            transform: `translateX(${headX}px)`,
          }}
        >
          📱 Asisten Dapur Kos
        </div>

        {/* Primary Headline: Single Dominant Title */}
        <div
          style={{
            transform: `translateX(${headX}px)`,
            opacity: headOpacity,
          }}
        >
          <div
            style={{
              fontSize: 66,
              fontWeight: 900,
              color: colors.deepOlive,
              lineHeight: 1.06,
              letterSpacing: "-0.03em",
            }}
          >
            Track your kitchen.
          </div>
          <div
            style={{
              fontSize: 23,
              fontWeight: 600,
              color: colors.deepOliveMuted,
              marginTop: 10,
              lineHeight: 1.35,
              maxWidth: 680,
            }}
          >
            Catat semua bahan makanan dan pantau masa simpan dalam satu sentuhan.
          </div>
        </div>

        {/* Feature Highlights: 2 Clear Benefit Cards with High Legibility */}
        <div
          style={{
            display: "flex",
            flexDirection: "column",
            gap: 16,
            marginTop: 4,
          }}
        >
          {/* Benefit Card 1: Koleksi Dapur */}
          <div
            style={{
              backgroundColor: "rgba(255, 255, 255, 0.8)",
              backdropFilter: "blur(10px)",
              borderRadius: 18,
              padding: "16px 22px",
              border: `1.5px solid rgba(41, 61, 50, 0.08)`,
              boxShadow: "0 4px 16px rgba(41, 61, 50, 0.05)",
              transform: `translateX(${card1X}px)`,
              opacity: card1Opacity,
              maxWidth: 680,
            }}
          >
            <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
              <span style={{ fontSize: 20 }}>📦</span>
              <span style={{ fontSize: 20, fontWeight: 900, color: colors.deepOlive }}>
                Koleksi & Lokasi Simpan
              </span>
              <span
                style={{
                  backgroundColor: colors.freshGreenContainer,
                  color: colors.freshGreenDark,
                  fontSize: 12,
                  fontWeight: 800,
                  padding: "3px 10px",
                  borderRadius: 12,
                  marginLeft: "auto",
                }}
              >
                Rapi & Praktis
              </span>
            </div>
            <div style={{ fontSize: 16, fontWeight: 500, color: colors.deepOliveMuted, marginTop: 6, lineHeight: 1.35 }}>
              Atur bahan di chiller kulkas, freezer, maupun rak bahan kering kos secara terstruktur.
            </div>
          </div>

          {/* Benefit Card 2: Radar Kedaluwarsa */}
          <div
            style={{
              backgroundColor: "rgba(255, 255, 255, 0.8)",
              backdropFilter: "blur(10px)",
              borderRadius: 18,
              padding: "16px 22px",
              border: `1.5px solid rgba(244, 124, 104, 0.25)`,
              boxShadow: "0 4px 16px rgba(244, 124, 104, 0.06)",
              transform: `translateX(${card2X}px)`,
              opacity: card2Opacity,
              maxWidth: 680,
            }}
          >
            <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
              <span style={{ fontSize: 20 }}>⚠️</span>
              <span style={{ fontSize: 20, fontWeight: 900, color: colors.tomatoCoral }}>
                Radar Siaga Kedaluwarsa
              </span>
              <span
                style={{
                  backgroundColor: colors.tomatoCoralContainer,
                  color: colors.tomatoCoralDark,
                  fontSize: 12,
                  fontWeight: 800,
                  padding: "3px 10px",
                  borderRadius: 12,
                  marginLeft: "auto",
                }}
              >
                Anti Basi!
              </span>
            </div>
            <div style={{ fontSize: 16, fontWeight: 500, color: colors.deepOliveMuted, marginTop: 6, lineHeight: 1.35 }}>
              Peringatan visual otomatis agar bahan diolah tepat waktu sebelum rusak.
            </div>
          </div>
        </div>
      </div>

      {/* Subtle Non-Obstructive Accent Decorations (Placed Far in Corners) */}
      <div
        style={{
          position: "absolute",
          top: 100,
          right: 90,
          transform: `scale(${sSparkle1}) rotate(${frame}deg)`,
          opacity: sSparkle1,
          zIndex: 15,
          pointerEvents: "none",
        }}
      >
        <SparkleSticker size={36} color={colors.butterYellow} />
      </div>

      <div
        style={{
          position: "absolute",
          bottom: 70,
          right: 90,
          transform: `scale(${sTomato}) rotate(${-12 + Math.sin(frame / 18) * 3}deg)`,
          opacity: sTomato,
          zIndex: 15,
          pointerEvents: "none",
        }}
      >
        <TomatoSticker size={85} />
      </div>
    </AbsoluteFill>
  );
};

export default Scene3App;
