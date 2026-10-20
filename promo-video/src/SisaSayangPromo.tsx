// src/SisaSayangPromo.tsx — Main composition orchestrating all 5 scenes
import React from "react";
import { AbsoluteFill, Sequence, useCurrentFrame, interpolate } from "remotion";
import { Scene1Problem } from "./scenes/Scene1Problem";
import { Scene2Brand } from "./scenes/Scene2Brand";
import { Scene3App } from "./scenes/Scene3App";
import { Scene4Rescue } from "./scenes/Scene4Rescue";
import { Scene5Ending } from "./scenes/Scene5Ending";
import { AudioLayer } from "./AudioLayer";
import { colors, timing } from "./design-tokens";

const TRANSITION_FRAMES = 15;

export const SisaSayangPromo: React.FC = () => {
  const frame = useCurrentFrame();

  return (
    <AbsoluteFill
      style={{
        backgroundColor: colors.warmCream,
        overflow: "hidden",
      }}
    >
      {/* Synchronized BGM and SFX Audio Layer */}
      <AudioLayer />
      {/* Scene 1: The Problem (0-6s) */}
      <Sequence from={timing.scene1Start} durationInFrames={timing.scene1End - timing.scene1Start + TRANSITION_FRAMES}>
        <SceneWrapper sceneFrame={frame - timing.scene1Start} sceneDuration={timing.scene1End - timing.scene1Start} transitionFrames={TRANSITION_FRAMES}>
          <Scene1Problem />
        </SceneWrapper>
      </Sequence>

      {/* Scene 2: Brand Reveal (6-12s) */}
      <Sequence from={timing.scene2Start - TRANSITION_FRAMES} durationInFrames={timing.scene2End - timing.scene2Start + TRANSITION_FRAMES * 2}>
        <SceneWrapper sceneFrame={frame - timing.scene2Start + TRANSITION_FRAMES} sceneDuration={timing.scene2End - timing.scene2Start} transitionFrames={TRANSITION_FRAMES} fadeIn>
          <Scene2Brand />
        </SceneWrapper>
      </Sequence>

      {/* Scene 3: Meet the App (12-19s) */}
      <Sequence from={timing.scene3Start - TRANSITION_FRAMES} durationInFrames={timing.scene3End - timing.scene3Start + TRANSITION_FRAMES * 2}>
        <SceneWrapper sceneFrame={frame - timing.scene3Start + TRANSITION_FRAMES} sceneDuration={timing.scene3End - timing.scene3Start} transitionFrames={TRANSITION_FRAMES} fadeIn>
          <Scene3App />
        </SceneWrapper>
      </Sequence>

      {/* Scene 4: Rescue Meal (19-26s) */}
      <Sequence from={timing.scene4Start - TRANSITION_FRAMES} durationInFrames={timing.scene4End - timing.scene4Start + TRANSITION_FRAMES * 2}>
        <SceneWrapper sceneFrame={frame - timing.scene4Start + TRANSITION_FRAMES} sceneDuration={timing.scene4End - timing.scene4Start} transitionFrames={TRANSITION_FRAMES} fadeIn>
          <Scene4Rescue />
        </SceneWrapper>
      </Sequence>

      {/* Scene 5: Impact & Ending (26-33s) */}
      <Sequence from={timing.scene5Start - TRANSITION_FRAMES} durationInFrames={timing.scene5End - timing.scene5Start + TRANSITION_FRAMES}>
        <SceneWrapper sceneFrame={frame - timing.scene5Start + TRANSITION_FRAMES} sceneDuration={timing.scene5End - timing.scene5Start} transitionFrames={TRANSITION_FRAMES} fadeIn noFadeOut>
          <Scene5Ending />
        </SceneWrapper>
      </Sequence>
    </AbsoluteFill>
  );
};

// Scene wrapper handles fade in/out transitions between scenes
const SceneWrapper: React.FC<{
  children: React.ReactNode;
  sceneFrame: number;
  sceneDuration: number;
  transitionFrames: number;
  fadeIn?: boolean;
  noFadeOut?: boolean;
}> = ({ children, sceneFrame, sceneDuration, transitionFrames, fadeIn = false, noFadeOut = false }) => {
  let opacity = 1;

  if (fadeIn) {
    opacity = Math.min(
      opacity,
      interpolate(sceneFrame, [0, transitionFrames], [0, 1], {
        extrapolateLeft: "clamp",
        extrapolateRight: "clamp",
      })
    );
  }

  if (!noFadeOut) {
    opacity = Math.min(
      opacity,
      interpolate(
        sceneFrame,
        [sceneDuration + transitionFrames - transitionFrames, sceneDuration + transitionFrames],
        [1, 0],
        {
          extrapolateLeft: "clamp",
          extrapolateRight: "clamp",
        }
      )
    );
  }

  return (
    <AbsoluteFill style={{ opacity }}>
      {children}
    </AbsoluteFill>
  );
};
