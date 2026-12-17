<p align="center">
  <img src="docs/assets/github/hero.png" alt="MicBridge — Your voice, amplified. Live voice on your Android phone." width="100%" />
</p>

<p align="center">
  <a href="https://github.com/jerrychiengct/micbridge-android/releases/latest"><img alt="Latest preview" src="https://img.shields.io/github/v/release/jerrychiengct/micbridge-android?include_prereleases&label=preview&color=0b0b0c&style=flat-square"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-0b0b0c?style=flat-square">
  <img alt="Processed on device" src="https://img.shields.io/badge/audio-processed%20on%20device-0b0b0c?style=flat-square">
  <img alt="No account" src="https://img.shields.io/badge/account-not%20required-0b0b0c?style=flat-square">
</p>

<p align="center">
  <a href="https://github.com/jerrychiengct/micbridge-android/releases/latest"><strong>Download</strong></a> ·
  <a href="docs/INSTALLATION.md">Get started</a> ·
  <a href="VOICE_PRESETS.md">Voice presets</a> ·
  <a href="SPEAKER_GUIDE.md">Speakers</a> ·
  <a href="CHANGELOG.md">Changelog</a> ·
  <a href="https://ko-fi.com/jerrychiengct">Support on Ko-fi</a>
</p>

# MicBridge

**Your voice, amplified. Use the phone and speaker you already own.**

MicBridge turns an Android phone and a compatible speaker into a live speech setup for lessons, workshops and small talks. Speak into the phone's microphone or a compatible external mic, and MicBridge sends your voice to the speaker you choose. Start with the **Lecture** preset for clear speech, or explore 17 original voices.

**[Download MicBridge 0.9.0 Preview](dist/MicBridge-0.9.0-preview.apk)** · Android 8.0+ · free · no account · SHA-256 `ce21bff84f8f788fd4aa2478e511ba989c0bf420e7291a62170e35a3aa0194a4`

> **Upgrading from 0.8.0?** 0.9.0 is signed with a new preview key. Uninstall 0.8.0 Preview first; its saved settings reset. [Why →](docs/BUILDING.md#preview-signing-and-identity)

## See it

<p align="center">
  <img src="docs/assets/github/screens.png" alt="MicBridge 0.9.0: Live, Muted, Effects and the Light glass theme" width="100%" />
</p>

<sub>Rendered from the app's real code with Robolectric (Android 14 framework on a computer), not captured on a phone. Device lists are empty and levels were filled in for the render.</sub>

## Why MicBridge

- **Use what you own.** Phone mic and a Bluetooth speaker are enough. Add a wired or USB mic, including wireless kits with a USB receiver, when you need one.
- **Speech comes first.** Lecture and Studio Speech presets, background-noise calibration, gentle level assist and de-essing.
- **Always in control.** Sessions start muted. Android checks the route before you can unmute. Mute and Stop stay on screen and in the notification, even with the screen locked.
- **Shape your sound.** Bass, mid, treble and tone, plus pitch, grit, robot, metallic and echo effects for creative voices.
- **Private by design.** Audio is processed on the phone. No recordings, cloud upload, advertising or analytics.
- **Any brand.** No speaker or microphone whitelist. If Android exposes it as a media route, you can try it.

## How it works

<picture>
  <source media="(prefers-color-scheme: light)" srcset="docs/assets/diagram/how-it-works.light@2x.png">
  <img src="docs/assets/diagram/how-it-works@2x.png" alt="Microphone into capture, voice care, your sound, limiter and output on the phone, then out to a Bluetooth, wired or USB, or phone speaker. Session control starts muted and offers Mute and Stop.">
</picture>

## Get started

1. [Download the APK](dist/MicBridge-0.9.0-preview.apk), choose **Download raw file**, and install it. Allow **Microphone** and **Nearby devices**.
2. Pair your speaker in Android settings and turn on **Media audio**.
3. On **Live**, choose your microphone and speaker. Begin with low speaker volume and gain near **1.0×**.
4. Tap **Start session**. It starts muted while Android checks the route.
5. In the **Session** pane, tap **Calibrate background noise** and stay quiet for 1.5 seconds. Then tap **Unmute**.

Keep the speaker away from the microphone to avoid feedback. [Full guide and troubleshooting →](docs/INSTALLATION.md)

## Who it's for

| You are… | Try |
| --- | --- |
| Teaching a lesson or a small group | Phone or external mic, **Lecture**, an external speaker |
| Running a workshop or presentation | **Studio Speech**, light EQ, watch the level ring |
| Practising delivery | **Natural**, **Broadcast** or **Warm Narrator** |
| Making a voice-effects demo | **Vigilante**, **Cyber Pilot**, **Synthetic Overlord** |

All presets are original MicBridge tunings. [Full preset list →](VOICE_PRESETS.md)

## Compatibility and latency

- **Microphones:** built-in, wired and USB inputs that Android recognises. Hands-free Bluetooth microphones are not supported.
- **Speakers:** Bluetooth media, LE Audio, wired, USB and the phone speaker. [Speaker guide →](SPEAKER_GUIDE.md)
- **Delay:** Low latency mode uses native bursts or about 5 ms blocks. That is processing size, not measured mic-to-speaker delay. Bluetooth adds its own buffering; wired or USB output is usually faster. Pitch effects add a little delay.

## Status

| Check | Status |
| --- | --- |
| SDK 35 build and APK signature | Verified for 0.9.0 Preview |
| Digital audio, routing and theme-contrast tests | 6 suites pass ([Testing](docs/TESTING.md)) |
| Interface on a physical phone | Not yet checked for 0.9.0 |
| Physical mic and speaker combinations | Awaiting tester reports |
| End-to-end acoustic latency | Not yet measured |
| Screen-lock operation | Implemented as a foreground service; needs real-device checks |

This is a testing preview, not a production release.

## Help shape MicBridge

**Try it with your own hardware and tell me what happens.** Budget, generic and premium gear are all welcome, and working setups are as useful as bug reports.

- **Feedback and requests:** email [jerrychiengchintung@gmail.com](mailto:jerrychiengchintung@gmail.com?subject=MicBridge%20beta%20feedback%20and%20requests), or use **About → Email feedback or a request** in the app. Include your phone, Android version, mic, speaker and settings. [Testing guide →](docs/TESTING.md)
- **Report a problem:** [issue forms](https://github.com/jerrychiengct/micbridge-android/issues/new/choose) for bugs and hardware tests.
- **Collaborate:** developers, audio engineers, designers and testers are welcome. Read [Contributing](CONTRIBUTING.md).
- **Reviewers and creators:** [media brief, demo outline and logo files](docs/MEDIA_KIT.md).
- **Support:** [Ko-fi](https://ko-fi.com/jerrychiengct) (voluntary; MicBridge collects no payments). [Support details](SUPPORT.md)

Created by **[Jerry Chieng Chin Tung](https://github.com/jerrychiengct)**.

## Release history

| Version | Highlights | Download |
| --- | --- | --- |
| **0.9.0 Preview** | Black glass icon and interface, calmer Live screen | [APK](dist/MicBridge-0.9.0-preview.apk) |
| 0.8.0 Preview | Hand-drawn IO icon, route view | [APK](dist/MicBridge-0.8.0-preview.apk) |
| 0.7.0 Preview | Effects library, themes, screen-lock sessions | [APK](dist/MicBridge-0.7.0-preview.apk) |
| 0.6.0 Preview | Synthetic Overlord voice | [APK](dist/MicBridge-0.6.0-preview.apk) |
| 0.5.1 beta | Original beta package (installs alongside the previews) | [APK](dist/MicBridge-0.5.1-beta.apk) |

Full notes in the [Changelog](CHANGELOG.md).

---

[Installation](docs/INSTALLATION.md) · [Design](docs/DESIGN.md) · [Audio engine](docs/AUDIO_ENGINE.md) · [Background audio](docs/BACKGROUND_AUDIO.md) · [Building](docs/BUILDING.md) · [Release checklist](docs/RELEASE_CHECKLIST.md) · [Privacy](PRIVACY.md)
