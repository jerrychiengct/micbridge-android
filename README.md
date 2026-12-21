<p align="center">
  <img src="docs/assets/github/hero.png" alt="MicBridge — Your voice, amplified. Live voice on your Android phone." width="100%" />
</p>

<p align="center">
  <a href="https://github.com/jerrychiengct/micbridge-android/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/jerrychiengct/micbridge-android?label=release&color=0b0b0c&style=flat-square"></a>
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

MicBridge turns an Android phone and a compatible speaker into a live speech setup for lessons, workshops and small talks. Speak into the phone's microphone or a compatible external mic, and MicBridge sends your voice to the speaker you choose. Start with the **Lecture** preset for clear speech, or explore 17 original voices. Version 1.0 adds a hum filter and a feedback guard, both on from the start.

**[Download MicBridge 1.0.0](dist/MicBridge-1.0.0.apk)** · Android 8.0+ · free · no account · SHA-256 `5e7ef54685e2827379c726c44885f3fc293ab60957b49046bfb6d10e21ac833a`

> **Upgrading?** 1.0.0 installs over 0.9.0 Preview and keeps your settings. From 0.8.0 or earlier, uninstall the old app first. [Why →](docs/BUILDING.md#signing-and-identity)

## See it

<p align="center">
  <img src="docs/assets/github/screens.png" alt="MicBridge 1.0: Live, the Session pane with Hum filter and Feedback guard, Effects and the Light glass theme" width="100%" />
</p>

<sub>Rendered from the app's real code with Robolectric (Android 14 framework on a computer), not captured on a phone. Device lists are empty and levels were filled in for the render.</sub>

## Why MicBridge

- **Use what you own.** Phone mic and a Bluetooth speaker are enough. Add a wired or USB mic, including wireless kits with a USB receiver, when you need one.
- **Clean sound.** A hum filter removes mains hum, rumble and adapter offset. A feedback guard finds the tone a speaker makes when it starts to squeal and filters out just that tone. Mute and unmute fade over 8 ms, so the speaker never pops.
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

1. [Download the APK](dist/MicBridge-1.0.0.apk), choose **Download raw file**, and install it. Allow **Microphone** and **Nearby devices**.
2. Pair your speaker in Android settings and turn on **Media audio**.
3. On **Live**, choose your microphone and speaker. Begin with low speaker volume and gain near **1.0×**.
4. Tap **Start session**. It starts muted while Android checks the route.
5. In the **Session** pane, tap **Calibrate background noise** and stay quiet for 1.5 seconds. Then tap **Unmute**.

Keep the speaker in front of you and pointed away from the microphone. Feedback guard gives you more volume before squealing, not unlimited volume. [Full guide and troubleshooting →](docs/INSTALLATION.md)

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
| SDK 35 build and APK signature | Verified for 1.0.0 |
| Digital audio, routing and theme-contrast tests | 7 suites pass ([Testing](docs/TESTING.md)) |
| Hum filter and feedback guard | Verified in simulation, including speaker-to-microphone loops at wired and Bluetooth delays; not yet measured in a room |
| Interface on a physical phone | Not yet checked for 1.0.0 |
| Physical mic and speaker combinations | Awaiting tester reports |
| End-to-end acoustic latency | Not yet measured |
| Screen-lock operation | Implemented as a foreground service; needs real-device checks |

Version 1.0 is feature-complete and tested digitally. It has not yet been validated across physical phones, microphones and speakers, so your reports still matter.

## Help shape MicBridge

**Try it with your own hardware and tell me what happens.** Budget, generic and premium gear are all welcome, and working setups are as useful as bug reports.

- **Feedback and requests:** email [jerrychiengchintung@gmail.com](mailto:jerrychiengchintung@gmail.com?subject=MicBridge%20feedback%20and%20requests), or use **About → Email feedback or a request** in the app. Include your phone, Android version, mic, speaker and settings. [Testing guide →](docs/TESTING.md)
- **Report a problem:** [issue forms](https://github.com/jerrychiengct/micbridge-android/issues/new/choose) for bugs and hardware tests.
- **Collaborate:** developers, audio engineers, designers and testers are welcome. Read [Contributing](CONTRIBUTING.md).
- **Reviewers and creators:** [media brief, demo outline and logo files](docs/MEDIA_KIT.md).
- **Support:** [Ko-fi](https://ko-fi.com/jerrychiengct) (voluntary; MicBridge collects no payments). [Support details](SUPPORT.md)

Created by **[Jerry Chieng Chin Tung](https://github.com/jerrychiengct)**.

## Release history

| Version | Highlights | Download |
| --- | --- | --- |
| **1.0.0** | Hum filter, feedback guard, click-free mute, code and docs audit | [APK](dist/MicBridge-1.0.0.apk) |
| 0.9.0 Preview | Black glass icon and interface, calmer Live screen | [APK](dist/MicBridge-0.9.0-preview.apk) |
| 0.8.0 Preview | Hand-drawn IO icon, route view | [APK](dist/MicBridge-0.8.0-preview.apk) |
| 0.7.0 Preview | Effects library, themes, screen-lock sessions | [APK](dist/MicBridge-0.7.0-preview.apk) |
| 0.6.0 Preview | Synthetic Overlord voice | [APK](dist/MicBridge-0.6.0-preview.apk) |
| 0.5.1 beta | Original beta package (installs alongside later versions) | [APK](dist/MicBridge-0.5.1-beta.apk) |

Full notes in the [Changelog](CHANGELOG.md).

---

[Installation](docs/INSTALLATION.md) · [Design](docs/DESIGN.md) · [Audio engine](docs/AUDIO_ENGINE.md) · [Background audio](docs/BACKGROUND_AUDIO.md) · [Building](docs/BUILDING.md) · [Release checklist](docs/RELEASE_CHECKLIST.md) · [Privacy](PRIVACY.md)
