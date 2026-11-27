---
name: Tanjung Priok Kesiswaan Desktop
colors:
  surface: '#f8f9ff'
  surface-dim: '#d7dae3'
  surface-bright: '#f8f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f0f3fc'
  surface-container: '#ebeef7'
  surface-container-high: '#e5e8f1'
  surface-container-highest: '#dfe2eb'
  on-surface: '#181c22'
  on-surface-variant: '#454556'
  inverse-surface: '#2c3137'
  inverse-on-surface: '#eef1fa'
  outline: '#757688'
  outline-variant: '#c5c5d9'
  surface-tint: '#3444f2'
  primary: '#2333e7'
  on-primary: '#ffffff'
  primary-container: '#4353ff'
  on-primary-container: '#eceaff'
  inverse-primary: '#bdc2ff'
  secondary: '#535b90'
  on-secondary: '#ffffff'
  secondary-container: '#bbc3ff'
  on-secondary-container: '#474f83'
  tertiary: '#3341c6'
  on-tertiary: '#ffffff'
  tertiary-container: '#4e5cdf'
  on-tertiary-container: '#ecebff'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#e0e0ff'
  primary-fixed-dim: '#bdc2ff'
  on-primary-fixed: '#000668'
  on-primary-fixed-variant: '#0a1fdd'
  secondary-fixed: '#dfe0ff'
  secondary-fixed-dim: '#bbc3ff'
  on-secondary-fixed: '#0e1649'
  on-secondary-fixed-variant: '#3b4377'
  tertiary-fixed: '#dfe0ff'
  tertiary-fixed-dim: '#bdc2ff'
  on-tertiary-fixed: '#000766'
  on-tertiary-fixed-variant: '#2432ba'
  background: '#f8f9ff'
  on-background: '#181c22'
  surface-variant: '#dfe2eb'
typography:
  headline-xl:
    fontFamily: Plus Jakarta Sans
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 22px
    fontWeight: '700'
    lineHeight: 30px
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 26px
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 22px
  body-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 15px
    fontWeight: '400'
    lineHeight: 22px
  body-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 13px
    fontWeight: '400'
    lineHeight: 18px
  body-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
  label-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
  label-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
  label-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 11px
    fontWeight: '500'
    lineHeight: 14px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1rem
  margin: 1.5rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

The design system establishes a desktop environment for vocational school administration ("SMK Tanjung Priok 2"). It merges the speed, density, and keyboard-first reliability of traditional Java Swing desktop applications with a modern, cloud-native aesthetic powered by custom FlatLaf styling.

The visual direction draws from **Corporate Modern** with **Soft Neomorphism and Tonal Layering**. It evokes focus, institutional authority, and approachable clarity for administrative staff, teachers, and school counselors. Key traits include:
- Crisp white elevated card containers floating above a calm, cool-tinted canvas.
- A deep midnight navy vertical rail that anchors primary navigation and establishes grounded hierarchy.
- Vibrant royal cobalt/indigo accents for primary actions, current statuses, and energetic callouts.
- Soft pill and squircle geometries that remove bureaucratic fatigue while preserving high data legibility.

## Colors

The palette balances clean educational productivity with high-contrast administrative utility:

- **Primary (`#4353FF`)**: Royal Cobalt / Electric Indigo. Applied to active state badges, key submit buttons, focused tabs, timetable highlight slots, and active progress gauges.
- **Secondary (`#0F174A`)**: Deep Navy Midnight. Dictates the primary desktop sidebar, primary titles, heavy metric numerals, and high-emphasis labels.
- **Tertiary (`#6C7AFE`)**: Periwinkle Accent. Applied to secondary interactive pills, subtle badge gradients, hover backgrounds, and auxiliary status icons.
- **Neutral Canvas (`#EEF1FA`)**: Cool Periwinkle Gray. Forms the desktop window canvas, background canvas panes, and neutral workspace borders.
- **Surface Elevation (`#FFFFFF`)**: Pure White. Dedicated to primary operational cards, modals, table bodies, and data grids.
- **Functional Semantics**:
  - Success: `#10B981` (Attendance verified, passing grade).
  - Warning: `#F59E0B` (Late arrival, pending verification).
  - Danger: `#EF4444` (Disciplinary violation, absent unexcused).
  - Subtle Fill: `#F4F6FC` (Input fields, timetable slots, disabled track fills).

## Typography

The type hierarchy uses **Plus Jakarta Sans** across all desktop layers to ensure crisp glyph rendering under Java Swing's 2D text antialiasing (`RenderingHints.VALUE_TEXT_ANTIALIAS_ON`).

- **Display & Section Headers (`headline-xl`, `headline-lg`)**: Bold, structural weights used in dashboard summaries, class cohort titles, and modal headers.
- **Operational Data (`body-md`, `label-md`)**: Tuned to 12px–13px for dense tabular entries (student NISN numbers, attendance records, lesson periods) to allow high scanability without visual clutter.
- **Metadata & Sidebar Labels (`label-sm`)**: Set with medium weights and tight line heights for compact sidebar icon stacks, schedule timestamps, and status chips.

## Layout & Spacing

The layout is built for fixed and resizable desktop form factors (target resolution 1280×800 up to 1920×1080) utilizing Swing's `BorderLayout`, `MigLayout`, or `GridBagLayout`.

- **Sidebar Rail**: Fixed at 88px width for collapsed icon-centric operations, or 240px when expanded. Docked flush to the window edge with zero margin.
- **Top Utility Bar**: Fixed height of 64px spanning across the main content area, holding search input, academic date navigator, quick filters, and staff profile chips.
- **Multi-Pane Workspaces**:
  - Main operational board divided into a primary 8-column equivalent fluid work panel and a 4-column equivalent fixed 360px schedule/notification rail.
  - Component inner padding standardizes on `space-md` (16px) for compact card modules and `space-lg` (24px) for master table containers.
- **Gutters & Gaps**: Standard horizontal and vertical gaps use 16px (`gutter`), ensuring card separation without consuming horizontal desktop screen real estate.

## Elevation & Depth

Visual hierarchy uses **tonal layer separation combined with soft ambient drop shadows**, configured in FlatLaf client properties:

1. **Base Layer (Level 0)**: The main window content pane (`#EEF1FA`).
2. **Structural Rail Layer (Level 0 Dark)**: The sidebar navigation (`#0F174A`), utilizing tone contrast rather than elevation shadows to define boundary.
3. **Card Container Layer (Level 1)**: Pure white background cards with a very soft ambient drop shadow:
   - Shadow parameters: `0 4px 20px rgba(15, 23, 74, 0.05)`, outline border `1px solid rgba(255, 255, 255, 0.8)`.
4. **Interactive Overlays & Active Class Cards (Level 2)**:
   - Active class or event card (e.g., `#4353FF` fill): elevated with `0 8px 24px rgba(67, 83, 255, 0.28)`.
   - Modals and popover dropdowns: `0 12px 32px rgba(15, 23, 74, 0.12)` with a subtle `1px solid #E2E7F5` edge.

## Shapes

The design system uses a **Rounded (Level 2)** shape vocabulary, blending modern desktop client ergonomics with high information containment:

- **Window & Outer Containers**: 24px border radius (`rounded-xl` equivalent) for floating application shells or card panels.
- **Operational Cards**: 16px border radius (`rounded-lg` equivalent) for class tiles, notifications, and student profile previews.
- **Controls & Interactive Elements**: Full pill shaping (9999px) for search inputs, action buttons, filter tags, profile chips, and segmented class toggle controls.
- **Data Table Cells & Text Inputs**: 8px to 10px corner radius for dense desktop input fields, maintaining compact data density.

## Components

### Buttons
- **Primary Action (Pill Button)**: Solid `#4353FF` background, pure white text, 40px height, full pill radius (20px). Hover shifts to `#3644E2`; pressed state scales slightly or darkens to `#2A37C7`.
- **Secondary / Ghost Button**: White `#FFFFFF` background with 1px border `#E2E7F5` or subtle `#F4F6FC` fill, `#0F174A` text. Hover brings light periwinkle glow (`#EEF1FA`).
- **Icon Action Buttons**: 36px circular or squircle containers with centered monochrome or status icons.

### Window Title Bar & Navigation Rail
- **Custom Desktop Title Bar**: Integrated into the app frame, housing minimal pill-styled close, maximize, and minimize triggers.
- **Vertical Navigation Rail**: Dark `#0F174A` background. Selected items receive a dedicated active state: `#4353FF` rounded tab or circular periwinkle background with high-contrast pure white icon and typography.

### Data Cards & Class Badges
- **Class Cohort Card**: Compact 120px–150px square or rectangular cards with top badges for class codes (e.g., `XII-RPL-1`, `X-TKJ-2`), secondary stats (attendance rate % badge), and bottom student avatar clusters.
- **Highlighted Class Slot**: Saturated `#4353FF` background with pure white text and an internal pill callout button ("Mulai Presensi" / "Buka Kelas").

### Input Fields & Search Bars
- **Desktop Search**: Pill-shaped container (`height: 42px`), `#FFFFFF` background, subtle `#E2E7F5` border, prepended search magnifying glass icon, `#7A83A2` placeholder text.
- **Form Inputs (FlatLaf `JTextField`, `JComboBox`)**: 36px height, rounded-md (8px), background `#F4F6FC`, focused border `#4353FF` with 2px soft ring.

### Timetable & Agenda Schedule Rail
- **Vertical Timeline**: Left-aligned grey timestamp indicators (`08:00`, `09:00`, etc.) paired with horizontal scheduling cards.
- **Card States**: Neutral white cards with grey text for upcoming hours; vibrant `#4353FF` card with live pulse indicator for ongoing class sessions.