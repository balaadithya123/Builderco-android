/* QA pass: geometry inside safe zones, no clipped headings, no dead frames. */
import puppeteer from 'puppeteer-core';
import path from 'node:path';
import crypto from 'node:crypto';
import fs from 'node:fs';
import { fileURLToPath } from 'node:url';

const root = path.dirname(fileURLToPath(import.meta.url));
const browser = await puppeteer.launch({
  executablePath: 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  headless: 'new',
  args: ['--no-sandbox', '--allow-file-access-from-files', '--hide-scrollbars'],
  defaultViewport: { width: 1080, height: 1920, deviceScaleFactor: 1 },
  protocolTimeout: 600000,
});
const page = await browser.newPage();
const errors = [];
page.on('pageerror', e => errors.push(e.message));
page.on('console', m => { if (m.type() === 'error') errors.push(m.text()); });
await page.goto('file:///' + path.join(root, 'index.html').replace(/\\/g, '/') + '?render=1', { waitUntil: 'load' });
await page.waitForFunction('window.__ready === true', { timeout: 30000 });

const fails = [];
const warn = [];
const ok = (cond, msg) => cond ? null : fails.push(msg);

/* 1. exactly one foreground scene per moment, and it's the expected one */
const sceneAt = async t => page.evaluate(t => {
  window.seek(t);
  return [...document.querySelectorAll('.scene')].map((s, i) => ({
    i: i + 1, op: Number(getComputedStyle(s).opacity), z: Number(getComputedStyle(s).zIndex),
  })).filter(s => s.op > 0.99).sort((a, b) => b.z - a.z);
}, t);
for (let t = 0.6; t < 30; t += 0.5) {
  const vis = await sceneAt(t);
  const expected = Math.min(6, Math.floor(t / 5) + 1);
  const top = vis[0];
  if (!top) { fails.push(`t=${t}: no scene visible`); continue; }
  if (top.i !== expected) fails.push(`t=${t}: top scene ${top.i}, expected ${expected}`);
}

/* 2. geometry at settled moments (full-bleed centered copy is checked by text width) */
const SAFE = { x0: 48, x1: 1032, y0: 96, y1: 1640 };
const checks = [
  [2.4, '.s1 .head'], [2.4, '.s1 .subbox'], [2.4, '.s1 .stamp'],
  [7.2, '.s2 .head'], [7.2, '.s2 .phone3d'],
  [12.6, '.s3 .head'], [12.6, '.s3 .list'], [12.6, '.s3 .foot'], [12.6, '.s3 .caption'],
  [17.4, '.s4 .head'], [17.4, '.s4 .subbox'], [17.4, '.s4 .phone3d'], [17.4, '.s4 .f1'],
  [22.6, '.s5 .head'], [22.6, '.s5 .card3d.c1'], [22.6, '.s5 .card3d.c3'],
  [27.6, '.s6 .cta'], [27.6, '.s6 .micro'],
];
for (const [t, sel] of checks) {
  const b = await page.evaluate((t, sel) => {
    window.seek(t);
    const st = document.getElementById('stage').getBoundingClientRect();
    const k = st.width / 1080;
    const r = document.querySelector(sel).getBoundingClientRect();
    return { x: (r.left - st.left) / k, y: (r.top - st.top) / k, right: (r.right - st.left) / k, bottom: (r.bottom - st.top) / k };
  }, t, sel);
  ok(b.x >= SAFE.x0 - 1 && b.right <= SAFE.x1 + 1, `${sel} @${t}s x ${Math.round(b.x)}..${Math.round(b.right)} outside ${SAFE.x0}..${SAFE.x1}`);
  ok(b.y >= SAFE.y0 - 1 && b.bottom <= SAFE.y1 + 1, `${sel} @${t}s y ${Math.round(b.y)}..${Math.round(b.bottom)} outside ${SAFE.y0}..${SAFE.y1}`);
}

/* centered full-width lines: the text itself must stay narrow */
const caps = [[7.2, '.s2 .cap'], [22.6, '.s5 .cap'], [27.6, '.s6 .micro'], [27.6, '.s6 .tag']];
for (const [t, sel] of caps) {
  const w = await page.evaluate((t, sel) => {
    window.seek(t);
    const st = document.getElementById('stage').getBoundingClientRect();
    const range = document.createRange();
    range.selectNodeContents(document.querySelector(sel));
    return range.getBoundingClientRect().width / (st.width / 1080);
  }, t, sel);
  ok(w <= 960, `${sel} @${t}s text runs ${Math.round(w)}px wide`);
}

/* 3. heading lines in the active scene must not overflow their mask */
for (const t of [2.4, 7.2, 12.6, 17.4, 22.6]) {
  const bad = await page.evaluate(t => {
    window.seek(t);
    const n = Math.min(6, Math.floor(t / 5) + 1);
    return [...document.querySelectorAll(`.s${n} .line > span`)].filter(el => {
      const range = document.createRange();
      range.selectNodeContents(el);
      const r = range.getBoundingClientRect(), p = el.parentElement.getBoundingClientRect();
      return r.width > p.width + 2 || r.right > p.right + 1 || r.left < p.left - 1;
    }).map(el => el.textContent.trim());
  }, t);
  ok(bad.length === 0, `@${t}s clipped headings: ${bad.join(', ')}`);
}

/* 4. phones must not scroll (content cut off inside the mock) */
for (const t of [7.2, 17.4, 22.6]) {
  const over = await page.evaluate(t => {
    window.seek(t);
    return [...document.querySelectorAll('.scene .screen')].map(el => el.scrollHeight - el.clientHeight).filter(n => n > 1);
  }, t);
  ok(over.length === 0, `@${t}s phone screen overflows by ${over.join(',')}px`);
}

/* 5. no dead frames: consecutive stills must differ */
let prev = null, dead = 0;
for (let t = 0; t < 30; t += 2) {
  await page.evaluate(t => window.__still(t), t);
  const buf = await page.screenshot({ type: 'jpeg', quality: 70, optimizeForSpeed: true });
  const h = crypto.createHash('md5').update(buf).digest('hex');
  if (h === prev) { dead++; fails.push(`dead frame at ${t}s`); }
  prev = h;
}

/* 6. fonts */
const fonts = await page.evaluate(async () => {
  await document.fonts.ready;
  return {
    space: document.fonts.check('700 100px "Space Grotesk"'),
    jakarta: document.fonts.check('700 100px "Plus Jakarta"'),
    serif: document.fonts.check('italic 400 100px "Instrument Serif"'),
  };
});
for (const [k, v] of Object.entries(fonts)) ok(v, `font not loaded: ${k}`);

const report = {
  framesPerSecond: 30,
  deadFrames: dead,
  fonts,
  pageErrors: errors,
  failures: fails,
  warnings: warn,
  result: fails.length ? 'FAIL' : 'PASS',
};
fs.writeFileSync(path.join(root, 'out', 'qa.json'), JSON.stringify(report, null, 2));
console.log(JSON.stringify(report, null, 1));
await browser.close();
process.exit(fails.length ? 1 : 0);
