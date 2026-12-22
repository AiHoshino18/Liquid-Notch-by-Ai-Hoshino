/* GENERATED from tools/lively.src by tools/lively_gen.py: the same animations as the phone (Lively.java), for previews. */
window.Lively = (function () {
const PI = Math.PI, sin = Math.sin, cos = Math.cos, min = Math.min, max = Math.max, fl = Math.floor;
const abs = Math.abs, ix = Math.floor, frac = v => v - Math.floor(v), clamp = (v, a, b) => Math.max(a, Math.min(b, v));
const hash = n => { const v = Math.fround(Math.sin(n * 12.9898 + 4.1414) * 43758.547); return v - Math.floor(v); };
const rgba = (c, a) => `rgba(${c >> 16 & 255},${c >> 8 & 255},${c & 255},${Math.max(0, Math.min(1, a))})`;
const MIX = {};
function hsv2(h, s, v) { h = ((h % 360) + 360) % 360; const c = v * s, x = c * (1 - Math.abs((h / 60) % 2 - 1)), m = v - c; const [r, g, b] = h < 60 ? [c, x, 0] : h < 120 ? [x, c, 0] : h < 180 ? [0, c, x] : h < 240 ? [0, x, c] : h < 300 ? [x, 0, c] : [c, 0, x]; return (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255); }
function mix(col) {
  if (col in MIX) return MIX[col];
  const r = col >> 16 & 255, g = col >> 8 & 255, b = col & 255, mx = Math.max(r, g, b), mn = Math.min(r, g, b), v = mx / 255, s = mx ? (mx - mn) / mx : 0; let h = 0;
  if (mx !== mn) { const d = mx - mn; h = mx === r ? ((g - b) / d) % 6 : mx === g ? (b - r) / d + 2 : (r - g) / d + 4; h *= 60; if (h < 0) h += 360; }
  return MIX[col] = s < 0.3 || v < 0.25 ? null : [hsv2(h - 14, s * 0.85, Math.min(1, v * 1.12 + 0.1)), col, hsv2(h + 16, Math.min(1, s * 1.15), v * 0.8)];
}
function fillOf(c, col, a, x0, y0, x1, y1) { const m = Math.max(x1 - x0, y1 - y0) >= 9 ? mix(col & 0xFFFFFF) : null; if (!m) return rgba(col, a); const g = c.createLinearGradient(x0, y0, x1, y1); g.addColorStop(0, rgba(m[0], a)); g.addColorStop(0.45, rgba(m[1], a)); g.addColorStop(1, rgba(m[2], a)); return g; }
const PALS = [[0x5E5CE6, 0xBF5AF2], [0x0A84FF, 0x64D2FF], [0xFF375F, 0xFF9F0A], [0x30D158, 0x64D2FF], [0xBF5AF2, 0xFF375F], [0xFF9F0A, 0xFFD60A], [0x5AC8FA, 0x5E5CE6], [0x34C759, 0xFFD60A]];
function palFor(id) {
  if (id < 0 || id === undefined) return null; const n = NAMES_[id] || '';
  if (n === 'incognito_tabs') return null;
  if (n.endsWith('_off') || n === 'app_removed' || n === 'unplug') return [0x5B6B8C, 0x9BB0D6];
  if (id >= 249) return [0x25D366, 0x128C7E]; if (id >= 232) return [0xA033FF, 0x0099FF]; if (id >= 207) return [0x2AABEE, 0x7B61FF]; if (id >= 186) return [0x5865F2, 0xEB459E];
  if (id >= 167) return [0xA05DCD, 0x0EADFF]; if (id >= 145) return [0xD62976, 0xFA7E1E];
  if (id >= 129) return id % 2 == 0 ? PALS[0] : [0xFF453A, 0xFF9F0A]; if (id >= 118) return id % 2 == 0 ? PALS[5] : PALS[4]; if (id >= 98) return id % 2 == 0 ? [0xFF375F, 0xFF6B6B] : PALS[7];
  if (id >= 80) return id % 2 == 0 ? PALS[6] : PALS[1]; if (id >= 60) return id % 2 == 0 ? PALS[2] : PALS[7]; if (id >= 40) return id % 2 == 0 ? PALS[1] : PALS[4];
  return PALS[(id * 3) % PALS.length];
}
function hsvOf(col) { const r = col >> 16 & 255, g = col >> 8 & 255, b = col & 255, mx = Math.max(r, g, b), mn = Math.min(r, g, b); let h = 0; if (mx !== mn) { const d = mx - mn; h = mx === r ? ((g - b) / d) % 6 : mx === g ? (b - r) / d + 2 : (r - g) / d + 4; h *= 60; if (h < 0) h += 360; } return [h, mx ? (mx - mn) / mx : 0, mx / 255]; }
const TC = new Map();
function tcOf(id, pal, col) {
  if (!pal) return col; const rgb = col & 0xFFFFFF, key = id * 16777216 + rgb; if (TC.has(key)) return TC.get(key);
  const q = hsvOf(rgb); let out = rgb;
  if (q[1] < 0.25 && q[2] > 0.08 && q[2] < 0.97) { const qa = hsvOf(pal[0]), qb = hsvOf(pal[1]); out = q[2] < 0.35 ? hsv2(qa[0], 0.72, 0.2 + q[2] * 0.7) : q[2] > 0.75 ? hsv2(qb[0], 0.42, 1) : hsv2(qa[0], 0.78, 0.95); }
  TC.set(key, out); return out;
}
function Pen(ctx) { this.c = ctx; this.prog = -1; }
Pen.prototype = {
  tint(id) { this.tid = id; this.pal = palFor(id); this.wh = false; },
  tintPal(a, b, w) { this.tid = -2 - ((a & 0xFFFF) ^ (b << 4)) - (w ? 1 << 22 : 0); this.pal = [a, b]; this.wh = w; },
  tc(col) { if (this.wh && this.pal) { const q = hsvOf(col & 0xFFFFFF); if (q[1] < 0.25 && q[2] >= 0.9) return hsv2(hsvOf(this.pal[1])[0], 0.34, 1); } return tcOf(this.tid, this.pal, col); },
  tcS(col) { if (this.pal && (col & 0xFFFFFF) === 0xFFFFFF) return hsv2(hsvOf(this.pal[1])[0], 0.3, 1); return this.tc(col); },
  circ(x, y, r, col, a) { col = this.tc(col); if (r <= 0 || a <= 0) return; const c = this.c; c.fillStyle = fillOf(c, col, a, x - r, y - r, x + r, y + r); c.beginPath(); c.arc(x, y, r, 0, 2 * PI); c.fill(); },
  ring(x, y, r, w, col, a) { col = this.tcS(col); if (r <= 0 || a <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = w; c.beginPath(); c.arc(x, y, r, 0, 2 * PI); c.stroke(); },
  line(x1, y1, x2, y2, w, col, a) { col = this.tcS(col); if (a <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = w; c.lineCap = 'round'; c.beginPath(); c.moveTo(x1, y1); c.lineTo(x2, y2); c.stroke(); },
  arc(x, y, r, start, sweep, w, col, a) { col = this.tcS(col); if (a <= 0 || r <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = w; c.lineCap = 'round'; c.beginPath(); const s0 = start * PI / 180, s1 = (start + sweep) * PI / 180; c.arc(x, y, r, s0, s1, sweep < 0); c.stroke(); },
  rrect(x, y, w, h, r, col, a) { col = this.tc(col); if (a <= 0 || w <= 0 || h <= 0) return; const c = this.c; c.fillStyle = fillOf(c, col, a, x, y, x + w, y + h); c.beginPath(); c.roundRect(x, y, w, h, Math.min(r, w / 2, h / 2)); c.fill(); },
  rrectS(x, y, w, h, r, lw, col, a) { col = this.tcS(col); if (a <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = lw; c.beginPath(); c.roundRect(x, y, w, h, r); c.stroke(); },
  poly(p, col, a) { col = this.tc(col); if (a <= 0) return; const c = this.c; let x0 = p[0], x1 = p[0], y0 = p[1], y1 = p[1]; for (let i = 2; i + 1 < p.length; i += 2) { x0 = Math.min(x0, p[i]); x1 = Math.max(x1, p[i]); y0 = Math.min(y0, p[i + 1]); y1 = Math.max(y1, p[i + 1]); } c.fillStyle = fillOf(c, col, a, x0, y0, x1, y1); c.beginPath(); c.moveTo(p[0], p[1]); for (let i = 2; i + 1 < p.length; i += 2) c.lineTo(p[i], p[i + 1]); c.closePath(); c.fill(); },
  polyline(p, w, col, a) { col = this.tcS(col); if (a <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = w; c.lineCap = 'round'; c.lineJoin = 'round'; c.beginPath(); c.moveTo(p[0], p[1]); for (let i = 2; i + 1 < p.length; i += 2) c.lineTo(p[i], p[i + 1]); c.stroke(); },
  glow(x, y, r, col, a) { col = this.tc(col); if (a <= 0 || r <= 0) return; const c = this.c, g = c.createRadialGradient(x, y, 0, x, y, r); g.addColorStop(0, rgba(col, a)); g.addColorStop(1, rgba(col, 0)); c.fillStyle = g; c.beginPath(); c.arc(x, y, r, 0, 2 * PI); c.fill(); },
  vgrad(x, y, w, h, c1, c2, a) { const c = this.c, g = c.createLinearGradient(0, y, 0, y + h); g.addColorStop(0, rgba(c1, a)); g.addColorStop(1, rgba(c2, a)); c.fillStyle = g; c.fillRect(x, y, w, h); },
  crescent(x, y, r, ox, oy, orr, col, a) { const c = this.c; c.save(); c.beginPath(); c.rect(x - r * 3, y - r * 3, r * 6, r * 6); c.arc(ox, oy, orr, 0, 2 * PI, true); c.clip('evenodd'); this.circ(x, y, r, col, a); c.restore(); },
  clipC(x, y, r) { const c = this.c; c.save(); c.beginPath(); c.arc(x, y, r, 0, 2 * PI); c.clip(); },
  rot(x, y, deg) { const c = this.c; c.save(); c.translate(x, y); c.rotate(deg * PI / 180); c.translate(-x, -y); },
  arcG(x, y, r, start, sweep, w, cols, rot, a) { if (a <= 0 || r <= 0) return; const c = this.c, g = c.createConicGradient(rot * PI / 180, x, y); cols.forEach((k, i) => g.addColorStop(i / cols.length, rgba(k, 1))); g.addColorStop(1, rgba(cols[0], 1)); c.save(); c.globalAlpha *= Math.max(0, Math.min(1, a)); c.strokeStyle = g; c.lineWidth = w; c.lineCap = 'round'; c.beginPath(); c.arc(x, y, r, start * PI / 180, (start + sweep) * PI / 180); c.stroke(); c.restore(); },
  zoom(x, y, k) { const c = this.c; c.save(); c.translate(x, y); c.scale(k, k); c.translate(-x, -y); },
  back() { this.c.restore(); },
};
// Liquid Notch animated drawings: written once, turned into Lively.java (phone) and lively.js (previews) by tools/lively_gen.py.
// Everything is drawn from the time t (seconds), so it runs at whatever the screen does: 60, 90 or 120 frames a second.

// ---------- weather kinds ----------
function kindOf(code, wind) {
    if (code >= 95) return 9;
    if (code >= 71 && code <= 77 || code == 85 || code == 86) return 8;
    if (code == 66 || code == 67) return 7;
    if (code == 65 || code == 81 || code == 82) return 6;
    if (code >= 51 && code <= 64 || code == 80) return 5;
    if (code == 45 || code == 48) return 4;
    if (wind >= 32) return 10;
    if (code == 3) return 3;
    if (code == 2) return 2;
    if (code == 1) return 1;
    return 0;
}

// ---------- pieces ----------
function sun(p, x, y, r, t) {
    p.glow(x, y, r * 2.3, 0xFFB340, 0.38 + 0.12 * sin(t * 2.1));
    let rot = t * 0.55;
    for (let i = 0; i < 8; i++) {
        let a = rot + i * PI / 4, l1 = r * 1.32, l2 = r * (1.62 + 0.1 * sin(t * 3.2 + i));
        p.line(x + cos(a) * l1, y + sin(a) * l1, x + cos(a) * l2, y + sin(a) * l2, r * 0.17, 0xFFD60A, 0.95);
    }
    p.circ(x, y, r, 0xFFC21A, 1);
    p.circ(x - r * 0.28, y - r * 0.28, r * 0.42, 0xFFE9A6, 0.55);
}
function star4(p, x, y, r, col, a) {
    p.poly([x, y - r, x + r * 0.28, y - r * 0.28, x + r, y, x + r * 0.28, y + r * 0.28, x, y + r, x - r * 0.28, y + r * 0.28, x - r, y, x - r * 0.28, y - r * 0.28], col, a);
}
function moon(p, x, y, r, t) {
    p.glow(x, y, r * 2.1, 0xBFD4FF, 0.2 + 0.06 * sin(t * 1.3));
    p.crescent(x, y, r, x + r * 0.52, y - r * 0.34, r * 0.84, 0xF5F3E7, 1);
    for (let i = 0; i < 3; i++) {
        let tw = 0.5 + 0.5 * sin(t * (2.2 + i * 0.7) + i * 2);
        star4(p, x + r * (1.05 + i * 0.32), y - r * (0.95 - i * 0.75), r * (0.2 - i * 0.04) * (0.6 + 0.4 * tw), 0xFFFFFF, 0.35 + 0.65 * tw);
    }
}
function cloud(p, x, y, w, col, a) {
    let h = w * 0.36;
    p.rrect(x - w * 0.46, y - h * 0.1, w * 0.92, h * 0.62, h * 0.31, col, a);
    p.circ(x - w * 0.22, y - h * 0.05, w * 0.2, col, a);
    p.circ(x + w * 0.06, y - h * 0.32, w * 0.27, col, a);
    p.circ(x + w * 0.3, y + h * 0.02, w * 0.17, col, a);
}
function drops(p, x0, y0, w, h, n, speed, len, slant, lw, col, a, t, seed) {
    for (let i = 0; i < n; i++) {
        let px = x0 + (i + 0.5) / n * w + (hash(i + seed) - 0.5) * w / n * 0.8, pr = frac(t * speed * (0.85 + 0.3 * hash(i * 3 + seed)) + hash(i * 7 + seed));
        let yy = y0 + pr * h, fa = sin(pr * PI);
        p.line(px + slant * len * pr, yy, px + slant * len * pr - slant * len, yy - len, lw, col, a * fa);
    }
}
function flakes(p, x0, y0, w, h, n, speed, r, col, a, t, seed) {
    for (let i = 0; i < n; i++) {
        let pr = frac(t * speed * (0.7 + 0.5 * hash(i * 5 + seed)) + hash(i * 11 + seed)), px = x0 + (i + 0.5) / n * w + sin(t * 1.6 + i * 2.1) * w * 0.06;
        let rr = r * (0.7 + 0.5 * hash(i * 13 + seed));
        star4(p, px, y0 + pr * h, rr, col, a * sin(pr * PI));
        p.circ(px, y0 + pr * h, rr * 0.45, col, a * sin(pr * PI));
    }
}
function bolt(p, x, y, h, col, a) {
    p.poly([x + h * 0.12, y - h * 0.5, x - h * 0.24, y + h * 0.06, x - h * 0.01, y + h * 0.06, x - h * 0.14, y + h * 0.5, x + h * 0.26, y - h * 0.08, x + h * 0.02, y - h * 0.08, x + h * 0.18, y - h * 0.5], col, a);
}
function flash(t) { let f = frac(t / 2.7); return f < 0.05 ? 1 : f < 0.09 ? 0.15 : f < 0.13 ? 0.85 : 0; }
function wind(p, x, y, s, t, col, a) {
    for (let i = 0; i < 3; i++) {
        let pr = frac(t * 0.55 + i * 0.33), yy = y + (i - 1) * s * 0.22, xs = x - s * 0.55 + pr * s * 0.5, len = s * (0.42 + 0.12 * i), fa = sin(pr * PI);
        p.line(xs, yy, xs + len, yy, s * 0.07, col, a * fa);
        p.arc(xs + len, yy - s * 0.08, s * 0.08, 90, -250, s * 0.07, col, a * fa);
    }
}

// ---------- a small weather icon in a box of size s ----------
function weather(p, kind, night, x, y, s, t) {
    p.tintPal(0x64D2FF, 0xA28BFF, true);
    let drift = sin(t * 0.8) * s * 0.045;
    if (kind == 0) { if (night) moon(p, x, y, s * 0.3, t); else sun(p, x, y, s * 0.24, t); return; }
    if (kind == 1 || kind == 2) {
        if (night) moon(p, x - s * 0.12, y - s * 0.1, s * (kind == 1 ? 0.24 : 0.2), t); else sun(p, x - s * 0.12, y - s * 0.12, s * (kind == 1 ? 0.19 : 0.16), t);
        cloud(p, x + s * 0.12 + drift, y + s * 0.16, s * (kind == 1 ? 0.52 : 0.74), 0xF2F2F7, 1); return;
    }
    if (kind == 3) { cloud(p, x + s * 0.14 - drift, y - s * 0.12, s * 0.56, 0xAEB4BF, 1); cloud(p, x - s * 0.04 + drift, y + s * 0.08, s * 0.8, 0xF2F2F7, 1); return; }
    if (kind == 4) {
        cloud(p, x + drift, y - s * 0.16, s * 0.66, 0xD8DCE3, 1);
        for (let i = 0; i < 3; i++) { let off = sin(t * 1.1 + i * 1.9) * s * 0.1, yy = y + s * (0.12 + i * 0.14); p.line(x - s * 0.36 + off, yy, x + s * 0.3 + off * 0.4, yy, s * 0.07, 0xD1D5DB, 0.9 - i * 0.2); }
        return;
    }
    if (kind == 10) { wind(p, x, y, s, t, 0xE5F1FF, 1); return; }
    let dark = kind == 6 || kind == 9;
    let cy = y - s * 0.14;
    if (kind == 9) { let fz = flash(t); p.glow(x, cy, s * 0.7, 0xFFF6C2, fz * 0.55); }
    if (kind == 5 || kind == 6 || kind == 7 || kind == 9) drops(p, x - s * 0.3, cy + s * 0.12, s * 0.6, s * 0.44, kind == 6 ? 5 : 3, kind == 6 ? 1.8 : 1.1, s * 0.14, 0.35, s * 0.055, 0x64D2FF, 1, t, kind);
    if (kind == 7 || kind == 8) flakes(p, x - s * 0.32, cy + s * 0.12, s * 0.64, s * 0.46, kind == 8 ? 4 : 2, 0.55, s * 0.07, 0xFFFFFF, 1, t, kind + 3);
    cloud(p, x + drift, cy, s * 0.82, dark ? 0x8E95A3 : 0xF2F2F7, 1);
    if (kind == 9) { let fz = flash(t); bolt(p, x + s * 0.02, y + s * 0.2, s * 0.42, 0xFFD60A, 0.55 + 0.45 * fz); }
}

// ---------- a big sky behind the open weather card ----------
function scene(p, kind, night, w, h, t) {
    p.tint(-1);
    let top = night ? 0x0B1636 : kind == 0 || kind == 1 ? 0x2F8BFF : kind == 9 ? 0x2B1F4A : kind == 6 ? 0x2C3E55 : kind == 8 || kind == 7 ? 0x7FA6C9 : kind == 4 ? 0x7D8794 : 0x4F6E9A;
    let bot = night ? 0x24346B : kind == 0 || kind == 1 ? 0x8CC8FF : kind == 9 ? 0x473A66 : kind == 6 ? 0x5A6F8A : kind == 8 || kind == 7 ? 0xC7D9EA : kind == 4 ? 0xB5BDC7 : 0x8FAAC7;
    p.vgrad(0, 0, w, h, top, bot, 1);
    if (night) for (let i = 0; i < 22; i++) { let tw = 0.5 + 0.5 * sin(t * (1.2 + hash(i) * 2) + i); p.circ(hash(i * 3) * w, hash(i * 5 + 1) * h * 0.7, 0.6 + hash(i * 7) * 1.4, 0xFFFFFF, 0.25 + 0.6 * tw); }
    if (kind <= 2) { if (night) moon(p, w * 0.83, h * 0.24, h * 0.13, t); else sun(p, w * 0.83, h * 0.22, h * 0.12, t); }
    let nc = kind == 0 ? 0 : kind == 1 ? 2 : kind == 2 ? 3 : 5;
    for (let i = 0; i < nc; i++) {
        let cw = h * (0.5 + hash(i * 9) * 0.5), sp = 0.012 + hash(i * 4) * 0.02, cx = frac(t * sp + hash(i * 6)) * (w + cw * 2) - cw, cy = h * (0.1 + hash(i * 8) * 0.45);
        cloud(p, cx, cy, cw, kind == 9 || kind == 6 ? 0x3A3F52 : 0xFFFFFF, kind == 9 || kind == 6 ? 0.55 : 0.32);
    }
    if (kind == 4) for (let i = 0; i < 4; i++) { let off = sin(t * 0.35 + i * 1.7) * w * 0.12; p.rrect(-w * 0.2 + off, h * (0.25 + i * 0.18), w * 1.4, h * 0.1, h * 0.05, 0xFFFFFF, 0.13); }
    if (kind == 5 || kind == 6 || kind == 7 || kind == 9) drops(p, -w * 0.1, -h * 0.1, w * 1.2, h * 1.2, kind == 6 || kind == 9 ? 46 : 22, kind == 6 ? 1.6 : 1.1, h * 0.12, 0.3, 1.6, 0xCFE8FF, 0.55, t, 2);
    if (kind == 7 || kind == 8) flakes(p, 0, -h * 0.1, w, h * 1.15, kind == 8 ? 30 : 14, 0.22, h * 0.022, 0xFFFFFF, 0.9, t, 4);
    if (kind == 10) for (let i = 0; i < 6; i++) { let pr = frac(t * 0.4 + hash(i * 3)), yy = h * (0.15 + hash(i * 7) * 0.7), xs = -w * 0.3 + pr * w * 1.4; p.line(xs, yy, xs + w * 0.25, yy, 1.6, 0xFFFFFF, 0.4 * sin(pr * PI)); }
    if (kind == 9) { let fz = flash(t); p.rrect(0, 0, w, h, 0, 0xFFFFFF, fz * 0.28); if (fz > 0.5) bolt(p, w * (0.25 + hash(fl(t / 2.7)) * 0.5), h * 0.4, h * 0.55, 0xFFF3B0, fz); }
}

// ---------- ring / vibrate / silent ----------
function bell(p, x, y, s, col, a) {
    p.circ(x, y - s * 0.32, s * 0.05, col, a);
    p.circ(x, y - s * 0.04, s * 0.24, col, a);
    p.rrect(x - s * 0.24, y - s * 0.04, s * 0.48, s * 0.24, s * 0.02, col, a);
    p.rrect(x - s * 0.32, y + s * 0.16, s * 0.64, s * 0.07, s * 0.035, col, a);
    p.circ(x, y + s * 0.28, s * 0.07, col, a);
}
function ringer(p, mode, x, y, s, t) {
    p.tintPal(0xFF9F0A, 0xFF375F, true);
    let env = clamp(1 - frac(t / 1.5) * 2.3, 0, 1);
    if (mode == 0) {
        p.rot(x, y - s * 0.32, 22 * sin(t * 15) * env + 4 * sin(t * 2.4)); bell(p, x, y, s, 0xFFFFFF, 1); p.back();
        for (let i = 0; i < 2; i++) { let a = env * (0.9 - i * 0.35); p.arc(x, y, s * (0.4 + i * 0.13), -40, 80, s * 0.05, 0x30D158, a); p.arc(x, y, s * (0.4 + i * 0.13), 140, 80, s * 0.05, 0x30D158, a); }
    } else if (mode == 1) {
        let dx = sin(t * 48) * s * 0.035 * env + sin(t * 2.4) * s * 0.012;
        p.rrectS(x - s * 0.15 + dx, y - s * 0.3, s * 0.3, s * 0.6, s * 0.07, s * 0.06, 0xFFFFFF, 1);
        for (let k = -1; k <= 1; k += 2) {
            let bx = x + k * s * 0.32;
            p.polyline([bx, y - s * 0.2, bx + k * s * 0.07, y - s * 0.1, bx, y, bx + k * s * 0.07, y + s * 0.1, bx, y + s * 0.2], s * 0.05, 0xFF9F0A, 0.3 + 0.7 * env);
        }
    } else {
        let lt = frac(t / 2.6) * 2.6, q = clamp(lt * 2.6, 0, 1), sh = sin(lt * 40) * s * 0.03 * clamp(1 - lt * 1.5, 0, 1);
        bell(p, x + sh, y + sin(t * 2.2) * s * 0.015, s, 0xFFFFFF, 0.85);
        p.line(x - s * 0.34, y - s * 0.34, x - s * 0.34 + s * 0.68 * q, y - s * 0.34 + s * 0.68 * q, s * 0.12, 0x000000, 0.9);
        p.line(x - s * 0.34, y - s * 0.34, x - s * 0.34 + s * 0.68 * q, y - s * 0.34 + s * 0.68 * q, s * 0.065, 0xFF453A, 1);
    }
}

// ---------- Wi-Fi lost / back ----------
function wifi(p, state, x, y, s, t) {
    p.tintPal(0x0A84FF, 0x64D2FF, true);
    let by = y + s * 0.26;
    for (let i = 0; i < 3; i++) {
        let a = state == 1 ? 0.25 + 0.75 * clamp(frac(t * 0.8) * 4 - i, 0, 1) : 0.3;
        p.arc(x, by, s * (0.18 + i * 0.15), 225, 90, s * 0.075, state == 1 ? 0x64D2FF : 0xFFFFFF, a);
    }
    p.circ(x, by, s * 0.06, state == 1 ? 0x64D2FF : 0xFFFFFF, state == 1 ? 1 : 0.4);
    if (state == 0) {
        let lt = frac(t / 2.4) * 2.4, q = clamp(lt * 3, 0, 1) * (1 + 0.08 * sin(t * 5)), r = s * 0.14 * q, cx = x + s * 0.27, cy = y - s * 0.18;
        for (let i = 0; i < 3; i++) { let sc = frac(t * 0.6 - i * 0.33); p.arc(x, by, s * (0.18 + i * 0.15), 225, 90, s * 0.075, 0xFF453A, 0.25 * (1 - abs(sc - 0.5) * 2)); }   // the bars look for a signal
        p.circ(cx, cy, s * 0.17 * q, 0xFF453A, 1);
        p.line(cx - r * 0.55, cy - r * 0.55, cx + r * 0.55, cy + r * 0.55, s * 0.05, 0xFFFFFF, 1);
        p.line(cx + r * 0.55, cy - r * 0.55, cx - r * 0.55, cy + r * 0.55, s * 0.05, 0xFFFFFF, 1);
    }
}

// ---------- earbuds, recording, location, done, call, low battery ----------
function buds(p, x, y, s, t) {
    p.tintPal(0x5E5CE6, 0x64D2FF, true);
    for (let k = -1; k <= 1; k += 2) {
        let fy = sin(t * 2.4 + k) * s * 0.035, pop = clamp(t * 3 - (k + 1) * 0.3, 0, 1), bx = x + k * s * 0.17, by = y - s * 0.12 + fy;
        p.rrect(bx - s * 0.045 + k * s * 0.03, by, s * 0.09, s * 0.36 * pop, s * 0.045, 0xE5E5EA, 1);
        p.circ(bx, by, s * 0.13 * pop, 0xFFFFFF, 1);
        p.circ(bx - k * s * 0.05, by + s * 0.01, s * 0.04 * pop, 0x8E8E93, 1);
    }
}
function rec(p, x, y, s, t) {
    p.tint(-1);
    let pr = frac(t * 0.9);
    p.ring(x, y, s * (0.18 + pr * 0.24), s * 0.05, 0xFF453A, (1 - pr) * 0.8);
    p.circ(x, y, s * (0.17 + 0.02 * sin(t * 6)), 0xFF453A, 1);
}
function pin(p, x, y, s, t) {
    let u = frac(t / 2.4), dy = u < 0.3 ? -(1 - u / 0.3) * (1 - u / 0.3) * s * 0.42 : u < 0.42 ? -sin((u - 0.3) / 0.12 * PI) * s * 0.06 : 0;
    if (u > 0.3) { let rp = clamp((u - 0.3) / 0.5, 0, 1); p.ring(x, y + s * 0.34, s * (0.08 + rp * 0.3), s * 0.04, 0x30D158, (1 - rp) * 0.8); }
    let py = y - s * 0.08 + dy;
    p.poly([x - s * 0.17, py + s * 0.05, x, py + s * 0.4, x + s * 0.17, py + s * 0.05], 0xFF453A, 1);
    p.circ(x, py, s * 0.21, 0xFF453A, 1);
    p.circ(x, py, s * 0.08, 0xFFFFFF, 1);
}
function tick(p, x, y, s, t, col) {
    let t0 = t; t = frac(t / 3) * 3;
    p.ring(x, y, s * (0.4 + frac(t0 * 0.5) * 0.12), s * 0.03, col, 0.35 * (1 - frac(t0 * 0.5)));
    let q = clamp(t * 2.4, 0, 1), c1 = clamp((t - 0.25) * 5, 0, 1), c2 = clamp((t - 0.45) * 4, 0, 1);
    p.arc(x, y, s * 0.4, -90, 360 * q, s * 0.08, col, 1);
    let ax = x - s * 0.18, ay = y + s * 0.01, bx = x - s * 0.05, by = y + s * 0.14, cx = x + s * 0.2, cy = y - s * 0.13;
    if (c1 > 0) p.line(ax, ay, ax + (bx - ax) * c1, ay + (by - ay) * c1, s * 0.09, col, 1);
    if (c2 > 0) p.line(bx, by, bx + (cx - bx) * c2, by + (cy - by) * c2, s * 0.09, col, 1);
}
function callWaves(p, x, y, s, t, col) {
    p.tint(-1);
    for (let i = 0; i < 3; i++) { let pr = frac(t * 0.75 + i / 3); p.ring(x, y, s * (0.2 + pr * 0.3), s * 0.04, col, (1 - pr) * 0.7); }
}
function lowBattery(p, x, y, s, t) {
    p.tintPal(0xFF453A, 0xFF9F0A, true);
    p.rrectS(x - s * 0.34, y - s * 0.17, s * 0.62, s * 0.34, s * 0.08, s * 0.05, 0xFFFFFF, 0.9);
    p.rrect(x + s * 0.3, y - s * 0.07, s * 0.06, s * 0.14, s * 0.03, 0xFFFFFF, 0.9);
    p.rrect(x - s * 0.28, y - s * 0.11, s * 0.12, s * 0.22, s * 0.04, 0xFF453A, 0.35 + 0.65 * (0.5 + 0.5 * sin(t * 7)));
}

// ---------- charging styles 4..10 (style, level 0..1) ----------
function charge(p, style, level, col, w, h, t) {
    p.tint(-1);
    let x = w / 2, y = h / 2, s = min(w, h), r = s * 0.42, lw = s * 0.07;
    if (style == 4) {   // liquid: a glass filling up with a moving wave
        p.ring(x, y, r, lw * 0.6, 0xFFFFFF, 0.3);
        p.clipC(x, y, r - lw * 0.5);
        let lvl = y + r - 2 * r * level;
        let pts = new Array(52).fill(0);
        for (let i = 0; i < 24; i++) { let px = x - r + 2 * r * i / 23; pts[i * 2] = px; pts[i * 2 + 1] = lvl + sin(px / r * 3.2 + t * 3.4) * r * 0.08; }
        pts[48] = x + r; pts[49] = y + r + 2; pts[50] = x - r; pts[51] = y + r + 2;
        p.poly(pts, col, 0.9);
        for (let i = 0; i < 4; i++) { let pr = frac(t * 0.5 + hash(i * 3)); p.circ(x - r * 0.5 + hash(i * 5) * r, y + r - pr * (y + r - lvl), s * 0.025, 0xFFFFFF, 0.6 * (1 - pr)); }
        p.back(); return;
    }
    p.ring(x, y, r, lw, 0xFFFFFF, 0.16);
    p.arc(x, y, r, -90, 360 * level, lw, col, 1);
    if (style == 5) { p.clipC(x, y, r - lw); for (let i = 0; i < 7; i++) { let pr = frac(t * (0.35 + hash(i) * 0.3) + hash(i * 7)); p.ring(x - r * 0.6 + hash(i * 3) * r * 1.2 + sin(t * 2 + i) * s * 0.03, y + r - pr * r * 2, s * (0.03 + hash(i * 9) * 0.035), s * 0.015, col, 0.9 * sin(pr * PI)); } p.back(); }
    if (style == 6) for (let i = 0; i < 3; i++) { let a = t * (1.6 + i * 0.7) + i * 2.1; for (let k = 0; k < 6; k++) { let aa = a - k * 0.12; p.circ(x + cos(aa) * r, y + sin(aa) * r, s * (0.045 - k * 0.006), i == 1 ? 0xFFFFFF : col, 1 - k * 0.16); } }
    if (style == 7) for (let i = 0; i < 10; i++) { let pr = frac(t * 0.5 + hash(i * 3)), px = x - r + hash(i * 5) * 2 * r; star4(p, px, y - r + pr * 2 * r, s * 0.04 * sin(pr * PI), i % 2 == 0 ? 0xFFFFFF : col, sin(pr * PI)); }
    if (style == 8) for (let i = 0; i < 6; i++) { let pr = frac(t * 0.3 + hash(i * 4)), px = x - r + hash(i * 6) * 2 * r + sin(t * 1.3 + i) * s * 0.08, py = y - r * 1.1 + pr * r * 2.2; p.rot(px, py, t * 90 + i * 60); p.poly([px, py - s * 0.05, px + s * 0.03, py, px, py + s * 0.05, px - s * 0.03, py], i % 2 == 0 ? 0xFF9EC7 : 0xFFD6E5, 0.9 * sin(pr * PI)); p.back(); }
    if (style == 9) { let pts = new Array(48).fill(0); for (let i = 0; i < 24; i++) { let u = i / 23, ph = frac(u - t * 0.6), v = ph < 0.08 ? sin(ph / 0.08 * PI) * -0.9 : ph < 0.12 ? sin((ph - 0.08) / 0.04 * PI) * 0.4 : 0; pts[i * 2] = x - r * 0.75 + u * r * 1.5; pts[i * 2 + 1] = y + v * r * 0.55; } p.polyline(pts, s * 0.045, col, 1); }
    if (style == 10) { let pu = 0.75 + 0.25 * sin(t * 5); p.glow(x, y, r * 0.9, 0x64D2FF, 0.35 * pu); bolt(p, x, y, r * 1.1, 0x9BE7FF, pu); for (let i = 0; i < 5; i++) { let a = t * 0.8 + i * PI * 0.4; star4(p, x + cos(a) * r * 0.7, y + sin(a) * r * 0.7, s * 0.035 * (0.5 + 0.5 * sin(t * 4 + i)), 0xFFFFFF, 0.9); } }
    if (style != 10) bolt(p, x, y, r * 0.75, 0xFFFFFF, 0.95);
}

// ======================= LIVE ACTIVITY ICONS =======================
// ICONS: airplane_on airplane_off dnd_on dnd_off torch_on torch_off hotspot bt_on bt_off location_on location_off nfc saver dark_mode light_mode rotation usb headset mic_on cam_on screenshot storage_full hot cool full_charge wireless fast_charge unplug critical_bat vpn wifi_connect mobile_data cast timezone time_changed app_installed app_updated app_removed system_update sync message email missed_call voicemail video_call group_call meeting like follow comment mention live story share reaction typing sms bell_badge contact dating delivery_food ride package out_for_delivery delivered order_placed shopping_bag coupon sale coin_in coin_out bank card_payment stocks_up stocks_down crypto bill_due refund wallet gift flight boarding train bus bike walking running turn_left turn_right straight u_turn roundabout parking fuel ev_station hotel compass map heart_rate workout steps sleep meditation water medicine food coffee calories birthday party fireworks music_note podcast audiobook news game trophy school alarm_clock stopwatch hourglass calendar reminder todo file photo video film tv smart_home doorbell security warning key lock emergency umbrella rocket globe ai translate printer nearby_share qr watch
function heart(p, x, y, s, col, a) {
    p.circ(x - s * 0.24, y - s * 0.1, s * 0.26, col, a); p.circ(x + s * 0.24, y - s * 0.1, s * 0.26, col, a);
    p.poly([x - s * 0.49, y - s * 0.02, x, y + s * 0.48, x + s * 0.49, y - s * 0.02], col, a);
}
function map4(p, x, y, s, col) { p.rrect(x - s * 0.38, y - s * 0.32, s * 0.76, s * 0.64, s * 0.08, col, 1); p.line(x - s * 0.38, y + s * 0.06, x + s * 0.38, y - s * 0.12, s * 0.05, 0xFBBC04, 0.9); p.line(x - s * 0.06, y - s * 0.32, x + s * 0.1, y + s * 0.32, s * 0.04, 0x8E8E93, 0.8); }
function bubble(p, x, y, w, h, col, a) {
    p.rrect(x - w / 2, y - h / 2, w, h, h * 0.45, col, a);
    p.poly([x - w * 0.28, y + h * 0.3, x - w * 0.4, y + h * 0.75, x - w * 0.06, y + h * 0.38], col, a);
}
function person(p, x, y, s, col, a) { p.circ(x, y - s * 0.18, s * 0.17, col, a); p.rrect(x - s * 0.3, y + s * 0.04, s * 0.6, s * 0.34, s * 0.17, col, a); }
function wheel(p, x, y, r, t, col) {
    p.ring(x, y, r * 0.8, r * 0.38, col, 1);
    for (let i = 0; i < 3; i++) { let an = t * 9 + i * 2.094; p.line(x, y, x + cos(an) * r * 0.62, y + sin(an) * r * 0.62, r * 0.16, 0x8E8E93, 1); }
}
function gear(p, x, y, r, rot, col, a) {
    for (let i = 0; i < 8; i++) { let an = rot + i * PI / 4; p.line(x + cos(an) * r * 0.7, y + sin(an) * r * 0.7, x + cos(an) * r * 1.1, y + sin(an) * r * 1.1, r * 0.34, col, a); }
    p.circ(x, y, r * 0.8, col, a); p.circ(x, y, r * 0.32, 0x1C1C1E, a);
}
function arrowHead(p, x, y, ang, s, col, a) {
    p.poly([x + cos(ang) * s, y + sin(ang) * s, x + cos(ang + 2.4) * s, y + sin(ang + 2.4) * s, x + cos(ang - 2.4) * s, y + sin(ang - 2.4) * s], col, a);
}
function coin(p, x, y, r, flip, col, a) {
    let k = max(0.14, abs(cos(flip)));
    p.rrect(x - r * k, y - r, 2 * r * k, 2 * r, r * k, col, a); p.rrect(x - r * k * 0.55, y - r * 0.55, 1.1 * r * k, 1.1 * r, r * k * 0.55, 0xFFFFFF, a * 0.3);
}
function clockF(p, x, y, r, h, m, col) {
    p.ring(x, y, r, r * 0.16, col, 1);
    p.line(x, y, x + cos(h) * r * 0.48, y + sin(h) * r * 0.48, r * 0.17, col, 1); p.line(x, y, x + cos(m) * r * 0.76, y + sin(m) * r * 0.76, r * 0.12, col, 1);
}
function zz(p, x, y, s, col, a) { p.polyline([x - s, y - s, x + s, y - s, x - s, y + s, x + s, y + s], s * 0.4, col, a); }
function box(p, x, y, s, col, a) {
    p.rrect(x - s * 0.32, y - s * 0.24, s * 0.64, s * 0.5, s * 0.06, col, a);
    p.line(x - s * 0.32, y - s * 0.07, x + s * 0.32, y - s * 0.07, s * 0.035, 0x000000, a * 0.3);
    p.rrect(x - s * 0.05, y - s * 0.24, s * 0.1, s * 0.2, s * 0.01, 0xFFFFFF, a * 0.55);
}
function phoneR(p, x, y, s, col, a) { p.rrectS(x - s * 0.15, y - s * 0.28, s * 0.3, s * 0.56, s * 0.07, s * 0.05, col, a); }
function house(p, x, y, s, col, a) {
    p.poly([x - s * 0.38, y - s * 0.02, x, y - s * 0.36, x + s * 0.38, y - s * 0.02], col, a);
    p.rrect(x - s * 0.28, y - s * 0.05, s * 0.56, s * 0.38, s * 0.04, col, a);
}
function plane(p, x, y, s, ang, col, a) {
    p.rot(x, y, ang);
    p.rrect(x - s * 0.42, y - s * 0.06, s * 0.84, s * 0.12, s * 0.06, col, a);
    p.poly([x - s * 0.04, y, x - s * 0.2, y - s * 0.4, x + s * 0.04, y - s * 0.4, x + s * 0.16, y], col, a);
    p.poly([x - s * 0.04, y, x - s * 0.2, y + s * 0.4, x + s * 0.04, y + s * 0.4, x + s * 0.16, y], col, a);
    p.poly([x - s * 0.42, y, x - s * 0.48, y - s * 0.18, x - s * 0.36, y - s * 0.18, x - s * 0.3, y], col, a);
    p.back();
}
function road(p, x, y, s, t, speed) {
    for (let i = 0; i < 3; i++) { let u = frac(t * speed + i / 3), xx = x + s * 0.5 - u * s * 1.1; p.line(xx, y + s * 0.38, xx + s * 0.16, y + s * 0.38, s * 0.045, 0xFFFFFF, 0.5 * sin(u * PI)); }
}
function mini(p, x, y, s, t, col, body) {   // a vehicle seen from the side: 0 car, 1 bus, 2 truck, 3 train, 4 scooter
    let b = sin(t * 18) * s * 0.012;
    if (body == 0) { p.rrect(x - s * 0.38, y - s * 0.02 + b, s * 0.76, s * 0.2, s * 0.08, col, 1); p.rrect(x - s * 0.22, y - s * 0.16 + b, s * 0.42, s * 0.2, s * 0.08, col, 1); p.rrect(x - s * 0.16, y - s * 0.12 + b, s * 0.13, s * 0.1, s * 0.03, 0xBFE6FF, 0.9); p.rrect(x + s * 0.01, y - s * 0.12 + b, s * 0.13, s * 0.1, s * 0.03, 0xBFE6FF, 0.9); }
    if (body == 1 || body == 3) { p.rrect(x - s * 0.42, y - s * 0.2 + b, s * 0.84, s * 0.36, s * (body == 3 ? 0.14 : 0.06), col, 1); for (let i = 0; i < 4; i++) p.rrect(x - s * 0.34 + i * s * 0.18, y - s * 0.14 + b, s * 0.12, s * 0.11, s * 0.025, 0xBFE6FF, 0.95); }
    if (body == 2) { p.rrect(x - s * 0.42, y - s * 0.24 + b, s * 0.52, s * 0.4, s * 0.04, col, 1); p.rrect(x + s * 0.12, y - s * 0.08 + b, s * 0.28, s * 0.24, s * 0.06, 0xFFFFFF, 1); p.rrect(x + s * 0.2, y - s * 0.04 + b, s * 0.12, s * 0.08, s * 0.02, 0xBFE6FF, 1); }
    if (body == 4) { p.rrect(x - s * 0.22, y - s * 0.02 + b, s * 0.4, s * 0.14, s * 0.07, col, 1); p.line(x + s * 0.16, y + b, x + s * 0.24, y - s * 0.26 + b, s * 0.06, col, 1); p.rrect(x - s * 0.3, y - s * 0.26 + b, s * 0.24, s * 0.2, s * 0.05, 0xFF9F0A, 1); }
    let wr = s * (body == 4 ? 0.1 : 0.1), wy = y + s * (body == 1 || body == 3 ? 0.18 : 0.2);
    if (body == 3) { wheel(p, x - s * 0.26, wy, wr * 0.8, t, 0x3A3A3C); wheel(p, x + s * 0.26, wy, wr * 0.8, t, 0x3A3A3C); }
    else { wheel(p, x - s * 0.24, wy, wr, t, 0x3A3A3C); wheel(p, x + s * 0.24, wy, wr, t, 0x3A3A3C); }
}
function walker(p, x, y, s, t, speed, col) {
    let ph = t * speed, lg = sin(ph) * 0.5, ar = sin(ph + PI) * 0.6, bob = abs(sin(ph)) * s * 0.03;
    let hx = x, hy = y - s * 0.3 - bob, hip = y + s * 0.06 - bob;
    p.circ(hx + s * 0.03, hy, s * 0.09, col, 1); p.line(hx, hy + s * 0.1, hx, hip, s * 0.08, col, 1);
    p.line(hx, hy + s * 0.16, hx + sin(ar) * s * 0.2, hy + s * 0.16 + cos(ar) * s * 0.18, s * 0.065, col, 1); p.line(hx, hy + s * 0.16, hx - sin(ar) * s * 0.2, hy + s * 0.16 + cos(ar) * s * 0.18, s * 0.065, col, 0.6);
    p.line(hx, hip, hx + sin(lg) * s * 0.26, hip + cos(lg) * s * 0.28, s * 0.075, col, 1); p.line(hx, hip, hx - sin(lg) * s * 0.26, hip + cos(lg) * s * 0.28, s * 0.075, col, 0.6);
}
function turn(p, x, y, s, t, dir) {   // -1 left, 1 right, 0 straight, 2 u-turn
    let u = frac(t * 0.7), k = clamp(u * 1.6, 0, 1), col = 0;
    let c = 0x0A84FF;
    p.rrect(x - s * 0.42, y - s * 0.42, s * 0.84, s * 0.84, s * 0.22, c, 0.25);
    if (dir == 0) { let yy = y + s * 0.3 - k * s * 0.5; p.line(x, y + s * 0.3, x, yy, s * 0.13, 0xFFFFFF, 1); arrowHead(p, x, yy - s * 0.06, -PI / 2, s * 0.17, 0xFFFFFF, 1); return; }
    if (dir == 2) { p.line(x + s * 0.12, y + s * 0.3, x + s * 0.12, y - s * 0.05, s * 0.12, 0xFFFFFF, 1); p.arc(x - s * 0.02, y - s * 0.05, s * 0.14, 0, -180 * k, s * 0.12, 0xFFFFFF, 1); if (k > 0.95) arrowHead(p, x - s * 0.16, y + s * 0.08, PI / 2, s * 0.15, 0xFFFFFF, 1); return; }
    let ex = x + dir * s * 0.3 * k;
    p.line(x, y + s * 0.32, x, y - s * 0.02, s * 0.12, 0xFFFFFF, 1); p.arc(x + dir * s * 0.16, y - s * 0.02, s * 0.16, dir > 0 ? 180 : 0, dir > 0 ? 90 : -90, s * 0.12, 0xFFFFFF, 1);
    p.line(x + dir * s * 0.16, y - s * 0.18, ex + dir * s * 0.02, y - s * 0.18, s * 0.12, 0xFFFFFF, 1); arrowHead(p, ex + dir * s * 0.1, y - s * 0.18, dir > 0 ? 0 : PI, s * 0.16, 0xFFFFFF, 1);
}
function sparkle(p, x, y, s, t, n, col) {
    for (let i = 0; i < n; i++) { let u = frac(t * 0.8 + hash(i * 3)), a = hash(i * 7) * 2 * PI; star4(p, x + cos(a) * s * (0.25 + u * 0.25), y + sin(a) * s * (0.25 + u * 0.25), s * 0.07 * sin(u * PI), col, sin(u * PI)); }
}

/** every animation stays alive: a soft breath all the time, and the ones that play once (switch off, slide in) play again every few seconds */
function icon(p, id, x, y, s, t) {
    let once = id == 3 || id == 5 || id == 8 || id == 10 || id == 13 || id == 27 || id == 30;
    let tt = once ? frac(t / 2.8) * 2.8 : t;
    p.tint(id);   // its own colours for its grey parts
    p.zoom(x, y, 1 + 0.035 * sin(t * 2.6));
    iconBody(p, id, x, y, s, tt);
    p.back();
    p.tint(-1);
}
function iconBody(p, id, x, y, s, t) {
    let u = frac(t), w2 = s * 0.5;
    switch (id) {
        case 0: { let k = frac(t * 0.45); p.line(x - s * 0.5 + k * s * 0.6, y + s * 0.25 - k * s * 0.3, x - s * 0.5, y + s * 0.25, s * 0.04, 0xFFFFFF, 0.35); plane(p, x - s * 0.2 + k * s * 0.55, y + s * 0.18 - k * s * 0.4, s * 0.55, -28, 0xFF9F0A, sin(k * PI) * 1.4); break; }
        case 1: { let k = clamp(frac(t * 0.4) * 1.4, 0, 1); p.line(x - s * 0.45, y + s * 0.34, x + s * 0.45, y + s * 0.34, s * 0.05, 0x8E8E93, 1); plane(p, x - s * 0.3 + k * s * 0.35, y - s * 0.25 + k * s * 0.5, s * 0.55, 18 - k * 18, 0x8E8E93, 1); break; }
        case 2: { p.crescent(x - s * 0.05, y + s * 0.05, s * 0.3, x + s * 0.1, y - s * 0.07, s * 0.26, 0x5E5CE6, 1); for (let i = 0; i < 3; i++) { let k = frac(t * 0.5 + i / 3); zz(p, x + s * 0.18 + k * s * 0.18, y - s * 0.05 - k * s * 0.4, s * (0.04 + i * 0.015), 0xBF5AF2, sin(k * PI)); } break; }
        case 3: { let k = clamp(t * 0.7, 0, 1); p.line(x - s * 0.42, y + s * 0.2, x + s * 0.42, y + s * 0.2, s * 0.05, 0xFFFFFF, 0.6); p.clipC(x, y - s * 0.1, s * 0.42); sun(p, x, y + s * 0.2 - k * s * 0.25, s * 0.18, t); p.back(); break; }
        case 4: { let fl2 = 0.8 + 0.2 * sin(t * 30) * sin(t * 7); p.poly([x + s * 0.02, y - s * 0.06, x + s * 0.5, y - s * 0.32, x + s * 0.5, y + s * 0.32, x + s * 0.02, y + s * 0.06], 0xFFF3B0, 0.45 * fl2); p.rrect(x - s * 0.42, y - s * 0.08, s * 0.36, s * 0.16, s * 0.04, 0xC7C7CC, 1); p.rrect(x - s * 0.08, y - s * 0.12, s * 0.12, s * 0.24, s * 0.04, 0xFFD60A, 1); break; }
        case 5: { let k = clamp(1 - t * 1.2, 0, 1); p.poly([x + s * 0.02, y - s * 0.06, x + s * 0.02 + s * 0.48 * k, y - s * 0.32 * k, x + s * 0.02 + s * 0.48 * k, y + s * 0.32 * k, x + s * 0.02, y + s * 0.06], 0xFFF3B0, 0.4 * k); p.rrect(x - s * 0.42, y - s * 0.08, s * 0.36, s * 0.16, s * 0.04, 0x8E8E93, 1); p.rrect(x - s * 0.08, y - s * 0.12, s * 0.12, s * 0.24, s * 0.04, 0x636366, 1); break; }
        case 6: { p.circ(x, y, s * 0.08, 0x30D158, 1); for (let i = 0; i < 3; i++) { let k = frac(t * 0.8 + i / 3), r = s * (0.12 + k * 0.34); p.arc(x, y, r, -50, 100, s * 0.05, 0x30D158, 1 - k); p.arc(x, y, r, 130, 100, s * 0.05, 0x30D158, 1 - k); } break; }
        case 7: { let k = frac(t * 0.8); p.ring(x, y, s * (0.2 + k * 0.25), s * 0.035, 0x0A84FF, 1 - k); p.polyline([x - s * 0.14, y - s * 0.12, x + s * 0.13, y + s * 0.12, x, y + s * 0.26, x, y - s * 0.26, x + s * 0.13, y - s * 0.12, x - s * 0.14, y + s * 0.12], s * 0.06, 0x0A84FF, 1); break; }
        case 8: { let k = clamp(t * 2.5, 0, 1); p.polyline([x - s * 0.14, y - s * 0.12, x + s * 0.13, y + s * 0.12, x, y + s * 0.26, x, y - s * 0.26, x + s * 0.13, y - s * 0.12, x - s * 0.14, y + s * 0.12], s * 0.06, 0x8E8E93, 1); p.line(x - s * 0.3, y - s * 0.3, x - s * 0.3 + s * 0.6 * k, y - s * 0.3 + s * 0.6 * k, s * 0.06, 0xFF453A, 1); break; }
        case 9: { p.ring(x, y, s * 0.38, s * 0.03, 0x30D158, 0.5); p.ring(x, y, s * 0.22, s * 0.03, 0x30D158, 0.35); let an = t * 3; for (let i = 0; i < 8; i++) p.line(x, y, x + cos(an - i * 0.08) * s * 0.38, y + sin(an - i * 0.08) * s * 0.38, s * 0.05, 0x30D158, 0.8 - i * 0.1); p.circ(x + s * 0.2 * cos(1.3), y - s * 0.12, s * 0.05, 0xFFFFFF, 0.5 + 0.5 * sin(t * 5)); break; }
        case 10: { let k = clamp(t * 1.6 - 0.3, 0, 1); pin(p, x, y, s * 0.9, 0.9 + t * 0.4); p.line(x - s * 0.3, y - s * 0.32, x - s * 0.3 + s * 0.6 * k, y - s * 0.32 + s * 0.64 * k, s * 0.07, 0x8E8E93, 1); break; }
        case 11: { p.rrect(x - s * 0.32, y - s * 0.2, s * 0.36, s * 0.42, s * 0.05, 0x0A84FF, 1); for (let i = 0; i < 3; i++) { let k = frac(t * 1 + i / 3); p.arc(x + s * 0.05, y, s * (0.12 + i * 0.1), -45, 90, s * 0.05, 0x64D2FF, 0.3 + 0.7 * (1 - abs(k - 0.5) * 2)); } break; }
        case 12: { let sw = sin(t * 2.2) * 12; p.rot(x, y + s * 0.3, sw); p.poly([x, y + s * 0.32, x - s * 0.26, y, x - s * 0.1, y - s * 0.3, x + s * 0.14, y - s * 0.32, x + s * 0.22, y - s * 0.02], 0x30D158, 1); p.line(x, y + s * 0.32, x + s * 0.06, y - s * 0.16, s * 0.04, 0x0A6E2F, 1); p.back(); break; }
        case 13: { let k = clamp(t * 0.8, 0, 1); p.circ(x, y, s * 0.28, k < 0.5 ? 0xFFD60A : 0xF5F3E7, 1); p.circ(x + s * 0.5 - k * s * 0.36, y - s * 0.12 * k, s * 0.24, 0x1C1C1E, 1); break; }
        case 14: { let k = clamp(t * 0.8, 0, 1); sun(p, x, y, s * 0.16 + k * s * 0.06, t); p.circ(x + s * 0.14 + k * s * 0.4, y - s * 0.08, s * 0.22 * (1 - k), 0x1C1C1E, 1); break; }
        case 15: { let an = t * 2.5; p.arc(x, y, s * 0.3, an * 57.3, 140, s * 0.07, 0x64D2FF, 1); p.arc(x, y, s * 0.3, an * 57.3 + 180, 140, s * 0.07, 0x64D2FF, 1); arrowHead(p, x + cos(an + 2.44) * s * 0.3, y + sin(an + 2.44) * s * 0.3, an + 2.44 + PI / 2, s * 0.12, 0x64D2FF, 1); arrowHead(p, x + cos(an + 5.58) * s * 0.3, y + sin(an + 5.58) * s * 0.3, an + 5.58 + PI / 2, s * 0.12, 0x64D2FF, 1); break; }
        case 16: { let k = 0.5 + 0.5 * sin(t * 3); p.rrect(x + s * 0.12, y - s * 0.2, s * 0.24, s * 0.4, s * 0.05, 0x8E8E93, 1); let px = x - s * 0.38 + k * s * 0.18; p.rrect(px, y - s * 0.12, s * 0.26, s * 0.24, s * 0.05, 0x64D2FF, 1); p.rrect(px + s * 0.26, y - s * 0.07, s * 0.12, s * 0.14, s * 0.02, 0xC7C7CC, 1); p.line(x - s * 0.5, y, px, y, s * 0.07, 0x64D2FF, 1); break; }
        case 17: { p.arc(x, y + s * 0.04, s * 0.3, 180, 180, s * 0.07, 0xFFFFFF, 1); p.rrect(x - s * 0.38, y, s * 0.14, s * 0.26, s * 0.06, 0xFFFFFF, 1); p.rrect(x + s * 0.24, y, s * 0.14, s * 0.26, s * 0.06, 0xFFFFFF, 1); for (let i = 0; i < 3; i++) { let hh = s * (0.06 + 0.1 * abs(sin(t * 6 + i * 1.3))); p.line(x - s * 0.08 + i * s * 0.08, y + s * 0.14 - hh, x - s * 0.08 + i * s * 0.08, y + s * 0.14 + hh, s * 0.05, 0x64D2FF, 1); } break; }
        case 18: { p.rrect(x - s * 0.09, y - s * 0.32, s * 0.18, s * 0.38, s * 0.09, 0xFF9F0A, 1); p.arc(x, y - s * 0.04, s * 0.17, 0, 180, s * 0.05, 0xFF9F0A, 1); p.line(x, y + s * 0.13, x, y + s * 0.26, s * 0.05, 0xFF9F0A, 1); for (let i = 0; i < 2; i++) { let k = frac(t * 1.2 + i * 0.5); p.arc(x, y - s * 0.12, s * (0.26 + k * 0.16), -40, 80, s * 0.04, 0xFF9F0A, 1 - k); p.arc(x, y - s * 0.12, s * (0.26 + k * 0.16), 140, 80, s * 0.04, 0xFF9F0A, 1 - k); } break; }
        case 19: { p.rrect(x - s * 0.36, y - s * 0.2, s * 0.72, s * 0.46, s * 0.08, 0xC7C7CC, 1); p.rrect(x - s * 0.14, y - s * 0.28, s * 0.28, s * 0.1, s * 0.03, 0xC7C7CC, 1); let ir = s * (0.1 + 0.04 * sin(t * 4)); p.circ(x, y + s * 0.03, s * 0.16, 0x1C1C1E, 1); p.circ(x, y + s * 0.03, ir, 0x0A84FF, 1); p.circ(x + s * 0.26, y - s * 0.12, s * 0.04, 0x30D158, 0.5 + 0.5 * sin(t * 6)); break; }
        case 20: { let k = frac(t * 0.6), fl3 = k < 0.12 ? 1 - k / 0.12 : 0; for (let i = 0; i < 4; i++) { let sx = i % 2 == 0 ? -1 : 1, sy = i < 2 ? -1 : 1, cx = x + sx * s * 0.34, cy = y + sy * s * 0.3; p.line(cx, cy, cx - sx * s * 0.16, cy, s * 0.06, 0xFFFFFF, 1); p.line(cx, cy, cx, cy - sy * s * 0.14, s * 0.06, 0xFFFFFF, 1); } p.rrect(x - s * 0.3, y - s * 0.26, s * 0.6, s * 0.52, s * 0.04, 0xFFFFFF, fl3 * 0.9); break; }
        case 21: { let k = clamp(frac(t * 0.35) * 1.5, 0, 1); p.rrectS(x - s * 0.36, y - s * 0.16, s * 0.72, s * 0.32, s * 0.08, s * 0.05, 0xFFFFFF, 0.8); p.rrect(x - s * 0.31, y - s * 0.11, s * 0.62 * (0.5 + 0.5 * k), s * 0.22, s * 0.05, k > 0.8 ? 0xFF453A : 0xFF9F0A, 1); break; }
        case 22: { let k = 0.55 + 0.35 * sin(t * 2); p.rrect(x - s * 0.07, y - s * 0.36, s * 0.14, s * 0.56, s * 0.07, 0xFFFFFF, 0.9); p.circ(x, y + s * 0.24, s * 0.14, 0xFF453A, 1); p.rrect(x - s * 0.035, y - s * 0.3 + s * 0.5 * (1 - k), s * 0.07, s * 0.5 * k, s * 0.035, 0xFF453A, 1); for (let i = 0; i < 2; i++) { let yy = y - s * 0.1 + sin(t * 4 + i) * s * 0.04; p.arc(x + s * (0.22 + i * 0.08), yy, s * 0.06, 90, 180, s * 0.035, 0xFF9F0A, 0.7); } break; }
        case 23: { p.rrect(x - s * 0.07, y - s * 0.36, s * 0.14, s * 0.56, s * 0.07, 0xFFFFFF, 0.9); p.circ(x, y + s * 0.24, s * 0.14, 0x64D2FF, 1); p.rrect(x - s * 0.035, y + s * 0.05, s * 0.07, s * 0.15, s * 0.035, 0x64D2FF, 1); p.rot(x + s * 0.28, y - s * 0.14, t * 40); star4(p, x + s * 0.28, y - s * 0.14, s * 0.12, 0xBFE6FF, 1); p.back(); break; }
        case 24: { p.rrectS(x - s * 0.36, y - s * 0.18, s * 0.64, s * 0.36, s * 0.09, s * 0.05, 0xFFFFFF, 0.9); p.rrect(x + s * 0.3, y - s * 0.07, s * 0.06, s * 0.14, s * 0.03, 0xFFFFFF, 0.9); p.rrect(x - s * 0.31, y - s * 0.13, s * 0.54, s * 0.26, s * 0.06, 0x30D158, 1); sparkle(p, x, y, s * 1.2, t, 5, 0xFFFFFF); break; }
        case 25: { p.rrect(x - s * 0.36, y + s * 0.2, s * 0.72, s * 0.1, s * 0.05, 0x8E8E93, 1); phoneR(p, x, y - s * 0.12, s * 0.6, 0xFFFFFF, 1); for (let i = 0; i < 3; i++) { let k = frac(t * 1.1 + i / 3); p.arc(x, y + s * 0.2, s * (0.1 + k * 0.3), 200, 140, s * 0.035, 0x30D158, 1 - k); } break; }
        case 26: { let a1 = frac(t * 2) < 0.5 ? 1 : 0.35; bolt(p, x - s * 0.13, y, s * 0.55, 0xFFD60A, a1); bolt(p, x + s * 0.13, y, s * 0.55, 0x30D158, 1.35 - a1); break; }
        case 27: { let k = clamp(t * 1.4, 0, 1), px = x - s * 0.06 - k * s * 0.22; p.rrect(x + s * 0.12, y - s * 0.2, s * 0.24, s * 0.4, s * 0.05, 0x8E8E93, 1); p.rrect(px - s * 0.2, y - s * 0.12, s * 0.26, s * 0.24, s * 0.05, 0xC7C7CC, 1); p.rrect(px + s * 0.06, y - s * 0.07, s * 0.1, s * 0.14, s * 0.02, 0xC7C7CC, 1); if (k > 0.2 && k < 0.7) star4(p, x + s * 0.06, y, s * 0.12, 0xFFD60A, 1); break; }
        case 28: { let dx = sin(t * 40) * s * 0.03; p.rrectS(x - s * 0.36 + dx, y - s * 0.18, s * 0.64, s * 0.36, s * 0.09, s * 0.05, 0xFF453A, 1); p.rrect(x + s * 0.3 + dx, y - s * 0.07, s * 0.06, s * 0.14, s * 0.03, 0xFF453A, 1); p.rrect(x - s * 0.31 + dx, y - s * 0.13, s * 0.08, s * 0.26, s * 0.03, 0xFF453A, 0.4 + 0.6 * abs(sin(t * 6))); break; }
        case 29: { let k = 0.85 + 0.15 * sin(t * 3); p.poly([x, y - s * 0.38 * k, x + s * 0.32 * k, y - s * 0.24 * k, x + s * 0.28 * k, y + s * 0.12 * k, x, y + s * 0.38 * k, x - s * 0.28 * k, y + s * 0.12 * k, x - s * 0.32 * k, y - s * 0.24 * k], 0x30D158, 1); p.rrect(x - s * 0.1, y - s * 0.02, s * 0.2, s * 0.15, s * 0.03, 0xFFFFFF, 1); p.arc(x, y - s * 0.03, s * 0.07, 180, 180, s * 0.04, 0xFFFFFF, 1); break; }
        case 30: { for (let i = 0; i < 3; i++) { let k = clamp(t * 2 - i * 0.35, 0, 1); p.arc(x, y + s * 0.24, s * (0.16 + i * 0.14) * (0.6 + 0.4 * k), 225, 90, s * 0.07, 0x30D158, k); } p.circ(x, y + s * 0.24, s * 0.06, 0x30D158, 1); break; }
        case 31: { for (let i = 0; i < 4; i++) { let k = clamp(frac(t * 0.6) * 5 - i, 0, 1); p.rrect(x - s * 0.3 + i * s * 0.12, y + s * 0.2 - s * (0.1 + i * 0.1), s * 0.08, s * (0.1 + i * 0.1), s * 0.02, 0x30D158, 0.25 + 0.75 * k); } arrowHead(p, x + s * 0.3, y - s * 0.18 + sin(t * 4) * s * 0.03, -PI / 2, s * 0.08, 0x64D2FF, 1); arrowHead(p, x + s * 0.3, y + s * 0.0 - sin(t * 4) * s * 0.03, PI / 2, s * 0.08, 0xFF9F0A, 1); break; }
        case 32: { p.rrectS(x - s * 0.34, y - s * 0.24, s * 0.68, s * 0.42, s * 0.05, s * 0.05, 0xFFFFFF, 0.9); for (let i = 0; i < 3; i++) { let k = clamp(frac(t * 0.8) * 4 - i, 0, 1); p.arc(x - s * 0.34, y + s * 0.3, s * (0.08 + i * 0.08), 270, 90, s * 0.04, 0x64D2FF, 0.3 + 0.7 * k); } break; }
        case 33: { p.circ(x, y, s * 0.34, 0x0A84FF, 1); for (let i = 0; i < 3; i++) { let ph = frac(t * 0.25 + i / 3), k = cos(ph * 2 * PI); p.rrectS(x - s * 0.34 * abs(k), y - s * 0.34, s * 0.68 * abs(k), s * 0.68, s * 0.34 * abs(k), s * 0.03, 0xFFFFFF, 0.5); } p.line(x - s * 0.34, y, x + s * 0.34, y, s * 0.03, 0xFFFFFF, 0.5); break; }
        case 34: { clockF(p, x, y, s * 0.36, t * 2, t * 9, 0xFFFFFF); break; }
        case 35: { let k = frac(t * 0.6), dy = clamp(k * 2, 0, 1); box(p, x, y + s * 0.12, s * 0.8, 0xFF9F0A, 1); arrowHead(p, x, y - s * 0.4 + dy * s * 0.3, PI / 2, s * 0.12, 0x30D158, 1 - clamp((k - 0.5) * 3, 0, 1)); break; }
        case 36: { let an = t * 3; p.arc(x, y, s * 0.3, an * 57.3, 150, s * 0.08, 0x30D158, 1); p.arc(x, y, s * 0.3, an * 57.3 + 180, 150, s * 0.08, 0x30D158, 1); arrowHead(p, x + cos(an + 2.62) * s * 0.3, y + sin(an + 2.62) * s * 0.3, an + 2.62 + PI / 2, s * 0.13, 0x30D158, 1); arrowHead(p, x + cos(an + 5.76) * s * 0.3, y + sin(an + 5.76) * s * 0.3, an + 5.76 + PI / 2, s * 0.13, 0x30D158, 1); break; }
        case 37: { let lid = clamp(sin(t * 3), 0, 1) * -30; p.rrect(x - s * 0.24, y - s * 0.16, s * 0.48, s * 0.48, s * 0.06, 0xFF453A, 1); for (let i = 0; i < 3; i++) p.line(x - s * 0.12 + i * s * 0.12, y - s * 0.06, x - s * 0.12 + i * s * 0.12, y + s * 0.22, s * 0.04, 0xFFFFFF, 0.6); p.rot(x - s * 0.3, y - s * 0.22, lid); p.rrect(x - s * 0.3, y - s * 0.26, s * 0.6, s * 0.08, s * 0.04, 0xFF453A, 1); p.rrect(x - s * 0.08, y - s * 0.34, s * 0.16, s * 0.08, s * 0.03, 0xFF453A, 1); p.back(); break; }
        case 38: { gear(p, x, y - s * 0.06, s * 0.24, t * 1.5, 0x8E8E93, 1); let k = frac(t * 0.8); arrowHead(p, x, y + s * 0.26 + k * s * 0.1, PI / 2, s * 0.12, 0x30D158, 1 - k); break; }
        case 39: { cloud(p, x, y + s * 0.04, s * 0.8, 0x0A84FF, 1); let an = t * 3; p.arc(x, y + s * 0.06, s * 0.12, an * 57.3, 250, s * 0.05, 0xFFFFFF, 1); arrowHead(p, x + cos(an + 4.36) * s * 0.12, y + s * 0.06 + sin(an + 4.36) * s * 0.12, an + 4.36 + PI / 2, s * 0.07, 0xFFFFFF, 1); break; }
        case 40: { bubble(p, x, y - s * 0.04, s * 0.78, s * 0.5, 0x30D158, 1); for (let i = 0; i < 3; i++) p.circ(x - s * 0.18 + i * s * 0.18, y - s * 0.04 - abs(sin(t * 6 - i * 0.6)) * s * 0.07, s * 0.055, 0xFFFFFF, 1); break; }
        case 41: { let k = clamp(frac(t * 0.5) * 2, 0, 1); p.rrect(x - s * 0.2, y - s * 0.1 - k * s * 0.2, s * 0.4, s * 0.3, s * 0.03, 0xFFFFFF, 1); p.rrect(x - s * 0.36, y - s * 0.12, s * 0.72, s * 0.44, s * 0.06, 0x0A84FF, 1); p.poly([x - s * 0.36, y - s * 0.1, x, y + s * 0.12, x + s * 0.36, y - s * 0.1], 0x64D2FF, 1); break; }
        case 42: { let sh = sin(t * 22) * 4 * clamp(1 - frac(t * 0.7) * 3, 0, 1); p.rot(x, y, sh); p.arc(x - s * 0.04, y + s * 0.02, s * 0.24, 200, 140, s * 0.13, 0xFF453A, 1); p.circ(x - s * 0.04 + cos(3.49) * s * 0.24, y + s * 0.02 + sin(3.49) * s * 0.24, s * 0.1, 0xFF453A, 1); p.circ(x - s * 0.04 + cos(5.93) * s * 0.24, y + s * 0.02 + sin(5.93) * s * 0.24, s * 0.1, 0xFF453A, 1); p.back(); let k = frac(t * 0.8); p.line(x + s * 0.08, y - s * 0.4, x + s * 0.08 + s * 0.22 * k, y - s * 0.4 + s * 0.22 * k, s * 0.055, 0xFF453A, 1); arrowHead(p, x + s * 0.12 + s * 0.22 * k, y - s * 0.36 + s * 0.22 * k, PI / 4, s * 0.08, 0xFF453A, 1); break; }
        case 43: { for (let k2 = -1; k2 <= 1; k2 += 2) { p.ring(x + k2 * s * 0.2, y, s * 0.13, s * 0.06, 0xBF5AF2, 1); let an = t * 4; p.line(x + k2 * s * 0.2, y, x + k2 * s * 0.2 + cos(an) * s * 0.1, y + sin(an) * s * 0.1, s * 0.04, 0xBF5AF2, 1); } p.line(x - s * 0.2, y + s * 0.13, x + s * 0.2, y + s * 0.13, s * 0.06, 0xBF5AF2, 1); break; }
        case 44: { p.rrect(x - s * 0.36, y - s * 0.18, s * 0.48, s * 0.36, s * 0.08, 0x30D158, 1); p.poly([x + s * 0.14, y - s * 0.04, x + s * 0.36, y - s * 0.18, x + s * 0.36, y + s * 0.18, x + s * 0.14, y + s * 0.04], 0x30D158, 1); p.circ(x - s * 0.24, y - s * 0.08, s * 0.04, 0xFF453A, 0.5 + 0.5 * sin(t * 6)); break; }
        case 45: { for (let i = 0; i < 3; i++) { let b = abs(sin(t * 4 + i * 1.2)) * s * 0.05; person(p, x - s * 0.26 + i * s * 0.26, y + s * 0.06 - b, s * 0.5, i == 1 ? 0x30D158 : 0x64D2FF, 1); } break; }
        case 46: { for (let i = 0; i < 4; i++) { let lit = frac(t * 0.6) * 4; let on = fl(lit) == i; p.rrect(x - s * 0.36 + (i % 2) * s * 0.38, y - s * 0.3 + fl(i / 2) * s * 0.32, s * 0.34, s * 0.28, s * 0.05, on ? 0x30D158 : 0x3A3A3C, 1); person(p, x - s * 0.19 + (i % 2) * s * 0.38, y - s * 0.14 + fl(i / 2) * s * 0.32, s * 0.24, 0xFFFFFF, 0.9); } break; }
        case 47: { let k = frac(t * 0.8), sc = k < 0.25 ? 0.6 + k * 2 : 1.1 - (k - 0.25) * 0.13; heart(p, x, y, s * 0.6 * sc, 0xFF375F, 1); for (let i = 0; i < 4; i++) { let an = i * PI / 2 + 0.6; heart(p, x + cos(an) * s * (0.25 + k * 0.2), y + sin(an) * s * (0.25 + k * 0.2), s * 0.12, 0xFF375F, 1 - k); } break; }
        case 48: { person(p, x - s * 0.08, y, s * 0.75, 0x0A84FF, 1); let k = clamp(frac(t * 0.7) * 3, 0, 1); p.line(x + s * 0.3 - s * 0.1 * k, y - s * 0.12, x + s * 0.3 + s * 0.1 * k, y - s * 0.12, s * 0.06, 0x30D158, 1); p.line(x + s * 0.3, y - s * 0.22 * k - s * 0.12 * (1 - k), x + s * 0.3, y - s * 0.02 * k - s * 0.12 * (1 - k), s * 0.06, 0x30D158, 1); break; }
        case 49: { bubble(p, x, y - s * 0.04, s * 0.8, s * 0.54, 0x0A84FF, 1); let k = frac(t * 0.6); p.line(x - s * 0.24, y - s * 0.12, x - s * 0.24 + s * 0.48 * clamp(k * 2, 0, 1), y - s * 0.12, s * 0.05, 0xFFFFFF, 1); p.line(x - s * 0.24, y + s * 0.02, x - s * 0.24 + s * 0.32 * clamp(k * 2 - 1, 0, 1), y + s * 0.02, s * 0.05, 0xFFFFFF, 1); break; }
        case 50: { let an = t * 2; p.ring(x, y, s * 0.11, s * 0.07, 0x0A84FF, 1); p.arc(x, y, s * 0.3, an * 57.3, 300, s * 0.07, 0x0A84FF, 1); break; }
        case 51: { p.circ(x, y, s * 0.1, 0xFF453A, 1); for (let i = 0; i < 2; i++) { let k = frac(t * 1 + i * 0.5); p.arc(x, y, s * (0.16 + k * 0.22), -45, 90, s * 0.05, 0xFF453A, 1 - k); p.arc(x, y, s * (0.16 + k * 0.22), 135, 90, s * 0.05, 0xFF453A, 1 - k); } break; }
        case 52: { let an = t * 2; for (let i = 0; i < 8; i++) p.arc(x, y, s * 0.36, an * 57.3 + i * 45, 34, s * 0.07, i % 2 == 0 ? 0xFF375F : 0xFF9F0A, 1); p.circ(x, y, s * 0.26, 0xBF5AF2, 1); person(p, x, y + s * 0.02, s * 0.38, 0xFFFFFF, 0.9); break; }
        case 53: { box(p, x, y + s * 0.12, s * 0.7, 0x0A84FF, 1); let k = frac(t * 0.8); p.line(x, y + s * 0.05, x, y - s * 0.2 - k * s * 0.12, s * 0.07, 0xFFFFFF, 1 - k * 0.5); arrowHead(p, x, y - s * 0.24 - k * s * 0.12, -PI / 2, s * 0.12, 0xFFFFFF, 1 - k * 0.5); break; }
        case 54: { p.circ(x, y, s * 0.36, 0xFFD60A, 1); let wink = frac(t * 0.6) < 0.15 ? 0.2 : 1; p.rrect(x - s * 0.16, y - s * 0.12, s * 0.07, s * 0.12 * wink, s * 0.035, 0x1C1C1E, 1); p.rrect(x + s * 0.09, y - s * 0.12, s * 0.07, s * 0.12, s * 0.035, 0x1C1C1E, 1); p.arc(x, y + s * 0.02, s * 0.18, 20, 140, s * 0.05, 0x1C1C1E, 1); break; }
        case 55: { p.rrect(x - s * 0.38, y - s * 0.16, s * 0.76, s * 0.32, s * 0.16, 0x3A3A3C, 1); for (let i = 0; i < 3; i++) p.circ(x - s * 0.18 + i * s * 0.18, y, s * 0.06, 0xFFFFFF, 0.35 + 0.65 * abs(sin(t * 4 - i * 0.7))); break; }
        case 56: { phoneR(p, x, y, s, 0xFFFFFF, 0.9); let k = frac(t * 0.6); bubble(p, x, y - s * 0.06 + (1 - clamp(k * 3, 0, 1)) * s * 0.1, s * 0.2, s * 0.12, 0x30D158, clamp(k * 3, 0, 1)); break; }
        case 57: { bell(p, x, y, s * 0.9, 0xFFFFFF, 1); let k = frac(t * 0.8), sc = k < 0.2 ? k * 6 : 1.2 - min(0.2, (k - 0.2)); p.circ(x + s * 0.24, y - s * 0.24, s * 0.11 * sc, 0xFF453A, 1); break; }
        case 58: { p.rrect(x - s * 0.38, y - s * 0.26, s * 0.76, s * 0.52, s * 0.08, 0x8E8E93, 0.35); person(p, x - s * 0.17, y - s * 0.02, s * 0.42, 0xFFFFFF, 1); for (let i = 0; i < 3; i++) p.line(x + s * 0.06, y - s * 0.1 + i * s * 0.1, x + s * (0.06 + 0.22 * (0.5 + 0.5 * sin(t * 2 + i))), y - s * 0.1 + i * s * 0.1, s * 0.04, 0xFFFFFF, 0.8); break; }
        case 59: { for (let i = 0; i < 2; i++) { let an = t * 2 + i * PI; heart(p, x + cos(an) * s * 0.17, y + sin(an) * s * 0.08, s * (0.3 + 0.05 * sin(an)), i == 0 ? 0xFF375F : 0xFF9EC7, 1); } break; }
        case 60: { road(p, x, y, s, t, 1.6); mini(p, x, y + s * 0.02, s, t, 0xFF453A, 4); break; }
        case 61: { road(p, x, y, s, t, 1.8); mini(p, x, y + s * 0.04, s, t, 0xFFD60A, 0); break; }
        case 62: { let b = abs(sin(t * 3)) * s * 0.08; box(p, x, y - b + s * 0.04, s * 0.9, 0xC69C6D, 1); break; }
        case 63: { road(p, x, y, s, t, 1.4); mini(p, x, y, s, t, 0x0A84FF, 2); break; }
        case 64: { box(p, x - s * 0.06, y + s * 0.06, s * 0.8, 0xC69C6D, 1); tick(p, x + s * 0.24, y - s * 0.2, s * 0.42, frac(t * 0.6) * 1.8, 0x30D158); break; }
        case 65: { let dx = sin(t * 2) * s * 0.06; p.polyline([x - s * 0.42 + dx, y - s * 0.26, x - s * 0.3 + dx, y - s * 0.26, x - s * 0.2 + dx, y + s * 0.1, x + s * 0.28 + dx, y + s * 0.1, x + s * 0.36 + dx, y - s * 0.14, x - s * 0.26 + dx, y - s * 0.14], s * 0.06, 0x30D158, 1); p.circ(x - s * 0.14 + dx, y + s * 0.24, s * 0.06, 0x30D158, 1); p.circ(x + s * 0.22 + dx, y + s * 0.24, s * 0.06, 0x30D158, 1); break; }
        case 66: { p.rot(x, y - s * 0.3, sin(t * 3) * 10); p.rrect(x - s * 0.28, y - s * 0.12, s * 0.56, s * 0.46, s * 0.07, 0xBF5AF2, 1); p.arc(x, y - s * 0.12, s * 0.14, 180, 180, s * 0.05, 0xBF5AF2, 1); p.back(); break; }
        case 67: { p.rot(x, y, -20 + sin(t * 2) * 5); p.poly([x - s * 0.36, y - s * 0.16, x + s * 0.2, y - s * 0.16, x + s * 0.38, y, x + s * 0.2, y + s * 0.16, x - s * 0.36, y + s * 0.16], 0xFF9F0A, 1); p.circ(x + s * 0.18, y, s * 0.05, 0x1C1C1E, 1); p.back(); sparkle(p, x, y, s, t, 3, 0xFFD60A); break; }
        case 68: { p.rot(x, y, t * 60); p.circ(x, y, s * 0.36, 0xFF375F, 1); p.back(); p.circ(x - s * 0.1, y - s * 0.1, s * 0.06, 0xFFFFFF, 1); p.circ(x + s * 0.1, y + s * 0.1, s * 0.06, 0xFFFFFF, 1); p.line(x + s * 0.14, y - s * 0.16, x - s * 0.14, y + s * 0.16, s * 0.05, 0xFFFFFF, 1); break; }
        case 69: { let k = frac(t * 0.7), cy = y - s * 0.4 + clamp(k * 1.6, 0, 1) * s * 0.42; p.rrect(x - s * 0.34, y + s * 0.04, s * 0.68, s * 0.3, s * 0.08, 0x8E5A2B, 1); coin(p, x, cy, s * 0.15, t * 6, 0xFFD60A, k < 0.62 ? 1 : 0); p.rrect(x - s * 0.34, y + s * 0.04, s * 0.68, s * 0.08, s * 0.04, 0xA8743F, 1); break; }
        case 70: { let k = frac(t * 0.7); p.rrect(x - s * 0.34, y + s * 0.04, s * 0.68, s * 0.3, s * 0.08, 0x8E5A2B, 1); coin(p, x + k * s * 0.3, y + s * 0.02 - k * s * 0.42, s * 0.15, t * 6, 0xFFD60A, 1 - k); break; }
        case 71: { p.poly([x - s * 0.38, y - s * 0.16, x, y - s * 0.38, x + s * 0.38, y - s * 0.16], 0x8E8E93, 1); for (let i = 0; i < 4; i++) p.rrect(x - s * 0.3 + i * s * 0.18, y - s * 0.12, s * 0.08, s * 0.36, s * 0.02, 0xC7C7CC, 1); p.rrect(x - s * 0.4, y + s * 0.26, s * 0.8, s * 0.08, s * 0.02, 0x8E8E93, 1); coin(p, x, y - s * 0.25, s * 0.07, t * 4, 0xFFD60A, 1); break; }
        case 72: { let k = frac(t * 0.6), cx = x - s * 0.5 + k * s; p.rrect(x - s * 0.36, y - s * 0.02, s * 0.72, s * 0.3, s * 0.05, 0x3A3A3C, 1); p.rrect(cx - s * 0.24, y - s * 0.32 + k * s * 0.08, s * 0.48, s * 0.3, s * 0.05, 0x0A84FF, 1); p.rrect(cx - s * 0.18, y - s * 0.24 + k * s * 0.08, s * 0.1, s * 0.07, s * 0.02, 0xFFD60A, 1); break; }
        case 73: case 74: { let up = id == 73; let c = up ? 0x30D158 : 0xFF453A; let k = clamp(frac(t * 0.5) * 1.5, 0, 1); let pts = new Array(12).fill(0); for (let i = 0; i < 6; i++) { let vv = up ? i / 5 : 1 - i / 5; vv += (i % 2 == 0 ? 0.08 : -0.08); pts[i * 2] = x - s * 0.38 + s * 0.76 * i / 5 * k; pts[i * 2 + 1] = y + s * 0.3 - vv * s * 0.56 * k - (up ? 0 : s * 0.56 * (1 - k)); } p.polyline(pts, s * 0.07, c, 1); arrowHead(p, pts[10], pts[11], up ? -0.7 : 0.7, s * 0.12, c, 1); break; }
        case 75: { p.rot(x, y, 0); coin(p, x, y, s * 0.34, t * 2.5, 0xFF9F0A, 1); p.back(); if (abs(cos(t * 2.5)) > 0.5) { p.line(x - s * 0.04, y - s * 0.18, x - s * 0.04, y + s * 0.18, s * 0.05, 0xFFFFFF, 1); p.arc(x, y - s * 0.07, s * 0.11, -90, 180, s * 0.05, 0xFFFFFF, 1); p.arc(x, y + s * 0.07, s * 0.12, -90, 180, s * 0.05, 0xFFFFFF, 1); } break; }
        case 76: { p.rrect(x - s * 0.26, y - s * 0.34, s * 0.46, s * 0.64, s * 0.04, 0xFFFFFF, 0.95); for (let i = 0; i < 3; i++) p.line(x - s * 0.16, y - s * 0.2 + i * s * 0.12, x + s * 0.1, y - s * 0.2 + i * s * 0.12, s * 0.04, 0x8E8E93, 1); p.circ(x + s * 0.2, y + s * 0.2, s * 0.17, 0xFF9F0A, 1); clockF(p, x + s * 0.2, y + s * 0.2, s * 0.12, t, t * 6, 0xFFFFFF); break; }
        case 77: { let an = -t * 3; p.arc(x, y, s * 0.32, an * 57.3, 290, s * 0.07, 0x30D158, 1); arrowHead(p, x + cos(an) * s * 0.32, y + sin(an) * s * 0.32, an - PI / 2, s * 0.12, 0x30D158, 1); coin(p, x, y, s * 0.14, t * 5, 0xFFD60A, 1); break; }
        case 78: { let k = 0.5 + 0.5 * sin(t * 2); p.rrect(x - s * 0.24, y - s * 0.3 - k * s * 0.08, s * 0.44, s * 0.28, s * 0.04, 0x0A84FF, 1); p.rrect(x - s * 0.38, y - s * 0.16, s * 0.76, s * 0.5, s * 0.1, 0x8E5A2B, 1); p.rrect(x + s * 0.14, y - s * 0.02, s * 0.24, s * 0.18, s * 0.06, 0xA8743F, 1); p.circ(x + s * 0.24, y + s * 0.07, s * 0.035, 0xFFD60A, 1); break; }
        case 79: { let k = frac(t * 0.6), lid = k < 0.3 ? 0 : min(1, (k - 0.3) * 4); p.rrect(x - s * 0.3, y - s * 0.04, s * 0.6, s * 0.38, s * 0.04, 0xFF375F, 1); p.rrect(x - s * 0.05, y - s * 0.04, s * 0.1, s * 0.38, s * 0.01, 0xFFD60A, 1); p.rot(x + s * 0.34, y - s * 0.06, lid * 25); p.rrect(x - s * 0.34, y - s * 0.16 - lid * s * 0.08, s * 0.68, s * 0.13, s * 0.04, 0xFF375F, 1); p.back(); if (lid > 0.3) sparkle(p, x, y - s * 0.2, s, t, 4, 0xFFD60A); break; }
        case 80: { let k = frac(t * 0.5); p.line(x - s * 0.45, y + s * 0.34, x + s * 0.45, y + s * 0.34, s * 0.04, 0xFFFFFF, 0.5); plane(p, x - s * 0.3 + k * s * 0.7, y + s * 0.22 - k * k * s * 0.6, s * 0.5, -10 - k * 20, 0x64D2FF, sin(k * PI) * 1.5); break; }
        case 81: { let k = sin(t * 2) * s * 0.03; p.rrect(x - s * 0.4 + k, y - s * 0.2, s * 0.8, s * 0.4, s * 0.07, 0x0A84FF, 1); for (let i = 0; i < 5; i++) p.circ(x + s * 0.16 + k, y - s * 0.16 + i * s * 0.08, s * 0.018, 0x1C1C1E, 1); plane(p, x - s * 0.14 + k, y - s * 0.02, s * 0.3, -20, 0xFFFFFF, 1); p.line(x - s * 0.32 + k, y + s * 0.12, x + s * 0.04 + k, y + s * 0.12, s * 0.035, 0xFFFFFF, 0.6); break; }
        case 82: { road(p, x, y, s, t, 2); mini(p, x, y, s, t, 0xFF9F0A, 3); break; }
        case 83: { road(p, x, y, s, t, 1.3); mini(p, x, y, s, t, 0xFF453A, 1); break; }
        case 84: { road(p, x, y, s, t, 1.5); wheel(p, x - s * 0.22, y + s * 0.14, s * 0.16, t, 0xFFFFFF); wheel(p, x + s * 0.22, y + s * 0.14, s * 0.16, t, 0xFFFFFF); p.polyline([x - s * 0.22, y + s * 0.14, x - s * 0.06, y - s * 0.1, x + s * 0.14, y - s * 0.1, x + s * 0.22, y + s * 0.14], s * 0.05, 0x30D158, 1); p.line(x - s * 0.06, y - s * 0.1, x, y + s * 0.14, s * 0.05, 0x30D158, 1); break; }
        case 85: { walker(p, x, y, s, t, 5, 0x30D158); break; }
        case 86: { walker(p, x, y, s, t, 10, 0xFF9F0A); for (let i = 0; i < 3; i++) { let k = frac(t * 2 + i / 3); p.line(x - s * 0.2 - k * s * 0.2, y - s * 0.1 + i * s * 0.1, x - s * 0.3 - k * s * 0.2, y - s * 0.1 + i * s * 0.1, s * 0.03, 0xFFFFFF, 1 - k); } break; }
        case 87: { turn(p, x, y, s, t, -1); break; }
        case 88: { turn(p, x, y, s, t, 1); break; }
        case 89: { turn(p, x, y, s, t, 0); break; }
        case 90: { turn(p, x, y, s, t, 2); break; }
        case 91: { p.ring(x, y - s * 0.04, s * 0.18, s * 0.08, 0xFFFFFF, 1); p.line(x, y + s * 0.14, x, y + s * 0.38, s * 0.08, 0xFFFFFF, 1); let an = t * 2.5; arrowHead(p, x + cos(an) * s * 0.18, y - s * 0.04 + sin(an) * s * 0.18, an + PI / 2, s * 0.12, 0x0A84FF, 1); break; }
        case 92: { let k = 0.9 + 0.1 * sin(t * 3); p.rrect(x - s * 0.34 * k, y - s * 0.34 * k, s * 0.68 * k, s * 0.68 * k, s * 0.14, 0x0A84FF, 1); p.line(x - s * 0.1, y + s * 0.2, x - s * 0.1, y - s * 0.2, s * 0.08, 0xFFFFFF, 1); p.arc(x - s * 0.02, y - s * 0.09, s * 0.11, -90, 180, s * 0.08, 0xFFFFFF, 1); break; }
        case 93: { p.rrect(x - s * 0.3, y - s * 0.3, s * 0.36, s * 0.62, s * 0.05, 0xFF453A, 1); p.rrect(x - s * 0.24, y - s * 0.24, s * 0.24, s * 0.14, s * 0.03, 0xFFFFFF, 0.8); p.polyline([x + s * 0.06, y - s * 0.1, x + s * 0.2, y - s * 0.1, x + s * 0.2, y + s * 0.14, x + s * 0.3, y + s * 0.14, x + s * 0.3, y - s * 0.2], s * 0.04, 0xFF453A, 1); let k = frac(t * 0.9); p.circ(x + s * 0.3, y - s * 0.12 + k * s * 0.3, s * 0.04 * (1 - k), 0xFFD60A, 1); break; }
        case 94: { p.rrect(x - s * 0.26, y - s * 0.32, s * 0.36, s * 0.64, s * 0.06, 0x30D158, 1); bolt(p, x - s * 0.08, y - s * 0.04, s * 0.36, 0xFFFFFF, 0.6 + 0.4 * sin(t * 5)); p.polyline([x + s * 0.1, y - s * 0.1, x + s * 0.28, y - s * 0.1, x + s * 0.28, y + s * 0.2], s * 0.05, 0x30D158, 1); break; }
        case 95: { p.rrect(x - s * 0.38, y, s * 0.76, s * 0.18, s * 0.04, 0x64D2FF, 1); p.rrect(x - s * 0.38, y - s * 0.12, s * 0.22, s * 0.14, s * 0.05, 0xFFFFFF, 1); p.line(x - s * 0.38, y + s * 0.18, x - s * 0.38, y + s * 0.3, s * 0.05, 0x64D2FF, 1); p.line(x + s * 0.38, y + s * 0.18, x + s * 0.38, y + s * 0.3, s * 0.05, 0x64D2FF, 1); for (let i = 0; i < 2; i++) { let k = frac(t * 0.5 + i * 0.5); zz(p, x + s * 0.18 + k * s * 0.1, y - s * 0.16 - k * s * 0.24, s * 0.04, 0xFFFFFF, sin(k * PI)); } break; }
        case 96: { p.ring(x, y, s * 0.36, s * 0.05, 0xFFFFFF, 0.8); let an = sin(t * 2.2) * 0.5 + sin(t * 5.3) * 0.15 - PI / 4; p.poly([x + cos(an) * s * 0.3, y + sin(an) * s * 0.3, x + cos(an + PI / 2) * s * 0.07, y + sin(an + PI / 2) * s * 0.07, x - cos(an) * s * 0.3, y - sin(an) * s * 0.3, x - cos(an + PI / 2) * s * 0.07, y - sin(an + PI / 2) * s * 0.07], 0xFF453A, 1); p.circ(x, y, s * 0.04, 0xFFFFFF, 1); break; }
        case 97: { p.poly([x - s * 0.4, y - s * 0.22, x - s * 0.13, y - s * 0.3, x + s * 0.13, y - s * 0.22, x + s * 0.4, y - s * 0.3, x + s * 0.4, y + s * 0.28, x + s * 0.13, y + s * 0.36, x - s * 0.13, y + s * 0.28, x - s * 0.4, y + s * 0.36], 0x30D158, 0.85); pin(p, x, y - s * 0.05, s * 0.55, t); break; }
        case 98: { let k = frac(t * 1.1), bt = k < 0.15 ? 1 + sin(k / 0.15 * PI) * 0.18 : 1; heart(p, x, y - s * 0.08, s * 0.5 * bt, 0xFF375F, 1); let pts = new Array(20).fill(0); for (let i = 0; i < 10; i++) { let uu = i / 9, ph = frac(uu - t * 0.8); pts[i * 2] = x - s * 0.42 + uu * s * 0.84; pts[i * 2 + 1] = y + s * 0.3 + (ph < 0.1 ? -s * 0.12 * sin(ph / 0.1 * PI) : 0); } p.polyline(pts, s * 0.04, 0xFFFFFF, 0.9); break; }
        case 99: { let lift = abs(sin(t * 2.5)) * s * 0.2; p.line(x - s * 0.36, y - lift, x + s * 0.36, y - lift, s * 0.06, 0xC7C7CC, 1); p.rrect(x - s * 0.42, y - lift - s * 0.14, s * 0.1, s * 0.28, s * 0.03, 0xFF9F0A, 1); p.rrect(x + s * 0.32, y - lift - s * 0.14, s * 0.1, s * 0.28, s * 0.03, 0xFF9F0A, 1); person(p, x, y + s * 0.12, s * 0.36, 0xFFFFFF, 0.8); break; }
        case 100: { for (let i = 0; i < 4; i++) { let k = clamp(frac(t * 0.6) * 5 - i, 0, 1), sx = i % 2 == 0 ? -1 : 1; p.rrect(x + sx * s * 0.1 - s * 0.06, y + s * 0.3 - i * s * 0.2, s * 0.12, s * 0.16, s * 0.06, 0x30D158, k); } break; }
        case 101: { p.rot(x, y, sin(t * 1.5) * 10); p.crescent(x, y, s * 0.3, x + s * 0.14, y - s * 0.1, s * 0.26, 0xF5F3E7, 1); p.back(); for (let i = 0; i < 3; i++) star4(p, x + s * (0.2 + i * 0.08), y - s * (0.3 - i * 0.16), s * 0.06, 0xFFFFFF, 0.4 + 0.6 * abs(sin(t * 2 + i))); break; }
        case 102: { let k = 0.5 + 0.5 * sin(t * 1.2); for (let i = 0; i < 6; i++) { let an = i * PI / 3; p.circ(x + cos(an) * s * 0.14 * k, y + sin(an) * s * 0.14 * k, s * (0.14 + 0.08 * k), 0x64D2FF, 0.35); } break; }
        case 103: { p.clipC(x, y, s * 2); p.poly([x - s * 0.24, y - s * 0.34, x + s * 0.24, y - s * 0.34, x + s * 0.18, y + s * 0.34, x - s * 0.18, y + s * 0.34], 0xFFFFFF, 0.25); let lv2 = y + s * 0.3 - clamp(frac(t * 0.3) * 1.3, 0, 1) * s * 0.56; let pts = new Array(20).fill(0); for (let i = 0; i < 8; i++) { let px = x - s * 0.22 + s * 0.44 * i / 7; pts[i * 2] = px; pts[i * 2 + 1] = lv2 + sin(px / s * 18 + t * 5) * s * 0.02; } pts[16] = x + s * 0.18; pts[17] = y + s * 0.34; pts[18] = x - s * 0.18; pts[19] = y + s * 0.34; p.poly(pts, 0x64D2FF, 0.9); p.back(); break; }
        case 104: { p.rot(x, y, t * 90); p.rrect(x - s * 0.36, y - s * 0.13, s * 0.36, s * 0.26, s * 0.13, 0xFF453A, 1); p.rrect(x, y - s * 0.13, s * 0.36, s * 0.26, s * 0.13, 0xFFFFFF, 1); p.back(); break; }
        case 105: { p.arc(x, y - s * 0.02, s * 0.34, 0, 180, s * 0.08, 0xFF9F0A, 1); p.rrect(x - s * 0.34, y - s * 0.06, s * 0.68, s * 0.08, s * 0.04, 0xFF9F0A, 1); for (let i = 0; i < 3; i++) { let k = frac(t * 0.7 + i / 3), sx = x - s * 0.14 + i * s * 0.14 + sin(k * 6 + i) * s * 0.03; p.line(sx, y - s * 0.14 - k * s * 0.2, sx, y - s * 0.22 - k * s * 0.2, s * 0.04, 0xFFFFFF, sin(k * PI) * 0.8); } break; }
        case 106: { p.rrect(x - s * 0.26, y - s * 0.08, s * 0.4, s * 0.36, s * 0.08, 0xA8743F, 1); p.ring(x + s * 0.18, y + s * 0.08, s * 0.08, s * 0.04, 0xA8743F, 1); for (let i = 0; i < 2; i++) { let k = frac(t * 0.6 + i * 0.5), sx = x - s * 0.1 + i * s * 0.1 + sin(k * 7) * s * 0.04; p.line(sx, y - s * 0.12 - k * s * 0.22, sx, y - s * 0.2 - k * s * 0.22, s * 0.04, 0xFFFFFF, sin(k * PI) * 0.8); } break; }
        case 107: { let f = 1 + 0.1 * sin(t * 12) + 0.06 * sin(t * 23); p.poly([x, y - s * 0.38 * f, x + s * 0.24, y, x + s * 0.18, y + s * 0.3, x - s * 0.18, y + s * 0.3, x - s * 0.24, y], 0xFF9F0A, 1); p.poly([x, y - s * 0.1 * f, x + s * 0.12, y + s * 0.12, x, y + s * 0.3, x - s * 0.12, y + s * 0.12], 0xFFD60A, 1); break; }
        case 108: { p.rrect(x - s * 0.34, y, s * 0.68, s * 0.3, s * 0.05, 0xFF9EC7, 1); p.rrect(x - s * 0.34, y - s * 0.02, s * 0.68, s * 0.08, s * 0.04, 0xFFFFFF, 1); for (let i = 0; i < 3; i++) { let cx = x - s * 0.18 + i * s * 0.18; p.line(cx, y - s * 0.02, cx, y - s * 0.16, s * 0.04, 0x64D2FF, 1); let fl4 = 1 + 0.25 * sin(t * 14 + i * 2); p.poly([cx, y - s * 0.3 * fl4 + s * 0.06, cx + s * 0.04, y - s * 0.18, cx - s * 0.04, y - s * 0.18], 0xFFD60A, 1); } break; }
        case 109: { for (let i = 0; i < 14; i++) { let k = frac(t * 0.5 + hash(i * 3)), px = x - s * 0.45 + hash(i * 5) * s * 0.9 + sin(t * 3 + i) * s * 0.04; p.rot(px, y - s * 0.45 + k * s * 0.9, t * 200 + i * 40); p.rrect(px - s * 0.035, y - s * 0.45 + k * s * 0.9 - s * 0.015, s * 0.07, s * 0.03, s * 0.01, i % 4 == 0 ? 0xFF375F : i % 4 == 1 ? 0xFFD60A : i % 4 == 2 ? 0x30D158 : 0x0A84FF, sin(k * PI)); p.back(); } break; }
        case 110: { for (let b = 0; b < 2; b++) { let k = frac(t * 0.55 + b * 0.5), cx = x + (b == 0 ? -s * 0.16 : s * 0.18), cy = y - s * (b == 0 ? 0.1 : 0.02); if (k < 0.3) { p.line(cx, y + s * 0.45 - k / 0.3 * (y + s * 0.45 - cy), cx, y + s * 0.5 - k / 0.3 * (y + s * 0.45 - cy), s * 0.03, 0xFFD60A, 1); } else { let e = (k - 0.3) / 0.7; for (let i = 0; i < 10; i++) { let an = i * PI / 5; p.circ(cx + cos(an) * s * 0.28 * e, cy + sin(an) * s * 0.28 * e + e * e * s * 0.08, s * 0.03, b == 0 ? 0xFF375F : 0x64D2FF, 1 - e); } } } break; }
        case 111: { for (let i = 0; i < 3; i++) { let k = frac(t * 0.45 + i / 3), nx = x - s * 0.2 + i * s * 0.2 + sin(k * 6 + i) * s * 0.06, ny = y + s * 0.3 - k * s * 0.6; p.circ(nx, ny + s * 0.08, s * 0.07, 0xFF375F, sin(k * PI)); p.line(nx + s * 0.06, ny + s * 0.08, nx + s * 0.06, ny - s * 0.12, s * 0.035, 0xFF375F, sin(k * PI)); p.line(nx + s * 0.06, ny - s * 0.12, nx + s * 0.14, ny - s * 0.06, s * 0.035, 0xFF375F, sin(k * PI)); } break; }
        case 112: { p.rrect(x - s * 0.24, y - s * 0.36, s * 0.2, s * 0.38, s * 0.1, 0xBF5AF2, 1); p.arc(x - s * 0.14, y - s * 0.08, s * 0.17, 0, 180, s * 0.04, 0xBF5AF2, 1); p.line(x - s * 0.14, y + s * 0.09, x - s * 0.14, y + s * 0.2, s * 0.04, 0xBF5AF2, 1); for (let i = 0; i < 4; i++) { let hh = s * (0.05 + 0.12 * abs(sin(t * 5 + i * 1.1))); p.line(x + s * 0.12 + i * s * 0.08, y - hh, x + s * 0.12 + i * s * 0.08, y + hh, s * 0.05, 0xBF5AF2, 1); } break; }
        case 113: { p.rrect(x - s * 0.38, y - s * 0.24, s * 0.76, s * 0.5, s * 0.04, 0xFF9F0A, 1); let k = frac(t * 0.5), fw = cos(k * PI); p.rrect(x, y - s * 0.22, s * 0.36 * fw, s * 0.46, s * 0.02, 0xFFFFFF, 1); p.rrect(x - s * 0.34, y - s * 0.22, s * 0.34, s * 0.46, s * 0.02, 0xFFFFFF, 1); break; }
        case 114: { let k = sin(t * 1.5) * s * 0.03; p.rrect(x - s * 0.34 + k, y - s * 0.3, s * 0.68, s * 0.6, s * 0.05, 0xFFFFFF, 0.95); p.rrect(x - s * 0.26 + k, y - s * 0.22, s * 0.24, s * 0.2, s * 0.02, 0x8E8E93, 1); for (let i = 0; i < 4; i++) p.line(x + s * 0.04 + k, y - s * 0.18 + i * s * 0.1, x + s * 0.26 + k, y - s * 0.18 + i * s * 0.1, s * 0.035, 0x8E8E93, 1); p.line(x - s * 0.26 + k, y + s * 0.18, x + s * 0.26 + k, y + s * 0.18, s * 0.035, 0x8E8E93, 1); break; }
        case 115: { p.rrect(x - s * 0.4, y - s * 0.18, s * 0.8, s * 0.36, s * 0.18, 0x5E5CE6, 1); p.line(x - s * 0.26, y, x - s * 0.12, y, s * 0.05, 0xFFFFFF, 1); p.line(x - s * 0.19, y - s * 0.07, x - s * 0.19, y + s * 0.07, s * 0.05, 0xFFFFFF, 1); for (let i = 0; i < 4; i++) { let bx = x + s * 0.18 + (i == 1 ? s * 0.07 : i == 3 ? -s * 0.07 : 0), by = y + (i == 0 ? -s * 0.07 : i == 2 ? s * 0.07 : 0); p.circ(bx, by, s * 0.035, i == fl(frac(t * 1.2) * 4) ? 0xFFD60A : 0xFFFFFF, 1); } break; }
        case 116: { p.arc(x, y - s * 0.12, s * 0.22, 0, 180, s * 0.24, 0xFFD60A, 1); p.rrect(x - s * 0.24, y - s * 0.34, s * 0.48, s * 0.24, s * 0.03, 0xFFD60A, 1); p.rrect(x - s * 0.04, y + s * 0.08, s * 0.08, s * 0.16, s * 0.02, 0xFFD60A, 1); p.rrect(x - s * 0.18, y + s * 0.24, s * 0.36, s * 0.08, s * 0.03, 0xFFD60A, 1); let k = frac(t * 0.5); p.clipC(x, y - s * 0.12, s * 0.26); p.line(x - s * 0.3 + k * s * 0.8, y - s * 0.4, x - s * 0.4 + k * s * 0.8, y + s * 0.1, s * 0.08, 0xFFFFFF, 0.7); p.back(); break; }
        case 117: { let k = frac(t * 0.6), up = sin(k * PI) * s * 0.25; p.rot(x, y - up, sin(k * PI * 2) * 25); p.poly([x, y - s * 0.22 - up, x + s * 0.4, y - s * 0.06 - up, x, y + s * 0.1 - up, x - s * 0.4, y - s * 0.06 - up], 0x0A84FF, 1); p.rrect(x - s * 0.18, y - up, s * 0.36, s * 0.16, s * 0.04, 0x0A84FF, 1); p.line(x + s * 0.3, y - s * 0.08 - up, x + s * 0.3, y + s * 0.14 - up, s * 0.03, 0xFFD60A, 1); p.back(); break; }
        case 118: { let sh = sin(t * 30) * s * 0.025 * clamp(1 - frac(t * 0.6) * 2, 0, 1); clockF(p, x + sh, y + s * 0.04, s * 0.3, -1.2, 2.2, 0xFFFFFF); p.circ(x - s * 0.24 + sh, y - s * 0.28, s * 0.09, 0xFF9F0A, 1); p.circ(x + s * 0.24 + sh, y - s * 0.28, s * 0.09, 0xFF9F0A, 1); break; }
        case 119: { p.ring(x, y + s * 0.04, s * 0.32, s * 0.06, 0xFFFFFF, 1); p.rrect(x - s * 0.06, y - s * 0.38, s * 0.12, s * 0.08, s * 0.02, 0xFFFFFF, 1); p.arc(x, y + s * 0.04, s * 0.22, -90, frac(t * 0.5) * 360, s * 0.1, 0xFF9F0A, 0.5); let an = t * PI - PI / 2; p.line(x, y + s * 0.04, x + cos(an) * s * 0.24, y + s * 0.04 + sin(an) * s * 0.24, s * 0.04, 0xFF9F0A, 1); break; }
        case 120: { let k = frac(t * 0.35), flip = k > 0.9 ? (k - 0.9) * 10 * 180 : 0; p.rot(x, y, flip); p.polyline([x - s * 0.22, y - s * 0.36, x + s * 0.22, y - s * 0.36, x, y, x + s * 0.22, y + s * 0.36, x - s * 0.22, y + s * 0.36, x, y, x - s * 0.22, y - s * 0.36], s * 0.04, 0xFFFFFF, 0.9); let sa = min(1, k / 0.9); p.poly([x - s * 0.17 * (1 - sa), y - s * 0.32 + s * 0.3 * sa, x + s * 0.17 * (1 - sa), y - s * 0.32 + s * 0.3 * sa, x, y - s * 0.02], 0xFFD60A, 1); p.poly([x, y + s * 0.32 - s * 0.28 * sa, x + s * 0.18, y + s * 0.32, x - s * 0.18, y + s * 0.32], 0xFFD60A, 1); p.line(x, y, x, y + s * 0.32, s * 0.02, 0xFFD60A, 0.8); p.back(); break; }
        case 121: { p.rrect(x - s * 0.34, y - s * 0.3, s * 0.68, s * 0.62, s * 0.08, 0xFFFFFF, 1); p.rrect(x - s * 0.34, y - s * 0.3, s * 0.68, s * 0.18, s * 0.08, 0xFF453A, 1); let k = frac(t * 0.5), fh = cos(min(1, k * 3) * PI); p.rrect(x - s * 0.3, y - s * 0.08, s * 0.6, s * 0.36 * abs(fh), s * 0.04, fh > 0 ? 0xF2F2F7 : 0xD1D1D6, 1); break; }
        case 122: { p.rrect(x - s * 0.3, y - s * 0.26, s * 0.6, s * 0.56, s * 0.04, 0xFFD60A, 1); for (let i = 0; i < 3; i++) p.line(x - s * 0.18, y - s * 0.08 + i * s * 0.12, x + s * 0.18, y - s * 0.08 + i * s * 0.12, s * 0.035, 0x8E6E00, 1); let b = abs(sin(t * 3)) * s * 0.06; p.circ(x, y - s * 0.3 - b, s * 0.07, 0xFF453A, 1); p.line(x, y - s * 0.24 - b, x, y - s * 0.18, s * 0.03, 0x8E8E93, 1); break; }
        case 123: { for (let i = 0; i < 3; i++) { let yy = y - s * 0.24 + i * s * 0.24, k = clamp(frac(t * 0.4) * 4 - i, 0, 1); p.rrectS(x - s * 0.36, yy - s * 0.07, s * 0.14, s * 0.14, s * 0.03, s * 0.03, 0xFFFFFF, 0.9); if (k > 0) p.polyline([x - s * 0.33, yy, x - s * 0.29, yy + s * 0.04 * k, x - s * 0.29 + s * 0.08 * k, yy - s * 0.05 * k], s * 0.035, 0x30D158, 1); p.line(x - s * 0.14, yy, x + s * 0.36, yy, s * 0.04, 0xFFFFFF, k > 0.99 ? 0.35 : 0.9); } break; }
        case 124: { let k = 0.5 + 0.5 * sin(t * 2); p.rrect(x - s * 0.38, y - s * 0.26, s * 0.3, s * 0.12, s * 0.04, 0x0A84FF, 1); p.rrect(x - s * 0.38, y - s * 0.18, s * 0.76, s * 0.48, s * 0.06, 0x0A84FF, 1); p.rrect(x - s * 0.28, y - s * 0.24 - k * s * 0.08, s * 0.56, s * 0.2, s * 0.03, 0xFFFFFF, 1); p.poly([x - s * 0.38, y - s * 0.06 + k * s * 0.04, x + s * 0.38, y - s * 0.06 + k * s * 0.04, x + s * 0.34, y + s * 0.3, x - s * 0.34, y + s * 0.3], 0x64D2FF, 1); break; }
        case 125: { p.rrect(x - s * 0.38, y - s * 0.3, s * 0.76, s * 0.6, s * 0.08, 0x64D2FF, 1); sun(p, x + s * 0.16, y - s * 0.12, s * 0.06, t); p.poly([x - s * 0.36, y + s * 0.28, x - s * 0.1, y - s * 0.04 + sin(t * 1.5) * s * 0.02, x + s * 0.1, y + s * 0.14, x + s * 0.2, y + s * 0.04, x + s * 0.36, y + s * 0.28], 0x30D158, 1); break; }
        case 126: { let k = 1 + 0.08 * sin(t * 4); p.rrect(x - s * 0.38 * k, y - s * 0.28 * k, s * 0.76 * k, s * 0.56 * k, s * 0.16, 0xFF453A, 1); p.poly([x - s * 0.08, y - s * 0.14, x + s * 0.16, y, x - s * 0.08, y + s * 0.14], 0xFFFFFF, 1); break; }
        case 127: { p.rrect(x - s * 0.42, y - s * 0.22, s * 0.84, s * 0.44, s * 0.04, 0x3A3A3C, 1); let off = frac(t * 0.8) * s * 0.2; for (let i = -3; i < 4; i++) { let hx = x + i * s * 0.2 - off; if (hx > x - s * 0.4 && hx < x + s * 0.36) { p.rrect(hx, y - s * 0.2, s * 0.06, s * 0.06, s * 0.01, 0xFFFFFF, 0.9); p.rrect(hx, y + s * 0.14, s * 0.06, s * 0.06, s * 0.01, 0xFFFFFF, 0.9); p.rrect(hx - s * 0.05, y - s * 0.1, s * 0.16, s * 0.2, s * 0.02, 0x64D2FF, 0.6); } } break; }
        case 128: { p.rrect(x - s * 0.4, y - s * 0.28, s * 0.8, s * 0.48, s * 0.06, 0x3A3A3C, 1); let cs = [0xFFFFFF, 0xFFD60A, 0x64D2FF, 0x30D158, 0xBF5AF2, 0xFF453A]; let k = frac(t * 0.4); for (let i = 0; i < 6; i++) p.rrect(x - s * 0.36 + i * s * 0.12, y - s * 0.24, s * 0.12, s * 0.4, 0, cs[ix(i + fl(k * 6)) % 6], 0.9); p.line(x - s * 0.12, y + s * 0.34, x + s * 0.12, y + s * 0.34, s * 0.05, 0x8E8E93, 1); break; }
        case 129: { house(p, x, y, s, 0x8E8E93, 1); let on = frac(t * 0.6) < 0.5 ? 1 : 0.2; p.glow(x, y + s * 0.1, s * 0.3, 0xFFD60A, 0.5 * on); p.rrect(x - s * 0.08, y + s * 0.04, s * 0.16, s * 0.14, s * 0.02, 0xFFD60A, on); break; }
        case 130: { house(p, x - s * 0.1, y + s * 0.06, s * 0.8, 0x8E8E93, 1); p.rot(x + s * 0.28, y - s * 0.32, 20 * sin(t * 14) * clamp(1 - frac(t * 0.7) * 2.5, 0, 1)); bell(p, x + s * 0.28, y - s * 0.12, s * 0.45, 0xFFD60A, 1); p.back(); break; }
        case 131: { let k = clamp(frac(t * 0.6) * 2, 0, 1); p.poly([x, y - s * 0.38, x + s * 0.32, y - s * 0.24, x + s * 0.28, y + s * 0.12, x, y + s * 0.38, x - s * 0.28, y + s * 0.12, x - s * 0.32, y - s * 0.24], 0x0A84FF, 1); tick(p, x, y, s * 0.6, k * 1.2, 0xFFFFFF); break; }
        case 132: { let k = 0.6 + 0.4 * abs(sin(t * 4)); p.glow(x, y, s * 0.5, 0xFF9F0A, 0.4 * k); p.poly([x, y - s * 0.36, x + s * 0.38, y + s * 0.3, x - s * 0.38, y + s * 0.3], 0xFF9F0A, 1); p.line(x, y - s * 0.12, x, y + s * 0.08, s * 0.07, 0x1C1C1E, 1); p.circ(x, y + s * 0.19, s * 0.04, 0x1C1C1E, 1); break; }
        case 133: { p.rot(x - s * 0.18, y, sin(t * 3) * 30); p.ring(x - s * 0.18, y, s * 0.15, s * 0.08, 0xFFD60A, 1); p.line(x - s * 0.03, y, x + s * 0.38, y, s * 0.08, 0xFFD60A, 1); p.line(x + s * 0.26, y, x + s * 0.26, y + s * 0.12, s * 0.07, 0xFFD60A, 1); p.line(x + s * 0.36, y, x + s * 0.36, y + s * 0.09, s * 0.07, 0xFFD60A, 1); p.back(); break; }
        case 134: { let k = clamp(frac(t * 0.6) * 3, 0, 1); p.arc(x, y - s * 0.1 - (1 - k) * s * 0.1, s * 0.17, 180, 180, s * 0.07, 0xC7C7CC, 1); p.line(x - s * 0.17, y - s * 0.1 - (1 - k) * s * 0.1, x - s * 0.17, y, s * 0.07, 0xC7C7CC, 1); p.line(x + s * 0.17, y - s * 0.1 - (1 - k) * s * 0.1, x + s * 0.17, y, s * 0.07, 0xC7C7CC, 1); p.rrect(x - s * 0.28, y - s * 0.04, s * 0.56, s * 0.38, s * 0.07, 0xFFD60A, 1); p.circ(x, y + s * 0.13, s * 0.05, 0x1C1C1E, 1); break; }
        case 135: { let an = t * 6; p.rrect(x - s * 0.24, y - s * 0.08, s * 0.48, s * 0.3, s * 0.12, 0xFF453A, 1); p.rrect(x - s * 0.32, y + s * 0.2, s * 0.64, s * 0.1, s * 0.03, 0x8E8E93, 1); p.glow(x + cos(an) * s * 0.3, y - s * 0.1, s * 0.3, 0xFF453A, 0.6); p.glow(x - cos(an) * s * 0.3, y - s * 0.1, s * 0.3, 0x0A84FF, 0.6); break; }
        case 136: { drops(p, x - s * 0.36, y - s * 0.4, s * 0.72, s * 0.8, 6, 1.4, s * 0.08, 0.2, s * 0.035, 0x64D2FF, 0.7, t, 6); p.arc(x, y + s * 0.02, s * 0.32, 180, 180, s * 0.04, 0xFF453A, 1); p.poly([x - s * 0.34, y + s * 0.02, x, y - s * 0.32, x + s * 0.34, y + s * 0.02], 0xFF453A, 1); p.line(x, y, x, y + s * 0.28, s * 0.04, 0xFFFFFF, 1); p.arc(x - s * 0.06, y + s * 0.28, s * 0.06, 0, 180, s * 0.04, 0xFFFFFF, 1); break; }
        case 137: { let k = frac(t * 0.45), ry = y + s * 0.1 - k * k * s * 0.8, sh = sin(t * 40) * s * 0.01; for (let i = 0; i < 4; i++) { let fk = frac(t * 4 + i * 0.25); p.circ(x + sh + sin(i * 2) * s * 0.04, ry + s * 0.26 + fk * s * 0.2, s * 0.08 * (1 - fk), i % 2 == 0 ? 0xFF9F0A : 0xFFD60A, 1 - fk); } p.rrect(x - s * 0.09 + sh, ry - s * 0.22, s * 0.18, s * 0.44, s * 0.09, 0xF2F2F7, 1); p.circ(x + sh, ry - s * 0.06, s * 0.05, 0x0A84FF, 1); p.poly([x - s * 0.09 + sh, ry + s * 0.1, x - s * 0.18 + sh, ry + s * 0.24, x - s * 0.09 + sh, ry + s * 0.2], 0xFF453A, 1); p.poly([x + s * 0.09 + sh, ry + s * 0.1, x + s * 0.18 + sh, ry + s * 0.24, x + s * 0.09 + sh, ry + s * 0.2], 0xFF453A, 1); break; }
        case 138: { p.circ(x, y, s * 0.34, 0x0A84FF, 1); for (let i = 0; i < 3; i++) { let ph = frac(t * 0.3 + i / 3), k = cos(ph * 2 * PI); p.rrectS(x - s * 0.34 * abs(k), y - s * 0.34, s * 0.68 * abs(k), s * 0.68, s * 0.34 * abs(k), s * 0.03, 0xFFFFFF, 0.55); } p.line(x - s * 0.3, y - s * 0.12, x + s * 0.3, y - s * 0.12, s * 0.03, 0xFFFFFF, 0.55); p.line(x - s * 0.3, y + s * 0.12, x + s * 0.3, y + s * 0.12, s * 0.03, 0xFFFFFF, 0.55); break; }
        case 139: { for (let i = 0; i < 3; i++) { let tw = 0.6 + 0.4 * sin(t * 3 + i * 2.1); p.rot(x, y, t * 20); star4(p, x + (i == 0 ? -s * 0.08 : i == 1 ? s * 0.22 : s * 0.12), y + (i == 0 ? s * 0.02 : i == 1 ? -s * 0.22 : s * 0.24), s * (i == 0 ? 0.3 : 0.12) * tw, i == 0 ? 0xBF5AF2 : 0x64D2FF, 1); p.back(); } break; }
        case 140: { let k = 0.5 + 0.5 * sin(t * 2); bubble(p, x - s * 0.12 - k * s * 0.04, y - s * 0.12, s * 0.48, s * 0.34, 0x0A84FF, 1); bubble(p, x + s * 0.14 + k * s * 0.04, y + s * 0.12, s * 0.48, s * 0.34, 0x30D158, 0.95); break; }
        case 141: { let k = frac(t * 0.5); p.rrect(x - s * 0.2, y - s * 0.3, s * 0.4, s * 0.18, s * 0.02, 0xFFFFFF, 0.9); p.rrect(x - s * 0.38, y - s * 0.14, s * 0.76, s * 0.3, s * 0.06, 0x8E8E93, 1); p.rrect(x - s * 0.2, y + s * 0.06, s * 0.4, s * 0.08 + k * s * 0.24, s * 0.02, 0xFFFFFF, 1); p.circ(x + s * 0.28, y - s * 0.06, s * 0.03, 0x30D158, 0.5 + 0.5 * sin(t * 6)); break; }
        case 142: { phoneR(p, x - s * 0.24, y, s * 0.75, 0xFFFFFF, 0.9); phoneR(p, x + s * 0.24, y, s * 0.75, 0xFFFFFF, 0.9); for (let i = 0; i < 3; i++) { let k = frac(t * 1.2 + i / 3); p.circ(x - s * 0.12 + k * s * 0.24, y + sin(k * PI) * -s * 0.08, s * 0.035, 0x0A84FF, sin(k * PI)); } break; }
        case 143: { for (let i = 0; i < 3; i++) { let cx = i == 1 ? x + s * 0.2 : x - s * 0.2, cy = i == 2 ? y + s * 0.2 : y - s * 0.2; p.rrectS(cx - s * 0.1, cy - s * 0.1, s * 0.2, s * 0.2, s * 0.03, s * 0.05, 0xFFFFFF, 1); } p.rrect(x + s * 0.12, y + s * 0.12, s * 0.08, s * 0.08, s * 0.01, 0xFFFFFF, 1); let sy = y - s * 0.36 + frac(t * 0.8) * s * 0.72; p.line(x - s * 0.4, sy, x + s * 0.4, sy, s * 0.04, 0xFF453A, 0.9); break; }
        case 144: { p.rrect(x - s * 0.1, y - s * 0.44, s * 0.2, s * 0.88, s * 0.06, 0x3A3A3C, 1); p.rrect(x - s * 0.24, y - s * 0.26, s * 0.48, s * 0.52, s * 0.14, 0x1C1C1E, 1); p.arc(x, y, s * 0.17, -90, 360 * (0.4 + 0.5 * clamp(frac(t * 0.3) * 1.4, 0, 1)), s * 0.06, 0x30D158, 1); break; }
        default: { icon2(p, id, x, y, s, t); }
    }
}


// ======================= APP FEATURES: Instagram, Snapchat, Discord, Telegram, Messenger =======================
// Each one shows the feature itself (a story ring, a streak flame, a voice ring, a secret-chat timer…), never an app logo.
// ICONS2: ig_story ig_close_friends ig_story_reply ig_reel ig_post ig_carousel ig_like_double_tap ig_comment_like ig_live ig_dm ig_vanish ig_note ig_broadcast ig_collab ig_tag ig_mention_story ig_follow_request ig_remix ig_highlight ig_message_request ig_reel_audio ig_screenshot sc_snap_photo sc_snap_video sc_chat sc_opened sc_screenshot sc_replay sc_streak sc_streak_ending sc_snap_map sc_spotlight sc_story sc_group_story sc_my_ai sc_call sc_memories sc_snapscore sc_lens sc_bitmoji sc_added dc_server dc_dm dc_mention dc_everyone dc_voice_join dc_voice_leave dc_stage dc_stream_live dc_event dc_friend_request dc_reaction dc_thread dc_forum dc_boost dc_nitro_gift dc_activity dc_soundboard dc_highlights dc_online dc_role dc_call tg_message tg_secret_chat tg_self_destruct tg_channel_post tg_voice_chat tg_video_message tg_voice_message tg_poll tg_quiz tg_stars tg_gift tg_story tg_live_story tg_scheduled tg_reminder tg_bot tg_mini_app tg_boost tg_premium tg_saved tg_topic tg_sticker tg_reaction tg_location_live tg_joined ms_message ms_vanish ms_reaction ms_poll ms_plan ms_location_live ms_room ms_watch_together ms_nickname ms_theme ms_e2ee ms_screenshot ms_note ms_game ms_payment ms_voice ms_seen
// ICONS3: wa_message wa_group wa_voice wa_photo wa_video wa_video_note wa_document wa_sticker wa_location wa_live_location wa_contact wa_poll wa_reaction wa_reply wa_mention wa_status wa_call wa_video_call wa_missed_call wa_channel wa_community wa_view_once wa_disappearing wa_event wa_payment wa_pinned wa_edited wa_deleted wa_e2ee song_found
// ICONS4: download upload gd_upload gd_download gd_share gd_comment gd_access gp_backup gp_backup_done gp_memories gp_free_space gf_clean gf_transfer gm_mail gmeet_call gcal_event gtasks_done gkeep_reminder gmaps_location_share gmaps_offline gmaps_leave gplay_update gplay_installed gplay_protect gemini_reply gpay_received gyt_upload gyt_download gphone_screen emochi_reply emochi_image janitor_reply janitor_story wifi_switch incognito_tabs private_tabs waifu_reply waifu_image waifu_group moe_reply moe_image moe_video moe_voice moe_group yt_video yt_short yt_live yt_premiere yt_reply yt_heart yt_post yt_milestone rd_upvote rd_trending li_profile_view li_job ai_research ai_image ai_video ai_task ai_code bt_earbuds bt_overear bt_speaker bt_car
function avatar(p, x, y, r, col) {
    p.circ(x, y, r, col, 1); p.circ(x, y - r * 0.22, r * 0.34, 0xFFFFFF, 0.92); p.clipC(x, y, r); p.circ(x, y + r * 0.78, r * 0.62, 0xFFFFFF, 0.92); p.back();
}
/** a story ring: its colours flow smoothly into each other (no bands) and keep turning, with a soft shine running round it */
function gradRing(p, x, y, r, w, t, cols) {
    let rot = t * 90, sh = (t * 140) * PI / 180;
    p.arcG(x, y, r, 0, 360, w, cols, rot, 1);
    p.glow(x + cos(sh) * r, y + sin(sh) * r, w * 1.7, 0xFFFFFF, 0.38);
}
function paperPlane(p, x, y, s, ang, col, a) {
    p.rot(x, y, ang);
    p.poly([x + s * 0.42, y, x - s * 0.36, y - s * 0.3, x - s * 0.18, y, x - s * 0.36, y + s * 0.3], col, a);
    p.poly([x + s * 0.42, y, x - s * 0.18, y, x - s * 0.24, y + s * 0.14], 0x000000, a * 0.25);
    p.back();
}
function megaphone(p, x, y, s, t, col) {
    p.poly([x - s * 0.3, y - s * 0.1, x + s * 0.14, y - s * 0.3, x + s * 0.14, y + s * 0.3, x - s * 0.3, y + s * 0.1], col, 1);
    p.rrect(x - s * 0.4, y - s * 0.1, s * 0.12, s * 0.2, s * 0.03, col, 1); p.rrect(x - s * 0.26, y + s * 0.08, s * 0.08, s * 0.2, s * 0.03, col, 0.8);
    for (let i = 0; i < 2; i++) { let k = frac(t * 1.1 + i * 0.5); p.arc(x + s * 0.16, y, s * (0.12 + k * 0.22), -40, 80, s * 0.05, col, 1 - k); }
}
function waveBars(p, x, y, w, h, n, t, speed, col) {
    for (let i = 0; i < n; i++) { let hh = h * (0.2 + 0.8 * abs(sin(t * speed + i * 0.9 + sin(i * 2.3)))); let bx = x - w / 2 + w * (i + 0.5) / n; p.line(bx, y - hh / 2, bx, y + hh / 2, w / n * 0.55, col, 1); }
}
function flame(p, x, y, s, t, c1, c2, a) {
    let f = 1 + 0.08 * sin(t * 13) + 0.05 * sin(t * 29), sw = sin(t * 7) * s * 0.04;
    p.poly([x + sw, y - s * 0.46 * f, x + s * 0.26, y - s * 0.02, x + s * 0.22, y + s * 0.26, x, y + s * 0.36, x - s * 0.22, y + s * 0.26, x - s * 0.26, y - s * 0.02, x - s * 0.08, y - s * 0.16], c1, a);
    p.poly([x + sw * 0.5, y - s * 0.12 * f, x + s * 0.13, y + s * 0.12, x, y + s * 0.3, x - s * 0.13, y + s * 0.12], c2, a);
}
function snapSquare(p, x, y, s, filled, col, a) {
    if (filled) p.rrect(x - s * 0.22, y - s * 0.22, s * 0.44, s * 0.44, s * 0.06, col, a); else p.rrectS(x - s * 0.2, y - s * 0.2, s * 0.4, s * 0.4, s * 0.05, s * 0.07, col, a);
}
function snapArrow(p, x, y, s, col, a) {
    p.polyline([x - s * 0.24, y - s * 0.24, x + s * 0.26, y, x - s * 0.24, y + s * 0.24, x - s * 0.12, y, x - s * 0.24, y - s * 0.24], s * 0.07, col, a);
}
function squircle(p, x, y, s, round, col, a) { p.rrect(x - s / 2, y - s / 2, s, s, s * (0.22 + 0.28 * round), col, a); }
function tgStar(p, x, y, r, rot, col, a) {
    let pts = new Array(20).fill(0);
    for (let i = 0; i < 10; i++) { let an = rot - PI / 2 + i * PI / 5, rr = i % 2 == 0 ? r : r * 0.45; pts[i * 2] = x + cos(an) * rr; pts[i * 2 + 1] = y + sin(an) * rr; }
    p.poly(pts, col, a);
}

/** WhatsApp's read ticks (two checks) and its phone handset */
function waTicks(p, x, y, s, col, a) {
    p.polyline([x - s * 0.22, y, x - s * 0.12, y + s * 0.1, x + s * 0.06, y - s * 0.1], s * 0.07, col, a);
    p.polyline([x - s * 0.02, y + s * 0.06, x + s * 0.02, y + s * 0.1, x + s * 0.2, y - s * 0.1], s * 0.07, col, a);
}
function waPhone(p, x, y, s, col, a) {
    p.arc(x, y, s * 0.24, 200, 140, s * 0.13, col, a); p.circ(x + cos(3.49) * s * 0.24, y + sin(3.49) * s * 0.24, s * 0.1, col, a); p.circ(x + cos(5.93) * s * 0.24, y + sin(5.93) * s * 0.24, s * 0.1, col, a);
}

function icon2(p, id, x, y, s, t) {
    let IGRING = [0xFEDA75, 0xFA7E1E, 0xD62976, 0x962FBF, 0x4F5BD5];
    let IGP = 0xE1306C, IGO = 0xF77737, IGV = 0x833AB4, IGY = 0xFCAF45, SCY = 0xFFFC00, SCR = 0xF23C57, SCV = 0xA05DCD, SCB = 0x0EADFF, DCB = 0x5865F2, DCG = 0x23A55A, DCR = 0xF23F43, DCP = 0xEB459E, TGB = 0x2AABEE, TGS = 0xFFC83D, MSV = 0xA033FF, MSB = 0x0099FF;
    let WAG = 0x25D366, WAD = 0x128C7E, WAT = 0x075E54, WAL = 0xDCF8C6, WAB = 0x53BDEB, WAR = 0xFF453A;
    switch (id) {
        // ---------- Instagram ----------
        case 145: { gradRing(p, x, y, s * 0.38, s * 0.075, t, IGRING); avatar(p, x, y, s * 0.29, 0x8E8E93); break; }
        case 146: { gradRing(p, x, y, s * 0.38, s * 0.075, t, [0x7BE495, 0x1EBE5D, 0x0F9D58, 0x34C759]); avatar(p, x, y, s * 0.29, 0x8E8E93); let k = 0.8 + 0.2 * sin(t * 4); p.circ(x + s * 0.28, y + s * 0.28, s * 0.13, 0x1EBE5D, 1); tgStar(p, x + s * 0.28, y + s * 0.28, s * 0.09 * k, t, 0xFFFFFF, 1); break; }
        case 147: { p.rrect(x - s * 0.22, y - s * 0.38, s * 0.44, s * 0.7, s * 0.08, IGV, 1); p.rrect(x - s * 0.22, y - s * 0.38, s * 0.44 * frac(t * 0.3), s * 0.035, s * 0.02, 0xFFFFFF, 0.9); let k = frac(t * 0.7); heart(p, x + s * 0.08 + sin(k * 5) * s * 0.04, y + s * 0.24 - k * s * 0.4, s * 0.2 * (0.6 + k * 0.6), IGP, 1 - k * 0.8); break; }
        case 148: { let sw = frac(t * 0.5), dy = sw < 0.2 ? -sw / 0.2 * s * 0.7 : 0; p.clipC(x, y, s * 0.42); for (let i = 0; i < 2; i++) { let yy = y + dy + i * s * 0.7; p.rrect(x - s * 0.24, yy - s * 0.34, s * 0.48, s * 0.68, s * 0.08, i == 0 ? IGP : IGV, 1); p.poly([x - s * 0.07, yy - s * 0.1, x + s * 0.12, yy, x - s * 0.07, yy + s * 0.1], 0xFFFFFF, 1); } p.back(); break; }
        case 149: { for (let i = 0; i < 9; i++) { let k = clamp(frac(t * 0.4) * 3 - i * 0.12, 0, 1), cx = x - s * 0.26 + (i % 3) * s * 0.26, cy = y - s * 0.26 + fl(i / 3) * s * 0.26, sz = s * 0.22 * (k < 1 ? k : 1); p.rrect(cx - sz / 2, cy - sz / 2, sz, sz, s * 0.03, i % 3 == 0 ? IGP : i % 3 == 1 ? IGO : IGV, 1); } break; }
        case 150: { let k = frac(t * 0.4), off = (k < 0.3 ? k / 0.3 : 1) * s * 0.5; p.clipC(x, y - s * 0.06, s * 0.36); for (let i = 0; i < 3; i++) p.rrect(x - s * 0.24 + i * s * 0.5 - off, y - s * 0.34, s * 0.48, s * 0.48, s * 0.05, i == 0 ? IGO : i == 1 ? IGP : IGV, 1); p.back(); for (let i = 0; i < 3; i++) p.circ(x - s * 0.08 + i * s * 0.08, y + s * 0.32, s * 0.03, 0x0095F6, (i == 0 && k < 0.3) || (i == 1 && k >= 0.3) ? 1 : 0.35); break; }
        case 151: { p.rrect(x - s * 0.36, y - s * 0.36, s * 0.72, s * 0.72, s * 0.06, 0x3A3A3C, 1); let k = frac(t * 0.8), sc = k < 0.15 ? k / 0.15 * 1.25 : k < 0.3 ? 1.25 - (k - 0.15) * 1.6 : 1; heart(p, x, y, s * 0.44 * sc, 0xFFFFFF, k < 0.75 ? 1 : (1 - k) * 4); break; }
        case 152: { bubble(p, x - s * 0.04, y - s * 0.06, s * 0.7, s * 0.42, 0x3A3A3C, 1); p.line(x - s * 0.26, y - s * 0.1, x + s * 0.12, y - s * 0.1, s * 0.04, 0xFFFFFF, 0.7); p.line(x - s * 0.26, y + s * 0.02, x + s * 0.02, y + s * 0.02, s * 0.04, 0xFFFFFF, 0.7); let k = frac(t * 0.8), sc = k < 0.2 ? k * 5 : 1; heart(p, x + s * 0.28, y + s * 0.2, s * 0.22 * sc, IGP, 1); break; }
        case 153: { let k = 0.85 + 0.15 * abs(sin(t * 3)); gradRing(p, x, y - s * 0.06, s * 0.32, s * 0.065, t, IGRING); avatar(p, x, y - s * 0.06, s * 0.24, 0x8E8E93); p.rrect(x - s * 0.17 * k, y + s * 0.2, s * 0.34 * k, s * 0.15, s * 0.04, IGP, 1); p.line(x - s * 0.09, y + s * 0.275, x + s * 0.09, y + s * 0.275, s * 0.04, 0xFFFFFF, 0.9); break; }
        case 154: { let k = frac(t * 0.6); paperPlane(p, x - s * 0.2 + k * s * 0.4, y + s * 0.15 - k * s * 0.3, s * 0.6, -25, 0xFFFFFF, sin(k * PI) * 1.3); for (let i = 0; i < 3; i++) p.circ(x - s * 0.3 + k * s * 0.4 - i * s * 0.08, y + s * 0.22 - k * s * 0.3 + i * s * 0.05, s * 0.02, 0xFFFFFF, sin(k * PI) * (0.6 - i * 0.18)); break; }
        case 155: { let k = frac(t * 0.5); bubble(p, x, y - s * 0.04, s * 0.7, s * 0.42, 0x3A3A3C, 1 - k); for (let i = 0; i < 12; i++) { let an = hash(i) * 6.28, d = k * s * 0.4; p.circ(x + cos(an) * (s * 0.2 * hash(i * 3) + d), y - s * 0.04 + sin(an) * s * 0.1 - k * s * 0.25, s * 0.025, 0xFFFFFF, k * (1 - k) * 3); } p.arc(x, y + s * 0.34, s * 0.07, 200, 140, s * 0.04, 0xFFFFFF, 0.6); break; }
        case 156: { avatar(p, x, y + s * 0.14, s * 0.24, 0x8E8E93); let b = sin(t * 2.2) * s * 0.03; p.rrect(x - s * 0.34, y - s * 0.4 + b, s * 0.68, s * 0.24, s * 0.12, 0x3A3A3C, 1); p.circ(x - s * 0.04, y - s * 0.12 + b, s * 0.04, 0x3A3A3C, 1); p.circ(x - s * 0.08, y - s * 0.06 + b, s * 0.025, 0x3A3A3C, 1); p.line(x - s * 0.22, y - s * 0.28 + b, x + s * 0.22 * (0.4 + 0.6 * clamp(frac(t * 0.5) * 2, 0, 1)), y - s * 0.28 + b, s * 0.04, 0xFFFFFF, 0.9); break; }
        case 157: { megaphone(p, x, y, s, t, IGV); break; }
        case 158: { let k = 0.5 + 0.5 * sin(t * 2); avatar(p, x - s * 0.08 - k * s * 0.08, y, s * 0.2, IGP); avatar(p, x + s * 0.08 + k * s * 0.08, y, s * 0.2, IGO); p.circ(x, y + s * 0.3, s * 0.06, 0xFFFFFF, 1 - k); p.line(x - s * 0.04, y + s * 0.3, x + s * 0.04, y + s * 0.3, s * 0.025, IGV, 1 - k); p.line(x, y + s * 0.26, x, y + s * 0.34, s * 0.025, IGV, 1 - k); break; }
        case 159: { p.rrect(x - s * 0.36, y - s * 0.36, s * 0.72, s * 0.72, s * 0.06, 0x3A3A3C, 1); let k = clamp(frac(t * 0.6) * 3, 0, 1); p.poly([x - s * 0.04, y - s * 0.02, x + s * 0.04, y - s * 0.12, x + s * 0.12, y - s * 0.02], 0x000000, k * 0.8); p.rrect(x - s * 0.22, y - s * 0.02, s * 0.44 * k, s * 0.14, s * 0.04, 0x000000, k * 0.8); avatar(p, x - s * 0.18, y + s * 0.2, s * 0.08, 0xFFFFFF); break; }
        case 160: { p.rrect(x - s * 0.22, y - s * 0.38, s * 0.44, s * 0.7, s * 0.08, IGO, 1); p.rot(x, y, sin(t * 3) * 12); p.rrect(x - s * 0.24, y - s * 0.08, s * 0.48, s * 0.2, s * 0.05, 0xFFFFFF, 1); p.ring(x - s * 0.13, y + s * 0.02, s * 0.04, s * 0.025, IGV, 1); p.line(x - s * 0.04, y + s * 0.02, x + s * 0.16, y + s * 0.02, s * 0.04, IGV, 1); p.back(); break; }
        case 161: { avatar(p, x - s * 0.06, y, s * 0.26, 0x8E8E93); p.circ(x + s * 0.24, y + s * 0.2, s * 0.14, 0x1C1C1E, 1); clockF(p, x + s * 0.24, y + s * 0.2, s * 0.11, t * 0.6, t * 4, 0xFFFFFF); break; }
        case 162: { let k = frac(t * 0.5), sw = k < 0.5 ? 0 : 1, m = clamp(abs(k - 0.5) * 8, 0, 1); p.rrect(x - s * 0.36, y - s * 0.3, s * 0.34 * m + s * 0.02, s * 0.6, s * 0.06, sw == 0 ? IGP : IGV, 1); p.rrect(x + s * 0.02, y - s * 0.3, s * 0.34 * m + s * 0.02, s * 0.6, s * 0.06, sw == 0 ? IGV : IGP, 1); arrowHead(p, x, y, 0, s * 0.1 * (1 - m), 0xFFFFFF, 1); break; }
        case 163: { gradRing(p, x, y, s * 0.34, s * 0.055, t, [0xFEDA75, 0xD62976, 0x962FBF, 0xFA7E1E]); p.circ(x, y, s * 0.28, 0x3A3A3C, 1); p.rot(x, y, t * 45); tgStar(p, x, y, s * 0.16, 0, IGY, 1); p.back(); sparkle(p, x, y, s * 1.1, t, 3, 0xFFFFFF); break; }
        case 164: { let k = sin(t * 2) * 0.5 + 0.5; p.rrect(x - s * 0.34, y - s * 0.18, s * 0.68, s * 0.44, s * 0.06, 0x3A3A3C, 1); p.poly([x - s * 0.34, y - s * 0.16, x, y + s * 0.06, x + s * 0.34, y - s * 0.16], 0x8E8E93, 1); p.circ(x + s * 0.28, y - s * 0.22 - k * s * 0.05, s * 0.13, 0x0095F6, 1); p.line(x + s * 0.28, y - s * 0.28 - k * s * 0.05, x + s * 0.28, y - s * 0.2 - k * s * 0.05, s * 0.035, 0xFFFFFF, 1); p.circ(x + s * 0.28, y - s * 0.15 - k * s * 0.05, s * 0.02, 0xFFFFFF, 1); break; }
        case 165: { p.rot(x, y, t * 120); p.ring(x, y, s * 0.32, s * 0.07, 0xFFFFFF, 0.25); p.arc(x, y, s * 0.32, 0, 90, s * 0.07, IGP, 1); p.back(); p.circ(x - s * 0.05, y + s * 0.07, s * 0.07, 0xFFFFFF, 1); p.line(x + s * 0.01, y + s * 0.07, x + s * 0.01, y - s * 0.14, s * 0.035, 0xFFFFFF, 1); p.line(x + s * 0.01, y - s * 0.14, x + s * 0.1, y - s * 0.09, s * 0.035, 0xFFFFFF, 1); break; }
        case 166: { let k = frac(t * 0.7), fl1 = k < 0.1 ? 1 - k * 10 : 0; p.rrect(x - s * 0.22, y - s * 0.38, s * 0.44, s * 0.7, s * 0.08, IGV, 0.6); for (let i = 0; i < 4; i++) { let sx = i % 2 == 0 ? -1 : 1, sy = i < 2 ? -1 : 1, cx = x + sx * s * 0.2, cy = y - s * 0.03 + sy * s * 0.33; p.line(cx, cy, cx - sx * s * 0.1, cy, s * 0.05, 0xFFFFFF, 1); p.line(cx, cy, cx, cy - sy * s * 0.1, s * 0.05, 0xFFFFFF, 1); } p.rrect(x - s * 0.22, y - s * 0.38, s * 0.44, s * 0.7, s * 0.08, 0xFFFFFF, fl1); break; }
        // ---------- Snapchat ----------
        case 167: { let k = frac(t * 0.9), sc = k < 0.2 ? 0.5 + k * 3 : 1.1 - min(0.1, (k - 0.2)); snapSquare(p, x, y, s * sc, true, SCR, 1); break; }
        case 168: { let k = frac(t * 0.9), sc = k < 0.2 ? 0.5 + k * 3 : 1.1 - min(0.1, (k - 0.2)); snapSquare(p, x, y, s * sc, true, SCV, 1); waveBars(p, x, y, s * 0.24, s * 0.2, 3, t, 7, 0xFFFFFF); break; }
        case 169: { snapSquare(p, x, y, s, true, SCB, 1); for (let i = 0; i < 3; i++) p.circ(x - s * 0.1 + i * s * 0.1, y - abs(sin(t * 6 - i * 0.6)) * s * 0.04, s * 0.03, 0xFFFFFF, 1); break; }
        case 170: { let k = clamp(frac(t * 0.6) * 2.5, 0, 1); snapArrow(p, x + (1 - k) * -s * 0.15, y, s, SCR, 0.3 + 0.7 * k); break; }
        case 171: { let k = frac(t * 0.8); snapArrow(p, x - s * 0.1, y, s * 0.8, SCR, 1); snapArrow(p, x + s * 0.1 + k * s * 0.05, y, s * 0.8, SCR, 0.4 + 0.6 * (1 - k)); break; }
        case 172: { let an = t * 4; p.arc(x, y, s * 0.26, an * 57.3, 280, s * 0.07, SCV, 1); arrowHead(p, x + cos(an) * s * 0.26, y + sin(an) * s * 0.26, an - PI / 2, s * 0.1, SCV, 1); break; }
        case 173: { flame(p, x - s * 0.08, y, s * 0.8, t, 0xFF6A00, 0xFFD60A, 1); for (let i = 0; i < 3; i++) { let k = frac(t * 1.3 + i / 3); p.circ(x - s * 0.08 + sin(i * 3 + t) * s * 0.1, y - s * 0.3 - k * s * 0.15, s * 0.02, 0xFFD60A, 1 - k); } p.rrect(x + s * 0.14, y + s * 0.06, s * 0.24, s * 0.22, s * 0.06, 0x3A3A3C, 1); p.line(x + s * 0.2, y + s * 0.17, x + s * 0.32, y + s * 0.17, s * 0.04, 0xFFFFFF, 1); p.line(x + s * 0.26, y + s * 0.11, x + s * 0.26, y + s * 0.23, s * 0.04, 0xFFFFFF, 1); break; }
        case 174: { let dim = 0.45 + 0.35 * abs(sin(t * 1.5)); flame(p, x - s * 0.14, y + s * 0.02, s * 0.7, t, 0xFF6A00, 0xFFD60A, dim); let k = frac(t * 0.4), fl2 = k > 0.88 ? (k - 0.88) / 0.12 * 180 : 0; p.rot(x + s * 0.22, y, fl2); p.polyline([x + s * 0.1, y - s * 0.22, x + s * 0.34, y - s * 0.22, x + s * 0.22, y, x + s * 0.34, y + s * 0.22, x + s * 0.1, y + s * 0.22, x + s * 0.22, y, x + s * 0.1, y - s * 0.22], s * 0.03, 0xFFFFFF, 0.9); p.poly([x + s * 0.13 + s * 0.09 * min(1, k / 0.88), y - s * 0.19 + s * 0.17 * min(1, k / 0.88), x + s * 0.31 - s * 0.09 * min(1, k / 0.88), y - s * 0.19 + s * 0.17 * min(1, k / 0.88), x + s * 0.22, y - s * 0.01], 0xFFD60A, 1); p.back(); break; }
        case 175: { p.rrect(x - s * 0.4, y - s * 0.32, s * 0.8, s * 0.64, s * 0.08, 0x86C5DA, 1); p.line(x - s * 0.4, y + s * 0.05, x + s * 0.4, y - s * 0.12, s * 0.05, 0xFFFFFF, 0.6); p.line(x - s * 0.05, y - s * 0.32, x + s * 0.12, y + s * 0.32, s * 0.05, 0xFFFFFF, 0.6); for (let i = 0; i < 3; i++) { let cx = x - s * 0.2 + i * s * 0.2, cy = y - s * 0.12 + (i % 2) * s * 0.22, k = frac(t * 0.8 + i / 3); p.ring(cx, cy, s * (0.04 + k * 0.12), s * 0.025, SCY, 1 - k); p.circ(cx, cy, s * 0.07, SCY, 1); p.circ(cx, cy - s * 0.01, s * 0.035, 0x1C1C1E, 0.8); } break; }
        case 176: { let an = sin(t * 1.6) * 0.5; p.poly([x + sin(an) * s * 0.05, y - s * 0.44, x - s * 0.34 + sin(an) * s * 0.5, y + s * 0.34, x + s * 0.34 + sin(an) * s * 0.5, y + s * 0.34], 0xFFFFFF, 0.25); p.circ(x, y - s * 0.4, s * 0.08, SCY, 1); p.rrect(x - s * 0.36 + sin(an) * s * 0.5, y + s * 0.3, s * 0.72, s * 0.08, s * 0.04, SCY, 0.6); break; }
        case 177: { gradRing(p, x, y, s * 0.36, s * 0.075, t, [0xD66BFF, 0xA05DCD, 0x7B4BFF, 0x0EADFF]); avatar(p, x, y, s * 0.27, SCY); break; }
        case 178: { for (let i = 0; i < 3; i++) { let b = sin(t * 3 + i) * s * 0.02; p.ring(x - s * 0.24 + i * s * 0.24, y + b, s * 0.16, s * 0.04, SCV, 1); avatar(p, x - s * 0.24 + i * s * 0.24, y + b, s * 0.12, i == 1 ? SCY : 0x8E8E93); } break; }
        case 179: { let k = 0.5 + 0.5 * sin(t * 3); p.rrect(x - s * 0.28, y - s * 0.24, s * 0.56, s * 0.46, s * 0.18, 0x0FADFF, 1); p.circ(x - s * 0.11, y - s * 0.02, s * 0.06, 0xFFFFFF, 1); p.circ(x + s * 0.11, y - s * 0.02, s * 0.06, 0xFFFFFF, 1); p.rrect(x - s * 0.11, y + s * 0.08, s * 0.22, s * 0.04 * (0.5 + k), s * 0.02, 0xFFFFFF, 1); p.line(x, y - s * 0.24, x, y - s * 0.34, s * 0.035, 0x0FADFF, 1); star4(p, x, y - s * 0.38, s * 0.07 * (0.7 + 0.3 * k), SCY, 1); break; }
        case 180: { let sh = sin(t * 30) * s * 0.02 * clamp(1 - frac(t * 0.7) * 3, 0, 1); p.rrect(x - s * 0.3 + sh, y - s * 0.2, s * 0.44, s * 0.4, s * 0.08, SCY, 1); p.poly([x + s * 0.12 + sh, y - s * 0.06, x + s * 0.32 + sh, y - s * 0.18, x + s * 0.32 + sh, y + s * 0.18, x + s * 0.12 + sh, y + s * 0.06], SCY, 1); p.circ(x - s * 0.08 + sh, y, s * 0.09, 0x1C1C1E, 1); for (let i = 0; i < 2; i++) { let k = frac(t * 1.2 + i * 0.5); p.ring(x - s * 0.08, y, s * (0.3 + k * 0.15), s * 0.025, SCY, (1 - k) * 0.6); } break; }
        case 181: { for (let i = 2; i >= 0; i--) { let k = frac(t * 0.35), off = i == 0 ? -k * s * 0.6 : 0; p.rot(x, y, (i - 1) * 8); p.rrect(x - s * 0.24 + i * s * 0.05 + off, y - s * 0.3, s * 0.48, s * 0.6, s * 0.06, i == 0 ? 0xFF453A : i == 1 ? 0xFF9F0A : 0xFFD60A, i == 0 ? 1 - k : 1); p.back(); } break; }
        case 182: { let v = fl(1200 + t * 37); p.rrect(x - s * 0.38, y - s * 0.16, s * 0.76, s * 0.32, s * 0.16, SCY, 1); for (let i = 0; i < 4; i++) { let dg = fl(v / (i == 0 ? 1000 : i == 1 ? 100 : i == 2 ? 10 : 1)) % 10, roll = frac(t * (i == 3 ? 37 : 3.7)); p.rrect(x - s * 0.26 + i * s * 0.14, y - s * 0.08, s * 0.1, s * 0.16, s * 0.02, 0x1C1C1E, 1); p.rrect(x - s * 0.24 + i * s * 0.14, y - s * 0.06 + (i == 3 ? roll * s * 0.04 : 0), s * 0.06, s * 0.1 * (0.3 + 0.07 * dg), s * 0.01, 0xFFFFFF, 0.85); } break; }
        case 183: { p.circ(x, y + s * 0.04, s * 0.24, 0xFFD5B4, 1); p.circ(x - s * 0.08, y, s * 0.03, 0x1C1C1E, 1); p.circ(x + s * 0.08, y, s * 0.03, 0x1C1C1E, 1); let k = 0.5 + 0.5 * sin(t * 3); p.poly([x - s * 0.24, y - s * 0.1, x - s * 0.34, y - s * 0.4 - k * s * 0.04, x - s * 0.1, y - s * 0.2], 0x8B5E3C, 1); p.poly([x + s * 0.24, y - s * 0.1, x + s * 0.34, y - s * 0.4 - k * s * 0.04, x + s * 0.1, y - s * 0.2], 0x8B5E3C, 1); p.circ(x, y + s * 0.1, s * 0.05, 0x1C1C1E, 1); sparkle(p, x, y, s * 1.2, t, 4, SCY); break; }
        case 184: { p.circ(x, y - s * 0.02, s * 0.26, 0xFFD5B4, 1); p.arc(x, y - s * 0.02, s * 0.26, 180, 180, s * 0.1, 0x5A3A22, 1); let bl = frac(t * 0.5) < 0.08 ? 0.2 : 1; p.rrect(x - s * 0.11, y - s * 0.04, s * 0.05, s * 0.07 * bl, s * 0.02, 0x1C1C1E, 1); p.rrect(x + s * 0.06, y - s * 0.04, s * 0.05, s * 0.07 * bl, s * 0.02, 0x1C1C1E, 1); p.arc(x, y + s * 0.06, s * 0.08, 20, 140, s * 0.035, 0x1C1C1E, 1); p.rrect(x - s * 0.16, y + s * 0.26, s * 0.32, s * 0.14, s * 0.07, SCB, 1); for (let i = 0; i < 3; i++) p.circ(x - s * 0.07 + i * s * 0.07, y + s * 0.33, s * 0.018, 0xFFFFFF, 0.4 + 0.6 * abs(sin(t * 5 - i))); break; }
        case 185: { avatar(p, x - s * 0.08, y, s * 0.26, SCY); let k = clamp(frac(t * 0.7) * 3, 0, 1); p.circ(x + s * 0.24, y + s * 0.2, s * 0.13 * k, SCY, 1); p.line(x + s * 0.18, y + s * 0.2, x + s * 0.3, y + s * 0.2, s * 0.04, 0x1C1C1E, k); p.line(x + s * 0.24, y + s * 0.14, x + s * 0.24, y + s * 0.26, s * 0.04, 0x1C1C1E, k); break; }
        // ---------- Discord ----------
        case 186: { let k = 0.5 + 0.5 * sin(t * 2.2); for (let i = 0; i < 3; i++) squircle(p, x, y - s * 0.28 + i * s * 0.28, s * 0.22, i == 1 ? k : 1, i == 1 ? DCB : 0x4E5058, 1); p.rrect(x - s * 0.4, y - s * 0.06, s * 0.05, s * 0.12 + k * s * 0.08, s * 0.025, 0xFFFFFF, 1); p.circ(x + s * 0.1, y + s * 0.2, s * 0.05, DCR, 1); break; }
        case 187: { avatar(p, x - s * 0.04, y, s * 0.28, DCB); p.circ(x + s * 0.2, y + s * 0.2, s * 0.11, 0x1E1F22, 1); p.circ(x + s * 0.2, y + s * 0.2, s * 0.07, DCG, 1); let k = frac(t * 0.8), sc = k < 0.2 ? k * 5 : 1; p.circ(x + s * 0.22, y - s * 0.22, s * 0.1 * sc, DCR, 1); break; }
        case 188: { let k = frac(t * 0.8), sc = k < 0.2 ? 0.6 + k * 3 : 1.2 - min(0.2, (k - 0.2)); p.rrect(x - s * 0.36, y - s * 0.18, s * 0.72, s * 0.36, s * 0.08, 0xFAA61A, 0.2); p.rrect(x - s * 0.38, y - s * 0.18, s * 0.05, s * 0.36, s * 0.02, 0xFAA61A, 1); p.ring(x - s * 0.06, y, s * 0.08, s * 0.04, 0xFFFFFF, 1); p.arc(x - s * 0.06, y, s * 0.17, 0, 300, s * 0.045, 0xFFFFFF, 1); p.circ(x + s * 0.24, y - s * 0.14, s * 0.1 * sc, DCR, 1); break; }
        case 189: { megaphone(p, x - s * 0.06, y, s * 0.9, t, DCB); for (let i = 0; i < 4; i++) { let k = frac(t * 0.9 + i / 4), an = -0.8 + i * 0.5; p.circ(x + cos(an) * s * (0.2 + k * 0.3), y + sin(an) * s * (0.2 + k * 0.3), s * 0.035, DCR, 1 - k); } break; }
        case 190: { let sp = abs(sin(t * 5)) * abs(sin(t * 1.3)); p.ring(x, y, s * 0.36, s * 0.06, DCG, 0.4 + 0.6 * sp); avatar(p, x, y, s * 0.29, DCB); p.circ(x + s * 0.24, y + s * 0.24, s * 0.1, 0x1E1F22, 1); p.poly([x + s * 0.18, y + s * 0.21, x + s * 0.22, y + s * 0.21, x + s * 0.27, y + s * 0.17, x + s * 0.27, y + s * 0.31, x + s * 0.22, y + s * 0.27, x + s * 0.18, y + s * 0.27], 0xFFFFFF, 1); break; }
        case 191: { let k = clamp(frac(t * 0.6) * 1.6, 0, 1); p.ring(x, y, s * 0.36 * (1 - k * 0.3), s * 0.05, 0x4E5058, 1 - k); avatar(p, x + k * s * 0.08, y, s * 0.28 * (1 - k * 0.3), 0x4E5058); p.line(x + s * 0.12, y + s * 0.3, x + s * 0.12 + k * s * 0.24, y + s * 0.3, s * 0.05, DCR, 1); arrowHead(p, x + s * 0.16 + k * s * 0.24, y + s * 0.3, 0, s * 0.07, DCR, k); break; }
        case 192: { p.rrect(x - s * 0.4, y + s * 0.1, s * 0.8, s * 0.12, s * 0.03, DCB, 1); p.rrect(x - s * 0.05, y - s * 0.32, s * 0.1, s * 0.2, s * 0.05, 0xFFFFFF, 1); p.line(x, y - s * 0.12, x, y + s * 0.1, s * 0.03, 0xFFFFFF, 1); let sp = abs(sin(t * 4)); p.arc(x, y - s * 0.24, s * 0.14, -40, 80, s * 0.03, DCG, sp); p.arc(x, y - s * 0.24, s * 0.14, 140, 80, s * 0.03, DCG, sp); for (let i = 0; i < 6; i++) p.circ(x - s * 0.32 + i * s * 0.13, y + s * 0.32 + (i % 2) * s * 0.04 - abs(sin(t * 3 + i)) * s * 0.02, s * 0.04, 0x80848E, 1); break; }
        case 193: { p.rrect(x - s * 0.38, y - s * 0.28, s * 0.76, s * 0.48, s * 0.05, 0x2B2D31, 1); p.rrect(x - s * 0.34, y - s * 0.24, s * 0.68, s * 0.4, s * 0.03, DCB, 0.5 + 0.2 * sin(t * 2)); p.rrect(x - s * 0.3, y - s * 0.2, s * 0.24, s * 0.1, s * 0.04, DCR, 1); p.circ(x - s * 0.25, y - s * 0.15, s * 0.02, 0xFFFFFF, 0.5 + 0.5 * sin(t * 6)); p.rrect(x - s * 0.1, y + s * 0.26, s * 0.2, s * 0.06, s * 0.02, 0x2B2D31, 1); break; }
        case 194: { p.rrect(x - s * 0.34, y - s * 0.28, s * 0.68, s * 0.62, s * 0.08, 0x2B2D31, 1); p.rrect(x - s * 0.34, y - s * 0.28, s * 0.68, s * 0.18, s * 0.08, DCB, 1); let k = 0.8 + 0.2 * sin(t * 3); tgStar(p, x, y + s * 0.1, s * 0.15 * k, t * 0.5, 0xFEE75C, 1); break; }
        case 195: { let k = frac(t * 0.6); avatar(p, x - s * 0.1, y, s * 0.26, DCB); p.rot(x + s * 0.24, y + s * 0.06, sin(k * PI * 4) * 25 * (1 - k)); p.circ(x + s * 0.24, y - s * 0.04, s * 0.07, 0xFEE75C, 1); p.rrect(x + s * 0.2, y - s * 0.04, s * 0.08, s * 0.14, s * 0.04, 0xFEE75C, 1); p.back(); break; }
        case 196: { let k = frac(t * 0.8), sc = k < 0.25 ? 0.4 + k * 3 : 1.15 - min(0.15, (k - 0.25) * 0.6); p.rrect(x - s * 0.36, y - s * 0.16, s * 0.72, s * 0.32, s * 0.12, DCB, 0.35); p.rrectS(x - s * 0.36, y - s * 0.16, s * 0.72, s * 0.32, s * 0.12, s * 0.03, DCB, 1); p.circ(x - s * 0.12, y, s * 0.1 * sc, 0xFEE75C, 1); p.circ(x - s * 0.15, y - s * 0.02, s * 0.015 * sc, 0x1C1C1E, 1); p.circ(x - s * 0.09, y - s * 0.02, s * 0.015 * sc, 0x1C1C1E, 1); p.line(x + s * 0.06, y, x + s * 0.12, y, s * 0.035, 0xFFFFFF, 1); p.line(x + s * 0.09, y - s * 0.03, x + s * 0.09, y + s * 0.03, s * 0.035, 0xFFFFFF, k > 0.25 ? 1 : 0); p.rrect(x + s * 0.16, y - s * 0.06, s * 0.08, s * 0.12, s * 0.02, 0xFFFFFF, 1); break; }
        case 197: { p.rrect(x - s * 0.36, y - s * 0.32, s * 0.6, s * 0.14, s * 0.04, 0x4E5058, 1); let k = clamp(frac(t * 0.5) * 2, 0, 1); p.polyline([x - s * 0.28, y - s * 0.18, x - s * 0.28, y + s * 0.18 * k, x - s * 0.16, y + s * 0.18 * k], s * 0.04, 0x80848E, 1); p.rrect(x - s * 0.12, y + s * 0.12 * k, s * 0.48 * k, s * 0.14, s * 0.04, DCB, k); p.line(x - s * 0.28, y - s * 0.04, x - s * 0.16, y - s * 0.04, s * 0.04, 0x80848E, k); break; }
        case 198: { for (let i = 0; i < 3; i++) { let k = clamp(frac(t * 0.5) * 3 - i * 0.5, 0, 1), yy = y - s * 0.3 + i * s * 0.22 + (1 - k) * s * 0.06; p.rrect(x - s * 0.36, yy, s * 0.72, s * 0.18, s * 0.04, 0x2B2D31, k); p.rrect(x - s * 0.32, yy + s * 0.04, s * 0.1, s * 0.1, s * 0.02, i == 0 ? DCB : i == 1 ? DCG : DCP, k); p.line(x - s * 0.16, yy + s * 0.09, x + s * 0.28, yy + s * 0.09, s * 0.035, 0xFFFFFF, k * 0.7); } break; }
        case 199: { p.rot(x, y, sin(t * 2) * 10); p.poly([x, y - s * 0.38, x + s * 0.26, y - s * 0.12, x, y + s * 0.38, x - s * 0.26, y - s * 0.12], DCP, 1); p.poly([x, y - s * 0.38, x + s * 0.08, y - s * 0.12, x, y + s * 0.38, x - s * 0.08, y - s * 0.12], 0xFF73C6, 1); p.line(x - s * 0.26, y - s * 0.12, x + s * 0.26, y - s * 0.12, s * 0.025, 0xFFFFFF, 0.6); p.back(); sparkle(p, x, y, s * 1.2, t, 4, 0xFFFFFF); break; }
        case 200: { let k = frac(t * 0.6), lid = k < 0.3 ? 0 : min(1, (k - 0.3) * 4); p.rrect(x - s * 0.3, y - s * 0.04, s * 0.6, s * 0.38, s * 0.05, DCB, 1); p.rrect(x - s * 0.05, y - s * 0.04, s * 0.1, s * 0.38, s * 0.01, DCP, 1); p.rot(x - s * 0.34, y - s * 0.06, -lid * 25); p.rrect(x - s * 0.34, y - s * 0.16, s * 0.68, s * 0.13, s * 0.04, DCB, 1); p.back(); if (lid > 0.4) { p.rot(x, y - s * 0.3, t * 80); p.poly([x, y - s * 0.42, x + s * 0.08, y - s * 0.3, x, y - s * 0.18, x - s * 0.08, y - s * 0.3], DCP, 1); p.back(); } break; }
        case 201: { avatar(p, x - s * 0.14, y - s * 0.04, s * 0.2, DCB); p.ring(x - s * 0.14, y - s * 0.04, s * 0.25, s * 0.04, DCG, 0.5 + 0.5 * abs(sin(t * 4))); p.rrect(x + s * 0.04, y + s * 0.06, s * 0.36, s * 0.22, s * 0.11, DCG, 1); p.circ(x + s * 0.13, y + s * 0.17, s * 0.035, 0xFFFFFF, 1); p.circ(x + s * 0.3, y + s * 0.13, s * 0.025, 0xFFFFFF, frac(t * 2) < 0.5 ? 1 : 0.4); p.circ(x + s * 0.3, y + s * 0.21, s * 0.025, 0xFFFFFF, frac(t * 2) < 0.5 ? 0.4 : 1); break; }
        case 202: { p.rrect(x - s * 0.36, y - s * 0.12, s * 0.24, s * 0.24, s * 0.04, 0xFFFFFF, 1); p.poly([x - s * 0.12, y - s * 0.12, x + s * 0.06, y - s * 0.28, x + s * 0.06, y + s * 0.28, x - s * 0.12, y + s * 0.12], 0xFFFFFF, 1); for (let i = 0; i < 3; i++) { let k = frac(t * 1.2 + i / 3), an = -0.6 + i * 0.6; star4(p, x + s * 0.12 + cos(an) * k * s * 0.3, y + sin(an) * k * s * 0.3, s * 0.06 * (1 - k), i == 1 ? 0xFEE75C : DCP, 1 - k); } break; }
        case 203: { let k = frac(t * 0.7); for (let i = 0; i < 8; i++) { let an = i * PI / 4 + t * 0.5; p.line(x + cos(an) * s * 0.18, y + sin(an) * s * 0.18, x + cos(an) * s * (0.24 + k * 0.14), y + sin(an) * s * (0.24 + k * 0.14), s * 0.035, 0xFEE75C, 1 - k); } tgStar(p, x, y, s * 0.2 * (0.9 + 0.1 * sin(t * 4)), 0, 0xFEE75C, 1); break; }
        case 204: { avatar(p, x - s * 0.04, y, s * 0.28, DCB); let k = clamp(frac(t * 0.7) * 3, 0, 1); p.circ(x + s * 0.2, y + s * 0.2, s * 0.12, 0x1E1F22, 1); p.circ(x + s * 0.2, y + s * 0.2, s * 0.08 * k, DCG, 1); p.ring(x + s * 0.2, y + s * 0.2, s * (0.08 + frac(t) * 0.12), s * 0.02, DCG, 1 - frac(t)); break; }
        case 205: { p.rot(x, y, -15 + sin(t * 2) * 5); p.rrect(x - s * 0.32, y - s * 0.14, s * 0.64, s * 0.28, s * 0.14, 0xE67E22, 1); p.circ(x - s * 0.18, y, s * 0.06, 0xFFFFFF, 1); p.line(x - s * 0.06, y, x + s * 0.2, y, s * 0.05, 0xFFFFFF, 0.9); p.back(); sparkle(p, x, y, s, t, 3, 0xE67E22); break; }
        case 206: { let sh = sin(t * 18) * 6 * clamp(1 - frac(t * 0.7) * 2.5, 0, 1); avatar(p, x, y, s * 0.24, DCB); for (let i = 0; i < 2; i++) { let k = frac(t * 1.1 + i * 0.5); p.ring(x, y, s * (0.26 + k * 0.16), s * 0.035, DCG, 1 - k); } p.rot(x + s * 0.26, y - s * 0.26, sh); p.circ(x + s * 0.26, y - s * 0.26, s * 0.11, DCG, 1); p.rrect(x + s * 0.2, y - s * 0.28, s * 0.12, s * 0.05, s * 0.025, 0xFFFFFF, 1); p.back(); break; }
        // ---------- Telegram ----------
        case 207: { cloud(p, x - s * 0.04, y - s * 0.02, s * 0.86, TGB, 1); let k = frac(t * 0.6); p.line(x - s * 0.24, y, x - s * 0.24 + s * 0.4 * clamp(k * 2, 0, 1), y, s * 0.05, 0xFFFFFF, 1); p.polyline([x + s * 0.14, y + s * 0.18, x + s * 0.2, y + s * 0.24, x + s * 0.3, y + s * 0.12], s * 0.04, 0xFFFFFF, k > 0.5 ? 1 : 0.3); break; }
        case 208: { p.rrect(x - s * 0.24, y - s * 0.04, s * 0.48, s * 0.38, s * 0.07, 0x30D158, 1); p.arc(x, y - s * 0.06, s * 0.15, 180, 180, s * 0.07, 0x30D158, 1); p.line(x - s * 0.15, y - s * 0.06, x - s * 0.15, y, s * 0.07, 0x30D158, 1); p.line(x + s * 0.15, y - s * 0.06, x + s * 0.15, y, s * 0.07, 0x30D158, 1); clockF(p, x, y + s * 0.15, s * 0.1, t, t * 6, 0xFFFFFF); break; }
        case 209: { let k = frac(t * 0.25); p.circ(x, y + s * 0.06, s * 0.28, 0x3A3A3C, 1); p.arc(x, y + s * 0.06, s * 0.14, -90, 360 * (1 - k), s * 0.28, TGB, 0.95); p.ring(x, y + s * 0.06, s * 0.28, s * 0.035, 0xFFFFFF, 0.8); flame(p, x, y - s * 0.3, s * 0.26, t, 0xFF6A00, 0xFFD60A, 1); break; }
        case 210: { megaphone(p, x - s * 0.1, y - s * 0.06, s * 0.75, t, TGB); p.rrect(x - s * 0.04, y + s * 0.2, s * 0.42, s * 0.16, s * 0.08, 0x3A3A3C, 1); p.ring(x + s * 0.06, y + s * 0.28, s * 0.04, s * 0.025, 0xFFFFFF, 1); p.circ(x + s * 0.06, y + s * 0.28, s * 0.015, 0xFFFFFF, 1); let v = fl(t * 7) % 10; p.line(x + s * 0.16, y + s * 0.28, x + s * 0.2 + s * 0.012 * v, y + s * 0.28, s * 0.04, 0xFFFFFF, 0.8); break; }
        case 211: { p.circ(x, y, s * 0.38, TGB, 0.25); for (let i = 0; i < 2; i++) { let k = frac(t * 0.8 + i * 0.5); p.ring(x, y, s * (0.38 + k * 0.08), s * 0.03, TGB, 1 - k); } waveBars(p, x, y, s * 0.46, s * 0.42, 5, t, 6, 0xFFFFFF); break; }
        case 212: { p.circ(x, y, s * 0.34, 0x6D8EA6, 1); avatar(p, x, y, s * 0.28, 0x6D8EA6); p.arcG(x, y, s * 0.38, -90, 360 * frac(t * 0.3), s * 0.055, [0x2AABEE, 0x5AC8FA, 0x7B61FF], t * 90, 1); p.circ(x + cos(-PI / 2 + frac(t * 0.3) * 2 * PI) * s * 0.38, y + sin(-PI / 2 + frac(t * 0.3) * 2 * PI) * s * 0.38, s * 0.04, 0xFFFFFF, 1); break; }
        case 213: { p.rrect(x - s * 0.4, y - s * 0.16, s * 0.8, s * 0.32, s * 0.16, TGB, 1); p.circ(x - s * 0.26, y, s * 0.1, 0xFFFFFF, 1); p.poly([x - s * 0.29, y - s * 0.05, x - s * 0.21, y, x - s * 0.29, y + s * 0.05], TGB, 1); let pl = frac(t * 0.35); for (let i = 0; i < 9; i++) { let bx = x - s * 0.1 + i * s * 0.055, hh = s * (0.03 + 0.09 * abs(sin(i * 1.7 + 0.5))); p.line(bx, y - hh, bx, y + hh, s * 0.03, 0xFFFFFF, i / 9 < pl ? 1 : 0.45); } break; }
        case 214: { for (let i = 0; i < 3; i++) { let k = clamp(frac(t * 0.4) * 2, 0, 1), w = s * (i == 0 ? 0.6 : i == 1 ? 0.35 : 0.2) * k, yy = y - s * 0.24 + i * s * 0.22; p.rrect(x - s * 0.36, yy, s * 0.72, s * 0.14, s * 0.07, 0x3A3A3C, 1); p.rrect(x - s * 0.36, yy, max(s * 0.14, w), s * 0.14, s * 0.07, i == 0 ? TGB : 0x6D8EA6, 1); } break; }
        case 215: { let k = frac(t * 0.5); p.rrect(x - s * 0.36, y - s * 0.3, s * 0.72, s * 0.24, s * 0.12, k > 0.4 ? 0x30D158 : 0x3A3A3C, 1); p.rrect(x - s * 0.36, y + s * 0.04, s * 0.72, s * 0.24, s * 0.12, k > 0.4 ? 0xFF453A : 0x3A3A3C, k > 0.4 ? 0.6 : 1); if (k > 0.4) { p.polyline([x - s * 0.24, y - s * 0.18, x - s * 0.18, y - s * 0.12, x - s * 0.08, y - s * 0.24], s * 0.04, 0xFFFFFF, 1); if (k > 0.55) sparkle(p, x + s * 0.2, y - s * 0.18, s * 0.6, t, 3, 0xFFD60A); } break; }
        case 216: { p.glow(x, y, s * 0.45, TGS, 0.35 + 0.15 * sin(t * 3)); tgStar(p, x, y, s * 0.32, sin(t * 1.5) * 0.3, TGS, 1); tgStar(p, x - s * 0.06, y - s * 0.06, s * 0.12, 0, 0xFFF1C1, 0.6); sparkle(p, x, y, s * 1.2, t, 4, 0xFFF1C1); break; }
        case 217: { let k = frac(t * 0.5), lid = k < 0.3 ? 0 : min(1, (k - 0.3) * 4); p.rrect(x - s * 0.3, y - s * 0.02, s * 0.6, s * 0.36, s * 0.05, TGB, 1); p.rrect(x - s * 0.05, y - s * 0.02, s * 0.1, s * 0.36, s * 0.01, TGS, 1); p.rrect(x - s * 0.34, y - s * 0.14 - lid * s * 0.1, s * 0.68, s * 0.13, s * 0.04, TGB, 1); if (lid > 0.2) { tgStar(p, x, y - s * 0.3 - lid * s * 0.08, s * 0.12 * lid, t * 2, TGS, 1); sparkle(p, x, y - s * 0.25, s * 0.9, t, 4, TGS); } break; }
        case 218: { gradRing(p, x, y, s * 0.36, s * 0.065, t, [0x2AABEE, 0x4CD964, 0x5AC8FA]); avatar(p, x, y, s * 0.27, 0x6D8EA6); break; }
        case 219: { gradRing(p, x, y, s * 0.36, s * 0.065, t, [0xFF453A, 0xFF9F0A, 0xFF375F, 0xFFD60A]); avatar(p, x, y, s * 0.27, 0x6D8EA6); let k = 0.85 + 0.15 * abs(sin(t * 3)); p.rrect(x - s * 0.16 * k, y + s * 0.26, s * 0.32 * k, s * 0.13, s * 0.04, 0xFF453A, 1); p.circ(x - s * 0.08, y + s * 0.325, s * 0.025, 0xFFFFFF, 0.5 + 0.5 * sin(t * 6)); break; }
        case 220: { let k = frac(t * 0.6); paperPlane(p, x - s * 0.06, y, s * 0.6, -20 + sin(t * 2) * 4, TGB, 1); p.circ(x + s * 0.22, y + s * 0.2, s * 0.14, 0x1C1C1E, 1); clockF(p, x + s * 0.22, y + s * 0.2, s * 0.11, t * 0.5, t * 4, 0xFFFFFF); p.ring(x + s * 0.22, y + s * 0.2, s * (0.14 + k * 0.08), s * 0.02, TGB, 1 - k); break; }
        case 221: { let sh = sin(t * 18) * 8 * clamp(1 - frac(t * 0.6) * 2.5, 0, 1); p.rot(x, y - s * 0.3, sh); bell(p, x, y, s * 0.8, TGB, 1); p.back(); p.circ(x + s * 0.24, y - s * 0.22, s * 0.11, 0xFFFFFF, 1); clockF(p, x + s * 0.24, y - s * 0.22, s * 0.08, 1, t * 3, TGB); break; }
        case 222: { p.rrect(x - s * 0.28, y - s * 0.2, s * 0.56, s * 0.44, s * 0.12, TGB, 1); p.line(x, y - s * 0.2, x, y - s * 0.32, s * 0.04, TGB, 1); p.circ(x, y - s * 0.34, s * 0.05, 0xFFFFFF, 0.5 + 0.5 * sin(t * 5)); let bl = frac(t * 0.4) < 0.08 ? 0.15 : 1; p.rrect(x - s * 0.15, y - s * 0.06, s * 0.08, s * 0.12 * bl, s * 0.04, 0xFFFFFF, 1); p.rrect(x + s * 0.07, y - s * 0.06, s * 0.08, s * 0.12 * bl, s * 0.04, 0xFFFFFF, 1); p.rrect(x - s * 0.36, y - s * 0.04, s * 0.08, s * 0.12, s * 0.03, TGB, 1); p.rrect(x + s * 0.28, y - s * 0.04, s * 0.08, s * 0.12, s * 0.03, TGB, 1); break; }
        case 223: { p.rrect(x - s * 0.3, y - s * 0.38, s * 0.6, s * 0.76, s * 0.08, 0x2C2C2E, 1); for (let i = 0; i < 4; i++) { let k = clamp(frac(t * 0.5) * 3 - i * 0.25, 0, 1), cx = x - s * 0.12 + (i % 2) * s * 0.24, cy = y - s * 0.14 + fl(i / 2) * s * 0.26; squircle(p, cx, cy, s * 0.18 * k, 0.3, i == 0 ? TGB : i == 1 ? 0x30D158 : i == 2 ? 0xFF9F0A : 0xBF5AF2, 1); } break; }
        case 224: { let k = frac(t * 0.7); bolt(p, x, y, s * 0.6, TGB, 1); for (let i = 0; i < 3; i++) { let yy = y + s * 0.3 - frac(k + i / 3) * s * 0.6; p.line(x - s * 0.3, yy, x - s * 0.3, yy + s * 0.1, s * 0.04, TGB, sin(frac(k + i / 3) * PI)); p.line(x + s * 0.3, yy, x + s * 0.3, yy + s * 0.1, s * 0.04, TGB, sin(frac(k + i / 3) * PI)); } break; }
        case 225: { p.glow(x, y, s * 0.45, 0xAF52DE, 0.4); p.rot(x, y, t * 30); tgStar(p, x, y, s * 0.34, 0, 0x8E44F5, 1); p.back(); tgStar(p, x, y, s * 0.16, -t * 0.5, 0xFFFFFF, 0.9); break; }
        case 226: { let k = 0.5 + 0.5 * sin(t * 2.5); p.poly([x - s * 0.22, y - s * 0.34, x + s * 0.22, y - s * 0.34, x + s * 0.22, y + s * 0.34, x, y + s * 0.18 + k * s * 0.04, x - s * 0.22, y + s * 0.34], TGB, 1); tgStar(p, x, y - s * 0.08, s * 0.1, t, 0xFFFFFF, 0.8); break; }
        case 227: { for (let i = 0; i < 3; i++) { let k = clamp(frac(t * 0.45) * 3 - i * 0.4, 0, 1), yy = y - s * 0.26 + i * s * 0.26; p.circ(x - s * 0.28, yy, s * 0.08, i == 0 ? TGB : i == 1 ? 0x30D158 : 0xFF9F0A, 1); p.line(x - s * 0.31, yy, x - s * 0.25, yy, s * 0.02, 0xFFFFFF, 1); p.line(x - s * 0.14, yy, x - s * 0.14 + s * 0.48 * k, yy, s * 0.06, 0xFFFFFF, 0.85); } break; }
        case 228: { let k = frac(t * 0.5), peel = k < 0.5 ? k * 2 : 1; p.rot(x, y, sin(t * 2) * 6); p.circ(x, y, s * 0.32, 0xFFD60A, 1); p.circ(x - s * 0.1, y - s * 0.06, s * 0.04, 0x1C1C1E, 1); p.circ(x + s * 0.1, y - s * 0.06, s * 0.04, 0x1C1C1E, 1); p.arc(x, y + s * 0.02, s * 0.14, 20, 140, s * 0.04, 0x1C1C1E, 1); p.poly([x + s * 0.32, y + s * 0.02, x + s * 0.12 + s * 0.06 * peel, y + s * 0.26 - s * 0.06 * peel, x + s * 0.32 - s * 0.12 * peel, y + s * 0.22 - s * 0.18 * peel], 0xFFFFFF, 0.95); p.back(); break; }
        case 229: { let k = frac(t * 0.7); bubble(p, x - s * 0.06, y + s * 0.06, s * 0.66, s * 0.38, TGB, 1); for (let i = 0; i < 6; i++) { let an = -PI / 2 + (i - 2.5) * 0.4; heart(p, x + s * 0.2 + cos(an) * k * s * 0.3, y - s * 0.14 + sin(an) * k * s * 0.3, s * 0.08 * (1 - k), i % 2 == 0 ? 0xFF375F : 0xFF9F0A, 1 - k); } heart(p, x + s * 0.2, y - s * 0.14, s * 0.16, 0xFF375F, 1); break; }
        case 230: { let k = frac(t * 0.6); p.ring(x, y + s * 0.08, s * (0.1 + k * 0.28), s * 0.03, TGB, 1 - k); p.circ(x, y + s * 0.08, s * 0.13, TGB, 1); let an = t * 1.5; p.poly([x + cos(an) * s * 0.08, y + s * 0.08 + sin(an) * s * 0.08, x + cos(an + 2.5) * s * 0.06, y + s * 0.08 + sin(an + 2.5) * s * 0.06, x + cos(an + 3.78) * s * 0.06, y + s * 0.08 + sin(an + 3.78) * s * 0.06], 0xFFFFFF, 1); p.rrect(x - s * 0.14, y - s * 0.36, s * 0.28, s * 0.12, s * 0.06, 0xFF453A, 1); p.circ(x - s * 0.08, y - s * 0.3, s * 0.025, 0xFFFFFF, 0.5 + 0.5 * sin(t * 6)); break; }
        case 231: { let k = frac(t * 0.45), yy = y + s * 0.2 - k * s * 0.5; p.line(x - s * 0.4, y + s * 0.32, x + s * 0.4, y + s * 0.32, s * 0.03, 0xFFFFFF, 0.4); paperPlane(p, x - s * 0.2 + k * s * 0.4, yy, s * 0.55, -30, TGB, sin(k * PI) * 1.4); sparkle(p, x, y, s, t, 3, 0xFFFFFF); break; }
        // ---------- Messenger ----------
        case 232: { let k = frac(t * 0.6); bubble(p, x - s * 0.04, y - s * 0.04, s * 0.74, s * 0.48, k < 0.5 ? MSV : MSB, 1); p.line(x - s * 0.24, y - s * 0.1, x - s * 0.24 + s * 0.4 * clamp(k * 2.2, 0, 1), y - s * 0.1, s * 0.05, 0xFFFFFF, 1); p.line(x - s * 0.24, y + s * 0.03, x - s * 0.24 + s * 0.26 * clamp(k * 2.2 - 0.8, 0, 1), y + s * 0.03, s * 0.05, 0xFFFFFF, 1); p.polyline([x + s * 0.18, y + s * 0.26, x + s * 0.23, y + s * 0.31, x + s * 0.33, y + s * 0.2], s * 0.04, 0xFFFFFF, k > 0.6 ? 1 : 0.3); break; }
        case 233: { let k = frac(t * 0.6); for (let i = 0; i < 3; i++) { let kk = frac(k + i / 3); p.rrect(x - s * 0.2, y + s * 0.2 - kk * s * 0.5, s * 0.4, s * 0.12, s * 0.06, MSV, (1 - kk) * 0.9); } arrowHead(p, x, y + s * 0.38 - abs(sin(t * 3)) * s * 0.05, -PI / 2, s * 0.1, 0xFFFFFF, 0.8); break; }
        case 234: { bubble(p, x - s * 0.06, y + s * 0.04, s * 0.66, s * 0.38, MSB, 1); let k = frac(t * 0.7), hop = k < 0.4 ? sin(k / 0.4 * PI) * s * 0.18 : 0; p.circ(x + s * 0.24, y - s * 0.2 - hop, s * 0.11, 0xFFD60A, 1); p.circ(x + s * 0.21, y - s * 0.22 - hop, s * 0.015, 0x1C1C1E, 1); p.circ(x + s * 0.27, y - s * 0.22 - hop, s * 0.015, 0x1C1C1E, 1); p.arc(x + s * 0.24, y - s * 0.19 - hop, s * 0.05, 20, 140, s * 0.02, 0x1C1C1E, 1); break; }
        case 235: { for (let i = 0; i < 3; i++) { let k = clamp(frac(t * 0.4) * 2, 0, 1), w = s * (i == 0 ? 0.5 : i == 1 ? 0.3 : 0.15) * k + s * 0.06, yy = y - s * 0.26 + i * s * 0.22; p.rrect(x - s * 0.3, yy, w, s * 0.14, s * 0.07, i == 0 ? MSV : MSB, 1); p.circ(x - s * 0.38, yy + s * 0.07, s * 0.04, 0xFFFFFF, i == 0 ? 1 : 0.4); } break; }
        case 236: { p.rrect(x - s * 0.32, y - s * 0.26, s * 0.64, s * 0.56, s * 0.08, 0xFFFFFF, 1); p.rrect(x - s * 0.32, y - s * 0.26, s * 0.64, s * 0.16, s * 0.08, MSV, 1); pin(p, x, y + s * 0.08, s * 0.4, t); break; }
        case 237: { let an = t * 1.2; p.circ(x, y, s * 0.36, 0x86C5DA, 0.4); for (let i = 0; i < 2; i++) { let k = frac(t * 0.8 + i * 0.5); p.ring(x, y, s * (0.1 + k * 0.3), s * 0.03, MSB, 1 - k); } p.rot(x, y, an * 57.3); p.poly([x, y - s * 0.16, x + s * 0.11, y + s * 0.12, x, y + s * 0.05, x - s * 0.11, y + s * 0.12], MSB, 1); p.back(); break; }
        case 238: { for (let i = 0; i < 4; i++) { let lit = abs(sin(t * 2 + i * 1.3)); p.rrect(x - s * 0.38 + (i % 2) * s * 0.4, y - s * 0.3 + fl(i / 2) * s * 0.32, s * 0.36, s * 0.28, s * 0.05, i % 2 == 0 ? MSV : MSB, 0.5 + 0.5 * lit); avatar(p, x - s * 0.2 + (i % 2) * s * 0.4, y - s * 0.16 + fl(i / 2) * s * 0.32, s * 0.08, 0xFFFFFF); } break; }
        case 239: { p.rrect(x - s * 0.4, y - s * 0.32, s * 0.8, s * 0.44, s * 0.05, 0x2C2C2E, 1); p.poly([x - s * 0.06, y - s * 0.18, x + s * 0.1, y - s * 0.1, x - s * 0.06, y - s * 0.02], 0xFFFFFF, 1); for (let i = 0; i < 2; i++) { let b = abs(sin(t * 3 + i * 1.5)) * s * 0.04; avatar(p, x - s * 0.14 + i * s * 0.28, y + s * 0.26 - b, s * 0.1, i == 0 ? MSV : MSB); } let k = frac(t * 0.8); heart(p, x + s * 0.2, y + s * 0.06 - k * s * 0.2, s * 0.08, 0xFF375F, 1 - k); break; }
        case 240: { p.rrect(x - s * 0.38, y - s * 0.14, s * 0.6, s * 0.28, s * 0.06, MSB, 1); let k = clamp(frac(t * 0.5) * 2, 0, 1); p.line(x - s * 0.3, y, x - s * 0.3 + s * 0.4 * k, y, s * 0.05, 0xFFFFFF, 1); p.rot(x + s * 0.28, y, -40 + sin(t * 6) * 8 * (1 - k)); p.rrect(x + s * 0.26, y - s * 0.3, s * 0.06, s * 0.3, s * 0.02, 0xFFD60A, 1); p.poly([x + s * 0.26, y, x + s * 0.32, y, x + s * 0.29, y + s * 0.06], 0xFFD5B4, 1); p.back(); break; }
        case 241: { let an = t * 1.2; for (let i = 0; i < 6; i++) { let a2 = an + i * PI / 3; p.circ(x + cos(a2) * s * 0.2, y + sin(a2) * s * 0.2, s * 0.12, i % 3 == 0 ? MSV : i % 3 == 1 ? MSB : 0xFF375F, 0.9); } p.circ(x, y, s * 0.12, 0xFFFFFF, 1); break; }
        case 242: { bubble(p, x - s * 0.06, y - s * 0.04, s * 0.7, s * 0.46, MSV, 1); let k = 0.9 + 0.1 * sin(t * 3); p.poly([x + s * 0.2, y - s * 0.02, x + s * 0.38 * k, y + s * 0.04, x + s * 0.36 * k, y + s * 0.24, x + s * 0.28, y + s * 0.34, x + s * 0.2, y + s * 0.24, x + s * 0.18, y + s * 0.04], 0x30D158, 1); p.rrect(x + s * 0.22, y + s * 0.12, s * 0.12, s * 0.1, s * 0.02, 0xFFFFFF, 1); p.arc(x + s * 0.28, y + s * 0.12, s * 0.04, 180, 180, s * 0.02, 0xFFFFFF, 1); break; }
        case 243: { let k = frac(t * 0.6), fl3 = k < 0.1 ? 1 - k * 10 : 0; bubble(p, x, y, s * 0.72, s * 0.48, MSV, 0.6); for (let i = 0; i < 4; i++) { let sx = i % 2 == 0 ? -1 : 1, sy = i < 2 ? -1 : 1, cx = x + sx * s * 0.38, cy = y + sy * s * 0.3; p.line(cx, cy, cx - sx * s * 0.12, cy, s * 0.05, 0xFFFFFF, 1); p.line(cx, cy, cx, cy - sy * s * 0.1, s * 0.05, 0xFFFFFF, 1); } p.rrect(x - s * 0.36, y - s * 0.24, s * 0.72, s * 0.48, s * 0.1, 0xFFFFFF, fl3); break; }
        case 244: { avatar(p, x, y + s * 0.16, s * 0.22, 0x8E8E93); let b = sin(t * 2.2) * s * 0.03; p.rrect(x - s * 0.32, y - s * 0.38 + b, s * 0.64, s * 0.22, s * 0.11, MSB, 1); p.circ(x - s * 0.02, y - s * 0.12 + b, s * 0.035, MSB, 1); p.line(x - s * 0.2, y - s * 0.27 + b, x + s * 0.18 * (0.4 + 0.6 * clamp(frac(t * 0.5) * 2, 0, 1)), y - s * 0.27 + b, s * 0.04, 0xFFFFFF, 0.9); break; }
        case 245: { bubble(p, x, y - s * 0.02, s * 0.78, s * 0.5, MSV, 1); p.rrect(x - s * 0.2, y - s * 0.11, s * 0.4, s * 0.18, s * 0.09, 0xFFFFFF, 1); p.line(x - s * 0.14, y - s * 0.02, x - s * 0.06, y - s * 0.02, s * 0.03, MSV, 1); p.line(x - s * 0.1, y - s * 0.06, x - s * 0.1, y + s * 0.02, s * 0.03, MSV, 1); p.circ(x + s * 0.1, y - s * 0.04, s * 0.025, frac(t * 1.5) < 0.5 ? 0xFF453A : MSB, 1); p.circ(x + s * 0.14, y, s * 0.025, frac(t * 1.5) < 0.5 ? MSB : 0xFF453A, 1); break; }
        case 246: { bubble(p, x, y - s * 0.02, s * 0.76, s * 0.48, MSB, 1); let k = frac(t * 0.8); coin(p, x, y - s * 0.04 - (k < 0.4 ? sin(k / 0.4 * PI) * s * 0.12 : 0), s * 0.14, t * 5, 0xFFD60A, 1); break; }
        case 247: { p.rrect(x - s * 0.4, y - s * 0.16, s * 0.8, s * 0.32, s * 0.16, MSV, 1); p.circ(x - s * 0.26, y, s * 0.09, 0xFFFFFF, 1); p.rrect(x - s * 0.29, y - s * 0.04, s * 0.025, s * 0.08, s * 0.01, MSV, 1); p.rrect(x - s * 0.24, y - s * 0.04, s * 0.025, s * 0.08, s * 0.01, MSV, 1); waveBars(p, x + s * 0.1, y, s * 0.46, s * 0.2, 7, t, 6, 0xFFFFFF); break; }
        case 248: { bubble(p, x - s * 0.06, y - s * 0.08, s * 0.66, s * 0.38, MSB, 1); for (let i = 0; i < 3; i++) { let k = clamp(frac(t * 0.5) * 3 - i * 0.4, 0, 1); avatar(p, x + s * 0.06 + i * s * 0.12, y + s * 0.3 - (1 - k) * s * 0.1, s * 0.06 * k, i == 0 ? MSV : i == 1 ? 0xFF9F0A : 0x30D158); } break; }
        // ---------- WhatsApp (the features themselves, no logo) ----------
        case 249: { let k = frac(t * 0.6); bubble(p, x - s * 0.04, y - s * 0.04, s * 0.74, s * 0.48, WAG, 1); p.line(x - s * 0.24, y - s * 0.1, x - s * 0.24 + s * 0.4 * clamp(k * 2.2, 0, 1), y - s * 0.1, s * 0.05, 0xFFFFFF, 1); p.line(x - s * 0.24, y + s * 0.03, x - s * 0.24 + s * 0.24 * clamp(k * 2.2 - 0.8, 0, 1), y + s * 0.03, s * 0.05, 0xFFFFFF, 1); waTicks(p, x + s * 0.22, y + s * 0.3, s * 0.5, k > 0.6 ? WAB : 0xFFFFFF, k > 0.45 ? 1 : 0.3); break; }
        case 250: { bubble(p, x, y - s * 0.12, s * 0.6, s * 0.34, WAG, 1); for (let i = 0; i < 3; i++) p.circ(x - s * 0.14 + i * s * 0.14, y - s * 0.12 - abs(sin(t * 6 - i * 0.6)) * s * 0.05, s * 0.045, 0xFFFFFF, 1); for (let i = 0; i < 3; i++) { let b = sin(t * 2.4 + i * 1.3) * s * 0.02; avatar(p, x - s * 0.24 + i * s * 0.24, y + s * 0.28 + b, s * 0.11, i == 1 ? WAD : 0x8E8E93); } break; }
        case 251: { p.rrect(x - s * 0.42, y - s * 0.16, s * 0.84, s * 0.32, s * 0.16, WAD, 1); p.poly([x - s * 0.33, y - s * 0.08, x - s * 0.2, y, x - s * 0.33, y + s * 0.08], 0xFFFFFF, 1); waveBars(p, x + s * 0.04, y, s * 0.36, s * 0.2, 7, t, 6, 0xFFFFFF); let k = 0.5 + 0.5 * sin(t * 4); p.circ(x + s * 0.32, y, s * 0.06, WAB, 0.6 + 0.4 * k); break; }
        case 252: { let k = clamp(frac(t * 0.5) * 3, 0, 1); p.rrect(x - s * 0.36, y - s * 0.3, s * 0.72, s * 0.6, s * 0.08, WAD, 1); p.circ(x + s * 0.16, y - s * 0.12, s * 0.08, 0xFFD60A, k); p.poly([x - s * 0.36, y + s * 0.3, x - s * 0.1, y - s * 0.02 * k, x + s * 0.08, y + s * 0.16, x + s * 0.2, y + s * 0.06, x + s * 0.36, y + s * 0.3], WAG, 1); waTicks(p, x + s * 0.26, y + s * 0.4, s * 0.36, WAB, k); break; }
        case 253: { p.rrect(x - s * 0.38, y - s * 0.26, s * 0.76, s * 0.52, s * 0.08, WAT, 1); let k = 0.9 + 0.1 * sin(t * 4); p.circ(x, y, s * 0.15 * k, 0xFFFFFF, 0.9); p.poly([x - s * 0.04, y - s * 0.07, x + s * 0.07, y, x - s * 0.04, y + s * 0.07], WAT, 1); p.rrect(x - s * 0.3, y + s * 0.18, s * 0.6 * frac(t * 0.3) + s * 0.01, s * 0.03, s * 0.015, WAG, 1); break; }
        case 254: { p.circ(x, y, s * 0.3, WAT, 1); avatar(p, x, y, s * 0.22, 0x8E8E93); p.arc(x, y, s * 0.36, -90, 360 * frac(t * 0.35), s * 0.05, WAG, 1); break; }
        case 255: { let b = sin(t * 2) * s * 0.02; p.poly([x - s * 0.24, y - s * 0.36 + b, x + s * 0.1, y - s * 0.36 + b, x + s * 0.26, y - s * 0.2 + b, x + s * 0.26, y + s * 0.36 + b, x - s * 0.24, y + s * 0.36 + b], 0xFFFFFF, 1); p.poly([x + s * 0.1, y - s * 0.36 + b, x + s * 0.1, y - s * 0.2 + b, x + s * 0.26, y - s * 0.2 + b], 0xC7C7CC, 1); for (let i = 0; i < 3; i++) p.line(x - s * 0.14, y - s * 0.08 + i * s * 0.11 + b, x + s * 0.16 - (i == 2 ? s * 0.12 : 0), y - s * 0.08 + i * s * 0.11 + b, s * 0.035, 0x8E8E93, 1); p.rrect(x - s * 0.3, y + s * 0.2 + b, s * 0.3, s * 0.12, s * 0.03, WAR, 1); break; }
        case 256: { let k = 0.5 + 0.5 * sin(t * 2.5), r = s * 0.3, m = 0.25 + 0.3 * k; p.rot(x, y, sin(t * 1.6) * 6); p.rrect(x - r, y - r, r * 2, r * 2, r * 0.5, 0xFFFFFF, 1); p.circ(x - s * 0.1, y - s * 0.06, s * 0.035, 0x1C1C1E, 1); p.circ(x + s * 0.1, y - s * 0.06, s * 0.035, 0x1C1C1E, 1); p.arc(x, y + s * 0.02, s * 0.12, 20, 140, s * 0.035, 0x1C1C1E, 1); p.poly([x + r, y + r * m, x + r * m, y + r, x + r * m, y + r * m], WAL, 1); p.back(); break; }
        case 257: { p.rrect(x - s * 0.4, y - s * 0.3, s * 0.8, s * 0.6, s * 0.08, 0xDCE8D2, 1); p.line(x - s * 0.4, y + s * 0.1, x + s * 0.4, y - s * 0.08, s * 0.05, 0xFFFFFF, 0.9); p.line(x - s * 0.1, y - s * 0.3, x + s * 0.06, y + s * 0.3, s * 0.05, 0xFFFFFF, 0.9); pin(p, x, y, s * 0.8, t); break; }
        case 258: { for (let i = 0; i < 3; i++) { let k = frac(t * 0.7 + i / 3); p.ring(x, y, s * (0.12 + k * 0.3), s * 0.03, WAG, 1 - k); } p.circ(x, y, s * 0.15, WAG, 1); avatar(p, x, y, s * 0.12, WAD); break; }
        case 259: { let k = clamp(frac(t * 0.5) * 2.5, 0, 1); p.rrect(x - s * 0.38, y - s * 0.24, s * 0.76, s * 0.48, s * 0.08, WAD, 1); avatar(p, x - s * 0.18, y - s * 0.02, s * 0.13, 0x8E8E93); p.line(x, y - s * 0.07, x + s * 0.02 + s * 0.24 * k, y - s * 0.07, s * 0.045, 0xFFFFFF, 1); p.line(x, y + s * 0.06, x + s * 0.02 + s * 0.16 * k, y + s * 0.06, s * 0.035, 0xFFFFFF, 0.7); break; }
        case 260: { for (let i = 0; i < 3; i++) { let k = clamp(frac(t * 0.4) * 2.5 - i * 0.3, 0, 1), yy = y - s * 0.22 + i * s * 0.22, w = s * (i == 0 ? 0.5 : i == 1 ? 0.3 : 0.18) * k; p.ring(x - s * 0.32, yy, s * 0.06, s * 0.025, WAG, 1); if (i == 0) p.circ(x - s * 0.32, yy, s * 0.035, WAG, k); p.rrect(x - s * 0.2, yy - s * 0.04, s * 0.54, s * 0.08, s * 0.04, 0x3A3A3C, 1); p.rrect(x - s * 0.2, yy - s * 0.04, w + s * 0.02, s * 0.08, s * 0.04, WAG, 1); } break; }
        case 261: { bubble(p, x - s * 0.06, y - s * 0.04, s * 0.66, s * 0.4, WAD, 1); p.line(x - s * 0.26, y - s * 0.08, x + s * 0.1, y - s * 0.08, s * 0.045, 0xFFFFFF, 0.8); p.line(x - s * 0.26, y + s * 0.04, x - s * 0.02, y + s * 0.04, s * 0.045, 0xFFFFFF, 0.8); let k = frac(t * 0.8), sc = k < 0.2 ? k * 6 : 1.2 - min(0.2, k - 0.2); p.circ(x + s * 0.26, y + s * 0.22, s * 0.13, 0xFFFFFF, 1); heart(p, x + s * 0.26, y + s * 0.23, s * 0.16 * sc, 0xFF375F, 1); break; }
        case 262: { bubble(p, x, y, s * 0.76, s * 0.54, WAD, 1); p.rrect(x - s * 0.3, y - s * 0.2, s * 0.6, s * 0.18, s * 0.04, 0x000000, 0.25); p.rrect(x - s * 0.3, y - s * 0.2, s * 0.04, s * 0.18, s * 0.02, WAG, 1); p.line(x - s * 0.22, y - s * 0.11, x + s * 0.12, y - s * 0.11, s * 0.035, 0xFFFFFF, 0.6); let k = clamp(frac(t * 0.6) * 2.5, 0, 1); p.line(x - s * 0.28, y + s * 0.09, x - s * 0.28 + s * 0.4 * k + s * 0.01, y + s * 0.09, s * 0.045, 0xFFFFFF, 1); break; }
        case 263: { let k = 0.9 + 0.1 * sin(t * 3); p.circ(x, y, s * 0.34, WAG, 1); p.ring(x, y, s * 0.08 * k, s * 0.045, 0xFFFFFF, 1); p.arc(x, y, s * 0.2, 20, 300, s * 0.045, 0xFFFFFF, 1); p.line(x + s * 0.08, y - s * 0.08, x + s * 0.08, y + s * 0.06, s * 0.045, 0xFFFFFF, 1); p.arc(x + s * 0.14, y + s * 0.06, s * 0.06, 0, 180, s * 0.045, 0xFFFFFF, 1); break; }
        case 264: { for (let i = 0; i < 4; i++) { let k = clamp(frac(t * 0.3) * 4 - i, 0, 1); p.arc(x, y, s * 0.36, -90 + i * 90 + 6 + t * 20, 78, s * 0.06, k > 0 ? WAG : 0x8E8E93, 1); } avatar(p, x, y, s * 0.27, 0x8E8E93); break; }
        case 265: { let sh = sin(t * 18) * 5 * clamp(1 - frac(t * 0.8) * 2.5, 0, 1); for (let i = 0; i < 2; i++) { let k = frac(t * 0.9 + i * 0.5); p.ring(x, y, s * (0.36 + k * 0.12), s * 0.025, WAG, 1 - k); } p.circ(x, y, s * 0.36, WAG, 1); p.rot(x, y, sh); waPhone(p, x, y + s * 0.06, s * 0.8, 0xFFFFFF, 1); p.back(); break; }
        case 266: { let k = frac(t * 0.8); p.ring(x, y, s * (0.36 + k * 0.12), s * 0.025, WAG, 1 - k); p.circ(x, y, s * 0.36, WAG, 1); p.rrect(x - s * 0.22, y - s * 0.12, s * 0.28, s * 0.24, s * 0.05, 0xFFFFFF, 1); p.poly([x + s * 0.08, y - s * 0.03, x + s * 0.22, y - s * 0.12, x + s * 0.22, y + s * 0.12, x + s * 0.08, y + s * 0.03], 0xFFFFFF, 1); break; }
        case 267: { let sh = sin(t * 22) * 4 * clamp(1 - frac(t * 0.7) * 3, 0, 1); p.rot(x, y, sh); waPhone(p, x - s * 0.04, y + s * 0.08, s, WAR, 1); p.back(); let k = frac(t * 0.8); p.line(x + s * 0.3, y - s * 0.38, x + s * 0.3 - s * 0.2 * k, y - s * 0.38 + s * 0.2 * k, s * 0.055, WAR, 1); arrowHead(p, x + s * 0.3 - s * 0.2 * k, y - s * 0.38 + s * 0.2 * k, PI * 0.75, s * 0.12, WAR, 1); break; }
        case 268: { megaphone(p, x - s * 0.04, y, s * 0.9, t, WAG); break; }
        case 269: { let k = 0.5 + 0.5 * sin(t * 2); p.rrect(x - s * 0.36, y - s * 0.32, s * 0.72, s * 0.64, s * 0.2, WAD, 1); avatar(p, x - s * 0.15, y + s * 0.06, s * 0.12, 0x8E8E93); avatar(p, x + s * 0.15, y + s * 0.06, s * 0.12, 0x8E8E93); avatar(p, x, y - s * 0.06 - k * s * 0.03, s * 0.14, WAG); break; }
        case 270: { let k = frac(t * 0.5); for (let i = 0; i < 10; i++) p.arc(x, y, s * 0.32, i * 36 + t * 30, 20, s * 0.05, WAG, 1); p.line(x + s * 0.02, y - s * 0.16, x + s * 0.02, y + s * 0.16, s * 0.07, 0xFFFFFF, 1); p.line(x + s * 0.02, y - s * 0.16, x - s * 0.08, y - s * 0.08, s * 0.06, 0xFFFFFF, 1); p.ring(x, y, s * (0.36 + k * 0.12), s * 0.025, WAG, 1 - k); break; }
        case 271: { let k = frac(t * 0.25); p.arc(x, y, s * 0.34, -90, 360 * (1 - k) + 1, s * 0.06, WAG, 1); p.circ(x, y, s * 0.24, WAT, 1); clockF(p, x, y, s * 0.2, t * 0.4, t * 3, 0xFFFFFF); break; }
        case 272: { p.rrect(x - s * 0.32, y - s * 0.3, s * 0.64, s * 0.6, s * 0.08, 0xFFFFFF, 1); p.rrect(x - s * 0.32, y - s * 0.3, s * 0.64, s * 0.17, s * 0.08, WAG, 1); p.line(x - s * 0.16, y - s * 0.38, x - s * 0.16, y - s * 0.24, s * 0.05, WAD, 1); p.line(x + s * 0.16, y - s * 0.38, x + s * 0.16, y - s * 0.24, s * 0.05, WAD, 1); let k = clamp(frac(t * 0.6) * 2.5, 0, 1); p.polyline([x - s * 0.14, y + s * 0.06, x - s * 0.04, y + s * 0.16, x - s * 0.04 + s * 0.2 * k, y + s * 0.16 - s * 0.2 * k], s * 0.06, WAG, 1); break; }
        case 273: { bubble(p, x, y - s * 0.02, s * 0.76, s * 0.48, WAD, 1); let k = frac(t * 0.8); coin(p, x, y - s * 0.04 - (k < 0.4 ? sin(k / 0.4 * PI) * s * 0.12 : 0), s * 0.14, t * 5, 0xFFD60A, 1); sparkle(p, x, y - s * 0.04, s * 0.8, t, 3, 0xFFFFFF); break; }
        case 274: { bubble(p, x - s * 0.04, y + s * 0.08, s * 0.7, s * 0.4, WAD, 1); let k = frac(t * 0.7), dy = k < 0.25 ? -(1 - k * 4) * s * 0.15 : 0; p.rot(x + s * 0.18, y - s * 0.2 + dy, 40); p.rrect(x + s * 0.1, y - s * 0.36 + dy, s * 0.16, s * 0.1, s * 0.03, WAG, 1); p.rrect(x + s * 0.12, y - s * 0.28 + dy, s * 0.12, s * 0.12, s * 0.02, WAG, 1); p.rrect(x + s * 0.06, y - s * 0.17 + dy, s * 0.24, s * 0.05, s * 0.025, WAG, 1); p.line(x + s * 0.18, y - s * 0.12 + dy, x + s * 0.18, y + s * 0.02 + dy, s * 0.03, 0xFFFFFF, 1); p.back(); break; }
        case 275: { bubble(p, x - s * 0.04, y, s * 0.74, s * 0.46, WAD, 1); let k = frac(t * 0.6), px = x - s * 0.24 + s * 0.38 * k; p.line(x - s * 0.24, y, px + s * 0.01, y, s * 0.045, 0xFFFFFF, 1); p.rot(px, y, -40); p.rrect(px - s * 0.03, y - s * 0.3, s * 0.06, s * 0.26, s * 0.02, 0xFFD60A, 1); p.poly([px - s * 0.03, y - s * 0.04, px + s * 0.03, y - s * 0.04, px, y + s * 0.02], 0xFFE0B2, 1); p.back(); break; }
        case 276: { let k = 0.5 + 0.5 * sin(t * 2); bubble(p, x, y, s * 0.76, s * 0.48, 0x3A3A3C, 0.6 + 0.4 * k); p.ring(x - s * 0.18, y - s * 0.02, s * 0.08, s * 0.03, 0xFFFFFF, 0.8); p.line(x - s * 0.235, y - s * 0.075, x - s * 0.125, y + s * 0.035, s * 0.03, 0xFFFFFF, 0.8); p.line(x - s * 0.04, y - s * 0.02, x + s * 0.24, y - s * 0.02, s * 0.04, 0xFFFFFF, 0.5); break; }
        case 277: { let k = 0.9 + 0.1 * sin(t * 3); p.poly([x, y - s * 0.4 * k, x + s * 0.32 * k, y - s * 0.26 * k, x + s * 0.28 * k, y + s * 0.12 * k, x, y + s * 0.4 * k, x - s * 0.28 * k, y + s * 0.12 * k, x - s * 0.32 * k, y - s * 0.26 * k], WAG, 1); p.rrect(x - s * 0.12, y - s * 0.04, s * 0.24, s * 0.2, s * 0.04, 0xFFFFFF, 1); p.arc(x, y - s * 0.06, s * 0.08, 180, 180, s * 0.04, 0xFFFFFF, 1); p.circ(x, y + s * 0.06, s * 0.025, WAG, 1); break; }
        // ---- 279-311: downloads / uploads, Google apps (features only, no logos), Emochi and Janitor ----
        case 279: { let k = frac(t * 0.9), pr = p.prog >= 0 ? p.prog : frac(t * 0.25), w = s * 0.72 * Math.max(0.1, pr);
            p.circ(x, y - s * 0.08, s * (0.3 + 0.06 * k), 0x64D2FF, 0.4 * (1 - k)); p.circ(x, y - s * 0.08, s * 0.3, 0x0A84FF, 1); let ay = y - s * 0.2 + k * s * 0.14; p.line(x, ay - s * 0.1, x, ay + s * 0.08, s * 0.075, 0xFFFFFF, 1); p.poly([x - s * 0.13, ay + s * 0.04, x + s * 0.13, ay + s * 0.04, x, ay + s * 0.2], 0xFFFFFF, 1);
            p.rrect(x - s * 0.36, y + s * 0.3, s * 0.72, s * 0.12, s * 0.06, 0x12364F, 1); p.rrect(x - s * 0.36, y + s * 0.3, w, s * 0.12, s * 0.06, 0x30D158, 1); p.circ(x - s * 0.36 + w - s * 0.04, y + s * 0.36, s * 0.035, 0xFFFFFF, 0.6 + 0.4 * sin(t * 8)); break; }
        case 280: { let k = frac(t * 0.9), pr = p.prog >= 0 ? p.prog : frac(t * 0.25), w = s * 0.72 * Math.max(0.1, pr);
            p.circ(x, y - s * 0.08, s * (0.3 + 0.06 * k), 0xFF6EC7, 0.4 * (1 - k)); p.circ(x, y - s * 0.08, s * 0.3, 0xBF5AF2, 1); let ay = y + s * 0.02 - k * s * 0.14; p.line(x, ay - s * 0.06, x, ay + s * 0.12, s * 0.075, 0xFFFFFF, 1); p.poly([x - s * 0.13, ay - s * 0.02, x + s * 0.13, ay - s * 0.02, x, ay - s * 0.18], 0xFFFFFF, 1);
            p.rrect(x - s * 0.36, y + s * 0.3, s * 0.72, s * 0.12, s * 0.06, 0x4A2A12, 1); p.rrect(x - s * 0.36, y + s * 0.3, w, s * 0.12, s * 0.06, 0xFF9F0A, 1); p.circ(x - s * 0.36 + w - s * 0.04, y + s * 0.36, s * 0.035, 0xFFFFFF, 0.6 + 0.4 * sin(t * 8)); break; }
        case 281: { let k = frac(t * 0.6); cloud(p, x, y + s * 0.02, s * 0.9, 0x1A73E8, 1); let ay = y + s * 0.12 - k * s * 0.18; p.line(x, ay, x, ay + s * 0.14, s * 0.06, 0xFFFFFF, 1); p.poly([x - s * 0.1, ay + s * 0.02, x + s * 0.1, ay + s * 0.02, x, ay - s * 0.1], 0xFFFFFF, 1); p.arc(x, y + s * 0.02, s * 0.42, -90, 360 * frac(t * 0.3), s * 0.03, 0x34A853, 0.9); break; }
        case 282: { let k = frac(t * 0.6); cloud(p, x, y - s * 0.06, s * 0.9, 0x1A73E8, 1); let ay = y - s * 0.12 + k * s * 0.22; p.line(x, ay - s * 0.12, x, ay + s * 0.02, s * 0.06, 0xFFFFFF, 1); p.poly([x - s * 0.1, ay, x + s * 0.1, ay, x, ay + s * 0.12], 0xFFFFFF, 1); p.rrect(x - s * 0.3, y + s * 0.3, s * 0.6 * frac(t * 0.3), s * 0.05, s * 0.025, 0x34A853, 1); break; }
        case 283: { p.rrect(x - s * 0.3, y - s * 0.34, s * 0.48, s * 0.6, s * 0.06, 0x1A73E8, 1); avatar(p, x + s * 0.16, y + s * 0.14, s * 0.16, 0x34A853); let k = 0.5 + 0.5 * sin(t * 3); p.ring(x + s * 0.16, y + s * 0.14, s * (0.2 + 0.06 * k), s * 0.025, 0x34A853, 1 - k); for (let i = 0; i < 3; i++) p.line(x - s * 0.22, y - s * 0.22 + i * s * 0.1, x + s * 0.06, y - s * 0.22 + i * s * 0.1, s * 0.035, 0xFFFFFF, 0.8); break; }
        case 284: { p.rrect(x - s * 0.32, y - s * 0.34, s * 0.5, s * 0.62, s * 0.06, 0xFFFFFF, 0.95); for (let i = 0; i < 4; i++) p.line(x - s * 0.24, y - s * 0.24 + i * s * 0.1, x + s * 0.08, y - s * 0.24 + i * s * 0.1, s * 0.03, 0x8E8E93, 0.9); let b = sin(t * 3) * s * 0.02; bubble(p, x + s * 0.16, y + s * 0.1 + b, s * 0.38, s * 0.24, 0xFBBC04, 1); for (let i = 0; i < 3; i++) p.circ(x + s * 0.06 + i * s * 0.1, y + s * 0.1 + b, s * 0.025, 0x3A3A3C, abs(sin(t * 5 - i)) * 0.8 + 0.2); break; }
        case 285: { p.rrect(x - s * 0.3, y - s * 0.34, s * 0.48, s * 0.62, s * 0.06, 0x1A73E8, 1); p.circ(x + s * 0.18, y + s * 0.12, s * 0.17, 0xFF9F0A, 1); p.ring(x + s * 0.14, y + s * 0.08, s * 0.06, s * 0.03, 0xFFFFFF, 1); p.line(x + s * 0.18, y + s * 0.12, x + s * 0.26, y + s * 0.2, s * 0.035, 0xFFFFFF, 1); let k = frac(t * 0.8); p.circ(x + s * 0.18, y + s * 0.12, s * (0.17 + 0.12 * k), 0xFF9F0A, 0.4 * (1 - k)); break; }
        case 286: { cloud(p, x, y - s * 0.04, s * 0.9, 0x5E5CE6, 1); p.rot(x, y - s * 0.02, t * 160); p.arc(x, y - s * 0.02, s * 0.12, 20, 140, s * 0.04, 0xFFFFFF, 1); p.arc(x, y - s * 0.02, s * 0.12, 200, 140, s * 0.04, 0xFFFFFF, 1); p.back(); p.rrect(x - s * 0.3, y + s * 0.3, s * 0.6 * frac(t * 0.3), s * 0.05, s * 0.025, 0x64D2FF, 1); break; }
        case 287: { let k = clamp(frac(t * 0.4) * 2.5, 0, 1); cloud(p, x, y, s * 0.95, 0x1A73E8, 1); p.polyline([x - s * 0.12, y + s * 0.02, x - s * 0.03, y + s * 0.1 * k + s * 0.02 * (1 - k), x + s * 0.14 * k, y - s * 0.08 * k], s * 0.06, 0xFFFFFF, 1); p.glow(x, y, s * 0.5, 0x34A853, 0.25 * k); break; }
        case 288: { let k = frac(t * 0.35); for (let i = 2; i >= 0; i--) { let o = i * s * 0.07; p.rot(x, y, (i - 1) * 8 + sin(t + i) * 3); p.rrect(x - s * 0.26 + o, y - s * 0.3 + o * 0.4, s * 0.5, s * 0.56, s * 0.06, [0x64D2FF, 0xFBBC04, 0xEA4335][i], 1); p.back(); } sun(p, x + s * 0.04, y - s * 0.06, s * 0.07, t); p.poly([x - s * 0.18, y + s * 0.22, x - s * 0.02, y + s * 0.02, x + s * 0.12, y + s * 0.22], 0x34A853, 1); p.glow(x, y, s * 0.4, 0xFFFFFF, 0.2 * (0.5 + 0.5 * sin(k * 6.28))); break; }
        case 289: { p.rrect(x - s * 0.2, y - s * 0.38, s * 0.4, s * 0.76, s * 0.08, 0x3A3A3C, 1); let k = 0.25 + 0.6 * (0.5 - 0.5 * cos(t * 1.4)); p.rrect(x - s * 0.15, y + s * 0.32 - s * 0.62 * k, s * 0.3, s * 0.62 * k, s * 0.05, k > 0.6 ? 0xFF9F0A : 0x34A853, 1); p.line(x - s * 0.08, y - s * 0.42, x + s * 0.08, y - s * 0.42, s * 0.04, 0x8E8E93, 1); break; }
        case 290: { let k = frac(t * 0.5); p.rrect(x - s * 0.28, y - s * 0.1, s * 0.56, s * 0.36, s * 0.05, 0x8E8E93, 1); p.rot(x, y - s * 0.1, -25 + 15 * sin(t * 3)); p.rrect(x - s * 0.06, y - s * 0.4, s * 0.12, s * 0.3, s * 0.03, 0xFF9F0A, 1); p.back(); for (let i = 0; i < 5; i++) { let q = frac(k + i * 0.2); p.circ(x - s * 0.2 + i * s * 0.1, y + s * 0.3 + q * s * 0.1, s * 0.025, 0xA2845E, 1 - q); } p.glow(x + s * 0.2, y - s * 0.2, s * 0.12, 0xFFFFFF, 0.6 * abs(sin(t * 4))); break; }
        case 291: { let k = frac(t * 0.6); p.rrect(x - s * 0.38, y - s * 0.16, s * 0.26, s * 0.36, s * 0.05, 0x1A73E8, 1); p.rrect(x + s * 0.12, y - s * 0.16, s * 0.26, s * 0.36, s * 0.05, 0x34A853, 1); p.rrect(x - s * 0.16 + k * s * 0.24, y - s * 0.04, s * 0.08, s * 0.12, s * 0.02, 0xFFFFFF, 1 - abs(k - 0.5)); for (let i = 0; i < 2; i++) p.arc(x, y - s * 0.12, s * (0.12 + i * 0.08), 200, 140, s * 0.025, 0xFFFFFF, 0.5 + 0.5 * sin(t * 4 - i)); break; }
        case 292: { let k = clamp(frac(t * 0.45) * 2.2, 0, 1); p.rrect(x - s * 0.36, y - s * 0.24, s * 0.72, s * 0.48, s * 0.08, 0xE5E5EA, 1); p.polyline([x - s * 0.32, y - s * 0.18, x, y + s * 0.04 * k, x + s * 0.32, y - s * 0.18], s * 0.045, 0x8E8E93, 1); p.circ(x + s * 0.32, y - s * 0.24, s * 0.09 * k, 0xFF453A, 1); break; }
        case 293: { p.rrect(x - s * 0.36, y - s * 0.26, s * 0.72, s * 0.52, s * 0.12, 0x2C2C2E, 1); avatar(p, x - s * 0.06, y, s * 0.14, 0x30D158); let k = frac(t * 0.8); p.ring(x - s * 0.06, y, s * (0.16 + 0.12 * k), s * 0.02, 0x30D158, 1 - k); p.circ(x + s * 0.24, y - s * 0.16, s * 0.04, 0xFF453A, 0.5 + 0.5 * sin(t * 5)); break; }
        case 294: { p.rrect(x - s * 0.32, y - s * 0.3, s * 0.64, s * 0.62, s * 0.08, 0xFFFFFF, 1); p.rrect(x - s * 0.32, y - s * 0.3, s * 0.64, s * 0.16, s * 0.08, 0x1A73E8, 1); for (let i = 0; i < 3; i++) for (let j = 0; j < 3; j++) p.circ(x - s * 0.18 + i * s * 0.18, y - s * 0.02 + j * s * 0.1, s * 0.025, 0x8E8E93, 0.8); let k = 0.5 + 0.5 * sin(t * 3); p.ring(x + s * 0.18, y + s * 0.16, s * (0.06 + 0.03 * k), s * 0.025, 0xEA4335, 1); break; }
        case 295: { let k = clamp(frac(t * 0.5) * 2.5, 0, 1); p.circ(x, y, s * 0.3, 0x1A73E8, 1); p.polyline([x - s * 0.13, y, x - s * 0.04 * k - s * 0.13 * (1 - k), y + s * 0.09 * k, x + s * 0.14 * k - s * 0.13 * (1 - k), y - s * 0.1 * k], s * 0.06, 0xFFFFFF, k); p.glow(x, y, s * 0.45, 0x1A73E8, 0.3 * k); break; }
        case 296: { let k = 0.5 + 0.5 * sin(t * 2.5); p.glow(x, y - s * 0.08, s * 0.36, 0xFBBC04, 0.3 + 0.3 * k); p.circ(x, y - s * 0.1, s * 0.2, 0xFBBC04, 1); p.rrect(x - s * 0.09, y + s * 0.08, s * 0.18, s * 0.14, s * 0.03, 0x8E8E93, 1); p.line(x - s * 0.08, y + s * 0.26, x + s * 0.08, y + s * 0.26, s * 0.04, 0x8E8E93, 1); for (let i = 0; i < 5; i++) { p.rot(x, y - s * 0.1, i * 72 + t * 20); p.line(x, y - s * 0.38, x, y - s * 0.33, s * 0.03, 0xFBBC04, k); p.back(); } break; }
        case 297: { map4(p, x, y, s, 0x2C2C2E); let k = frac(t * 0.7); p.circ(x, y, s * (0.06 + 0.26 * k), 0x1A73E8, 0.35 * (1 - k)); avatar(p, x, y - s * 0.02, s * 0.1, 0x1A73E8); p.ring(x, y - s * 0.02, s * 0.12, s * 0.025, 0xFFFFFF, 1); break; }
        case 298: { map4(p, x, y, s, 0x2C2C2E); let k = frac(t * 0.5); p.rrect(x - s * 0.3, y + s * 0.28, s * 0.6, s * 0.06, s * 0.03, 0x48484A, 1); p.rrect(x - s * 0.3, y + s * 0.28, s * 0.6 * k, s * 0.06, s * 0.03, 0x1A73E8, 1); let ay = y - s * 0.24 + frac(t * 0.9) * s * 0.16; p.line(x, ay, x, ay + s * 0.12, s * 0.05, 0xFFFFFF, 1); p.poly([x - s * 0.08, ay + s * 0.08, x + s * 0.08, ay + s * 0.08, x, ay + s * 0.18], 0xFFFFFF, 1); break; }
        case 299: { p.circ(x + s * 0.16, y - s * 0.12, s * 0.18, 0xFFFFFF, 1); p.line(x + s * 0.16, y - s * 0.12, x + s * 0.16, y - s * 0.22, s * 0.03, 0x1C1C1E, 1); p.rot(x + s * 0.16, y - s * 0.12, t * 180); p.line(x + s * 0.16, y - s * 0.12, x + s * 0.24, y - s * 0.12, s * 0.025, 0xEA4335, 1); p.back(); let dx = sin(t * 2) * s * 0.04; p.rrect(x - s * 0.36 + dx, y + s * 0.06, s * 0.42, s * 0.16, s * 0.06, 0x1A73E8, 1); p.circ(x - s * 0.26 + dx, y + s * 0.24, s * 0.05, 0x3A3A3C, 1); p.circ(x - s * 0.04 + dx, y + s * 0.24, s * 0.05, 0x3A3A3C, 1); break; }
        case 300: { p.poly([x - s * 0.3, y - s * 0.12, x + s * 0.3, y - s * 0.12, x + s * 0.26, y + s * 0.34, x - s * 0.26, y + s * 0.34], 0x34A853, 1); p.arc(x, y - s * 0.12, s * 0.14, 180, 180, s * 0.05, 0x34A853, 1); p.rot(x, y + s * 0.11, t * 200); p.arc(x, y + s * 0.11, s * 0.1, 0, 270, s * 0.035, 0xFFFFFF, 1); p.back(); break; }
        case 301: { let k = clamp(frac(t * 0.45) * 2.5, 0, 1); p.poly([x - s * 0.3, y - s * 0.12, x + s * 0.3, y - s * 0.12, x + s * 0.26, y + s * 0.34, x - s * 0.26, y + s * 0.34], 0x34A853, 1); p.arc(x, y - s * 0.12, s * 0.14, 180, 180, s * 0.05, 0x34A853, 1); p.polyline([x - s * 0.1, y + s * 0.1, x - s * 0.02, y + s * 0.1 + s * 0.08 * k, x + s * 0.12 * k, y + s * 0.18 - s * 0.16 * k], s * 0.05, 0xFFFFFF, k); break; }
        case 302: { p.poly([x, y - s * 0.36, x + s * 0.3, y - s * 0.24, x + s * 0.28, y + s * 0.08, x, y + s * 0.36, x - s * 0.28, y + s * 0.08, x - s * 0.3, y - s * 0.24], 0x34A853, 1); let sy = y - s * 0.3 + frac(t * 0.6) * s * 0.6; p.line(x - s * 0.24, sy, x + s * 0.24, sy, s * 0.03, 0xFFFFFF, 0.8); p.polyline([x - s * 0.1, y, x - s * 0.02, y + s * 0.08, x + s * 0.12, y - s * 0.08], s * 0.05, 0xFFFFFF, 0.5 + 0.5 * sin(t * 3)); break; }
        case 303: { let b = sin(t * 2.5) * s * 0.02; bubble(p, x, y + b, s * 0.74, s * 0.48, 0x3A3A6E, 1); for (let i = 0; i < 3; i++) star4(p, x - s * 0.18 + i * s * 0.18, y - s * 0.02 + b, s * 0.06 * (0.5 + 0.5 * abs(sin(t * 3 + i))), [0x64D2FF, 0xBF5AF2, 0xFF6FB5][i], 1); break; }
        case 304: { for (let i = 0; i < 3; i++) { let q = frac(t * 0.7 + i / 3); p.arc(x - s * 0.08, y, s * (0.12 + q * 0.24), -45, 90, s * 0.04, 0x34A853, 1 - q); } p.rrect(x - s * 0.36, y - s * 0.22, s * 0.3, s * 0.44, s * 0.05, 0x3A3A3C, 1); p.circ(x + s * 0.24, y + s * 0.18, s * 0.13, 0x34A853, 1); p.line(x + s * 0.24, y + s * 0.12, x + s * 0.24, y + s * 0.24, s * 0.04, 0xFFFFFF, 1); p.line(x + s * 0.18, y + s * 0.18, x + s * 0.3, y + s * 0.18, s * 0.04, 0xFFFFFF, 1); break; }
        case 305: { let k = frac(t * 0.6); p.rrect(x - s * 0.36, y - s * 0.26, s * 0.72, s * 0.46, s * 0.06, 0x2C2C2E, 1); let ay = y + s * 0.08 - k * s * 0.14; p.line(x, ay, x, ay + s * 0.12, s * 0.05, 0xFFFFFF, 1); p.poly([x - s * 0.09, ay + s * 0.02, x + s * 0.09, ay + s * 0.02, x, ay - s * 0.08], 0xFFFFFF, 1); p.rrect(x - s * 0.3, y + s * 0.3, s * 0.6 * frac(t * 0.3), s * 0.05, s * 0.025, 0xFF453A, 1); break; }
        case 306: { let k = frac(t * 0.6); p.rrect(x - s * 0.36, y - s * 0.3, s * 0.72, s * 0.46, s * 0.06, 0x2C2C2E, 1); let ay = y - s * 0.14 + k * s * 0.12; p.line(x, ay - s * 0.1, x, ay + s * 0.04, s * 0.05, 0xFFFFFF, 1); p.poly([x - s * 0.09, ay, x + s * 0.09, ay, x, ay + s * 0.1], 0xFFFFFF, 1); p.ring(x, y + s * 0.3, s * 0.06, s * 0.025, 0xFFFFFF, 0.5); p.arc(x, y + s * 0.3, s * 0.06, -90, 360 * frac(t * 0.3), s * 0.025, 0x30D158, 1); break; }
        case 307: { p.rrect(x - s * 0.2, y - s * 0.36, s * 0.4, s * 0.72, s * 0.08, 0x3A3A3C, 1); let k = 0.5 + 0.5 * sin(t * 3); p.poly([x, y - s * 0.2, x + s * 0.16, y - s * 0.12, x + s * 0.14, y + s * 0.06, x, y + s * 0.16, x - s * 0.14, y + s * 0.06, x - s * 0.16, y - s * 0.12], 0x1A73E8, 1); p.line(x - s * 0.06, y - s * 0.02, x + s * 0.06, y - s * 0.02, s * 0.04, 0xFFFFFF, 1); for (let i = 0; i < 3; i++) p.circ(x - s * 0.08 + i * s * 0.08, y + s * 0.26, s * 0.025, 0xFFFFFF, abs(sin(t * 4 - i)) * k + 0.2); break; }
        case 308: { let b = sin(t * 2.5) * s * 0.02; bubble(p, x, y - s * 0.04 + b, s * 0.76, s * 0.52, 0xFF6FB5, 1); p.arc(x - s * 0.12, y - s * 0.06 + b, s * 0.06, 200, 140, s * 0.035, 0xFFFFFF, 1); p.arc(x + s * 0.12, y - s * 0.06 + b, s * 0.06, 200, 140, s * 0.035, 0xFFFFFF, 1); p.arc(x, y + s * 0.04 + b, s * 0.06, 20, 140, s * 0.03, 0xFFFFFF, 1); let k = frac(t * 0.7); heart(p, x + s * 0.28, y - s * 0.26 - k * s * 0.14, s * 0.12, 0xFF375F, 1 - k); star4(p, x - s * 0.3, y - s * 0.26, s * 0.05 * (0.6 + 0.4 * sin(t * 6)), 0xFFD60A, 1); break; }
        case 309: { p.rrect(x - s * 0.34, y - s * 0.3, s * 0.68, s * 0.6, s * 0.08, 0xBF5AF2, 1); let k = clamp(frac(t * 0.4) * 1.6, 0, 1); p.rrect(x - s * 0.28, y - s * 0.24, s * 0.56, s * 0.48 * k, s * 0.05, 0xFF6FB5, 0.9); sun(p, x + s * 0.12, y - s * 0.1, s * 0.06, t); for (let i = 0; i < 3; i++) star4(p, x - s * 0.18 + i * s * 0.16, y + s * 0.14, s * 0.05 * abs(sin(t * 3 + i)), 0xFFFFFF, 1); break; }
        case 310: { p.rrect(x - s * 0.36, y - s * 0.28, s * 0.36, s * 0.56, s * 0.04, 0xF2E6D0, 1); p.rrect(x, y - s * 0.28, s * 0.36, s * 0.56, s * 0.04, 0xF2E6D0, 1); p.line(x, y - s * 0.28, x, y + s * 0.28, s * 0.02, 0xA2845E, 1); let k = clamp(frac(t * 0.5) * 2, 0, 1); for (let i = 0; i < 4; i++) p.line(x + s * 0.06, y - s * 0.18 + i * s * 0.1, x + s * 0.06 + s * 0.24 * clamp(k * 4 - i, 0, 1), y - s * 0.18 + i * s * 0.1, s * 0.03, 0x5E5CE6, 1); for (let i = 0; i < 4; i++) p.line(x - s * 0.3, y - s * 0.18 + i * s * 0.1, x - s * 0.06, y - s * 0.18 + i * s * 0.1, s * 0.03, 0x8E8E93, 0.7); break; }
        case 311: { let a = sin(t * 2) * 30; p.rrect(x - s * 0.36, y - s * 0.28, s * 0.36, s * 0.56, s * 0.04, 0x5E5CE6, 1); p.rot(x, y, a); p.rrect(x, y - s * 0.28, s * 0.36, s * 0.56, s * 0.04, 0x7D7AFF, 1); p.back(); star4(p, x + s * 0.2, y - s * 0.34, s * 0.07 * (0.6 + 0.4 * sin(t * 5)), 0xFFD60A, 1); avatar(p, x - s * 0.18, y, s * 0.1, 0xFFFFFF); break; }
        case 312: { let k = frac(t * 0.45), a = clamp(1 - k * 2.2, 0, 1), m = clamp(k * 1.7, 0, 1); let lx = x - s * 0.27, rx = x + s * 0.27, by = y + s * 0.26;
            for (let i = 0; i < 3; i++) { p.arc(lx, by, s * (0.1 + i * 0.1), 225, 90, s * 0.065, 0x64D2FF, 0.25 + 0.75 * a); p.arc(rx, by, s * (0.1 + i * 0.1), 225, 90, s * 0.065, 0x30D158, 0.25 + 0.75 * clamp(k * 3.2 - 1.2 - i * 0.45, 0, 1)); }
            p.circ(lx, by, s * 0.05, 0x64D2FF, 0.3 + 0.7 * a); p.circ(rx, by, s * 0.05, 0x30D158, 0.3 + 0.7 * clamp(k * 2 - 0.6, 0, 1));
            p.arc(x, y - s * 0.02, s * 0.27, 200, 140, s * 0.04, 0xFFFFFF, 0.35); let ang = (200 + 140 * m) * PI / 180; p.circ(x + cos(ang) * s * 0.27, y - s * 0.02 + sin(ang) * s * 0.27, s * 0.06, 0xFFFFFF, 1); break; }
        case 313: { let bob = sin(t * 2.2) * s * 0.02, blink = clamp(abs(sin(t * 1.3)) * 6, 0.15, 1), pu = 1 + 0.12 * sin(t * 5);
            p.rrect(x - s * 0.36, y - s * 0.3, s * 0.3, s * 0.12, s * 0.04, 0x636366, 1); p.rrect(x - s * 0.36, y - s * 0.22, s * 0.72, s * 0.52, s * 0.07, 0x3A3A3C, 1);
            p.rrect(x - s * 0.26, y - s * 0.04 + bob, s * 0.52, s * 0.2, s * 0.1, 0xE5E5EA, 1);
            p.rrect(x - s * 0.19, y + s * 0.06 + bob - s * 0.045 * blink, s * 0.12, s * 0.09 * blink, s * 0.045 * blink, 0x1C1C1E, 1); p.rrect(x + s * 0.07, y + s * 0.06 + bob - s * 0.045 * blink, s * 0.12, s * 0.09 * blink, s * 0.045 * blink, 0x1C1C1E, 1);
            p.circ(x + s * 0.34, y - s * 0.24, s * 0.11 * pu, 0xFF453A, 1); p.line(x + s * 0.3, y - s * 0.28, x + s * 0.38, y - s * 0.2, s * 0.035, 0xFFFFFF, 1); p.line(x + s * 0.38, y - s * 0.28, x + s * 0.3, y - s * 0.2, s * 0.035, 0xFFFFFF, 1); break; }
        case 314: { let k = frac(t * 0.4), sl = clamp(k * 3 - 0.6, 0, 1), fold = clamp(k * 2.5, 0, 1);
            for (let i = 0; i < 3; i++) { let tx = x - s * 0.34 + i * s * 0.17 * (1 - fold * 0.8); p.rrect(tx, y - s * 0.32, s * 0.15, s * 0.1, s * 0.035, i == 0 ? 0xBF5AF2 : 0x8E5CF7, 1 - fold * 0.5 * i / 2); }
            p.rrect(x - s * 0.36, y - s * 0.24, s * 0.72, s * 0.54, s * 0.07, 0x5E2CA5, 1);
            p.arc(x, y + s * 0.2, s * 0.22, 220, 100, s * 0.045, 0xFFFFFF, 1); p.arc(x, y - s * 0.06, s * 0.22, 40, 100, s * 0.045, 0xFFFFFF, 1); p.circ(x, y + s * 0.07, s * 0.06, 0xFFFFFF, 1 - sl * 0.6);
            p.line(x - s * 0.2, y - s * 0.08, x - s * 0.2 + s * 0.4 * sl, y - s * 0.08 + s * 0.3 * sl, s * 0.05, 0xFF375F, sl > 0 ? 1 : 0);
            p.circ(x + s * 0.34, y - s * 0.26, s * 0.1, 0xFF453A, fold); p.line(x + s * 0.3, y - s * 0.3, x + s * 0.38, y - s * 0.22, s * 0.03, 0xFFFFFF, fold); p.line(x + s * 0.38, y - s * 0.3, x + s * 0.3, y - s * 0.22, s * 0.03, 0xFFFFFF, fold); break; }
        case 315: { let b = sin(t * 2.2) * s * 0.02;
            p.poly([x - s * 0.3, y - s * 0.16 + b, x - s * 0.22, y - s * 0.38 + b, x - s * 0.1, y - s * 0.2 + b], 0x5E5CE6, 1); p.poly([x + s * 0.3, y - s * 0.16 + b, x + s * 0.22, y - s * 0.38 + b, x + s * 0.1, y - s * 0.2 + b], 0x5E5CE6, 1);
            bubble(p, x, y + s * 0.02 + b, s * 0.8, s * 0.5, 0x40C8E0, 1);
            for (let i = 0; i < 3; i++) { let u = frac(t * 1.2 - i * 0.18); p.circ(x - s * 0.16 + i * s * 0.16, y + s * 0.02 + b - sin(u * PI) * s * 0.06, s * 0.05, 0xFFFFFF, 0.6 + 0.4 * sin(u * PI)); }
            star4(p, x + s * 0.34, y - s * 0.3, s * 0.06 * (0.6 + 0.4 * sin(t * 5)), 0xFFD60A, 1); break; }
        case 316: { let k = clamp(frac(t * 0.45) * 1.7, 0, 1);
            p.rrect(x - s * 0.36, y - s * 0.3, s * 0.72, s * 0.6, s * 0.08, 0x5E5CE6, 1);
            p.rrect(x - s * 0.3, y - s * 0.24, s * 0.6, s * 0.48, s * 0.05, 0x40C8E0, 0.35 + 0.65 * k);
            p.poly([x - s * 0.3, y + s * 0.24, x - s * 0.08, y + s * 0.24 - s * 0.26 * k, x + s * 0.06, y + s * 0.24], 0x1C1C3A, 0.9);
            p.poly([x - s * 0.04, y + s * 0.24, x + s * 0.14, y + s * 0.24 - s * 0.18 * k, x + s * 0.3, y + s * 0.24], 0x2A2A55, 0.9);
            p.circ(x + s * 0.16, y - s * 0.1, s * 0.06, 0xFFD60A, k); let h = frac(t * 0.6); heart(p, x + s * 0.3, y - s * 0.3 - h * s * 0.12, s * 0.11, 0xFF375F, 1 - h); break; }
        case 317: { for (let i = 0; i < 3; i++) { let u = clamp(frac(t * 0.4) * 3 - i * 0.6, 0, 1), bx = x + (i - 1) * s * 0.24, by = y + (i == 1 ? -s * 0.12 : s * 0.08);
                bubble(p, bx, by, s * 0.34 * (0.4 + 0.6 * u), s * 0.26 * (0.4 + 0.6 * u), i == 0 ? 0x40C8E0 : i == 1 ? 0x5E5CE6 : 0xFF6FB5, u); }
            star4(p, x, y - s * 0.36, s * 0.05 * abs(sin(t * 4)), 0xFFFFFF, 1); break; }
        case 318: { let b = sin(t * 2.4) * s * 0.02;   // moe_reply: a coral bubble, typing dots, a wink of sparkle
            bubble(p, x, y + b, s * 0.8, s * 0.5, 0xFF7A59, 1);
            for (let i = 0; i < 3; i++) { let u = frac(t * 1.3 - i * 0.18); p.circ(x - s * 0.16 + i * s * 0.16, y + b - sin(u * PI) * s * 0.06, s * 0.05, 0xFFFFFF, 0.6 + 0.4 * sin(u * PI)); }
            star4(p, x + s * 0.36, y - s * 0.28, s * 0.07 * (0.5 + 0.5 * abs(sin(t * 3.5))), 0xFFD60A, 1); break; }
        case 319: { for (let i = 0; i < 2; i++) {   // moe_image: two generated pictures fill in side by side
                let k = clamp(frac(t * 0.4) * 2.2 - i * 0.5, 0, 1), bx = x + (i == 0 ? -s * 0.2 : s * 0.2);
                p.rrect(bx - s * 0.17, y - s * 0.2, s * 0.34, s * 0.4, s * 0.05, 0x3A2A2A, 1);
                p.rrect(bx - s * 0.14, y - s * 0.17, s * 0.28, s * 0.34 * k, s * 0.04, i == 0 ? 0xFF7A59 : 0xFF9F0A, 0.9);
                p.circ(bx, y - s * 0.05, s * 0.06, 0xFFFFFF, k * 0.9); }
            star4(p, x, y - s * 0.32, s * 0.06 * abs(sin(t * 4)), 0xFFFFFF, 1); break; }
        case 320: { let k = frac(t * 0.35);   // moe_video: a film frame, play button pulsing, progress filling
            p.rrect(x - s * 0.36, y - s * 0.24, s * 0.72, s * 0.48, s * 0.07, 0xFF7A59, 1);
            for (let i = 0; i < 4; i++) { p.rrect(x - s * 0.3 + i * s * 0.17, y - s * 0.21, s * 0.08, s * 0.04, s * 0.01, 0xFFFFFF, 0.6); p.rrect(x - s * 0.3 + i * s * 0.17, y + s * 0.17, s * 0.08, s * 0.04, s * 0.01, 0xFFFFFF, 0.6); }
            let g = 1 + 0.1 * sin(t * 4);
            p.poly([x - s * 0.07 * g, y - s * 0.1 * g, x - s * 0.07 * g, y + s * 0.1 * g, x + s * 0.11 * g, y], 0xFFFFFF, 1);
            p.rrect(x - s * 0.36, y + s * 0.3, s * 0.72, s * 0.04, s * 0.02, 0x444444, 1); p.rrect(x - s * 0.36, y + s * 0.3, s * 0.72 * k, s * 0.04, s * 0.02, 0xFF9F0A, 1); break; }
        case 321: { let b = sin(t * 2) * s * 0.015;   // moe_voice: a reply read aloud: play button and sound bars dancing
            p.rrect(x - s * 0.4, y - s * 0.18 + b, s * 0.8, s * 0.36, s * 0.18, 0xFF7A59, 1);
            p.circ(x - s * 0.26, y + b, s * 0.11, 0xFFFFFF, 1);
            p.poly([x - s * 0.29, y - s * 0.05 + b, x - s * 0.29, y + s * 0.05 + b, x - s * 0.21, y + b], 0xFF7A59, 1);
            for (let i = 0; i < 6; i++) { let h = s * (0.05 + 0.09 * abs(sin(t * 5 + i * 1.1))); p.rrect(x - s * 0.1 + i * s * 0.08, y - h + b, s * 0.045, h * 2, s * 0.02, 0xFFFFFF, 0.9); }
            break; }
        case 322: { for (let i = 0; i < 3; i++) {   // moe_group: several characters in one scene: three coral/orange bubbles taking turns
                let u = clamp(frac(t * 0.4) * 3 - i * 0.6, 0, 1), bx = x + (i - 1) * s * 0.25, by = y + (i == 1 ? -s * 0.1 : s * 0.1), w = 0.4 + 0.6 * u;
                bubble(p, bx, by, s * 0.34 * w, s * 0.26 * w, i == 0 ? 0xFF7A59 : i == 1 ? 0xFF9F0A : 0xFF5E7E, u);
                p.circ(bx, by, s * 0.035 * u, 0xFFFFFF, u); }
            star4(p, x + s * 0.36, y - s * 0.32, s * 0.06 * abs(sin(t * 3.5)), 0xFFD60A, 1); break; }
        case 323: { let k = frac(t * 0.3);   // yt_video: a new video: a thumbnail with a sliding progress bar, a bell rings above
            p.rrect(x - s * 0.36, y - s * 0.2, s * 0.72, s * 0.42, s * 0.06, 0x2C2C2E, 1);
            p.rrect(x - s * 0.32, y - s * 0.16, s * 0.64, s * 0.3, s * 0.04, 0x5E5CE6, 0.85);
            p.poly([x - s * 0.32, y + s * 0.14, x - s * 0.12, y - s * 0.04, x + s * 0.02, y + s * 0.14], 0x30D158, 0.9); p.circ(x + s * 0.16, y - s * 0.06, s * 0.05, 0xFFD60A, 1);
            p.rrect(x - s * 0.32, y + s * 0.17, s * 0.64, s * 0.025, s * 0.012, 0x555555, 1); p.rrect(x - s * 0.32, y + s * 0.17, s * 0.64 * k, s * 0.025, s * 0.012, 0xFF453A, 1);
            let w = sin(t * 9) * 0.25 * Math.max(0, sin(t * 1.5)); let bx = x + s * 0.34, by = y - s * 0.3;
            p.poly([bx - s * 0.07 + w * s * 0.1, by + s * 0.05, bx + w * s * 0.05, by - s * 0.07, bx + s * 0.07 + w * s * 0.1, by + s * 0.05], 0xFFFFFF, 1); p.circ(bx + w * s * 0.1, by + s * 0.07, s * 0.02, 0xFFFFFF, 1); break; }
        case 324: { let k = frac(t * 0.6), e = k < 0.7 ? 0 : (k - 0.7) / 0.3;   // yt_short: a tall short clip swipes up to the next one
            p.rrect(x - s * 0.16, y - s * 0.38, s * 0.32, s * 0.76, s * 0.07, 0x2C2C2E, 1);
            p.rrect(x - s * 0.13, y - s * 0.34 - e * s * 0.68, s * 0.26, s * 0.68, s * 0.05, 0xFF375F, 1 - e);
            p.rrect(x - s * 0.13, y - s * 0.34 + (1 - e) * s * 0.68, s * 0.26, s * 0.68 * e, s * 0.05, 0xBF5AF2, e);
            p.line(x + s * 0.28, y + s * 0.1, x + s * 0.28, y - s * 0.14, s * 0.035, 0xFFFFFF, 0.8); p.poly([x + s * 0.22, y - s * 0.1, x + s * 0.28, y - s * 0.2, x + s * 0.34, y - s * 0.1], 0xFFFFFF, 0.8); break; }
        case 325: { for (let i = 0; i < 2; i++) { let k = frac(t * 0.7 + i * 0.5); p.arc(x, y - s * 0.06, s * (0.12 + 0.2 * k), 200, 140, s * 0.035, 0xFF453A, 1 - k); p.arc(x, y - s * 0.06, s * (0.12 + 0.2 * k), 20, 140, s * 0.035, 0xFF453A, 1 - k); }   // yt_live: a broadcast pulsing out, a LIVE pill under it
            p.circ(x, y - s * 0.06, s * 0.08 * (0.85 + 0.15 * sin(t * 6)), 0xFF453A, 1);
            p.rrect(x - s * 0.17, y + s * 0.2, s * 0.34, s * 0.13, s * 0.065, 0xFF453A, 1); for (let i = 0; i < 3; i++) p.rrect(x - s * 0.1 + i * s * 0.075, y + s * 0.25, s * 0.05, s * 0.03, s * 0.01, 0xFFFFFF, 0.9); break; }
        case 326: { let k = frac(t * 0.25);   // yt_premiere: a countdown ring running out, the clip starts
            p.ring(x, y, s * 0.3, s * 0.05, 0x3A3A3C, 1); p.arc(x, y, s * 0.3, -90, 360 * (1 - k), s * 0.05, 0xFF9F0A, 1);
            p.poly([x - s * 0.08, y - s * 0.12, x - s * 0.08, y + s * 0.12, x + s * 0.13, y], 0xFFFFFF, 0.5 + 0.5 * k); break; }
        case 327: { let u = 0.35 + 0.65 * clamp(frac(t * 0.45) * 2 - 0.5, 0, 1);   // yt_reply: your comment gets an answer: a second bubble slides in under it
            bubble(p, x - s * 0.12, y - s * 0.14, s * 0.5, s * 0.28, 0x8E8E93, 1);
            for (let i = 0; i < 2; i++) p.rrect(x - s * 0.3, y - s * 0.2 + i * s * 0.09, s * (i == 0 ? 0.34 : 0.22), s * 0.035, s * 0.017, 0xFFFFFF, 0.8);
            bubble(p, x + s * 0.14, y + s * 0.16, s * 0.5 * (0.5 + 0.5 * u), s * 0.26 * (0.5 + 0.5 * u), 0x0A84FF, u);
            p.arc(x - s * 0.28, y + s * 0.12, s * 0.08, 90, 90, s * 0.03, 0xFFFFFF, 0.8); break; }
        case 328: { let h = clamp(frac(t * 0.5) * 2.2, 0, 1), b = h < 1 ? 1 + 0.3 * sin(h * PI) : 1;   // yt_heart: a heart lands on your comment
            bubble(p, x, y + s * 0.04, s * 0.66, s * 0.36, 0x8E8E93, 1);
            for (let i = 0; i < 2; i++) p.rrect(x - s * 0.24, y - s * 0.02 + i * s * 0.1, s * (i == 0 ? 0.48 : 0.3), s * 0.04, s * 0.02, 0xFFFFFF, 0.8);
            heart(p, x + s * 0.28, y - s * 0.2, s * 0.16 * b, 0xFF453A, h); break; }
        case 329: { for (let i = 0; i < 3; i++) { let k = clamp(frac(t * 0.35) * 2 - i * 0.2, 0, 1), w = s * (i == 0 ? 0.5 : i == 1 ? 0.32 : 0.2) * k;   // yt_post: a channel's post: a poll filling in
                p.rrect(x - s * 0.3, y - s * 0.22 + i * s * 0.16, s * 0.6, s * 0.11, s * 0.05, 0x3A3A3C, 1); p.rrect(x - s * 0.3, y - s * 0.22 + i * s * 0.16, w, s * 0.11, s * 0.05, i == 0 ? 0x0A84FF : 0x636366, 1); }
            p.circ(x + s * 0.36, y - s * 0.32, s * 0.05, 0xFFD60A, 0.6 + 0.4 * sin(t * 4)); break; }
        case 330: { let k = clamp(frac(t * 0.3) * 1.6, 0, 1);   // yt_milestone: a counter climbs and confetti pops
            for (let i = 0; i < 4; i++) { let hh = s * (0.1 + 0.1 * i) * (0.3 + 0.7 * k); p.rrect(x - s * 0.28 + i * s * 0.15, y + s * 0.26 - hh, s * 0.1, hh, s * 0.03, i == 3 ? 0x30D158 : 0x0A84FF, 1); }
            for (let i = 0; i < 6; i++) { let a = i * 1.05, r = s * (0.1 + 0.25 * k); if (k >= 1) p.circ(x + s * 0.2 + cos(a) * r * 0.6, y - s * 0.22 + sin(a) * r * 0.5, s * 0.025, i % 2 == 0 ? 0xFFD60A : 0xFF375F, 1 - frac(t * 0.3)); }
            star4(p, x + s * 0.2, y - s * 0.22, s * 0.08 * k, 0xFFD60A, 1); break; }
        case 331: { let k = frac(t * 0.6), j = k < 0.3 ? sin(k / 0.3 * PI) : 0;   // rd_upvote: an up arrow bounces, the count goes up
            p.glow(x, y - s * 0.04, s * 0.3, 0xFF6A00, 0.35 + 0.3 * j);
            p.poly([x, y - s * 0.3 - j * s * 0.08, x + s * 0.22, y - s * 0.04 - j * s * 0.08, x + s * 0.09, y - s * 0.04 - j * s * 0.08, x + s * 0.09, y + s * 0.18 - j * s * 0.08, x - s * 0.09, y + s * 0.18 - j * s * 0.08, x - s * 0.09, y - s * 0.04 - j * s * 0.08, x - s * 0.22, y - s * 0.04 - j * s * 0.08], 0xFF6A00, 1);
            for (let i = 0; i < 3; i++) p.rrect(x - s * 0.14 + i * s * 0.1, y + s * 0.28, s * 0.07, s * 0.05, s * 0.02, 0xFFFFFF, 0.5 + 0.5 * (i == 2 ? j : 1)); break; }
        case 332: { let k = clamp(frac(t * 0.35) * 1.5, 0, 1);   // rd_trending: a line rising steeply, a flame at its tip
            let pts = [x - s * 0.34, y + s * 0.22, x - s * 0.14, y + s * 0.1, x, y + s * 0.16, x + s * 0.24, y - s * 0.2];
            let nn = 1 + k * 3; for (let i = 0; i < 3; i++) if (i < nn) p.line(pts[i * 2], pts[i * 2 + 1], pts[i * 2 + 2], pts[i * 2 + 3], s * 0.05, 0xFF6A00, 1);
            if (k >= 1) { let f2 = 1 + 0.15 * sin(t * 8); p.circ(x + s * 0.24, y - s * 0.2, s * 0.08 * f2, 0xFF9F0A, 1); p.poly([x + s * 0.17, y - s * 0.2, x + s * 0.24, y - s * 0.38 * f2, x + s * 0.31, y - s * 0.2], 0xFF9F0A, 1); p.circ(x + s * 0.24, y - s * 0.19, s * 0.04, 0xFFD60A, 1); } break; }
        case 333: { let lx = sin(t * 1.6) * s * 0.05;   // li_profile_view: someone looked at your profile: an eye over a profile card
            p.rrect(x - s * 0.3, y - s * 0.12, s * 0.6, s * 0.42, s * 0.06, 0x2C2C2E, 1); p.circ(x - s * 0.15, y + s * 0.04, s * 0.07, 0x0A84FF, 1);
            p.rrect(x - s * 0.02, y, s * 0.24, s * 0.04, s * 0.02, 0xFFFFFF, 0.8); p.rrect(x - s * 0.02, y + s * 0.08, s * 0.16, s * 0.04, s * 0.02, 0xFFFFFF, 0.5);
            let bl = abs(sin(t * 0.9)) > 0.97 ? 0.2 : 1;
            p.poly([x - s * 0.2, y - s * 0.26, x, y - s * (0.26 + 0.1 * bl), x + s * 0.2, y - s * 0.26, x, y - s * (0.26 - 0.1 * bl)], 0xFFFFFF, 1);
            p.circ(x + lx, y - s * 0.26, s * 0.055 * bl, 0x0A84FF, 1); break; }
        case 334: { let b = abs(sin(t * 2.5)) * s * 0.03;   // li_job: a job for you: a briefcase with a sparkle
            p.rrect(x - s * 0.1, y - s * 0.24 - b, s * 0.2, s * 0.1, s * 0.04, 0x8E5A2B, 1); p.rrect(x - s * 0.06, y - s * 0.21 - b, s * 0.12, s * 0.05, s * 0.02, 0x1C1C1E, 1);
            p.rrect(x - s * 0.32, y - s * 0.16 - b, s * 0.64, s * 0.4, s * 0.07, 0xB07A3E, 1); p.rrect(x - s * 0.32, y - s * 0.02 - b, s * 0.64, s * 0.04, s * 0.01, 0x8E5A2B, 1);
            p.rrect(x - s * 0.05, y - s * 0.04 - b, s * 0.1, s * 0.08, s * 0.02, 0xFFD60A, 1);
            star4(p, x + s * 0.34, y - s * 0.28, s * 0.07 * abs(sin(t * 3)), 0x0A84FF, 1); break; }
        case 335: { let a = t * 1.6, mx = x + cos(a) * s * 0.1, my = y + sin(a) * s * 0.06;   // ai_research: a report done: pages stacked, a lens sweeping over them, a tick
            for (let i = 2; i >= 0; i--) p.rrect(x - s * 0.26 + i * s * 0.05, y - s * 0.3 + i * s * 0.04, s * 0.4, s * 0.52, s * 0.05, i == 0 ? 0xF2F2F7 : 0x8E8E93, i == 0 ? 1 : 0.5);
            for (let i = 0; i < 4; i++) p.rrect(x - s * 0.21, y - s * 0.2 + i * s * 0.09, s * (i % 2 == 0 ? 0.3 : 0.22), s * 0.03, s * 0.015, 0x8E8E93, 1);
            p.ring(mx + s * 0.08, my, s * 0.1, s * 0.035, 0xBF5AF2, 1); p.line(mx + s * 0.15, my + s * 0.07, mx + s * 0.24, my + s * 0.16, s * 0.045, 0xBF5AF2, 1);
            star4(p, x + s * 0.3, y - s * 0.32, s * 0.07 * (0.5 + 0.5 * abs(sin(t * 3))), 0x64D2FF, 1); break; }
        case 336: { let k = clamp(frac(t * 0.4) * 1.5, 0, 1);   // ai_image: a picture appearing out of a sparkle
            p.rrect(x - s * 0.3, y - s * 0.26, s * 0.6, s * 0.52, s * 0.07, 0x2C2C2E, 1);
            p.rrect(x - s * 0.26, y - s * 0.22, s * 0.52, s * 0.44, s * 0.05, 0x5E5CE6, 0.2 + 0.8 * k);
            p.poly([x - s * 0.26, y + s * 0.22, x - s * 0.06, y + s * 0.22 - s * 0.24 * k, x + s * 0.1, y + s * 0.22], 0x30D158, k);
            p.circ(x + s * 0.12, y - s * 0.08, s * 0.06, 0xFFD60A, k);
            star4(p, x + s * 0.3 - k * s * 0.1, y - s * 0.28 + k * s * 0.1, s * 0.1 * (1 - 0.6 * k), 0xFFFFFF, 1); break; }
        case 337: { let k = frac(t * 0.4);   // ai_video: a clip made from a prompt: frames sliding past, a sparkle on the play button
            for (let i = 0; i < 3; i++) { let fx = x - s * 0.4 + ((i * 0.33 + k) % 1) * s * 0.8; p.rrect(fx - s * 0.12, y - s * 0.16, s * 0.24, s * 0.32, s * 0.04, i == 0 ? 0x5E5CE6 : i == 1 ? 0xBF5AF2 : 0x64D2FF, 0.35); }
            p.circ(x, y, s * 0.15, 0xFFFFFF, 1); p.poly([x - s * 0.05, y - s * 0.07, x - s * 0.05, y + s * 0.07, x + s * 0.08, y], 0x5E5CE6, 1);
            star4(p, x + s * 0.16, y - s * 0.16, s * 0.07 * abs(sin(t * 3.5)), 0xFFD60A, 1); break; }
        case 338: { for (let i = 0; i < 3; i++) { let k = clamp(frac(t * 0.35) * 3 - i * 0.7, 0, 1), ry = y - s * 0.2 + i * s * 0.17;   // ai_task: a task the assistant ran by itself: items ticked one by one
                p.ring(x - s * 0.24, ry, s * 0.06, s * 0.025, 0x8E8E93, 1 - k); p.circ(x - s * 0.24, ry, s * 0.07, 0x30D158, k);
                if (k > 0.5) p.polyline([x - s * 0.27, ry, x - s * 0.245, ry + s * 0.025, x - s * 0.2, ry - s * 0.03], s * 0.022, 0xFFFFFF, 1);
                p.rrect(x - s * 0.12, ry - s * 0.02, s * (i == 1 ? 0.3 : 0.4), s * 0.04, s * 0.02, 0xFFFFFF, 0.5 + 0.4 * k); }
            star4(p, x + s * 0.34, y - s * 0.32, s * 0.06 * abs(sin(t * 3)), 0xBF5AF2, 1); break; }
        case 339: { let k = frac(t * 0.5);   // ai_code: code written and checks passing: a terminal, lines typing, a green tick
            p.rrect(x - s * 0.36, y - s * 0.26, s * 0.72, s * 0.52, s * 0.06, 0x1C1C1E, 1); p.rrect(x - s * 0.36, y - s * 0.26, s * 0.72, s * 0.08, s * 0.04, 0x3A3A3C, 1);
            for (let i = 0; i < 3; i++) p.circ(x - s * 0.31 + i * s * 0.05, y - s * 0.22, s * 0.015, i == 0 ? 0xFF453A : i == 1 ? 0xFFD60A : 0x30D158, 1);
            p.line(x - s * 0.3, y - s * 0.1, x - s * 0.24, y - s * 0.06, s * 0.025, 0x30D158, 1); p.line(x - s * 0.24, y - s * 0.06, x - s * 0.3, y - s * 0.02, s * 0.025, 0x30D158, 1);
            for (let i = 0; i < 3; i++) { let w = clamp(k * 3 - i, 0, 1); p.rrect(x - s * 0.18, y - s * 0.08 + i * s * 0.08, s * (i == 1 ? 0.3 : 0.42) * w, s * 0.035, s * 0.017, i == 1 ? 0x64D2FF : 0xBF5AF2, 0.9); }
            if (k > 0.8) { p.circ(x + s * 0.28, y + s * 0.2, s * 0.09, 0x30D158, 1); p.polyline([x + s * 0.24, y + s * 0.2, x + s * 0.27, y + s * 0.24, x + s * 0.32, y + s * 0.16], s * 0.025, 0xFFFFFF, 1); } break; }
        case 340: { let k = clamp(frac(t * 0.33) * 2.4, 0, 1), e = k * k * (3 - 2 * k);   // bt_earbuds: Apple-style connect: the case lid swings up, both buds rise out and lean apart, a ring pulses
            for (let i = 0; i < 2; i++) { let r2 = frac(t * 0.6 + i * 0.5); p.ring(x, y, s * (0.32 + 0.14 * r2), s * 0.018, 0x0A84FF, (1 - r2) * 0.55 * e); }
            p.rrect(x - s * 0.2, y + s * 0.14 - e * s * 0.3, s * 0.4, s * 0.3 * e + s * 0.02, s * 0.08, 0x636366, 0.55);   // the lid, swung up behind
            for (let i = 0; i < 2; i++) { let d = i == 0 ? -1 : 1, hx = x + d * s * (0.05 + 0.12 * e), hy = y + s * 0.1 - e * s * 0.3;
                p.line(hx, hy + s * 0.04, hx - d * s * 0.03, hy + s * 0.24, s * 0.055, 0xFFFFFF, 1);   // stem
                p.circ(hx + d * s * 0.012, hy, s * 0.08, 0xFFFFFF, 1); }   // ear tip
            p.rrect(x - s * 0.24, y + s * 0.14, s * 0.48, s * 0.2, s * 0.09, 0xE5E5EA, 1);   // the case, in front of the stems
            p.circ(x, y + s * 0.23, s * 0.02, 0x30D158, 0.6 + 0.4 * sin(t * 4)); break; }   // the status light
        case 341: { let b = sin(t * 2.2) * s * 0.015, k = frac(t * 0.5);   // bt_overear: headphones settle on, sound waves on both sides
            p.arc(x, y + s * 0.04 + b, s * 0.26, 200, 140, s * 0.06, 0xE5E5EA, 1);
            for (let i = 0; i < 2; i++) { let d = i == 0 ? -1 : 1; p.rrect(x + d * s * 0.26 - s * 0.08, y - s * 0.02 + b, s * 0.16, s * 0.26, s * 0.07, 0xF2F2F7, 1); p.rrect(x + d * s * 0.26 - s * 0.04, y + s * 0.02 + b, s * 0.08, s * 0.18, s * 0.04, 0x8E8E93, 1);
                p.arc(x + d * s * 0.3, y + s * 0.11 + b, s * (0.14 + 0.08 * k), d > 0 ? -40 : 140, 80, s * 0.025, 0x0A84FF, 1 - k); }
            break; }
        case 342: { let pu = abs(sin(t * 5));   // bt_speaker: a speaker cone thumping, waves going out
            p.rrect(x - s * 0.18, y - s * 0.3, s * 0.36, s * 0.6, s * 0.08, 0x3A3A3C, 1);
            p.circ(x, y + s * 0.08, s * (0.12 + 0.015 * pu), 0x1C1C1E, 1); p.ring(x, y + s * 0.08, s * (0.12 + 0.015 * pu), s * 0.02, 0x8E8E93, 1); p.circ(x, y + s * 0.08, s * 0.04, 0x636366, 1);
            p.circ(x, y - s * 0.17, s * 0.05, 0x1C1C1E, 1);
            for (let i = 0; i < 2; i++) { let k = frac(t * 0.7 + i * 0.5); p.arc(x, y + s * 0.08, s * (0.24 + 0.12 * k), -40, 80, s * 0.025, 0x0A84FF, 1 - k); p.arc(x, y + s * 0.08, s * (0.24 + 0.12 * k), 140, 80, s * 0.025, 0x0A84FF, 1 - k); }
            break; }
        case 343: { let k = frac(t * 0.6), b = sin(t * 6) * s * 0.006;   // bt_car: the car connects: a car with a link pulsing above it
            p.rrect(x - s * 0.34, y + b, s * 0.68, s * 0.18, s * 0.07, 0x0A84FF, 1);
            p.poly([x - s * 0.22, y + b, x - s * 0.13, y - s * 0.13 + b, x + s * 0.13, y - s * 0.13 + b, x + s * 0.22, y + b], 0x0A84FF, 1);
            p.poly([x - s * 0.17, y - s * 0.01 + b, x - s * 0.11, y - s * 0.1 + b, x - s * 0.01, y - s * 0.1 + b, x - s * 0.01, y - s * 0.01 + b], 0xCDE6FF, 0.9);
            p.poly([x + s * 0.02, y - s * 0.01 + b, x + s * 0.02, y - s * 0.1 + b, x + s * 0.11, y - s * 0.1 + b, x + s * 0.17, y - s * 0.01 + b], 0xCDE6FF, 0.9);
            for (let i = 0; i < 2; i++) { let wx = x + (i == 0 ? -s * 0.2 : s * 0.2); p.circ(wx, y + s * 0.19, s * 0.07, 0x1C1C1E, 1); p.circ(wx, y + s * 0.19, s * 0.03, 0x8E8E93, 1); }
            p.arc(x, y - s * 0.2, s * (0.08 + 0.12 * k), 220, 100, s * 0.025, 0xFFFFFF, 1 - k); p.circ(x, y - s * 0.2, s * 0.025, 0xFFFFFF, 1); break; }
        case 278: {   // song_found: a song was recognised (Shazam, SoundHound, Pixel's Now Playing): rings of sound go out, the note answers
            for (let i = 0; i < 3; i++) { let k = frac(t * 0.55 + i / 3); p.ring(x, y, s * (0.2 + 0.3 * k), s * (0.018 + 0.028 * (1 - k)), i == 1 ? 0xBF5AF2 : 0x64D2FF, 0.95 * (1 - k) * Math.min(1, k * 6)); }
            let b = 1 + 0.08 * sin(t * 4.2), nx = x - s * 0.015, ny = y + s * 0.01;
            p.glow(nx, ny, s * 0.3, 0x5E5CE6, 0.55 + 0.15 * sin(t * 4.2));
            let h = s * 0.058 * b;
            p.circ(nx - s * 0.085, ny + s * 0.085, h, 0xFFFFFF, 1); p.circ(nx + s * 0.075, ny + s * 0.055, h, 0xFFFFFF, 1);
            p.line(nx - s * 0.035, ny + s * 0.085, nx - s * 0.035, ny - s * 0.11, s * 0.034, 0xFFFFFF, 1);
            p.line(nx + s * 0.125, ny + s * 0.055, nx + s * 0.125, ny - s * 0.14, s * 0.034, 0xFFFFFF, 1);
            p.line(nx - s * 0.035, ny - s * 0.11, nx + s * 0.125, ny - s * 0.14, s * 0.055, 0xFFFFFF, 1);
            break; }
        default: { p.circ(x, y, s * 0.2, 0xFFFFFF, 0.5 + 0.5 * sin(t * 3)); }
    }
}

const SWEEP = new Set(["rotation", "app_updated", "refund", "timezone", "time_changed", "compass", "alarm_clock", "stopwatch", "globe", "mention", "watch", "ig_reel_audio", "dc_online", "dc_call", "tg_voice_chat", "tg_self_destruct", "sc_replay", "ms_location_live", "hourglass", "saver", "cool", "hot", "ig_story", "ig_close_friends", "ig_story_reply", "ig_mention_story", "ig_highlight", "ig_live", "story", "live", "sc_story", "sc_group_story", "sc_spotlight", "tg_story", "tg_live_story", "tg_video_message", "sync", "dc_voice_join", "dc_stream_live", "ig_note", "ms_note", "wa_status", "wa_video_note", "wa_live_location", "wa_disappearing", "wa_view_once"]), WIPE = new Set(["stocks_up", "stocks_down", "heart_rate", "typing", "comment", "tg_poll", "ms_poll", "todo", "news", "dc_forum", "dc_thread", "tg_topic", "train", "bus", "ride", "delivery_food", "out_for_delivery", "ms_seen", "sms", "email", "flight", "bike", "walking", "running", "steps", "tg_voice_message", "ms_voice", "voicemail", "podcast", "audiobook", "music_note", "ig_reel_audio", "video", "film", "tv", "sc_snap_video", "dc_soundboard", "message", "sms", "ms_message", "tg_message", "ig_dm", "sc_chat", "dc_dm", "wa_message", "wa_voice", "wa_video", "wa_group", "wa_reply", "wa_edited"]);
/** the same as the phone: a faded grey copy, its real colours over the part that is done (prog below 0: a band of colour runs over it) */
function progressIcon(ctx, id, x, y, s, t, prog, up, doneAge) {
  const n = NAMES_[id] || '', mode = SWEEP.has(n) ? 1 : WIPE.has(n) ? 2 : 0, p = new Pen(ctx), half = s * 0.56, r = s, W = 1e5;
  if (prog >= 1) { const a = doneAge || 0, pop = 1 + 0.12 * Math.exp(-a * 5) * Math.sin(a * 18); p.zoom(x, y, pop); icon(p, id, x, y, s, t); p.back(); return; }
  ctx.save(); ctx.filter = 'grayscale(1)'; ctx.globalAlpha = 0.32; icon(p, id, x, y, s, t); ctx.restore();
  ctx.save(); ctx.beginPath();
  if (mode == 1) { const st = prog < 0 ? t * 260 : -90, sw = prog < 0 ? 120 : 360 * prog; ctx.moveTo(x, y); ctx.arc(x, y, r, st * PI / 180, (st + Math.max(0.5, sw)) * PI / 180); ctx.closePath(); ctx.moveTo(x + s * 0.31, y); ctx.arc(x, y, s * 0.31, 0, 2 * PI); }
  else if (mode == 2) { if (prog < 0) { const bx = x - half - s * 0.3 + frac(t * 0.8) * (2 * half + s * 0.6); ctx.rect(bx - s * 0.3, -W, s * 0.6, 2 * W); } else { const lv = x - half + 2 * half * prog, amp = s * 0.03; ctx.moveTo(x - W, y - s); for (let i = 0; i <= 20; i++) ctx.lineTo(lv + Math.sin(t * 6 + i * 0.63) * amp, y - s + 2 * s * i / 20); ctx.lineTo(x - W, y + s); ctx.closePath(); } }
  else { if (prog < 0) { const u = frac(t * 0.8), by = up ? y + half + s * 0.3 - u * (2 * half + s * 0.6) : y - half - s * 0.3 + u * (2 * half + s * 0.6); ctx.rect(-W, by - s * 0.3, 2 * W, s * 0.6); }
         else { const lv = up ? y + half - 2 * half * prog : y - half + 2 * half * prog, amp = s * 0.03, edge = up ? y + W : y - W; ctx.moveTo(x - s, edge); for (let i = 0; i <= 20; i++) ctx.lineTo(x - s + 2 * s * i / 20, lv + Math.sin(t * 6 + i * 0.63) * amp); ctx.lineTo(x + s, edge); ctx.closePath(); } }
  ctx.clip(); icon(p, id, x, y, s, t); ctx.restore();
}
const NAMES_ = ['airplane_on', 'airplane_off', 'dnd_on', 'dnd_off', 'torch_on', 'torch_off', 'hotspot', 'bt_on', 'bt_off', 'location_on', 'location_off', 'nfc', 'saver', 'dark_mode', 'light_mode', 'rotation', 'usb', 'headset', 'mic_on', 'cam_on', 'screenshot', 'storage_full', 'hot', 'cool', 'full_charge', 'wireless', 'fast_charge', 'unplug', 'critical_bat', 'vpn', 'wifi_connect', 'mobile_data', 'cast', 'timezone', 'time_changed', 'app_installed', 'app_updated', 'app_removed', 'system_update', 'sync', 'message', 'email', 'missed_call', 'voicemail', 'video_call', 'group_call', 'meeting', 'like', 'follow', 'comment', 'mention', 'live', 'story', 'share', 'reaction', 'typing', 'sms', 'bell_badge', 'contact', 'dating', 'delivery_food', 'ride', 'package', 'out_for_delivery', 'delivered', 'order_placed', 'shopping_bag', 'coupon', 'sale', 'coin_in', 'coin_out', 'bank', 'card_payment', 'stocks_up', 'stocks_down', 'crypto', 'bill_due', 'refund', 'wallet', 'gift', 'flight', 'boarding', 'train', 'bus', 'bike', 'walking', 'running', 'turn_left', 'turn_right', 'straight', 'u_turn', 'roundabout', 'parking', 'fuel', 'ev_station', 'hotel', 'compass', 'map', 'heart_rate', 'workout', 'steps', 'sleep', 'meditation', 'water', 'medicine', 'food', 'coffee', 'calories', 'birthday', 'party', 'fireworks', 'music_note', 'podcast', 'audiobook', 'news', 'game', 'trophy', 'school', 'alarm_clock', 'stopwatch', 'hourglass', 'calendar', 'reminder', 'todo', 'file', 'photo', 'video', 'film', 'tv', 'smart_home', 'doorbell', 'security', 'warning', 'key', 'lock', 'emergency', 'umbrella', 'rocket', 'globe', 'ai', 'translate', 'printer', 'nearby_share', 'qr', 'watch', 'ig_story', 'ig_close_friends', 'ig_story_reply', 'ig_reel', 'ig_post', 'ig_carousel', 'ig_like_double_tap', 'ig_comment_like', 'ig_live', 'ig_dm', 'ig_vanish', 'ig_note', 'ig_broadcast', 'ig_collab', 'ig_tag', 'ig_mention_story', 'ig_follow_request', 'ig_remix', 'ig_highlight', 'ig_message_request', 'ig_reel_audio', 'ig_screenshot', 'sc_snap_photo', 'sc_snap_video', 'sc_chat', 'sc_opened', 'sc_screenshot', 'sc_replay', 'sc_streak', 'sc_streak_ending', 'sc_snap_map', 'sc_spotlight', 'sc_story', 'sc_group_story', 'sc_my_ai', 'sc_call', 'sc_memories', 'sc_snapscore', 'sc_lens', 'sc_bitmoji', 'sc_added', 'dc_server', 'dc_dm', 'dc_mention', 'dc_everyone', 'dc_voice_join', 'dc_voice_leave', 'dc_stage', 'dc_stream_live', 'dc_event', 'dc_friend_request', 'dc_reaction', 'dc_thread', 'dc_forum', 'dc_boost', 'dc_nitro_gift', 'dc_activity', 'dc_soundboard', 'dc_highlights', 'dc_online', 'dc_role', 'dc_call', 'tg_message', 'tg_secret_chat', 'tg_self_destruct', 'tg_channel_post', 'tg_voice_chat', 'tg_video_message', 'tg_voice_message', 'tg_poll', 'tg_quiz', 'tg_stars', 'tg_gift', 'tg_story', 'tg_live_story', 'tg_scheduled', 'tg_reminder', 'tg_bot', 'tg_mini_app', 'tg_boost', 'tg_premium', 'tg_saved', 'tg_topic', 'tg_sticker', 'tg_reaction', 'tg_location_live', 'tg_joined', 'ms_message', 'ms_vanish', 'ms_reaction', 'ms_poll', 'ms_plan', 'ms_location_live', 'ms_room', 'ms_watch_together', 'ms_nickname', 'ms_theme', 'ms_e2ee', 'ms_screenshot', 'ms_note', 'ms_game', 'ms_payment', 'ms_voice', 'ms_seen', 'wa_message', 'wa_group', 'wa_voice', 'wa_photo', 'wa_video', 'wa_video_note', 'wa_document', 'wa_sticker', 'wa_location', 'wa_live_location', 'wa_contact', 'wa_poll', 'wa_reaction', 'wa_reply', 'wa_mention', 'wa_status', 'wa_call', 'wa_video_call', 'wa_missed_call', 'wa_channel', 'wa_community', 'wa_view_once', 'wa_disappearing', 'wa_event', 'wa_payment', 'wa_pinned', 'wa_edited', 'wa_deleted', 'wa_e2ee', 'song_found', 'download', 'upload', 'gd_upload', 'gd_download', 'gd_share', 'gd_comment', 'gd_access', 'gp_backup', 'gp_backup_done', 'gp_memories', 'gp_free_space', 'gf_clean', 'gf_transfer', 'gm_mail', 'gmeet_call', 'gcal_event', 'gtasks_done', 'gkeep_reminder', 'gmaps_location_share', 'gmaps_offline', 'gmaps_leave', 'gplay_update', 'gplay_installed', 'gplay_protect', 'gemini_reply', 'gpay_received', 'gyt_upload', 'gyt_download', 'gphone_screen', 'emochi_reply', 'emochi_image', 'janitor_reply', 'janitor_story', 'wifi_switch', 'incognito_tabs', 'private_tabs', 'waifu_reply', 'waifu_image', 'waifu_group', 'moe_reply', 'moe_image', 'moe_video', 'moe_voice', 'moe_group', 'yt_video', 'yt_short', 'yt_live', 'yt_premiere', 'yt_reply', 'yt_heart', 'yt_post', 'yt_milestone', 'rd_upvote', 'rd_trending', 'li_profile_view', 'li_job', 'ai_research', 'ai_image', 'ai_video', 'ai_task', 'ai_code', 'bt_earbuds', 'bt_overear', 'bt_speaker', 'bt_car'];
return { Pen, kindOf, weather, scene, ringer, wifi, buds, rec, pin, tick, callWaves, lowBattery, charge, icon, progressIcon, NAMES: ['airplane_on', 'airplane_off', 'dnd_on', 'dnd_off', 'torch_on', 'torch_off', 'hotspot', 'bt_on', 'bt_off', 'location_on', 'location_off', 'nfc', 'saver', 'dark_mode', 'light_mode', 'rotation', 'usb', 'headset', 'mic_on', 'cam_on', 'screenshot', 'storage_full', 'hot', 'cool', 'full_charge', 'wireless', 'fast_charge', 'unplug', 'critical_bat', 'vpn', 'wifi_connect', 'mobile_data', 'cast', 'timezone', 'time_changed', 'app_installed', 'app_updated', 'app_removed', 'system_update', 'sync', 'message', 'email', 'missed_call', 'voicemail', 'video_call', 'group_call', 'meeting', 'like', 'follow', 'comment', 'mention', 'live', 'story', 'share', 'reaction', 'typing', 'sms', 'bell_badge', 'contact', 'dating', 'delivery_food', 'ride', 'package', 'out_for_delivery', 'delivered', 'order_placed', 'shopping_bag', 'coupon', 'sale', 'coin_in', 'coin_out', 'bank', 'card_payment', 'stocks_up', 'stocks_down', 'crypto', 'bill_due', 'refund', 'wallet', 'gift', 'flight', 'boarding', 'train', 'bus', 'bike', 'walking', 'running', 'turn_left', 'turn_right', 'straight', 'u_turn', 'roundabout', 'parking', 'fuel', 'ev_station', 'hotel', 'compass', 'map', 'heart_rate', 'workout', 'steps', 'sleep', 'meditation', 'water', 'medicine', 'food', 'coffee', 'calories', 'birthday', 'party', 'fireworks', 'music_note', 'podcast', 'audiobook', 'news', 'game', 'trophy', 'school', 'alarm_clock', 'stopwatch', 'hourglass', 'calendar', 'reminder', 'todo', 'file', 'photo', 'video', 'film', 'tv', 'smart_home', 'doorbell', 'security', 'warning', 'key', 'lock', 'emergency', 'umbrella', 'rocket', 'globe', 'ai', 'translate', 'printer', 'nearby_share', 'qr', 'watch', 'ig_story', 'ig_close_friends', 'ig_story_reply', 'ig_reel', 'ig_post', 'ig_carousel', 'ig_like_double_tap', 'ig_comment_like', 'ig_live', 'ig_dm', 'ig_vanish', 'ig_note', 'ig_broadcast', 'ig_collab', 'ig_tag', 'ig_mention_story', 'ig_follow_request', 'ig_remix', 'ig_highlight', 'ig_message_request', 'ig_reel_audio', 'ig_screenshot', 'sc_snap_photo', 'sc_snap_video', 'sc_chat', 'sc_opened', 'sc_screenshot', 'sc_replay', 'sc_streak', 'sc_streak_ending', 'sc_snap_map', 'sc_spotlight', 'sc_story', 'sc_group_story', 'sc_my_ai', 'sc_call', 'sc_memories', 'sc_snapscore', 'sc_lens', 'sc_bitmoji', 'sc_added', 'dc_server', 'dc_dm', 'dc_mention', 'dc_everyone', 'dc_voice_join', 'dc_voice_leave', 'dc_stage', 'dc_stream_live', 'dc_event', 'dc_friend_request', 'dc_reaction', 'dc_thread', 'dc_forum', 'dc_boost', 'dc_nitro_gift', 'dc_activity', 'dc_soundboard', 'dc_highlights', 'dc_online', 'dc_role', 'dc_call', 'tg_message', 'tg_secret_chat', 'tg_self_destruct', 'tg_channel_post', 'tg_voice_chat', 'tg_video_message', 'tg_voice_message', 'tg_poll', 'tg_quiz', 'tg_stars', 'tg_gift', 'tg_story', 'tg_live_story', 'tg_scheduled', 'tg_reminder', 'tg_bot', 'tg_mini_app', 'tg_boost', 'tg_premium', 'tg_saved', 'tg_topic', 'tg_sticker', 'tg_reaction', 'tg_location_live', 'tg_joined', 'ms_message', 'ms_vanish', 'ms_reaction', 'ms_poll', 'ms_plan', 'ms_location_live', 'ms_room', 'ms_watch_together', 'ms_nickname', 'ms_theme', 'ms_e2ee', 'ms_screenshot', 'ms_note', 'ms_game', 'ms_payment', 'ms_voice', 'ms_seen', 'wa_message', 'wa_group', 'wa_voice', 'wa_photo', 'wa_video', 'wa_video_note', 'wa_document', 'wa_sticker', 'wa_location', 'wa_live_location', 'wa_contact', 'wa_poll', 'wa_reaction', 'wa_reply', 'wa_mention', 'wa_status', 'wa_call', 'wa_video_call', 'wa_missed_call', 'wa_channel', 'wa_community', 'wa_view_once', 'wa_disappearing', 'wa_event', 'wa_payment', 'wa_pinned', 'wa_edited', 'wa_deleted', 'wa_e2ee', 'song_found', 'download', 'upload', 'gd_upload', 'gd_download', 'gd_share', 'gd_comment', 'gd_access', 'gp_backup', 'gp_backup_done', 'gp_memories', 'gp_free_space', 'gf_clean', 'gf_transfer', 'gm_mail', 'gmeet_call', 'gcal_event', 'gtasks_done', 'gkeep_reminder', 'gmaps_location_share', 'gmaps_offline', 'gmaps_leave', 'gplay_update', 'gplay_installed', 'gplay_protect', 'gemini_reply', 'gpay_received', 'gyt_upload', 'gyt_download', 'gphone_screen', 'emochi_reply', 'emochi_image', 'janitor_reply', 'janitor_story', 'wifi_switch', 'incognito_tabs', 'private_tabs', 'waifu_reply', 'waifu_image', 'waifu_group', 'moe_reply', 'moe_image', 'moe_video', 'moe_voice', 'moe_group', 'yt_video', 'yt_short', 'yt_live', 'yt_premiere', 'yt_reply', 'yt_heart', 'yt_post', 'yt_milestone', 'rd_upvote', 'rd_trending', 'li_profile_view', 'li_job', 'ai_research', 'ai_image', 'ai_video', 'ai_task', 'ai_code', 'bt_earbuds', 'bt_overear', 'bt_speaker', 'bt_car'] };
})();
