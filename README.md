# Invoix

Modern Android invoicing & business billing app built with Material 3, Firebase Auth (Email + Google Sign-In), Cloud Firestore sync, customizable invoice templates, and true-black dark mode.

**Latest Release:** [Download Invoix APK (`v1.0.0` / `v1.1.0`)](https://github.com/tejasdhakate/Invoix/releases/tag/v1.0.0)

## Screenshots (5 Pages)

| 1. Splash Screen | 2. Login | 3. Dashboard (Dark) | 4. Choose Template | 5. Settings |
| :---: | :---: | :---: | :---: | :---: |
| <img src="Screenshots/gallery/01_splash.png" width="165" alt="Splash Screen" /> | <img src="Screenshots/gallery/02_login.png" width="165" alt="Login Screen" /> | <img src="Screenshots/gallery/03_dashboard_dark.png" width="165" alt="Dashboard Dark Mode" /> | <img src="Screenshots/gallery/04_templates.png" width="165" alt="Choose Template" /> | <img src="Screenshots/gallery/05_settings.png" width="165" alt="Settings" /> |

## What's New (Latest Update)
- **Continue with Google + Official `G` Icon:** Added full-color **Continue with Google** on both **Login** and **Create Account** screens wired to Firebase Auth
- **True Matte Black Dark Mode:** Replaced all purple night overrides (`#0F0C1B`, `#E6141124`, `#1A172A`, `#A832E2`, `#6366F1`) with pure matte black (`#0F0F0F`), dark cards (`#1A1A1A`), and Fern Green (`#86C65C`) accents; disabled MIUI force-dark override
- **High-Contrast Filter Tabs (Light & Dark):** Fixed `viewSegmentedThumb` to use `@drawable/segmented_control_thumb` instead of `transparent_liquid_glass`, ensuring crisp readable text for **All Invoices / Paid Only / Pending Only** and **All / In Stock / Out of Stock** in both modes
- **Products & Stock Header Fix:** Fixed subtitle overlapping `+ Add Product` button and upgraded button contrast for dark mode
- **Animated Splash Screen:** Added bounce pop-in logo, pulsing glow, staggered title/tagline reveal, progress bar, and smooth fade transition
- **Invoice Template Persistence:** Fixed local storage with safe `optString` reads, saved business snapshot fields, remembered last selected template, and kept the invoice preview visible after printing

## Invoice Templates
| Classic Executive | Modern Minimal | Compact Receipt |
| :---: | :---: | :---: |
| <img src="Screenshots/templates/template_01_classic_executive.png" width="210" alt="Classic Executive" /> | <img src="Screenshots/templates/template_02_modern_minimal.png" width="210" alt="Modern Minimal" /> | <img src="Screenshots/templates/template_03_compact_receipt.png" width="210" alt="Compact Receipt" /> |

## Core Features
- Firebase Auth (Email/Password + Google Sign-In) & Cloud Firestore sync with offline fallback
- Business Profile with Name, Address, Phone, Tax ID, and Logo
- Product catalog & automatic stock deduction on invoice creation
- Paid / Pending status tracking, search, and revenue overview cards
- Crisp WebView invoice preview with Print/PDF export (`A4` / `A5`) and share support
- System / Light / Dark mode switcher with immediate persistent apply
