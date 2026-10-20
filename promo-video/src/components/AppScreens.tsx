import React from "react";
import { colors, fonts } from "../design-tokens";
import {
  CarrotSticker,
  ChickenIllustration,
  EggSticker,
  FridgeSticker,
  MushroomIllustration,
  RiceIllustration,
  SparkleSticker,
  SpinachIllustration,
  TempeIllustration,
  TofuIllustration,
  TomatoSticker,
} from "./SvgIllustrations";

export interface ScreenMockupProps {
  style?: React.CSSProperties;
  className?: string;
}

// ============================================================================
// 1. HomeScreenMockup
// ============================================================================
export const HomeScreenMockup: React.FC<ScreenMockupProps> = ({
  style,
  className,
}) => {
  return (
    <div
      className={className}
      style={{
        backgroundColor: colors.warmCream,
        minHeight: "100%",
        padding: "14px 14px 20px 14px",
        boxSizing: "border-box",
        display: "flex",
        flexDirection: "column",
        gap: 13,
        fontFamily: fonts.body,
        color: colors.deepOlive,
        ...style,
      }}
    >
      {/* 1. Washi tape masthead & greeting */}
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start" }}>
        <div style={{ flex: 1 }}>
          {/* Washi Tape Badge */}
          <div
            style={{
              display: "inline-flex",
              alignItems: "center",
              gap: 4,
              backgroundColor: colors.butterYellow,
              padding: "3px 8px",
              borderRadius: 6,
              transform: "rotate(-1.5deg)",
              boxShadow: "0 1px 3px rgba(41, 61, 50, 0.12)",
              border: "1px dashed rgba(41, 61, 50, 0.22)",
            }}
          >
            <SparkleSticker size={12} />
            <span
              style={{
                fontSize: 8.5,
                fontWeight: 800,
                color: colors.deepOlive,
                letterSpacing: 0.6,
                textTransform: "uppercase",
              }}
            >
              Catatan Dapur Kos • Vol. 1
            </span>
          </div>

          {/* Heading Greeting */}
          <h1
            style={{
              margin: "8px 0 2px 0",
              fontSize: 18,
              fontWeight: 800,
              color: colors.deepOlive,
              letterSpacing: -0.4,
              lineHeight: 1.2,
            }}
          >
            Halo, Chef Dapur! 🍳
          </h1>

          <p
            style={{
              margin: 0,
              fontSize: 10.5,
              fontWeight: 500,
              color: colors.deepOliveMuted,
              lineHeight: 1.35,
            }}
          >
            Misi hari ini: selamatkan makanan, rawat dompet kosmu.
          </p>
        </div>

        {/* Fridge sticker badge top right */}
        <div
          style={{
            width: 44,
            height: 44,
            borderRadius: 14,
            backgroundColor: colors.warmCreamSurface,
            border: `1.5px solid rgba(41, 61, 50, 0.12)`,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            transform: "rotate(2deg)",
            boxShadow: "0 2px 6px rgba(41, 61, 50, 0.08)",
            marginLeft: 8,
            flexShrink: 0,
          }}
        >
          <FridgeSticker size={32} />
        </div>
      </div>

      {/* 2. Rescue Radar Card */}
      <div
        style={{
          backgroundColor: colors.tomatoCoralContainer,
          borderRadius: "20px 10px 20px 10px",
          border: `1.5px solid rgba(244, 124, 104, 0.45)`,
          padding: "12px 14px",
          display: "flex",
          flexDirection: "column",
          gap: 10,
          boxShadow: "0 4px 14px rgba(244, 124, 104, 0.15)",
        }}
      >
        {/* Radar Header */}
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
          <div
            style={{
              display: "inline-flex",
              alignItems: "center",
              gap: 4,
              backgroundColor: colors.tomatoCoral,
              padding: "3px 8px",
              borderRadius: 6,
              transform: "rotate(-1deg)",
            }}
          >
            <span style={{ fontSize: 9, fontWeight: 800, color: colors.white, letterSpacing: 0.3 }}>
              ⚠️ SIAGA PENYELAMATAN (3 BAHAN)
            </span>
          </div>
          <TomatoSticker size={26} />
        </div>

        <div>
          <div style={{ fontSize: 13, fontWeight: 800, color: colors.deepOlive, letterSpacing: -0.2 }}>
            Bahan ini harus segera diolah!
          </div>
          <div style={{ fontSize: 10, color: colors.deepOliveMuted, marginTop: 1 }}>
            Prioritaskan memasak bahan berikut sebelum rusak:
          </div>
        </div>

        {/* Urgent items list */}
        <div style={{ display: "flex", flexDirection: "column", gap: 6 }}>
          {/* Urgent Item 1 */}
          <div
            style={{
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              backgroundColor: colors.warmCreamSurface,
              borderRadius: 10,
              padding: "6px 10px",
              border: "1px solid rgba(41, 61, 50, 0.08)",
            }}
          >
            <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
              <div
                style={{
                  width: 28,
                  height: 28,
                  borderRadius: 7,
                  backgroundColor: colors.freshGreenContainer,
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                }}
              >
                <SpinachIllustration size={20} />
              </div>
              <div>
                <div style={{ fontSize: 11, fontWeight: 700, color: colors.deepOlive }}>Bayam Hijau</div>
                <div style={{ fontSize: 9, color: colors.deepOliveSubtle }}>1 ikat • Chiller Kulkas</div>
              </div>
            </div>
            <span
              style={{
                fontSize: 10,
                fontWeight: 900,
                color: colors.tomatoCoralDark,
                backgroundColor: colors.tomatoCoralContainer,
                padding: "3px 7px",
                borderRadius: 6,
                border: `1px solid rgba(244, 124, 104, 0.4)`,
              }}
            >
              Sisa 1 hari!
            </span>
          </div>

          {/* Urgent Item 2 */}
          <div
            style={{
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              backgroundColor: colors.warmCreamSurface,
              borderRadius: 10,
              padding: "6px 10px",
              border: "1px solid rgba(41, 61, 50, 0.08)",
            }}
          >
            <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
              <div
                style={{
                  width: 28,
                  height: 28,
                  borderRadius: 7,
                  backgroundColor: colors.butterYellowContainer,
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                }}
              >
                <EggSticker size={20} />
              </div>
              <div>
                <div style={{ fontSize: 11.5, fontWeight: 800, color: colors.deepOlive }}>Telur Ayam</div>
                <div style={{ fontSize: 9.5, color: colors.deepOliveSubtle }}>2 butir • Rak Pintu</div>
              </div>
            </div>
            <span
              style={{
                fontSize: 10,
                fontWeight: 900,
                color: colors.tomatoCoralDark,
                backgroundColor: colors.tomatoCoralContainer,
                padding: "3px 7px",
                borderRadius: 6,
                border: `1px solid rgba(244, 124, 104, 0.4)`,
              }}
            >
              Hari ini!
            </span>
          </div>
        </div>

        {/* Bottom CTA text */}
        <div
          style={{
            textAlign: "right",
            fontSize: 10,
            fontWeight: 800,
            color: colors.tomatoCoralDark,
            cursor: "pointer",
          }}
        >
          Periksa Seluruh Dapur →
        </div>
      </div>

      {/* 3. Sticker Metric Chips */}
      <div style={{ display: "flex", gap: 8, width: "100%" }}>
        {/* Metric 1 */}
        <div
          style={{
            flex: 1,
            backgroundColor: colors.warmCreamSurface,
            borderRadius: 14,
            padding: "8px 9px",
            border: "1.2px solid rgba(41, 61, 50, 0.12)",
            transform: "rotate(-1.2deg)",
            boxShadow: "0 2px 6px rgba(41, 61, 50, 0.05)",
          }}
        >
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <span style={{ fontSize: 9, fontWeight: 700, color: colors.deepOliveMuted }}>Bahan Aktif</span>
            <EggSticker size={16} />
          </div>
          <div style={{ fontSize: 18, fontWeight: 900, color: colors.deepOlive, marginTop: 2 }}>8</div>
        </div>

        {/* Metric 2 */}
        <div
          style={{
            flex: 1,
            backgroundColor: colors.freshGreenContainer,
            borderRadius: 14,
            padding: "8px 9px",
            border: `1.2px solid rgba(110, 170, 120, 0.4)`,
            transform: "rotate(1deg)",
            boxShadow: "0 2px 6px rgba(110, 170, 120, 0.08)",
          }}
        >
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <span style={{ fontSize: 9, fontWeight: 700, color: colors.freshGreenDark }}>Stok Segar</span>
            <CarrotSticker size={16} />
          </div>
          <div style={{ fontSize: 18, fontWeight: 900, color: colors.freshGreenDark, marginTop: 2 }}>5</div>
        </div>

        {/* Metric 3 */}
        <div
          style={{
            flex: 1,
            backgroundColor: colors.tomatoCoralContainer,
            borderRadius: 14,
            padding: "8px 9px",
            border: `1.2px solid rgba(244, 124, 104, 0.4)`,
            transform: "rotate(-0.8deg)",
            boxShadow: "0 2px 6px rgba(244, 124, 104, 0.08)",
          }}
        >
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <span style={{ fontSize: 9, fontWeight: 700, color: colors.tomatoCoralDark }}>Perlu Dicek</span>
            <TomatoSticker size={16} />
          </div>
          <div style={{ fontSize: 18, fontWeight: 900, color: colors.tomatoCoralDark, marginTop: 2 }}>3</div>
        </div>
      </div>

      {/* 4. Action Buttons Strip */}
      <div style={{ display: "flex", gap: 8, marginTop: 2 }}>
        {/* Catat Bahan Baru (Primary Green) */}
        <div
          style={{
            flex: 1.3,
            height: 44,
            backgroundColor: colors.freshGreen,
            borderRadius: 14,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            gap: 6,
            color: colors.white,
            fontWeight: 800,
            fontSize: 11.5,
            boxShadow: "0 4px 12px rgba(110, 170, 120, 0.35)",
            cursor: "pointer",
          }}
        >
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none">
            <path d="M12 5V19M5 12H19" stroke="#FFF" strokeWidth="2.5" strokeLinecap="round" />
          </svg>
          <span>Catat Bahan Baru</span>
        </div>

        {/* Buka Kulkas (Secondary Outline) */}
        <div
          style={{
            flex: 1,
            height: 44,
            backgroundColor: colors.warmCreamSurface,
            borderRadius: 14,
            border: `1.5px solid ${colors.freshGreen}`,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            gap: 6,
            color: colors.freshGreenDark,
            fontWeight: 800,
            fontSize: 11.5,
            cursor: "pointer",
          }}
        >
          <FridgeSticker size={18} />
          <span>Buka Kulkas</span>
        </div>
      </div>
    </div>
  );
};

// ============================================================================
// 2. InventoryScreenMockup
// ============================================================================
export const InventoryScreenMockup: React.FC<ScreenMockupProps> = ({
  style,
  className,
}) => {
  const categories = [
    { label: "Semua", active: true, count: 8 },
    { label: "🥬 Sayuran", active: false },
    { label: "🍗 Protein", active: false },
    { label: "🌾 Karbo", active: false },
  ];

  const inventoryItems = [
    {
      name: "Bayam Hijau",
      qty: "1 ikat",
      loc: "Chiller",
      status: "Sisa 1 hari!",
      statusType: "urgent",
      illustration: <SpinachIllustration size={38} />,
    },
    {
      name: "Telur Ayam",
      qty: "6 butir",
      loc: "Rak Pintu",
      status: "Sisa 2 hari",
      statusType: "warning",
      illustration: <EggSticker size={38} />,
    },
    {
      name: "Tempe Segar",
      qty: "1 papan",
      loc: "Chiller",
      status: "Sisa 3 hari",
      statusType: "warning",
      illustration: <TempeIllustration size={38} />,
    },
    {
      name: "Ayam Potong",
      qty: "250 gram",
      loc: "Freezer",
      status: "Sisa 5 hari",
      statusType: "safe",
      illustration: <ChickenIllustration size={38} />,
    },
    {
      name: "Tahu Putih",
      qty: "1 kotak",
      loc: "Chiller",
      status: "Hari ini!",
      statusType: "urgent",
      illustration: <TofuIllustration size={38} />,
    },
    {
      name: "Jamur Tiram",
      qty: "1 bungkus",
      loc: "Chiller",
      status: "Sisa 4 hari",
      statusType: "safe",
      illustration: <MushroomIllustration size={38} />,
    },
  ];

  return (
    <div
      className={className}
      style={{
        backgroundColor: colors.warmCream,
        minHeight: "100%",
        padding: "14px 14px 60px 14px",
        boxSizing: "border-box",
        position: "relative",
        display: "flex",
        flexDirection: "column",
        gap: 12,
        fontFamily: fonts.body,
        color: colors.deepOlive,
        ...style,
      }}
    >
      {/* Masthead Header */}
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <div>
          <h2 style={{ margin: 0, fontSize: 17, fontWeight: 800, color: colors.deepOlive }}>
            Koleksi Dapur
          </h2>
          <p style={{ margin: "2px 0 0 0", fontSize: 10, color: colors.deepOliveMuted }}>
            Pantau & rawat persediaan bahanmu
          </p>
        </div>
        <div
          style={{
            backgroundColor: colors.freshGreenContainer,
            color: colors.freshGreenDark,
            fontSize: 9,
            fontWeight: 800,
            padding: "3px 8px",
            borderRadius: 8,
            border: `1px solid rgba(110, 170, 120, 0.3)`,
          }}
        >
          📦 8 Bahan
        </div>
      </div>

      {/* Category Filter Pills */}
      <div style={{ display: "flex", gap: 5, overflowX: "hidden" }}>
        {categories.map((c, i) => (
          <div
            key={i}
            style={{
              padding: "4px 9px",
              borderRadius: 16,
              fontSize: 10,
              fontWeight: 700,
              backgroundColor: c.active ? colors.freshGreen : colors.warmCreamSurface,
              color: c.active ? colors.white : colors.deepOlive,
              border: c.active ? "none" : "1px solid rgba(41, 61, 50, 0.12)",
              whiteSpace: "nowrap",
              cursor: "pointer",
            }}
          >
            {c.label} {c.count ? `(${c.count})` : ""}
          </div>
        ))}
      </div>

      {/* Grid of Food Cards */}
      <div
        style={{
          display: "grid",
          gridTemplateColumns: "1fr 1fr",
          gap: 9,
        }}
      >
        {inventoryItems.map((item, index) => {
          const badgeStyles =
            item.statusType === "urgent"
              ? { bg: colors.tomatoCoralContainer, color: colors.tomatoCoralDark, border: `1px solid rgba(244, 124, 104, 0.35)` }
              : item.statusType === "warning"
              ? { bg: colors.butterYellowContainer, color: colors.butterYellowDark, border: `1px solid rgba(255, 217, 114, 0.45)` }
              : { bg: colors.freshGreenContainer, color: colors.freshGreenDark, border: `1px solid rgba(110, 170, 120, 0.35)` };

          return (
            <div
              key={index}
              style={{
                backgroundColor: colors.warmCreamSurface,
                borderRadius: 14,
                padding: "10px 8px",
                border: "1.2px solid rgba(41, 61, 50, 0.09)",
                display: "flex",
                flexDirection: "column",
                alignItems: "center",
                textAlign: "center",
                position: "relative",
                boxShadow: "0 2px 5px rgba(41, 61, 50, 0.04)",
              }}
            >
              {/* Illustration */}
              <div
                style={{
                  width: 48,
                  height: 48,
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  marginBottom: 4,
                }}
              >
                {item.illustration}
              </div>

              {/* Food Name & Quantity */}
              <div style={{ fontSize: 12.5, fontWeight: 800, color: colors.deepOlive }}>
                {item.name}
              </div>
              <div style={{ fontSize: 10, color: colors.deepOliveSubtle, marginTop: 1 }}>
                {item.qty} • {item.loc}
              </div>

              {/* Expiry Badge — Enhanced readability */}
              <div
                style={{
                  marginTop: 6,
                  fontSize: 10,
                  fontWeight: 900,
                  backgroundColor: badgeStyles.bg,
                  color: badgeStyles.color,
                  border: badgeStyles.border,
                  padding: "3px 8px",
                  borderRadius: 8,
                  letterSpacing: 0.2,
                }}
              >
                {item.status}
              </div>
            </div>
          );
        })}
      </div>

      {/* FAB Button at bottom right */}
      <div
        style={{
          position: "absolute",
          bottom: 12,
          right: 14,
          backgroundColor: colors.freshGreen,
          color: colors.white,
          borderRadius: 20,
          padding: "8px 14px",
          display: "flex",
          alignItems: "center",
          gap: 5,
          fontSize: 11,
          fontWeight: 800,
          boxShadow: "0 4px 14px rgba(110, 170, 120, 0.5)",
          cursor: "pointer",
        }}
      >
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
          <path d="M12 5V19M5 12H19" stroke="#FFF" strokeWidth="2.5" strokeLinecap="round" />
        </svg>
        <span>Catat Bahan</span>
      </div>
    </div>
  );
};

// ============================================================================
// 3. RescueMealScreenMockup & RescueMealDetailMockup
// ============================================================================
export interface RescueMealScreenProps extends ScreenMockupProps {
  showDetail?: boolean;
  highlightCard?: boolean;
  pulseButton?: boolean;
}

export const RescueMealScreenMockup: React.FC<RescueMealScreenProps> = ({
  showDetail = false,
  highlightCard = false,
  pulseButton = false,
  style,
  className,
}) => {
  if (showDetail) {
    return <RescueMealDetailMockup style={style} className={className} />;
  }

  const recipes = [
    {
      id: "recipe_nasgor",
      name: "Nasi Goreng Penyelamat",
      desc: "Menu sakti anak kos untuk olah sisa nasi dingin, telur, dan bumbu dapur.",
      time: "15 min",
      portions: "1 porsi",
      badge: "Bisa Dimasak!",
      badgeBg: colors.freshGreenContainer,
      badgeColor: colors.freshGreenDark,
      illustration: <RiceIllustration size={44} />,
      tag: "Resep Praktis",
    },
    {
      id: "recipe_omelet",
      name: "Omelet Sayur Kos",
      desc: "Perpaduan telur kocok dengan sisa bayam kulkas yang gurih & renyah.",
      time: "10 min",
      portions: "1 porsi",
      badge: "Bisa Dimasak!",
      badgeBg: colors.freshGreenContainer,
      badgeColor: colors.freshGreenDark,
      illustration: <EggSticker size={44} />,
      tag: "Siap Olah",
    },
    {
      id: "recipe_tumis_tahu_tempe",
      name: "Tumis Tahu Tempe Kecap",
      desc: "Lauk berprotein tinggi, manis gurih meresap, dan awet disimpan di kulkas.",
      time: "15 min",
      portions: "2 porsi",
      badge: "Kurang 1 Bahan",
      badgeBg: colors.butterYellowContainer,
      badgeColor: colors.butterYellowDark,
      illustration: <TofuIllustration size={44} />,
      tag: "Menu Favorit",
    },
  ];

  return (
    <div
      className={className}
      style={{
        backgroundColor: colors.warmCream,
        minHeight: "100%",
        padding: "14px 14px 20px 14px",
        boxSizing: "border-box",
        display: "flex",
        flexDirection: "column",
        gap: 12,
        fontFamily: fonts.body,
        color: colors.deepOlive,
        ...style,
      }}
    >
      {/* Header */}
      <div>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
          <h2 style={{ margin: 0, fontSize: 17, fontWeight: 800, color: colors.deepOlive }}>
            Misi Penyelamatan 🍳
          </h2>
          <span
            style={{
              fontSize: 9,
              fontWeight: 800,
              backgroundColor: colors.butterYellowContainer,
              color: colors.butterYellowDark,
              padding: "3px 8px",
              borderRadius: 8,
              border: `1px solid rgba(255, 217, 114, 0.5)`,
            }}
          >
            ✨ 3 Rekomendasi
          </span>
        </div>
        <p style={{ margin: "2px 0 0 0", fontSize: 10, color: colors.deepOliveMuted }}>
          Olah bahan sebelum kedaluwarsa jadi hidangan lezat.
        </p>
      </div>

      {/* Recipe Cards List */}
      <div style={{ display: "flex", flexDirection: "column", gap: 10 }}>
        {recipes.map((r) => (
          <div
            key={r.id}
            style={{
              backgroundColor: colors.warmCreamSurface,
              borderRadius: 16,
              padding: "12px 12px",
              border: "1.2px solid rgba(41, 61, 50, 0.1)",
              display: "flex",
              flexDirection: "column",
              gap: 8,
              boxShadow: "0 2px 7px rgba(41, 61, 50, 0.04)",
              cursor: "pointer",
            }}
          >
            {/* Top row: Illustration + Title + Match Badge */}
            <div style={{ display: "flex", gap: 10, alignItems: "center" }}>
              <div
                style={{
                  width: 50,
                  height: 50,
                  borderRadius: 12,
                  backgroundColor: colors.warmCreamCard,
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  flexShrink: 0,
                  border: "1px solid rgba(41, 61, 50, 0.08)",
                }}
              >
                {r.illustration}
              </div>

              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                  <div
                    style={{
                      fontSize: 13,
                      fontWeight: 900,
                      color: colors.deepOlive,
                      letterSpacing: -0.2,
                    }}
                  >
                    {r.name}
                  </div>
                </div>

                <div
                  style={{
                    fontSize: 9.5,
                    color: colors.deepOliveMuted,
                    marginTop: 2,
                    lineHeight: 1.3,
                  }}
                >
                  {r.desc}
                </div>
              </div>
            </div>

            {/* Meta tags & match badge row */}
            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                paddingTop: 6,
                borderTop: "1px dashed rgba(41, 61, 50, 0.08)",
              }}
            >
              <div style={{ display: "flex", gap: 6, fontSize: 10, color: colors.deepOliveSubtle }}>
                <span>⏱ {r.time}</span>
                <span>•</span>
                <span>🍽 {r.portions}</span>
                <span>•</span>
                <span style={{ color: colors.freshGreenDark, fontWeight: 800 }}>{r.tag}</span>
              </div>

              <span
                style={{
                  fontSize: 9.5,
                  fontWeight: 900,
                  backgroundColor: r.badgeBg,
                  color: r.badgeColor,
                  padding: "3px 8px",
                  borderRadius: 8,
                  border: `1px solid ${r.badgeColor}40`,
                }}
              >
                {r.badge}
              </span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

// ============================================================================
// Expanded Recipe Detail View
// ============================================================================
export const RescueMealDetailMockup: React.FC<ScreenMockupProps> = ({
  style,
  className,
}) => {
  const ingredients = [
    { name: "1 porsi Nasi Dingin", checked: true, hint: "Tersedia di Meja" },
    { name: "1 butir Telur Ayam", checked: true, hint: "Tersedia di Kulkas" },
    { name: "1 ikat Bayam Hijau", checked: true, hint: "Segera Kedaluwarsa!" },
    { name: "2 siung Bawang Merah", checked: true, hint: "Tersedia" },
    { name: "1 sdm Kecap Manis", checked: true, hint: "Tersedia di Rak" },
  ];

  const steps = [
    "Cincang halus bawang merah dan cabai rawit.",
    "Panaskan sedikit minyak, tumis bumbu cincang hingga harum semerbak.",
    "Orak-arik telur di tepi wajan, masukkan irisan daun bayam.",
    "Masukkan nasi dingin, beri kecap manis, garam, dan lada secukupnya.",
    "Aduk rata dengan api sedang hingga matang meresap. Sajikan selagi hangat!",
  ];

  return (
    <div
      className={className}
      style={{
        backgroundColor: colors.warmCream,
        minHeight: "100%",
        padding: "12px 14px 24px 14px",
        boxSizing: "border-box",
        display: "flex",
        flexDirection: "column",
        gap: 12,
        fontFamily: fonts.body,
        color: colors.deepOlive,
        ...style,
      }}
    >
      {/* Top Bar with back arrow */}
      <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
        <div
          style={{
            width: 28,
            height: 28,
            borderRadius: 8,
            backgroundColor: colors.warmCreamSurface,
            border: "1px solid rgba(41, 61, 50, 0.1)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            fontSize: 14,
            fontWeight: 800,
            cursor: "pointer",
          }}
        >
          ←
        </div>
        <div style={{ fontSize: 13, fontWeight: 800, color: colors.deepOlive }}>
          Detail Penyelamatan
        </div>
      </div>

      {/* Hero Recipe Card */}
      <div
        style={{
          backgroundColor: colors.warmCreamSurface,
          borderRadius: 16,
          padding: 12,
          border: "1.2px solid rgba(41, 61, 50, 0.1)",
          display: "flex",
          alignItems: "center",
          gap: 12,
          boxShadow: "0 2px 8px rgba(41, 61, 50, 0.05)",
        }}
      >
        <div
          style={{
            width: 56,
            height: 56,
            borderRadius: 14,
            backgroundColor: colors.warmCreamCard,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            flexShrink: 0,
            border: "1px solid rgba(41, 61, 50, 0.08)",
          }}
        >
          <RiceIllustration size={48} />
        </div>

        <div>
          <div style={{ fontSize: 13.5, fontWeight: 900, color: colors.deepOlive }}>
            Nasi Goreng Penyelamat
          </div>
          <div style={{ fontSize: 9.5, color: colors.deepOliveMuted, marginTop: 2 }}>
            ⏱ 15 menit • 🍽 1 porsi • 💰 Hemat Rp15.000
          </div>
          <div
            style={{
              display: "inline-block",
              marginTop: 4,
              fontSize: 8.5,
              fontWeight: 800,
              backgroundColor: colors.freshGreenContainer,
              color: colors.freshGreenDark,
              padding: "2px 6px",
              borderRadius: 5,
            }}
          >
            ✓ 100% Bahan Siap Dimasak
          </div>
        </div>
      </div>

      {/* Ingredients List with Checkboxes */}
      <div
        style={{
          backgroundColor: colors.warmCreamSurface,
          borderRadius: 14,
          padding: 12,
          border: "1.2px solid rgba(41, 61, 50, 0.1)",
        }}
      >
        <div style={{ fontSize: 11, fontWeight: 800, color: colors.deepOlive, marginBottom: 8 }}>
          Bahan yang Digunakan (5/5 Tersedia)
        </div>

        <div style={{ display: "flex", flexDirection: "column", gap: 6 }}>
          {ingredients.map((ing, idx) => (
            <div
              key={idx}
              style={{
                display: "flex",
                alignItems: "center",
                justifyContent: "space-between",
                fontSize: 10,
              }}
            >
              <div style={{ display: "flex", alignItems: "center", gap: 6 }}>
                <div
                  style={{
                    width: 14,
                    height: 14,
                    borderRadius: 4,
                    backgroundColor: colors.freshGreen,
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                    color: colors.white,
                    fontSize: 9,
                    fontWeight: 800,
                  }}
                >
                  ✓
                </div>
                <span style={{ fontWeight: 600, color: colors.deepOlive }}>{ing.name}</span>
              </div>
              <span
                style={{
                  fontSize: 8.5,
                  color: ing.hint.includes("Kedaluwarsa") ? colors.tomatoCoralDark : colors.freshGreenDark,
                  fontWeight: 700,
                }}
              >
                {ing.hint}
              </span>
            </div>
          ))}
        </div>
      </div>

      {/* Numbered Steps */}
      <div
        style={{
          backgroundColor: colors.warmCreamSurface,
          borderRadius: 14,
          padding: 12,
          border: "1.2px solid rgba(41, 61, 50, 0.1)",
        }}
      >
        <div style={{ fontSize: 11, fontWeight: 800, color: colors.deepOlive, marginBottom: 8 }}>
          Langkah Memasak
        </div>

        <div style={{ display: "flex", flexDirection: "column", gap: 7 }}>
          {steps.map((step, idx) => (
            <div key={idx} style={{ display: "flex", gap: 8, fontSize: 9.5, lineHeight: 1.35 }}>
              <span
                style={{
                  width: 16,
                  height: 16,
                  borderRadius: "50%",
                  backgroundColor: colors.butterYellow,
                  color: colors.deepOlive,
                  fontSize: 9,
                  fontWeight: 800,
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  flexShrink: 0,
                }}
              >
                {idx + 1}
              </span>
              <span style={{ color: colors.deepOliveMuted, flex: 1 }}>{step}</span>
            </div>
          ))}
        </div>
      </div>

      {/* CTA Button: Masak Sekarang! */}
      <div
        style={{
          height: 44,
          backgroundColor: colors.freshGreen,
          borderRadius: 14,
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          gap: 6,
          color: colors.white,
          fontSize: 12,
          fontWeight: 800,
          boxShadow: "0 4px 14px rgba(110, 170, 120, 0.4)",
          cursor: "pointer",
          marginTop: 2,
        }}
      >
        <span>Masak Sekarang! 🍳</span>
      </div>
    </div>
  );
};

// ============================================================================
// 4. HistoryScreenMockup
// ============================================================================
export const HistoryScreenMockup: React.FC<ScreenMockupProps> = ({
  style,
  className,
}) => {
  const historyEntries = [
    {
      recipe: "Nasi Goreng Penyelamat",
      date: "Hari Ini, 12:15",
      rating: 5,
      ingredients: ["🌾 Nasi", "🥚 Telur", "🥬 Bayam", "🧄 Bawang"],
      savedCount: "3 bahan diselamatkan",
    },
    {
      recipe: "Omelet Sayur Kos",
      date: "Kemarin, 19:40",
      rating: 5,
      ingredients: ["🥚 Telur", "🥕 Wortel", "🧄 Bawang"],
      savedCount: "2 bahan diselamatkan",
    },
    {
      recipe: "Tumis Tahu Tempe Kecap",
      date: "14 Okt, 13:00",
      rating: 4,
      ingredients: ["🧊 Tahu", "🌿 Tempe", "🧂 Kecap"],
      savedCount: "2 bahan diselamatkan",
    },
    {
      recipe: "Sop Bening Sayur",
      date: "12 Okt, 18:30",
      rating: 5,
      ingredients: ["🥕 Wortel", "🥔 Kentang", "🧄 Bawang"],
      savedCount: "3 bahan diselamatkan",
    },
  ];

  return (
    <div
      className={className}
      style={{
        backgroundColor: colors.warmCream,
        minHeight: "100%",
        padding: "14px 14px 20px 14px",
        boxSizing: "border-box",
        display: "flex",
        flexDirection: "column",
        gap: 12,
        fontFamily: fonts.body,
        color: colors.deepOlive,
        ...style,
      }}
    >
      {/* Masthead */}
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <div>
          <h2 style={{ margin: 0, fontSize: 17, fontWeight: 800, color: colors.deepOlive }}>
            Buku Riwayat
          </h2>
          <p style={{ margin: "2px 0 0 0", fontSize: 10, color: colors.deepOliveMuted }}>
            Jurnal penyelamatan & evaluasi dapur kos
          </p>
        </div>
        <div
          style={{
            backgroundColor: colors.freshGreenContainer,
            color: colors.freshGreenDark,
            fontSize: 9,
            fontWeight: 800,
            padding: "3px 8px",
            borderRadius: 8,
            border: `1px solid rgba(110, 170, 120, 0.3)`,
          }}
        >
          📖 12 Catatan
        </div>
      </div>

      {/* Summary Bento Tray */}
      <div style={{ display: "flex", gap: 8 }}>
        {/* Card 1: Saved Count */}
        <div
          style={{
            flex: 1,
            backgroundColor: colors.freshGreenContainer,
            borderRadius: 14,
            padding: "10px 10px",
            border: `1.2px solid rgba(110, 170, 120, 0.35)`,
          }}
        >
          <div style={{ display: "flex", alignItems: "center", gap: 5 }}>
            <span style={{ fontSize: 12 }}>✨</span>
            <span style={{ fontSize: 9, fontWeight: 800, color: colors.freshGreenDark }}>
              Terselamatkan
            </span>
          </div>
          <div style={{ fontSize: 16, fontWeight: 900, color: colors.freshGreenDark, marginTop: 3 }}>
            28 Bahan
          </div>
          <div style={{ fontSize: 8.5, color: colors.deepOliveMuted, marginTop: 1 }}>
            Total Masakan: 12
          </div>
        </div>

        {/* Card 2: Money Saved */}
        <div
          style={{
            flex: 1,
            backgroundColor: colors.butterYellowContainer,
            borderRadius: 14,
            padding: "10px 10px",
            border: `1.2px solid rgba(255, 217, 114, 0.45)`,
          }}
        >
          <div style={{ display: "flex", alignItems: "center", gap: 5 }}>
            <span style={{ fontSize: 12 }}>💰</span>
            <span style={{ fontSize: 9, fontWeight: 800, color: colors.butterYellowDark }}>
              Dompet Hemat
            </span>
          </div>
          <div style={{ fontSize: 16, fontWeight: 900, color: colors.butterYellowDark, marginTop: 3 }}>
            Rp142.500
          </div>
          <div style={{ fontSize: 8.5, color: colors.deepOliveMuted, marginTop: 1 }}>
            Efisiensi 94%
          </div>
        </div>
      </div>

      {/* Timeline Section Title */}
      <div style={{ fontSize: 11, fontWeight: 800, color: colors.deepOlive, marginTop: 2 }}>
        Linimasa Masakan
      </div>

      {/* Timeline List */}
      <div style={{ display: "flex", flexDirection: "column", gap: 9 }}>
        {historyEntries.map((item, index) => (
          <div
            key={index}
            style={{
              backgroundColor: colors.warmCreamSurface,
              borderRadius: 14,
              padding: "10px 12px",
              border: "1.2px solid rgba(41, 61, 50, 0.09)",
              display: "flex",
              flexDirection: "column",
              gap: 5,
              boxShadow: "0 2px 6px rgba(41, 61, 50, 0.03)",
            }}
          >
            {/* Header: Name + Date */}
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
              <span style={{ fontSize: 11.5, fontWeight: 800, color: colors.deepOlive }}>
                {item.recipe}
              </span>
              <span style={{ fontSize: 8.5, color: colors.deepOliveSubtle }}>{item.date}</span>
            </div>

            {/* Stars rating */}
            <div style={{ display: "flex", alignItems: "center", gap: 2, fontSize: 11 }}>
              {Array.from({ length: 5 }).map((_, i) => (
                <span
                  key={i}
                  style={{
                    color: i < item.rating ? colors.butterYellow : "rgba(41, 61, 50, 0.15)",
                  }}
                >
                  ★
                </span>
              ))}
            </div>

            {/* Used Ingredients pills */}
            <div style={{ display: "flex", flexWrap: "wrap", gap: 4, marginTop: 2 }}>
              {item.ingredients.map((ing, i) => (
                <span
                  key={i}
                  style={{
                    fontSize: 8.5,
                    backgroundColor: colors.warmCreamCard,
                    color: colors.deepOliveMuted,
                    padding: "2px 5px",
                    borderRadius: 4,
                    border: "1px solid rgba(41, 61, 50, 0.08)",
                  }}
                >
                  {ing}
                </span>
              ))}
            </div>

            {/* Impact tag */}
            <div
              style={{
                fontSize: 8.5,
                fontWeight: 700,
                color: colors.freshGreenDark,
                marginTop: 2,
              }}
            >
              🌱 {item.savedCount}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

// Aliases matching promo scene requirements
export const HomeScreen = HomeScreenMockup;
export const InventoryScreen = InventoryScreenMockup;
export const RescueMealScreen = RescueMealScreenMockup;
export const HistoryScreen = HistoryScreenMockup;
export const RescueMealDetail = RescueMealDetailMockup;

export const AppScreens = {
  HomeScreen: HomeScreenMockup,
  InventoryScreen: InventoryScreenMockup,
  RescueMealScreen: RescueMealScreenMockup,
  RescueMealDetail: RescueMealDetailMockup,
  HistoryScreen: HistoryScreenMockup,
  HomeScreenMockup,
  InventoryScreenMockup,
  RescueMealScreenMockup,
  RescueMealDetailMockup,
  HistoryScreenMockup,
};

export default AppScreens;


