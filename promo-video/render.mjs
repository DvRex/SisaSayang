// render.mjs — Remotion render script for SisaSayang promo video
import { bundle } from "@remotion/bundler";
import { renderMedia, selectComposition } from "@remotion/renderer";
import path from "path";
import { fileURLToPath } from "url";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const start = async () => {
  const entryPoint = path.resolve(__dirname, "src/index.ts");
  const outputPath = path.resolve(__dirname, "out/sisasayang-promo.mp4");

  console.log("🎬 SisaSayang Promo Video — Render Pipeline");
  console.log("============================================");
  console.log(`Entry: ${entryPoint}`);
  console.log(`Output: ${outputPath}`);
  console.log("");

  console.log("📦 Step 1/3: Bundling...");
  const bundleLocation = await bundle({
    entryPoint,
    webpackOverride: (config) => config,
  });
  console.log("✅ Bundle created");

  console.log("🎯 Step 2/3: Selecting composition...");
  const composition = await selectComposition({
    serveUrl: bundleLocation,
    id: "SisaSayangPromo",
  });
  console.log(`✅ Composition: ${composition.id} (${composition.durationInFrames} frames, ${composition.fps}fps, ${composition.width}x${composition.height})`);
  console.log(`   Duration: ${(composition.durationInFrames / composition.fps).toFixed(1)}s`);

  console.log("🎥 Step 3/3: Rendering MP4...");
  console.log("   This may take a few minutes...");

  await renderMedia({
    composition,
    serveUrl: bundleLocation,
    codec: "h264",
    outputLocation: outputPath,
    chromiumOptions: {
      enableMultiProcessOnLinux: true,
    },
    onProgress: ({ progress }) => {
      const percent = (progress * 100).toFixed(1);
      process.stdout.write(`\r   Progress: ${percent}%`);
    },
  });

  console.log("");
  console.log("============================================");
  console.log(`✅ Video rendered successfully!`);
  console.log(`📁 Output: ${outputPath}`);
  console.log(`📐 Resolution: ${composition.width}x${composition.height}`);
  console.log(`🎞️  Duration: ${(composition.durationInFrames / composition.fps).toFixed(1)}s`);
  console.log(`⚡ Frame Rate: ${composition.fps} fps`);
};

start().catch((err) => {
  console.error("❌ Render failed:", err);
  process.exit(1);
});
