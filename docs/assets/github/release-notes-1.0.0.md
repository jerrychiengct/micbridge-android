![MicBridge 1.0](https://raw.githubusercontent.com/jerrychiengct/micbridge-android/main/docs/assets/github/hero.png)

**MicBridge 1.0.0** turns your Android phone and the speaker you own into a live speech setup. This release is about clean sound.

## New
- **Hum filter.** Removes mains hum (50/60 Hz and harmonics), rumble and adapter offset without changing how speech sounds.
- **Feedback guard.** Finds the tone a speaker makes when it starts to squeal and filters out just that tone. More volume before feedback.
- **No pops.** Mute and unmute fade over 8 ms.
- Both are on by default, under **Live → Session**.

## Changed
- "Preview" is gone from the app name. 1.0.0 installs over 0.9.0 Preview and keeps your settings. From 0.8.0 or earlier, uninstall first.
- Code audit: unused code removed, docs rewritten, 7 test suites pass.

## Install
Download `MicBridge-1.0.0.apk` below. Android 8.0+.
SHA-256: `5e7ef54685e2827379c726c44885f3fc293ab60957b49046bfb6d10e21ac833a`

## Good to know
The hum filter and feedback guard were verified in simulation, including speaker-to-microphone loops, not yet measured in a room. The guard cannot rescue a setup that is far too loud: keep the speaker in front of you, pointed away from the microphone. Tell me how it works with your gear.

![Screens](https://raw.githubusercontent.com/jerrychiengct/micbridge-android/main/docs/assets/github/screens.png)
