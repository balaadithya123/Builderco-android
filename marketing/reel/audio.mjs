/* 30s original sound bed for the Builderco reel — no samples, no licensing. */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const SR = 48000;
const DUR = 30;
const N = SR * DUR;
const L = new Float32Array(N);
const R = new Float32Array(N);
const root = path.dirname(fileURLToPath(import.meta.url));
let seed = 20261205;
const rand = () => (seed = (seed * 1664525 + 1013904223) >>> 0) / 4294967296;
const hz = m => 440 * Math.pow(2, (m - 69) / 12);
const clamp = (x, a, b) => Math.max(a, Math.min(b, x));

function put(i, v, pan = 0) {
  if (i < 0 || i >= N) return;
  const l = Math.cos((pan + 1) * Math.PI / 4);
  const r = Math.sin((pan + 1) * Math.PI / 4);
  L[i] += v * l;
  R[i] += v * r;
}
function tone(t0, dur, f, amp, { attack = 0.01, decay = 0, pan = 0, type = 'sine', detune = 0 } = {}) {
  const i0 = Math.floor(t0 * SR), n = Math.floor(dur * SR);
  for (let j = 0; j < n; j++) {
    const t = j / SR;
    const a = Math.min(1, t / Math.max(0.001, attack));
    const d = decay ? Math.exp(-t / decay) : 1;
    const r = Math.min(1, (dur - t) / 0.08);
    const ph = 2 * Math.PI * f * t;
    let s = Math.sin(ph + detune);
    if (type === 'tri') s = 2 / Math.PI * Math.asin(s);
    if (type === 'bell') s = Math.sin(ph) + 0.35 * Math.sin(ph * 2.01) * Math.exp(-t / (decay || 1));
    put(i0 + j, s * a * d * r * amp, pan);
  }
}
function noiseBurst(t0, dur, amp, { lp = 4000, hp = 0, decay = 0.08, pan = 0 } = {}) {
  const i0 = Math.floor(t0 * SR), n = Math.floor(dur * SR);
  let y = 0, prev = 0, yh = 0;
  const a = 1 - Math.exp(-2 * Math.PI * lp / SR);
  for (let j = 0; j < n; j++) {
    const t = j / SR;
    const x = rand() * 2 - 1;
    y += a * (x - y);
    let s = hp ? (y - prev) : y;
    prev = y;
    const env = Math.exp(-t / Math.max(0.005, decay)) * Math.min(1, t / 0.002);
    put(i0 + j, s * env * amp, pan);
  }
}

/* ── harmony: warm, wide, slow ─────────────────────────── */
const chords = [
  { at: 0, root: 48, notes: [55, 59, 62, 64, 67] },
  { at: 2, root: 45, notes: [52, 55, 59, 60, 64] },
  { at: 4, root: 41, notes: [48, 52, 55, 57, 60] },
  { at: 6, root: 43, notes: [50, 52, 55, 59, 62] },
  { at: 8, root: 48, notes: [55, 59, 62, 64, 67] },
  { at: 10, root: 45, notes: [52, 55, 59, 60, 64] },
  { at: 12, root: 41, notes: [48, 52, 55, 57, 60] },
  { at: 14, root: 43, notes: [50, 52, 55, 59, 62] },
  { at: 16, root: 48, notes: [55, 59, 62, 64, 67] },
  { at: 18, root: 45, notes: [52, 55, 59, 60, 64] },
  { at: 20, root: 41, notes: [48, 52, 55, 57, 60] },
  { at: 22, root: 43, notes: [50, 52, 55, 59, 62] },
  { at: 24, root: 48, notes: [55, 59, 62, 64, 67, 72] },
];
for (const c of chords) {
  const len = c.at >= 24 ? 6 : 2;
  for (let k = 0; k < c.notes.length; k++) {
    const f = hz(c.notes[k]);
    const pan = (k / (c.notes.length - 1) - 0.5) * 0.55;
    tone(c.at, len + 0.9, f, 0.030, { attack: 0.55, decay: 1.9, pan });
    tone(c.at + 0.012, len + 0.9, f, 0.012, { attack: 0.7, decay: 2.2, pan: -pan, detune: 0.7 });
    tone(c.at, len + 0.7, f * 2, 0.007, { attack: 0.9, decay: 1.2, pan: pan * 0.4, type: 'tri' });
  }
  tone(c.at, len + 0.5, hz(c.root), 0.085, { attack: 0.14, decay: 2.4, pan: 0 });
  tone(c.at, len + 0.5, hz(c.root + 12), 0.022, { attack: 0.2, decay: 1.8, pan: 0.1 });
}

/* ── soft pulse section ────────────────────────────────── */
for (let t = 0.5; t < 25; t += 1) {
  tone(t, 0.22, 62, 0.075, { attack: 0.002, decay: 0.055, pan: 0 });
  tone(t, 0.1, 46, 0.06, { attack: 0.002, decay: 0.09 });
}
for (let t = 5.5; t < 25; t += 2) {
  noiseBurst(t, 0.16, 0.032, { lp: 2600, hp: 700, decay: 0.035, pan: -0.18 });
  noiseBurst(t + 0.01, 0.12, 0.018, { lp: 5200, hp: 1800, decay: 0.025, pan: 0.2 });
}
for (let t = 5; t < 25; t += 0.5) {
  noiseBurst(t + (Math.round(t * 2) % 2 ? 0.014 : 0), 0.05, 0.010, { lp: 12000, hp: 6000, decay: 0.012, pan: 0.24 });
}
/* plucked arpeggio, low in the mix */
const arp = [0, 2, 4, 3, 1, 3, 4, 2];
let ai = 0;
for (let t = 5; t < 24.5; t += 0.25) {
  const c = chords.filter(c => c.at <= t).pop() || chords[0];
  const note = c.notes[arp[ai++ % arp.length]] + 12;
  tone(t + 0.01, 0.32, hz(note), 0.012, { attack: 0.005, decay: 0.16, pan: ai % 2 ? 0.3 : -0.3 });
}

/* ── scene transitions: whoosh + low thump ─────────────── */
for (const cut of [4.62, 9.62, 14.62, 19.62, 24.62]) {
  const i0 = Math.floor((cut - 0.36) * SR), n = Math.floor(0.85 * SR);
  let y = 0, y2 = 0;
  for (let j = 0; j < n; j++) {
    const t = j / SR;
    const p = t / 0.85;
    const fc = 300 + 5000 * Math.sin(Math.PI * Math.min(1, p * 1.2));
    const a = 1 - Math.exp(-2 * Math.PI * fc / SR);
    const x = rand() * 2 - 1;
    y += a * (x - y);
    y2 += a * 0.6 * (y - y2);
    const env = Math.sin(Math.PI * clamp(p, 0, 1)) ** 1.6;
    put(i0 + j, y2 * env * 0.11, Math.sin(p * 6) * 0.2);
  }
  tone(cut - 0.02, 0.5, 52, 0.10, { attack: 0.004, decay: 0.12 });
  tone(cut - 0.02, 0.35, 98, 0.035, { attack: 0.004, decay: 0.08 });
}

/* ── tiny UI ticks, synced to card pop-ins ─────────────── */
for (const t of [5.55, 5.95, 10.7, 10.95, 15.95, 16.25, 20.7, 20.95, 21.2, 25.55, 25.9]) {
  tone(t, 0.07, 1560, 0.018, { attack: 0.001, decay: 0.018, pan: 0.18 });
  tone(t, 0.05, 2340, 0.009, { attack: 0.001, decay: 0.012, pan: -0.1 });
}
for (const t of [6.15, 11.1, 16.45, 21.4, 26.3]) {
  tone(t, 0.12, 660, 0.014, { attack: 0.002, decay: 0.05, type: 'tri' });
}

/* ── end chime ─────────────────────────────────────────── */
const bell = [72, 76, 79, 84];
bell.forEach((m, i) => {
  tone(25.25 + i * 0.055, 4.2, hz(m), 0.035, { attack: 0.004, decay: 1.2, pan: (i - 1.5) * 0.16, type: 'bell' });
});
tone(25.25, 3.8, hz(48), 0.045, { attack: 0.05, decay: 1.6 });

/* ── master: soft saturation, fade, normalise ──────────── */
let peak = 0;
for (let i = 0; i < N; i++) {
  let l = Math.tanh(L[i] * 1.15);
  let r = Math.tanh(R[i] * 1.15);
  const fadeIn = Math.min(1, i / (SR * 0.25));
  const fadeOut = Math.min(1, (N - i) / (SR * 1.4));
  l *= fadeIn * fadeOut;
  r *= fadeIn * fadeOut;
  L[i] = l; R[i] = r;
  peak = Math.max(peak, Math.abs(l), Math.abs(r));
}
const gain = 0.89 / (peak || 1);
let rms = 0;
for (let i = 0; i < N; i++) { L[i] *= gain; R[i] *= gain; rms += L[i] * L[i] + R[i] * R[i]; }
rms = Math.sqrt(rms / (N * 2));
console.log('peak', peak.toFixed(3), 'gain', gain.toFixed(2), 'rms', rms.toFixed(3), '≈', (20 * Math.log10(rms)).toFixed(1), 'dBFS');

/* ── write 16-bit PCM WAV ──────────────────────────────── */
const buf = Buffer.alloc(44 + N * 4);
buf.write('RIFF', 0); buf.writeUInt32LE(36 + N * 4, 4); buf.write('WAVE', 8);
buf.write('fmt ', 12); buf.writeUInt32LE(16, 16); buf.writeUInt16LE(1, 20); buf.writeUInt16LE(2, 22);
buf.writeUInt32LE(SR, 24); buf.writeUInt32LE(SR * 4, 28); buf.writeUInt16LE(4, 32); buf.writeUInt16LE(16, 34);
buf.write('data', 36); buf.writeUInt32LE(N * 4, 40);
let o = 44;
for (let i = 0; i < N; i++) {
  buf.writeInt16LE(clamp(Math.round(L[i] * 32767), -32768, 32767), o); o += 2;
  buf.writeInt16LE(clamp(Math.round(R[i] * 32767), -32768, 32767), o); o += 2;
}
const out = path.join(root, 'out');
fs.mkdirSync(out, { recursive: true });
const file = path.join(out, 'builderco-bed.wav');
fs.writeFileSync(file, buf);
console.log('wrote', file, (buf.length / 1e6).toFixed(1) + 'MB');
