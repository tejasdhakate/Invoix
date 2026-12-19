---
name: "Invoix Material 3 Design System"
description: "A cohesive, high-contrast Material 3 fintech design system for Invoix, built for freelancers, startups, and small businesses with full Light and Dark mode readiness."
---

## Overview

Invoix ("CREATE. SEND. GET PAID.") is a modern Material 3 Android invoicing application designed for freelancers, startups, and small businesses. The interface replaces fragmented legacy accents, raw emoji navigation, and low-contrast cards with a unified, trustworthy financial aesthetic.

The visual direction pairs a **Corporate / Modern Material 3** foundation with crisp typographic hierarchy and tonal surface layering. Every screen feels calm, legible, and authoritative—giving solo operators and small studios confidence when creating, styling, and sending client invoices.

### Core Principles & Constraints
- **Do:** Use clean Material Symbols Outlined vector icons uniformly across headers, cards, and navigation.
- **Do:** Pair every surface role with its matching `on-*` foreground token to guarantee WCAG AA (4.5:1+) contrast.
- **Do:** Use `tabular-nums` for all currency amounts, invoice numbers, dates, and tax percentages.
- **Don't:** Use raw emojis anywhere in headers, navigation bars, or status indicators.
- **Don't:** Mix clashing accent colors (no bright pink, neon green, or uncalibrated glassmorphic buttons).
- **Don't:** Use legacy Holo borders, heavy drop shadows, or white text on light surface cards.

## Colors

The palette is built around a cohesive **7-shade Fern Green** system (`#12240A`, `#234512`, `#3B6E1D`, `#57A02B`, `#86C65C`, `#BCE29F`, `#E8F6DC`), paired with clearly distinguishable Amber-Gold (`warning` / Pending) and Crimson (`error` / Sign Out) semantic states. Both Light and Dark mode roles are defined below with WCAG AA (4.5:1+) contrast.

- **Primary & Brand:** Fern Leaf (`#3B6E1D`) and Vibrant Fern (`#57A02B`) anchor primary CTAs, active tabs, and brand marks, paired with Deep Forest (`#12240A`) or Soft Dew (`#E8F6DC`) foregrounds for high-contrast legibility.
- **Surfaces & Borders:** Soft Dew (`#E8F6DC`) forms the light canvas behind crisp `#FFFFFF` cards, with Pale Sage (`#BCE29F`) and Meadow Green (`#86C65C`) defining borders and tonal containers. In Dark Mode, Deep Forest (`#12240A`) and Dark Pine (`#234512`) ground the surfaces.
- **Semantic Status:** Dark Pine / Pale Sage (`#234512` / `#BCE29F`) for Paid; Amber-Gold (`#8C5200` / `#FCE6B8`) for Pending Dues; Crimson (`#A3221D` / `#FADAD8`) for Sign Out and error states.

```yaml
colors:
  forest-deep: "#12240A"
  pine-dark: "#234512"
  fern-leaf: "#3B6E1D"
  fern-vibrant: "#57A02B"
  meadow-green: "#86C65C"
  sage-pale: "#BCE29F"
  fern-mist: "#E8F6DC"
  light:
    primary: "#3B6E1D"
    on-primary: "#E8F6DC"
    primary-container: "#57A02B"
    on-primary-container: "#12240A"
    secondary: "#234512"
    on-secondary: "#E8F6DC"
    secondary-container: "#BCE29F"
    on-secondary-container: "#12240A"
    tertiary: "#3B6E1D"
    on-tertiary: "#E8F6DC"
    tertiary-container: "#86C65C"
    on-tertiary-container: "#12240A"
    error: "#A3221D"
    on-error: "#FFFFFF"
    error-container: "#FADAD8"
    on-error-container: "#590F0C"
    background: "#E8F6DC"
    on-background: "#12240A"
    surface: "#E8F6DC"
    surface-dim: "#BCE29F"
    surface-bright: "#E8F6DC"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F2FAEB"
    surface-container: "#BCE29F"
    surface-container-high: "#A5D582"
    surface-container-highest: "#86C65C"
    on-surface: "#12240A"
    surface-variant: "#BCE29F"
    on-surface-variant: "#234512"
    outline: "#3B6E1D"
    outline-variant: "#86C65C"
    inverse-surface: "#12240A"
    inverse-on-surface: "#E8F6DC"
    inverse-primary: "#86C65C"
    shadow: "#12240A"
    scrim: "#12240A"
    success: "#234512"
    on-success: "#E8F6DC"
    success-container: "#BCE29F"
    on-success-container: "#12240A"
    warning: "#8C5200"
    on-warning: "#FFFFFF"
    warning-container: "#FCE6B8"
    on-warning-container: "#422400"
  dark:
    primary: "#86C65C"
    on-primary: "#12240A"
    primary-container: "#57A02B"
    on-primary-container: "#12240A"
    secondary: "#BCE29F"
    on-secondary: "#12240A"
    secondary-container: "#234512"
    on-secondary-container: "#E8F6DC"
    tertiary: "#86C65C"
    on-tertiary: "#12240A"
    tertiary-container: "#3B6E1D"
    on-tertiary-container: "#E8F6DC"
    error: "#F29B96"
    on-error: "#4D0B08"
    error-container: "#6E1511"
    on-error-container: "#FADAD8"
    background: "#12240A"
    on-background: "#E8F6DC"
    surface: "#12240A"
    surface-dim: "#0D1A07"
    surface-bright: "#234512"
    surface-container-lowest: "#0B1706"
    surface-container-low: "#19310E"
    surface-container: "#234512"
    surface-container-high: "#2E5818"
    surface-container-highest: "#3B6E1D"
    on-surface: "#E8F6DC"
    surface-variant: "#234512"
    on-surface-variant: "#BCE29F"
    outline: "#86C65C"
    outline-variant: "#3B6E1D"
    inverse-surface: "#E8F6DC"
    inverse-on-surface: "#12240A"
    inverse-primary: "#3B6E1D"
    shadow: "#000000"
    scrim: "#000000"
    success: "#86C65C"
    on-success: "#12240A"
    success-container: "#234512"
    on-success-container: "#E8F6DC"
    warning: "#F0B857"
    on-warning: "#382000"
    warning-container: "#593600"
    on-warning-container: "#FCE6B8"
```

## Typography

Invoix uses **Inter** across all headline, title, body, and label roles for crisp legibility on high-DPI Android displays (`412x915`), paired with **JetBrains Mono** for invoice codes and tabular identifiers where monospace alignment aids scanning.

```yaml
typography:
  display-lg:
    fontFamily: "Inter"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Inter"
    fontSize: 30px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Inter"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.3px
  headline-md:
    fontFamily: "Inter"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: -0.2px
  title-lg:
    fontFamily: "Inter"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: -0.1px
  title-md:
    fontFamily: "Inter"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Inter"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
  mono-md:
    fontFamily: "JetBrains Mono"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0px
```

## Layout & Spacing

Screens target the **412x915** Android mobile viewport using a single-column **Fluid Grid** with `16px` horizontal page margins and a strict `4px` / `8px` Material 3 spacing scale. Sticky bottom navigation bars and sticky action bars reserve matching bottom padding on `<main>` so scrollable content is never obscured.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 32px
  page-margin: 16px
```

## Elevation & Depth

Hierarchy relies on **Material 3 Tonal Layering** rather than heavy drop shadows or legacy Holo borders. The page background sits on `surface` (`#E8F6DC` Soft Dew), elevated cards sit on `surface-container-lowest` (`#FFFFFF`) with subtle `1px` `outline-variant` (`#86C65C` Meadow Green) hairlines, and grouped input containers or secondary panels use `surface-container-low` (`#F2FAEB`) or `surface-container` (`#BCE29F` Pale Sage). Sticky bottom bars and the center Create FAB use a soft, diffused ambient shadow (`0 -4px 16px rgba(18, 36, 10, 0.08)`) to separate from scrolling content.

## Shapes

Invoix uses soft, friendly **Material 3 Rounded Geometry**: `16px` (`md`) for invoice and metric cards, `12px` (`DEFAULT`) for text inputs and buttons, `20px` (`lg`) for featured containers and bottom sheets, and `9999px` (`full`) for status badges, segmented filter pills, and the prominent center Create action.

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 16px
  lg: 20px
  xl: 28px
  full: 9999px
```

## Motion & Micro-interaction

Motion is crisp and responsive, grounded in Material 3's standard easing curves. Interactive tap states (buttons, filter chips, invoice cards) resolve in `100ms`, while state transitions and sheet appearances decelerate smoothly over `220ms`. Respect `prefers-reduced-motion` and animate only `transform`, `opacity`, and color properties.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone of voice:** Clear, direct, and reassuring—like a smart financial assistant. Avoid jargon, exclamation marks, or marketing fluff.
- **Capitalisation:** Title Case for screen titles, primary buttons, and section headers ("All Invoices", "Save & Choose Template"); Sentence case for helper copy and subtitles ("Select a layout style for your PDF invoice generation").
- **Terminology:** Always use "Invoice", "Pending Dues", "Total Paid", and "Client". Keep invoice numbers formatted consistently (`#INV-001` in lists, `#001` where specified).
- **Button and action labels:** Action-oriented verb phrases ("Mark as Paid", "Apply Style & Preview", "Share Invoice", "Print / PDF").
- **Numbers, dates, and units:** Use `tabular-nums` for all monetary values (`$4,850.00`), dates (`Dec 28, 2026`), and tax rates (`10%`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
