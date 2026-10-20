import React from "react";
import { colors, fonts } from "../design-tokens";

export interface PhoneMockupProps {
  children?: React.ReactNode;
  width?: number; // default 340
  height?: number;
  activeTab?: "home" | "inventory" | "rescue" | "history";
  showNavBar?: boolean;
  showStatusBar?: boolean;
  time?: string;
  style?: React.CSSProperties;
  className?: string;
}

export const PhoneMockup: React.FC<PhoneMockupProps> = ({
  children,
  width = 340,
  height: propHeight,
  activeTab = "home",
  showNavBar = true,
  showStatusBar = true,
  time = "12:30",
  style,
  className,
}) => {
  // Proportional scaling based on width if height not provided
  const height = propHeight ?? Math.round(width * 2.12);
  const outerRadius = 40;
  const bezel = 11;
  const innerRadius = 30;

  return (
    <div
      className={className}
      style={{
        width,
        height,
        position: "relative",
        boxSizing: "border-box",
        backgroundColor: colors.deepOlive,
        borderRadius: outerRadius,
        padding: bezel,
        boxShadow:
          "0 28px 70px rgba(41, 61, 50, 0.36), 0 10px 24px rgba(41, 61, 50, 0.2), inset 0 0 0 1.5px rgba(255, 255, 255, 0.15), inset 0 2px 5px rgba(255, 255, 255, 0.22)",
        display: "flex",
        flexDirection: "column",
        userSelect: "none",
        fontFamily: fonts.body,
        ...style,
      }}
    >
      {/* Speaker ear slit on top bezel */}
      <div
        style={{
          position: "absolute",
          top: 5,
          left: "50%",
          transform: "translateX(-50%)",
          width: 44,
          height: 3.5,
          backgroundColor: "rgba(255, 255, 255, 0.18)",
          borderRadius: 2,
        }}
      />

      {/* Screen Area */}
      <div
        style={{
          width: "100%",
          height: "100%",
          backgroundColor: colors.warmCream,
          borderRadius: innerRadius,
          overflow: "hidden",
          display: "flex",
          flexDirection: "column",
          position: "relative",
        }}
      >
        {/* Status Bar */}
        {showStatusBar && (
          <div
            style={{
              height: 32,
              paddingLeft: 18,
              paddingRight: 18,
              paddingTop: 4,
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              zIndex: 30,
              backgroundColor: "transparent",
              color: colors.deepOlive,
              fontSize: 12,
              fontWeight: 700,
              letterSpacing: -0.2,
            }}
          >
            {/* Clock Time */}
            <span>{time}</span>

            {/* Front Camera Notch */}
            <div
              style={{
                position: "absolute",
                top: 7,
                left: "50%",
                transform: "translateX(-50%)",
                width: 13,
                height: 13,
                backgroundColor: colors.deepOlive,
                borderRadius: "50%",
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                boxShadow: "inset 0 0 0 1px rgba(255, 255, 255, 0.12)",
              }}
            >
              {/* Lens shine */}
              <div
                style={{
                  width: 4,
                  height: 4,
                  borderRadius: "50%",
                  backgroundColor: "#405448",
                }}
              />
            </div>

            {/* Status Icons: Signal, Wifi, Battery */}
            <div
              style={{
                display: "flex",
                alignItems: "center",
                gap: 6,
              }}
            >
              {/* Cellular Signal Icon */}
              <svg width="14" height="12" viewBox="0 0 14 12" fill="none">
                <rect x="0.5" y="8" width="2" height="4" rx="0.5" fill={colors.deepOlive} />
                <rect x="3.5" y="6" width="2" height="6" rx="0.5" fill={colors.deepOlive} />
                <rect x="6.5" y="4" width="2" height="8" rx="0.5" fill={colors.deepOlive} />
                <rect x="9.5" y="1" width="2" height="11" rx="0.5" fill={colors.deepOlive} />
              </svg>

              {/* Wi-Fi Icon */}
              <svg width="14" height="12" viewBox="0 0 14 12" fill="none">
                <path
                  d="M1 3.5C4.5 0.5 9.5 0.5 13 3.5M3 6C5.5 3.8 8.5 3.8 11 6M5 8.5C6.2 7.4 7.8 7.4 9 8.5M7 11.5H7.01"
                  stroke={colors.deepOlive}
                  strokeWidth="1.5"
                  strokeLinecap="round"
                />
              </svg>

              {/* Battery Icon */}
              <svg width="20" height="11" viewBox="0 0 20 11" fill="none">
                <rect
                  x="0.75"
                  y="0.75"
                  width="15.5"
                  height="9.5"
                  rx="2.5"
                  stroke={colors.deepOlive}
                  strokeWidth="1.2"
                />
                <rect x="2.5" y="2.5" width="11" height="6" rx="1.5" fill={colors.freshGreenDark} />
                <path
                  d="M17.5 4C18.2 4 18.5 4.5 18.5 5.5C18.5 6.5 18.2 7 17.5 7"
                  stroke={colors.deepOlive}
                  strokeWidth="1.2"
                  strokeLinecap="round"
                />
              </svg>
            </div>
          </div>
        )}

        {/* Screen Children / Content Area */}
        <div
          style={{
            flex: 1,
            overflowY: "auto",
            overflowX: "hidden",
            position: "relative",
            display: "flex",
            flexDirection: "column",
          }}
        >
          {children}
        </div>

        {/* Bottom Nav Bar */}
        {showNavBar && (
          <div
            style={{
              height: 62,
              backgroundColor: colors.warmCreamSurface,
              borderTop: `1px solid rgba(41, 61, 50, 0.08)`,
              display: "flex",
              alignItems: "center",
              justifyContent: "space-around",
              paddingLeft: 6,
              paddingRight: 6,
              paddingBottom: 6,
              boxSizing: "border-box",
              zIndex: 25,
            }}
          >
            {/* Tab 1: Beranda */}
            <NavBarItem
              label="Beranda"
              isActive={activeTab === "home"}
              icon={
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <path
                    d="M3 10.5L12 3L21 10.5V20C21 20.6 20.6 21 20 21H15V14H9V21H4C3.4 21 3 20.6 3 20V10.5Z"
                    fill={activeTab === "home" ? colors.freshGreenDark : "none"}
                    stroke={activeTab === "home" ? colors.freshGreenDark : colors.deepOliveSubtle}
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  />
                </svg>
              }
            />

            {/* Tab 2: Kulkas / Inventory */}
            <NavBarItem
              label="Kulkas"
              isActive={activeTab === "inventory"}
              icon={
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <rect
                    x="5"
                    y="3"
                    width="14"
                    height="18"
                    rx="3"
                    fill={activeTab === "inventory" ? colors.freshGreenDark : "none"}
                    stroke={activeTab === "inventory" ? colors.freshGreenDark : colors.deepOliveSubtle}
                    strokeWidth="2"
                  />
                  <line
                    x1="5"
                    y1="9.5"
                    x2="19"
                    y2="9.5"
                    stroke={activeTab === "inventory" ? colors.warmCream : colors.deepOliveSubtle}
                    strokeWidth="1.8"
                  />
                  <line
                    x1="8"
                    y1="6"
                    x2="8"
                    y2="7.5"
                    stroke={activeTab === "inventory" ? colors.warmCream : colors.deepOliveSubtle}
                    strokeWidth="2"
                    strokeLinecap="round"
                  />
                  <line
                    x1="8"
                    y1="12.5"
                    x2="8"
                    y2="15.5"
                    stroke={activeTab === "inventory" ? colors.warmCream : colors.deepOliveSubtle}
                    strokeWidth="2"
                    strokeLinecap="round"
                  />
                </svg>
              }
            />

            {/* Tab 3: Rescue Meal */}
            <NavBarItem
              label="Penyelamat"
              isActive={activeTab === "rescue"}
              icon={
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <path
                    d="M12 2C8.7 2 6 4.7 6 8C6 9.4 6.5 10.7 7.3 11.7C6.5 12.5 6 13.7 6 15C6 17.2 7.8 19 10 19H14C16.2 19 18 17.2 18 15C18 13.7 17.5 12.5 16.7 11.7C17.5 10.7 18 9.4 18 8C18 4.7 15.3 2 12 2Z"
                    fill={activeTab === "rescue" ? colors.freshGreenDark : "none"}
                    stroke={activeTab === "rescue" ? colors.freshGreenDark : colors.deepOliveSubtle}
                    strokeWidth="2"
                    strokeLinecap="round"
                  />
                  <path
                    d="M8 21H16"
                    stroke={activeTab === "rescue" ? colors.freshGreenDark : colors.deepOliveSubtle}
                    strokeWidth="2"
                    strokeLinecap="round"
                  />
                </svg>
              }
            />

            {/* Tab 4: Riwayat */}
            <NavBarItem
              label="Riwayat"
              isActive={activeTab === "history"}
              icon={
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <circle
                    cx="12"
                    cy="12"
                    r="8.5"
                    fill={activeTab === "history" ? colors.freshGreenContainer : "none"}
                    stroke={activeTab === "history" ? colors.freshGreenDark : colors.deepOliveSubtle}
                    strokeWidth="2"
                  />
                  <polyline
                    points="12 7 12 12 15.5 14"
                    stroke={activeTab === "history" ? colors.freshGreenDark : colors.deepOliveSubtle}
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  />
                </svg>
              }
            />
          </div>
        )}

        {/* Android Home Indicator Pill */}
        <div
          style={{
            position: "absolute",
            bottom: 4,
            left: "50%",
            transform: "translateX(-50%)",
            width: 80,
            height: 3,
            backgroundColor: "rgba(41, 61, 50, 0.28)",
            borderRadius: 2,
            zIndex: 35,
            pointerEvents: "none",
          }}
        />
      </div>
    </div>
  );
};

interface NavBarItemProps {
  label: string;
  icon: React.ReactNode;
  isActive: boolean;
}

const NavBarItem: React.FC<NavBarItemProps> = ({ label, icon, isActive }) => {
  return (
    <div
      style={{
        display: "flex",
        flexDirection: "column",
        alignItems: "center",
        justifyContent: "center",
        flex: 1,
        cursor: "pointer",
        paddingTop: 4,
      }}
    >
      {/* Capsule indicator on active item */}
      <div
        style={{
          width: 44,
          height: 24,
          borderRadius: 12,
          backgroundColor: isActive ? colors.freshGreenContainer : "transparent",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          transition: "background-color 0.2s ease",
        }}
      >
        {icon}
      </div>

      <span
        style={{
          fontSize: 9.5,
          fontWeight: isActive ? 800 : 600,
          color: isActive ? colors.deepOlive : colors.deepOliveSubtle,
          marginTop: 2,
          letterSpacing: -0.1,
        }}
      >
        {label}
      </span>
    </div>
  );
};
