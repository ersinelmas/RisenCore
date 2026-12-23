---
name: RisenCore
description: Zero-dependency, privacy-first personal life and productivity hub with a Mineral & Botanical Pine Operate-mode design system.
colors:
  mineral-page: "#f4f6f5"
  mineral-subtle: "#e9eeec"
  pure-surface: "#ffffff"
  mineral-border: "#d7dfdc"
  mineral-border-strong: "#bcc8c3"
  evergreen-ink: "#141d19"
  slate-pine: "#485650"
  muted-sage: "#5d6c65"
  botanical-pine: "#176956"
  botanical-pine-deep: "#115243"
  botanical-pine-disabled: "#8ab5aa"
  pine-link: "#145c4b"
  burnished-amber: "#9a5b08"
  forest-success: "#157347"
  crimson-error: "#b91c1c"
  crimson-error-deep: "#991b1b"
  chrome-evergreen: "#131c18"
  chrome-surface: "#1b2722"
  chrome-text: "#d7e0dc"
  chrome-hover: "#24332c"
  chrome-hover-strong: "#2e4038"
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
    backgroundColor: "{colors.botanical-pine}"
    textColor: "{colors.pure-surface}"
    rounded: "{rounded.md}"
    padding: "0.5rem 1rem"
  button-primary-hover:
    backgroundColor: "{colors.botanical-pine-deep}"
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
    textColor: "{colors.evergreen-ink}"
    rounded: "{rounded.md}"
    padding: "0.75rem"
  nav-item-active:
    backgroundColor: "{colors.botanical-pine}"
    textColor: "{colors.pure-surface}"
    rounded: "{rounded.md}"
    padding: "0.75rem 1rem"
---

# Design System: RisenCore

## Overview

**Creative North Star: "The Calm Field Instrument"**

RisenCore is designed as a disciplined Operate-mode productivity workspace. Instead of decorative gradients, oversized marketing flourishes, or loud chromatic cards, the interface prioritizes immediate scanability, crisp structural hierarchy, and low cognitive friction for daily tracking across tasks, habits, finance, wellness, and local weekly insights.

Light content surfaces sit on a cool mineral neutral canvas framed by a dark evergreen navigation rail. Color is rationed to meaning: Botanical Pine identifies primary actions and active navigation state, while semantic green, red, and amber communicate real status transitions. Numerical values use monospaced tabular figures so balances, scores, and counts align effortlessly.

**Key Characteristics:**
- Cool mineral ground (`#f4f6f5`) paired with crisp white cards (`#ffffff`) and dark evergreen chrome (`#131c18`).
- Single UI sans family (`IBM Plex Sans`) with full Turkish `latin-ext` glyph support, paired with `IBM Plex Mono` strictly for financial amounts, scores, and metrics.
- Flat, hairline-bordered cards with zero nested card boxes and zero decorative radial halos or purple/indigo gradients.
- Fixed `rem` type scale with a strict `12px` (`0.75rem`) floor across all functional UI labels and badges.
- Fast `160ms` exponential ease-out state transitions with full `prefers-reduced-motion: reduce` compliance.

## Colors

A restrained Mineral & Botanical Pine palette built for high WCAG AA contrast across light content surfaces and dark navigation chrome.

### Primary
- **Botanical Pine** (`#176956`): Primary actions, active navigation item, progress bar fills, and brand mark.
- **Botanical Pine Deep** (`#115243`): Hover state for primary buttons and links.
- **Botanical Pine Disabled** (`#8ab5aa`): Disabled primary action fill.
- **Pine Link** (`#145c4b`): Inline text links and action links on light surfaces.

### Secondary
- **Burnished Amber** (`#9a5b08`): Restrained warning state and secondary insight highlight accents.
- **Forest Success** (`#157347`): Income values, completed habit states, and positive weekly review highlights.
- **Crimson Error** (`#b91c1c`): Expense values, destructive actions, and error states (hover `#991b1b`).

### Neutral
- **Mineral Page** (`#f4f6f5`): Main application content background.
- **Mineral Subtle** (`#e9eeec`): Table headers, empty states, neutral highlight rows, and hover washes.
- **Pure Surface** (`#ffffff`): Cards, modals, inputs, and toast surfaces.
- **Mineral Border** (`#d7dfdc`): Standard hairline dividers and card borders.
- **Mineral Border Strong** (`#bcc8c3`): Unchecked checkboxes, dashed empty-state borders, and hovered secondary controls.
- **Evergreen Ink** (`#141d19`): Headings, primary body copy, and data values.
- **Slate Pine** (`#485650`): Default body prose, labels, and secondary metadata.
- **Muted Sage** (`#5d6c65`): Tertiary captions, dates, and placeholder-level hints.
- **Chrome Evergreen** (`#131c18`): Sidebar, mobile navbar, auth backdrop, and dashboard highlight banner.
- **Chrome Surface** (`#1b2722`): User pill and language switcher background inside dark chrome.
- **Chrome Text** (`#d7e0dc`): Default text and inactive nav links on dark chrome.

### Named Rules
**The Restrained Pine Rule.** Reserve `#176956` for primary actions, active navigation state, focus rings, and key progress indicators. Never use it as a decorative wash across inactive cards.
**The No-Purple Rule.** RisenCore rejects generic purple/indigo gradients and violet glow shadows in favor of solid Botanical Pine and Chrome Evergreen surfaces.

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

Desktop uses a fixed `250px` dark sidebar alongside a scrollable content column centered at `max-width: 1200px` with `32px` padding. At `768px` and below, the sidebar collapses into a fixed top navbar with a full-screen slide-free drawer menu and `16px` horizontal content padding.

The Dashboard uses a 12-column grid (`grid-template-columns: repeat(12, 1fr)`): the dark evergreen Weekly Review banner spans full width (`1 / -1`), while Tasks, Habits, and Balance each span 4 columns on desktop and collapse to full width below `900px`. Feature pages use a `2fr 1fr` asymmetric split (Tasks, Habits, Health) or `1fr 2fr` summary-first split (Finance), collapsing to a single column below `992px`.

Spacing follows an 8px base rhythm via `--space-1` (`4px`) through `--space-6` (`32px`).

## Elevation & Depth

Surfaces rely primarily on hairline borders (`1px solid #d7dfdc`) and subtle tonal stepping (`#f4f6f5` page vs `#ffffff` card vs `#e9eeec` table header) rather than heavy drop shadows.

### Shadow Vocabulary
- **Subtle (`--shadow-sm`):** `0 1px 2px rgba(19, 28, 24, 0.06)` on cards and the mobile navbar.
- **Overlay (`--shadow-md`):** `0 4px 12px rgba(19, 28, 24, 0.08)` on toast notifications.
- **Modal (`--shadow-lg`):** `0 12px 28px -6px rgba(19, 28, 24, 0.16), 0 4px 8px -2px rgba(19, 28, 24, 0.08)` on dialogs and the auth card.

## Shapes

- Small corners (`4px`) on focus outlines and compact chrome marks.
- Standard control corners (`6px`) on buttons, inputs, selects, nav items, banners, and alert items.
- Container corners (`10px`) on cards, modals, empty states, and the auth card.
- Full pill (`9999px` / `50%`) strictly on role/account badges, progress tracks, and circular icon-only action buttons (`36px x 36px`).

## Components

- **Primary Button (`AddButton`, submit buttons):** Confident flat Botanical Pine action control. Fill `#176956`, text `#ffffff`, radius `6px`, padding `0.5rem 1rem` (min-height `40px`). Hover shifts to `#115243`; disabled uses `#8ab5aa` with `not-allowed`.
- **Secondary / Modal Action Button:** Bordered white surface control. Fill `#ffffff`, border `1px solid #d7dfdc`, text `#141d19`, radius `6px`. Hover shifts background to `#e9eeec` and border to `#bcc8c3`.
- **Danger Button:** Solid destructive control reserved for account deletion and modal confirmation. Fill `#b91c1c`, text `#ffffff`, hover `#991b1b`.
- **Card:** Flat hairline container for grouped content. Fill `#ffffff`, border `1px solid #d7dfdc`, radius `10px`, padding `1.5rem`, shadow `--shadow-sm`.
- **Form Input & Select:** High-clarity single-line field. Fill `#ffffff`, border `1px solid #d7dfdc`, text `#141d19`, radius `6px`, focus border `#176956` with soft ring `rgba(23, 105, 86, 0.1)`.
- **Navigation Item:** Sidebar link on `#131c18`. Default text `#d7e0dc`, hover fill `#24332c`, active fill `#176956` with white semibold text. Weekly Review uses a restrained pine tint (`rgba(23, 105, 86, 0.16)`) with `#7ad1ba` icon when inactive.
- **Modal Dialog:** Focus-trapped portal dialog with Escape handling and conditional footer actions. Scrim `rgba(19, 28, 24, 0.56)` (no decorative backdrop blur), surface `#ffffff`, radius `10px`.
- **Tabs (`ProfilePage`):** Semantic `role="tablist"` horizontal row with `2px` bottom border indicator in `#176956` for the active tab.
- **Empty & Error States:** Tonal dashed container (`#e9eeec`, `1px dashed #bcc8c3`) for empty views and tinted danger container (`#fde8e8`) for error boundaries, each offering a clear recovery CTA.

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
