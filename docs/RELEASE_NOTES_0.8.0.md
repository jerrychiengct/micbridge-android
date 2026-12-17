## New: the IO interface

MicBridge has a new hand-drawn launcher icon: **I** is a clip-on wireless mic, **O** is a portable speaker. The Live screen is now that same mark, drawn as your audio route.

- A large word tells you where you stand: Ready, Checking, Muted, Live.
- The mic's mesh fills with your measured input level. Ink rings print beside the speaker only while your voice is live. While muted, a brush stroke crosses the route out.
- The microphone picker sits under a big I and the speaker picker under a big O.
- Black and white like the mark. Red appears only for the Live state and input clipping.
- Themes: Follow system, Ink on paper, Graphite, Stage black.

Audio processing, presets and screen-lock sessions are unchanged from 0.7.0.

### Before you install: uninstall 0.7.0 Preview
This APK is signed with a new preview key, because the 0.7.0 key was not available for this build. Android will not install it over 0.7.0 Preview. Uninstall 0.7.0 Preview first; its saved settings will reset. It still installs alongside the older 0.5.x beta.

### Try it
1. Download **MicBridge-0.8.0-preview.apk** from Assets below. Android 8.0+ is required.
2. Open **MicBridge Preview**, choose your microphone (I) and speaker (O), and start muted at low speaker volume.
3. Speak and watch the mic fill; unmute and the speaker starts printing rings.

### Validation
All six digital regression suites passed, including new contrast checks for the live state. SDK 35 compilation and v2/v3 signatures were verified. On an Android 11 emulator: install, launch, device selection, session start, muted and live states, and theme switching worked. The emulator microphone was silent, so level-driven ink with a real voice, phone screen sizes, large fonts and TalkBack still need checking on hardware. This is a prerelease, not a production certification.

**APK SHA-256**
```text
9f04b0e0737f5774361ec974277307285047583c908720ad60bc3bd992cf516f
```

Share your experience, bugs and requests: **jerrychiengchintung@gmail.com**.

[Design notes](https://github.com/jerrychiengct/micbridge-android/blob/main/docs/DESIGN.md) · [Changelog](https://github.com/jerrychiengct/micbridge-android/blob/main/CHANGELOG.md) · [Support on Ko-fi](https://ko-fi.com/jerrychiengct)
