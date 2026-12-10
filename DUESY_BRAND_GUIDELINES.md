# Duesy Brand Guidelines

## Brand concept: The Intelligent Ledger
Duesy is a smart collections and dues-tracking tool for business owners. The identity communicates financial control, trust, accuracy, and calm productivity.

## Logo
- **Primary mark:** custom geometric uppercase **D** monogram.
- **Meaning:** the D silhouette represents Duesy/dues; the inner ledger bars represent tracked records; the mint check-circle represents collected/confirmed payments.
- **Style:** flat, geometric, minimal, fintech/professional. No coins, rupee glyphs, bank buildings, mascots, or heavy gradients.

### Assets
Source/export files live in `branding/`:
- `branding/duesy-logo-primary.svg` — primary app mark (emerald)
- `branding/duesy-logo-light.svg` — light background variant
- `branding/duesy-logo-dark.svg` — dark background variant
- `branding/duesy-logo-monochrome.svg` — monochrome/one-color mark
- `branding/duesy-wordmark-horizontal.svg` — horizontal Duesy + "SMART COLLECTIONS" lockup

Android launcher assets (production):
- `app/src/main/res/drawable/ic_launcher_background.xml`
- `app/src/main/res/drawable/ic_launcher_foreground.xml`
- `app/src/main/res/drawable/ic_launcher_monochrome.xml` (themed/notification-safe)
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` (adaptive)
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml` (adaptive round)
- `app/src/main/res/drawable/ic_launcher.xml` (legacy fallback)

## Official colors
| Purpose | Hex |
|---|---|
| Primary Emerald | `#087F5B` |
| Secondary Mint | `#42D6A4` |
| Dark Background | `#101B18` |
| Light Background | `#F5FAF7` |
| Primary Text | `#17231F` |
| Secondary Text | `#728078` |
| Success | `#16865D` |
| Warning | `#E59A32` |
| Error | `#D94848` |

Usage:
- Emerald for primary actions/navigation/brand surfaces.
- Mint for positive progress/collection accents (use sparingly).
- Success/Warning/Error only for status meaning (never decorative).
- Keep surfaces light (`#F5FAF7` / white) with dark text for readability.

## Typography
- App UI uses Material 3 typography (platform sans) with clear hierarchy: bold titles, medium labels, regular body.
- Wordmark uses a clean geometric sans (Arial/Helvetica in SVG source); replace with licensed brand font if desired for marketing only (not required in-app).

## Spacing & shape
- Base spacing: 4/8/12/16/24 dp.
- Corners: 10–16 dp for cards/buttons/chips; 28 dp for prominent containers.
- Elevation: subtle (0–2 dp) with light borders; avoid heavy shadows.

## Logo usage
- Prefer primary mark on emerald or light background; use dark variant on dark surfaces.
- Keep clear space around the mark equal to the D inner counter height.
- Minimum size: 24 dp in UI; launcher uses adaptive safe zone.
- Do not stretch, recolor arbitrarily, add drop shadows, or place on busy photos.
- Monochrome mark is for single-color contexts (Android themed icon/notification).
