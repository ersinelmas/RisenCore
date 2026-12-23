---
name: RisenCore
description: Zero-dependency, privacy-first personal life and productivity hub with an Atlantic Cobalt Operate-mode design system.
colors:
  ice-page: "#eef2f7"
  slate-subtle: "#e2e8f0"
  pure-surface: "#ffffff"
  slate-border: "#cbd5e1"
  slate-border-strong: "#94a3b8"
  ink-navy: "#0f172a"
  slate-body: "#475569"
  slate-muted: "#64748b"
  atlantic-cobalt: "#1d4ed8"
  atlantic-cobalt-deep: "#1e40af"
  atlantic-cobalt-disabled: "#93c5fd"
  cobalt-link: "#1d4ed8"
  vivid-amber: "#d97706"
  emerald-success: "#047857"
  crimson-error: "#dc2626"
  crimson-error-deep: "#b91c1c"
  chrome-navy: "#0c192c"
  chrome-surface: "#15263f"
  chrome-text: "#cbd5e1"
  chrome-hover: "#1b3152"
  chrome-hover-strong: "#233f68"
typography:
  page-title:
    fontFamily: "IBM Plex Sans, -apple-system, BlinkMacSystemFont, Segoe UI, sans-serif"
    fontSize: "1.75rem"
    fontWeight: 600
    lineHeight: 1.2
    letterSpacing: "-0.02em"
  section-title:
    fontFamily: "IBM Plex Sans, -apple-system, BlinkMacSystemFont, Segoe UI, sans-serif"
    fontSize: "1.125rem"
    fontWeight: 600
    lineHeight: 1.35
  body:
    fontFamily: "IBM Plex Sans, -apple-system, BlinkMacSystemFont, Segoe UI, sans-serif"
    fontSize: "1rem"
    fontWeight: 400
    lineHeight: 1.5
  ui-sm:
    fontFamily: "IBM Plex Sans, -apple-system, BlinkMacSystemFont, Segoe UI, sans-serif"
    fontSize: "0.875rem"
    fontWeight: 400
    lineHeight: 1.5
  label-xs:
    fontFamily: "IBM Plex Sans, -apple-system, BlinkMacSystemFont, Segoe UI, sans-serif"
    fontSize: "0.75rem"
    fontWeight: 600
    lineHeight: 1.4
  metric-mono:
    fontFamily: "IBM Plex Mono, ui-monospace, SFMono-Regular, Menlo, monospace"
    fontSize: "1.75rem"
    fontWeight: 600
    lineHeight: 1.2
    fontFeature: "'tnum' 1"
rounded:
  sm: "4px"
  md: "6px"
  lg: "10px"
spacing:
  xs: "0.25rem"
  sm: "0.5rem"
  md: "0.75rem"
  base: "1rem"
  lg: "1.5rem"
  xl: "2rem"
components:
  button-primary:
    backgroundColor: "{colors.atlantic-cobalt}"
    textColor: "{colors.pure-surface}"
    rounded: "{rounded.md}"
    padding: "0.5rem 1rem"
  button-primary-hover:
    backgroundColor: "{colors.atlantic-cobalt-deep}"
  button-danger:
    backgroundColor: "{colors.crimson-error}"
    textColor: "{colors.pure-surface}"
    rounded: "{rounded.md}"
    padding: "0.75rem 1.5rem"
  card:
    backgroundColor: "{colors.pure-surface}"
    rounded: "{rounded.lg}"
    padding: "1.5rem"
  input:
    backgroundColor: "{colors.pure-surface}"
    textColor: "{colors.ink-navy}"
    rounded: "{rounded.md}"
    padding: "0.75rem"
  nav-item-active:
    backgroundColor: "{colors.atlantic-cobalt}"
    textColor: "{colors.pure-surface}"
    rounded: "{rounded.md}"
    padding: "0.75rem 1rem"
---

# Design System: RisenCore

## Overview

**Creative North Star: "The Calm Field Instrument"**

RisenCore is designed as a crisp, high-contrast Operate-mode productivity workspace. Instead of decorative gradients, oversized marketing flourishes, or washed-out neutral chrome, the interface uses a confident Atlantic Cobalt accent anchored against a deep ocean-navy rail and cool ice-slate canvas for daily tracking across tasks, habits, finance, wellness, and local weekly insights.

Light content surfaces sit on an ice-slate canvas (`#eef2f7`) framed by a deep navy navigation rail (`#0c192c`). Color is rationed to meaning: Atlantic Cobalt identifies primary actions and active navigation state, while emerald green, crimson red, and vivid amber communicate real status transitions. Numerical values use monospaced tabular figures so balances, scores, and counts align effortlessly.

**Key Characteristics:**
- Cool ice-slate ground (`#eef2f7`) paired with crisp white cards (`#ffffff`) and deep ocean-navy chrome (`#0c192c`).
- Single UI sans family (`IBM Plex Sans`) with full Turkish `latin-ext` glyph support, paired with `IBM Plex Mono` strictly for financial amounts, scores, and metrics.
- Flat, hairline-bordered cards with zero nested card boxes and zero decorative radial halos or purple/indigo gradients.
- Fixed `rem` type scale with a strict `12px` (`0.75rem`) floor across all functional UI labels and badges.
- Fast `160ms` exponential ease-out state transitions with full `prefers-reduced-motion: reduce` compliance.

## Colors

A high-contrast Atlantic Cobalt palette built for crisp legibility and clear action hierarchy across light content surfaces and deep navy chrome.

### Primary
- **Atlantic Cobalt** (`#1d4ed8`): Primary actions, active navigation item, progress bar fills, focus rings, and brand mark.
- **Atlantic Cobalt Deep** (`#1e40af`): Hover state for primary buttons and links.
- **Atlantic Cobalt Disabled** (`#93c5fd`): Disabled primary action fill.
- **Cobalt Link** (`#1d4ed8`): Inline text links and action links on light surfaces.

### Secondary
- **Vivid Amber** (`#d97706`): Highlight accents and Weekly Review icon contrast on dark chrome (`#fbbf24`).
- **Emerald Success** (`#047857`): Income values, completed habit states, and positive weekly review highlights.
- **Crimson Error** (`#dc2626`): Expense values, destructive actions, and error states (hover `#b91c1c`).

### Neutral
- **Ice Page** (`#eef2f7`): Main application content background.
- **Slate Subtle** (`#e2e8f0`): Table headers, empty states, neutral highlight rows, and hover washes.
- **Pure Surface** (`#ffffff`): Cards, modals, inputs, and toast surfaces.
- **Slate Border** (`#cbd5e1`): Standard hairline dividers and card borders.
- **Slate Border Strong** (`#94a3b8`): Unchecked checkboxes, dashed empty-state borders, and hovered secondary controls.
- **Ink Navy** (`#0f172a`): Headings, primary body copy, and data values.
- **Slate Body** (`#475569`): Default body prose, labels, and secondary metadata.
- **Slate Muted** (`#64748b`): Tertiary captions, dates, and placeholder-level hints.
- **Chrome Navy** (`#0c192c`): Sidebar, mobile navbar, auth backdrop, and dashboard highlight banner.
- **Chrome Surface** (`#15263f`): User pill and language switcher background inside dark chrome.
- **Chrome Text** (`#cbd5e1`): Default text and inactive nav links on dark chrome.

### Named Rules
**The Restrained Cobalt Rule.** Reserve `#1d4ed8` for primary actions, active navigation state, focus rings, and key progress indicators. Never use it as a decorative wash across inactive cards.
**The No-Purple Rule.** RisenCore rejects generic purple/indigo gradients and violet glow shadows in favor of solid Atlantic Cobalt and Chrome Navy surfaces.

## Typography

**UI & Headings Font:** `IBM Plex Sans` with system sans fallbacks, chosen for crisp legibility at dense product sizes and full Turkish diacritic (`ğ, ş, ı, İ, ö, ü, ç`) support.
**Data & Numeric Font:** `IBM Plex Mono` with monospace fallbacks, reserved strictly for financial amounts, scores, counters, and health metric values.

### Hierarchy
- **Page Title** (600, `1.75rem`, line-height `1.2`, tracking `-0.02em`): Primary `h1` in `PageLayout`.
- **Section Title** (600, `1.125rem`, line-height `1.35`): Card and section headings (`h2`).
- **Body** (400, `1rem`, line-height `1.5`): General prose constrained to `65-75ch`.
- **UI Small** (400-500, `0.875rem`, line-height `1.5`): Navigation links, form controls, table cells, and buttons.
- **Label XS** (600, `0.75rem`, line-height `1.4`): Table headers, badges, metric types, and date captions (strict `12px` floor).
- **Metric Mono** (600, `1.375rem` to `1.75rem`, `tabular-nums`): Balances, weekly scores, habit totals, and health readings.

### Named Rules
**The Tabular Data Rule.** Every currency amount, score, and numeric stat uses `IBM Plex Mono` with `font-variant-numeric: tabular-nums` so numbers never jitter when updated.

## Layout

Desktop uses a fixed `250px` dark sidebar alongside a scrollable content column centered at `max-width: 1200px` with `32px` padding. At `768px` and below, the sidebar collapses into a fixed top navbar with a full-screen drawer menu and `16px` horizontal content padding.

The Dashboard uses a 12-column grid (`grid-template-columns: repeat(12, 1fr)`): the dark navy Weekly Review banner spans full width (`1 / -1`), while Tasks, Habits, and Balance each span 4 columns on desktop and collapse to full width below `900px`. Feature pages use a `2fr 1fr` asymmetric split (Tasks, Habits, Health) or `1fr 2fr` summary-first split (Finance), collapsing to a single column below `992px`.

Spacing follows an 8px base rhythm via `--space-1` (`4px`) through `--space-6` (`32px`).

## Elevation & Depth

Surfaces rely primarily on hairline borders (`1px solid #cbd5e1`) and clear tonal stepping (`#eef2f7` page vs `#ffffff` card vs `#e2e8f0` table header) rather than heavy drop shadows.

### Shadow Vocabulary
- **Subtle (`--shadow-sm`):** `0 1px 2px rgba(12, 25, 44, 0.06)` on cards and the mobile navbar.
- **Overlay (`--shadow-md`):** `0 4px 12px rgba(12, 25, 44, 0.09)` on toast notifications.
- **Modal (`--shadow-lg`):** `0 12px 28px -6px rgba(12, 25, 44, 0.18), 0 4px 8px -2px rgba(12, 25, 44, 0.08)` on dialogs and the auth card.

## Shapes

- Small corners (`4px`) on focus outlines and compact chrome marks.
- Standard control corners (`6px`) on buttons, inputs, selects, nav items, banners, and alert items.
- Container corners (`10px`) on cards, modals, empty states, and the auth card.
- Full pill (`9999px` / `50%`) strictly on role/account badges, progress tracks, and circular icon-only action buttons (`36px x 36px`).

## Components

- **Primary Button (`AddButton`, submit buttons):** Confident flat Atlantic Cobalt action control. Fill `#1d4ed8`, text `#ffffff`, radius `6px`, padding `0.5rem 1rem` (min-height `40px`). Hover shifts to `#1e40af`; disabled uses `#93c5fd` with `not-allowed`.
- **Secondary / Modal Action Button:** Bordered white surface control. Fill `#ffffff`, border `1px solid #cbd5e1`, text `#0f172a`, radius `6px`. Hover shifts background to `#e2e8f0` and border to `#94a3b8`.
- **Danger Button:** Solid destructive control reserved for account deletion and modal confirmation. Fill `#dc2626`, text `#ffffff`, hover `#b91c1c`.
- **Card:** Flat hairline container for grouped content. Fill `#ffffff`, border `1px solid #cbd5e1`, radius `10px`, padding `1.5rem`, shadow `--shadow-sm`.
- **Form Input & Select:** High-clarity single-line field. Fill `#ffffff`, border `1px solid #cbd5e1`, text `#0f172a`, radius `6px`, focus border `#1d4ed8` with soft ring `rgba(29, 78, 216, 0.1)`.
- **Navigation Item:** Sidebar link on `#0c192c`. Default text `#cbd5e1`, hover fill `#1b3152`, active fill `#1d4ed8` with white semibold text. Weekly Review uses a cobalt tint (`rgba(29, 78, 216, 0.22)`) with `#fbbf24` icon when inactive.
- **Modal Dialog:** Focus-trapped portal dialog with Escape handling and conditional footer actions. Scrim `rgba(12, 25, 44, 0.56)` (no decorative backdrop blur), surface `#ffffff`, radius `10px`.
- **Tabs (`ProfilePage`):** Semantic `role="tablist"` horizontal row with `2px` bottom border indicator in `#1d4ed8` for the active tab.
- **Empty & Error States:** Tonal dashed container (`#e2e8f0`, `1px dashed #94a3b8`) for empty views and tinted danger container (`#fee2e2`) for error boundaries, each offering a clear recovery CTA.

## Do's and Don'ts

### Do:
- **Do** use CSS custom properties from `frontend/src/index.css` instead of raw hex literals (except inside ECharts canvas configs, where literals must stay synced).
- **Do** use `IBM Plex Mono` with `font-variant-numeric: tabular-nums` for currency, scores, and counts.
- **Do** flatten lists inside cards using `border-bottom: 1px solid var(--color-border)` dividers rather than nesting cards inside cards.
- **Do** localize all visible strings, dates (`i18n.language`), and `aria-label` attributes in both `EN` and `TR`.
- **Do** preserve keyboard `:focus-visible` outlines and `prefers-reduced-motion: reduce` overrides on every interactive element.

### Don't:
- **Don't** introduce purple, indigo, or violet gradients, glowing shadows, or radial-gradient backdrop halos.
- **Don't** nest `<Card>` components inside another `<Card>` or give list rows boxed borders inside a bordered card.
- **Don't** drop functional UI text, badges, or table headers below `0.75rem` (`12px`).
- **Don't** pass CSS `var(...)` strings into ECharts canvas `textStyle` options.
- **Don't** add `clamp()` fluid sizing to Operate-mode page headings or UI controls.
