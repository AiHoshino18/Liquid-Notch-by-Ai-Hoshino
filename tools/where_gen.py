#!/usr/bin/env python3
"""Writes app/src/main/assets/ui/where.js, the "Where each animation shows up" guide.
Every example comes from AllAnimationsTest.CASES, so each one is proven by a test to give exactly that animation.
The phone's own events (SYSTEM) get the descriptions below. Run from the repo: python3 tools/where_gen.py"""
import json, re, os

R = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
T = open(os.path.join(R, 'app/src/test/java/com/liquid/notch/AllAnimationsTest.java'), encoding='utf-8').read()
SRC = open(os.path.join(R, 'tools/lively.src'), encoding='utf-8').read()
NAMES = [n for m in re.findall(r'// ICONS\d*: (.*)', SRC) for n in m.split()]

APPS = {'au.com.shiftyjelly.pocketcasts': 'Pocket Casts', 'com.android.chrome': 'Chrome', 'com.android.dialer': 'Phone', 'com.android.settings': 'Settings',
        'com.android.systemui': 'Android', 'com.android.vending': 'Play Store', 'com.audible.application': 'Audible', 'com.brave.browser': 'Brave',
        'com.coloros.alarmclock': 'Clock', 'com.coloros.soundrecorder': 'Recorder', 'com.coloros.weather2': 'Weather', 'com.discord': 'Discord',
        'com.facebook.katana': 'Facebook', 'com.facebook.orca': 'Messenger', 'com.flipkart.android': 'Flipkart', 'com.flow.mobile': 'Emochi',
        'com.google.android.apps.chromecast.app': 'Google Home', 'com.google.android.apps.classroom': 'Classroom', 'com.google.android.apps.docs': 'Google Drive',
        'com.google.android.apps.maps': 'Google Maps', 'com.google.android.apps.messaging': 'Messages', 'com.google.android.apps.nbu.files': 'Files by Google',
        'com.google.android.apps.nbu.paisa.user': 'Google Pay', 'com.google.android.apps.photos': 'Google Photos', 'com.google.android.apps.translate': 'Translate',
        'com.google.android.calendar': 'Google Calendar', 'com.google.android.deskclock': 'Clock', 'com.google.android.dialer': 'Phone', 'com.google.android.gm': 'Gmail',
        'com.google.android.googlequicksearchbox': 'Google', 'com.google.android.keep': 'Keep', 'com.google.android.youtube': 'YouTube', 'com.heytap.cloud': 'Cloud',
        'com.instagram.android': 'Instagram', 'com.janitor.ai': 'Janitor', 'com.hiwaifu.app': 'HiWaifu', 'ai.x.grok': 'Grok', 'com.deepseek.chat': 'DeepSeek', 'com.microsoft.copilot': 'Copilot', 'ai.perplexity.app.android': 'Perplexity', 'com.anthropic.claude': 'Claude', 'com.linkedin.android': 'LinkedIn', 'ai.moescape.android': 'Moescape', 'com.microsoft.teams': 'Teams', 'com.myntra.android': 'Myntra', 'com.netflix.mediaclient': 'Netflix',
        'com.nordvpn.android': 'NordVPN', 'com.openai.chatgpt': 'ChatGPT', 'com.reddit.frontpage': 'Reddit', 'com.sbi.lotusintouch': 'a bank app', 'com.shazam.android': 'Shazam',
        'com.snapchat.android': 'Snapchat', 'com.spotify.music': 'Spotify', 'com.tinder': 'Tinder', 'com.todoist': 'Todoist', 'com.truecaller': 'Truecaller', 'com.twitter.android': 'X',
        'com.ubercab': 'Uber', 'com.waze': 'Waze', 'com.whatsapp': 'WhatsApp', 'com.yahoo.mobile.client.android.mail': 'Yahoo Mail', 'com.zarz.mornye': 'a music app',
        'com.zerodha.kite3': 'Kite', 'in.amazon.mShop.android.shopping': 'Amazon', 'in.inshorts.app': 'Inshorts', 'in.swiggy.android': 'Swiggy', 'org.telegram.messenger': 'Telegram',
        'us.zoom.videomeetings': 'Zoom'}
KIND = {'example.app': 'any app', 'example.bank': 'a bank app', 'example.cafe': 'a café app', 'example.chat': 'a chat app', 'example.cloud': 'a cloud app',
        'example.files': 'a files app', 'example.fitness2': 'a fitness app', 'example.game': 'a game', 'example.health': 'a health app', 'example.home': 'a smart home app',
        'example.recipes': 'a recipe app', 'example.shop': 'a shopping app', 'example.space': 'a space news app', 'example.travel': 'a travel app', 'example.video': 'a video app'}
TAPS = {'ig_close_friends': 'Close Friends', 'ig_story': 'Your story', 'ig_reel': 'Share on a new reel', 'ig_highlight': 'Add to highlight', 'ig_note': 'Share on a note'}

SYSTEM = {
    'airplane_on': 'You turn airplane mode on.', 'airplane_off': 'You turn airplane mode off.', 'dnd_on': 'You turn Do Not Disturb on.', 'dnd_off': 'You turn Do Not Disturb off.',
    'torch_on': 'You turn the torch (flashlight) on.', 'torch_off': 'You turn the torch off.', 'hotspot': 'You turn your hotspot on.', 'bt_on': 'A paired Bluetooth device connects.', 'bt_earbuds': 'Your earbuds connect (the case opens, both buds come out).', 'bt_overear': 'Your headphones connect.', 'bt_speaker': 'A Bluetooth speaker connects.', 'bt_car': 'Your car connects over Bluetooth.',
    'bt_off': 'A paired Bluetooth device disconnects (for more than a second).', 'location_on': 'You turn location on.', 'location_off': 'You turn location off.', 'nfc': 'You turn NFC on or off.',
    'saver': 'You turn battery saver on.', 'dark_mode': 'You switch the phone to dark mode.', 'light_mode': 'You switch the phone to light mode.',
    'rotation': 'You switch auto-rotate on or off (Smart Island › Auto-rotate).', 'usb': 'You plug in a USB cable for files or a USB device.', 'headset': 'You plug in wired headphones.',
    'storage_full': 'Your storage is almost full.', 'hot': 'The phone gets hot.', 'cool': 'The phone has cooled down after being hot.', 'full_charge': 'The battery is full while charging (also phones that stop at 80–85%).',
    'wireless': 'You put the phone on a wireless charger.', 'fast_charge': 'You plug in a fast charger.', 'unplug': 'You unplug the charger.', 'critical_bat': 'The battery drops to critical.',
    'wifi_connect': 'Wi-Fi connects.', 'mobile_data': 'The phone switches to mobile data.', 'time_changed': 'You change the clock (a real change, not the network nudging it).',
    'app_installed': 'An app is installed.', 'app_removed': 'An app is uninstalled.',
    'wifi_switch': 'You move to another Wi-Fi network, or your Wi-Fi changes band (2.4 GHz ↔ 5 GHz ↔ 6 GHz). Seeing the network name needs location allowed for Liquid Notch.'}

rows = re.findall(r'\{"((?:[^"\\]|\\.)*)", "((?:[^"\\]|\\.)*)", "((?:[^"\\]|\\.)*)", "((?:[^"\\]|\\.)*)", "((?:[^"\\]|\\.)*)", "((?:[^"\\]|\\.)*)"\}', T)
un = lambda s: s.encode().decode('unicode_escape').encode('latin-1').decode('utf-8') if '\\u' in s else s.replace('\\"', '"')

def app(p):
    if p in APPS: return APPS[p]
    k = p.split('.', 1)[1] if '.' in p else p
    return KIND.get(k, 'any app')

def how(pkg, chan, mode, title):
    a = app(pkg); cn = chan.split('|', 1)[1] if '|' in chan else ''
    kind = f' · kind: “{cn[:1].upper() + cn[1:]}”' if cn and not cn.startswith('http') and len(cn) < 40 else ''
    if mode == 'c': return f'A message in {a} from {title}'
    if mode == 'x': return f'A group message in {a}'
    if mode == 'p': return f'In progress in {a}{kind}'
    if mode.startswith('h:'): return f'Share in {a} after tapping “{TAPS.get(mode[2:], "the share button")}”, while it posts'
    return f'A notification from {a}{kind}'

W = {}
for pkg, chan, mode, title, text, exp in rows:
    e = W.setdefault(exp, {'ex': []})
    if len(e['ex']) >= 3 or any(x[0] == app(pkg) and x[1] == how(pkg, chan, mode, title) for x in e['ex']): continue
    e['ex'].append([app(pkg), how(pkg, chan, mode, un(title)), un(title), un(text)])
for k, v in SYSTEM.items(): W.setdefault(k, {'ex': []})['sys'] = v

missing = [n for n in NAMES if n not in W or not (W[n]['ex'] or W[n].get('sys'))]
assert not missing, 'no guide for ' + ' '.join(missing)
out = '/* GENERATED by tools/where_gen.py from AllAnimationsTest (every example is tested to give exactly that animation). */\nwindow.WHERE = ' + json.dumps({n: W[n] for n in NAMES}, ensure_ascii=False, separators=(',', ':')) + ';\n'
open(os.path.join(R, 'app/src/main/assets/ui/where.js'), 'w', encoding='utf-8').write(out)
print(len(NAMES), 'animations,', sum(len(W[n]['ex']) for n in NAMES), 'tested examples,', sum(1 for n in NAMES if W[n].get('sys')), 'phone events')
