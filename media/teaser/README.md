# MicBridge 1.0 teasers

Two motion-graphic cuts in the black glass style of the app and GitHub page. The app-user cut has an AI voiceover (see below); the story cut is silent.

| Cut | Viewer | Length | Files |
| --- | --- | --- | --- |
| App users | People who might try the app | 30 s, voiceover | [9:16 for Reels/TikTok/Shorts](micbridge-teaser-users-9x16.mp4) (1080×1920) · [16:9](micbridge-teaser-users-16x9.mp4) (1920×1080) · source [teaser-users.html](teaser-users.html) |
| App users, Bahasa Malaysia (sempoi) | Malaysian users | 30 s, BM voiceover | [9:16](micbridge-teaser-users-ms-9x16.mp4) (1080×1920) · [16:9](micbridge-teaser-users-ms-16x9.mp4) (1920×1080) · same source with `?lang=ms` · audio [voiceover-users-ms.m4a](voiceover-users-ms.m4a) |
| Story | Investors and partners | 42 s | [16:9](micbridge-teaser-v1.mp4) (1920×1080) · source [teaser.html](teaser.html) |

- **Preview and edit:** open the HTML file in a browser. Space pauses, arrow keys scrub. Add `?r=916` to `teaser-users.html` for the vertical layout and `?lang=ms` for the Bahasa Malaysia text (combine as `?r=916&lang=ms`).
- **Render:** `node render.js sheet|video [page] [query] [fps] [music]`. Examples:
  - `node render.js video teaser-users.html r=916` → `out/teaser-users-r916.mp4`
  - `node render.js video teaser-users.html` → `out/teaser-users.mp4`
  - `node render.js sheet teaser-users.html r=916` → `out/sheet.png` (12 frames)
  - `node render.js video teaser-users.html r=916 30 music.m4a` adds a licensed music bed, trimmed with fades.
  - The voiceover must not get those music fades (they would swallow the first and last lines), so after rendering put it on unchanged: `ffmpeg -i out/teaser-users-r916.mp4 -i voiceover-users.m4a -map 0:v -map 1:a -c copy -t 30 -movflags +faststart micbridge-teaser-users-9x16.mp4` (same for `out/teaser-users.mp4` → `micbridge-teaser-users-16x9.mp4`).
  
  Needs Playwright with Chromium and ffmpeg.

Phone screens are the app's real code rendered with Robolectric (`docs/assets/github/renders/`), not captured on a phone.

## App-user cut (30 s)

| # | Time | On screen | Motion |
| --- | --- | --- | --- |
| 1 | 0–4 s | "Speaking to a room? Don't **strain** your voice." | A strained red voice line relaxes |
| 2 | 4–9 s | "Use the phone and speaker you already have." → IO mark → MicBridge | Mark assembles, LED lights |
| 3 | 9–17 s | Live in three steps: choose mic and speaker · Start, it begins muted · Unmute and speak | Phone screen moves Ready → Muted → Live as each step lights; Bluetooth · wired · USB · phone speaker |
| 4 | 17–22 s | New in 1.0: "No hum. Less squeal." Hum filter and Feedback guard, on from the start | Scan line cleans a noisy waveform |
| 5 | 22–26 s | "17 voices." Lecture for class. Characters for fun. | Preset cards scroll; the centre card lights up |
| 6 | 26–30 s | "Your voice, amplified." · Download free · Android 8+ · No account · No ads · GitHub link | Phone rises, fade to black |

In the 9:16 cut the button and link sit above the bottom caption zone of Reels and TikTok.

### Voiceover script (generated with ElevenLabs: voice "Andrew – Calm, Warm & Authoritative", model Flash v2.5)

About 55 words, calm and warm, like telling a colleague about a handy tool. Each line starts at the time shown and must end before the next one.

The voiceover in both MP4s and in `voiceover-users.m4a` is AI text-to-speech from ElevenLabs, voice **Andrew – Calm, Warm & Authoritative**, model **`eleven_flash_v2_5`** (Flash v2.5, the cheapest model). Each line, and each of the three steps in line 3, was generated as its own clip, placed at its start time on a 30 s track with ffmpeg (`adelay` + `amix`, `normalize=0`) and loudness-normalized to −16 LUFS. Timing changes from the table: "Press Start. It begins muted." is sped up 1.05× to end before 14.5 s; the last line has the pause after "MicBridge." shortened, is sped up 1.1×, and starts at 26.0 s instead of 26.5 s so it ends at 29.4 s, before the fade to black.

> **Licence:** ElevenLabs free-plan audio must be credited to ElevenLabs (for example "Voice: ElevenLabs") and is not licensed for commercial use. Before using this voiceover in ads or other commercial promotion, regenerate or license it on a paid ElevenLabs plan (or replace it with your own recording).

| Start | Line | Delivery |
| --- | --- | --- |
| 0.3 s | Speaking to a room? Don't strain your voice. | Easy, a little knowing. Light stress on "strain". |
| 4.5 s | MicBridge turns the phone and speaker you already have into a live mic. | Friendly, matter of fact. |
| 9.5 s | Pick your mic and speaker. … Press Start. It begins muted. … Unmute, and speak. | Slow, a beat between each step, timed to the numbers lighting up (9.5 s, 12 s, 14.5 s). |
| 17.5 s | Version one point oh filters out hum, and guards against feedback. | Confident. |
| 22.5 s | Seventeen voices, from lecture to fun characters. | A small smile on "fun characters". |
| 26.5 s | MicBridge. … Your voice, amplified. Free on Android. | Slow and settled. End by 29.5 s. |

Every line matches the shipped app.

**Recording your own voice instead:** a quiet, soft-furnished room; phone or mic about a hand's width from the mouth, slightly to the side; record the whole script three times in one WAV or M4A file; leave 2 s of silence at the start. Send the file and I will cut each line to its time, place it over a ducked music bed, and render both formats.

### Bahasa Malaysia cut (sempoi, generated with ElevenLabs: voice "Adli Halim – Natural Calm Malay Narrator", model Flash v2.5)

Casual, everyday Malaysian Malay with the English words people actually say (phone, speaker, mute, feedback). App labels stay as they appear in the app (Start, Unmute, Hum filter, Feedback guard, preset names), because the app itself is in English. Render with `lang=ms` (`node render.js video teaser-users.html "r=916&lang=ms"` → `out/teaser-users-r916langms.mp4`, `lang=ms` → `out/teaser-users-langms.mp4`), then mux `voiceover-users-ms.m4a` on with the same `ffmpeg … -c copy` command as above.

On screen: "Kena cakap depan ramai? Tak payah jerit-jerit." · "Guna je phone dan speaker yang kau dah ada." · "Tiga langkah je": Pilih mic dan speaker / Tekan Start. Mula-mula mute. / Unmute, terus cakap · "Baru dalam 1.0: Takde dengung. Kurang berdesing." · "17 suara. Lecture untuk kelas. Watak untuk suka-suka." · "Suara kau, lagi padu." · Download percuma · Tak perlu akaun · Takde iklan.

| Start | Voiceover line |
| --- | --- |
| 0.3 s | Kena cakap depan ramai? Tak payah jerit-jerit. |
| 4.5 s | MicBridge jadikan phone dengan speaker yang kau dah ada, terus jadi mic live. |
| 9.5 / 12 / 14.5 s | Pilih mic dengan speaker. · Tekan Start. Mula-mula dia mute. · Unmute, terus cakap. |
| 17.5 s | Versi satu poin kosong boleh tapis bunyi hum, dan elak feedback. |
| 22.5 s | Tujuh belas suara, dari lecture sampai watak kelakar. |
| 26.5 s | MicBridge. Suara kau, lagi padu. Percuma kat Android. |

All lines fit their slots at normal speed (last line ends at 29.4 s); loudness −16 LUFS. The same licence note as above applies: credit ElevenLabs, and use a paid plan before running it in ads.

## Story cut (42 s)

| # | Time | On screen | Motion |
| --- | --- | --- | --- |
| 1 | 0–5 s | "Every room has someone who needs to be **heard**." | A red voice line draws across the dark |
| 2 | 5–9 s | "Today's sound system: Rented. Carried. Set up. Every time." | Words land one by one, slow push-in |
| 3 | 9–15 s | "You already carry one." → IO mark → MicBridge | Capsule drops in, ring turns on, red LED lights, level halo draws |
| 4 | 15–21 s | "Phone mic in. Your speaker out." · Bluetooth · Wired · USB | Live screen glides in, route flows to a breathing speaker |
| 5 | 21–28 s | "Hum filter. Feedback guard. On from the start." | A scan line sweeps a noisy waveform; hum and a squeal disappear behind it |
| 6 | 28–34 s | "17 voices." | Glass preset cards scroll; the centre card lights up |
| 7 | 33–37 s | "Processed on your phone." · No account · No recordings · No ads · Free | Quiet hold |
| 8 | 37–42 s | Logo, "Your voice, amplified.", Version 1.0, links | Muted and Live phones rise in, fade to black |

Every claim on screen matches the shipped app. The teaser makes no traction, market or performance claims.

## Draft voiceover (not recorded)

About 75 words, fits 42 s at a calm pace. Approve or change it before recording.

> Every room has someone who needs to be heard.
> But sound systems get rented, carried and set up, every time.
> You already carry one.
> MicBridge turns your phone's microphone and the speaker you own into a live voice system.
> Version one point oh cleans the sound: a hum filter and a feedback guard, on from the start.
> Seventeen voices, from lecture to stage.
> All processed on your phone.
> MicBridge. Your voice, amplified.

## What to send to make it premium

1. **Who the main viewer is and the ask.** Investors, users, or two cuts. For investors: what you are asking for (funding amount, pilot partners, distribution). I will not invent this.
2. **Proof, with permission.** Real numbers such as testers, downloads or schools; one or two short quotes with name and role. These make the biggest difference for investors.
3. **Real footage or photos.** 3–6 clips of 3–5 s, landscape, 4K or 1080p: your hand on the phone, the speaker in a classroom or hall, someone speaking, the app on screen. Good light, no faces without consent.
4. **Narration.** Your own recording of the script above as WAV or M4A (quiet room, phone close to mouth), or permission to use a text-to-speech service and which voice. English, Bahasa Malaysia or both.
5. **Music.** A licensed track file (cinematic, minimal, around 100 BPM) and its licence. I will cut, fade and mix it.
6. **Formats.** 16:9 for decks and YouTube; 9:16 for Reels and TikTok; 1:1 for feeds; 15 s and 30 s cut-downs.
7. **Call to action.** A landing page or form if you have one, and confirm the public email shown on the end card.
8. **Partner logos** only with written permission.

## How it works (14 s, silent)

A stickman says "Good morning, everyone!"; red pulses carry his voice along the path and the speaker plays it loud. Source [how-it-works.html](how-it-works.html).

- [With a wireless mic](micbridge-how-it-works-mic.mp4): small clip-on mic → phone running MicBridge → Bluetooth speaker (`node render.js video how-it-works.html v=mic`).
- [Phone as the mic](micbridge-how-it-works-phone.mp4): phone with MicBridge → Bluetooth speaker (`v=phone`).
- Bahasa Malaysia (sempoi), add `lang=ms`: [dengan mic wireless](micbridge-how-it-works-ms-mic.mp4) · [phone jadi mic](micbridge-how-it-works-ms-phone.mp4). He says "Hai semua, selamat pagi!"; steps read "Pair mic dan speaker, tekan Start / Cakap je kat mic kecik tu / MicBridge hantar suara ke speaker" (phone version: "Buka MicBridge, tekan Start / Cakap terus kat phone / Suara keluar kat speaker. Padu!").

The stickman is a jointed rig (bending knees and elbows) animated with the classic principles: he walks in with a bouncing stride and swinging arms, settles with a small squash, looks down to press Start, crouches before raising the mic (anticipation), lifts it on an arc that slightly overshoots, nods and gestures with an open palm while talking, blinks, does a wide-eyed double take and a squash-and-stretch hop when his voice comes out of the speaker, then lowers the mic and gives a thumbs-up with follow-through. The speaker squashes slightly on each beat.

## Short story (22 s, silent)

Source [story-short.html](story-short.html) (`?lang=ms` for Bahasa Malaysia). [Bahasa Malaysia](micbridge-story-short-ms.mp4) · [English](micbridge-story-short.mp4).

1. **0–6 s, product intros:** a tiny wireless mic, then a portable speaker, each with a slow push-in, a light sweep, a floor reflection and a title ("Mic wireless kecik", "Speaker mudah alih"). Both are generic, unbranded designs.
2. **6–10 s:** the stickman walks to a side table, notices the mic, bends and picks it up, then lifts it to his mouth.
3. **10–19 s:** the phone running MicBridge goes Live, and his voice travels mic → phone → speaker ("MicBridge kat phone sambungkan mic ke speaker"). He does a double take and a little hop when the speaker plays his voice, then gives a thumbs-up.
4. **19–22 s:** end card.
