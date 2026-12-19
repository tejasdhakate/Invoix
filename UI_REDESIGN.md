# Invoix UI Redesign — Fern Green Edition

A unified Material 3 redesign for **Invoix** (`CREATE. SEND. GET PAID.`), built around a 7-shade **Fern Green** palette with full Light and Dark mode token definitions in [`DESIGN.md`](DESIGN.md).

- **Interactive Design Project:** [Invoix Mobile App Redesign on Stitch](https://stitch.google.com/projects/2369342948795315331)
- **Design System Spec:** [`DESIGN.md`](DESIGN.md)
- **HTML/Tailwind Prototypes:** [`design/redesign/`](design/redesign/)

> Note: Smartphone-framed PNGs in [`Screenshots/redesign/`](Screenshots/redesign/) were rendered locally via headless Chrome from the Stitch HTML designs (Stitch does not export PNGs directly for Canvas designs).

## All 6 Redesigned Screens

![Invoix Redesigned Screens Showcase](Screenshots/redesign/invoix_all_screens_showcase.png)

## Individual Mockups

| Login | Dashboard | Create Invoice |
| :---: | :---: | :---: |
| ![Login](Screenshots/redesign/invoix_01_login.png) | ![Dashboard](Screenshots/redesign/invoix_02_dashboard.png) | ![Create Invoice](Screenshots/redesign/invoix_03_create_invoice.png) |

| Choose Template | View Invoice | Settings |
| :---: | :---: | :---: |
| ![Choose Template](Screenshots/redesign/invoix_04_choose_template.png) | ![View Invoice](Screenshots/redesign/invoix_05_view_invoice.png) | ![Settings](Screenshots/redesign/invoix_06_settings.png) |

## Fern Green Color Palette

| Hex | Name | Role |
| --- | --- | --- |
| `#12240A` | Deep Forest | `on-surface` (Light) · `background` / `surface` (Dark) |
| `#234512` | Dark Pine | `secondary`, `success` (Paid), dark-mode cards |
| `#3B6E1D` | Fern Leaf | `primary` (Light), outlines, dark-mode containers |
| `#57A02B` | Vibrant Fern | `primary-container`, primary CTA accents |
| `#86C65C` | Meadow Green | `primary` (Dark), borders, inverse primary |
| `#BCE29F` | Pale Sage | `surface-container`, `secondary-container`, Paid badge surface |
| `#E8F6DC` | Soft Dew | `background` / `surface` (Light), foreground text (Dark) |

Semantic status roles stay clearly distinguishable from the green brand palette:
- **Pending Dues:** Amber-Gold (`#8C5200` / `#FCE6B8` light)
- **Sign Out / Errors:** Crimson (`#A3221D` / `#FADAD8` light)

## Key Improvements Over Previous UI

- Unified conflicting accent colors (`#FF007F`, `#00FF87`, `#FF3366`, `#1976D2`, `#4F46E5`) into one coherent Material 3 Fern Green system.
- Replaced raw emoji icons in headers and bottom navigation with crisp **Material Symbols Outlined** vector icons.
- Fixed low-contrast hardcoded white text on light invoice list cards (`item_invoice.xml`).
- Replaced legacy Android Holo borders on `activity_template_selector.xml` with modern selectable template preview cards (`Classic Executive`, `Modern Minimal`, `Compact Receipt`).
- Kept `Inter` typography with `tabular-nums` for currency values, dates, and invoice numbers.
