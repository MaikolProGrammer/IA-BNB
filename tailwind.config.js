
/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/main/resources/templates/**/*.html",
    "./src/main/resources/static/js/**/*.js"
  ],
  darkMode: "class",
  theme: {
    extend: {
      colors: {
        "surface": "#f9f9ff",
        "secondary-fixed": "#d7e5e2",
        "on-secondary-container": "#5a6765",
        "secondary": "#54615f",
        "inverse-on-surface": "#ecf1ff",
        "surface-bright": "#f9f9ff",
        "surface-container-low": "#f0f3ff",
        "tertiary-container": "#003ca3",
        "error": "#ba1a1a",
        "on-error": "#ffffff",
        "primary": "#00352f",
        "on-secondary-fixed": "#121e1c",
        "on-primary-fixed": "#00201c",
        "surface-dim": "#cfdaf2",
        "on-tertiary-fixed-variant": "#003ea8",
        "secondary-fixed-dim": "#bcc9c7",
        "surface-tint": "#2f685f",
        "secondary-container": "#d7e5e2",
        "on-primary-fixed-variant": "#124f47",
        "inverse-primary": "#98d2c7",
        "on-primary-container": "#84bdb2",
        "on-tertiary": "#ffffff",
        "background": "#f9f9ff",
        "primary-fixed-dim": "#98d2c7",
        "on-tertiary-container": "#96afff",
        "on-primary": "#ffffff",
        "error-container": "#ffdad6",
        "surface-container-high": "#dee8ff",
        "on-secondary": "#ffffff",
        "surface-container-lowest": "#ffffff",
        "primary-container": "#0e4d45",
        "primary-fixed": "#b4eee2",
        "on-secondary-fixed-variant": "#3d4947",
        "tertiary-fixed": "#dbe1ff",
        "tertiary-fixed-dim": "#b4c5ff",
        "on-tertiary-fixed": "#00174b",
        "surface-container": "#e7eeff",
        "tertiary": "#002873",
        "on-background": "#111c2d",
        "inverse-surface": "#263143",
        "on-surface-variant": "#404946",
        "surface-container-highest": "#d8e3fb",
        "outline-variant": "#bfc8c5",
        "surface-variant": "#d8e3fb",
        "outline": "#707976",
        "on-surface": "#111c2d",
        "on-error-container": "#93000a"
      },
      borderRadius: {
        DEFAULT: "0.25rem",
        lg: "0.5rem",
        xl: "0.75rem",
        full: "9999px"
      },
      spacing: {
        margin: "2rem",
        "space-md": "1rem",
        "space-lg": "1.5rem",
        gutter: "1.5rem",
        "space-xs": "0.25rem",
        "space-sm": "0.5rem",
        "space-xl": "2rem"
      },
      fontFamily: {
        "headline-lg": ["Plus Jakarta Sans"],
        "headline-xl-mobile": ["Plus Jakarta Sans"],
        "label-sm": ["Plus Jakarta Sans"],
        "headline-md": ["Plus Jakarta Sans"],
        "label-lg": ["Plus Jakarta Sans"],
        "headline-sm": ["Plus Jakarta Sans"],
        "body-lg": ["Plus Jakarta Sans"],
        "body-md": ["Plus Jakarta Sans"],
        "body-sm": ["Plus Jakarta Sans"],
        "headline-xl": ["Plus Jakarta Sans"],
        "label-md": ["Plus Jakarta Sans"]
      },
      fontSize: {
        "headline-lg": ["24px", { lineHeight: "32px", fontWeight: "600" }],
        "headline-xl-mobile": ["26px", { lineHeight: "34px", fontWeight: "700" }],
        "label-sm": ["11px", { lineHeight: "14px", fontWeight: "500" }],
        "headline-md": ["20px", { lineHeight: "28px", fontWeight: "600" }],
        "label-lg": ["14px", { lineHeight: "20px", fontWeight: "600" }],
        "headline-sm": ["18px", { lineHeight: "24px", fontWeight: "600" }],
        "body-lg": ["16px", { lineHeight: "26px", fontWeight: "400" }],
        "body-md": ["14px", { lineHeight: "22px", fontWeight: "400" }],
        "body-sm": ["12px", { lineHeight: "18px", fontWeight: "400" }],
        "headline-xl": ["32px", { lineHeight: "40px", fontWeight: "700" }],
        "label-md": ["12px", { lineHeight: "16px", fontWeight: "600" }]
      }
    }
  },
  plugins: []
};
