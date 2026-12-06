/* Render index.html frame-by-frame at 1080x1920 / 30fps and encode an MP4. */
import puppeteer from 'puppeteer-core';
import ffmpegPath from '@ffmpeg-installer/ffmpeg';
import { spawn } from 'node:child_process';
import path from 'node:path';
import fs from 'node:fs';
import { fileURLToPath } from 'node:url';

const root = path.dirname(fileURLToPath(import.meta.url));
const out = path.join(root, 'out');
fs.mkdirSync(out, { recursive: true });

const limit = Number(process.env.FRAMES || 0);
const total = limit || 30 * 30;
const audio = path.join(out, 'builderco-bed.wav');
const hasAudio = fs.existsSync(audio);
const dest = path.join(out, limit ? 'preview-part.mp4' : 'Builderco-Android-Reel-30s.mp4');

const browser = await puppeteer.launch({
  executablePath: 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  headless: 'new',
  args: [
    '--no-sandbox', '--allow-file-access-from-files',
    '--hide-scrollbars', '--force-color-profile=srgb', '--disable-lcd-text',
    '--font-render-hinting=none',
  ],
  defaultViewport: { width: 1080, height: 1920, deviceScaleFactor: 1 },
  protocolTimeout: 600000,
});
const page = await browser.newPage();
const errors = [];
page.on('pageerror', e => errors.push(e.message));
await page.goto('file:///' + path.join(root, 'index.html').replace(/\\/g, '/') + '?render=1', { waitUntil: 'load' });
await page.waitForFunction('window.__ready === true', { timeout: 60000 });

const args = [
  '-y', '-hide_banner', '-loglevel', 'error',
  '-f', 'image2pipe', '-framerate', '30', '-vcodec', 'mjpeg', '-i', '-',
];
if (hasAudio) args.push('-i', audio);
args.push(
  '-map', '0:v',
  ...(hasAudio ? ['-map', '1:a'] : []),
  '-c:v', 'libx264', '-preset', 'medium', '-crf', '17', '-profile:v', 'high', '-level', '4.2',
  '-pix_fmt', 'yuv420p', '-g', '60', '-r', '30',
  ...(hasAudio ? ['-c:a', 'aac', '-b:a', '192k', '-ar', '48000'] : []),
  '-shortest', '-movflags', '+faststart',
  '-metadata', 'title=Builderco — Built on trust (30s)',
  '-metadata', 'comment=Builderco for Android. 1080x1920, 30fps.',
  dest,
);

const ff = spawn(ffmpegPath.path, args, { stdio: ['pipe', 'inherit', 'inherit'] });
const done = new Promise((res, rej) => {
  ff.on('close', code => code === 0 ? res() : rej(new Error('ffmpeg exited ' + code)));
  ff.on('error', rej);
});
const started = Date.now();

for (let i = 0; i < total; i++) {
  const t = (i / 30);
  await page.evaluate(t => window.__still(t), t);
  const frame = await page.screenshot({ type: 'jpeg', quality: 96, optimizeForSpeed: true, captureBeyondViewport: false });
  if (!ff.stdin.write(frame)) await new Promise(r => ff.stdin.once('drain', r));
  if (i % 60 === 0) {
    const pct = ((i / total) * 100).toFixed(0);
    const s = ((Date.now() - started) / 1000).toFixed(0);
    console.log(`frame ${i}/${total} (${pct}%) · ${s}s`);
  }
}
ff.stdin.end();
await done;

/* poster still for thumbnails */
await page.evaluate(() => window.__still(27.4));
await page.screenshot({ path: path.join(out, 'poster.jpg'), type: 'jpeg', quality: 92 });

await browser.close();
if (errors.length) console.warn('page errors:', errors);
const mb = (fs.statSync(dest).size / 1e6).toFixed(1);
console.log(`\n✓ ${dest}  ${mb}MB  ${((Date.now() - started) / 1000).toFixed(0)}s  audio=${hasAudio}`);
