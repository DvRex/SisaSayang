// src/design-tokens.ts — SisaSayang Brand Design Tokens

export const colors = {
  freshGreen: "#6EAA78",
  freshGreenDark: "#4A7D53",
  freshGreenLight: "#8EC497",
  freshGreenContainer: "#E8F4EB",

  warmCream: "#FFF9EF",
  warmCreamSurface: "#FFFDF8",
  warmCreamCard: "#FFF7EA",

  butterYellow: "#FFD972",
  butterYellowDark: "#C79E2E",
  butterYellowContainer: "#FFF5D6",

  tomatoCoral: "#F47C68",
  tomatoCoralDark: "#D35541",
  tomatoCoralContainer: "#FDECE8",

  deepOlive: "#293D32",
  deepOliveMuted: "#5A6F62",
  deepOliveSubtle: "#8EA196",

  white: "#FFFFFF",
  black: "#000000",
} as const;

export const fonts = {
  heading: "'Nunito', sans-serif",
  body: "'Nunito', sans-serif",
} as const;

// Timing constants (in frames at 30fps)
export const FPS = 30;
export const timing = {
  scene1Start: 0,
  scene1End: 6 * FPS,        // 180 frames = 6s

  scene2Start: 6 * FPS,
  scene2End: 12 * FPS,       // 360 frames = 12s

  scene3Start: 12 * FPS,
  scene3End: 19 * FPS,       // 570 frames = 19s

  scene4Start: 19 * FPS,
  scene4End: 26 * FPS,       // 780 frames = 26s

  scene5Start: 26 * FPS,
  scene5End: 33 * FPS,       // 990 frames = 33s
} as const;
