# Latest preview: 0.7.0 Studio upgrade

[Download 0.7.0 Preview](../dist/MicBridge-0.7.0-preview.apk) · [Background session guide](BACKGROUND_AUDIO.md)

The new interface puts all 17 presets under Effects, adds system/light/dark/OLED themes and a Simple/Studio workspace switch. Screen-lock support is implemented through a foreground audio service and notification controls, but has not been physically tested here. Capture real phone footage and test locked playback before demonstrating it. The 0.7.0 APK updates 0.6.0 Preview using the same signing certificate; both remain separate from the older 0.5.x app. Earlier descriptions below refer to their stated versions.

# MicBridge — media and creator brief

[Project overview](../README.md) · [Download 0.5.1 beta](../dist/MicBridge-0.5.1-beta.apk) · [Setup guide](INSTALLATION.md)

## The story

**Your voice, amplified. Make more of the audio equipment you already have.**

MicBridge is an independent Android project by Jerry Chieng Chin Tung. It turns an Android phone and compatible speaker into a live speech and voice-effects setup. The public beta invites people to test their own equipment and help improve the app through practical feedback.

The strongest demonstration is an everyday problem: someone needs to speak to a small group and already has an Android phone and a speaker. Show how MicBridge can connect those tools, then let viewers hear the result.

## Short English description

MicBridge turns your Android phone into a live speech and voice-effects tool. Use the built-in microphone or a compatible wired, USB or wireless receiver microphone, then send your voice to a connected speaker. Speech presets, adjustable EQ, live monitoring and 17 original voice presets give you control over your sound. Download the free public beta, try your setup and help shape what comes next.

## Penerangan ringkas Bahasa Malaysia

Nak bercakap kepada kumpulan kecil menggunakan telefon dan speaker yang anda sudah ada? Cuba MicBridge. Aplikasi Android ini membolehkan anda menggunakan mikrofon telefon atau mikrofon luaran yang serasi untuk menghantar suara ke speaker yang disambungkan. Pilih preset untuk ucapan, laraskan bunyi atau cuba kesan suara kreatif. Muat turun beta percuma, uji peralatan anda dan kongsikan pengalaman serta cadangan dengan pembangun.

## Five reasons to feature it

1. **A practical use for existing equipment:** phone microphone plus a compatible speaker, with optional external microphone inputs.
2. **Speech first:** Lecture and Studio Speech presets, voice care and adjustable bass/mid/treble.
3. **An engaging visual demo:** live level meter, selectable audio routes and immediate control over sound.
4. **Creative variety:** 17 original presets plus pitch, grit, robot and echo controls.
5. **Community participation:** a public beta with direct developer feedback, collaboration opportunities and no brand whitelist.

## Suggested 45–60 second demonstration

| Time | What to show | Suggested narration |
| --- | --- | --- |
| 0–8 s | Android phone and speaker in a small-room setup | “Can your phone and speaker help you give a short talk? This Android beta is designed to try exactly that.” |
| 8–20 s | Select mic/output, start muted, then unmute at low volume | “This is MicBridge. I’m using the phone microphone and this connected speaker.” |
| 20–35 s | Real speech with Lecture; show levels and a gentle EQ change | “There are speech presets, live monitoring and controls for gain, bass, mid and treble.” |
| 35–45 s | Switch to one creative preset, using the same spoken line | “You can also experiment with original voice effects.” |
| 45–60 s | Download page and feedback email | “It’s a free public beta. Try your equipment and tell the developer what works and what needs improving.” |

Keep the speaker away from the microphone. Start at low volume and muted. Capture the actual sound and label any separately recorded voice-over. State the phone/Android version, mic, output connection and preset used. If Bluetooth delay is noticeable, show it honestly; compare wired/USB output where available. Avoid relying on a live beta for an important event without testing your setup first.

## Accurate claims

- Current public beta: **0.5.1**, Android **8.0+**, distributed as an APK on GitHub.
- Built-in, Android-compatible wired/USB microphones and compatible wireless USB receivers; Bluetooth media, wired/USB and phone-speaker outputs.
- Audio processing stays on the phone. The app does not record microphone audio or use cloud audio processing, advertising or analytics.
- The app must stay visible during a session. It is a live audio tool, not a livestreaming, recording or background PA service.
- Compatibility and sound quality depend on the hardware and Android route. Hands-free Bluetooth mic input is excluded.
- Do not promise zero latency, universal device compatibility, AI voice restoration, an exact celebrity voice or replacement of a professional PA system.
- The repository is public. Publication of source does not itself grant an open-source licence; describe it as a public project.
- Any paid promotion or supplied benefits should be disclosed by the creator. Reviews and hardware results should reflect actual testing.

## Contact and links

**Creator:** Jerry Chieng Chin Tung  
**Media, feedback and collaboration:** [jerrychiengchintung@gmail.com](mailto:jerrychiengchintung@gmail.com?subject=MicBridge%20media%20and%20collaboration)  
**Project:** https://github.com/jerrychiengct/micbridge-android  
**Optional project support:** https://ko-fi.com/jerrychiengct

Logo assets (black glass): [app icon PNG](../branding/glass/micbridge-glass-icon.png) · [SVG](../branding/glass/micbridge-glass-icon.svg) · [dark lockup](../branding/glass/micbridge-lockup-dark.png) · [light lockup](../branding/glass/micbridge-lockup-light.png) · mark in [silver](../branding/glass/micbridge-glass-mark.svg), [black](../branding/glass/micbridge-mark-black.svg) and [white](../branding/glass/micbridge-mark-white.svg). Earlier hand-drawn and 3D IO marks remain in `branding/io-logo/` for reference. GitHub page graphics: [hero](assets/github/hero.png), [screens](assets/github/screens.png), [social preview 1280×640](assets/github/social-preview.png) and the [how-it-works diagram](assets/diagram/how-it-works@2x.png) ([light](assets/diagram/how-it-works.light@2x.png)). Regenerate with `node docs/assets/github/render.js`; the diagram follows the baoyu-diagram skill (`docs/assets/diagram/how_it_works.py`). Existing interface illustrations are labelled design references, not installed-app screenshots. Capture genuine app screenshots and real audio for reviews.

## New voice preview

[Synthetic Overlord in 0.6.0 Preview](SYNTHETIC_OVERLORD.md) adds a controllable mechanical character texture. This separate preview package installs alongside 0.5.1; the 0.5.1 download above still has 16 presets. Use the [preview APK](../dist/MicBridge-0.6.0-preview.apk) when demonstrating all 17.
