import puppeteer from 'puppeteer-core';
import path from 'node:path';
import fs from 'node:fs';
import { fileURLToPath } from 'node:url';

const root = path.dirname(fileURLToPath(import.meta.url));
const out = path.join(root, 'out', 'stills');
fs.mkdirSync(out, { recursive: true });

const browser = await puppeteer.launch({
  executablePath: 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  headless: 'new',
  args: ['--no-sandbox', '--disable-gpu', '--allow-file-access-from-files', '--hide-scrollbars'],
  defaultViewport: { width: 1080, height: 1920, deviceScaleFactor: 1 },
});
const page = await browser.newPage();
const errors = [];
page.on('console', m => { if (m.type() === 'error') errors.push('console: ' + m.text()); });
page.on('pageerror', e => errors.push('pageerror: ' + e.message));
await page.goto('file:///' + path.join(root, 'index.html').replace(/\\/g, '/') + '?render=1', { waitUntil: 'load' });
await page.waitForFunction('window.__ready === true', { timeout: 30000 });

const fonts = await page.evaluate(() => ({
  sg: document.fonts.check('700 100px "Space Grotesk"'),
  pj: document.fonts.check('700 100px "Plus Jakarta"'),
  is: document.fonts.check('italic 400 100px "Instrument Serif"'),
}));
console.log('fonts', fonts);

const measure = async (t, sels) => page.evaluate((t, sels) => {
  window.seek(t);
  const stage = document.getElementById('stage');
  const sr = stage.getBoundingClientRect();
  const k = sr.width / 1080;
  return sels.map(sel => {
    const el = document.querySelector(sel);
    const r = el.getBoundingClientRect();
    return { sel, x: Math.round((r.left - sr.left) / k), y: Math.round((r.top - sr.top) / k), w: Math.round(r.width / k), h: Math.round(r.height / k) };
  });
}, t, sels);

const scenes = [
  [2.4, ['.s1 .head', '.s1 .subbox', '.s1 .stamp', '.s1 .brandline', '.s1 .chapter']],
  [7.2, ['.s2 .head', '.s2 .phone3d', '.s2 .cap', '.s2 .f1', '.s2 .f2']],
  [12.6, ['.s3 .head', '.s3 .list', '.s3 .foot', '.s3 .note']],
  [17.0, ['.s4 .head', '.s4 .subbox', '.s4 .phone3d', '.s4 .bubble.them', '.s4 .bubble.me', '.s4 .f1']],
  [22.6, ['.s5 .head', '.s5 .cards', '.s5 .card3d.c1', '.s5 .card3d.c2', '.s5 .card3d.c3', '.s5 .cap']],
  [27.6, ['.s6 .icon3dWrap', '.s6 .wordmark', '.s6 .tag', '.s6 .cta', '.s6 .micro']],
];
for (const [t, sels] of scenes) {
  console.log('\nT=' + t);
  console.log(JSON.stringify(await measure(t, sels)));
}

// text clipping at settled state for each heading
await page.evaluate(() => window.seek(2.4));
for (const t of [2.4, 7.2, 12.6, 17.0, 22.6, 27.6]) {
  const res = await page.evaluate(t => {
    window.seek(t);
    const sr = document.getElementById('stage').getBoundingClientRect();
    const k = sr.width / 1080;
    return [...document.querySelectorAll('.scene')].flatMap(s => {
      if (!s.querySelector('.line')) return [];
      return [...s.querySelectorAll('.line > span')].map(el => {
        const range = document.createRange();
        range.selectNodeContents(el);
        const rr = range.getBoundingClientRect();
        const pr = el.parentElement.getBoundingClientRect();
        return {
          text: el.textContent.trim().slice(0, 26),
          w: Math.round(rr.width / k),
          x: Math.round((rr.left - sr.left) / k),
          parentW: Math.round(pr.width / k),
          fs: getComputedStyle(el).fontSize,
          overflow: rr.width > pr.width + 2 || rr.left < pr.left - 1 || rr.right > pr.right + 1,
        };
      });
    });
  }, t);
  console.log('\nLINES T=' + t);
  console.log(JSON.stringify(res));
}

// tap alignment at the moment it shows
const tap = await page.evaluate(() => {
  window.seek(17.5);
  const t = document.querySelector('.s4 .tap').getBoundingClientRect();
  const w = document.querySelector('.s4 .profActions .w').getBoundingClientRect();
  return { dx: Math.round((t.left + t.width / 2) - (w.left + w.width / 2)), dy: Math.round((t.top + t.height / 2) - (w.top + w.height / 2)) };
});
console.log('\ntap delta at 17.5s', tap);

for (const t of [1.35, 6.55, 11.55, 16.85, 21.55, 27.55]) {
  await page.evaluate(t => window.__still(t), t);
  const p = path.join(out, `frame-${String(t).replace('.', '_')}.jpg`);
  await page.screenshot({ path: p, type: 'jpeg', quality: 90 });
  console.log('still', p, fs.statSync(p).size);
}
console.log('errors', errors);
await browser.close();
