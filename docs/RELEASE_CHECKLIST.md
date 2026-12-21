# Release checklist

## 1.0.0

- [x] All seven test suites pass (`./tests/run-tests.sh`).
- [x] SDK 35 build, version code 13, API 26 minimum, alignment and v2/v3 signature checks.
- [x] Signed with the same certificate as 0.9.0, so it updates in place.
- [x] App name, About screen and feedback email no longer say Preview.
- [x] README, changelog, installation, testing and audio-engine docs describe 1.0.0.
- [x] Screens re-rendered from the current code.
- [ ] Install on a physical phone: permissions, device lists, start, unmute, lock screen, notification Mute and Stop.
- [ ] Hum filter and Feedback guard checked in a real room with a Bluetooth and a wired speaker.
- [ ] Acoustic latency measured for at least one Bluetooth and one wired route.

## Before a store release

- [ ] Set up an owner-controlled production signing key with a secure backup. The current key is a test certificate. Never commit signing keys.
- [ ] Decide the production package name. The current one, `com.jerry.micbridge.preview`, was kept so existing installs update in place.
- [ ] Privacy policy and store listing reviewed against the shipped permissions.
