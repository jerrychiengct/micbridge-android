# Install and use MicBridge

[← Project overview](../README.md)

## Download

[MicBridge 1.0.0](../dist/MicBridge-1.0.0.apk) · Android 8.0+ · SHA-256 `5e7ef54685e2827379c726c44885f3fc293ab60957b49046bfb6d10e21ac833a`

On the GitHub file page choose **Download raw file**, then open the APK on your phone. If Android asks, allow installation from the app you used to open it. No GitHub account is needed.

**Upgrading.** 1.0.0 installs over 0.9.0 Preview and keeps your settings. From 0.8.0 or earlier, uninstall the old app first (those builds were signed with different keys). The original 0.5.x beta is a separate app and can stay installed. [Earlier versions](../README.md#release-history)

## First session

1. Grant **Microphone** and, on Android 12+, **Nearby devices**. On Android 13+, allow **Notifications** for lock-screen Mute and Stop.
2. Plug in an Android-compatible USB or wired microphone if you have one. Otherwise use **Phone microphone**. USB names can be generic.
3. Pair the Bluetooth speaker in Android settings and enable **Media audio**. Play some music through it to check, then stop the music. Wired and USB outputs also work.
4. Open **Live**, tap **Refresh**, then choose the microphone and speaker.
5. Start with low speaker volume and microphone gain near **1.0×**. Put the speaker in front of you, pointed away from the microphone.
6. Choose **Lecture** or **Studio Speech** in **Effects**. Tap **Start session**. MicBridge sends silence while Android confirms the route.
7. When **Muted** appears, tap **Calibrate background noise** in the Session pane and stay quiet for 1.5 seconds.
8. Tap **Unmute** and raise the speaker volume gradually. Recalibrate after changing microphone or room.
9. Tap **Mute now** or **Stop session** when finished.

You can lock the screen or switch apps during a session. Use the notification to mute or stop. [Screen-lock sessions →](BACKGROUND_AUDIO.md)

## Hum filter and Feedback guard

Both are in **Live → Session** and are on by default.

- **Hum filter** removes mains hum (50/60 Hz and harmonics), rumble and adapter offset. Leave it on unless you are testing.
- **Feedback guard** listens for the steady tone of a squeal and filters out just that tone. In Studio mode, diagnostics show how many tones it has removed. Stopping the session clears what it learned.

The guard raises the volume you can reach before squealing. It cannot fix a speaker that is pointed at the microphone or far too loud. For singing, switch it off: a long, perfectly steady note can look like feedback.

## Troubleshooting

| Symptom | First checks |
| --- | --- |
| Microphone absent | Reconnect it, check the adapter supports microphone input, grant permissions and refresh. Confirm Android recognises it in another audio app. |
| Speaker absent | Pair in Android settings, enable Media audio, stop other media and refresh. BLE control alone is not LE Audio playback. |
| Route unavailable | Recheck both selections. Use a built-in, USB or wired microphone; hands-free Bluetooth input is excluded. |
| Hum or buzz | Keep **Hum filter** on. If it remains, the hum is entering after the phone: try another cable, adapter or charger, or unplug the phone from power. |
| Squeal or feedback | Keep **Feedback guard** on. Lower the speaker volume, move the speaker forward and away from the microphone, and lower microphone gain. |
| Delay while speaking | Use Lecture or Studio Speech with pitch and echo off. Keep **Low latency mode** on. Compare with a wired or USB output; Bluetooth buffering cannot be removed. |
| Crackles or interruptions | Stop, turn **Low latency mode** off, restart. Check underruns and trimming in diagnostics. |
| Harsh or muffled speech | Reduce de-essing or noise reduction. Adjust mid and treble gently. |
| Input clipping | Reduce the transmitter or microphone level. Software cannot repair clipped input. |
| Calibration reports a loud background | Stay quiet and retry. Noise reduction does not remove other voices. |
| Screen-lock playback stopped | Check for a call, a route change or a battery restriction on the app. Sessions must be started while the app is visible. |

## Verify the APK

```bash
sha256sum MicBridge-1.0.0.apk
```

On Windows PowerShell:

```powershell
Get-FileHash .\MicBridge-1.0.0.apk -Algorithm SHA256
```

The result must equal `5e7ef54685e2827379c726c44885f3fc293ab60957b49046bfb6d10e21ac833a`.

## Tell me how it went

Everyone is welcome to test their own microphone and speaker, across brands and prices. Email **[jerrychiengchintung@gmail.com](mailto:jerrychiengchintung@gmail.com?subject=MicBridge%20feedback%20and%20requests)** or use **About → Email feedback or a request**. [Testing guide →](TESTING.md)
