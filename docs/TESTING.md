# Testing

[← Project overview](../README.md)

## What was verified for 1.0.0

Run with JDK 17: `./tests/run-tests.sh`. All seven suites pass.

| Suite | Covers |
| --- | --- |
| `SignalProcessorTest` | Natural path, gain, mute, limiter ceiling, echo timing and decay, three-band EQ, speech levelling, grit, bypass, overload at 44.1/48 kHz |
| `VoiceCareTest` | Format negotiation, stereo downmix, noise expansion, calibrated floor, level assist, de-essing, all 17 presets at six sample rates |
| `LatencyQualityTest` | Native-rate and burst planning, bounded capture queue (20,000 random operations), buffer tuning, limiter block-invariance at 8–192 kHz |
| `MetallicVoiceTest` | Synthetic Overlord layers: sidebands, damping, block-invariance, mute clearing at 8–192 kHz |
| `CleanSignalTest` | Hum filter, 8 ms mute ramps and the feedback guard (below) |
| `DeviceChoicesTest` | Device rows: duplicates, same-name ports, stable order, disconnects |
| `SessionThemeTest` | Session lifecycle guards and text contrast for every theme |

The APK was compiled against Android SDK 35, aligned and signature-verified (v2/v3). Version code 13, package `com.jerry.micbridge.preview`, same signing certificate as 0.9.0. Screens were rendered from the real code with Robolectric and checked by eye.

### Hum filter and feedback guard

`CleanSignalTest` runs at 16, 44.1 and 48 kHz:

- 50, 60, 100, 120, 150 and 180 Hz are reduced by more than 30 dB; 300 Hz, 1 kHz and 3 kHz change by less than 0.3 dB; a 110 Hz voice fundamental loses under 2 dB.
- A constant DC offset is removed.
- Unmute and mute ramp over 8 ms with no step.
- **Simulated feedback loop.** The processor's output is fed back to its input through a delay and a model room with two resonances, at 1.5× the gain needed to squeal. Unguarded, the loop sits at the limiter. Guarded, it falls silent using at most five notches and no level reduction, at both a 20 ms (wired/USB-like) and a 250 ms (Bluetooth-like) delay, and also while a speech-like signal is playing.
- Running speech alone produces no notches. A perfectly steady ten-second note can be notched but stays audible and the level is not lowered.
- At 6× the squeal threshold the guard stays within eight notches and at most −12 dB.

## What was not verified

- No phone or emulator session was run. The interface, permissions flow and notification controls have not been checked on a physical device for 1.0.0.
- The hum filter and feedback guard have not been measured in a real room with a real speaker. The simulation uses a simplified room.
- End-to-end acoustic latency has not been measured.
- No physical microphone and speaker combinations were tested.

## Test it yourself

1. Follow [Installation](INSTALLATION.md).
2. Speak for at least a minute on **Lecture**. Note delay, clarity, hum and any squeal.
3. Raise the speaker volume until it starts to ring. Note whether Feedback guard catches it and how many tones the diagnostics report.
4. Lock the screen for a few minutes and check the notification controls.

Email **[jerrychiengchintung@gmail.com](mailto:jerrychiengchintung@gmail.com?subject=MicBridge%20feedback%20and%20requests)** with your phone and Android version, microphone, speaker and connection type, preset and gain, and what you heard. Or use the [hardware report form](https://github.com/jerrychiengct/micbridge-android/issues/new/choose). Working setups are as useful as bug reports.
