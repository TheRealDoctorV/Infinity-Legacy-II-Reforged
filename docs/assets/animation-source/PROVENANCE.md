# Reforged animation artwork

These two layers were created from this project's existing `../reforged.png` logo with the **built-in imagegen tool** on 2026-11-26. The original static logo is retained. The CurseForge animation was a motion reference only; none of its frames or promotional artwork are included here.

The generated layers are assembled by the renderer in [`tools/logo-animation`](../../../tools/logo-animation). They are Reforged branding assets, subject to the repository's [component-specific terms](../../../LICENSE.md).

## Galaxy background — `galaxy.png`

Prompt:

> Edit the supplied Reforged logo to produce ONLY its clean background layer for a layered motion graphic. Remove ALL typography, ALL letter outlines and frames, the words INFINITY LEGACY and REFORGED, and the large central Roman numeral II. Reconstruct the previously hidden nebula naturally. Keep the same square composition, deep nearly black violet space background, sparse small stars and vivid violet/magenta galaxy vortex. The spiral galaxy is elliptical in perspective, broad across the lower-middle of the square, centered near x=50%, y=64%, with the same luminous white-violet core and detailed flowing violet spiral arms. Preserve the original dark empty upper and lower margins, so foreground lettering can later sit there. Match the original luminous texture, color and lighting closely. This is a clean animation BACKGROUND PLATE, not a new logo. Absolutely no text, symbols, numbers, letter shapes, frames or watermarks. Sharp detailed high-quality square raster.

## Transparent foreground — `lettering.png`

Prompt (transparent background enabled):

> Create the precise isolated FOREGROUND LAYER of this existing square logo, preserving its design and placement. Keep only: (1) the top neon-framed INFINITY LEGACY wordmark, (2) the large central metallic Roman numeral II, and (3) the bottom neon-framed REFORGED wordmark. Keep all spelling, letter geometry, purple/magenta neon outlines, bevels, metallic highlights, relative sizes and original positions. Same square canvas and generous outer safety margin; do not rearrange or crop any lettering. Remove ALL space background, stars, galaxy, nebula and unrelated light trails. Everything outside the lettering, the wordmark frames and their immediate subtle neon glow must be truly TRANSPARENT, including gaps around and between the numeral II. The dark letter interiors and inside of framed wordmarks may remain as in the original. No background rectangle, no checkerboard baked in, no new text, no watermark. This is an alpha foreground plate to be composited over a separately animated version of the existing purple galaxy. Keep the foreground as faithful to the reference as possible.
