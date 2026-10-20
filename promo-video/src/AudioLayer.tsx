// src/AudioLayer.tsx — Synchronized Audio & Sound Design Layer for SisaSayang Promo
import React from "react";
import { Audio, Sequence, staticFile, useCurrentFrame, interpolate } from "remotion";

export const AudioLayer: React.FC = () => {
  const frame = useCurrentFrame();

  // BGM Volume Envelope: gentle fade in, subtle ducking during app interaction, fade out at end
  const bgmVolume = interpolate(
    frame,
    [0, 25, 360, 420, 540, 600, 780, 850, 960, 990],
    [0, 0.75, 0.75, 0.62, 0.62, 0.75, 0.75, 0.82, 0.82, 0.0],
    {
      extrapolateLeft: "clamp",
      extrapolateRight: "clamp",
    }
  );

  return (
    <>
      {/* 1. Main Background Music Track (33.0s, 110 BPM, G Major) */}
      <Audio
        src={staticFile("audio/bgm.wav")}
        volume={bgmVolume}
      />

      {/* ============================================================== */}
      {/* SCENE 1: THE PROBLEM (Frames 0 - 180)                          */}
      {/* ============================================================== */}
      {/* Egg sticker pop */}
      <Sequence from={12} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.55} />
      </Sequence>

      {/* Text entrance "Good food" whoosh */}
      <Sequence from={20} durationInFrames={20}>
        <Audio src={staticFile("audio/sfx_whoosh.wav")} volume={0.35} />
      </Sequence>

      {/* Tomato sticker pop */}
      <Sequence from={28} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.55} />
      </Sequence>

      {/* Carrot sticker pop */}
      <Sequence from={36} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.55} />
      </Sequence>

      {/* Text entrance "deserves better." whoosh */}
      <Sequence from={45} durationInFrames={20}>
        <Audio src={staticFile("audio/sfx_whoosh.wav")} volume={0.4} />
      </Sequence>

      {/* Underline draw sparkle shimmer */}
      <Sequence from={52} durationInFrames={30}>
        <Audio src={staticFile("audio/sfx_sparkle.wav")} volume={0.45} />
      </Sequence>

      {/* Rice sticker pop */}
      <Sequence from={60} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.5} />
      </Sequence>

      {/* Mushroom sticker pop */}
      <Sequence from={68} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.5} />
      </Sequence>

      {/* Scene 1 -> Scene 2 Transition Whoosh */}
      <Sequence from={165} durationInFrames={25}>
        <Audio src={staticFile("audio/sfx_whoosh.wav")} volume={0.5} />
      </Sequence>

      {/* ============================================================== */}
      {/* SCENE 2: BRAND REVEAL (Frames 180 - 360)                       */}
      {/* ============================================================== */}
      {/* SisaSayang brand emblem spring entrance */}
      <Sequence from={195} durationInFrames={25}>
        <Audio src={staticFile("audio/sfx_whoosh_up.wav")} volume={0.65} />
      </Sequence>

      {/* Logo halo pulse ring & sparkle chime */}
      <Sequence from={210} durationInFrames={35}>
        <Audio src={staticFile("audio/sfx_sparkle.wav")} volume={0.6} />
      </Sequence>

      {/* Orbiting food stickers staggered entrance */}
      <Sequence from={215} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={222} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={230} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={238} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={246} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={254} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.45} />
      </Sequence>

      {/* SisaSayang wordmark typewriter ripple */}
      <Sequence from={250} durationInFrames={20}>
        <Audio src={staticFile("audio/sfx_ui_click.wav")} volume={0.45} />
      </Sequence>

      {/* Tagline reveal shimmer */}
      <Sequence from={280} durationInFrames={30}>
        <Audio src={staticFile("audio/sfx_sparkle.wav")} volume={0.45} />
      </Sequence>

      {/* Scene 2 -> Scene 3 Transition Whoosh */}
      <Sequence from={345} durationInFrames={25}>
        <Audio src={staticFile("audio/sfx_whoosh.wav")} volume={0.5} />
      </Sequence>

      {/* ============================================================== */}
      {/* SCENE 3: MEET THE APP (Frames 360 - 570)                       */}
      {/* ============================================================== */}
      {/* Phone mockup rises from bottom */}
      <Sequence from={365} durationInFrames={25}>
        <Audio src={staticFile("audio/sfx_whoosh_up.wav")} volume={0.6} />
      </Sequence>

      {/* Phone settles - tactile haptic tap */}
      <Sequence from={380} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_ui_click.wav")} volume={0.55} />
      </Sequence>

      {/* Callout 1: "Track your kitchen" */}
      <Sequence from={395} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_ui_click.wav")} volume={0.5} />
      </Sequence>

      {/* Screen swipe inside phone: Home -> Inventory */}
      <Sequence from={430} durationInFrames={20}>
        <Audio src={staticFile("audio/sfx_whoosh.wav")} volume={0.45} />
      </Sequence>

      {/* Callout 2: "Know what's expiring" */}
      <Sequence from={450} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_ui_click.wav")} volume={0.5} />
      </Sequence>

      {/* Callout 3: "Never waste food again" positive chime */}
      <Sequence from={480} durationInFrames={30}>
        <Audio src={staticFile("audio/sfx_recipe_match.wav")} volume={0.55} />
      </Sequence>

      {/* Scene 3 -> Scene 4 Transition Whoosh */}
      <Sequence from={555} durationInFrames={25}>
        <Audio src={staticFile("audio/sfx_whoosh.wav")} volume={0.5} />
      </Sequence>

      {/* ============================================================== */}
      {/* SCENE 4: RESCUE MEAL (Frames 570 - 780)                        */}
      {/* ============================================================== */}
      {/* Phone enters showing RescueMealScreen */}
      <Sequence from={575} durationInFrames={25}>
        <Audio src={staticFile("audio/sfx_whoosh_up.wav")} volume={0.6} />
      </Sequence>

      {/* Headline "Turn leftovers into meals" */}
      <Sequence from={610} durationInFrames={20}>
        <Audio src={staticFile("audio/sfx_whoosh.wav")} volume={0.45} />
      </Sequence>

      {/* Food particles floating into phone */}
      <Sequence from={630} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.4} />
      </Sequence>
      <Sequence from={645} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.4} />
      </Sequence>
      <Sequence from={660} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.4} />
      </Sequence>

      {/* Recipe card highlight glow - positive match chime */}
      <Sequence from={670} durationInFrames={30}>
        <Audio src={staticFile("audio/sfx_recipe_match.wav")} volume={0.6} />
      </Sequence>

      {/* Recipe action button pulse - tactile click */}
      <Sequence from={690} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_ui_click.wav")} volume={0.5} />
      </Sequence>

      {/* Ingredient tag pills pop in */}
      <Sequence from={710} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={725} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={740} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.45} />
      </Sequence>

      {/* Scene 4 -> Scene 5 Transition Whoosh */}
      <Sequence from={765} durationInFrames={25}>
        <Audio src={staticFile("audio/sfx_whoosh.wav")} volume={0.55} />
      </Sequence>

      {/* ============================================================== */}
      {/* SCENE 5: IMPACT & ENDING (Frames 780 - 990)                    */}
      {/* ============================================================== */}
      {/* Finale background transition */}
      <Sequence from={785} durationInFrames={25}>
        <Audio src={staticFile("audio/sfx_whoosh.wav")} volume={0.45} />
      </Sequence>

      {/* 7 food stickers converging into wreath garland */}
      <Sequence from={800} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={808} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={816} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={824} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={832} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_sticker.wav")} volume={0.45} />
      </Sequence>
      <Sequence from={840} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_pop_light.wav")} volume={0.45} />
      </Sequence>

      {/* SisaSayang finale logo spring */}
      <Sequence from={820} durationInFrames={25}>
        <Audio src={staticFile("audio/sfx_whoosh_up.wav")} volume={0.65} />
      </Sequence>

      {/* 8-Sparkle burst explosion! */}
      <Sequence from={850} durationInFrames={45}>
        <Audio src={staticFile("audio/sfx_magic_burst.wav")} volume={0.7} />
      </Sequence>

      {/* Headline "Save food. Make it matter." grand resonant bell chord */}
      <Sequence from={860} durationInFrames={90}>
        <Audio src={staticFile("audio/sfx_final_bell.wav")} volume={0.75} />
      </Sequence>

      {/* Segera Hadir / Coming Soon CTA pill snap */}
      <Sequence from={875} durationInFrames={15}>
        <Audio src={staticFile("audio/sfx_ui_click.wav")} volume={0.55} />
      </Sequence>
    </>
  );
};
