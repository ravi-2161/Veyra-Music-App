---
name: Veyra
colors:
  surface: '#141219'
  surface-dim: '#141219'
  surface-bright: '#3b383f'
  surface-container-lowest: '#0f0d13'
  surface-container-low: '#1d1a21'
  surface-container: '#211e25'
  surface-container-high: '#2b2930'
  surface-container-highest: '#36333a'
  on-surface: '#e7e0e9'
  on-surface-variant: '#bbcbb8'
  inverse-surface: '#e7e0e9'
  inverse-on-surface: '#322f36'
  outline: '#859583'
  outline-variant: '#3c4a3c'
  surface-tint: '#29e468'
  primary: '#4dfd7d'
  on-primary: '#003913'
  primary-container: '#1fdf64'
  on-primary-container: '#005d24'
  inverse-primary: '#006e2c'
  secondary: '#4edea3'
  on-secondary: '#003824'
  secondary-container: '#00a572'
  on-secondary-container: '#00311f'
  tertiary: '#ffd7ab'
  on-tertiary: '#472a00'
  tertiary-container: '#ffb34e'
  on-tertiary-container: '#714600'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#68ff89'
  primary-fixed-dim: '#29e468'
  on-primary-fixed: '#002108'
  on-primary-fixed-variant: '#00531f'
  secondary-fixed: '#6ffbbe'
  secondary-fixed-dim: '#4edea3'
  on-secondary-fixed: '#002113'
  on-secondary-fixed-variant: '#005236'
  tertiary-fixed: '#ffddb8'
  tertiary-fixed-dim: '#ffb95f'
  on-tertiary-fixed: '#2a1700'
  on-tertiary-fixed-variant: '#653e00'
  background: '#141219'
  on-background: '#e7e0e9'
  surface-variant: '#36333a'
typography:
  display:
    fontFamily: Plus Jakarta Sans
    fontSize: 40px
    fontWeight: '800'
    lineHeight: 48px
    letterSpacing: -0.03em
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 30px
    fontWeight: '700'
    lineHeight: 38px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '700'
    lineHeight: 28px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 17px
    fontWeight: '600'
    lineHeight: 24px
  body-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  body-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
  label-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '700'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.02em
  label-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 10px
    fontWeight: '600'
    lineHeight: 14px
    letterSpacing: 0.05em
  tamil-headline:
    fontFamily: Plus Jakarta Sans
    fontSize: 22px
    fontWeight: '700'
    lineHeight: 32px
  tamil-body:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 22px
rounded:
  sm: 0.5rem
  DEFAULT: 1rem
  md: 1.5rem
  lg: 2rem
  xl: 3rem
  full: 9999px
spacing:
  gutter: 1rem
  gutter-mobile: 0.75rem
  margin: 1.25rem
  margin-mobile: 1rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
  space-2xl: 3rem
---

## Brand & Style

This design system embodies the convergence of deep heritage and ultra-modern audio streaming. Built specifically for contemporary Tamil and South Asian audiophiles worldwide, the identity captures the timeless grandeur of temple architecture (Gopuram geometry, Kolam precision, veena curve profiles) and translates it through the prism of forward-looking cyber-kinetic music platforms.

### Design Philosophy
- **Mystic Modernism:** Dark obsidian spaces meet high-energy bioluminescent highlights. Traditional acoustic soul preserved beneath a hyper-clean digital surface.
- **Atmospheric Depth:** Deep-space charcoal layered with subtle emerald luminescence, conveying intimacy, focus, and night-time audio immersion.
- **Precision Tactility:** Razor-sharp typographic micro-details combined with pillowy, organic pill controls that invite effortless thumb-driven interactions.

## Colors

The palette is engineered specifically for deep-dark, low-light environments, maximizing content vibrance without optical fatigue.

### Color Roles
- **Primary Accent (`#1FDF64`):** The signature electric neon green. Reserved for primary playback actions, active tab states, volume/track indicators, and key badges.
- **Secondary Accent (`#10B981`):** A muted emerald undertone for subtle ambient glows, linear gradient stops, and inactive interactive markers.
- **Tertiary Accent (`#F59E0B`):** Warm marigold gold inspired by brass temple bells and festival lamps, applied sparingly to "Premium", VIP tiers, and verified artist marks.
- **Neutral Canvas (`#0D0B11`):** An abyssal charcoal black with an imperceptible warm-violet root that anchors backgrounds, preventing the stark flatness of pure `#000000`.
- **Surface Elevation Layers:**
  - `Surface 0`: `#0D0B11` (Root Canvas)
  - `Surface 1`: `#16131D` (Glass Card base, 60–80% opacity)
  - `Surface 2`: `#211C2B` (Interactive sheets, dialogs, inputs)
  - `Surface 3`: `#2D263B` (Hover states, elevated pills)
- **Text & Iconography:**
  - `Text Primary`: `#FFFFFF`
  - `Text Secondary`: `#A39EAF`
  - `Text Muted`: `#686275`
  - `Border Subtle`: `rgba(255, 255, 255, 0.08)`
  - `Border Focus`: `rgba(31, 223, 100, 0.45)`

## Typography

The type system balances rhythmic energy with crystalline clarity on compact OLED displays.

- **Primary Typeface:** `Plus Jakarta Sans` provides clean geometric proportions, high x-height, and generous counters that remain legible in dark backgrounds without halation.
- **Tracking & Weight Strategy:** Headlines utilize tightened letter spacing (`-0.02em` to `-0.03em`) for punchy musical track names and artist identities. Micro-labels, category tags, and metadata take wide uppercase tracking (`+0.02em` to `+0.05em`) to balance small sizes.
- **Multilingual Harmony:** Tamil typography integrates seamlessly alongside Latin glyphs, retaining an equivalent optical scale and baseline balance with adjusted line-height to accommodate Dravidian vertical accents.

## Layout & Spacing

The spatial engine is built around a mobile-first, strict 4px/8px incremental grid designed for ergonomic one-thumb interaction.

### Layout Mechanics
- **Mobile Grid:** Single column fluid canvas anchored by a 16px lateral safety margin (`margin-mobile`), ensuring artwork and text sit comfortably outside curved glass bezels.
- **Horizontal Carousels:** Media rails (Trending Hits, Daily Mixes, New Releases) bleed past the right margin edge using a 12px card-to-card gap, signaling horizontal swipe continuity.
- **Mini-Player Stacking:** A permanent 64px dock area is reserved at the bottom viewport above the 56px global tab bar, creating a layered floating stage for continuous playback control.
- **Vertical Rhythm:**
  - Section headers to content: `space-md` (16px).
  - Inter-section vertical spacing: `space-xl` (32px).
  - Track list item row gap: `space-sm` (8px).

## Elevation & Depth

Visual hierarchy does not rely on harsh drop shadows; instead, it utilizes frosted glass translucency, chromatic luminescence, and micro-borders.

### Depth Hierarchy
1. **Backdrop Base (Level 0):** Flat `#0D0B11` with occasional, static radial gradients (`#1FDF64` at 6% opacity, 180px blur) centered behind hero media or current album art.
2. **Glass Panels (Level 1):** Background `rgba(22, 19, 29, 0.65)` layered with `backdrop-filter: blur(24px)` and a continuous hairline stroke of `rgba(255, 255, 255, 0.08)`.
3. **Floating Controls & Modals (Level 2):** Elevated interactive components (mini player, context menus, bottom sheets) feature `rgba(33, 28, 43, 0.85)`, backdrop blur of 32px, and an ambient shadow: `0 12px 32px -4px rgba(0, 0, 0, 0.65)`.
4. **Active Hero Glow (Level 3):** Playing state indicators and key action buttons emit an outer volumetric aura: `0 0 20px rgba(31, 223, 100, 0.35)`.

## Shapes

The shape system is decisively capsule and pill-oriented, echoing the streamlined acoustic curves of classical instruments and sleek headphone hardware.

### Radius Archetypes
- **Pill (Fully Rounded / 9999px):** Applied to primary and secondary call-to-actions, category filter chips, search input capsules, audio scrub thumbs, and playback toggles.
- **Rounded-XL (24px to 32px):** Used for primary container cards, featured hero banners, modal dialogs, and bottom sheets.
- **Rounded-LG (12px to 16px):** Standard for album cover thumbnails, playlist squares, and inner media surfaces.
- **Micro Detail (4px to 8px):** Reserved for technical metadata badges (e.g., "LOSSLESS", "DOLBY", "EXPLICIT").

## Components

### Buttons
- **Primary Pill:** Background filled with neon green (`#1FDF64`), text in charcoal dark (`#0D0B11`, `label-lg`). Includes a subtle emerald outer glow on hover or active press.
- **Secondary Glass Pill:** Semi-translucent dark fill (`rgba(255, 255, 255, 0.08)`), white text, and hairline border (`rgba(255, 255, 255, 0.15)`).
- **Play FAB / Inline Play:** Circular neon button with centered crisp black icon. Standard dimension: 48px or 56px with a lingering green dispersion glow (`box-shadow: 0 0 24px rgba(31, 223, 100, 0.4)`).

### Chips & Category Selectors
- **Default State:** Pill shape with border `rgba(255, 255, 255, 0.12)`, background `rgba(22, 19, 29, 0.6)`. Text in `#A39EAF`.
- **Selected State:** Solid `#1FDF64` fill with `#0D0B11` typography, zero border, and soft neon bloom.

### Track Lists & Row Items
- **Layout:** 56px height flex row. Left: 44px rounded album thumbnail. Center: stacked track title (`body-md`, bold white) and artist subtitle (`body-sm`, muted lavender). Right: duration stamp and 3-dot context trigger.
- **Active / Playing State:** Track title shifts to `#1FDF64`. An animated 3-bar green equalizer replaces the track index number.

### Input Fields
- **Search Capsule:** 48px height, fully rounded pill shape. Background `rgba(33, 28, 43, 0.6)` with inset search icon in `#686275`. Border transitions from subtle glass edge to `#1FDF64` (40% opacity) on active typing.

### Mini Player & Now Playing Dock
- **Architecture:** Floating dock anchored 8px above bottom navigation. Translucent blurred charcoal pane, left-anchored rotating artwork, track meta, instant thumb play/pause, and a 2px neon green progress hairline running across the bottom edge.

### Cultural Motif Embellishments
- **Subtle Linework Dividers:** Section separators occasionally incorporate faint Kolam-inspired center knots or minimalist Gopuram peak apexes rendered in 10% opacity neon green.