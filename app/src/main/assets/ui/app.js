/* Liquid Notch settings app. Liquid Dark glass UI in a WebView; every value is saved by the phone side (window.LN). */
(function () {
'use strict';
const LN = window.LN || window.LNMock;
let S = JSON.parse(LN.get()), ST = JSON.parse(LN.status());
const $ = s => document.querySelector(s);
const esc = s => String(s == null ? '' : s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const K = { blue: '#0A84FF', purple: '#BF5AF2', green: '#30D158', orange: '#FF9F0A', pink: '#FF375F', red: '#FF453A', teal: '#40C8E0', cyan: '#64D2FF', indigo: '#5E5CE6', yellow: '#FFD60A', mint: '#63E6E2', gray: '#8E8E93', brown: '#AC8E68' };
const PALETTE = [0xFF000000, 0xFF1C1C2E, 0xFFFF453A, 0xFFFF6B5E, 0xFFFF9F0A, 0xFFFFB86B, 0xFFFFD60A, 0xFFFFF27A, 0xFFB5F23D, 0xFF30D158, 0xFF00C7A0, 0xFF63E6E2, 0xFF40C8E0, 0xFF64D2FF, 0xFF0A84FF, 0xFF3D5AFE, 0xFF5E5CE6, 0xFF9B7BFF, 0xFFBF5AF2, 0xFFE36BFF, 0xFFFF6FD8, 0xFFFF375F, 0xFFFF8FA3, 0xFFC7365F, 0xFFAC8E68, 0xFFD9B88F, 0xFF8E8E93, 0xFFC7C7CC, 0xFFE5E5EA, 0xFFFFFFFF];   // v8.1: 30 colours (was 16)
const hex = c => '#' + ((c >>> 0) & 0xFFFFFF).toString(16).padStart(6, '0');
const TABS = [['home', 'Island', 'island', K.blue], ['features', 'Features', 'grid', K.purple], ['setup', 'Setup', 'shield', K.green], ['more', 'More', 'gear', K.orange]];
let tab = 0, stack = [], apps = null, demoKind = 'music';

function put(k, v) { S[k] = v; try { LN.put(k, JSON.stringify(v)); } catch (e) { } if (document.querySelector('.hero')) preview(); }
function act(name, arg) { try { return LN.action(name, arg == null ? '' : String(arg)); } catch (e) { return ''; } }
function toast(t) { const el = $('#toast'); el.textContent = t; el.classList.add('show'); clearTimeout(toast.t); toast.t = setTimeout(() => el.classList.remove('show'), 1900); }
const onOff = k => S[k] ? 'ON' : 'OFF';

// ---------------- building blocks (Liquid Dark .setcard / .setrow) ----------------
const tile = (ic, c) => `<span class="tile" style="--t:${c}">${IC[ic] || ''}</span>`;
const card = (...rows) => `<div class="setcard">${rows.join('')}</div>`;
const head = t => `<div class="sethead">${esc(t)}</div>`;
const note = (t, w) => `<p class="note${w ? ' w' : ''}">${t}</p>`;
const tx = (t, s) => `<span class="tx"><b>${esc(t)}</b>${s ? `<span>${s}</span>` : ''}</span>`;
const tg = (k, ic, c, t, s) => `<div class="setrow tap" data-tg="${k}">${ic ? tile(ic, c) : ''}${tx(t, s)}<span class="toggle${S[k] ? ' on' : ''}"></span></div>`;
const nav = (ic, c, t, val, go, s) => `<button class="setrow" data-go="${go}">${tile(ic, c)}${tx(t, s)}${val != null ? `<span class="val${val === 'ON' ? ' on' : ''}">${esc(val)}</span>` : ''}<span class="chev">${IC.chev}</span></button>`;
const actRow = (ic, c, t, s, a, arg, right) => `<button class="setrow" data-act="${a}" data-arg="${esc(arg || '')}">${tile(ic, c)}${tx(t, s)}${right || `<span class="chev">${IC.chev}</span>`}</button>`;
const range = (t, k, min, max, unit) => `<div class="setrow col"><div class="rowhead"><span>${esc(t)}</span><span class="vlab" data-vl="${k}">${S[k]}${unit}</span></div>
  <div class="slide"><button class="pm" data-pm="-1" data-k="${k}">−</button><input type="range" data-rg="${k}" data-u="${unit}" min="${min}" max="${max}" value="${S[k]}"><button class="pm" data-pm="1" data-k="${k}">+</button></div></div>`;
/** a choice: up to 3 short options = the sliding glass control; more or longer ones wrap as chips, so every option fits and can be tapped */
const seg = (t, k, opts) => { const long = opts.length > 3 || opts.join('').length > 24;
  return `<div class="setrow col">${t ? `<div class="rowhead"><span>${esc(t)}</span></div>` : ''}${long
    ? `<div class="segwrap" data-segw="${k}">${opts.map((o, i) => `<button class="${(S[k] | 0) === i ? 'on' : ''}" data-sw="${i}">${esc(o)}</button>`).join('')}</div>`
    : `<div class="seg" data-seg="${k}">${opts.map((o, i) => `<button class="${S[k] === i ? 'on' : ''}">${esc(o)}</button>`).join('')}</div>`}</div>`; };
const colors = (t, k, auto) => `<div class="setrow col"><div class="rowhead"><span>${esc(t)}</span></div><div class="sw" data-sw="${k}">${auto ? `<button class="auto${S[k] === 0 ? ' on' : ''}" data-v="0">Auto</button>` : ''}${PALETTE.map(c => `<button data-v="${c | 0}" class="${(S[k] | 0) === (c | 0) ? 'on' : ''}" style="background:${hex(c)}"></button>`).join('')}</div></div>`;
const field = (t, s, k, ph, multi) => `<div class="setrow col">${tx(t, s)}${multi ? `<textarea class="field" rows="4" data-fd="${k}" placeholder="${esc(ph)}">${esc(S[k])}</textarea>` : `<input class="field" data-fd="${k}" value="${esc(S[k])}" placeholder="${esc(ph)}">`}</div>`;
const button = (label, a, arg, color, ghost) => `<div class="setrow col"><button class="btn${ghost ? ' ghost' : ''}" style="${color ? '--b:' + color : ''}" data-act="${a}" data-arg="${esc(arg || '')}">${label}</button></div>`;
const step = (ic, c, t, s, ok, a, arg) => `<div class="setrow">${tile(ic, c)}${tx(t, s)}${ok ? `<span class="ok">✓</span>` : `<button class="btn small" data-act="${a}" data-arg="${arg || ''}">Allow</button>`}</div>`;
const top = (title, right) => `<div class="top"><button class="gbtn" data-back="1">${IC.back}</button><h2>${esc(title)}</h2>${right || '<span class="sp"></span>'}</div>`;

// ---------------- the island preview (same sizes / colours as the real island) ----------------
function islandHTML(kind) {
  const w = S.w, h = S.h, notch = S.style === 1, big = S.autoExpand ? S.expandAmt : 0;
  const widths = { bt: w + 150, idle: w, music: w + big, notif: w + 170, call: w + 130, charge: w + big, timer: w + big + 10, weather: w + big, sport: w + 150, down: w + 150, up: w + 150, speed: w + 130, otp: w + 210, pay: w + 210, ring: w + 120 };
  const W = Math.min(widths[kind] || w, 360), r = notch ? `0 0 ${h / 2}px ${h / 2}px` : (h / 2 * S.radius / 100) + 'px';
  let bg = '#000';
  if (S.bg === 1) bg = 'linear-gradient(180deg,rgba(30,30,38,.97),rgba(5,5,7,.98))';
  if (S.bg === 2) bg = hex(S.bgColor);
  if (S.bg === 3) bg = `linear-gradient(180deg,${hex(S.bgColor)},${hex(S.bgColor2)})`;
  if (S.bg === 4) bg = 'transparent';
  const op = S.bg === 4 ? 0 : S.bgAlpha / 100, clear = S.bg === 4 || S.bgAlpha < 55;
  const fg = hex(S.textColor), fonts = ['inherit', '"Roboto Condensed",Arial Narrow,sans-serif', 'Georgia,serif', 'ui-monospace,monospace', '"Comic Sans MS",cursive'];
  const wave = `<span class="wave" style="--wc:${S.waveColor ? hex(S.waveColor) : K.cyan}"><i></i><i></i><i></i><i></i><i></i></span>`;
  const inner = {
    idle: S.idleInfo === 1 ? `<span class="mid"><b>11:06</b></span><span class="big">44%</span>` : `<span class="cam"></span>`,
    music: `<span class="ic" style="background:conic-gradient(from 200deg,#2ac3ff,#a0ffe1,#0a7bb4,#2ac3ff)"></span><span class="mid"></span>${wave}`,
    notif: `<span class="ic round" style="background:linear-gradient(135deg,#30d158,#1a9e44)">${IC.msg}</span><span class="mid"><b>Ruby</b><span>See you at 7? 🎤</span></span>`,
    call: `<span class="ic" style="color:${K.green}">${IC.phone}</span><span class="mid"><b>Ai Hoshino</b></span><span class="big" style="color:${K.green}">0:42</span>`,
    charge: `<span class="ic" style="color:${hex(S.chargeColor)}">${IC.bolt}</span><span class="mid"></span><span class="pct" style="color:${hex(S.chargeColor)}">44%</span>`,
    weather: `<canvas class="lvic" width="60" height="60" data-lv="weather:9:0"></canvas><span class="mid"></span><span class="big">24°</span>`,
    ring: `<canvas class="lvic" width="60" height="60" data-lv="ringer:2"></canvas><span class="mid"><b>Silent mode</b></span>`,
    timer: `<span class="ic" style="color:${K.orange}">${IC.timer}</span><span class="mid"><b>Focus</b></span><span class="big" style="color:${K.orange}">24:59</span>`,
    down: `<span class="ic bob" style="color:${K.cyan}">${IC.dl}</span><span class="mid"><b>photo-backup.zip</b><span>Chrome · 1 min left</span></span><span class="big">62%</span>${ring(62, K.cyan)}`,
    up: `<span class="ic bob up" style="color:${K.orange}">${IC.backup}</span><span class="mid"><b>Uploading 3 files</b><span>Drive · 40 s left</span></span><span class="big">38%</span>${ring(38, K.orange)}`,
    speed: `<span class="ic" style="color:${K.cyan}">${IC.dl}</span><span class="mid"><b>8.4 MB/s</b></span><span class="ic" style="color:${K.orange}">${IC.backup}</span><span class="big">320 KB/s</span>`,
    otp: `<span class="ic round" style="background:linear-gradient(135deg,#0A84FF,#5E5CE6)">${IC.lock}</span><span class="mid"><b>HDFC Bank</b><span>Your OTP for login</span></span><span class="big" style="color:${K.cyan};font-size:1rem;letter-spacing:2px;font-weight:800">482913</span><span class="big" style="color:${K.cyan};font-size:.85rem;margin-left:-4px">⧉</span>`,
    bt: `<canvas class="lvic" width="60" height="60" data-lv="icon:${window.Lively ? Math.max(0, Lively.NAMES.indexOf(['bt_earbuds', 'bt_earbuds', 'bt_overear', 'bt_speaker', 'bt_car', 'bt_earbuds'][S.btLook || 0] || 'bt_earbuds')) : 0}"></canvas><span class="mid"><b>Ruby's Buds</b><span>Connected</span></span>${S.btRing === false ? '' : '<span class="big" style="font-size:.85rem">82%</span>' + ring(82, K.green)}`,
    pay: `<span class="ic round" style="background:linear-gradient(135deg,#30D158,#0a8f3c)">${IC.check}</span><span class="mid"><b>Ruby Hoshino</b><span>Received via UPI</span></span><span class="big" style="color:${K.green};font-size:1rem;font-weight:800">+₹500</span>`
  }[kind] || '';
  return `<div class="isl${S.glassEdge ? ' glassy' : ''}${clear ? ' clear' : ''}" data-w="${W}" style="--h:${h}px;--ix:0px;left:clamp(${W / 2 + 6}px, calc(50% + ${+S.demoX || 0}px), calc(100% - ${W / 2 + 6}px));width:${W}px;height:${h}px;border-radius:${r};top:${(notch ? 0 : 8) + (+S.demoY || 0)}px;background:none;color:${fg};font-family:${fonts[S.font] || 'inherit'};font-size:${S.textSize}%"><i class="bgl" style="background:${bg};opacity:${op}"></i>${inner}</div>`;
}
/** the clock and battery in the preview fade out while a wide island would cover them (Display › Preview › Fade the clock), like on an iPhone */
const heroWide = kind => { if (S.demoSb === false) return false; const t = document.createElement('div'); t.innerHTML = islandHTML(kind); const W = +(t.firstChild && t.firstChild.dataset.w) || 0; return (+S.demoY || 0) < 26 && W / 2 + Math.abs(+S.demoX || 0) > 112; };   // the clock sits about 70 px in from each side of a ~380 px preview
function hero() {
  const kinds = [['idle', 'Idle'], ['music', 'Music'], ['notif', 'Notification'], ['call', 'Call'], ['charge', 'Charging'], ['down', 'Download'], ['up', 'Upload'], ['speed', 'Net speed'], ['otp', 'OTP'], ['pay', 'Payment'], ['weather', 'Weather'], ['ring', 'Silent mode'], ['timer', 'Timer'], ['bt', 'Headphones']];
  return `<div class="hero${heroWide(demoKind) ? ' wide' : ''}"><div class="sb"><span>11:06</span><span>5G ▮ 44%</span></div>${islandHTML(demoKind)}
    <div class="demo">${kinds.map(([k, l]) => `<button class="chip${k === demoKind ? ' on' : ''}" data-kind="${k}">${l}</button>`).join('')}<button class="chip" data-act="demo" data-arg="__kind">${IC.play.replace('<svg', '<svg style="width:12px;height:12px"')} On my screen</button></div></div>`;
}
const ring = (v, c) => `<svg viewBox="0 0 20 20" style="width:calc(var(--h) * .62);height:calc(var(--h) * .62);flex:none"><circle cx="10" cy="10" r="8" stroke="rgba(255,255,255,.2)" stroke-width="2.6"/><circle cx="10" cy="10" r="8" stroke="${c}" stroke-width="2.6" stroke-dasharray="${v * .503} 99" transform="rotate(-90 10 10)"/></svg>`;
function preview() { document.querySelectorAll('.hero').forEach(h => { h.classList.toggle('wide', heroWide(demoKind)); const old = h.querySelector('.isl'); if (!old) return; const t = document.createElement('div'); t.innerHTML = islandHTML(demoKind); old.replaceWith(t.firstChild); }); }

// ---------------- pages ----------------
const P = {};
P.home = () => {
  const need = !(ST.a11y && ST.listener);
  return `<h1 class="large">Liquid Notch</h1><p class="lead">Every feature free · open source · no ads</p>${hero()}
  ${need ? card(`<button class="setrow" data-tabgo="2">${tile('warn', K.red)}${tx('Finish setup', 'Turn on the island (accessibility) and notification access.')}<span class="chev">${IC.chev}</span></button>`) : ''}
  ${card(tg('enabled', 'island', K.indigo, 'Enable Liquid Notch', ST.running ? 'The island is on your screen' : 'Turns on after Setup step 1'))}
  ${head('Simple switches')}${card(tg('autoHide', 'eyeoff', K.blue, 'Auto hide when nothing happens', 'Optional. The island disappears after the time below when nothing is going on (idle, or music on pause) and comes back for anything new.'), range('Hide after', 'autoHideSec', 2, 60, ' s'),
    tg('plain', 'island', K.gray, 'Plain island (no colours)', 'No glow, glass rim or app colours around or inside the island: just black, or see-through if Look › Background is Clear.'),
    tg('border', 'border', K.orange, 'Screen edge light', 'The coloured light that runs around the edges of your screen when a notification arrives. Turn off for none.'),
    tg('haptic', 'hand', K.pink, 'Haptics', 'Small vibrations when you tap, long press or swipe the island and press its buttons. Strength: Look › Haptics.'))}
  ${head('Island')}${card(nav('display', K.red, 'Display', null, 'display', 'Size, position, shape, auto expand'),
    nav('palette', K.purple, 'Look & Text Style', null, 'look', 'Glass, colours, font'),
    nav('stack', K.blue, 'Other Notch Settings', null, 'other', 'Dual notch, auto hide, lock screen'),
    nav('hand', K.orange, 'Gestures', null, 'gestures', 'Tap, double tap, long press, swipes'),
    nav('eyeoff', K.indigo, 'Hide Notch In Apps', nApps('hideApps'), 'apps:hideApps'))}
  ${head('Quick')}${card(nav('quick', K.indigo, 'Quick Controls', onOff('quick'), 'quick'), nav('ring', K.teal, 'Camera Ring', ['OFF', 'Battery', 'Light', 'Both'][S.ringMode] || 'OFF', 'ring', 'Battery ring or notification light around the camera'))}`;
};
P.features = () => `<h1 class="large">Features</h1><p class="lead">Everything the island can show. All free.</p>
  ${card(nav('star', K.orange, 'Live animations', ((window.Lively && Lively.NAMES.length) || 344) + 33 + '', 'anims', 'A moving picture for every kind of event and app'), nav('spark', K.pink, 'Smart Island', '29 more', 'extras', 'Uploads, downloads, net speed, OTP codes, payments, timers, calendar…'), nav('eyeoff', K.blue, 'No double pop-ups', S.hideAll ? 'All apps' : nApps('hidePkgs'), 'popups', 'Only the island shows notifications, not the system pop-up too'))}
  ${card(nav('bell', K.green, 'Notification', onOff('notif'), 'notif'), nav('phone', K.green, 'Call', onOff('call'), 'call'), nav('music', K.pink, 'Music Player', onOff('music'), 'music'),
    nav('bolt', K.green, 'Charging Animation', onOff('charge'), 'charge'), nav('bt', K.blue, 'Bluetooth Connection', onOff('bt'), 'bt'))}
  ${card(nav('cloud', K.cyan, 'Weather Prediction', onOff('weather'), 'weather'), nav('ball', K.red, 'Live Football Score', onOff('soccer'), 'sports'), nav('bat', K.orange, 'Live Cricket Score', onOff('cricket'), 'sports'),
    nav('hoop', K.orange, 'Live Basketball Score', onOff('nba'), 'sports'), nav('baseball', K.purple, 'Live Baseball Score', onOff('mlb'), 'sports'), nav('hockey', K.indigo, 'Live Hockey Score', onOff('nhl'), 'sports'))}
  ${card(nav('border', K.orange, 'Screen Edge Light', onOff('border'), 'border', 'The coloured light around your screen edges'), nav('track', K.yellow, 'Live Order Tracking', onOff('track'), 'track'),
    nav('timer', K.orange, 'Timers, Alarms & Recording', onOff('timers'), 'timers'), nav('alert', K.red, 'System Live Alerts', onOff('alerts'), 'alerts'), nav('unlock', K.mint, 'Unlock Animation', onOff('unlock'), 'unlock'))}`;
P.setup = () => {
  const p = ST;
  return `<h1 class="large">Setup</h1><p class="lead">${p.a11y && p.listener ? 'All set. The rest is optional.' : 'Two switches and Liquid Notch is ready.'}</p>
  ${head('Needed')}${card(step('island', K.cyan, '1 · Accessibility (the island)', 'First: it draws the island, and then it can show you what to tap for the rest.', p.a11y, 'open', 'accessibility'),
    step('bell', K.pink, '2 · Notification access', 'Notifications, music, timers, deliveries and calls from apps.', p.listener, 'open', 'listener'),
    step('battery', K.orange, '3 · Run in the background', 'So Android never closes the island.', p.battery, 'open', 'battery'),
    step('bolt', K.yellow, '4 · Background activity & auto launch', 'Your phone\'s own switches (Battery usage): so it never stops the island.', stepDone('bgactivity'), 'open', 'bgactivity'),
    step('eyeoff', K.blue, '5 · No double pop-ups', 'Full notification control: only the island pops up, not the system too.', p.linked, 'link', ''))}
  ${p.sdk >= 33 ? note('Switch greyed out ("Restricted setting")? Open App info › ⋮ › <b>Allow restricted settings</b>, then try again. Normal for apps installed from GitHub.', true) : ''}
  ${card(actRow('info', K.gray, 'Open App info', 'For "Allow restricted settings" and battery', 'open', 'appinfo'))}
  ${head('Recommended')}${card(step('phone', K.green, 'Phone & calls', 'Caller name, answer / end, after-call messages', p.phone, 'ask', 'phone'),
    p.sdk >= 31 ? step('bt', K.blue, 'Nearby devices', 'Bluetooth names and battery', p.bt, 'ask', 'bt') : '',
    p.sdk >= 33 ? step('bell', K.red, 'Notifications', 'Update news and call reminders', p.notif, 'ask', 'notif') : '',
    step('refresh', K.teal, 'Install updates', 'Updates install from inside the app', p.install, 'open', 'install'))}
  ${head('Optional')}${card(step('display', K.yellow, 'Change system settings', 'Brightness and rotate in Quick Controls', p.write, 'open', 'write'),
    step('moon', K.indigo, 'Do not disturb access', 'DND and silent mode in Quick Controls', p.dnd, 'open', 'dnd'),
    step('eyeoff', K.red, 'Call blocker', 'Block numbers; shows who is calling (Android 10+)', p.blocker, 'open', 'blocker'),
    step('pin', K.cyan, 'Location', 'Weather where you are (or type a city)', p.location, 'ask', 'location'),
    p.sdk >= 29 ? step('steps', K.green, 'Physical activity', "Today's steps in the idle island", p.activity, 'ask', 'activity') : '',
    step('timer', K.red, 'Calendar', 'A countdown before your next event', p.calendar, 'ask', 'calendar'),
    step('shot', K.purple, 'Photos', 'Screenshot preview in the island', p.photos, 'ask', 'photos'))}
  ${head('Help')}${card(nav('warn', K.pink, 'Notch disappears by itself?', null, 'alive'), nav('eyeoff', K.blue, 'Hide system (double) notification', null, 'popups'))}`;
};
P.more = () => `<h1 class="large">More</h1>
  ${banner()}
  ${head('Battery animation & info')}${card(nav('battery', K.green, 'Battery Info', null, 'battery'))}
  ${head('App')}${card(nav('refresh', K.orange, 'Check For Update', 'v' + ST.version, 'update'), nav('spark', K.pink, "What's New", null, 'whatsnew'),
    nav('backup', K.blue, 'Backup & Restore', null, 'backup'), nav('help', K.cyan, 'Help', null, 'help'), nav('info', K.gray, 'About', null, 'about'))}`;
const banner = () => `<div class="banner">${pic('app-logo-pic')}${noPic('app-logo-pic', `<span class="tile" style="--t:${K.indigo}">${IC.island}</span>`)}<span><b>Every feature is free</b><span>Open source (MIT) · no ads · no account</span></span></div>`;
const picUrl = f => (ST.base || '') + 'pic/' + f + '?v=' + ((ST.pics || {})[f] || 0);
/** every picture slot is always on the page: it shows your newest upload, swaps the moment it changes, and shows nothing when the folder is emptied */
const hasPic = f => !!(ST.pics && ST.pics[f]);
const pic = (f, cls, style) => `<img data-pic="${f}"${cls ? ` class="${cls}"` : ''} style="${style || ''}${hasPic(f) ? '' : ';display:none'}"${hasPic(f) ? ` src="${picUrl(f)}"` : ''} alt="">`;
const noPic = (f, html) => `<span data-nopic="${f}" style="display:${hasPic(f) ? 'none' : 'contents'}">${html}</span>`;   // shown only while there is no picture (the default logo)
const setOf = k => String(S[k] || '').split(',').filter(Boolean);
const nApps = k => { const n = setOf(k).length; return n + (n === 1 ? ' App' : ' Apps'); };

P.display = () => top('Display', `<button class="gbtn" data-act="resetDisplay">${IC.refresh}</button>`) + hero() +
  head('Style') + card(seg('', 'style', ['Island (pill)', 'Notch (from the top)'])) +
  head('Size') + card(range('Width', 'w', 60, 260, ' dp'), range('Height', 'h', 20, 56, ' dp'), range('Corner roundness', 'radius', 20, 100, '%'), range('Big island corners', 'bigRadius', 8, 48, ' dp')) +
  head('Position') + card(range('Horizontal', 'x', -200, 200, ' dp'), range('Vertical', 'y', -40, 120, ' dp')) + note('The island starts centred on your camera hole. Move it here if your phone needs it.') +
  head('Preview in this app') + card(range('Preview left / right', 'demoX', -120, 120, ' px'), range('Preview up / down', 'demoY', 0, 60, ' px'), tg('demoSb', 'eyeoff', K.gray, 'Fade the clock under a wide island', 'The little clock and battery in the preview fade out while the island would cover them.')) + note('Only moves the island in the picture at the top of this app, to fit your taste. The real island on your screen uses Position above.') +
  head('Auto expand notch') + card(tg('autoExpand', 'display', K.green, 'Auto expand active notch', 'Grows a little while something is going on, like music.'), range('How much', 'expandAmt', 0, 140, ' dp'),
    tg('notifExpand', 'bell', K.green, 'Auto expand notification', 'New notifications open in the big view.'), range('System alert width', 'aWidth', 60, 220, ' dp')) +
  head('Motion') + card(tg('bounce', 'spark', K.teal, 'Fluid bounce', 'A springy, liquid open and close.'), range('Animation speed', 'speed', 50, 200, '%')) +
  head('Haptics') + card(tg('haptic', 'hand', K.pink, 'Haptics', 'Small vibrations from the island: a tap, a long press (opening the app), a swipe, its buttons, something popping up. Off = none at all.'),
    seg('Strength', 'hapticStrength', ['Light', 'Medium', 'Strong']), tg('hapticTaps', 'hand', K.blue, 'On taps and buttons', 'Tap, play / pause, next, the progress line…'), tg('hapticAlerts', 'bell', K.orange, 'When something pops up', 'A notification, a call, an alert.'));
P.look = () => top('Look & Text Style') + hero() +
  head('Island') + card(seg('Background', 'bg', ['Black', 'Glass', 'Colour', 'Gradient', 'Clear']), range('Opacity', 'bgAlpha', 0, 100, '%'), colors('Colour', 'bgColor'), colors('Gradient end', 'bgColor2'), tg('plain', 'island', K.gray, 'Plain island (no colours)', 'No glow, rim or app colours: only black (or clear).'), tg('glassEdge', 'spark', K.cyan, 'Glass rim', 'A thin bright edge, like liquid glass.')) +
  head('Text style') + card(seg('Font', 'font', ['Default', 'Condensed', 'Serif', 'Mono', 'Casual']), colors('Text colour', 'textColor'), range('Text size', 'textSize', 70, 150, '%')) +
  head('Colours by app') + card(tg('autoColor', 'palette', K.purple, 'Auto colour by app', "The island takes each app's icon colour."), nav('palette', K.pink, 'Choose a colour per app', null, 'appcolors')) +
  head('Accent') + card(ST.sdk >= 31 ? tg('accentYou', 'palette', K.indigo, 'Material You', 'Use your wallpaper colour for sliders and buttons in the island.') : '', colors('Accent colour', 'accent'));
P.other = () => top('Other Notch Settings') + head('Multi notch') + card(tg('dual', 'stack', K.blue, 'Enable dual notch', 'A second notch when two things happen at once, like music and a timer.')) +
  head('Visibility & auto hide') + card(tg('hideLock', 'lock', K.purple, 'Hide notch on lock screen'), tg('lockPrivacy', 'eyeoff', K.indigo, 'Private on lock screen', 'Locked: the app name only, not the message.'),
    tg('autoHide', 'eyeoff', K.blue, 'Auto hide inactive notch', 'Hides when nothing is on; comes back for notifications and calls.'), range('Hide after', 'autoHideSec', 2, 60, ' s'),
    tg('mini', 'ring', K.blue, 'Keep mini notch visible', 'A small dot you can tap stays when the island hides.'), range('Mini notch size', 'miniSize', 6, 30, ' dp'),
    tg('keepNotif', 'bell', K.green, 'Keep notch visible for notifications', 'No auto hide while you have notifications.')) +
  card(tg('hideFg', 'eyeoff', K.red, 'Hide notch while that app is open', 'No notification or music island for the app you are using.'), tg('hideFull', 'display', K.orange, 'Hide in full screen', 'Videos and games (calls still show).'), tg('hideLand', 'rotate', K.teal, 'Hide in landscape')) +
  head('When nothing is going on') + card(tg('idleShow', 'island', K.gray, 'Show the idle island', 'Off: the island appears only when something happens.'), seg('Idle island shows', 'idleInfo', ['Nothing', 'Time & battery', "Today's steps", 'Net speed', 'Next alarm', 'Unread']));
P.gestures = () => top('Gestures') + card(seg('Single tap', 'gTap', ['Nothing', 'Big view', 'Open app']), seg('Double tap', 'gDouble', ['Nothing', 'Big view', 'Quick Controls', 'Open app', 'Play / pause']),
  seg('Long press', 'gLong', ['Nothing', 'Big view', 'Quick Controls', 'Open app']), seg('Swipe down', 'gSwipeDown', ['Nothing', 'Big view', 'Quick Controls']),
  seg('Swipe left / right', 'gSwipeSide', ['Nothing', 'Switch live activities']), tg('swipeBlank', 'eyeoff', K.gray, 'Blank page when swiping', 'After the last live activity comes an empty island: swipe to it and the notch stays blank even with music, downloads or notifications waiting (pop-ups still pass by). Swipe again to bring them back.'), seg('Swipe up', 'gSwipeUp', ['Nothing', 'Close / dismiss'])) + note('Swipe the island left / right (small or open) to go between live activities: the one you swipe to stays. Something new pops up in front; swipe back to yours any time. Long press opens the app behind what the island shows: the music app, the chat, Chrome for a download… With nothing on, it opens Quick Controls. (With "Long press: volume control" on, music uses the long press for volume.)');
P.notif = () => top('Notification') + hero() + card(tg('notif', 'bell', K.green, 'Enable notifications', 'Shows new notifications in the island. Tap to open, swipe up to close, reply right there.'), button('Play demo on my screen', 'demo', 'notif', K.blue)) +
  card(range('Show for', 'notifSec', 2, 20, ' s'), tg('notifExpand', 'stack', K.green, 'Open in the big view', 'Opens fully, with reply and buttons.'), tg('smartChips', 'spark', K.blue, 'Smart buttons', 'In the big view: Call for phone numbers, Open link for links, Copy text.'), tg('notifSilent', 'bell', K.gray, 'Include silent notifications'), tg('notifDedupe', 'check', K.green, 'Only real news', 'No pop-up when an app posts the same thing again: a message you read elsewhere, your own reply, an app restarting.'), tg('notifDnd', 'moon', K.indigo, 'Respect Do Not Disturb', 'What Do Not Disturb holds back waits in the shade without a pop-up.'), tg('notifOngoing', 'timer', K.gray, 'Include ongoing notifications', 'Usually off: things like "running in background".')) +
  card(nav('eyeoff', K.red, 'Blocked apps', nApps('notifBlock'), 'apps:notifBlock'), nav('palette', K.purple, 'Colour per app', null, 'appcolors'), nav('eyeoff', K.blue, 'Stop double pop-ups', null, 'popups'));
P.music = () => top('Music Player') + card(tg('music', 'music', K.pink, 'Enable music player', 'Control the music from the notch.')) +
  head('Preview') + `<div class="mplayer" style="margin-bottom:14px">${S.musicArtBg ? '<div class="bg"></div>' : ''}<div class="in"><div class="r"><span class="art"></span><div style="flex:1;min-width:0"><b style="display:block;font-size:1.2rem">Song Name</b><span style="display:block;opacity:.85">Artist</span><span style="display:block;opacity:.6;font-size:.78rem">Album Name</span></div>
    <span class="isl" style="position:static;transform:none;background:none;padding:0;--h:30px;width:auto;height:30px"><span class="wave" style="--wc:${S.waveColor ? hex(S.waveColor) : K.cyan}"><i></i><i></i><i></i><i></i><i></i></span></span></div>
    <div class="bar"><i></i></div><div class="times"><span>1:30</span><span>5:00</span></div>
    <div class="ctl">${IC.prev}<span class="pp">${IC.pause}</span>${IC.next}</div></div></div>` + note('Tap the music island while it plays to open this big player: play / pause, previous / next, 10 s back / forward and the progress line (tap or drag anywhere on it) work with every music app. Long press opens the music app.') +
  head('Other settings') + card(tg('musicVolPress', 'hand', K.purple, 'Long press: volume control', 'Press and hold the notch, then slide left / right.'), tg('musicArtBg', 'palette', K.green, 'Album photo as player background', 'Blurred album art behind the player.'), tg('musicSkip10', 'timer', K.orange, '10 s skip buttons', '10 s back and 10 s forward in the big player. Shown only when the playing app can jump inside a song.'),
    tg('musicOnlyAudio', 'music', K.blue, 'Only show while playing audio', 'Not for videos.'), range('Keep after pausing', 'musicPausedMin', 1, 60, ' min')) +
  head('Wave') + card(tg('musicWave', 'music', K.cyan, 'Wave bars', 'The moving bars next to the song, in the small and the open island. Off = no bars.'), seg('Wave style', 'wave', ['Bars', 'Line', 'Dots', 'Mirror', 'Spectrum', 'Pulse', 'Double line', 'Heartbeat', 'Blocks']), note('Auto colour follows the album cover: a white cover gives a white wave, a black or grey one silver, a colourful one its main colour.'), colors('Wave colour', 'waveColor', true)) +
  card(nav('eyeoff', K.red, 'Blocked apps for music', nApps('musicBlock'), 'apps:musicBlock')) + card(button('Play demo on my screen', 'demo', 'music', K.pink));
P.call = () => top('Call') + card(tg('call', 'phone', K.green, 'Enable call notch', 'Incoming and ongoing calls: answer, decline, speaker, mute, end. WhatsApp, Telegram and other calling apps too.'), button('Play demo on my screen', 'demo', 'call', K.green)) +
  (ST.phone ? '' : card(step('phone', K.green, 'Phone access', 'Needed for calls', false, 'ask', 'phone'))) +
  head('After a call') + card(tg('callAfter', 'msg', K.blue, 'After-call options', 'Call ended or missed: message, call back or a reminder in the island.'), tg('callReminder', 'timer', K.orange, 'Call reminders', '"Remind me in 15 min / 1 hour".'),
    field('Quick text replies', 'One per line. Your messaging app opens with it ready to send.', 'smsReplies', '', true)) +
  head('Call blocking') + card(step('eyeoff', K.red, 'Use Liquid Notch as call blocker', 'Needed for blocking and to see the number on Android 10+.', ST.blocker, 'open', 'blocker'),
    field('Blocked numbers', 'Separate with commas.', 'callBlock', '+91 98765 43210, 1800…'), tg('callBlockHidden', 'help', K.gray, 'Block hidden numbers'));
P.charge = () => top('Charging Animation') + card(tg('charge', 'bolt', K.green, 'Enable charging notch', 'Plug in: the island shows the battery with an animation.'), button('Play demo on my screen', 'demo', 'charge', K.green)) +
  head('Small charging animation') + `<div class="setcard"><div class="cgal">${['Ring', 'Battery', 'Liquid', 'Pulse', 'Glass', 'Bubbles', 'Orbit', 'Sparkles', 'Petals', 'Heartbeat', 'Freeze'].map((n, i) => `<button class="${S.chargeStyle === i ? 'on' : ''}" data-cs="${i}"><canvas width="104" height="104" data-cv="${i}"></canvas>${n}</button>`).join('')}</div></div>` +
  card(colors('Colour', 'chargeColor'), tg('chargeStay', 'bolt', K.green, 'Stay until unplugged', 'Charging stays on the island the whole time it charges (level and speed keep updating). Swipe the island left / right to see your other live activities. Off: it shows for the time below.'), range('Show for (when it does not stay)', 'chargeSec', 2, 15, ' s'), tg('chargeFull', 'display', K.purple, 'Full screen charging animation', 'A big animation over the screen when you plug in.'), button('Preview full screen', 'demo', 'fullcharge', K.blue, true)) +
  head('Alerts') + card(tg('lowBattery', 'battery', K.red, 'Low battery alert'), range('Low battery at', 'lowLevel', 5, 50, '%'), tg('fullAlert', 'check', K.green, 'Fully charged alert')) + card(nav('battery', K.green, 'Battery Info', null, 'battery'));
P.bt = () => top('Bluetooth Connection') + card(tg('bt', 'bt', K.blue, 'Enable Bluetooth notch', 'Earbuds, watches and car kits: name and battery when they connect.')) +
  hero() + head('Connect animation') + card(seg('', 'btLook', ['Auto', 'Earbuds', 'Headphones', 'Speaker', 'Car', 'Classic'])) + note('Auto picks by the device: earbuds pop out of their case, headphones, a speaker or your car. Or choose one for every device.') +
  `<div class="setcard"><div class="wxgal">${['bt_earbuds', 'bt_overear', 'bt_speaker', 'bt_car'].map(n => `<button class="plg" data-act="playAnim" data-arg="${n}"><canvas width="120" height="96" data-lv="icon:${window.Lively ? Math.max(0, Lively.NAMES.indexOf(n)) : 0}"></canvas><span>${pretty(n)}</span></button>`).join('')}</div></div>` +
  card(tg('btBig', 'display', K.green, 'Open big when it connects', 'Like on an iPhone: the island opens wide with the animation, the name and the battery, then closes by itself.'), tg('btRing', 'bolt', K.green, 'Battery ring', 'The battery level as a ring next to the name.')) +
  (ST.sdk >= 31 && !ST.bt ? card(step('bt', K.blue, 'Nearby devices', 'Needed for names and battery', false, 'ask', 'bt')) : '') +
  card(range('Show for', 'btSec', 2, 15, ' s'), button(ST.btImg ? 'Change Bluetooth picture' : 'Choose a Bluetooth picture', 'pickBt', '', K.purple), ST.btImg ? button('Remove picture', 'removeBt', '', '', true) : '') +
  note('Battery shows when the device tells Android its level (most earbuds and watches do).');
const WX = ['Clear', 'Mostly clear', 'Partly cloudy', 'Cloudy', 'Fog', 'Light rain', 'Heavy rain', 'Rain + snow', 'Snow', 'Thunderstorm', 'Windy'];
P.weather = () => top('Weather Prediction') + card(tg('weather', 'cloud', K.cyan, 'Weather', 'On: live weather in the notch, tap for the next hours. Off: no weather anywhere in the island (no icon, no pop-ups, no rain alerts).'),
    tg('weatherPop', 'bell', K.orange, 'Pop up when the weather changes', 'Clear to rain, cloudy to sunny, or 4° warmer or colder: the island shows the new sky for a moment.'),
    seg('Hours', 'clock24', ['12-hour (1 PM)', '24-hour (13:00)'])) +
  head('Animated weather (22 skies)') + `<div class="setcard"><div class="wxgal">${[0, 1].map(n => WX.map((x, k) => `<div><canvas width="120" height="96" data-lv="weather:${k}:${n}"></canvas><span>${x}${n ? ' · night' : ''}</span></div>`).join('')).join('')}</div></div>` +
  note('Small icon in the island, and when you open it the whole island becomes the sky: rain falling, snow, stars, lightning flashes, drifting clouds.') +
  `<div class="setcard"><canvas class="wxscene" width="680" height="300" data-lv="scene:9:0"></canvas></div>` +
  head('Source') + card(seg('Weather from', 'weatherSrc', ['Phone app + internet', 'Phone weather app', 'Internet only']), actRow('cloud', K.blue, 'Your weather app', 'Open your weather app now and then: the island reads the temperature, sky, high / low and the next hours from its screen while it is open (only that app), and uses them for 2 hours. Its weather notification works too, if your app has one.', 'open', 'weatherApp')) +
  head('Where') + card(`<div class="setrow col">${tx('City', S.weatherPlace ? 'Now: ' + esc(S.weatherPlace) : 'Type your city, then Find.')}<div style="display:flex;gap:8px"><input class="field" id="city" value="${esc(S.weatherCity)}" placeholder="Mumbai"><button class="btn small" data-act="city">Find</button></div></div>`,
    tg('weatherGps', 'pin', K.green, 'Use my location', 'Instead of the city.')) +
  head('Show') + card(tg('weatherF', 'cloud', K.orange, 'Fahrenheit'), tg('weatherTheme', 'palette', K.purple, 'Weather themes', "The island's colour follows the sky."), tg('weatherIdle', 'island', K.gray, 'Show when nothing else is on'),
    tg('rainAlert', 'rain', K.blue, 'Rain alert', 'A note in the island when rain is coming in the next 2 hours.'), button('Refresh now', 'refetch', '', K.cyan)) + note('Weather data by Open-Meteo.com (CC BY 4.0). Updated every 30 minutes, only while weather is on.');
const LEAGUES = [['eng.1', 'Premier League'], ['esp.1', 'LaLiga'], ['ita.1', 'Serie A'], ['ger.1', 'Bundesliga'], ['fra.1', 'Ligue 1'], ['uefa.champions', 'Champions League'], ['uefa.europa', 'Europa League'], ['usa.1', 'MLS'], ['ind.1', 'Indian Super League'], ['por.1', 'Primeira Liga'], ['ned.1', 'Eredivisie'], ['bra.1', 'Brasileirão'], ['fifa.world', 'World Cup'], ['uefa.euro', 'Euro'], ['sau.1', 'Saudi Pro League']];
P.sports = () => top('Live Scores') + card(tg('soccer', 'ball', K.red, 'Live Football Score'), tg('cricket', 'bat', K.orange, 'Live Cricket Score'), tg('nba', 'hoop', K.orange, 'Live Basketball Score', 'NBA'), tg('mlb', 'baseball', K.purple, 'Live Baseball Score', 'MLB'), tg('nhl', 'hockey', K.indigo, 'Live Hockey Score', 'NHL')) +
  head('Football leagues') + card(...LEAGUES.map(([id, n]) => `<div class="setrow tap" data-set="soccerLeagues" data-v="${id}">${tx(n)}<span class="toggle${setOf('soccerLeagues').includes(id) ? ' on' : ''}"></span></div>`)) +
  head('Show') + card(field('Favourite teams', 'Only these teams (commas). Empty = all live matches.', 'favTeams', 'Arsenal, IND, LAL'), tg('sportSmall', 'island', K.green, 'Always show score in small notch', 'Off: says how many matches are live.'), range('Switch match every', 'sportRotate', 3, 20, ' s'), button('Refresh now', 'refetch', '', K.red)) +
  note("Scores come from ESPN's public scoreboards: free but unofficial, so they can be late. Checked every minute while a match is live.");
P.border = () => top('Screen Edge Light') + card(tg('border', 'border', K.orange, 'Screen edge light', 'A coloured light runs around the edges of your screen when a notification arrives. Turn it off for no colours on the edges.'), button('Play demo on my screen', 'demo', 'border', K.orange)) +
  card(seg('Colours', 'borderColors', ['Rainbow', 'App colour', 'Accent']), range('Width', 'borderWidth', 1, 16, ' dp'), range('Speed', 'borderSpeed', 10, 200, '%'), range('Show for', 'borderSec', 1, 10, ' s'), range('Screen corner roundness', 'borderRadius', 0, 80, ' dp'));
P.track = () => top('Live Order Tracking') + card(tg('track', 'track', K.yellow, 'Enable live tracking', 'Food delivery, rides and parcels (Swiggy, Zomato, Uber, Amazon, Blinkit, Zepto…) and Android 16 Live Updates.')) +
  card(tg('nav', 'pin', K.blue, 'Navigation', 'Google Maps, Waze and others: next turn and distance.'), tg('downloads', 'dl', K.green, 'Downloads & progress', 'Downloads, uploads and installs with a progress ring.'));
P.timers = () => top('Timers & Alarms') + card(tg('timers', 'timer', K.orange, 'Timers, stopwatch & alarms', 'Countdown from your clock app; snooze or stop a ringing alarm.'), tg('aRecord', 'rec', K.red, 'Screen & voice recording', 'While the screen is recorded a red dot with the time stays in the island, like the iPhone. Voice recorders get a red timer.'));
P.alerts = () => top('System Live Alerts') + card(tg('alerts', 'alert', K.red, 'Enable live alerts', 'Short island messages when something on the phone changes.')) +
  `<div class="setcard"><div class="wxgal">${[['ringer:0', 'Sound on'], ['ringer:1', 'Vibrate'], ['ringer:2', 'Silent'], ['wifi:0', 'No internet'], ['wifi:1', 'Back online'], ['lowbat:0', 'Battery low'], ['buds:0', 'Earbuds'], ['rec:0', 'Recording'], ['pin:0', 'Arrived'], ['tick:0', 'Done'], ['call:0', 'Call']].map(([k, n]) => `<div><canvas width="120" height="96" data-lv="${k}"></canvas><span>${n}</span></div>`).join('')}</div></div>` +
  card(tg('aRinger', 'sound', K.blue, 'Sound mode', 'Silent, vibrate, sound on.'), tg('aHeadset', 'head', K.teal, 'Headphones'), tg('aMic', 'mic', K.orange, 'Microphone in use'), tg('aCam', 'cam', K.green, 'Camera in use'),
    tg('aTorch', 'torch', K.yellow, 'Torch'), tg('aAirplane', 'plane', K.orange, 'Airplane mode'), tg('aDnd', 'moon', K.indigo, 'Do not disturb'), tg('aNet', 'wifi', K.cyan, 'Internet lost / back'), tg('aRotate', 'spark', K.blue, 'Auto-rotate on / off'), tg('aRecord', 'rec', K.red, 'Recording', 'Screen recording: a red dot stays in the island the whole time'),
    range('Show for', 'aSec', 1, 8, ' s'), button('Play demo on my screen', 'demo', 'alert', K.red));
P.unlock = () => top('Unlock Animation') + card(tg('unlock', 'unlock', K.mint, 'Enable unlock animation', 'A little animation in the island when you unlock (face, fingerprint or PIN).'), button('Play demo on my screen', 'demo', 'unlock', K.mint)) +
  card(seg('Style', 'unlockStyle', ['Lock opens', 'Tick', 'Spin']), colors('Colour', 'unlockColor'));
const TILES = [['torch', 'Torch', 'torch', K.yellow], ['wifi', 'Wi-Fi', 'wifi', K.blue], ['bt', 'Bluetooth', 'bt', K.blue], ['dnd', 'Do not disturb', 'moon', K.indigo], ['ringer', 'Sound', 'sound', K.pink], ['rotate', 'Rotate', 'rotate', K.teal], ['shot', 'Screenshot', 'shot', K.purple],
  ['lock', 'Lock', 'lock', K.gray], ['power', 'Power menu', 'power', K.red], ['shade', 'Notifications', 'shade', K.green], ['data', 'Mobile data', 'data', K.green], ['location', 'Location', 'pin', K.cyan], ['search', 'Search', 'search', K.orange], ['timer', 'Timer', 'timer', K.orange], ['focus', 'Focus', 'spark', K.red]];
P.quick = () => top('Quick Controls') + card(tg('quick', 'quick', K.indigo, 'Enable Quick Controls', 'Long press the notch (or tap it when nothing is on): torch, Wi-Fi, DND, brightness, volume and app shortcuts.'),
  tg('volPanel', 'sound', K.blue, 'Notch volume', 'The volume keys show the volume in the island instead of the system panel.')) +
  head('Buttons') + card(...TILES.map(([k, n, ic, c]) => `<div class="setrow tap" data-set="quickTiles" data-v="${k}">${tile(ic, c)}${tx(n)}<span class="toggle${setOf('quickTiles').includes(k) ? ' on' : ''}"></span></div>`)) +
  card(nav('grid', K.pink, 'Shortcut apps', nApps('quickApps'), 'apps:quickApps')) + note('Wi-Fi and Bluetooth open Android\'s own panel (apps cannot switch them directly since Android 10).');
P.extras = () => top('Smart Island') + note('29 extra things the island shows. Everything is free; turn off what you do not want.') +
  head('Transfers & internet') + card(tg('fTransfer', 'dl', K.cyan, 'Upload & download animation', 'Chrome, Drive, Play Store, WhatsApp backups…: an arrow, the %, a ring and the time left.'),
    seg('Live internet speed', 'fSpeed', ['Off', 'While busy']), range('Show when faster than', 'speedMin', 50, 5000, ' KB/s'),
    tg('fNet', 'wifi', K.blue, 'Wi-Fi, mobile data, VPN & hotspot', 'Now on Wi-Fi (name), mobile data, VPN connected, hotspot on / off.')) +
  head('Phone status') + card(tg('fBtState', 'bt', K.blue, 'Bluetooth on / off'), tg('fLocation', 'pin', K.cyan, 'Location on / off'), tg('fSaver', 'battery', K.yellow, 'Battery saver on / off'),
    tg('fDark', 'moon', K.indigo, 'Dark / light mode switched'), tg('fUsb', 'data', K.teal, 'USB connected / removed'), tg('fStorage', 'stack', K.orange, 'Storage almost full', 'Once a day when less than 8% is free.'),
    tg('fHot', 'alert', K.red, 'Phone is hot'), range('Hot at', 'hotTemp', 38, 50, ' °C')) +
  head('Charging') + card(tg('fChargeSpeed', 'bolt', K.green, 'Charging speed', 'Fast charging and the current (mA) in the charging island.'), tg('fUnplug', 'bolt', K.gray, 'Unplug summary', '"Unplugged · +23% in 40 min".')) +
  head('One-time codes (OTP)') + card(tg('fOtp', 'lock', K.blue, 'OTP code catcher', 'Codes from Messages, WhatsApp, banks, Google, Amazon…: shown big in the island, ready to copy.'),
    tg('fOtpExpand', 'stack', K.blue, 'Open big with a Copy button', 'As soon as a code arrives: the code, Copy and Open.'),
    tg('otpTapCopy', 'check', K.cyan, 'Tap the island to copy', 'One tap on the small island copies the code. Long press opens the message.'),
    tg('fOtpAuto', 'data', K.indigo, 'Copy codes automatically', 'Every new code goes straight to the clipboard, marked private.'),
    range('Keep the code on the island', 'otpSec', 15, 300, ' s')) +
  note(ST.sdk >= 35 ? 'Android 15 and newer hide codes from apps that read notifications. Liquid Notch then reads the code from the notification popup (that is why the accessibility switch is needed), so keep heads-up popups on for your messages app.' : 'Works with any messages or banking app. Codes are never saved or sent anywhere.') +
  head('Messages & money') + card(
    tg('fPay', 'check', K.green, 'Payments', 'UPI / bank messages: +₹500 received in green, −₹250 paid in red.'),
    tg('fShot', 'shot', K.purple, 'Screenshot preview', 'A small picture of your screenshot; tap to open it.'), ST.photos ? '' : step('shot', K.purple, 'Photos permission', 'Needed for screenshot previews', false, 'ask', 'photos'),
    tg('fApps', 'grid', K.pink, 'Apps installed & updated', '"Instagram · Updated" with its icon.')) +
  head('Your day') + card(tg('fCalendar', 'timer', K.red, 'Next calendar event', 'A countdown in the island before it starts, then "Now".'), ST.calendar ? '' : step('timer', K.red, 'Calendar permission', 'Needed for events', false, 'ask', 'calendar'),
    range('Start the countdown', 'calLead', 5, 60, ' min before'), tg('fAlarmNote', 'bell', K.orange, 'Tomorrow\'s alarm', 'Unlock in the evening: "Alarm 07:30 · in 8 h 12 m".'),
    tg('fGoal', 'ball', K.red, 'Goal & wicket alerts', 'From the live scores you follow.'), range('Daily step goal (0 = off)', 'stepGoal', 0, 20000, ' steps'), range('Water reminder (0 = off)', 'waterMin', 0, 240, ' min')) +
  head('Timers') + card(range('Focus timer', 'focusMin', 5, 90, ' min'), range('Break after focus (0 = none)', 'breakMin', 0, 30, ' min'), button('Start focus now', 'demo', 'focus', K.red), button('1-minute test timer', 'demo', 'timer1', K.orange, true)) +
  note('Timer and Focus are also buttons in Quick Controls.') + card(button('Show a download on my screen', 'demo', 'download', K.cyan), button('Show an OTP code', 'demo', 'otp', K.blue, true), button('Show internet speed', 'demo', 'speed', K.teal, true));
const pretty = n => n.replace(/^(ig|sc|dc|tg|ms|wa)_/, '').replace(/_/g, ' ').replace(/^./, c => c.toUpperCase()).replace(/\bbt\b/i, 'Bluetooth').replace(/\bnfc\b/i, 'NFC').replace(/\busb\b/i, 'USB').replace(/\bvpn\b/i, 'VPN').replace(/\bai\b/i, 'AI').replace(/\bqr\b/i, 'QR').replace(/^Sms/, 'SMS').replace(/^Dm$/, 'DM').replace(/\bev\b/i, 'EV').replace(/\bdnd\b/i, 'Do not disturb');
const ANIM_GROUPS = [['System', 0, 40], ['Messages & social', 40, 60], ['Shopping & money', 60, 80], ['Travel & maps', 80, 98], ['Health & life', 98, 118], ['Time, files & media', 118, 129], ['Home, safety & more', 129, 145], ['Instagram', 145, 167], ['Snapchat', 167, 186], ['Discord', 186, 207], ['Telegram', 207, 232], ['Messenger', 232, 249], ['WhatsApp', 249, 278], ['Music', 278, 279], ['Downloads & uploads', 279, 281], ['Google apps', 281, 308], ['AI companions', 308, 312, 315, 323], ['More phone events', 312, 313], ['Private browsing', 313, 315], ['YouTube', 323, 331], ['Reddit & LinkedIn', 331, 335], ['AI assistants', 335, 340], ['Bluetooth', 340, 344]];
// a group can hold several stretches of the list: [name, from, to, from2, to2, …] (Emochi, Janitor, HiWaifu and Moescape are one group: AI companions)
const GI = r => { const o = []; for (let k = 0; k + 1 < r.length; k += 2) for (let x = r[k]; x < r[k + 1]; x++) o.push(x); return o; };
const GN = r => (window.Lively ? GI(r).map(x => Lively.NAMES[x]).filter(Boolean) : []);
P.anims = () => top('Live Animations') + card(tg('liveAnims', 'star', K.orange, 'Show live animations', 'Each notification and system event gets a moving picture that fits it: a scooter for food on the way, a plane for flights, a heart for likes…')) +
  note('Picked by what the notification says and which app sent it. Instagram, Snapchat, Discord, Telegram, Messenger and WhatsApp get their own feature animations (stories, streaks, voice channels, secret chats, vanish mode, voice notes, polls, blue ticks…). All drawn in code, at your screen\'s full speed.') +
  card(range('Each animation shows for at least', 'animSec', 8, 20, ' s')) + note('Every animation plays out before the island closes: at least this long, even when the notification itself is shorter.') +
  head('Explore') + card(nav('star', K.pink, 'Playground', '348', 'play', 'Just for fun: tap any animation and it plays in your notch.'), nav('search', K.blue, 'Where each animation shows up', '', 'where', 'Why and when each one plays, with real examples you can recreate.')) +
  head('Instagram Close Friends') + card(tg('igCatch', 'star', K.green, 'Catch the Close Friends tap', 'Instagram does not tell other apps when you tap Close Friends. With this on, Liquid Notch notices that one tap itself (an invisible spot over the button, only on the share screen) and passes it straight on to Instagram, so your Close Friends story shows the green ring.')) +
  head('Teach it') + card(nav('spark', K.green, 'Teach an animation', learnedList().length ? learnedList().length + ' taught' : '', 'teach', 'Pick an animation, then do the task once (share a Close Friends story, start a download…): that notification gets it from then on.')) +
  note('Tip: on an open notification in the island, tap its animation to change it: everywhere, or only for that app.') +
  head('Your animations') + card(tx('Tap any animation to choose another one for it, or turn it off', swapCount() ? `${swapCount()} changed` : 'All original'), ...(swapCount() ? [button('Put every animation back', 'swapReset', '', K.gray, true)] : [])) +
  ANIM_GROUPS.map(([g, ...r]) => head(g) + `<div class="setcard"><div class="wxgal">${GN(r).map((n, i) => { const to = swapOf(n);
    return `<button data-swap="${n}"><canvas width="120" height="96" data-lv="icon:${to && to !== 'off' && Lively.NAMES.indexOf(to) >= 0 ? Lively.NAMES.indexOf(to) : GI(r)[i]}"${to === 'off' ? ' style="opacity:.25"' : ''}></canvas><span>${pretty(n)}${to ? `<em class="swp">${to === 'off' ? 'off' : '→ ' + esc(pretty(to))}</em>` : ''}</span></button>`; }).join('')}</div></div>`).join('') +
  head('Weather (22)') + `<div class="setcard"><div class="wxgal">${WX.map((x, k) => `<div><canvas width="120" height="96" data-lv="weather:${k}:0"></canvas><span>${x}</span></div>`).join('')}</div></div>` +
  head('Charging (11)') + `<div class="setcard"><div class="wxgal">${['Glass', 'Bubbles', 'Orbit', 'Sparkles', 'Petals', 'Heartbeat', 'Freeze'].map((x, k) => `<div><canvas width="120" height="96" data-lv="charge:${k + 4}"></canvas><span>${x}</span></div>`).join('')}</div></div>`;
P.ring = () => top('Camera Ring') + card(seg('Around the camera', 'ringMode', ['Off', 'Battery', 'Notification light', 'Both'])) +
  card(range('Ring thickness', 'ringWidth', 1, 6, ' dp'), range('Ring gap', 'ringGap', 0, 12, ' dp'), colors('Notification light colour', 'ringColor', true)) +
  note('Shows around the camera hole when the island is hidden (auto hide, hidden in an app, or the idle island turned off). Battery: a ring that fills with your charge and turns while charging. Notification light: pulses in the app\'s colour while you have unread notifications.');
P.battery = () => { const b = JSON.parse(act('battery') || '{}'); const lv = b.level || 0;
  const c = lv <= 20 ? K.red : K.green;
  return top('Battery Info') + `<div class="setcard"><div class="batt"><svg class="ring" viewBox="0 0 100 100"><circle cx="50" cy="50" r="42" stroke="rgba(255,255,255,.15)" stroke-width="10"/><circle cx="50" cy="50" r="42" stroke="${c}" stroke-width="10" stroke-dasharray="${2.64 * lv} 999" transform="rotate(-90 50 50)"/></svg><span><b>${lv}%</b><span style="color:var(--text-2)">${esc(b.status || '')}</span>${b.full ? `<br><span style="color:${K.green};font-weight:700">${esc(b.full)}</span>` : ''}</span></div></div>` +
  card(...[['Plugged in', b.plugged], ['Health', b.health], ['Temperature', b.temp], ['Voltage', b.voltage], ['Technology', b.tech], ['Current', b.current], ['Estimated capacity', b.capacity], ['Charge cycles', b.cycles]].filter(x => x[1]).map(([k, v]) => `<div class="setrow"><span class="tx"><b style="font-weight:500">${k}</b></span><span class="val">${esc(v)}</span></div>`)); };
P.update = () => top('Check For Update') + card(`<div class="setrow">${tile('refresh', K.orange)}${tx('Liquid Notch ' + ST.version, 'Build ' + ST.build + (ST.repo ? ' · ' + esc(ST.repo) : ' · local build (no update repo)'))}</div>`, ST.updCheck || ST.updErr ? `<div class="setrow">${tx('Last check', esc(ST.updCheck || '') + (ST.updErr ? ' · Download: ' + esc(ST.updErr) : ''))}</div>` : '', button('Check now', 'checkUpdate', '', K.orange)) +
  note('Updates come from the GitHub repo\'s Releases. Liquid Notch checks every second (1000 ms) while your screen is on, whether the app is open or closed, and the new version downloads by itself.');
const NEW = ['Every feature free: notifications with reply, music, calls (answer, decline, speaker, mute, after-call messages, reminders, blocking), charging animations, Bluetooth battery, weather with rain alerts, live football / cricket / basketball / baseball / hockey, delivery and ride tracking, navigation, timers, alarms and recording, live alerts, unlock animation, flashy border, camera ring, Quick Controls and notch volume.', 'Dual notch with fluid bounce, auto hide with a mini notch, colour per app, Material You, liquid glass look from Liquid Dark.', 'Open source (MIT). No ads.'];
const NEW2 = ['Tap the music island: big album cover, song name, artist and album', 'Long press opens the app behind the island (music app, chat, Chrome download…)', 'Smart Island: 28 new things in the notch (Features › Smart Island)', 'Upload / download animation with % ring and time left', 'Live internet speed, Wi-Fi / mobile data / VPN / hotspot alerts', 'OTP code catcher with Copy, payments in green / red, screenshot preview', 'Bluetooth, location, battery saver, dark mode, USB, storage, hot phone alerts', 'Charging speed and unplug summary', "Timer and focus timer in Quick Controls, calendar countdown, tomorrow's alarm", 'Goal & wicket alerts, step goal, water reminder'];
const NEW3 = ['OTP codes: big code with Copy and Open; tap the island to copy', 'Works on Android 15+ (reads the code from the notification popup)', 'Finds Google G-123456, 123-456, letter codes, Hindi and more; ignores amounts, cards, PIN codes, promos', 'Optional: copy every code automatically (marked private)', 'Lock screen: codes come back after unlock', 'Smart buttons: Call, Open link, Copy text', 'Download complete ✓ instead of a stuck ring', 'No repeat pop-ups when chat apps refresh', 'Android 15: if codes do not show, switch Liquid Notch off and on in Accessibility once'];
const NEW4 = ['Swiping sideways now goes through every item on the island (before, it only switched between the first two)', 'A second OTP (after "Resend code") now replaces the old code on the island (it kept showing the first one)', 'An open notification no longer closes by itself while you read or reply when the app updates it', 'Notifications no longer get stuck on the island when it hides while open (screen off, full-screen apps)', 'No more vibration every second while the internet-speed island shows', 'Tapping the small second island brings exactly that item to the big island', 'Taps answer instantly when double tap is off (no ~300 ms wait)', 'Missed / ended call shows the right caller (it could show the previous one)', 'Download complete also for downloads with quiet notifications; no progress ring stuck at 99%', 'Calendar shows "Now" for the first 10 minutes only, not the whole meeting', 'Edge lighting: one glow for a burst of notifications instead of stacked full-screen windows', 'Night-time app updates: one "5 apps updated" instead of one pop-up per app', 'Settings work at once: step goal, steps in the idle island, calendar, water reminder, screenshot preview', 'Smoother and lighter: slider changes redraw once, the island no longer creates new graphics every frame, small animations run at 30 fps', 'Restoring a settings backup can no longer crash the app; backups hold your settings only', 'Your call block list works even with the call island turned off', 'Downloads close their files when the connection breaks'];
const NEW5 = ['Apple-style motion: every size change is a real spring (duration + bounce, Apple\'s model), lively when opening, calm when closing', 'Runs at your screen\'s full speed: 60, 90 or 120 fps, and asks for the top refresh rate while the island moves', 'Content morphs through a blur; new content pops in part by part on small springs', 'Press the island and it squishes; a new arrival gives it a jelly bump; a blocked call shakes it', 'Two things at once: the second island splits off as a liquid drop with a gooey bridge, and merges back the same way', 'Every notification animates in, system and silent ones too; each kind has its own flourish (messages wiggle, silent mode shakes, charging flashes, earbuds hop)', 'Chats (Instagram, WhatsApp, Telegram, Messages…) show the person\'s picture with the app\'s small badge', 'No double pop-ups: link once, choose apps (or all), and Android\'s own pop-up turns off for them; only the island shows them. Reset brings everything back', 'The link also lets the OTP island read codes on Android 15 and newer', 'Search box in every app list'];
const NEW6 = ['Animated weather: 11 conditions, day and night (22 skies): the sun turns and glows, clouds drift, rain and snow fall, lightning flashes, stars twinkle, fog drifts, wind blows', 'Open the weather island and the whole island becomes the sky, with animated hourly icons', 'Animated ring, vibrate and silent alerts (the bell swings, the phone shakes, the bell gets crossed out)', 'No internet and Back online animations, low battery blink, earbuds that pop in, a pulsing recording dot, a pin that drops when you arrive, a tick that draws itself', '7 new charging styles (11 in all): Glass, Bubbles, Orbit, Sparkles, Petals, Heartbeat, Freeze', 'Battery info when charging is open: temperature, voltage, health and current', 'All drawn in code (no picture files), sharp at any size, at your screen\'s full 60 to 120 fps; small idle icons rest after a few seconds to save battery', 'Settings show every animation live (Weather and System Live Alerts pages, island preview)'];
const NEW7 = ['145 new live-activity animations (175+ in all with weather and charging), each drawn in code at 60 to 120 fps', 'Every notification gets the one that fits, from what it says and which app sent it: a scooter for food on the way, a car for your ride, a van for parcels, hearts for likes, a plane for flights, a train, a runner, a heartbeat, a cake, a doorbell…', 'Tested on 42 real-style notifications (Swiggy, Uber, Amazon, Instagram, Paytm, Zerodha, IndiGo, IRCTC, Maps, Fit, Strava, YouTube, Duolingo, ChatGPT, Ring…)', 'System events animate too: airplane mode, do not disturb, torch, hotspot, Bluetooth, location, NFC, battery saver, dark mode, USB, headphones, microphone, camera, storage, hot phone, full charge, unplug, critical battery, VPN, Wi-Fi / mobile data, time zone, clock change, app installed / updated / removed', 'New Live Animations page (Features) plays all of them, with a switch'];
const NEW8 = ['104 feature animations for Instagram, Snapchat, Discord, Telegram and Messenger (no logos, the features themselves)', 'Instagram: story ring, close friends, story replies, story mentions, reels, posts, carousels, double-tap like, comment like, Live, DMs, vanish mode, Notes, broadcast channels, collabs, tags, follow requests, remix, original audio, highlights, message requests, screenshots', 'Snapchat: photo and video Snaps, chats, opened, screenshot, replay, streak flame, streak about to end (hourglass), Snap Map, Spotlight, stories, group stories, My AI, calls, Memories, Snapscore, Lenses, Bitmoji typing, new friends', 'Discord: servers, DMs, mentions, @everyone, voice channel join / leave with the speaking ring, Stage, Go Live, events, friend requests, reactions, threads, forums, server boosts, Nitro gifts, Activities, Soundboard, Highlights, online, roles, calls', 'Telegram: cloud chats, secret chats, self-destruct timers, channel posts with views, voice chats, round video messages, voice messages, polls, quizzes, Stars, gifts, stories, live stories, scheduled messages, reminders, bots, mini apps, boosts, Premium, Saved Messages, topics, stickers, reactions, live location, friends joining', 'Messenger: chats, vanish mode, reactions, polls, plans, live location, Rooms, watch together, nicknames, themes, end-to-end encryption, screenshots, Notes, games, payments, voice clips, seen', 'Picked from each notification\'s words for that app (69 more test cases, 111 in all, all passing)'];
const NEW9 = ['Screen recording: a red dot with the time now stays in the island the whole time the screen is recorded, like the iPhone (Android 15 tells Liquid Notch directly; older phones through the recorder\'s notice)', 'White album covers now give a white wave (it was blue), 9 wave styles, 30 colours, and 10 s back / forward buttons in the big player when the app supports it (switch in Music)', 'The island always shows the song playing now: when the next song starts by itself, its cover replaces the last one at once (no tap needed)', 'Music buttons fixed for every player (Liquid Dark, Spotify, Apple Music, Bitchord, YouTube Music…): the island follows the player you last pressed play in, checks each press worked and asks again in the player\'s own way if not, and a press is never lost while other live activities update', 'Taps, buttons and replies on every animation open the exact place in the app (the story, the chat, the order), with the notification as it is now', 'Swipe the island left / right (small or open) between live activities; new ones pop up in front, the one you pick stays', 'Charging stays until you unplug, with a new liquid default animation', 'Haptics everywhere (long press, taps, swipes, buttons, pop-ups) with Light / Medium / Strong, or off', 'Choose your animations: tap any in the gallery to swap it for another, or turn it off', 'Music wave bars can be turned off', 'Back much faster after "clear all"', 'Choices with many options wrap instead of being cut off, and the extra glass under the tab bar is gone', '29 WhatsApp animations (no logo, the features themselves): messages with blue ticks, groups, voice notes, photos, videos, round video notes, documents, stickers, location and live location, contacts, polls, reactions, replies, mentions, status, voice and video calls, missed calls, channels, communities, view once, disappearing messages, events, payments, pinned, edited and deleted messages, encryption', 'All on / All off on every app list (No double pop-ups, Hide notch in apps, Blocked apps…); with a search, only the apps shown change', 'Auto hide is on the Island page now and also hides when music is on pause (optional, off by default)', 'Plain island: a switch that takes every colour away from around and inside the island (glow, rim, app colours), leaving it black or clear', 'Screen edge light has a clear on/off switch on the Island page', 'Updates are smooth like Liquid Dark: tap OK and the installer opens; no more getting stuck or crashing after an update', 'Now under the MIT license: use, change and share it freely, just keep the copyright notice', 'Made with ♡ by Ai Hoshino ★: a Credits card and a little note in More › About.', 'Accessibility setup: every card can go back (Back to step 1, Back to step 2), like Liquid Dark', 'New setup step, like Liquid Dark: Allow background activity and Allow auto launch, on your phone\'s own Battery usage page (opened directly), with your own GIF from background-activity-gif-pic', 'A new version is found right away too: an open Liquid Notch checks for updates every 1000 ms (closed too: the island checks every 1000 ms while the screen is on), downloads it, checks it and shows the Update ready card with your update GIF; tap Install and your settings stay', 'Every picture and GIF changes right away: an open Liquid Notch checks one small file on GitHub every 1000 ms; every place a picture shows (the four setup cards, splash, popup, update card, About logo and credits, Notch disappears) swaps to your new upload at once, even inside a card that is already open, and shows nothing the moment its folder is emptied', 'Cards never clash: one card at a time, in order (an update first, then the setup steps, then your popup), never under the splash and never while you are in Settings for a step. Not now only skips a step until you open the app again; then it asks again, and once Accessibility is on each card takes you straight to the next setting', 'Setup comes first, one step at a time and Accessibility first: each step is a card with your own GIF on top, pictures of every tap (screenshots from a real phone, with bright marks in a different colour for each step) and a button that takes you there', 'Android 13+ "Restricted setting" handled step by step: open Accessibility once, then App info › ⋮ › Allow restricted settings (Liquid Notch knows when it is done and skips straight to the switch), then turn it on and allow full control', 'Then Notification access, Run in the background (with Battery usage › Allow background activity for OnePlus, Oppo, Realme, Xiaomi, Vivo, Samsung) and No double pop-ups (full notification control); once Accessibility is on, the island tells you what to tap while you are in Settings', 'Three new picture folders for those steps: accessibility-gif-pic, notification-access-gif-pic and full-control-gif-pic (background-allow-gif-pic is used on its step too); resend works for them', 'New app logo, splash and GitHub profile picture; a new logo still builds a new APK by itself, so every phone updates', 'Every progress fill is liquid now: colours rise with a rippling edge, and sound, video and text fill left to right with a rippling edge too', 'If Android disconnects notification reading, Liquid Notch reconnects it within a minute, so notifications keep reaching the island', 'Every animation now has its own colour pair: the grey and dark parts of all 249 named animations take vivid colours (Instagram pinks and oranges, Snapchat purple and blue, Discord blurple, Telegram blue, Messenger violet, and a pair for each kind of event), white outlines get a light tint, and weather, sound mode, Wi-Fi, earbuds and battery get their own colours too', 'Every animation shows an upload or download with its own colours, each in the way that fits it: clocks and circles fill around, charts, vehicles, sound and text fill left to right, everything else fills up like liquid', 'The 12 animations that nothing used to trigger now have their real events: auto-rotate switched (new setting), phone cooled down after being hot, wireless and fast charging, casting your screen, items in your cart, card payments, wallet top-ups, continue straight and head north on a route, movie tickets, new TV episodes, plus account locked and texts in the Messages app', 'Brighter, smoother colours: every coloured shape blends its colour softly (lighter at the top, deeper at the bottom) instead of one flat tone, and story rings (Instagram, close friends, Live, highlights, Snapchat and Telegram stories) are one continuous turning gradient instead of separate coloured bands', 'Every alert now fires only when the thing really happens: sound mode, headphones, airplane mode, Do Not Disturb, NFC, Bluetooth, battery saver and hotspot only on a real change (never repeated, never at start-up)', 'Battery low and critical at the moment it drops (not when you unplug an already-low phone); fully charged also for phones that stop at 80–85%; a loose cable no longer flashes unplugged and charging', 'Clock changed only for a real change (the network nudges it all the time); time zone only when the zone changes', 'Camera in use no longer fires for face unlock or the torch; microphone in use ignores the Hey Google listener and apps Android silences', 'Bluetooth: only your paired devices, and a one-second drop-out is not a disconnect', 'Internet: no internet also when Wi-Fi is connected but has no internet; back online only after you were told it was gone; no alerts while the screen is off or in airplane mode; Wi-Fi ↔ mobile data told once it settles', 'Calls: missed, declined, not answered, voicemail and the real talk time from the call log; internet calls (WhatsApp, Telegram…) say when they end; a missed-call notice is no longer taken for a live call', 'Notifications pop up only for real news: not when an app re-posts the same thing, adds your own reply, or brings back a message you already saw; Do Not Disturb is respected; codes are never shown twice', 'Alarms only when they ring (not Upcoming alarm or Snoozing); recording only while it records; download complete only when it really finished; calendar skips events you declined or that were cancelled', 'Chats: a friend\'s own words never pick the animation ("my streak is ending lol" is a chat, not a streak warning); the app\'s own wording does (Reacted ❤ to your message, 🎤 Voice message, sent you a Snap); shop and bank texts still show deliveries and payments', 'Word matching fixed: train is not in training, rain not in brain, party not in third-party, gate not in navigate; a person\'s email stays an email', 'Uploads and downloads use the animation itself as the progress, at full size: an Instagram story posting fills its own story ring, a reel fills up with colour, a voice clip\'s waves fill left to right, a download fills from the top; when it is done the animation pops; routes show the turn', 'No animation ever stands still: the ones that stopped after a second loop, every one keeps a soft breath, and after a while they slow down instead of freezing', 'Fixed: small alert islands showed the animation\'s code name as text instead of the animation; calls, alarms, timers, charging and speed now move too', '48 more tests (all passing)', 'One more animation, 312 in all: a song found by Shazam, SoundHound or Now Playing', 'The dots under the island are gone', 'Simpler player: no 10-second buttons, and the playing line only shows where the song is', 'Every animation checked: the notification\'s own channel decides first (a Chrome download is a download, never a globe), your uploads show what you tapped (a Close Friends story is the green ring), 6 wrong picks fixed', '33 new animations, 345 in all: downloads and uploads, Google Drive, Photos, Files, Gmail, Meet, Calendar, Tasks, Keep, Maps, Play Store, Gemini, Google Pay, YouTube, Phone, and Emochi and Janitor replies', 'No blinking: downloads update in place, open or closed', 'Notifications that used to go missing now show (same text twice, no text, group summaries, apps another notch app left on Silent)', 'Weather from your phone\'s own weather app, and it never gives up without a location', 'No double pop-ups: new chats are caught at once, every app for All, a backup file like Dynamic Notch, and Restore from a file (Dynamic Notch\'s too)', 'All on / All off light up blue for what the list really is', 'Teach an animation: pick one, do the task once, and that notification (its app, its kind, the button you tapped) gets it from then on', 'Tap the animation on an open live activity to change it: only here, everywhere, or none', 'Every animation plays out: at least 9 seconds each (8–20 in Live Animations), never a few seconds and gone', 'Playground: tap any of the 348 animations (315 live animations, 22 weather skies, 11 charging styles) and it plays in your notch', 'Where each animation shows up: why and when each plays, with tested examples you can recreate', 'Teach: Recent notifications with the animation each got and why, fixed in one tap; Try it on every rule; no duplicate rules; stray taps no longer spoil a rule', 'Instagram Close Friends for good: the button you tap decides every notification about your own story, and the ticked row on the Share sheet too', 'Weather from your phone\'s weather app (read from its screen while open), 12-hour hours, and a pop-up when the weather changes', 'New animations: switching Wi-Fi (2.4 / 5 GHz too), Chrome incognito tabs, Brave private tabs (348 in all)', 'Blank page: swipe past the last live activity and the notch stays blank', 'Downloads stay until done; torrent apps show as downloads with their % and time left', 'Video times from Chrome and Brave follow the video\'s speed and never show a wrong end time', 'Downloads and uploads in bright colour while they move, grey when paused or without internet', 'Close Friends found ten ways (the button, its id in any language, the ticked row, kept after the upload…), with Taps noticed in Teach to see it work', 'The button you tap also decides Snapchat, YouTube, WhatsApp, Telegram, Drive, Photos, Files and Play Store', 'Every animation re-checked from other apps, in chats, in capitals and with odd spacing: 71 that missed with double spaces now work'];
P.whatsnew = () => top("What's New") + card(`<div class="setrow col"><b>8.0: Only when it happens, always moving, setup that shows every tap</b>${NEW9.map(t => `<span class="qa">• ${t}</span>`).join('')}</div>`, `<div class="setrow col"><b>1.6.0: Social app features</b>${NEW8.map(t => `<span class="qa">• ${t}</span>`).join('')}</div>`, `<div class="setrow col"><b>1.5.0: Live animations for everything</b>${NEW7.map(t => `<span class="qa">• ${t}</span>`).join('')}</div>`, `<div class="setrow col"><b>1.4.0: Animated weather and alerts</b>${NEW6.map(t => `<span class="qa">• ${t}</span>`).join('')}</div>`, `<div class="setrow col"><b>1.3.0: Fluid like the Dynamic Island</b>${NEW5.map(t => `<span class="qa">• ${t}</span>`).join('')}</div>`, `<div class="setrow col"><b>1.2.1: Bug fixes and smoother island</b>${NEW4.map(t => `<span class="qa">• ${t}</span>`).join('')}</div>`, `<div class="setrow col"><b>1.2.0: Codes you can copy</b>${NEW3.map(t => `<span class="qa">• ${t}</span>`).join('')}</div>`, `<div class="setrow col"><b>1.1.0: Smart Island</b>${NEW2.map(t => `<span class="qa">• ${t}</span>`).join('')}</div>`, `<div class="setrow col"><b>1.0.0: first release</b>${NEW.map(t => `<span class="qa">• ${t}</span>`).join('')}</div>`);
const FAQ = [['The island does not show', 'Open Setup and make sure Accessibility and Notification access are on. On Android 13+ allow restricted settings first (App info › ⋮).'],
  ['It disappears after a while', 'Your phone closed it to save battery. Setup › Notch disappears by itself? has the steps for your phone.'],
  ['I see two pop-ups', 'Turn off the system pop-up for that app: Setup › Hide system (double) notification.'],
  ['The island is not on my camera', 'Island › Display › Position: move it with Horizontal and Vertical.'],
  ['Answer / decline does nothing', 'Allow Phone & calls in Setup. Some phones only let the phone app answer; then tap the island to open the call screen.'],
  ['No Bluetooth battery', 'The device must report its battery to Android. Some brands keep it inside their own app.'],
  ['Scores or weather missing', "They need the internet. Scores are from ESPN's free public feed and can be late."],
  ['Is it safe?', 'Liquid Notch is open source, has no ads and no tracking. It only goes online for weather, scores, your repo pictures and updates.']];
P.help = () => top('Help') + FAQ.map(([q, a]) => card(`<div class="setrow col"><b>${q}</b><span class="qa">${a}</span></div>`)).join('');
P.backup = () => top('Backup & Restore') + card(actRow('backup', K.blue, 'Copy settings', 'To paste somewhere safe', 'copy'), actRow('msg', K.teal, 'Share settings', 'Send them to yourself', 'share'), actRow('refresh', K.purple, 'Restore (paste)', 'Paste a backup', 'restoreSheet'), actRow('warn', K.red, 'Reset everything', 'Back to defaults', 'reset'));
P.about = () => top('About') + head('About') +   // laid out like Liquid Dark's About: the app, Check for updates, Credits, the credits GIF in the same card
  `<div class="setcard"><div class="setrow" style="gap:14px">${pic('app-logo-pic', '', 'width:56px;height:56px;border-radius:15px;flex:none;box-shadow:var(--spec-lite)')}${noPic('app-logo-pic', `<span class="tile" style="--t:${K.indigo};width:56px;height:56px;border-radius:15px">${IC.island}</span>`)}${tx('Liquid Notch', 'Version ' + esc(ST.version) + (ST.build ? ' · build ' + esc(String(ST.build)) : ''))}</div>` +
  `<button class="setrow" data-go="update"><span class="tx"><b>Check for updates</b><span>Look for a newer build on GitHub now.</span></span><span class="chev">${IC.chev}</span></button>` +
  `<div class="setrow"><span class="tx"><b>Credits</b><span class="credsub">♥︎★ Ai Hoshino <span class="credheart" aria-hidden="true">♥️</span><img class="credstar" alt="" aria-hidden="true" src="credstar.png"></span></span></div>` +
  (hasPic('credit-gif-pic') ? `<div class="credgif">${pic('credit-gif-pic', '', 'display:block;width:100%;border-radius:18px')}</div>` : pic('credit-gif-pic', '', 'display:block;width:100%;border-radius:18px')) + `</div>` +
  card(`<div class="setrow">${tile('heart', K.purple)}${tx('Made with ♡ by Ai Hoshino ★', 'Liquid Notch was made quietly, by one person. Thank you for using it.')}</div>`) +
  card(`<div class="setrow">${tile('heart', K.pink)}${tx('Free and open source', 'MIT license. Every feature is free. No ads, no account, no tracking.')}</div>`,
    ST.repo ? actRow('code', K.gray, 'Source code on GitHub', ST.repo, 'url', 'https://github.com/' + ST.repo) : '',
    actRow('cloud', K.cyan, 'Weather: Open-Meteo.com', 'CC BY 4.0', 'url', 'https://open-meteo.com/'), `<div class="setrow">${tile('ball', K.red)}${tx('Scores', "ESPN public scoreboards (unofficial)")}</div>`) +
  `<p style="text-align:center;color:var(--text-2);margin:18px 0 6px">I love you all. ☆</p><p style="text-align:center;color:var(--text-2);opacity:.6;font-size:.8rem;margin:0 0 20px">(That one's true. I've been practicing.)</p>`;
P.alive = () => top('Notch Disappears?') + pic('background-allow-gif-pic', '', 'width:100%;border-radius:22px;margin-bottom:14px;box-shadow:var(--spec-lite)') +
  note('Some phones close apps in the background to save battery, and the island goes with them. Do these once:') +
  card(step('battery', K.orange, '1 · Battery: Unrestricted', 'Let Liquid Notch run in the background.', ST.battery, 'open', 'battery'), step('bolt', K.yellow, '2 · Background activity & auto launch', 'Battery usage › Allow background activity and Allow auto launch.', stepDone('bgactivity'), 'open', 'bgactivity'), step('island', K.indigo, '3 · Accessibility still on', 'Some phones switch it off after an update.', ST.a11y, 'open', 'accessibility')) +
  card(`<div class="setrow col">${tx('On your ' + esc(ST.maker), keepAlive(ST.maker))}</div>`, actRow('info', K.gray, 'Open App info', '', 'open', 'appinfo'), actRow('globe', K.blue, 'More help for your phone', 'dontkillmyapp.com', 'url', 'https://dontkillmyapp.com/' + String(ST.maker || '').toLowerCase()));
function keepAlive(m) { m = String(m || '').toLowerCase();
  if (/xiaomi|redmi|poco/.test(m)) return 'Settings › Apps › Manage apps › Liquid Notch › Autostart on, Battery saver › No restrictions. In Recents, pull down on Liquid Notch to lock it.';
  if (/samsung/.test(m)) return 'Settings › Battery › Background usage limits › Never sleeping apps › add Liquid Notch.';
  if (/oneplus|oppo|realme/.test(m)) return 'Settings › Battery › Battery usage › Liquid Notch › Background activity and Auto launch → On.';
  if (/vivo|iqoo/.test(m)) return 'Settings › Battery › Background power consumption › Liquid Notch › Allow; i Manager › Autostart.';
  if (/huawei|honor/.test(m)) return 'Settings › Battery › App launch › Liquid Notch › Manage manually: all three on.';
  return 'Settings › Apps › Liquid Notch › Battery › Unrestricted.'; }
P.popups = () => top('No Double Pop-ups') +
  note("Android shows its own pop-up as well as the island, so you see the same notification twice. Link Liquid Notch once and choose apps: their system pop-up turns off and only the island shows them. The notification still arrives with its sound and stays in the notification shade.") +
  (ST.linked
    ? card(tg('hideAll', 'eyeoff', K.blue, 'Stop double pop-ups for all apps', 'Calls and alarms always keep their full-screen pop-up.'),
           nav('grid', K.purple, 'Choose apps', nApps('hidePkgs'), 'apps:hidePkgs'),
           button('Reset (bring all system pop-ups back)', 'unhide', '', K.red, true)) +
      head('Backup file') + card(actRow('backup', K.green, 'Save the old settings now', 'Download › Liquid Notch › notif_setting_liquid_notch.json (saved by itself after each change too)', 'saveBackup', ''),
        actRow('refresh', K.orange, 'Restore from a file', "Liquid Notch's file, or Dynamic Notch's Download › dynamic_island › notif_setting_dynamic_island.json: apps that went quiet after using another notch app get their notifications back", 'restorePopups', '')) +
      note('Linked. Turning an app off here puts its pop-up back exactly as it was.')
    : card(`<div class="setrow col">${tx('Step 1: tap Allow', 'Android opens "Choose a device to be managed by Liquid Notch" with nearby Wi-Fi networks.')}${tx('Step 2: pick any network', 'Any one works. Nothing is sent to it and nothing changes on your Wi-Fi; Android only uses it to make the link.')}${tx('Step 3: choose apps', 'Then pick the apps whose system pop-up you do not want.')}</div>`,
           button('Allow', 'link', '', K.blue)) +
      note('Bonus: the link also lets Liquid Notch read one-time codes on Android 15 and newer, so the OTP island always has the code.')) +
  head('Or turn pop-ups off by hand') + card(`<div class="setrow col">${tx('On your ' + esc(ST.maker), popupHow(ST.maker))}</div>`) +
  head("Open an app's notification settings") + `<div class="setcard" id="applist" data-mode="notifset">${appRows('notifset')}</div>`;
function popupHow(m) { m = String(m || '').toLowerCase();
  if (/samsung/.test(m)) return 'Settings › Notifications › Notification pop-up style › Brief → None, or per app: App notifications › an app › turn off Pop-up.';
  if (/xiaomi|redmi|poco/.test(m)) return 'Settings › Notifications & status bar › App notifications › an app › turn off Floating notifications.';
  if (/oneplus|oppo|realme/.test(m)) return 'Settings › Notifications & status bar › Manage notifications › an app › turn off Banners.';
  if (/vivo|iqoo/.test(m)) return 'Settings › Notifications & status bar › an app › turn off Floating notifications.';
  return 'Settings › Notifications › App notifications › an app › its categories › turn off Pop on screen.'; }
P.appcolors = () => top('Colour per app') + note("Tap an app to give its island its own colour. Auto uses the app icon's colour.") + `<div class="setcard" id="applist" data-mode="color">${appRows('color')}</div>`;
P.apps = key => top({ hideApps: 'Hide notch in apps', hidePkgs: 'No double pop-ups', notifBlock: 'Blocked apps', musicBlock: 'Blocked apps for music', quickApps: 'Shortcut apps' }[key] || 'Apps') +
  note({ hideApps: 'The island hides while these apps are open (calls and alarms still show).', hidePkgs: 'The system pop-up of these apps turns off; the island shows them instead.', notifBlock: 'Notifications from these apps never show in the island.', musicBlock: 'Music from these apps never shows in the island.', quickApps: 'These apps show as shortcuts in Quick Controls.' }[key] || '') +
  `<input class="appsearch" type="search" placeholder="Search apps" autocomplete="off">` +
  `<div class="allrow"><button class="btn small" data-all="1" data-act="setAll" data-arg="${key}|1">All on</button><button class="btn small" data-all="0" data-act="setAll" data-arg="${key}|0">All off</button><span>Searched? Only the apps shown change.</span></div>` +
  `<div class="setcard" id="applist" data-mode="set" data-key="${key}">${appRows('set', key)}</div>`;
function appRows(mode, key) {
  if (!apps) { act('apps'); return '<div class="setrow"><span class="tx"><span>Loading apps…</span></span></div>'; }
  return apps.map(a => {
    const img = `<span class="app"><img loading="lazy" src="${(ST.base || '') + 'icon/' + encodeURIComponent(a.p)}"></span>`;
    if (mode === 'set') return `<div class="setrow tap" data-set="${key}" data-v="${esc(a.p)}">${img}${tx(a.n)}<span class="toggle${setOf(key).includes(a.p) ? ' on' : ''}"></span></div>`;
    if (mode === 'color') { const c = S['ac:' + a.p] | 0; return `<button class="setrow" data-appcol="${esc(a.p)}" data-n="${esc(a.n)}">${img}${tx(a.n)}<span class="dot" style="background:${c ? hex(c) : 'rgba(255,255,255,.1)'}"></span></button>`; }
    return `<button class="setrow" data-act="appNotif" data-arg="${esc(a.p)}">${img}${tx(a.n)}<span class="chev">${IC.chev}</span></button>`;
  }).join('');
}

// ---------------- rendering + navigation ----------------
function pageHTML(key) { if (key.startsWith('apps:')) return P.apps(key.slice(5)); return (P[key] || P.home)(); }
/** All on / All off show what the list is: every app shown on = "All on" blue, every one off = "All off" blue, a mix = both grey */
function syncAll(root) {
  (root || document).querySelectorAll('.allrow').forEach(row => {
    const list = row.parentNode.querySelector('#applist'); if (!list) return;
    const rows = [...list.querySelectorAll('[data-set]')].filter(r => r.style.display !== 'none'); const on = rows.filter(r => r.querySelector('.toggle.on')).length;
    row.querySelectorAll('[data-all]').forEach(b => b.classList.toggle('on', rows.length > 0 && (b.dataset.all === '1' ? on === rows.length : on === 0)));
  });
}
function afterRender(root) {
  root.querySelectorAll('[data-filter]').forEach(q => { q.oninput = () => { const v = q.value.trim().toLowerCase(); root.querySelectorAll(q.dataset.filter).forEach(b => { b.style.display = !v || (b.dataset.q || '').includes(v) ? '' : 'none'; });
    let h = null, part = [];   // a group with no match hides, its heading too
    const done = () => { if (!h) return; const any = part.some(e => [...(e.matches(q.dataset.filter) ? [e] : e.querySelectorAll(q.dataset.filter))].some(x => x.style.display !== 'none')); h.style.display = any ? '' : 'none'; part.forEach(e => { if (!e.matches(q.dataset.filter)) e.style.display = any ? '' : 'none'; }); };
    [...q.parentNode.children].forEach(e => { if (e.classList.contains('sethead')) { done(); h = e; part = []; } else if (h && (e.matches(q.dataset.filter) || e.querySelector(q.dataset.filter))) part.push(e); }); done(); }; });
  syncAll(root);
  root.querySelectorAll('[data-seg]').forEach(el => { const k = el.dataset.seg; window.glide(el, { initial: S[k] | 0, selector: 'button', magnify: false, onChange: i => { if (S[k] !== i) { put(k, i); if (k === 'ringMode') refreshLabels(); } } }); });
  root.querySelectorAll('input[type=range]').forEach(fill);
  root.querySelectorAll('canvas[data-cv]').forEach(c => drawCharge(c, +c.dataset.cv));
}
function fill(r) { const p = (r.value - r.min) / (r.max - r.min) * 100; r.style.setProperty('--p', p + '%'); }
function renderTab() {
  const t = TABS[tab]; document.documentElement.style.setProperty('--accent', t[3]);
  const m = $('#main'); m.innerHTML = pageHTML(t[0]); m.scrollTop = 0; afterRender(m);
}
function refreshLabels() { const top = stack.length ? stack[stack.length - 1].el : $('#main'); const y = top.scrollTop; const key = stack.length ? stack[stack.length - 1].key : TABS[tab][0]; top.innerHTML = pageHTML(key); top.scrollTop = y; afterRender(top); }
// ---------------- your choice of animations ("from=to,…"; to = "off": none) ----------------
const swapMap = () => { const m = {}; String(S.animSwap || '').split(',').forEach(p => { const i = p.indexOf('='); if (i > 0) m[p.slice(0, i)] = p.slice(i + 1); }); return m; };
const swapOf = n => swapMap()[n] || '';
const swapCount = () => Object.keys(swapMap()).length;
// ---------------- Playground and the guide ----------------
const playIt = n => { act('demo', 'anim:' + n + '|' + pretty(n)); toast(S.liveAnims === false ? 'Turn on "Show live animations" first' : 'In your notch now: ' + pretty(n)); };
const CHG = ['Ring', 'Battery', 'Liquid', 'Pulse', 'Glass', 'Bubbles', 'Orbit', 'Sparkles', 'Petals', 'Heartbeat', 'Freeze'];
const WXALL = () => [0, 1].flatMap(n => WX.map((x, k) => ({ k, n, name: x + (n ? ' · night' : ' · day') })));
const playWx = (k, n, name) => { act('demo', 'anim:wx:' + k + ':' + n + '|' + name); toast('In your notch now: ' + name); };
const playChg = i => { act('demo', 'chg:' + i + '|' + CHG[i]); toast('In your notch now: ' + CHG[i] + ' charging'); };
const WXWHY = ['the sky is clear', 'it is mostly clear', 'it is partly cloudy', 'it is cloudy', 'it is foggy', 'there is light rain or drizzle', 'there is heavy rain or showers', 'there is freezing rain or sleet', 'it is snowing', 'there is a thunderstorm', 'it is very windy (32 km/h or more)'];
const findBox = (sel, ph) => `<input class="appsearch" type="search" data-filter="${sel}" placeholder="${ph}" autocomplete="off" style="margin:0 0 6px">`;
P.play = () => top('Playground') + note(`Just for fun: tap any animation and it plays in your notch for ${S.animSec || 9} seconds. Turn the island on first (Setup › Accessibility).`) +
  findBox('.plg', 'Search all 348 animations') +
  ANIM_GROUPS.map(([g, ...r]) => head(g) + `<div class="setcard"><div class="wxgal">${GN(r).map((n, i) => `<button class="plg" data-act="playAnim" data-arg="${n}" data-q="${esc((pretty(n) + ' ' + n + ' ' + g).toLowerCase())}"><canvas width="120" height="96" data-lv="icon:${GI(r)[i]}"></canvas><span>${pretty(n)}</span></button>`).join('')}</div></div>`).join('') +
  head('Weather (22)') + `<div class="setcard"><div class="wxgal">${WXALL().map(w => `<button class="plg" data-act="playWx" data-arg="${w.k}|${w.n}|${esc(w.name)}" data-q="${esc((w.name + ' weather sky').toLowerCase())}"><canvas width="120" height="96" data-lv="weather:${w.k}:${w.n}"></canvas><span>${esc(w.name)}</span></button>`).join('')}</div></div>` +
  head('Charging (11)') + `<div class="setcard"><div class="cgal">${CHG.map((x, i) => `<button class="plg" data-act="playChg" data-arg="${i}" data-q="${esc((x + ' charging battery').toLowerCase())}"><canvas width="104" height="104" data-cv="${i}"></canvas>${x}</button>`).join('')}</div></div>`;
const WHY = { rule: 'your own rule (Teach)', tap: 'the button you tapped in the app', chan: 'the kind of notification the app says it is', words: 'its words and the app', none: 'nothing fitted, so no animation' };
P.where = () => { const W = window.WHERE || {};
  return top('Where each animation shows up') + note('Why and when each animation plays, so you can make it happen yourself. Each example is a real notification that a test checks gives exactly that animation. Liquid Notch looks at, in order: your own taught rules, the button you just tapped (Instagram, Snapchat, YouTube, WhatsApp, Telegram), the kind of notification the app says it is, then the app and its own words. A friend\'s words in a chat never pick it.') +
  findBox('.wh', 'Search: an app, an animation, a word') +
  ANIM_GROUPS.map(([g, ...r]) => head(g) + GN(r).map((n, i) => { const w = W[n] || { ex: [] }, apps = [...new Set(w.ex.map(e => e[0]))];
    return `<div class="setcard wh" data-q="${esc((pretty(n) + ' ' + n + ' ' + g + ' ' + JSON.stringify(w)).toLowerCase())}"><div class="setrow"><canvas width="96" height="80" data-lv="icon:${GI(r)[i]}" style="width:58px;height:48px"></canvas>${tx(pretty(n), w.sys ? 'Your phone: ' + esc(w.sys) : 'In ' + esc(apps.join(', ')))}</div>
      ${w.ex.map(e => `<div class="setrow col"><span class="qa"><b>${esc(e[1])}</b></span><span class="qa" style="color:var(--text-2)">“${esc(e[2])}${e[3] ? ' · ' + esc(e[3]) : ''}”</span></div>`).join('')}
      <div class="setrow"><button class="btn small ghost" data-act="playAnim" data-arg="${n}">Try it</button><button class="btn small ghost" data-act="teachGo" data-arg="${n}">Teach it to a notification</button></div></div>`; }).join('')).join('') +
  head('Weather (22)') + WXALL().map(w => `<div class="setcard wh" data-q="${esc((w.name + ' weather sky ' + WXWHY[w.k]).toLowerCase())}"><div class="setrow"><canvas width="120" height="96" data-lv="weather:${w.k}:${w.n}" style="width:58px;height:48px"></canvas>${tx(esc(w.name), 'In the weather island')}</div>
      <div class="setrow col"><span class="qa"><b>When ${WXWHY[w.k]} where you are, ${w.n ? 'at night (after sunset)' : 'in the daytime'}</b></span><span class="qa" style="color:var(--text-2)">Weather comes from your phone's own weather app (or your location). Turn on Features › Weather Prediction; it shows on the island when it is idle, and the rain alert warns before rain.</span></div>
      <div class="setrow"><button class="btn small ghost" data-act="playWx" data-arg="${w.k}|${w.n}|${esc(w.name)}">Try it</button></div></div>`).join('') +
  head('Charging (11)') + CHG.map((x, i) => `<div class="setcard wh" data-q="${esc((x + ' charging battery plug').toLowerCase())}"><div class="setrow"><canvas width="104" height="104" data-cv="${i}" style="width:52px;height:52px"></canvas>${tx(x, 'On the charging island')}</div>
      <div class="setrow col"><span class="qa"><b>When you plug in the charger, if ${x} is your style</b></span><span class="qa" style="color:var(--text-2)">Pick it in Features › Charging Animation › Small charging animation${S.chargeStyle === i ? ' (it is your style now)' : ''}. It stays until you unplug when "Stay until unplugged" is on.</span></div>
      <div class="setrow"><button class="btn small ghost" data-act="playChg" data-arg="${i}">Try it</button></div></div>`).join(''); };
const recentList = () => { try { return JSON.parse(act('recent') || '[]'); } catch (e) { return []; } };
let recentNow = [];

// ---------------- teach an animation / change the one that played ----------------
const appName = p => { const x = (apps || []).find(a => a.p === p); return x ? x.n : ''; };
const learnedList = () => { try { return JSON.parse(S.learned || '[]'); } catch (e) { return []; } };
function saveLearned(l) { put('learned', JSON.stringify(l)); }
let teachCtx = null;   // {pkg, chan, title, text, tap}: "only for this app" from a notification you tapped in the island
/** a sheet with every animation; tapping one runs act with "anim" (or "off") */
function pickAnim(title, sub, actName, extra) {
  const L = window.Lively; if (!L) return;
  openSheet(`<h3>${esc(title)}</h3><p>${sub}</p>${extra || ''}
    <input class="appsearch" id="pkq" type="search" placeholder="Search animations" autocomplete="off" style="margin-top:12px">
    <div class="wxgal swgal">${L.NAMES.map((m, i) => `<button data-act="${actName}" data-arg="${m}" data-q="${esc((pretty(m) + ' ' + m).toLowerCase())}"><canvas width="96" height="80" data-lv="icon:${i}"></canvas><span>${pretty(m)}</span></button>`).join('')}</div>`);
  const q = $('#pkq'); if (q) q.oninput = () => { const v = q.value.trim().toLowerCase(); document.querySelectorAll('.swgal [data-q]').forEach(b => { b.style.display = !v || b.dataset.q.includes(v) ? '' : 'none'; }); };
}
P.teach = () => { const l = learnedList(), teaching = S.teachAnim && (+S.teachUntil || 0) > Date.now();
  return top('Teach an animation') + note('Show the island once: pick an animation, then go and do the task (share a Close Friends story, start a Chrome download, get a message from a character…). The very next notification is learned: its app, its kind, and the button you tapped there. From then on that notification always gets your animation, before anything Liquid Notch would pick.') +
    (teaching ? card(`<div class="setrow col">${tx('Learning now: ' + esc(pretty(S.teachAnim)), 'Go and do the task. The next notification from another app gets it (for 5 minutes).')}</div>`, button('Stop learning', 'teachStop', '', K.gray, true))
              : card(button('Teach a new one', 'teachNew', '', K.green))) +
    (() => { let t = []; try { t = JSON.parse(act('taps') || '[]'); } catch (e) { }
      const NAMES = { 'com.instagram.android': 'Instagram', 'com.snapchat.android': 'Snapchat', 'com.whatsapp': 'WhatsApp', 'org.telegram.messenger': 'Telegram', 'com.google.android.youtube': 'YouTube' };
      return head('Taps noticed') + note('To check it works: in Instagram, share a story to Close Friends, then come back here. The tap shows below with what it means (Close friends = the green ring). Kept 10 minutes, only on your phone.') +
        card(...(t.length ? t.map(x => '<div class="setrow">' + tx((NAMES[x.p] || appName(x.p) || x.p) + ': “' + esc(String(x.t).slice(0, 50)) + '”', (x.ago < 60 ? x.ago + ' s ago' : Math.round(x.ago / 60) + ' min ago') + (x.h ? ' → ' + pretty(x.h) : '')) + '</div>') : [tx('No taps yet', 'Accessibility must be on for Liquid Notch (Setup › Accessibility).')])); })() +
    (() => { recentNow = recentList(); return head('Recent notifications') + note('What the island showed lately, the animation each got and why. Wrong one? Tap Change: no need to do the task again. (Kept only in memory, never saved.)') +
      (recentNow.length ? recentNow.slice(0, 15).map((r, i) => `<div class="setcard"><div class="setrow"><canvas width="96" height="80" data-lv="icon:${window.Lively ? Math.max(0, Lively.NAMES.indexOf(r.a)) : 0}" style="width:58px;height:48px${!r.a || r.a === 'off' ? ';opacity:.2' : ''}"></canvas>${tx(esc(r.n) + ' · ' + esc(r.ti || r.tx), (r.a && r.a !== 'off' ? esc(pretty(r.a)) : 'No animation') + ', because of ' + (WHY[r.why] || WHY.words) + (r.t ? '. Last button you tapped there: “' + esc(r.t) + '”' : ''))}</div>
        <div class="setrow"><button class="btn small ghost" data-act="recentFix" data-arg="${i}">Change</button>${r.a && r.a !== 'off' ? `<button class="btn small ghost" data-act="playAnim" data-arg="${r.a}">Try it</button>` : ''}</div></div>`).join('') + card(button('Clear the list', 'recentClear', '', K.gray, true))
        : card(tx('Nothing yet', 'Notifications show up here as they arrive.'))); })() +
    head(l.length ? 'What you taught' : 'Nothing taught yet') +
    l.map((r, i) => `<div class="setcard"><div class="setrow"><canvas width="96" height="80" data-lv="icon:${window.Lively ? Math.max(0, Lively.NAMES.indexOf(r.a)) : 0}" style="width:58px;height:48px${r.a === 'off' ? ';opacity:.25' : ''}"></canvas>${tx((r.n || r.p) + ' → ' + (r.a === 'off' ? 'no animation' : pretty(r.a)), esc(r.ex || ''))}</div>
      <div class="setrow col"><div class="chips">
        ${r.c || r.cn ? `<button class="chip${r.c ? ' on' : ''}" data-act="learnToggle" data-arg="${i}|c">Only “${esc(r.cn || r.c)}” notifications</button>` : ''}
        ${r.t || r.t0 ? `<button class="chip${r.t ? ' on' : ''}" data-act="learnToggle" data-arg="${i}|t">Only after tapping “${esc(r.t || r.t0)}”</button>` : ''}
      </div><p class="tip" style="margin:8px 0 4px">Must also say (tap words to require them):</p><div class="chips">${[...new Set(String(r.ex || '').toLowerCase().split(/[^\p{L}\p{N}']+/u).filter(w => w.length > 2))].slice(0, 18).map(w => `<button class="chip${(r.w || []).includes(w) ? ' on' : ''}" data-act="learnWord" data-arg="${i}|${esc(w)}">${esc(w)}</button>`).join('')}</div></div>
      <div class="setrow"><button class="btn small ghost" data-act="learnPick" data-arg="${i}">Change animation</button>${r.a !== 'off' ? `<button class="btn small ghost" data-act="playAnim" data-arg="${r.a}">Try it</button>` : ''}<button class="btn small ghost" style="--b:rgba(255,69,58,.35)" data-act="learnDel" data-arg="${i}">Delete</button></div></div>`).join('');
};
/** you tapped the animation on an open card in the island */
function changeAnim(d) {
  teachCtx = d; const app = appName(d.pkg) || d.name || d.pkg;
  openSheet(`<h3>${esc(pretty(d.anim || 'none'))}</h3><p>This played for ${esc(app)}: “${esc(d.title || '')}${d.text ? ' · ' + esc(d.text) : ''}”.</p>
    <div class="stack"><button class="btn" style="--b:${K.green}" data-act="ctxPick">Another one for this kind of ${esc(app)} notification</button>
    <button class="btn ghost" data-act="ctxOff">No animation for it</button>
    ${d.anim ? `<button class="btn ghost" data-act="ctxSwap">Another one everywhere instead of ${esc(pretty(d.anim))}</button>` : ''}</div>`);
}
function addRule(anim, ctx) {
  const cn = String(ctx.chan || ''), i = cn.indexOf('|'), cid = i >= 0 ? cn.slice(0, i) : cn;
  const l = learnedList().filter(r => !(r.p === ctx.pkg && (r.c || '') === cid && !r.t && !(r.w || []).length));   // the same rule again: the new one replaces it
  l.push({ p: ctx.pkg, n: appName(ctx.pkg) || ctx.name || ctx.pkg, c: i >= 0 ? cn.slice(0, i) : cn, cn: i >= 0 ? cn.slice(i + 1) : '', t: '', t0: ctx.tap || '', w: [], a: anim, ex: (ctx.title || '') + ' · ' + (ctx.text || ''), at: Date.now() });
  saveLearned(l);
}
function openSwap(n) {
  const L = window.Lively; if (!L) return;
  openSheet(`<h3>${esc(pretty(n))}</h3><p>Pick what plays instead, everywhere this one would play. Or keep it, or turn it off.</p>
    <div class="stack"><button class="btn" data-act="swapSet" data-arg="${n}|">Keep the original</button><button class="btn ghost" data-act="swapSet" data-arg="${n}|off">Off (no animation)</button></div>
    <input class="appsearch" id="swq" type="search" placeholder="Search animations" autocomplete="off" style="margin-top:14px">
    <div class="wxgal swgal">${L.NAMES.map((m, i) => m === n ? '' : `<button data-act="swapSet" data-arg="${n}|${m}" data-q="${esc((pretty(m) + ' ' + m).toLowerCase())}"><canvas width="96" height="80" data-lv="icon:${i}"></canvas><span>${pretty(m)}</span></button>`).join('')}</div>`);
  const q = $('#swq'); if (q) q.oninput = () => { const v = q.value.trim().toLowerCase(); document.querySelectorAll('.swgal [data-q]').forEach(b => { b.style.display = !v || b.dataset.q.includes(v) ? '' : 'none'; }); };
}
function reshow() { const top = stack.length ? stack[stack.length - 1] : null, el = top ? top.el : $('#main'); const y = el.scrollTop; el.innerHTML = pageHTML(top ? top.key : TABS[tab][0]); el.scrollTop = y; afterRender(el); }

function push(key) {
  const el = document.createElement('div'); el.className = 'screen sub'; el.innerHTML = pageHTML(key);
  $('#app').insertBefore(el, $('.tabbar')); stack.push({ key, el }); afterRender(el);
  requestAnimationFrame(() => requestAnimationFrame(() => el.classList.add('in')));
}
function back() {
  if ($('#sheet').classList.contains('open')) { if (!sheetLocked) closeSheet(); return true; }
  if (!stack.length) { if (tab !== 0) { setTab(0); return true; } return false; }
  const s = stack.pop(); s.el.classList.add('out'); setTimeout(() => s.el.remove(), 320);
  const under = stack.length ? stack[stack.length - 1] : null; const el = under ? under.el : $('#main'); const y = el.scrollTop; el.innerHTML = pageHTML(under ? under.key : TABS[tab][0]); el.scrollTop = y; afterRender(el);
  return true;
}
window.lnBack = () => back();
let bar;
function setTab(i) { while (stack.length) { const s = stack.pop(); s.el.remove(); } tab = i; bar && bar.set(i, true); renderTab(); }

// ---------------- sheets ----------------
let sheetLocked = false;
function openSheet(html, locked) { curGuide = ''; const s = $('#sheet'); s.querySelector('.sheetbox').innerHTML = html; sheetLocked = !!locked; s.classList.add('open'); afterRender(s); }
function closeSheet() { curGuide = ''; sheetLocked = false; $('#sheet').classList.remove('open'); setTimeout(runCards, 380); }
// ---------------- cards never clash: one at a time, in order (update, then the setup steps, then your popup), never under the splash ----------------
const cardQ = []; let holdUntil = 0, trip = false, hiddenAt = 0;
const sheetBusy = () => $('#sheet').classList.contains('open') || !!document.getElementById('splash') || document.hidden || Date.now() < holdUntil;
function showCard(kind, pri, fn) {
  const i = cardQ.findIndex(c => c.kind === kind); if (i >= 0) cardQ.splice(i, 1);   // the newest of a kind replaces the waiting one
  cardQ.push({ kind, pri, fn }); cardQ.sort((a, b) => a.pri - b.pri); runCards();
}
function runCards() {
  if (sheetBusy()) { if (Date.now() < holdUntil) setTimeout(runCards, holdUntil - Date.now() + 50); return; }
  const c = cardQ.shift(); if (c) c.fn();
}
document.addEventListener('visibilitychange', () => {
  if (document.hidden) { hiddenAt = Date.now(); return; }
  // back from Android's settings (a setup step) = the same open; away 10+ seconds otherwise = a new open: the cards you put off come again
  if (!trip && hiddenAt && Date.now() - hiddenAt >= 10000) { gLater.clear(); rsIgnore = false; }
  trip = false; setTimeout(runCards, 400);
});

// ---------------- events ----------------
document.addEventListener('click', e => {
  const t = e.target.closest('[data-tg],[data-go],[data-act],[data-back],[data-tabgo],[data-set],[data-pm],[data-kind],[data-cs],[data-appcol],[data-swap],[data-sw],#sheet .scrim,.sw button');
  if (!t) return;
  if (t.matches('#sheet .scrim')) { if (!sheetLocked) closeSheet(); return; }
  if (t.dataset.back) return back();
  if (t.dataset.tabgo) return setTab(+t.dataset.tabgo);
  if (t.dataset.tg) { const k = t.dataset.tg, tgl = t.querySelector('.toggle'); put(k, !S[k]); tgl.classList.toggle('on', !!S[k]); tgl.classList.remove('lq-on'); void tgl.offsetWidth; tgl.classList.add('lq-on'); return; }
  if (t.dataset.set) { const k = t.dataset.set, v = t.dataset.v, l = setOf(k), on = !l.includes(v); const n = on ? l.concat(v) : l.filter(x => x !== v); put(k, n.join(',')); const tgl = t.querySelector('.toggle'); tgl.classList.toggle('on', on); tgl.classList.remove('lq-on'); void tgl.offsetWidth; tgl.classList.add('lq-on'); syncAll(); return; }
  if (t.dataset.go) return push(t.dataset.go);
  if (t.dataset.pm) { const r = t.parentNode.querySelector('input[type=range]'); r.value = +r.value + +t.dataset.pm; r.dispatchEvent(new Event('input', { bubbles: true })); r.dispatchEvent(new Event('change', { bubbles: true })); return; }
  if (t.dataset.kind) { demoKind = t.dataset.kind; document.querySelectorAll('[data-kind]').forEach(c => c.classList.toggle('on', c.dataset.kind === demoKind)); preview(); return; }
  if (t.dataset.swap) { openSwap(t.dataset.swap); return; }
  if (t.dataset.sw != null && t.parentNode.dataset.segw) { const k = t.parentNode.dataset.segw, i = +t.dataset.sw; put(k, i); t.parentNode.querySelectorAll('button').forEach(b => b.classList.toggle('on', b === t)); if (k === 'ringMode') refreshLabels(); return; }
  if (t.dataset.cs != null) { put('chargeStyle', +t.dataset.cs); t.parentNode.querySelectorAll('button').forEach(b => b.classList.toggle('on', b === t)); return; }
  if (t.dataset.appcol) return colorSheet(t.dataset.appcol, t.dataset.n, t);
  if (t.matches('.sw button')) { const k = t.parentNode.dataset.sw; if (!k) return; put(k, +t.dataset.v); t.parentNode.querySelectorAll('button').forEach(b => b.classList.toggle('on', b === t)); if (k === 'accent') applyAccent(); return; }
  if (t.dataset.act) return doAct(t.dataset.act, t.dataset.arg);
});
let rgT = 0;
document.addEventListener('input', e => {
  const r = e.target;
  if (r.dataset.rg) { fill(r); const k = r.dataset.rg; const v = +r.value; S[k] = v; document.querySelectorAll(`[data-vl="${k}"]`).forEach(l => l.textContent = v + r.dataset.u); preview(); clearTimeout(rgT); rgT = setTimeout(() => put(k, v), 90); }
  if (r.dataset.fd) { clearTimeout(rgT); const k = r.dataset.fd; rgT = setTimeout(() => put(k, r.value), 300); }
});
document.addEventListener('change', e => { const r = e.target; if (r.dataset.rg) put(r.dataset.rg, +r.value); });


// ---------------- setup guides: your GIF, then the steps with pictures, then the button that takes you there ----------------
// Order: Accessibility first (once it is on, the island can show you what to tap in Settings), then Notification access, background, No double pop-ups.
const GC = [K.cyan, K.purple, K.green, K.orange, K.pink, K.yellow, K.blue, K.teal, K.indigo, K.mint];
const GPIC = { accessibility: 'accessibility-gif-pic', listener: 'notification-access-gif-pic', battery: 'background-allow-gif-pic', bgactivity: 'background-activity-gif-pic', link: 'full-control-gif-pic' };
/** is a setup step done? (the phone tells for all but "background activity": Android does not let an app read that switch, so you say Done) */
const stepDone = k => k === 'bgactivity' ? ls('ln.bgActDone') === '1' : !!ST[k === 'accessibility' ? 'a11y' : k];
let gn = 0;
const gstep = (text, key) => { const c = GC[gn++ % GC.length]; return `<div class="gstep"><span class="gnum" style="--g:${c}">${gn}</span><span class="gtx">${text}</span></div>${key ? `<img class="gshot" style="--g:${c}" src="assist/${key}.jpg" alt="">` : ''}`; };
const gpic = k => pic(GPIC[k], 'pic gpic');
const ls = (k, v) => { try { if (v === undefined) return localStorage.getItem(k); localStorage.setItem(k, v); } catch (e) { return null; } };
const gLater = new Set();
let rsIgnore = false;   // you pressed a Back button: Android's "restricted settings" answer does not skip cards for the rest of this open
function a11yCard() {   // which accessibility card: Android 13+ says whether "Allow restricted settings" is done
  const saved = +(ls('ln.a11yStage') || 0);
  if (ST.sdk < 33) return 2;
  if (rsIgnore) return Math.min(saved, 2);
  if (ST.restricted === 'allowed') return 2;
  return ST.restricted === 'restricted' ? Math.min(saved, 1) : saved;
}
function guideHtml(k) {
  gn = 0; const top3 = (n, t) => `<div class="gtop"><span class="gbadge" style="--g:${GC[(n * 3) % GC.length]}">${n ? 'Step ' + n + ' of 3' : 'Setup'}</span><h3>${t}</h3></div>`;
  const later = `<button class="btn ghost" data-act="gLater" data-arg="${k}">Not now</button>`;
  if (k === 'accessibility') {
    const c = a11yCard(), lock = !(ST.sdk < 33 || ST.restricted === 'allowed');
    if (c === 0) return gpic(k) + top3(1, 'Open Accessibility once') +
      `<p>Liquid Notch draws the island with Android's Accessibility switch. Apps installed from GitHub are locked there until you ask once, so do these taps first:</p>` +
      gstep('Tap <b>Downloaded apps</b>.', 'a1') + gstep('Tap <b>Liquid Notch</b>. It is greyed out: tap it anyway.', 'a2') + gstep('Android says <b>Restricted setting</b>. Tap <b>OK</b>, then come back here.', 'a3') +
      `<div class="stack"><button class="btn" style="--b:${K.cyan}" data-act="gGo" data-arg="a11y0">Open Accessibility</button>${later}</div>`;
    if (c === 1) return gpic(k) + top3(2, 'Allow restricted settings') +
      `<p>Android hides this option when an app opens App info for you, so <b>Liquid Notch closes</b> when you tap the button. Then:</p>` +
      gstep('On your home screen <b>long press</b> the <b>Liquid Notch</b> icon.', 'c1') + gstep('Tap <b>App info</b>.', 'c2') + gstep('Tap the <b>three dots</b> at the top right.', 'a4') +
      gstep('Tap <b>Allow restricted settings</b> and confirm with your PIN or fingerprint. Then open Liquid Notch again.', 'a5') +
      `<div class="gwarn"><b>Only "Uninstall for all users"?</b> Step 1 was not done. Tap <b>Back to step 1</b>, open Accessibility, tap the greyed-out Liquid Notch and OK, then come back.<img class="gshot" style="--g:${K.red}" src="assist/s1.jpg" alt=""></div>` +
      `<div class="stack"><button class="btn" style="--b:${K.purple}" data-act="gGo" data-arg="a11y1">Got it, close Liquid Notch</button><button class="btn ghost" data-act="gBack1">Back to step 1</button></div>`;
    return gpic(k) + top3(ST.sdk >= 33 ? 3 : 0, 'Turn Liquid Notch on') + `<p>${lock ? 'Restricted settings are allowed now, so the switch works. ' : ''}It draws the island and reads the volume keys. It never reads other apps.</p>` +
      gstep('In Accessibility open <b>Downloaded apps</b> and tap <b>Liquid Notch</b>.', 'b1') + gstep('Turn the switch <b>On</b>.', 'b2') + gstep('Android asks about full control: tap <b>Allow</b>. Then come back here.', 'b3') +
      `<div class="stack"><button class="btn" style="--b:${K.green}" data-act="gGo" data-arg="a11y2">Open Accessibility</button>${ST.sdk >= 33 ? `<button class="btn ghost" data-act="gBack2">Back to step 2 (switch greyed out?)</button><button class="btn ghost" data-act="gBack1">Back to step 1</button>` : ''}${later}</div>`;
  }
  if (k === 'listener') return gpic(k) + top3(0, 'Notification access') +
    `<p>The island shows your notifications, music, timers, deliveries and calls from them. Nothing leaves your phone.</p>` +
    (ST.restricted === 'restricted' ? `<div class="gwarn">Greyed out? It is the same lock as Accessibility: do <b>Allow restricted settings</b> first (Setup › Accessibility).</div>` : '') +
    gstep('Switch on <b>Allow notification access</b>.', 'n1') + gstep('Tap <b>Allow</b>, then come back here.', 'n2') +
    `<div class="stack"><button class="btn" style="--b:${K.pink}" data-act="gGo" data-arg="listener">Open notification access</button>${later}</div>`;
  if (k === 'battery') return gpic(k) + top3(0, 'Run in the background') +
    `<p>Some phones close apps in the background to save battery, and the island goes with them.</p>` +
    gstep('Android asks to let it always run in the background: tap <b>Allow</b>.', 'g1') +
    `<div class="stack"><button class="btn" style="--b:${K.orange}" data-act="gGo" data-arg="battery">Allow</button>${later}</div>`;
  if (k === 'bgactivity') return gpic(k) + top3(0, 'Allow background activity') +
    `<p>Your phone also has its own switches that stop apps in the background (on OnePlus, OPPO and Realme the page is called <b>Power consumption controls</b>). Turn on both, or the island stops after a while.</p>` +
    gstep('Turn on <b>Allow background activity</b>.', 'h1') + gstep('Turn on <b>Allow auto launch</b>, then come back here and tap <b>Done</b>.', 'h2') +
    `<div class="gwarn">Liquid Notch opened <b>App info</b> instead? Tap <b>Battery usage</b>, then turn on both switches.</div>` +
    `<div class="stack"><button class="btn" style="--b:${K.teal}" data-act="gGo" data-arg="bgactivity">Open Battery usage</button><button class="btn ghost" style="--b:${K.green}55" data-act="gDone" data-arg="bgactivity">Done, both are on</button>${later}</div>`;
  if (k === 'link') return gpic(k) + top3(0, 'No double pop-ups') +
    `<p>Full notification control: the island shows your notifications and the system pop-up turns off for the apps you choose, so nothing shows twice. The notification still arrives with its sound and stays in the shade.</p>` +
    gstep('Android lists nearby Wi-Fi networks: tap <b>any one</b>. Nothing is sent to it; Android only needs it to make the link.', 'f1') + gstep('Back in Liquid Notch, choose the apps whose system pop-up should stop.', '') +
    `<div class="stack"><button class="btn" style="--b:${K.blue}" data-act="gGo" data-arg="link">Allow</button>${later}</div>`;
  return '';
}
var curGuide = '';
function showGuide(k) { const h = guideHtml(k); if (!h) return; openSheet(`<div class="gsheet">${h}</div>`); curGuide = k; }
/** the next step that is not done yet (Accessibility first), unless you said Later */
function nextGuide() {
  if (S.setupDone) return '';
  const order = [['accessibility', ST.a11y], ['listener', ST.listener], ['battery', ST.battery], ['bgactivity', stepDone('bgactivity')], ['link', ST.linked]];
  for (const [k, done] of order) { if (done) continue; if (gLater.has(k)) return ''; return k; }   // in order: a step you put off holds the later ones until the next open
  return '';
}
function autoGuide() { if (nextGuide()) showCard('guide', 1, () => { const k = nextGuide(); if (k) showGuide(k); else runCards(); }); }
function guideAct(a, arg) {
  switch (a) {
    case 'gLater': gLater.add(arg); closeSheet(); return true;   // only until the app is opened again: then it asks again
    case 'gDone': ls('ln.bgActDone', '1'); closeSheet(); refreshLabels(); setTimeout(autoGuide, 450); return true;
    case 'gBack1': rsIgnore = true; ls('ln.a11yStage', '0'); showGuide('accessibility'); return true;
    case 'gBack2': rsIgnore = true; ls('ln.a11yStage', '1'); showGuide('accessibility'); return true;
    case 'gGo':
      trip = true; holdUntil = Date.now() + 2500; closeSheet();   // off to Settings: no other card pops up meanwhile
      if (arg === 'a11y0') { ls('ln.a11yStage', '1'); act('open', 'accessibility'); }
      else if (arg === 'a11y1') { ls('ln.a11yStage', '2'); act('finish'); }
      else if (arg === 'a11y2') act('open', 'accessibility');
      else if (arg === 'listener') { act('guide', 'Switch on “Allow notification access”, then tap Allow'); act('open', 'listener'); }
      else if (arg === 'battery') { act('guide', 'Tap Allow'); act('open', 'battery'); }
      else if (arg === 'batteryInfo') { act('guide', 'Battery usage › switch on Allow background activity'); act('open', 'appinfo'); }
      else if (arg === 'bgactivity') { act('guide', 'Turn on Allow background activity and Allow auto launch'); act('open', 'bgactivity'); }
      else if (arg === 'link') { act('guide', 'Tap any Wi-Fi network, then Allow'); act('link'); }
      return true;
  }
  return false;
}
function doAct(a, arg) {
  if (guideAct(a, arg)) return;
  if (a === 'open' && GPIC[arg] && !stepDone(arg)) return showGuide(arg);   // the guide first, then Settings
  if (a === 'link' && !ST.linked) return showGuide('link');
  switch (a) {
    case 'demo': act('demo', arg === '__kind' ? demoKind : arg); toast('Look at the top of your screen'); break;
    case 'resetDisplay': ['style', 'w', 'h', 'x', 'y', 'radius', 'bigRadius', 'autoExpand', 'expandAmt', 'demoX', 'demoY', 'demoSb'].forEach(k => act('reset', k)); S = JSON.parse(LN.get()); refreshLabels(); toast('Display reset'); break;
    case 'city': { const c = ($('#city') || {}).value || ''; if (!c.trim()) return; put('weatherCity', c); act('city', c); toast('Finding ' + c + '…'); break; }
    case 'refetch': act('refetch'); toast('Refreshing…'); break;
    case 'checkUpdate': act('checkUpdate'); toast('Checking…'); break;
    case 'copy': act('copy'); toast('Settings copied'); break;
    case 'restoreSheet': openSheet(`<h3>Paste your settings</h3><p>From "Copy settings" or "Share settings".</p><textarea class="field" rows="5" id="rs" placeholder="{ … }"></textarea><div style="height:12px"></div><button class="btn" data-act="restore">Restore</button>`); break;
    case 'restore': { const n = +act('restore', ($('#rs') || {}).value || ''); closeSheet(); toast(n > 0 ? n + ' settings restored' : 'That is not a Liquid Notch backup'); S = JSON.parse(LN.get()); break; }
    case 'reset': openSheet(`<h3>Reset everything?</h3><p>Every setting goes back to its default.</p><div class="stack"><button class="btn" style="--b:${K.red}" data-act="resetYes">Reset</button><button class="btn ghost" data-act="closeSheet">Cancel</button></div>`); break;
    case 'resetYes': act('resetAll'); S = JSON.parse(LN.get()); closeSheet(); toast('Back to defaults'); break;
    case 'closeSheet': closeSheet(); break;
    case 'swapSet': { const [from, to] = String(arg).split('|'); const m = swapMap(); if (to) m[from] = to; else delete m[from]; put('animSwap', Object.entries(m).map(([a, b]) => a + '=' + b).join(',')); closeSheet(); reshow(); toast(!to ? 'Original animation back' : to === 'off' ? 'Animation off' : 'Now plays: ' + pretty(to)); break; }
    case 'playAnim': playIt(arg); break;
    case 'playWx': { const [k, n, name] = String(arg).split('|'); playWx(k, n, name); break; }
    case 'playChg': playChg(+arg); break;
    case 'recentFix': { const r = recentNow[+arg]; if (r) changeAnim({ name: r.n, anim: r.a, pkg: r.p, chan: r.c, title: r.ti, text: r.tx, tap: r.t }); break; }
    case 'recentClear': act('recentClear'); reshow(); break;
    case 'teachNew': pickAnim('Teach an animation', 'Pick what should play. Then do the task once.', 'teachGo'); break;
    case 'teachGo': closeSheet(); toast('Now do the task: the next notification gets ' + pretty(arg)); put('teachAnim', arg); put('teachUntil', Date.now() + 300000); act('teach', arg); reshow(); break;
    case 'teachStop': put('teachAnim', ''); put('teachUntil', 0); act('teachCancel'); reshow(); break;
    case 'learnDel': { const l = learnedList(); l.splice(+arg, 1); saveLearned(l); reshow(); toast('Deleted'); break; }
    case 'learnToggle': { const [i, f] = String(arg).split('|'), l = learnedList(), r = l[+i]; if (!r) break;
      if (f === 'c') { if (r.c) { r.c0 = r.c; r.c = ''; } else r.c = r.c0 || ''; } else { if (r.t) { r.t0 = r.t; r.t = ''; } else r.t = r.t0 || ''; }
      saveLearned(l); reshow(); break; }
    case 'learnWord': { const k = String(arg).indexOf('|'), i = +String(arg).slice(0, k), w = String(arg).slice(k + 1), l = learnedList(), r = l[i]; if (!r) break; r.w = r.w || []; r.w = r.w.includes(w) ? r.w.filter(x => x !== w) : r.w.concat(w); saveLearned(l); reshow(); break; }
    case 'learnPick': pickAnim('Change animation', 'Pick what should play instead.', 'learnSet', `<input type="hidden" id="lpi" value="${arg}">`); break;
    case 'learnSet': { const i = +(($('#lpi') || {}).value || -1), l = learnedList(); if (l[i]) { l[i].a = arg; saveLearned(l); } closeSheet(); reshow(); toast('Now plays: ' + pretty(arg)); break; }
    case 'ctxPick': if (teachCtx) pickAnim('For this ' + (appName(teachCtx.pkg) || '') + ' notification', 'Pick what plays for this kind of notification from now on (only this app).', 'ctxSet'); break;
    case 'ctxSet': if (teachCtx) { addRule(arg, teachCtx); closeSheet(); toast('Now plays: ' + pretty(arg)); reshow(); } break;
    case 'ctxOff': if (teachCtx) { addRule('off', teachCtx); closeSheet(); toast('No animation for it from now on'); reshow(); } break;
    case 'ctxSwap': if (teachCtx) { closeSheet(); setTimeout(() => openSwap(teachCtx.anim), 380); } break;
    case 'swapReset': put('animSwap', ''); reshow(); toast('Every animation is back to the original'); break;
    case 'setAll': {   // every app in the list (or every one the search shows) on or off at once
      const [k, on] = String(arg).split('|'), list = $('#applist'); if (!apps || !list) { toast('Apps are still loading'); break; }
      const shown = [...list.querySelectorAll('[data-set]')].filter(r => r.style.display !== 'none').map(r => r.dataset.v);
      const cur = new Set(setOf(k)); shown.forEach(p => on === '1' ? cur.add(p) : cur.delete(p)); put(k, [...cur].join(','));
      list.querySelectorAll('[data-set]').forEach(r => { if (shown.includes(r.dataset.v)) r.querySelector('.toggle').classList.toggle('on', on === '1'); });
      syncAll(); toast((on === '1' ? 'Turned on ' : 'Turned off ') + shown.length + (shown.length === 1 ? ' app' : ' apps')); break; }
    case 'install': act('install'); break;
    case 'popupOk': closeSheet(); act('seenPopup', arg); break;
    default: act(a, arg);
  }
}
function colorSheet(pkg, name, row) {
  const cur = S['ac:' + pkg] | 0;
  openSheet(`<h3>${esc(name)}</h3><p>The island's colour for this app.</p><div class="sw" data-appc="${esc(pkg)}"><button class="auto${cur ? '' : ' on'}" data-c="0">Auto</button>${PALETTE.map(c => `<button data-c="${c | 0}" class="${cur === (c | 0) ? 'on' : ''}" style="background:${hex(c)}"></button>`).join('')}</div>`);
  $('#sheet .sw').onclick = e => { const b = e.target.closest('button'); if (!b) return; const v = +b.dataset.c; put('ac:' + pkg, v); if (!v) { delete S['ac:' + pkg]; } row.querySelector('.dot').style.background = v ? hex(v) : 'rgba(255,255,255,.1)'; closeSheet(); };
}
function applyAccent() { /* the island accent; the app keeps its section colours */ }

// charging style previews (same four drawings as the island)
/** a colour mixed with white (k = how much white) */
const mixWhite = (h, k) => { const n = parseInt(String(h).replace('#', ''), 16) || 0x30D158, m = x => Math.round(x + (255 - x) * k); return `rgb(${m(n >> 16 & 255)},${m(n >> 8 & 255)},${m(n & 255)})`; };
function drawCharge(cv, style) {
  if (style >= 4 && window.Lively) {   // the new styles: the very same drawing code as the phone
    const g = cv.getContext('2d'), pen = new Lively.Pen(g), t0 = performance.now(), col = parseInt(hex(S.chargeColor).slice(1), 16) || 0x30D158;
    (function f(now) { if (!cv.isConnected) return; g.clearRect(0, 0, cv.width, cv.height); Lively.charge(pen, style, .68, col, cv.width, cv.height, (now - t0) / 1000); requestAnimationFrame(f); })(t0);
    return;
  }
  const g = cv.getContext('2d'); if (!g.roundRect) g.roundRect = function (x, y, w, h) { this.rect(x, y, w, h); };
  const W = cv.width, H = cv.height, col = hex(S.chargeColor), lv = .68; let t0 = performance.now();
  (function frame(now) {
    if (!cv.isConnected) return; const t = (now - t0) / 1000; g.clearRect(0, 0, W, H); const cx = W / 2, cy = H / 2, s = Math.min(W, H);
    if (style === 1) { const bw = s * .9, bh = bw * .5, l = cx - bw / 2, tp = cy - bh / 2; g.strokeStyle = 'rgba(255,255,255,.6)'; g.lineWidth = 5; g.beginPath(); g.roundRect(l, tp, bw * .92, bh, 12); g.stroke(); g.fillStyle = 'rgba(255,255,255,.6)'; g.fillRect(l + bw * .93, cy - bh * .18, bw * .06, bh * .36); g.globalAlpha = .85 + .15 * Math.sin(t * 4); g.fillStyle = col; g.beginPath(); g.roundRect(l + 7, tp + 7, (bw * .92 - 14) * lv, bh - 14, 8); g.fill(); g.globalAlpha = 1; }
    else if (style === 2) { const r = s / 2 * .92; g.save(); g.beginPath(); g.arc(cx, cy, r, 0, 7); g.clip(); g.fillStyle = 'rgba(255,255,255,.13)'; g.fillRect(0, 0, W, H); const top = cy + r - 2 * r * lv; g.beginPath(); g.moveTo(cx - r, cy + r); for (let x = -r; x <= r; x += 2) g.lineTo(cx + x, top + r * .07 * Math.sin(x / r * 6 + t * 5)); g.lineTo(cx + r, cy + r); g.closePath(); g.fillStyle = col; g.fill(); g.restore(); }
    else if (style === 3) { const k = .5 + .5 * Math.sin(t * 3.2); g.fillStyle = col; for (let i = 3; i >= 1; i--) { g.globalAlpha = (40 * k / i + 20) / 255; g.beginPath(); g.arc(cx, cy, s / 2 * (.55 + .15 * i * (.6 + .4 * k)) * .9, 0, 7); g.fill(); } g.globalAlpha = 1; g.beginPath(); g.arc(cx, cy, s * .3, 0, 7); g.fill(); }
    else {   // style 0, the default: a liquid ring (the same drawing as the phone: two waves, rising bubbles, a light running along the arc)
      const st = s * .09, rad = s / 2 - st, inr = rad - st * .9, br = .5 + .5 * Math.sin(t * 2.2), lt = mixWhite(col, .35);
      g.fillStyle = col; g.globalAlpha = (26 + 30 * br) / 255; g.beginPath(); g.arc(cx, cy, rad + st * .6, 0, 7); g.fill(); g.globalAlpha = 1;
      g.save(); g.beginPath(); g.arc(cx, cy, inr, 0, 7); g.clip(); g.fillStyle = 'rgba(255,255,255,.08)'; g.fillRect(0, 0, W, H);
      const top = cy + inr - 2 * inr * lv, amp = inr * .085;
      for (let layer = 0; layer < 2; layer++) { const sp = layer ? 2.7 : 1.6, ph = layer ? 0 : 1.3, off = layer ? 0 : -amp * .6, fr = layer ? 5.6 : 4.2;
        g.beginPath(); g.moveTo(cx - inr, cy + inr); for (let x = -inr; x <= inr + 2; x += 2) g.lineTo(cx + x, top + off + amp * Math.sin(x / inr * fr + t * sp + ph)); g.lineTo(cx + inr, cy + inr); g.closePath();
        const gr = g.createLinearGradient(0, top - amp, 0, cy + inr); gr.addColorStop(0, lt); gr.addColorStop(1, col); g.fillStyle = gr; g.globalAlpha = layer ? 1 : .45; g.fill(); g.globalAlpha = 1; }
      for (let k = 0; k < 5; k++) { const life = (t * (.35 + .09 * k) + k * .37) % 1, bx = cx + inr * .62 * Math.sin(k * 2.1 + life * 3), by = cy + inr - (cy + inr - top) * life; if (by < top + amp) continue; g.fillStyle = '#fff'; g.globalAlpha = .6 * (1 - life); g.beginPath(); g.arc(bx, by, Math.max(1, inr * (.045 + .02 * (k % 3))), 0, 7); g.fill(); }
      g.globalAlpha = 1; g.restore();
      g.lineWidth = st; g.lineCap = 'round'; g.strokeStyle = 'rgba(255,255,255,.18)'; g.beginPath(); g.arc(cx, cy, rad, 0, 7); g.stroke();
      const sw = Math.PI * 2 * Math.max(.03, lv); g.strokeStyle = col; g.beginPath(); g.arc(cx, cy, rad, -Math.PI / 2, -Math.PI / 2 + sw); g.stroke();
      const ang = -Math.PI / 2 + sw * ((t * .45) % 1); g.fillStyle = '#fff'; g.globalAlpha = (140 + 110 * br) / 255; g.beginPath(); g.arc(cx + rad * Math.cos(ang), cy + rad * Math.sin(ang), st * .42, 0, 7); g.fill(); g.globalAlpha = 1;
    }
    if (style === 0 || style === 3) { g.fillStyle = '#fff'; g.beginPath(); const u = s / 24; g.moveTo(cx + 2 * u, cy - 7 * u); g.lineTo(cx - 4.5 * u, cy + 1.5 * u); g.lineTo(cx - .3 * u, cy + 1.5 * u); g.lineTo(cx - 1.5 * u, cy + 7 * u); g.lineTo(cx + 4.5 * u, cy - 1.5 * u); g.lineTo(cx + .3 * u, cy - 1.5 * u); g.closePath(); g.fill(); }
    requestAnimationFrame(frame);
  })(t0);
}

// ---------------- events from the phone side ----------------
let updD = null, updS = {};
window.lnEvent = (name, data) => {
  let d = data; try { if (typeof data === 'string') d = JSON.parse(data); } catch (e) { }
  switch (name) {
    case 'pics': {   // a picture changed on GitHub: every slot showing that folder swaps now; an emptied folder shows nothing
      ST = JSON.parse(LN.status()); const ch = Array.isArray(d) ? d : [];
      document.querySelectorAll('[data-pic]').forEach(im => { const f = im.dataset.pic; if (!ch.includes(f)) return; if (hasPic(f)) { im.src = picUrl(f); im.style.display = ''; } else { im.removeAttribute('src'); im.style.display = 'none'; } });
      document.querySelectorAll('[data-nopic]').forEach(e => { if (ch.includes(e.dataset.nopic)) e.style.display = hasPic(e.dataset.nopic) ? 'none' : 'contents'; });
      break; }
    case 'resume': ST = JSON.parse(LN.status()); S = JSON.parse(LN.get()); refreshLabels(); if (stack.length && stack[stack.length - 1].key === 'teach') reshow(); if (ST.a11y) ls('ln.a11yStage', '0'); autoGuide(); break;
    case 'insets': document.documentElement.style.setProperty('--sat', d.top + 'px'); document.documentElement.style.setProperty('--sab', d.bottom + 'px'); break;
    case 'apps': apps = d; document.querySelectorAll('#applist').forEach(l => { l.innerHTML = appRows(l.dataset.mode, l.dataset.key); }); break;
    case 'city': if (d && d.place) { S.weatherPlace = d.place; S.weather = true; toast('Found ' + d.place); refreshLabels(); } else toast('City not found'); break;
    case 'update': updD = d; updS = {}; showCard('update', 0, () => { const d = updD; openSheet(`${pic('update-popup-gif-pic', 'pic')}<button class="btn ubtn" id="ubtn" data-act="install" disabled style="--p:0%;margin-top:14px">OK</button>`, true); if (updS.ready) window.lnEvent('updateReady'); else if (updS.failed) window.lnEvent('updateFailed'); else if (updS.pct) window.lnEvent('updateProgress', updS.pct); }); break;
    case 'updateProgress': { updS.pct = d; updS.failed = false; const b = $('#ubtn'); if (b) { if (b.dataset.act === 'retryUpdate') { b.disabled = true; b.textContent = 'OK'; b.dataset.act = 'install'; b.style.removeProperty('--c-green'); } b.style.setProperty('--p', d + '%'); } break; }   // the download fills the Install button itself; no text in the card
    case 'updateReady': { updS.ready = true; const b = $('#ubtn'); if (b) { b.disabled = false; b.style.removeProperty('--c-green'); b.style.setProperty('--p', '100%'); b.textContent = 'OK'; b.dataset.act = 'install'; }
      if (!updS.auto && !document.hidden) { updS.auto = true; act('installAuto'); }   // downloaded: Android's installer opens by itself (once); OK opens it again
      break; }
    case 'updateFailed': { updS.failed = true; if (d && d.why) toast('Update: ' + d.why); const b = $('#ubtn'); if (b) { b.disabled = false; b.style.setProperty('--p', '100%'); b.style.setProperty('--c-green', 'var(--c-orange)'); b.textContent = 'Retry'; b.dataset.act = 'retryUpdate'; } break; }
    case 'noUpdate': { ST = JSON.parse(LN.status()); toast(ST.updCheck && !/^Up to date/.test(ST.updCheck) ? ST.updCheck : 'You have the newest version'); if (stack.length && stack[stack.length - 1].key === 'update') reshow(); break; }   // a check that could not read GitHub says so, not "newest version"
    case 'toast': toast(String(d)); break;
    case 'changeAnim': setTimeout(() => changeAnim(d || {}), 300); break;
    case 'popup': showCard('popup', 2, () => openSheet(`${pic('notification-popup-gif-pic', 'pic')}${d.message ? `<p>${esc(d.message)}</p>` : ''}<button class="btn" data-act="popupOk" data-arg="${d.stamp}">OK</button>`)); break;
  }
};

// ---------------- start ----------------
function start() {
  const app = $('#app');
  app.insertAdjacentHTML('beforeend', `<div class="screen" id="main"></div>
    <nav class="tabbar">${TABS.map(([k, l, ic, c]) => `<button class="tab" style="--tc:${c}" data-tab="${k}">${IC[ic]}<span>${l}</span></button>`).join('')}</nav>
    <div id="sheet"><div class="scrim"></div><div class="sheetbox"></div></div><div id="toast"></div>`);
  if (!(ST.a11y && ST.listener) && !S.setupDone) tab = 2;
  bar = window.glide($('.tabbar'), { initial: tab, selector: '.tab', onChange: i => { if (i !== tab || stack.length) setTab(i); } });
  renderTab();
  if (ST.splash) { const sp = document.createElement('div'); sp.id = 'splash'; sp.innerHTML = pic('splash-pic'); app.appendChild(sp); setTimeout(() => { sp.style.opacity = 0; setTimeout(() => { sp.remove(); runCards(); }, 450); }, 1600); }
  act('ready');
  autoGuide();   // first time: the Accessibility guide comes first
  setInterval(() => { if (!document.hidden) act('pollPics'); }, 1000);   // your uploads show within a second or two while the app is open
}
start();
})();

// search in app lists
document.addEventListener('input', e => {
  if (!e.target.classList || !e.target.classList.contains('appsearch')) return;
  const q = e.target.value.trim().toLowerCase(), list = e.target.parentNode.querySelector('#applist');
  if (list) { list.querySelectorAll('.setrow').forEach(r => { r.style.display = !q || r.textContent.toLowerCase().includes(q) ? '' : 'none'; }); syncAll(); }
});

// live previews of the phone's animations (same drawing code: lively.js)
(function lvLoop() {
  const L = window.Lively, t = performance.now() / 1000;
  if (L) document.querySelectorAll('canvas[data-lv]').forEach(cv => {
    const r = cv.getBoundingClientRect(); if (r.bottom < 0 || r.top > innerHeight) return;
    const g = cv.getContext('2d'), p = cv._pen || (cv._pen = new L.Pen(g)), [w, a, b] = cv.dataset.lv.split(':'), W = cv.width, H = cv.height, s = Math.min(W, H) * .82;
    if (!cv._t0) cv._t0 = t; const tt = t - cv._t0; g.clearRect(0, 0, W, H);
    switch (w) {
      case 'weather': L.weather(p, +a, b === '1', W / 2, H / 2, s, tt); break;
      case 'scene': L.scene(p, Math.floor(tt / 4) % 11, Math.floor(tt / 44) % 2 === 1, W, H, tt); break;   // goes through every sky
      case 'ringer': L.ringer(p, +a, W / 2, H / 2, s, tt % 3); break;
      case 'wifi': L.wifi(p, +a, W / 2, H / 2, s, tt % 3); break;
      case 'lowbat': L.lowBattery(p, W / 2, H / 2, s, tt); break;
      case 'buds': L.buds(p, W / 2, H / 2, s, tt % 4); break;
      case 'rec': L.rec(p, W / 2, H / 2, s, tt); break;
      case 'pin': L.pin(p, W / 2, H / 2, s, tt); break;
      case 'tick': L.tick(p, W / 2, H / 2, s, tt % 2.5, 0x30D158); break;
      case 'call': L.callWaves(p, W / 2, H / 2, s, tt, 0x30D158); break;
      case 'icon': L.icon(p, +a, W / 2, H / 2, s, tt); break;
      case 'charge': L.charge(p, +a, .7, 0x30D158, W, H, tt); break;
    }
  });
  requestAnimationFrame(lvLoop);
})();
