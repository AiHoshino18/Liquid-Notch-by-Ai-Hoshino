# Liquid Notch changes

## 8.0: Only when it happens, always moving, and setup that shows you every tap

- **Updates reach the phone more reliably.** Every start looks for a new version (it was once an hour), a failed download is tried again a minute later (it used to wait until the app was closed and opened), and More › Check For Update shows the repo, what the last check found, and why a download failed. A check that cannot read GitHub now says so instead of "You have the newest version". New Android.yml (same steps as Liquid Stats, whose updates work).
- **Screen recording red dot, like the iPhone.** While the screen is recorded a red dot with the time stays in the island the whole time. Android 15 and newer tell Liquid Notch directly (new permission DETECT_SCREEN_RECORDING, no prompt); older phones are read from the screen recorder's notice (Android's own, OnePlus / OPPO, Xiaomi, Samsung and others). It used to show nothing for many recorders.
- **White covers get a white wave.** Auto wave colour used to look only at colourful pixels, so a white, grey or black-and-white cover fell back to blue. Now a white cover gives a white wave, a black or grey one silver, and a colourful one its main colour (by area, not a muddy average).
- **More wave styles:** Bars, Line, Dots, Mirror, Spectrum, Pulse, Double line, Heartbeat and Blocks (Features › Music › Wave style).
- **More colours:** 30 colours to choose from (was 16) for the wave and everywhere else colours are picked.
- **10 s back / 10 s forward** in the big player, shown only when the playing app can jump inside a song. Switch: Features › Music › 10 s skip buttons (on by default).
- **The island always shows the song that is playing now.** When a song ended and the next one started by itself, the small island kept the last song's cover until you tapped it or pressed next. The cover now changes the moment the player moves on (the second island too).
- **Music buttons and the progress line, fixed for good.** The island now watches every open player, not only the first one it saw, and follows the one you last pressed play in: with Liquid Dark and Spotify (or Bitchord, Apple Music, YouTube Music …) both open, it used to stay on the first one and send your presses there. Each press is checked a moment later, and if the player did not react it is sent once more as that player's own media key (exact Play / Pause / Next / Previous, so a second try never undoes the first). A seek a player dropped while loading is asked again. While your finger is on the island, other live activities updating can no longer swap the card under it, so a press is never lost. A player that has not said how long the song is yet gets a line that waits for it (no stuck line).
  - Also: Play / pause, previous / next, 10 s back / forward and the progress line now go straight to the player the island shows (they used to go to whatever the notification listener held, which was nothing or another app after Android briefly disconnected it: nothing happened and the line jumped back). When a player does not offer a control, the same press is sent as a media button or fast forward / rewind. The line moves at once and stays where you tapped; its touch area is taller.
- **The dots under the island are gone.**
- **Simpler player:** the 10-second back / forward buttons are gone, and the playing line only shows where the song is (it can not be dragged). Play / pause, previous and next stay.
- **Every animation checked (all 312 drawn ones), and the picking redone.** The notification's own channel decides first (Instagram "Posting…", Chrome "Downloads", Drive "Uploads and downloads", WhatsApp "Sending media", Discord "Direct messages"…), so the words can no longer mislead: a Chrome download is a download (it was the globe, which looked like a time zone), a Close Friends story upload is the green ring (it was a post: Liquid Notch now notices the Close Friends / Your story / Share button you tap in Instagram, Snapchat, YouTube, WhatsApp and Telegram), someone else's "uploaded a video" is not your upload. Every upload and download gets a transfer animation, never the app's picture, and keeps it for the whole transfer. A test now gives every animation its own real notification; it found and fixed 6 more wrong picks (a mail about "meeting notes", a podcast episode shown as TV, a failed upload, Discord leaving voice shown as joining, WhatsApp "(edited)", Keep reminders) and one animation that could never play (WhatsApp reply).
- **33 new animations, 345 in all:** downloads and uploads for every app; Google Drive (upload, download, shared, comment, access request), Photos (backing up, backed up, memories, free up space), Files (clean up, Quick Share), Gmail, Meet, Calendar, Tasks, Keep, Maps (location sharing, offline maps, time to leave), Play Store (updating, updated, Play Protect), Gemini, Google Pay, YouTube (your upload, download) and Call Screen; Emochi (a character's reply, a picture) and Janitor (a reply, new stories).
- **Debug log:** `adb logcat -s LiquidNotch` shows every tap Liquid Notch notices in Instagram, Snapchat, YouTube, WhatsApp, Telegram, Drive, Photos, Files and the Play Store, what it means, and every Instagram notification with the animation it got and why.
- **About like Liquid Dark:** one card with the app (logo, version, build), Check for updates, and Credits (♥︎★ Ai Hoshino with a red heart and a black star), with your credits GIF in a frame under it.
- **Headphones connect like on an iPhone:** when earbuds connect, their case opens and both buds rise out with a ring pulsing; headphones, speakers and your car have their own animation too. The island opens big with the name and battery ring, then closes by itself. Settings › Bluetooth Connection: pick the animation (Auto / Earbuds / Headphones / Speaker / Car / Classic), turn the big card and the battery ring on or off. 344 drawn animations, 377 in all.
- **The preview at the top of the app:** centred again and no longer covering the clock and battery (they fade under a wide island, like on an iPhone). Display › Preview in this app: move it left / right and up / down yourself, or switch the fade off.
- **HiWaifu and Moescape sit with Emochi and Janitor** under AI companions.
- **Text messages:** a message from a contact with no saved name (a plain number) was taken for your own reply, so every message after the first one in that chat stayed quiet; and after you once replied from the notification, some messaging apps kept that reply on every later notification, which also kept new messages quiet. Both fixed. Every SMS notification is now in the debug log (`adb logcat -s LiquidNotch`) with why it showed or stayed quiet.
- **AI assistants (ChatGPT, Claude, Gemini, Perplexity, Copilot, DeepSeek, Grok, Le Chat, Meta AI):** a finished research report (pages with a lens sweeping over them), a made image (a picture appearing out of a sparkle), a made video (frames sliding past a play button), a task it ran by itself (items ticked one by one) and code it wrote (a terminal typing, then a green tick). Plain replies keep the sparkle. 340 drawn animations, 373 in all.
- **YouTube gets its own animations:** a new video (a thumbnail with a bell), a Short (a tall clip swiping up), going live (a broadcast pulsing), a premiere (a countdown ring), a reply to your comment, a heart on your comment, a channel's post or poll, and a subscriber milestone (bars climbing, confetti). A channel's "uploaded" is no longer mistaken for your own upload.
- **Reddit and LinkedIn too:** upvotes (an arrow bouncing), trending posts (a line rising to a flame), profile views (an eye over a profile card) and jobs (a briefcase). 335 drawn animations, 368 in all.
- **Social preview updated:** 373 live animations, and YouTube and AI chats in the list.
- **HiWaifu and Moescape, checked again:** the apps' own news is told apart from a character talking: free daily Mochi or crystals show a gift, "energy is full" a full battery, a Premium sale the sale tag. Moescape's Image Gen, Video Gen and Music Gen results, and being @mentioned in a group chat, get their own animations; HiWaifu's mood pictures play the picture one. A character saying "I have a gift for you" is still a character talking.
- **Character messages always come through (HiWaifu, Moescape, Emochi, Janitor):** these apps send plain notifications, so the character, the room and the message are now read however the app words them ("Ai Hoshino" / "hey", "Moescape" / "Ai Hoshino: hey", "New message from Yae Miko", "Yae Miko sent you a photo", "haha" / "Columbina: …"). They show as a chat with the character's name, are never dropped for coming on a quiet channel, and every one is written to the debug log.
- **Moescape gets its own animations:** a character's reply (a coral bubble with a sparkle), pictures you asked for with /image (two frames filling in), a generated video (a film frame with a play button), a reply read aloud (a play button with dancing sound bars), and a scene where another character speaks up (three bubbles taking turns). HiWaifu rooms now play the group animation, and a character only talking about a picture no longer plays the picture one. 323 drawn animations, 356 in all.
- **HiWaifu gets its own animations:** a character's reply (a teal bubble with little ears and typing dots), a picture from your story (a scene sliding into its frame), and a group room (three bubbles popping in). 318 drawn animations, 351 in all.
- **What Instagram taught us, for every animation:** apps do not always report your tap, and the same notification can mean different things. So for the apps whose animation depends on what you chose (Instagram, Snapchat, YouTube, WhatsApp, Telegram, Drive, Photos, Files, Play Store), Liquid Notch keeps the last screen you were on in that app for 90 s (its title, what is ticked); when an upload comes with no tap noticed, that screen decides (Snapchat: My Story ticked → story, Spotlight → Spotlight; YouTube upload screen → upload; Telegram story audience → story; WhatsApp status → status). A tap noticed a moment late now wins for the rest of the upload (the next progress update used to put the first guess back).
- **The preview island sits where your real one does:** the app's preview put the island at its own centre plus your Horizontal setting in phone units, so it could end up in the corner. Now it uses where the real island actually sits on your screen (centred on your camera), scaled to the preview, and always stays inside it.
- **New notifications always show, even on the blank page:** a new notification, a new message in a chat already on the island, or a new upload / download shows for its full time, then the island goes back to blank.
- **Instagram, tested on a real phone:** Close Friends shows the green ring (confirmed in the log). Both share buttons now have a catcher, since Your story sends no signal either, so a normal story right after a Close Friends one is the normal ring again. Every time the share screen opens, the last choice is forgotten. The tap is caught once and passed on once (it was caught twice). Instagram's other Share button is a story, not a highlight.
- **Instagram Close Friends, caught for real:** a recording from a real phone showed Instagram sends no tap signal at all for Close Friends (only "screen changed"). So on the share screen Liquid Notch places an invisible spot exactly over the Close Friends button; tapping it notes Close Friends and passes a real tap straight on to Instagram, so sharing works as always and the island shows the green ring. Live Animations › Catch the Close Friends tap (on by default).
- **Instagram, from your log:** Instagram does not send the usual "button clicked" signal for its Close Friends / Your story buttons, so Liquid Notch now listens to every signal Instagram sends about those buttons (focus, selection, a change on the button) and treats it as the tap; the log shows each one ("ig event …"). "Media uploading…", which comes first for stories and posts alike, is a plain upload now, not the post animation.
- **Charging voltage:** the open charging card read the battery before knowing its voltage, so it showed 0.00 V (and 0.0°); now it reads them first, understands phones that report µV or V, and shows — instead of a wrong 0.
- **Close Friends, found ten ways:** the button's words; the words inside it; its view id (the same in every language, Instagram calls them "besties" inside); the label drawn on top of a picture-button; Close Friends in 10 languages; the ticked row on the Share sheet; the notification's own words; your taught rules; the tap is kept 3 minutes after the upload finishes (it used to be dropped right then, so "Your story was shared" went back to the normal ring); and if the tap is noticed after the animation showed, the island switches it to the green ring. Teach › Taps noticed shows each tap and what it means, so you can see it work.
- **The same for other apps:** the button you tap also decides Snapchat (My Story, Spotlight), YouTube (Upload, Download), WhatsApp (status), Telegram (story), Google Drive (Upload, Download), Photos (Back up, Free up space), Files (Quick Share, Clean) and the Play Store (Install, Update). A friend's chat is never taken for your own upload.
- **All 315 drawn animations audited again:** every one of the 302 real notifications in the tests is also checked from another app (an app's own animation never leaks: fixed the Play Store one), as a friend's chat message (fixed the private tabs one), in capitals, with double spaces / line breaks / no-break spaces (fixed: 71 animations used to miss with odd spacing, Close Friends among them) and with "..." for "…", and the button you tap in Instagram changes nothing in any other app.
- **Instagram Close Friends, for good:** the Close Friends / Your story button you tap now decides every Instagram notification about your own story (not only the uploading one), so "Your story was shared" after a Close Friends share is the green ring. On the Share sheet, the row that is ticked (Close Friends or Your story) is read when you tap Share. A friend's story is never taken for yours. Teach › Recent notifications shows the last button noticed in each app, so you can see it worked. (The last two test builds did not finish, so this is the first build with the tap detection on your phone; after installing, check that Liquid Notch is still on in Accessibility.)
- **Weather from your phone's weather app:** while your weather app is open, the island reads its temperature, sky (haze shows as haze, not sun), high / low and the next hours from its screen, and uses them for 2 hours ("From your weather app"). The Open in the Weather page now opens the app itself. Hours are 12-hour (1 PM), or 24-hour if you pick it.
- **Weather off and weather changes:** the Weather switch turns every bit of weather off (icon, pop-ups, rain alerts). New: Pop up when the weather changes (clear to rain, cloudy to sunny, or 4° warmer / colder), at most every 20 minutes.
- **Switching Wi-Fi gets its own animation:** another network, or the same one moving between 2.4 GHz, 5 GHz and 6 GHz ("Wi-Fi · 2.4 GHz → 5 GHz").
- **Private tabs get their own animations:** Chrome's "Close incognito tabs" (a dark tab with a blinking mask) and Brave's "Close all private tabs" (a purple window whose eye gets crossed out), instead of the globe. 315 drawn animations, 348 in all.
- **Blank page:** swipe the island past the last live activity to an empty island; it stays blank even with music, downloads or notifications waiting (pop-ups still pass), until you swipe again. On by default (Gestures).
- **Downloads and uploads stay until they are done:** a bar that is not full yet keeps it on the island whatever the words say ("Downloaded 45 MB of 100 MB" used to end it).
- **Downloads you can see are moving:** the download and upload animations are redrawn in bright colour (a blue disc with a moving arrow and a green bar for downloads, purple and orange for uploads), shown in full colour the whole time they move, with their bar at the real %. Paused, waiting for the network or no internet: the whole animation turns grey until it moves again.
- **Torrent apps (BitTorrent, µTorrent, Flud, LibreTorrent…):** "Downloading: 1" is a download on the island until the app says none is downloading, then Download complete. Their notification has no %, so it comes from the app's own screen: open it once and the island shows the %, and the time left, moving on by itself.
- **Video times in Chrome, Brave and other browsers:** the time follows the video's own speed (1.25×, 2×), stands still while it loads, re-checks with the player every 10 seconds, and a length a site got wrong (an ad's, a stream's) shows no end time instead of a wrong one. Also fixed: the music wave colour did not update.
- **Teach an animation (new):** Features › Live Animations › Teach an animation. Pick one, then do the task once (share a Close Friends story, start a download…): that notification is learned with its app, its kind and the button you tapped, and gets your animation from then on, before anything Liquid Notch would pick. Each rule can be limited to that kind or that button, need words, be changed or deleted.
- **Every animation plays out:** each one stays at least 9 seconds (8–20, Features › Live Animations), even when the notification itself is shorter: no more popping up for a few seconds and vanishing. This covers all 312 animations, the phone's own alerts and uploads.
- **Playground (new):** tap any of the 345 animations and it plays in your notch, just for fun: the 312 live animations, the 22 weather skies (on a weather card) and the 11 charging styles (on the charging island). Search by name or group.
- **Where each animation shows up (new):** a guide to why and when every animation plays, with up to 3 real examples each (the app, the kind of notification, its words) so you can make it happen yourself. Every example is checked by a test to give exactly that animation; the phone's own events say what to do (turn on airplane mode, plug in a fast charger…). The 22 weather skies say which weather and time of day bring them, and the 11 charging styles say where to pick them. Try it and Teach it buttons on each.
- **Teach, much better:** Recent notifications lists what the island showed, the animation each got and why (your rule, the button you tapped, the kind of notification, or its words); a wrong one is fixed with one tap, without doing the task again. Try it on every rule. Teaching the same thing twice replaces the old rule instead of adding a second one. A stray tap (like OK) is no longer required by the rule, only a share button Liquid Notch knows (Close Friends, Your story…); others are offered as a chip. "Learning now" shows correctly (it never showed).
- **Change the animation that played:** tap the animation on an open live activity: "Only here" (this app and kind), "Everywhere" (the swap) or "No animation here".
- **Fixed:** the app could not build ("Resource compilation failed"): an apostrophe in the Accessibility description was not escaped.
- **No more blinking:** a download or upload changes its words and bar in place, also when you open it.
- **Notifications that went missing now show:** the same text again ("New message" twice), text kept only in a list or a summary, a "summary" with nothing under it, and apps whose channels another notch app left on Silent (restore them from its file, below).
- **Weather works:** from your phone's own weather app (ColorOS Real-time weather and others; no location needed), and the internet weather no longer gives up without a location (it asks Android for one, then uses your time zone's city).
- **No double pop-ups, fixed:** a channel that pops up is quieted the moment it does (WhatsApp makes a new one for every chat), "all apps" really is every installed app, and like Dynamic Notch the old settings are saved in Download › Liquid Notch › notif_setting_liquid_notch.json. **Restore from a file** puts them back, from that file or from Dynamic Notch's notif_setting_dynamic_island.json.
- **All on / All off** light up blue for what the list really is (the other one grey), everywhere.
- **One more animation, 312 in all:** a song found (Shazam, SoundHound, Pixel's Now Playing): rings of sound go out and the note answers.
- **Every tap goes to the exact place.** Apps replace a notification's links whenever they update it (an Instagram story uploading, a download, a chat), so the first link could be dead: a tap did nothing or opened only the app's start page. Every tap, button and reply now uses the notification as it is right now (buttons are found by their name), with the app itself as a last resort. The island's own alerts (Bluetooth, Wi-Fi, battery, sound mode, DND, location, storage, time zone, VPN…) open the setting they are about; charging opens battery usage; the calendar countdown opens that event.
- **Swipe between live activities**, small or open (no dots in the way); the one you swipe to stays; anything new pops up in front and you can swipe back.
- **Charging stays until you unplug** (level and speed keep updating, also after a restart), in front for its first moments, then behind music; a new liquid default animation (waves, bubbles, a light running round the ring).
- **Haptics** for long press (opening the app), taps, swipes, buttons and pop-ups, from the vibrator itself (felt even with the phone's touch vibration off): Light / Medium / Strong, or off.
- **Choose your animations:** tap any in the gallery and pick another to play in its place, or Off.
- **Music wave bars** can be turned off.
- **Website and share picture updated** for the 29 new WhatsApp animations: the social preview now names WhatsApp, the gallery picture shows the WhatsApp page, and the site lists swiping between live activities, haptics and choosing your animations.
- **Back fast after "clear all":** the music is watched by the island service itself (no waiting for Android to reconnect the notification listener), and the listener is asked to reconnect at once, then after 1, 3 and 8 seconds.
- **Fits everywhere:** choices with many options wrap as chips instead of running off the screen; text in the small island always stays on one line; the closed bottom sheet no longer peeks out as a second glass bar under the tab bar.

- **Updates fixed (like Liquid Dark):** one download at a time (several downloads used to break each other's file, so the card got stuck), every check before installing (complete file, SHA-256, really Liquid Notch, the right build number, the same Ai Hoshino key, newer than the installed one), and OK opens Android's own installer from the app you are looking at (the old silent installer could be blocked by Android, so nothing happened). A stalled download turns into Retry. After an update the old files and the "update ready" note are cleared.
- **No more closing right after an update:** a setting saved with another type by an older version is converted instead of crashing the app.
- **29 WhatsApp animations** (no logo, the features themselves): messages with blue ticks, groups, voice notes, photos, videos, round video notes, documents, stickers, location, live location, contacts, polls, reactions, replies, mentions, status, voice and video calls, missed calls, channels, communities, view once, disappearing messages, events, payments, pinned, edited and deleted messages, encryption. Picked from WhatsApp's own wording; a friend's words never pick one.
- **All on / All off** on every app list (No double pop-ups, Hide notch in apps, Blocked apps…). With a search, only the apps shown change.
- **Auto hide** is on the Island page (optional, off by default) and also hides the island while music is on pause; anything new brings it back.
- **Plain island:** one switch takes every colour away from around and inside the island (glow, glass rim, app colours, weather skies, album art), leaving it black or clear.
- **Screen edge light** (the coloured light around the screen edges) has its own on/off switch on the Island page.

- **License: now MIT** (was GPL-3.0). Use, change, share and even sell it, just keep the copyright notice.

- **New setup step: Allow background activity and Allow auto launch** (like Liquid Dark): Liquid Notch opens your phone's own Battery usage page (OnePlus, OPPO, Realme: Power consumption controls) directly, with pictures of both switches and your GIF from the new background-activity-gif-pic folder.

- **Accessibility setup can go back:** the last card has Back to step 2 (switch greyed out?) and Back to step 1, like Liquid Dark.

- **Update card:** just your update GIF and an OK button. The new version downloads by itself as soon as it is found (the button fills with green), then Android's installer opens by itself; you only confirm. OK opens it again if you closed it. No text in between.

- **Accessibility step 2:** tapping OK now takes you to your home screen before Liquid Notch closes, instead of showing whatever app was open before.

- **Made with ♡ by Ai Hoshino ★:** About now has a Credits card, a heart and a little closing note. The project has a new README, a one-page website that the build publishes on GitHub Pages, and a social preview picture.
- Setup comes first, one step at a time and Accessibility first: each step is a card with your own GIF on top, pictures of every tap (screenshots from a real phone, with bright marks in a different colour for each step) and a button that takes you there.
- Android 13+ "Restricted setting" handled step by step: open Accessibility once, then App info › ⋮ › Allow restricted settings (Liquid Notch knows when it is done and skips straight to the switch), then turn it on and allow full control.
- Cards never clash: one card at a time, in order (an update first, then the setup steps, then your popup), never under the splash and never while you are in Settings for a step. Not now only skips a step until you open the app again; then it asks again, and once Accessibility is on each card takes you straight to the next setting.
- Then Notification access, Run in the background (with Battery usage › Allow background activity for OnePlus, Oppo, Realme, Xiaomi, Vivo, Samsung) and No double pop-ups (full notification control); once Accessibility is on, the island tells you what to tap while you are in Settings.
- A new version is found right away too: an open Liquid Notch checks for updates every 1000 ms (closed too: the island checks every 1000 ms while the screen is on), downloads it, checks it and shows the Update ready card with your update GIF; tap Install and your settings stay.
- Every picture and GIF changes right away: an open Liquid Notch checks one small file on GitHub every 1000 ms; every place a picture shows (the four setup cards, splash, popup, update card, About logo and credits, Notch disappears) swaps to your new upload at once, even inside a card that is already open, and shows nothing the moment its folder is emptied.
- Three new picture folders for those steps: accessibility-gif-pic, notification-access-gif-pic and full-control-gif-pic (background-allow-gif-pic is used on its step too); resend works for them.
- New app logo, splash and GitHub profile picture; a new logo still builds a new APK by itself, so every phone updates.
- Every progress fill is liquid now: colours rise with a rippling edge, and sound, video and text fill left to right with a rippling edge too.
- If Android disconnects notification reading, Liquid Notch reconnects it within a minute, so notifications keep reaching the island.
- Every alert now fires only when the thing really happens: sound mode, headphones, airplane mode, Do Not Disturb, NFC, Bluetooth, battery saver and hotspot only on a real change (never repeated, never at start-up).
- Battery low and critical at the moment it drops (not when you unplug an already-low phone); fully charged also for phones that stop at 80–85%; a loose cable no longer flashes unplugged and charging.
- Clock changed only for a real change (the network nudges it all the time); time zone only when the zone changes.
- Camera in use no longer fires for face unlock or the torch; microphone in use ignores the Hey Google listener and apps Android silences.
- Bluetooth: only your paired devices, and a one-second drop-out is not a disconnect.
- Internet: no internet also when Wi-Fi is connected but has no internet; back online only after you were told it was gone; no alerts while the screen is off or in airplane mode; Wi-Fi ↔ mobile data told once it settles.
- Calls: missed, declined, not answered, voicemail and the real talk time from the call log; internet calls (WhatsApp, Telegram…) say when they end; a missed-call notice is no longer taken for a live call.
- Notifications pop up only for real news: not when an app re-posts the same thing, adds your own reply, or brings back a message you already saw; Do Not Disturb is respected; codes are never shown twice.
- Alarms only when they ring (not Upcoming alarm or Snoozing); recording only while it records; download complete only when it really finished; calendar skips events you declined or that were cancelled.
- Chats: a friend's own words never pick the animation ("my streak is ending lol" is a chat, not a streak warning); the app's own wording does (Reacted ❤ to your message, 🎤 Voice message, sent you a Snap); shop and bank texts still show deliveries and payments.
- Word matching fixed: train is not in training, rain not in brain, party not in third-party, gate not in navigate; a person's email stays an email.
- Uploads and downloads use the animation itself as the progress, at full size: an Instagram story posting fills its own story ring, a reel fills up with colour, a voice clip's waves fill left to right, a download fills from the top; when it is done the animation pops; routes show the turn.
- Brighter, smoother colours: every coloured shape blends its colour softly (lighter at the top, deeper at the bottom) instead of one flat tone, and story rings (Instagram, close friends, Live, highlights, Snapchat and Telegram stories) are one continuous turning gradient instead of separate coloured bands.
- Every animation now has its own colour pair: the grey and dark parts of all 249 named animations take vivid colours (Instagram pinks and oranges, Snapchat purple and blue, Discord blurple, Telegram blue, Messenger violet, and a pair for each kind of event), white outlines get a light tint, and weather, sound mode, Wi-Fi, earbuds and battery get their own colours too.
- Every animation shows an upload or download with its own colours, each in the way that fits it: clocks and circles fill around, charts, vehicles, sound and text fill left to right, everything else fills up like liquid.
- The 12 animations that nothing used to trigger now have their real events: auto-rotate switched (new setting), phone cooled down after being hot, wireless and fast charging, casting your screen, items in your cart, card payments, wallet top-ups, continue straight and head north on a route, movie tickets, new TV episodes, plus account locked and texts in the Messages app.
- No animation ever stands still: the ones that stopped after a second loop, every one keeps a soft breath, and after a while they slow down instead of freezing.
- Fixed: small alert islands showed the animation's code name as text instead of the animation; calls, alarms, timers, charging and speed now move too.
- 48 more tests (all passing).

## 1.6.0: Social app features
- 104 feature animations for Instagram, Snapchat, Discord, Telegram and Messenger (no logos, the features themselves).
- Instagram: story ring, close friends, story replies, story mentions, reels, posts, carousels, double-tap like, comment like, Live, DMs, vanish mode, Notes, broadcast channels, collabs, tags, follow requests, remix, original audio, highlights, message requests, screenshots.
- Snapchat: photo and video Snaps, chats, opened, screenshot, replay, streak flame, streak about to end (hourglass), Snap Map, Spotlight, stories, group stories, My AI, calls, Memories, Snapscore, Lenses, Bitmoji typing, new friends.
- Discord: servers, DMs, mentions, @everyone, voice channel join / leave with the speaking ring, Stage, Go Live, events, friend requests, reactions, threads, forums, server boosts, Nitro gifts, Activities, Soundboard, Highlights, online, roles, calls.
- Telegram: cloud chats, secret chats, self-destruct timers, channel posts with views, voice chats, round video messages, voice messages, polls, quizzes, Stars, gifts, stories, live stories, scheduled messages, reminders, bots, mini apps, boosts, Premium, Saved Messages, topics, stickers, reactions, live location, friends joining.
- Messenger: chats, vanish mode, reactions, polls, plans, live location, Rooms, watch together, nicknames, themes, end-to-end encryption, screenshots, Notes, games, payments, voice clips, seen.
- Picked from each notification's words for that app (69 more test cases, 111 in all, all passing).

## 1.5.0: Live animations for everything
- 145 new live-activity animations (175+ in all with weather and charging), each drawn in code at 60 to 120 fps.
- Every notification gets the one that fits, from what it says and which app sent it: a scooter for food on the way, a car for your ride, a van for parcels, hearts for likes, a plane for flights, a train, a runner, a heartbeat, a cake, a doorbell….
- Tested on 42 real-style notifications (Swiggy, Uber, Amazon, Instagram, Paytm, Zerodha, IndiGo, IRCTC, Maps, Fit, Strava, YouTube, Duolingo, ChatGPT, Ring…).
- System events animate too: airplane mode, do not disturb, torch, hotspot, Bluetooth, location, NFC, battery saver, dark mode, USB, headphones, microphone, camera, storage, hot phone, full charge, unplug, critical battery, VPN, Wi-Fi / mobile data, time zone, clock change, app installed / updated / removed.
- New Live Animations page (Features) plays all of them, with a switch.

## 1.4.0: Animated weather and alerts
- Animated weather: 11 conditions, day and night (22 skies): the sun turns and glows, clouds drift, rain and snow fall, lightning flashes, stars twinkle, fog drifts, wind blows.
- Open the weather island and the whole island becomes the sky, with animated hourly icons.
- Animated ring, vibrate and silent alerts (the bell swings, the phone shakes, the bell gets crossed out).
- No internet and Back online animations, low battery blink, earbuds that pop in, a pulsing recording dot, a pin that drops when you arrive, a tick that draws itself.
- 7 new charging styles (11 in all): Glass, Bubbles, Orbit, Sparkles, Petals, Heartbeat, Freeze.
- Battery info when charging is open: temperature, voltage, health and current.
- All drawn in code (no picture files), sharp at any size, at your screen's full 60 to 120 fps; small idle icons rest after a few seconds to save battery.
- Settings show every animation live (Weather and System Live Alerts pages, island preview).

## 1.3.0: Fluid like the Dynamic Island
- Apple-style motion: every size change is a real spring (duration + bounce, Apple's model), lively when opening, calm when closing.
- Runs at your screen's full speed: 60, 90 or 120 fps, and asks for the top refresh rate while the island moves.
- Content morphs through a blur; new content pops in part by part on small springs.
- Press the island and it squishes; a new arrival gives it a jelly bump; a blocked call shakes it.
- Two things at once: the second island splits off as a liquid drop with a gooey bridge, and merges back the same way.
- Every notification animates in, system and silent ones too; each kind has its own flourish (messages wiggle, silent mode shakes, charging flashes, earbuds hop).
- Chats (Instagram, WhatsApp, Telegram, Messages…) show the person's picture with the app's small badge.
- No double pop-ups: link once, choose apps (or all), and Android's own pop-up turns off for them; only the island shows them. Reset brings everything back.
- The link also lets the OTP island read codes on Android 15 and newer.
- Search box in every app list.

## 1.2.1: Bug fixes and smoother island
- Swiping sideways now goes through every item on the island (before, it only switched between the first two).
- A second OTP (after "Resend code") now replaces the old code on the island (it kept showing the first one).
- An open notification no longer closes by itself while you read or reply when the app updates it.
- Notifications no longer get stuck on the island when it hides while open (screen off, full-screen apps).
- No more vibration every second while the internet-speed island shows.
- Tapping the small second island brings exactly that item to the big island.
- Taps answer instantly when double tap is off (no ~300 ms wait).
- Missed / ended call shows the right caller (it could show the previous one).
- Download complete also for downloads with quiet notifications; no progress ring stuck at 99%.
- Calendar shows "Now" for the first 10 minutes only, not the whole meeting.
- Edge lighting: one glow for a burst of notifications instead of stacked full-screen windows.
- Night-time app updates: one "5 apps updated" instead of one pop-up per app.
- Settings work at once: step goal, steps in the idle island, calendar, water reminder, screenshot preview.
- Smoother and lighter: slider changes redraw once, the island no longer creates new graphics every frame, small animations run at 30 fps.
- Restoring a settings backup can no longer crash the app; backups hold your settings only.
- Your call block list works even with the call island turned off.
- Downloads close their files when the connection breaks.

## 1.2.0: Codes you can copy
- OTP codes get their own island: the code big, with **Copy** and **Open**. Tap the small island to copy, long press to open the message. Optional: copy every new code automatically.
- Works on Android 15 and newer too: Android hides codes from apps that read notifications, so Liquid Notch reads the code from the notification popup instead (only for codes; nothing is saved or sent).
- Much better code finding: Google "G-123456", "123-456", "123 456", letter codes like A7K9P2, Hindi / Spanish and more; ignores amounts, card and account numbers, order numbers, PIN codes of addresses, phone numbers, years and promo codes.
- Copied codes are marked private, so Android's clipboard preview does not show them.
- On the lock screen a code shows as "Code received · unlock to see", and the real code comes back as soon as you unlock (before, private notifications stayed hidden after unlocking).
- Smart buttons in the big notification view: **Call** for phone numbers, **Open link** for links, **Copy text**.
- Downloads and uploads end with "Download complete ✓" / "Upload complete ✓" instead of a progress ring stuck at 99%.
- Chat apps that refresh their notification ("3 new messages") no longer pop the island up again for the same notification.

## 1.1.0: Smart Island
- Music: tap the island for the big player: large album cover, song name in bigger text, artist and album.
- Long press opens the app behind the island for everything: the music app, the chat, the caller, the app that is downloading. With nothing showing it opens Quick Controls.
- 28 new island features (Features › Smart Island), each with its own switch:
  1. Download animation (bobbing arrow, %, ring, time left) for Chrome, Play Store, Drive, WhatsApp…
  2. Upload animation (Drive, Photos backup, WhatsApp backup, sending files)
  3. Live internet speed (↓ / ↑) while something is busy
  4. Net speed in the idle island
  5. Wi-Fi ↔ mobile data switch, with the Wi-Fi name
  6. VPN connected / disconnected
  7. Hotspot on / off
  8. Bluetooth on / off
  9. Location on / off
  10. Battery saver on / off
  11. Dark / light mode switched
  12. USB connected / removed
  13. Storage almost full
  14. Phone is hot (temperature you choose)
  15. Charging speed (Fast charging, mA)
  16. Unplug summary (+23% in 40 min)
  17. OTP code catcher with a Copy button
  18. Payments: +₹500 received in green, −₹250 paid in red
  19. Screenshot preview, tap to open
  20. Apps installed / updated / removed, with the icon
  21. Next calendar event countdown
  22. Tomorrow's alarm when you unlock in the evening
  23. Next alarm in the idle island
  24. Unread count in the idle island
  25. Timer in Quick Controls (+1 min, Stop)
  26. Focus timer with an automatic break
  27. Goal and wicket alerts from the scores you follow
  28. Daily step goal reached
  29. Water reminder
- Signs with the same key as Liquid Dark (KEYSTORE_BASE64 / KEYSTORE_PASSWORD); the workflow reads the key name from the keystore.

## 1.0.0
- First release of Liquid Notch: a free, open source island for Android with every feature unlocked.
- Notifications with reply and buttons, music player with blurred album art and wave, calls (answer, decline, speaker, mute, after-call messages, reminders, blocking), charging animations, Bluetooth battery, weather, live football / cricket / basketball / baseball / hockey scores, delivery and ride tracking, navigation, timers and alarms, recording indicator, live alerts, unlock animation, flashy border, Quick Controls and notch volume.
- Clear island: a fully transparent notch (only the content and an optional glass rim), plus an Opacity slider for every background.
- Dual notch with fluid bounce, auto hide with mini notch, colour per app, Material You accent.
- Camera ring: battery ring and notification light around the camera while the island is hidden.
- Double tap gesture, rain alerts, internet lost / back alerts, Search in Quick Controls.
- Settings app in Liquid Dark's liquid glass: glass cards, liquid toggles, glass tab bar with the magnifying lens, a live island preview.
