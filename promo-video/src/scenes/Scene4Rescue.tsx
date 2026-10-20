// src/scenes/Scene4Rescue.tsx — Scene 4: Rescue Meal Feature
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
import { RescueMealScreen } from "../components/AppScreens";
import {
  TomatoSticker,
  EggSticker,
  RiceSticker,
  CarrotSticker,
  SpinachSticker,
  SparkleSticker,
  DottedCircle,
} from "../components/SvgIllustrations";
import { colors } from "../design-tokens";

const INGREDIENT_TAGS = [
  { label: "🥚 Telur", color: colors.butterYellowContainer, textColor: colors.deepOlive },
  { label: "🍚 Nasi Semalam", color: colors.warmCreamSurface, textColor: colors.deepOlive },
  { label: "🥬 Bayam Segar", color: colors.freshGreenContainer, textColor: colors.freshGreenDark },
  { label: "🍅 Tomat Matang", color: colors.tomatoCoralContainer, textColor: colors.tomatoCoralDark },
  { label: "🥢 Tempe", color: colors.butterYellowContainer, textColor: colors.deepOlive },
];

export const Scene4Rescue: React.FC = () => {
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

  // Phone spring entrance from right (Frame 0 - 40)
  const phoneSpring = spring({
    frame,
    fps,
    config: { damping: 14, mass: 0.75, stiffness: 90 },
  });
  const phoneX = interpolate(phoneSpring, [0, 1], [400, 0]);
  const phoneFloat = Math.sin((frame - 110) / 18) * 5;

  // Recipe Card peek-out from behind phone (Frame 35 - 70)
  const peekSpring1 = spring({
    frame: frame - 35,
    fps,
    config: { damping: 13, mass: 0.65, stiffness: 90 },
  });
  const peekX1 = interpolate(peekSpring1, [0, 1], [0, -180]);
  const peekY1 = interpolate(peekSpring1, [0, 1], [0, -60]);

  const peekSpring2 = spring({
    frame: frame - 48,
    fps,
    config: { damping: 13, mass: 0.65, stiffness: 90 },
  });
  const peekX2 = interpolate(peekSpring2, [0, 1], [0, -160]);
  const peekY2 = interpolate(peekSpring2, [0, 1], [0, 140]);

  // Left Headline Text 1: "Turn leftovers" (Frame 18 - 48)
  const head1Spring = spring({
    frame: frame - 18,
    fps,
    config: { damping: 13, mass: 0.6, stiffness: 95 },
  });
  const head1X = interpolate(head1Spring, [0, 1], [-80, 0]);
  const head1Opacity = interpolate(frame, [18, 36], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Left Headline Text 2: "into meals." (Frame 32 - 62)
  const head2Spring = spring({
    frame: frame - 32,
    fps,
    config: { damping: 13, mass: 0.6, stiffness: 95 },
  });
  const head2X = interpolate(head2Spring, [0, 1], [-80, 0]);
  const head2Opacity = interpolate(frame, [32, 50], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Description Text (Frame 48 - 72)
  const descOpacity = interpolate(frame, [48, 70], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });
  const descY = interpolate(frame, [48, 70], [20, 0], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Floating Ingredients flowing into the phone (Tomato, Egg, Rice)
  // Tomato flow (Frame 42 - 76)
  const tomatoFlow = interpolate(frame, [42, 76], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.35, 0, 0.25, 1),
  });
  const tomatoFlowX = interpolate(tomatoFlow, [0, 1], [680, 1340]);
  const tomatoFlowY = interpolate(tomatoFlow, [0, 0.5, 1], [580, 420, 480]);
  const tomatoFlowScale = interpolate(tomatoFlow, [0, 0.7, 1], [0.9, 1.1, 0]);
  const tomatoFlowOpacity = interpolate(tomatoFlow, [0, 0.1, 0.85, 1], [0, 1, 1, 0]);

  // Egg flow (Frame 52 - 86)
  const eggFlow = interpolate(frame, [52, 86], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.35, 0, 0.25, 1),
  });
  const eggFlowX = interpolate(eggFlow, [0, 1], [620, 1340]);
  const eggFlowY = interpolate(eggFlow, [0, 0.5, 1], [650, 460, 520]);
  const eggFlowScale = interpolate(eggFlow, [0, 0.7, 1], [0.9, 1.1, 0]);
  const eggFlowOpacity = interpolate(eggFlow, [0, 0.1, 0.85, 1], [0, 1, 1, 0]);

  // Rice flow (Frame 62 - 96)
  const riceFlow = interpolate(frame, [62, 96], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.35, 0, 0.25, 1),
  });
  const riceFlowX = interpolate(riceFlow, [0, 1], [740, 1340]);
  const riceFlowY = interpolate(riceFlow, [0, 0.5, 1], [630, 490, 550]);
  const riceFlowScale = interpolate(riceFlow, [0, 0.7, 1], [0.9, 1.1, 0]);
  const riceFlowOpacity = interpolate(riceFlow, [0, 0.1, 0.85, 1], [0, 1, 1, 0]);

  // Phone screen highlight state
  const isCardHighlighted = frame >= 65;
  const isButtonPulsing = frame >= 90 && Math.sin(frame / 6) > 0;

  // Bottom ingredient tag pills (Frame 85 - 125)
  // Sparkles
  const sp1 = spring({ frame: frame - 55, fps, config: { damping: 10, mass: 0.5 } });
  const sp2 = spring({ frame: frame - 85, fps, config: { damping: 10, mass: 0.5 } });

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

      {/* Fresh Green Tinted Backdrop overlay */}
      <div
        style={{
          position: "absolute",
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          background: `radial-gradient(circle at 75% 50%, rgba(110, 170, 120, 0.28) 0%, rgba(255, 249, 239, 0) 65%)`,
          pointerEvents: "none",
        }}
      />

      {/* Background Dotted Ornament */}
      <div
        style={{
          position: "absolute",
          bottom: 100,
          left: 120,
          transform: `rotate(${frame * 0.2}deg)`,
          opacity: 0.25,
        }}
      >
        <DottedCircle size={260} strokeColor={colors.freshGreen} />
      </div>

      {/* LEFT SIDE: Large Editorial Typography & Ingredient Tags */}
      <div
        style={{
          position: "absolute",
          left: 140,
          top: "50%",
          transform: "translateY(-50%)",
          maxWidth: 720,
          zIndex: 30,
        }}
      >
        {/* Rescue Meal Feature Pill */}
        <div
          style={{
            backgroundColor: colors.freshGreenContainer,
            color: colors.freshGreenDark,
            border: `1.5px solid ${colors.freshGreen}`,
            padding: "8px 22px",
            borderRadius: 30,
            fontSize: 16,
            fontWeight: 800,
            letterSpacing: 1.2,
            textTransform: "uppercase",
            width: "fit-content",
            boxShadow: "0 4px 14px rgba(110, 170, 120, 0.2)",
            opacity: head1Opacity,
            transform: `translateX(${head1X}px)`,
            marginBottom: 20,
          }}
        >
          🍳 Rescue Meal • Olahan Cerdas
        </div>

        {/* Headline 1: "Turn leftovers" */}
        <div
          style={{
            fontSize: 78,
            fontWeight: 900,
            color: colors.deepOlive,
            lineHeight: 1.05,
            letterSpacing: "-0.03em",
            transform: `translateX(${head1X}px)`,
            opacity: head1Opacity,
          }}
        >
          Turn leftovers
        </div>

        {/* Headline 2: "into meals." */}
        <div
          style={{
            fontSize: 88,
            fontWeight: 900,
            color: colors.tomatoCoral,
            lineHeight: 1.05,
            letterSpacing: "-0.03em",
            transform: `translateX(${head2X}px)`,
            opacity: head2Opacity,
            marginTop: 4,
            textShadow: "0 4px 20px rgba(244, 124, 104, 0.25)",
          }}
        >
          into meals.
        </div>

        {/* Subtitle Description */}
        <div
          style={{
            fontSize: 24,
            fontWeight: 600,
            color: colors.deepOliveMuted,
            lineHeight: 1.4,
            marginTop: 22,
            opacity: descOpacity,
            transform: `translateY(${descY}px)`,
            maxWidth: 640,
          }}
        >
          Pilih bahan yang ada di kulkas kosmu. SisaSayang carikan rekomendasi resep lezat tanpa bahan terbuang sia-sia.
        </div>

        {/* Bottom: Animated Ingredient Tag Pills */}
        <div
          style={{
            marginTop: 36,
            display: "flex",
            flexDirection: "column",
            gap: 12,
          }}
        >
          <div
            style={{
              fontSize: 14,
              fontWeight: 800,
              color: colors.deepOliveSubtle,
              letterSpacing: 1,
              textTransform: "uppercase",
              opacity: interpolate(frame, [75, 90], [0, 1], {
                extrapolateLeft: "clamp",
                extrapolateRight: "clamp",
              }),
            }}
          >
            Pilih bahan yang ada di dapurmu:
          </div>

          <div style={{ display: "flex", gap: 12, flexWrap: "wrap" }}>
            {INGREDIENT_TAGS.map((tag, idx) => {
              const tagSpring = spring({
                frame: frame - (80 + idx * 7),
                fps,
                config: { damping: 13, mass: 0.5, stiffness: 110 },
              });
              return (
                <div
                  key={idx}
                  style={{
                    backgroundColor: tag.color,
                    color: tag.textColor,
                    border: `1.5px solid rgba(41,61,50,0.12)`,
                    padding: "8px 18px",
                    borderRadius: 24,
                    fontSize: 16,
                    fontWeight: 800,
                    boxShadow: "0 4px 10px rgba(41,61,50,0.06)",
                    transform: `scale(${tagSpring}) translateY(${interpolate(tagSpring, [0, 1], [16, 0])}px)`,
                    opacity: tagSpring,
                    display: "flex",
                    alignItems: "center",
                    gap: 6,
                  }}
                >
                  <span>{tag.label}</span>
                  <span style={{ color: colors.freshGreenDark, fontWeight: 900 }}>✓</span>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      {/* Floating Animated Ingredient Particles Flying into Phone */}
      {/* 1. Tomato */}
      <div
        style={{
          position: "absolute",
          left: tomatoFlowX,
          top: tomatoFlowY,
          transform: `scale(${tomatoFlowScale}) rotate(${frame * 3}deg)`,
          opacity: tomatoFlowOpacity,
          zIndex: 45,
          pointerEvents: "none",
        }}
      >
        <TomatoSticker size={58} />
      </div>

      {/* 2. Egg */}
      <div
        style={{
          position: "absolute",
          left: eggFlowX,
          top: eggFlowY,
          transform: `scale(${eggFlowScale}) rotate(${-frame * 2.8}deg)`,
          opacity: eggFlowOpacity,
          zIndex: 45,
          pointerEvents: "none",
        }}
      >
        <EggSticker size={56} />
      </div>

      {/* 3. Rice */}
      <div
        style={{
          position: "absolute",
          left: riceFlowX,
          top: riceFlowY,
          transform: `scale(${riceFlowScale}) rotate(${frame * 2.5}deg)`,
          opacity: riceFlowOpacity,
          zIndex: 45,
          pointerEvents: "none",
        }}
      >
        <RiceSticker size={58} />
      </div>

      {/* RIGHT SIDE: Phone Mockup with Recipe Cards Peeking Out */}
      <div
        style={{
          position: "absolute",
          right: 200,
          top: "50%",
          transform: `translateY(-50%) translateX(${phoneX}px) translateY(${phoneFloat}px)`,
          zIndex: 20,
        }}
      >
        {/* Peek Card 1: Sup Bayam Telur (top-left behind phone) */}
        <div
          style={{
            position: "absolute",
            left: peekX1,
            top: 140 + peekY1,
            width: 250,
            backgroundColor: colors.white,
            borderRadius: 20,
            padding: "14px 16px",
            boxShadow: "0 14px 30px rgba(41,61,50,0.14)",
            border: "1.5px solid rgba(41,61,50,0.08)",
            zIndex: 10,
            opacity: peekSpring1,
          }}
        >
          <div
            style={{
              backgroundColor: colors.freshGreenContainer,
              color: colors.freshGreenDark,
              fontSize: 10,
              fontWeight: 800,
              padding: "3px 8px",
              borderRadius: 8,
              width: "fit-content",
              marginBottom: 4,
            }}
          >
            ⭐ Cocok 90%
          </div>
          <div style={{ fontSize: 13, fontWeight: 900, color: colors.deepOlive }}>
            Sup Bayam Telur Praktis
          </div>
          <div style={{ fontSize: 11, color: colors.deepOliveMuted, marginTop: 4 }}>
            ⏱️ 10 Menit • Bahan Tersedia
          </div>
        </div>

        {/* Peek Card 2: Tumis Tempe (bottom-left behind phone) */}
        <div
          style={{
            position: "absolute",
            left: peekX2,
            bottom: 120 - peekY2,
            width: 250,
            backgroundColor: colors.white,
            borderRadius: 20,
            padding: "14px 16px",
            boxShadow: "0 14px 30px rgba(41,61,50,0.14)",
            border: "1.5px solid rgba(41,61,50,0.08)",
            zIndex: 10,
            opacity: peekSpring2,
          }}
        >
          <div
            style={{
              backgroundColor: colors.butterYellowContainer,
              color: colors.butterYellowDark,
              fontSize: 10,
              fontWeight: 800,
              padding: "3px 8px",
              borderRadius: 8,
              width: "fit-content",
              marginBottom: 4,
            }}
          >
            ⭐ Cocok 88%
          </div>
          <div style={{ fontSize: 13, fontWeight: 900, color: colors.deepOlive }}>
            Tumis Tempe Tomat Manis
          </div>
          <div style={{ fontSize: 11, color: colors.deepOliveMuted, marginTop: 4 }}>
            ⏱️ 12 Menit • Olahan Sisa
          </div>
        </div>

        {/* Phone Frame */}
        <div style={{ position: "relative", zIndex: 25 }}>
          <PhoneMockup width={400} height={820}>
            <RescueMealScreen
              highlightCard={isCardHighlighted}
              pulseButton={isButtonPulsing}
            />
          </PhoneMockup>
        </div>
      </div>

      {/* Decorative Sparkles */}
      <div
        style={{
          position: "absolute",
          top: 140,
          right: 640,
          transform: `scale(${sp1}) rotate(${frame * 1.1}deg)`,
          opacity: sp1,
          zIndex: 35,
        }}
      >
        <SparkleSticker size={42} color={colors.butterYellow} />
      </div>

      <div
        style={{
          position: "absolute",
          bottom: 180,
          right: 680,
          transform: `scale(${sp2}) rotate(${-frame}deg)`,
          opacity: sp2,
          zIndex: 35,
        }}
      >
        <SparkleSticker size={40} color={colors.tomatoCoral} />
      </div>
    </AbsoluteFill>
  );
};

export default Scene4Rescue;
