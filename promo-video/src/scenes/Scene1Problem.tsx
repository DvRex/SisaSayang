// src/scenes/Scene1Problem.tsx — Scene 1: The Problem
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
  TomatoSticker,
  CarrotSticker,
  EggSticker,
  RiceSticker,
  MushroomSticker,
  SparkleSticker,
  DottedCircle,
} from "../components/SvgIllustrations";
import { colors } from "../design-tokens";

export const Scene1Problem: React.FC = () => {
  const frame = useCurrentFrame();
  const { fps } = useVideoConfig();

  // Background fade & subtle scale
  const bgOpacity = interpolate(frame, [0, 20], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Scene exit transition (Frame 145 - 180)
  const exitProgress = interpolate(frame, [145, 180], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.4, 0, 0.2, 1),
  });
  const sceneScale = interpolate(exitProgress, [0, 1], [1, 0.94]);
  const sceneOpacity = interpolate(exitProgress, [0, 1], [1, 0]);

  // Text 1: "Good food" spring from left (Frame 20 - 55)
  const text1Spring = spring({
    frame: frame - 20,
    fps,
    config: { damping: 14, mass: 0.6, stiffness: 100 },
  });
  const text1X = interpolate(text1Spring, [0, 1], [-140, 0]);
  const text1Opacity = interpolate(frame, [20, 38], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Text 2: "deserves better." spring from right (Frame 40 - 75)
  const text2Spring = spring({
    frame: frame - 40,
    fps,
    config: { damping: 13, mass: 0.6, stiffness: 100 },
  });
  const text2X = interpolate(text2Spring, [0, 1], [140, 0]);
  const text2Opacity = interpolate(frame, [40, 58], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });

  // Coral underline draw under "deserves better" (Frame 55 - 85)
  const underlineProgress = interpolate(frame, [55, 85], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.16, 1, 0.3, 1),
  });

  // Food Stickers Spring entrances
  // 1. Egg (top-left, enters frame 5)
  const eggSpring = spring({
    frame: frame - 5,
    fps,
    config: { damping: 13, mass: 0.7, stiffness: 90 },
  });
  const eggFloat = Math.sin((frame + 10) / 16) * 5;

  // 2. Tomato (top-right, enters frame 10)
  const tomatoSpring = spring({
    frame: frame - 10,
    fps,
    config: { damping: 12, mass: 0.65, stiffness: 95 },
  });
  const tomatoFloat = Math.sin((frame + 30) / 18) * 6;

  // 3. Carrot (bottom-left, enters frame 15)
  const carrotSpring = spring({
    frame: frame - 15,
    fps,
    config: { damping: 14, mass: 0.7, stiffness: 90 },
  });
  const carrotFloat = Math.sin((frame + 50) / 17) * 5;

  // 4. Rice (bottom-right, enters frame 60)
  const riceSpring = spring({
    frame: frame - 60,
    fps,
    config: { damping: 13, mass: 0.65, stiffness: 95 },
  });
  const riceFloat = Math.sin((frame + 70) / 19) * 5;

  // 5. Mushroom (center-right, enters frame 65)
  const mushroomSpring = spring({
    frame: frame - 65,
    fps,
    config: { damping: 14, mass: 0.6, stiffness: 90 },
  });
  const mushroomFloat = Math.sin((frame + 90) / 16) * 5;

  // Sparkles
  const sp1Spring = spring({
    frame: frame - 45,
    fps,
    config: { damping: 11, mass: 0.5 },
  });
  const sp2Spring = spring({
    frame: frame - 60,
    fps,
    config: { damping: 11, mass: 0.5 },
  });
  const sp3Spring = spring({
    frame: frame - 72,
    fps,
    config: { damping: 11, mass: 0.5 },
  });

  return (
    <AbsoluteFill
      style={{
        backgroundColor: colors.warmCream,
        opacity: bgOpacity * sceneOpacity,
        transform: `scale(${sceneScale})`,
        overflow: "hidden",
        fontFamily: "'Nunito', sans-serif",
      }}
    >
      <style>
        {`@import url('https://fonts.googleapis.com/css2?family=Nunito:wght@300;400;500;600;700;800;900&display=swap');`}
      </style>

      {/* Organic background grid / texture overlay */}
      <div
        style={{
          position: "absolute",
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          backgroundImage: `radial-gradient(circle, ${colors.deepOliveSubtle} 1.2px, transparent 1.2px)`,
          backgroundSize: "48px 48px",
          opacity: 0.12,
          pointerEvents: "none",
        }}
      />

      {/* Decorative Warm Blob in Center */}
      <div
        style={{
          position: "absolute",
          left: "50%",
          top: "50%",
          transform: "translate(-50%, -50%)",
          width: 900,
          height: 600,
          borderRadius: "50%",
          background: `radial-gradient(circle, rgba(255, 217, 114, 0.18) 0%, rgba(255, 249, 239, 0) 70%)`,
          pointerEvents: "none",
        }}
      />

      {/* Subtle Dotted Circle Ornaments */}
      <div
        style={{
          position: "absolute",
          top: 140,
          right: 320,
          transform: `rotate(${frame * 0.2}deg)`,
          opacity: 0.35,
        }}
      >
        <DottedCircle size={180} strokeColor={colors.freshGreen} />
      </div>

      <div
        style={{
          position: "absolute",
          bottom: 120,
          left: 280,
          transform: `rotate(${-frame * 0.15}deg)`,
          opacity: 0.3,
        }}
      >
        <DottedCircle size={220} strokeColor={colors.tomatoCoral} />
      </div>

      {/* Floating Food Collage */}
      {/* 1. Egg Sticker (Top Left) */}
      <div
        style={{
          position: "absolute",
          top: 210,
          left: 310,
          transform: `translate(${interpolate(eggSpring, [0, 1], [-120, 0])}px, ${
            interpolate(eggSpring, [0, 1], [-80, 0]) + eggFloat
          }px) rotate(${interpolate(eggSpring, [0, 1], [-30, -10])}deg) scale(${eggSpring})`,
          opacity: eggSpring,
        }}
      >
        <EggSticker size={130} />
      </div>

      {/* 2. Tomato Sticker (Top Right) */}
      <div
        style={{
          position: "absolute",
          top: 190,
          right: 300,
          transform: `translate(${interpolate(tomatoSpring, [0, 1], [130, 0])}px, ${
            interpolate(tomatoSpring, [0, 1], [-90, 0]) + tomatoFloat
          }px) rotate(${interpolate(tomatoSpring, [0, 1], [25, 12])}deg) scale(${tomatoSpring})`,
          opacity: tomatoSpring,
        }}
      >
        <TomatoSticker size={145} />
      </div>

      {/* 3. Carrot Sticker (Bottom Left) */}
      <div
        style={{
          position: "absolute",
          bottom: 220,
          left: 320,
          transform: `translate(${interpolate(carrotSpring, [0, 1], [-140, 0])}px, ${
            interpolate(carrotSpring, [0, 1], [90, 0]) + carrotFloat
          }px) rotate(${interpolate(carrotSpring, [0, 1], [-20, 18])}deg) scale(${carrotSpring})`,
          opacity: carrotSpring,
        }}
      >
        <CarrotSticker size={150} />
      </div>

      {/* 4. Rice Bowl Sticker (Bottom Right) */}
      <div
        style={{
          position: "absolute",
          bottom: 200,
          right: 340,
          transform: `translate(${interpolate(riceSpring, [0, 1], [140, 0])}px, ${
            interpolate(riceSpring, [0, 1], [90, 0]) + riceFloat
          }px) rotate(${interpolate(riceSpring, [0, 1], [20, -8])}deg) scale(${riceSpring})`,
          opacity: riceSpring,
        }}
      >
        <RiceSticker size={155} />
      </div>

      {/* 5. Mushroom Sticker (Center Right) */}
      <div
        style={{
          position: "absolute",
          top: 480,
          right: 210,
          transform: `translate(${interpolate(mushroomSpring, [0, 1], [120, 0])}px, ${
            mushroomFloat
          }px) rotate(${interpolate(mushroomSpring, [0, 1], [35, -14])}deg) scale(${mushroomSpring})`,
          opacity: mushroomSpring,
        }}
      >
        <MushroomSticker size={120} />
      </div>

      {/* Sparkles */}
      <div
        style={{
          position: "absolute",
          top: 260,
          left: 540,
          transform: `scale(${sp1Spring}) rotate(${frame * 0.8}deg)`,
          opacity: sp1Spring,
        }}
      >
        <SparkleSticker size={42} color={colors.butterYellow} />
      </div>

      <div
        style={{
          position: "absolute",
          bottom: 280,
          right: 560,
          transform: `scale(${sp2Spring}) rotate(${-frame * 0.7}deg)`,
          opacity: sp2Spring,
        }}
      >
        <SparkleSticker size={38} color={colors.freshGreen} />
      </div>

      <div
        style={{
          position: "absolute",
          top: 420,
          left: 230,
          transform: `scale(${sp3Spring}) rotate(${frame * 0.9}deg)`,
          opacity: sp3Spring,
        }}
      >
        <SparkleSticker size={32} color={colors.tomatoCoral} />
      </div>

      {/* Central Editorial Typography */}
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
          zIndex: 10,
        }}
      >
        {/* Subtle Category Pill Tag */}
        <div
          style={{
            backgroundColor: colors.freshGreenContainer,
            color: colors.freshGreenDark,
            padding: "8px 22px",
            borderRadius: 30,
            fontSize: 20,
            fontWeight: 800,
            letterSpacing: 1.5,
            textTransform: "uppercase",
            marginBottom: 26,
            opacity: interpolate(frame, [15, 35], [0, 1], {
              extrapolateLeft: "clamp",
              extrapolateRight: "clamp",
            }),
            transform: `translateY(${interpolate(frame, [15, 35], [20, 0], {
              extrapolateLeft: "clamp",
              extrapolateRight: "clamp",
            })}px)`,
            boxShadow: "0 4px 14px rgba(110, 170, 120, 0.18)",
          }}
        >
          Food Waste Awareness
        </div>

        {/* Line 1: "Good food" */}
        <div
          style={{
            fontSize: 108,
            fontWeight: 900,
            color: colors.deepOlive,
            lineHeight: 1.05,
            letterSpacing: "-0.03em",
            transform: `translateX(${text1X}px)`,
            opacity: text1Opacity,
            textShadow: "0 4px 24px rgba(41, 61, 50, 0.08)",
          }}
        >
          Good food
        </div>

        {/* Line 2 Container with Underline */}
        <div
          style={{
            position: "relative",
            fontSize: 108,
            fontWeight: 900,
            color: colors.deepOlive,
            lineHeight: 1.05,
            letterSpacing: "-0.03em",
            transform: `translateX(${text2X}px)`,
            opacity: text2Opacity,
            marginTop: 6,
            textShadow: "0 4px 24px rgba(41, 61, 50, 0.08)",
          }}
        >
          <span>deserves better.</span>

          {/* Animated Coral Underline */}
          <div
            style={{
              position: "absolute",
              bottom: -12,
              left: 0,
              height: 9,
              width: `${underlineProgress * 100}%`,
              backgroundColor: colors.tomatoCoral,
              borderRadius: 5,
              boxShadow: "0 4px 12px rgba(244, 124, 104, 0.4)",
            }}
          />
        </div>

        {/* Supporting Editorial Caption */}
        <div
          style={{
            marginTop: 48,
            fontSize: 26,
            fontWeight: 600,
            color: colors.deepOliveMuted,
            opacity: interpolate(frame, [70, 95], [0, 1], {
              extrapolateLeft: "clamp",
              extrapolateRight: "clamp",
            }),
            transform: `translateY(${interpolate(frame, [70, 95], [20, 0], {
              extrapolateLeft: "clamp",
              extrapolateRight: "clamp",
            })}px)`,
            display: "flex",
            alignItems: "center",
            gap: 12,
          }}
        >
          <span>Setiap gigitan punya cerita, jangan biarkan berakhir di tempat sampah.</span>
        </div>
      </div>
    </AbsoluteFill>
  );
};

export default Scene1Problem;
