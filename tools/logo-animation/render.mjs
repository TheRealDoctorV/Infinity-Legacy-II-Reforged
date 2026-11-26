import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, rename, stat, writeFile } from 'node:fs/promises';
import { createServer } from 'node:http';
import { createRequire } from 'node:module';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseArgs } from 'node:util';

const require = createRequire(import.meta.url);
const repo = fileURLToPath(new URL('../../', import.meta.url));
const build = join(repo, 'tools', 'logo-animation', 'build');
const output = join(repo, 'docs', 'assets', 'reforged-animated.gif');
const duration = 8;
const { values: options } = parseArgs({ options: {
  size: { type: 'string', default: '480' },
  fps: { type: 'string', default: '20' },
} });
const size = Number(options.size);
const fps = Number(options.fps);
if (!Number.isInteger(size) || size < 1 || size > 1254 || !Number.isInteger(fps) || fps < 1 || fps > 50) {
  throw new Error('Use an integer --size from 1 to 1254 and an integer --fps from 1 to 50');
}

const { chromium } = require(process.env.LOGO_PLAYWRIGHT_MODULE ?? 'playwright');
const ffmpeg = process.env.LOGO_FFMPEG ?? 'ffmpeg';
const scene = '/tools/logo-animation/scene.html';
const lettering = '/docs/assets/animation-source/lettering.png';
const assets = new Map([
  [scene, 'text/html; charset=utf-8'],
  ['/docs/assets/animation-source/galaxy.png', 'image/png'],
  [lettering, 'image/png'],
]);

async function renderFrames(run) {
  const files = new Map(await Promise.all([...assets].map(async ([path, type]) =>
    [path, { type, data: await readFile(join(repo, path)) }])));
  const server = createServer((request, response) => {
    const path = request.url.split('?')[0];
    const asset = files.get(path);
    if (request.method !== 'GET' || !asset) {
      response.writeHead(404).end();
      return;
    }
    response.writeHead(200, { 'Content-Type': asset.type }).end(asset.data);
  });
  await new Promise((resolve, reject) => {
    server.once('error', reject);
    server.listen(0, '127.0.0.1', resolve);
  });

  let browser;
  try {
    browser = await chromium.launch({
      headless: true,
      executablePath: process.env.LOGO_CHROMIUM,
      args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'],
    });
    const origin = `http://127.0.0.1:${server.address().port}`;
    const page = await browser.newPage({ serviceWorkers: 'block' });
    await page.route('**/*', (route) => {
      const url = new URL(route.request().url());
      return url.origin === origin && assets.has(url.pathname) ? route.continue() : route.abort();
    });
    const sceneErrors = [];
    page.on('pageerror', (error) => sceneErrors.push(error.message));
    await page.goto(`${origin}${scene}?size=${size}`);
    try {
      await page.waitForFunction(() => typeof window.renderFrame === 'function', undefined, { timeout: 10_000 });
    } catch (error) {
      throw new Error(sceneErrors.join('\n') || 'The canvas scene did not initialize', { cause: error });
    }
    const letteringPixels = await page.evaluate(async ({ lettering, duration }) => {
      const canvas = document.querySelector('canvas');
      const context = canvas.getContext('2d');
      const { width, height } = canvas;
      const layer = new OffscreenCanvas(width, height).getContext('2d');
      const image = new Image();
      image.src = lettering;
      await image.decode();
      layer.imageSmoothingQuality = 'high';
      layer.drawImage(image, 0, 0, width, height);
      const foreground = layer.getImageData(0, 0, width, height).data;

      window.renderFrame(0);
      const start = canvas.toDataURL();
      window.renderFrame(duration);
      if (canvas.toDataURL() !== start) throw new Error('Loop endpoints differ');

      let count = 0;
      for (const time of [0, 2, 4, 6]) {
        window.renderFrame(time);
        if (time && canvas.toDataURL() === start) throw new Error('Galaxy frame did not change');
        const frame = context.getImageData(0, 0, width, height).data;
        count = 0;
        for (let i = 0; i < frame.length; i += 4) {
          const alpha = foreground[i + 3];
          // The artwork's solid interiors are mostly alpha 253. Allow the
          // background contribution, plus one level for 8-bit rounding.
          if (alpha < 252) continue;
          const tolerance = 255 - alpha + 1;
          if ([0, 1, 2].some((channel) => Math.abs(frame[i + channel] - foreground[i + channel]) > tolerance)) {
            throw new Error(`Lettering pixels differ at ${time}s`);
          }
          count++;
        }
      }
      if (!count) throw new Error('No near-opaque lettering pixels found');
      return count;
    }, { lettering, duration });
    console.log(`Loop endpoints match. Verified ${letteringPixels} near-opaque lettering pixels at four phases.`);

    for (let frame = 0; frame < duration * fps; frame++) {
      const png = await page.evaluate((time) => {
        window.renderFrame(time);
        return document.querySelector('canvas').toDataURL('image/png').split(',')[1];
      }, frame / fps);
      await writeFile(join(run, `frame-${String(frame).padStart(4, '0')}.png`), png, 'base64');
    }
    console.log(`Rendered ${duration * fps} frames at ${size}×${size}, ${fps} fps.`);
  } finally {
    try {
      await browser?.close();
    } finally {
      await new Promise((resolve) => server.close(resolve));
    }
  }
}

async function encodeGif(run) {
  const gif = join(run, 'reforged-animated.gif');
  const lastFrameTime = Math.round((duration * fps - 1) * 100 / fps);
  const finalDelay = duration * 100 - lastFrameTime;
  const filter = '[0:v]split[frames][colors];[colors]palettegen[palette];' +
    '[frames][palette]paletteuse=dither=bayer:bayer_scale=5:diff_mode=rectangle';
  console.log(`Encoding with FFmpeg. Render files are in ${run}`);
  await new Promise((resolve, reject) => {
    const child = spawn(ffmpeg, [
      '-hide_banner', '-nostdin', '-loglevel', 'warning', '-framerate', String(fps),
      '-i', join(run, 'frame-%04d.png'), '-filter_complex', filter,
      '-loop', '0', '-final_delay', String(finalDelay), gif,
    ], { stdio: ['ignore', 'inherit', 'inherit'], windowsHide: true });
    child.once('error', reject);
    child.once('close', (code, signal) => {
      if (code === 0) resolve();
      else reject(new Error(`FFmpeg exited with ${signal ?? `code ${code}`}`));
    });
  });
  const { size: bytes } = await stat(gif);
  if (bytes > 6 * 1024 * 1024) {
    throw new Error(`${bytes} bytes exceeds 6 MiB. Try --size 400 or --fps 16.`);
  }
  await rename(gif, output);
  console.log(`Wrote ${output} (${bytes} bytes).`);
}

await mkdir(build, { recursive: true });
const run = await mkdtemp(join(build, 'render-'));
await renderFrames(run);
await encodeGif(run);
