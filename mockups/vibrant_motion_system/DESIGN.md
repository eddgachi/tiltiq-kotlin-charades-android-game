---
name: Vibrant Motion System
colors:
  surface: '#fcf8ff'
  surface-dim: '#dcd8e5'
  surface-bright: '#fcf8ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f5f2ff'
  surface-container: '#f0ecf9'
  surface-container-high: '#eae6f4'
  surface-container-highest: '#e4e1ee'
  on-surface: '#1b1b24'
  on-surface-variant: '#464555'
  inverse-surface: '#302f39'
  inverse-on-surface: '#f3effc'
  outline: '#777587'
  outline-variant: '#c7c4d8'
  surface-tint: '#4d44e3'
  primary: '#3525cd'
  on-primary: '#ffffff'
  primary-container: '#4f46e5'
  on-primary-container: '#dad7ff'
  inverse-primary: '#c3c0ff'
  secondary: '#9d4300'
  on-secondary: '#ffffff'
  secondary-container: '#fd761a'
  on-secondary-container: '#5c2400'
  tertiary: '#005338'
  on-tertiary: '#ffffff'
  tertiary-container: '#006e4b'
  on-tertiary-container: '#67f4b7'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#e2dfff'
  primary-fixed-dim: '#c3c0ff'
  on-primary-fixed: '#0f0069'
  on-primary-fixed-variant: '#3323cc'
  secondary-fixed: '#ffdbca'
  secondary-fixed-dim: '#ffb690'
  on-secondary-fixed: '#341100'
  on-secondary-fixed-variant: '#783200'
  tertiary-fixed: '#6ffbbe'
  tertiary-fixed-dim: '#4edea3'
  on-tertiary-fixed: '#002113'
  on-tertiary-fixed-variant: '#005236'
  background: '#fcf8ff'
  on-background: '#1b1b24'
  surface-variant: '#e4e1ee'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 72px
    fontWeight: '800'
    lineHeight: 80px
    letterSpacing: -0.02em
  display-md:
    fontFamily: Inter
    fontSize: 48px
    fontWeight: '800'
    lineHeight: 56px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
  title-lg:
    fontFamily: Inter
    fontSize: 22px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 26px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.1px
rounded:
  sm: 0.5rem
  DEFAULT: 1rem
  md: 1.5rem
  lg: 2rem
  xl: 3rem
  full: 9999px
spacing:
  base: 8px
  xs: 4px
  sm: 12px
  md: 24px
  lg: 40px
  xl: 64px
  gutter: 16px
  margin-mobile: 20px
  margin-desktop: 48px
---

## Brand & Style
The design system is engineered for high-energy, social environments where movement is the primary mechanic. The brand personality is **exuberant, inclusive, and kinetic**, evoking the thrill of a fast-paced game night.

The style is a **Hyper-Modern Material 3** variant, blending the structural reliability of Google’s design language with a more expressive, playful layer. We utilize high-contrast surfaces to ensure the game remains playable in varying lighting conditions—from dim living rooms to bright outdoor parties. The visual language emphasizes physical movement through large hit targets, generous spacing, and a "bouncy" tactile feel that mirrors the head-tiling gesture of the gameplay.

## Colors
The palette is centered around a bold **Indigo (#4F46E5)** as the core brand anchor, providing a trustworthy but energetic foundation. To support team-based gameplay and game-state feedback, we employ a quad-accent system:

- **Primary (Indigo):** Core UI, navigation, and default states.
- **Team A / Warning (Sunset Orange):** High-energy actions and team identification.
- **Team B / Success (Emerald Green):** Positive feedback and secondary team identification.
- **Special / Tertiary (Royal Purple):** Power-ups, rare categories, or third-party interactions.

Color application must maintain a **WCAG AA contrast ratio** minimum. During gameplay, background tints should subtly shift to match the active team's color to provide peripheral feedback to observers.

## Typography
We utilize **Inter** across all levels for its exceptional legibility and modern, neutral tone that allows our vibrant colors to take center stage. 

- **Gameplay Focus:** The `display-lg` and `display-md` styles are the workhorses of the gameplay loop. They are sized for maximum visibility at arm's length when the device is held against the forehead.
- **Hierarchy:** Use "Extra Bold" (800) for display titles to create a punchy, editorial feel. Use "Semi Bold" (600) for interactive labels to ensure clarity against vibrant button backgrounds.
- **Scale:** On mobile devices during active play, typography should prioritize width to avoid awkward word breaks in landscape mode.

## Layout & Spacing
This design system employs a **8px linear scale** for consistent rhythm. 

### Landscape-First Gameplay
As a head-tilt game, the layout prioritizes the **Landscape orientation**. 
- **The Play Zone:** A central 12-column fluid container for the word-to-guess.
- **The Safe Zones:** 80px side margins to account for fingers gripping the device edges.
- **Reflow:** In Portrait mode (menus/lobby), the layout shifts to a standard vertical stack with a 4-column grid.

Spacing should be generous (`md` or `lg`) to prevent accidental taps during erratic movement.

## Elevation & Depth
Depth is communicated through **Tonal Layers** and **Ambient Shadows**, following the Material 3 "Surface Container" philosophy but with increased diffusion.

- **Level 0 (Background):** Flat `#F8FAFC`, used for the base canvas.
- **Level 1 (Cards):** White surfaces with a `1px` subtle stroke and a soft, wide-spread shadow (15% opacity of the primary indigo) to make elements feel like they are floating.
- **Level 2 (Active States):** Elevated via a secondary "glow" shadow using the accent color of the team (e.g., a soft orange glow for Team A cards).
- **Movement:** During tilts, elements should use translation (Y-axis) and scale (1.02x) rather than just shadow changes to signify interactivity.

## Shapes
The design system adopts a **Pill-shaped (3)** logic. Large corner radii (24dp+) are mandatory for all container elements to reinforce the "friendly and social" brand attribute. 

- **Small Components:** Chips and mini-buttons use a full circular radius.
- **Standard Components:** Cards and modals use a 28dp radius.
- **Gameplay Card:** The main word card uses a 32dp radius to appear soft and toy-like.

## Components

### Buttons
Buttons are high-gloss or bold-solid. **Primary Buttons** should use the Indigo base with white text and a 2px "bottom-heavy" shadow to create a tactile, 3D effect. **Action Buttons** (Correct/Pass) use full-width landscape triggers to be easily pressed by thumbs while holding the device.

### Cards
Material 3 cards are used for categories and scoreboards. They feature "Icon-Top" layouts with `title-lg` typography. For gameplay, cards include a subtle linear gradient background (5% opacity) to provide depth.

### Chips & Tags
Used for difficulty levels (Easy, Medium, Hard) and timers. These are fully pill-shaped with high-contrast fills.

### Progress Bars
Thick, 12dp height progress bars with rounded caps. The track is a de-saturated version of the primary color, while the indicator uses a vibrant gradient of the active team's color.

### Feedback Overlays
When a user tilts "Correct" (Down) or "Pass" (Up), a full-screen flash of green or orange occurs with a 20% opacity blur, providing instant haptic and visual confirmation to the player and the crowd.