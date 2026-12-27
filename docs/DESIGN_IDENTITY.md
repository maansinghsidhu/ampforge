# AmpForge — Design Identity & Visual System

## 1. Brand Mood & Archetype
- **App:** AmpForge (`com.northfield.ampforge`)
- **Archetype:** **High-Contrast Industrial Blueprint** (precision electrical field instrument + dark/light technical drafting clipboard)
- **UX Navigation Paradigm:** **Split-Pane Field Clipboard**
  - On compact phones (`< 600dp` width): Top sticky **Blueprint Telemetry Viewport** (interactive Conduit Cross-Section Packing Canvas OR Voltage-Drop Phase Vector & Slider) paired with a crisp **3-Mode Workbench Switcher** (`Conduit Fill`, `Voltage Drop`, `Job Clipboard`) and a **Jobsite Control Sheet** below with zero keyboard overlap.
  - On expanded tablets / landscape (`>= 600dp` width): Side-by-side **Split-Pane Field Clipboard** — Left 48% live interactive Canvas + NEC compliance telemetry readout; Right 52% tactile controls, wire bundle editor, and saved feeder runs.

## 2. Verified Color System (WCAG AA >= 4.5:1)
All foreground/background text and button pairs meet or exceed **4.5:1** contrast (most >= 6.0:1). Signature high-visibility accents (`#E65100` Safety Orange, `#1E88E5` Blueprint Cobalt) anchor graphical indicators, conductor rings, and containers, while accessible darker/lighter text-safe shades handle ink on surfaces:

| Token | Light Mode | Dark Mode | Role & Contrast Notes |
|---|---|---|---|
| `surface` / `background` | `#F6F7F9` | `#0F1419` | Drafting paper / Midnight panelboard |
| `surfaceContainer` | `#ECEEF2` | `#171F28` | Tactile input trays & clipboard cards |
| `surfaceContainerHigh` | `#E1E5EC` | `#1F2A36` | Interactive chips & table headers |
| `onSurface` | `#11161C` | `#F0F4F8` | Primary ink (~16.5:1 Light, ~15.4:1 Dark) |
| `onSurfaceVariant` | `#44505E` | `#A5B3C2` | Secondary labels (~7.6:1 Light, ~8.2:1 Dark) |
| `primary` | `#B83B00` | `#FF8A3D` | Safety Orange CTA & active indicators (~6.6:1 on white / ~7.3:1 on dark) |
| `onPrimary` | `#FFFFFF` | `#11161C` | Button label contrast >= 6.5:1 |
| `primaryContainer` | `#FFE0CC` | `#4D1D00` | Highlighted feeder/derating badge |
| `onPrimaryContainer` | `#4A1600` | `#FFD4B8` | >= 8.0:1 contrast |
| `secondary` | `#1261B0` | `#64B5F6` | Blueprint Cobalt technical controls (~6.5:1 Light, ~8.1:1 Dark) |
| `onSecondary` | `#FFFFFF` | `#08192B` | >= 6.5:1 contrast |
| `secondaryContainer` | `#D7EBFF` | `#0D3459` | Raceway selector pills |
| `onSecondaryContainer` | `#092A4D` | `#D7EBFF` | >= 8.0:1 contrast |
| `tertiary` (NEC Safe) | `#146C3B` | `#52D68A` | Compliant <= 40% fill & <= 3% V-drop |
| `error` (NEC Overfill/Hazard) | `#B71C1C` | `#FF6B6B` | Overfill > 40% or Jam-Ratio 2.8–3.2 alert |
| `outline` | `#6F7C8C` | `#4A5868` | Hairline drafting dividers |
| Graphic Brand Accents | `#E65100` / `#1E88E5` | `#FF8A3D` / `#64B5F6` | Non-text canvas fills, conduit walls, THHN/XHHW jackets |

- **Material You Dynamic Color:** Supported as an **opt-in toggle** in Settings (`useDynamicColor`, default `false` so AmpForge always launches in its unmistakable Industrial Blueprint palette).

## 3. Expressive Typography Pairing
- **Display & Section Headers:** `Space Grotesk` (`SemiBold` / `Bold`) — geometric industrial precision.
- **Technical Readouts & NEC Metrics:** `JetBrains Mono` with `fontFeatureSettings = "tnum"` on every fill %, area (`in²`), ampacity (`A`), voltage drop (`V` / `%`), and jam-ratio readout so live scrubbing never jitters horizontally.
- **150% Font Scale Resilience:** All metric cards use `FlowRow` / `Column` wrapping (`maxLines` never truncating critical values, `weight` paired with `horizontalScroll` only where appropriate, and `verticalScroll` on every sheet/dialog).

## 4. Signature Interactive Compose `Canvas` & Haptics
- **Interactive Cross-Sectional Conduit Packing Canvas:**
  - Draws calibrated outer & inner wall rings for **EMT, PVC Sch 40, PVC Sch 80, RMC, IMC, FMC, LFMC** scaled to true NEC Chapter 9 Table 4 inner diameter.
  - Packs individual scaled circular conductors (colored by insulation/gauge: THHN/THWN-2, XHHW-2, RHH/RHW-2, Bare Cu) using a deterministic circle-packing layout inside the inner bore.
  - Renders a live **40% / 31% / 53% Fill Arc Gauge** and a **Jam-Ratio Hazard Band (`D/d` between `2.8` and `3.2`)** when 3 equal conductors risk tri-wire wedging in bends.
  - In Voltage Drop mode, renders a **Drag-to-Scrub Cable Length Ruler** (`10 ft` to `1,000 ft`) with `HapticFeedbackType.TextHandleMove` ticks every `25 ft`, live `3%` branch / `5%` feeder NEC threshold markers, and exact Chapter 9 Table 9 impedance vector readout.

## 5. Native Android Superpowers
1. **Quick Settings Tile (`QuickConduitTileService`)**: One-tap `"Quick Conduit Fill"` tile in Android Quick Settings launching directly into the live Conduit Fill workbench from any jobsite screen.
2. **Jetpack Glance Home Screen Widget (`AmpForgeGlanceWidget`)**: Displays the pinned jobsite raceway (`e.g., 1" EMT`), wire bundle summary, live fill `%` compliance badge, and tap-to-open deep link.
3. **Static App Shortcuts (`shortcuts.xml`)**: Direct launch actions for **Conduit Fill**, **Voltage Drop**, and **AI Panel Scan**.
