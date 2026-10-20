// src/components/SvgIllustrations.tsx — SVG Illustrations & Brand Stickers for SisaSayang
import React from "react";
import { colors } from "../design-tokens";

export interface SvgIllustrationProps extends React.SVGProps<SVGSVGElement> {
  size?: number | string;
  showBadge?: boolean;
  color?: string;
  strokeColor?: string;
}

/**
 * 1. SisaSayangLogo — The splash & hero logo badge:
 * Circular badge with green cooking pot, plant sprout, coral heart, and yellow sparkles.
 */
export const SisaSayangLogo: React.FC<SvgIllustrationProps> = ({
  size = 100,
  showBadge = true,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 120 120"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 12px 28px rgba(41,61,50,0.2))",
        ...style,
      }}
      {...props}
    >
      {showBadge && (
        <>
          {/* Outer soft badge background */}
          <path
            fill={colors.freshGreenContainer}
            d="M60 8 C88.7 8 112 31.3 112 60 C112 88.7 88.7 112 60 112 C31.3 112 8 88.7 8 60 C8 31.3 31.3 8 60 8 Z"
          />

          {/* Delicate badge outline */}
          <path
            fill="none"
            stroke={colors.freshGreen}
            strokeWidth="2.5"
            strokeLinecap="round"
            d="M60 10 C87.6 10 110 32.4 110 60 C110 87.6 87.6 110 60 110 C32.4 110 10 87.6 10 60 C10 32.4 32.4 10 60 10 Z"
          />
        </>
      )}

      {/* Inner bowl / cooking pot body */}
      <path
        fill={colors.freshGreen}
        d="M32 60 C32 77 44.5 91 60 91 C75.5 91 88 77 88 60 L32 60 Z"
      />

      {/* Pot rim */}
      <path
        fill={colors.freshGreenDark}
        d="M28 55 C28 53.3 29.3 52 31 52 L89 52 C90.7 52 92 53.3 92 55 C92 56.7 90.7 58 89 58 L31 58 C29.3 58 28 56.7 28 55 Z"
      />

      {/* Pot handles */}
      <path
        fill="none"
        stroke={colors.freshGreenDark}
        strokeWidth="3.5"
        strokeLinecap="round"
        d="M28 62 C22 62 22 70 28 70"
      />
      <path
        fill="none"
        stroke={colors.freshGreenDark}
        strokeWidth="3.5"
        strokeLinecap="round"
        d="M92 62 C98 62 98 70 92 70"
      />

      {/* Fresh plant sprout rising from pot */}
      {/* Left Leaf */}
      <path
        fill={colors.freshGreenLight}
        d="M59 48 C50 47 44 38 47 30 C54 30 60 37 59 48 Z"
      />
      {/* Right Leaf */}
      <path
        fill={colors.freshGreen}
        d="M61 46 C69 44 74 35 70 28 C64 28 59 36 61 46 Z"
      />
      {/* Stem */}
      <path
        fill="none"
        stroke={colors.freshGreenDark}
        strokeWidth="2.8"
        strokeLinecap="round"
        d="M60 52 C60 45 60 38 60 32"
      />

      {/* Warm heart sticker accent (Sayang) */}
      <path
        fill={colors.tomatoCoral}
        d="M60 78 C59 78 48 71 48 65 C48 61.7 50.7 59 54 59 C56.5 59 58.7 60.5 60 62 C61.3 60.5 63.5 59 66 59 C69.3 59 72 61.7 72 65 C72 71 61 78 60 78 Z"
      />

      {/* Playful Sparkle top right */}
      <path
        fill={colors.butterYellow}
        d="M88 32 L90 26 L96 24 L90 22 L88 16 L86 22 L80 24 L86 26 Z"
      />

      {/* Playful Sparkle top left small */}
      <path
        fill={colors.butterYellow}
        d="M30 38 L31.5 33.5 L36 32 L31.5 30.5 L30 26 L28.5 30.5 L24 32 L28.5 33.5 Z"
      />
    </svg>
  );
};

/**
 * 2. TomatoSticker — Playful tomato sticker with shadow and highlight.
 */
export const TomatoSticker: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Tomato Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M25 12 C34 12 43 18 43 29 C43 40 33 45 24 45 C15 45 5 40 5 29 C5 18 15 12 25 12 Z"
      />
      {/* Tomato Body */}
      <path
        fill={colors.tomatoCoral}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        d="M24 10 C33 10 41 16 41 27 C41 38 32 43 23 43 C14 43 5 38 5 27 C5 16 15 10 24 10 Z"
      />
      {/* Tomato Highlight */}
      <path
        fill={colors.warmCream}
        d="M14 19 C18 15 23 15 25 16 C23 18 17 20 14 24 C13 23 13 20 14 19 Z"
      />
      {/* Stem / Leaf */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.5"
        strokeLinejoin="round"
        d="M24 4 C24 6 23 8 24 10 C21 8 16 9 17 12 C19 12 22 11 24 12 C25 12 28 12 30 12 C31 9 27 8 24 10 C25 8 25 5 24 4 Z"
      />
    </svg>
  );
};

/**
 * 3. CarrotSticker — Fun carrot with green leafy top and stripe details.
 */
export const CarrotSticker: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Carrot Greens */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.5"
        strokeLinejoin="round"
        d="M33 6 C30 7 28 11 29 14 C27 11 23 12 25 16 C27 15 30 15 32 16 C34 13 37 11 38 7 C36 5 34 5 33 6 Z"
      />
      {/* Carrot Body Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M31 18 C33 21 32 23 30 26 L17 44 C15 46 12 45 12 43 C12 40 22 20 24 17 C26 14 29 15 31 18 Z"
      />
      {/* Carrot Body */}
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        d="M29 16 C31 19 30 22 28 24 L16 42 C14 44 12 43 12 41 C12 38 21 18 23 15 C25 13 28 14 29 16 Z"
      />
      {/* Stripes / Texture */}
      <path
        fill="none"
        stroke={colors.tomatoCoral}
        strokeWidth="1.8"
        strokeLinecap="round"
        d="M22 21 L26 23 M19 27 L23 29 M16 34 L19 35"
      />
    </svg>
  );
};

/**
 * 4. EggSticker — Cute fried egg with sunny yolk and highlight.
 */
export const EggSticker: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Egg White Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M26 10 C36 8 43 15 44 25 C45 35 37 42 27 43 C16 44 7 37 7 27 C7 16 16 11 26 10 Z"
      />
      {/* Egg White Body */}
      <path
        fill={colors.warmCreamSurface}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        d="M24 8 C34 6 41 13 42 23 C43 33 35 40 25 41 C14 42 5 35 5 25 C5 14 14 9 24 8 Z"
      />
      {/* Yolk */}
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        d="M22 17 C28 17 33 22 33 28 C33 34 28 39 22 39 C16 39 11 34 11 28 C11 22 16 17 22 17 Z"
      />
      {/* Yolk Highlight */}
      <path
        fill={colors.warmCream}
        d="M18 21 C20 20 23 20 24 21 C22 23 20 24 18 25 C17 24 17 22 18 21 Z"
      />
    </svg>
  );
};

/**
 * 5. PotSticker — Sizzling pan / cooking pot with rising steam.
 */
export const PotSticker: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Pan Handle Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M38 15 L45 8 C46 7 48 9 47 10 L40 17 Z"
      />
      {/* Pan Bowl Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M11 18 h24 c0 10 -5 19 -12 19 c-7 0 -12 -9 -12 -19 z"
      />
      {/* Pan Bowl Body */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.6"
        d="M9 16 h24 c0 10 -5 18 -12 18 c-7 0 -12 -8 -12 -18 z"
      />
      {/* Inside Pan */}
      <path
        fill={colors.butterYellow}
        d="M9 16 c0 -3 5 -5 12 -5 c7 0 12 2 12 5 c0 3 -5 5 -12 5 c-7 0 -12 -2 -12 -5 z"
      />
      {/* Pan Handle */}
      <path
        fill={colors.tomatoCoral}
        stroke={colors.deepOlive}
        strokeWidth="1.5"
        d="M31 16 L43 6 C44 5 46 7 45 8 L33 18 Z"
      />
      {/* Steam / Warmth Lines */}
      <path
        fill="none"
        stroke={colors.freshGreen}
        strokeWidth="1.8"
        strokeLinecap="round"
        d="M17 6 C16 4 18 3 17 1 M23 7 C22 5 24 4 23 2"
      />
    </svg>
  );
};

/**
 * 6. FridgeSticker — Playful mini fridge with sticky notes and handles.
 */
export const FridgeSticker: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 64 64"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Fridge Body Shadow/Back */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M18 8 h28 c4.4 0 8 3.6 8 8 v40 c0 2.2 -1.8 4 -4 4 H20 c-2.2 0 -4 -1.8 -4 -4 V16 c0 -4.4 3.6 -8 8 -8 z"
      />
      {/* Fridge Main Body */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.5"
        d="M16 6 h28 c4.4 0 8 3.6 8 8 v38 c0 3.3 -2.7 6 -6 6 H18 c-3.3 0 -6 -2.7 -6 -6 V14 c0 -4.4 3.6 -8 8 -8 z"
      />
      {/* Top Door / Freezer */}
      <path
        fill={colors.freshGreenContainer}
        stroke={colors.deepOlive}
        strokeWidth="1.2"
        d="M16 8 h28 c3.3 0 6 2.7 6 6 v10 c0 1.1 -0.9 2 -2 2 H14 c-1.1 0 -2 -0.9 -2 -2 V14 c0 -3.3 2.7 -6 6 -6 z"
      />
      {/* Bottom Door / Chiller */}
      <path
        fill={colors.warmCreamSurface}
        stroke={colors.deepOlive}
        strokeWidth="1.2"
        d="M14 29 h34 c1.1 0 2 0.9 2 2 v18 c0 3.3 -2.7 6 -6 6 H18 c-3.3 0 -6 -2.7 -6 -6 V31 c0 -1.1 0.9 -2 2 -2 z"
      />
      {/* Freezer Handle */}
      <path
        fill={colors.deepOlive}
        d="M18 14 h3 c0.6 0 1 0.4 1 1 v6 c0 0.6 -0.4 1 -1 1 h-3 c-0.6 0 -1 -0.4 -1 -1 v-6 c0 -0.6 0.4 -1 1 -1 z"
      />
      {/* Chiller Handle */}
      <path
        fill={colors.deepOlive}
        d="M18 33 h3 c0.6 0 1 0.4 1 1 v10 c0 0.6 -0.4 1 -1 1 h-3 c-0.6 0 -1 -0.4 -1 -1 v-10 c0 -0.6 0.4 -1 1 -1 z"
      />
      {/* Cute Sticky Note Sticker */}
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1"
        d="M33 33 h9 c1.1 0 2 0.9 2 2 v8 c0 1.1 -0.9 2 -2 2 h-9 c-1.1 0 -2 -0.9 -2 -2 v-8 c0 -1.1 0.9 -2 2 -2 z"
      />
      {/* Little Checkmark on Sticky Note */}
      <path
        fill="none"
        stroke={colors.tomatoCoral}
        strokeWidth="1.5"
        strokeLinecap="round"
        strokeLinejoin="round"
        d="M36 37 l2 2 l4 -4"
      />
      {/* Fridge Feet */}
      <path
        fill={colors.deepOlive}
        d="M18 58 h4 v3 c0 0.6 -0.4 1 -1 1 h-2 c-0.6 0 -1 -0.4 -1 -1 v-3 z M40 58 h4 v3 c0 0.6 -0.4 1 -1 1 h-2 c-0.6 0 -1 -0.4 -1 -1 v-3 z"
      />
    </svg>
  );
};

/**
 * 7. SparkleSticker — Decorative star/sparkle shape.
 */
export const SparkleSticker: React.FC<SvgIllustrationProps> = ({
  size = 32,
  color = colors.butterYellow,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 4px 8px rgba(41,61,50,0.15))",
        ...style,
      }}
      {...props}
    >
      <path
        fill={color}
        stroke={colors.deepOlive}
        strokeWidth="1.5"
        strokeLinejoin="round"
        d="M12 2 C12.5 7.5 16.5 11.5 22 12 C16.5 12.5 12.5 16.5 12 22 C11.5 16.5 7.5 12.5 2 12 C7.5 11.5 11.5 7.5 12 2 Z"
      />
    </svg>
  );
};

/**
 * 8. RiceIllustration — Fluffy bowl of steaming warm rice.
 */
export const RiceIllustration: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Bowl Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M9 26 C9 36 17 43 26 43 C35 43 43 36 43 26 Z"
      />
      <path fill={colors.deepOlive} opacity={0.15} d="M19 41 H29 V45 H19 Z" />

      {/* Steam Swirls */}
      <path
        fill="none"
        stroke={colors.freshGreen}
        strokeWidth="1.8"
        strokeLinecap="round"
        d="M18 9 C17 6 19 4 18 2 M24 10 C23 7 25 5 24 3 M30 9 C29 6 31 4 30 2"
      />

      {/* Rice Dome */}
      <path
        fill={colors.warmCreamSurface}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M8 25 C7 17 14 11 24 11 C34 11 41 17 40 25 Z"
      />

      {/* Rice Grains Texture */}
      <path
        fill="none"
        stroke={colors.butterYellow}
        strokeWidth="1.8"
        strokeLinecap="round"
        d="M15 18 C17 17 18 18 19 17 M23 15 C24 14 26 14 27 15 M30 17 C32 16 33 17 34 18 M19 21 C21 20 22 21 23 20 M26 20 C27 21 29 20 30 21"
      />

      {/* Ceramic Bowl Body */}
      <path
        fill={colors.butterYellowContainer}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M7 24 C7 35 15 41 24 41 C33 41 41 35 41 24 H7 Z"
      />

      {/* Bowl Rim Stripe */}
      <path fill={colors.freshGreen} d="M7 24 H41 V27 H7 Z" />

      {/* Bowl Foot */}
      <path fill={colors.deepOlive} d="M18 40 H30 V43 H18 Z" />

      {/* Bowl Highlight */}
      <path
        fill={colors.warmCreamSurface}
        d="M11 29 C11 35 15 38 18 39 C16 37 13 34 13 29 Z"
      />
    </svg>
  );
};

export const RiceSticker = RiceIllustration;

/**
 * 9. ChickenIllustration — Golden roasted chicken drumstick.
 */
export const ChickenIllustration: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Bone Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M11 38 C8 38 7 43 10 45 C12 46 15 44 15 42 L21 34 L17 30 Z"
      />

      {/* Drumstick Meat Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M20 32 C15 26 15 17 22 11 C29 5 39 7 43 14 C47 21 44 30 36 35 C29 39 24 37 20 32 Z"
      />

      {/* Bone */}
      <path
        fill={colors.warmCreamSurface}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M9 36 C7 36 6 40 8 42 C9.5 43.5 12 43 13 41 C14 43 17 42.5 17 40.5 C17 39 16 38 14.5 37.5 L19 30 L16 28 L11 35 C10.5 35 10 36 9 36 Z"
      />

      {/* Drumstick Meat Body */}
      <path
        fill={colors.tomatoCoral}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M18 30 C13 24 13 15 20 9 C27 3 37 5 41 12 C45 19 42 28 34 33 C27 37 22 35 18 30 Z"
      />

      {/* Roasted Patch */}
      <path
        fill={colors.butterYellow}
        d="M23 12 C28 8 35 9 38 15 C41 21 38 27 32 30 C26 33 21 29 20 24 C19 19 20 15 23 12 Z"
      />

      {/* Crispy Texture */}
      <path
        fill="none"
        stroke={colors.deepOlive}
        strokeWidth="1.5"
        strokeLinecap="round"
        d="M25 17 C27 16 29 18 31 17 M27 23 C29 22 32 24 34 23 M23 26 C25 25 27 27 28 26"
      />

      {/* Shine Highlight */}
      <path
        fill={colors.warmCream}
        d="M26 11 C29 9 33 10 34 12 C32 13 28 13 26 14 C25 13 25 12 26 11 Z"
      />

      {/* Herb Garnish */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.2"
        strokeLinejoin="round"
        d="M39 8 C42 7 44 9 43 12 C41 11 39 11 39 8 Z"
      />
    </svg>
  );
};

export const ChickenSticker = ChickenIllustration;

/**
 * 10. TofuIllustration — Fresh diced tofu cubes with scallion garnish.
 */
export const TofuIllustration: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Back Cube Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M24 14 L36 8 L44 13 L44 25 L34 31 L24 25 Z"
      />
      {/* Back Tofu Body */}
      <path
        fill={colors.butterYellowContainer}
        stroke={colors.deepOlive}
        strokeWidth="1.4"
        strokeLinejoin="round"
        d="M23 12 L35 6 L43 11 L43 23 L33 29 L23 23 Z"
      />
      {/* Back Tofu Top */}
      <path fill={colors.warmCreamSurface} d="M23 12 L35 6 L43 11 L32 17 Z" />

      {/* Front Cube Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M10 24 L24 16 L38 24 L38 38 L24 46 L10 38 Z"
      />
      {/* Front Tofu Body */}
      <path
        fill={colors.butterYellowContainer}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M8 22 L22 14 L36 22 L36 36 L22 44 L8 36 Z"
      />
      {/* Front Tofu Top */}
      <path
        fill={colors.warmCreamSurface}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M8 22 L22 14 L36 22 L22 29 Z"
      />
      {/* Center Division */}
      <path stroke={colors.deepOlive} strokeWidth="1.8" d="M22 29 L22 44" />

      {/* Scallion / Herb Garnish */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.2"
        strokeLinejoin="round"
        d="M20 19 C22 18 24 18 25 20 C24 22 21 22 20 21 Z"
      />
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.2"
        strokeLinejoin="round"
        d="M17 21 C18.5 20.5 20 21 20.5 22.5 C19.5 23.5 17.5 23 17 21 Z"
      />

      {/* Highlight Reflection */}
      <path fill={colors.warmCream} d="M12 27 L18 24 L18 29 L12 32 Z" />
    </svg>
  );
};

export const TofuSticker = TofuIllustration;

/**
 * 11. MushroomIllustration — Cute button mushroom with freckles and gills.
 */
export const MushroomIllustration: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Mushroom Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M24 10 C14 10 8 19 8 27 C8 29 11 30 14 30 L18 30 L18 42 C18 44 20 45 24 45 C28 45 30 44 30 42 L30 30 L34 30 C37 30 40 29 40 27 C40 19 34 10 24 10 Z"
      />

      {/* Mushroom Stem */}
      <path
        fill={colors.warmCreamSurface}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M17 26 L17 40 C17 43 20 44 23 44 C26 44 29 43 29 40 L29 26 Z"
      />

      {/* Cap Body */}
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M23 8 C13 8 7 17 7 25 C7 27 10 28 13 28 L33 28 C36 28 39 27 39 25 C39 17 33 8 23 8 Z"
      />

      {/* Under-rim Gills */}
      <path
        fill={colors.warmCream}
        stroke={colors.deepOlive}
        strokeWidth="1.5"
        d="M7 25 C7 29 14 30 23 30 C32 30 39 29 39 25 C39 23 32 23 23 23 C14 23 7 23 7 25 Z"
      />

      {/* Cap Spots */}
      <circle cx="16" cy="17" r="2.5" fill={colors.warmCreamSurface} stroke={colors.deepOlive} strokeWidth="1" />
      <circle cx="29" cy="16" r="2.5" fill={colors.warmCreamSurface} stroke={colors.deepOlive} strokeWidth="1" />
      <circle cx="23" cy="22" r="1.8" fill={colors.warmCreamSurface} stroke={colors.deepOlive} strokeWidth="1" />
    </svg>
  );
};

export const MushroomSticker = MushroomIllustration;

/**
 * 12. SpinachIllustration — Fresh spinach leaves tied with red coral ribbon.
 */
export const SpinachIllustration: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Spinach Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M24 10 C16 9 10 17 11 26 C12 33 18 37 22 44 L28 44 C32 37 38 33 39 26 C40 17 34 9 26 10 Z"
      />

      {/* Left Leaf */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.5"
        strokeLinejoin="round"
        d="M23 26 C15 22 9 15 13 8 C19 5 24 12 24 20 Z"
      />
      <path
        fill="none"
        stroke={colors.butterYellow}
        strokeWidth="1.2"
        strokeLinecap="round"
        d="M15 10 C18 13 21 17 23 22 M16 13 L19 13 M18 17 L21 18"
      />

      {/* Right Leaf */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.5"
        strokeLinejoin="round"
        d="M25 26 C33 22 39 15 35 8 C29 5 24 12 24 20 Z"
      />
      <path
        fill="none"
        stroke={colors.butterYellow}
        strokeWidth="1.2"
        strokeLinecap="round"
        d="M33 10 C30 13 27 17 25 22 M32 13 L29 13 M30 17 L27 18"
      />

      {/* Center Main Leaf */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M24 6 C17 6 13 15 15 25 C17 33 22 38 24 40 C26 38 31 33 33 25 C35 15 31 6 24 6 Z"
      />
      <path
        fill="none"
        stroke={colors.butterYellow}
        strokeWidth="1.5"
        strokeLinecap="round"
        d="M24 8 L24 38"
      />

      {/* Red Ribbon */}
      <path
        fill={colors.tomatoCoral}
        stroke={colors.deepOlive}
        strokeWidth="1.2"
        strokeLinejoin="round"
        d="M21 37 C21 36 27 36 27 37 C27 39 21 39 21 37 Z"
      />
    </svg>
  );
};

export const SpinachSticker = SpinachIllustration;

/**
 * 13. TempeIllustration — Indonesian tempeh block wrapped in banana leaf.
 */
export const TempeIllustration: React.FC<SvgIllustrationProps> = ({
  size = 100,
  style,
  ...props
}) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{
        display: "inline-block",
        verticalAlign: "middle",
        filter: "drop-shadow(0 8px 16px rgba(41,61,50,0.14))",
        ...style,
      }}
      {...props}
    >
      {/* Tempe Shadow */}
      <path
        fill={colors.deepOlive}
        opacity={0.15}
        d="M11 18 L31 10 L43 18 L43 33 L35 41 L15 41 L9 32 Z"
      />

      {/* Banana Leaf Wrap */}
      <path
        fill={colors.freshGreen}
        stroke={colors.deepOlive}
        strokeWidth="1.6"
        strokeLinejoin="round"
        d="M8 26 C7 33 11 39 18 39 L34 39 C39 39 42 35 41 30 L38 24 L31 34 L15 34 Z"
      />

      {/* Tempe Main Block Body */}
      <path
        fill={colors.warmCreamSurface}
        stroke={colors.deepOlive}
        strokeWidth="1.8"
        strokeLinejoin="round"
        d="M9 16 L29 8 L41 16 L41 29 L23 35 L9 27 Z"
      />

      {/* Soybeans on Top */}
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1"
        d="M16 14 C17.5 13 19 14 19 15 C19 16 17.5 16.8 16 16 C14.5 15.2 15 14 16 14 Z"
      />
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1"
        d="M24 12 C25.5 11 27 12 27 13 C27 14 25.5 14.8 24 14 C22.5 13.2 23 12 24 12 Z"
      />
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1"
        d="M32 13 C33.5 12 35 13 35 14 C35 15 33.5 15.8 32 15 C30.5 14.2 31 13 32 13 Z"
      />

      {/* Soybeans on Front Face */}
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1"
        d="M13 20 C14.5 19 16 20 16 21.5 C16 23 14.5 23.5 13 23 C11.5 22.5 12 20 13 20 Z"
      />
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1"
        d="M20 24 C21.5 23 23 24 23 25.5 C23 27 21.5 27.5 20 27 C18.5 26.5 19 24 20 24 Z"
      />
      <path
        fill={colors.butterYellow}
        stroke={colors.deepOlive}
        strokeWidth="1"
        d="M27 21 C28.5 20 30 21 30 22.5 C30 24 28.5 24.5 27 24 C25.5 23.5 26 21 27 21 Z"
      />
    </svg>
  );
};

export const TempeSticker = TempeIllustration;

/**
 * 14. DottedCircle — Decorative dashed circle ring for motion accents.
 */
export const DottedCircle: React.FC<SvgIllustrationProps> = ({
  size = 120,
  strokeColor = colors.deepOliveSubtle,
  style,
  ...props
}) => (
  <svg
    width={size}
    height={size}
    viewBox="0 0 100 100"
    fill="none"
    style={{ ...style }}
    {...props}
  >
    <circle
      cx="50"
      cy="50"
      r="45"
      stroke={strokeColor}
      strokeWidth="2"
      strokeDasharray="4 6"
      strokeLinecap="round"
    />
  </svg>
);
