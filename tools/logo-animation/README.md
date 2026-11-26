# Reforged README animation

Run from the repository root with Node.js, Playwright and its Chromium headless shell, and FFmpeg with the `palettegen` and `paletteuse` filters and GIF support on `PATH`. The renderer was exercised with Node.js 24.18.0 and Playwright 1.65.0-alpha-2026-10-30.

```sh
node tools/logo-animation/render.mjs
```

If you use an existing installation outside Node's module search path or `PATH`, set `LOGO_PLAYWRIGHT_MODULE` to the Playwright module directory, `LOGO_CHROMIUM` to the Chromium executable, and `LOGO_FFMPEG` to the FFmpeg executable as needed. The browser runs headlessly and loads the scene and two PNGs over loopback.

The default render is 480×480 at 20 fps for eight seconds. The renderer checks that the loop endpoints match and the lettering lines up with the source at four phases. It keeps intermediate PNGs in an ignored `build/render-*` directory and writes the endlessly looping GIF to `docs/assets/reforged-animated.gif`. If the GIF exceeds 6 MiB, retry with `--size 400` or `--fps 16`.

Built-in imagegen created the [source layers and recorded prompts](../../docs/assets/animation-source/PROVENANCE.md) from the original Reforged artwork. One prompt requested the galaxy with all lettering removed. The other requested the complete lettering on transparency with the background removed. The scene rotates the galaxy in its tilted plane and composites the stationary lettering over it. The CurseForge hero served as a motion reference. All rendered artwork comes from the Reforged layers.
