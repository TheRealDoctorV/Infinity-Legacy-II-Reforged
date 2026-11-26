# Reforged README animation

Run from the repository root with Node.js, Playwright and its Chromium headless shell, and FFmpeg on `PATH`. FFmpeg needs the `libwebp_anim` encoder for the wide banners and GIF support with the `palettegen` and `paletteuse` filters for the square logo.

```sh
node tools/logo-animation/render.mjs
node tools/logo-animation/render.mjs --layout banner
node tools/logo-animation/render.mjs --layout transparent
```

If you use an existing installation outside Node's module search path or `PATH`, set `LOGO_PLAYWRIGHT_MODULE` to the Playwright module directory, `LOGO_CHROMIUM` to the Chromium executable, and `LOGO_FFMPEG` to the FFmpeg executable as needed. The browser runs headlessly and loads the scene and two PNGs over loopback.

All three variants loop every eight seconds. The square GIF is 432×432 at 20 fps. The dark WebP banner is 800×320 at 20 fps. The transparent WebP banner is 640×256 at 16 fps and keeps the soft glow in its alpha channel. Each banner render saves a matching PNG still. The README uses the transparent still for reduced motion. The renderer verifies the loop endpoints and checks that the foreground stays fixed. Intermediate frames go to an ignored `build/render-*` directory. Use `--size` or `--fps` to reduce the file size if needed.

Built-in imagegen created the [source layers and recorded prompts](../../docs/assets/animation-source/PROVENANCE.md) from the original Reforged artwork. One prompt requested the galaxy with all lettering removed. The other requested the complete lettering on transparency with the background removed. The scene rotates the galaxy in its tilted plane and composites the stationary lettering over it. The CurseForge hero served as a motion reference. All rendered artwork comes from the Reforged layers.
