![MicBridge 0.9.0 black glass](https://raw.githubusercontent.com/jerrychiengct/micbridge-android/main/docs/assets/github/screens.png)

**Black glass.** A new icon and a calmer interface. Audio processing is unchanged from 0.8.0.

- **New icon and logo:** the IO mark rebuilt as clean geometry. I is a mic capsule with a red on-air light, O is a speaker ring, in silver on a black glass tile. It includes a themed-icon layer for Android 13+.
- **Glass interface:** dark panels, pill buttons and a floating tab bar. Black glass is the default theme; Light glass, Graphite glass and Follow system are in the theme menu.
- **Calmer Live screen:** two panels instead of five. The Session panel holds Simple/Studio, low latency, gain and noise calibration. Speaking tips moved to About.
- **Live route:** the mic fills with your input level. The speaker lights only while you're live, and a ring traces your level, turning red on clipping.

**Install:** download `MicBridge-0.9.0-preview.apk` below, Android 8.0+.
**Upgrading from 0.8.0:** uninstall 0.8.0 Preview first. 0.9.0 is signed with a new preview key, so Android won't install it over 0.8.0, and saved settings reset.

SHA-256 `6b461269a4e35c7371e162131639dbf1288fd78cc020f7e6dd15325664a2a812`

**Tested:** SDK 35 build, APK signature, and six digital test suites (audio, routing, session state, theme contrast). The interface was checked in Robolectric renders, **not yet on a phone**. Please report how it looks and sounds on your device.
