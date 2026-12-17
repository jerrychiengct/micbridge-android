# Black glass interface (unreleased)

Brief: make the mark and the app feel premium and less crowded, with black glass as the reference.

- **Mark, simplified:** the IO idea stays (I = clip-on mic, O = speaker) but is reduced to geometry: a capsule with one port and the on-air light, a ring with one driver. No mesh dots, grille rings or hand wobble, so it holds up at 24 dp and on a launcher grid. Silver gradient on a black tile with a top sheen and a rim that catches light. Red is the only colour, as a 2.7-unit on-air dot.
- **One geometry, every size:** `branding/glass/glass_io.py` writes the launcher vectors and brand SVGs; `GlassMark.java` draws the same numbers in the header and on Live.
- **Glass, not cards:** panes are near-black with a fill that brightens toward the top and a 1 px rim that is brightest on the upper edge (`Glass.java`). The window has one faint light source at the top left. Primary actions are solid white pills; Mute now is a solid red pill; everything else is clear glass or a plain text link.
- **Less on screen:** Live dropped from five sections to two panes (Devices; Session). Workspace, latency, gain and noise calibration share the Session pane. The large I/O letters next to the pickers, the device-help button and the "Made for speaking" card are gone from Live; the guidance moved to About and a text link. Tabs sit in one floating glass bar, with the chosen tab in a glass pill.
- **Type:** a light display weight for the state word and page titles, medium for labels, small tracked capitals for section names. Level stays monospace.
- **The route still carries the data:** the capsule is a glass tube that fills with the measured input level. The speaker ring lights only while live, with a thin halo tracing the held level (red on clipping). Muted draws one fine diagonal through the speaker.
- **Themes:** Black glass (default for new installs), Graphite glass, Light glass and Follow system. Contrast checks in SessionThemeTest still pass for every theme.

![Black glass interface rendered with Robolectric: Live, Muted, Effects, Light glass](assets/ui-glass-preview.png)

Rendered with Robolectric native graphics (JVM, Android 14 framework), not on a phone. Device lists are empty and levels are injected for the render. Check phone sizes, large fonts, landscape and TalkBack on hardware.

# 0.8.0 IO interface

Designed with the antialgorithm method: name the default first, then build from facts of this app instead.

- **Default avoided:** dark rounded cards, one mint accent, an icon tab bar and a generic level waveform.
- **Layout from the subject:** the Live screen answers one question, "is my voice reaching the speaker?" It does this by drawing the route as the brand mark: I (the mic) to O (the speaker). The pickers are captioned by the same letters.
- **The method carries the data:** brush ink. Dry hairline means off; full ink means on. The mic mesh fills from the bottom with the measured peak. Up to three rings print beside the speaker as the level passes thresholds, only while Live. A brush stroke crosses out the route while muted, checking or calibrating. Selected tabs, modes, filters and panels get a brush underline; the chosen preset is printed solid.
- **Type and colour:** a condensed poster word for the state next to small monospace level data. Black and white like the mark; red only for Live (word, mic status light, Mute now) and clipping (speaker rim).
- **Working parts stay plain:** pickers, buttons, switches and sliders are standard Android controls with hairline or solid shapes. Ink sits around them, never on them.

Strokes are generated in code (Ink.java) from fixed seeds, so each shape keeps the same hand between frames instead of shimmering. Contrast for text, actions and the live state is checked in SessionThemeTest.

![0.8.0 on an Android 11 emulator](assets/ui-0.8.0-emulator.png)

Screenshots come from an Android 11 emulator with a silent microphone. Phone sizes, large fonts, landscape and TalkBack still need checking on hardware.

# 0.7.0 Studio interface

An original native Android design with restrained surfaces, grouped rounded cards, mint accents and a persistent session dock. It draws on familiar premium audio/settings interaction patterns without copying a product's assets or introducing a paid tier.

- Live: audio monitor, workspace switch, explicit mic/speaker selection and session controls.
- Effects: all 17 presets in one searchable library; All/Speech/Character filters, clear selected rows and separate Presets/Sound controls panels.
- Simple mode reduces technical controls; Studio reveals EQ, creative layers, voice care and diagnostics. Both modes retain all presets.
- Theme: Follow system, Studio Light, Graphite Dark and Midnight OLED. Text, controls, dialogs, dropdowns and system bars follow the selected palette. Core text/action colour pairs passed digital WCAG 4.5:1 contrast checks.
- Theme changes recreate the Activity and reconnect to the running audio service; the Activity does not own the audio worker. Real-device continuity still needs testing.

No rendered Android screenshot is claimed here. Earlier labelled design references below show 0.5.0 and do not depict the new themes. Installed app checks are still required for small/large displays, large fonts, keyboard, rotation, system bars and TalkBack.

# Interface design — 0.5.0

MicBridge uses an iOS-inspired visual hierarchy within a native Android app: restrained colour, spacious grouped surfaces, clear titles and a quiet navigation bar. It uses Android fonts and controls with original outline icons.

## Main choices

- **Colour:** warm neutral background, white cards, charcoal primary action and mint/teal accent. Live monitoring has a dark green surface.
- **Hierarchy:** app identity stays small; each tab has a large page title. Active session state appears above the real microphone level history.
- **Controls:** Start/Stop and Mute remain anchored above navigation. Device selectors have wrapping text and an explicit dropdown chevron. Missing devices retain the unselected prompt.
- **Studio:** Lecture, Studio Speech, Natural and Vigilante have quick buttons. The picker contains all 16 original presets. Sound shaping, EQ and voice care have separate cards. Creative controls expand on request or for a creative preset.
- **Details:** routing and latency explanations open on demand; live buffer diagnostics remain available in Session tuning.
- **Access:** text scales with system settings, buttons have minimum touch sizes, tab selection is exposed to accessibility, and sliders announce their current values. The UI does not add continuous animation. Each tab retains its scroll position while the activity is open.

## Visual reference

![Live and Studio design reference](assets/ui-design-0.5.0.png)

This is a code-authored SVG design reference, not an Android capture. It shows illustrative initial states; no real hardware or live audio is depicted. System insets, type metrics, dialogs and switches vary by Android version. The actual APK must be reviewed on a phone for narrow screens, landscape, large fonts and TalkBack before production release.

The original SVG is [available here](assets/ui-design-0.5.0.svg). Genuine device screenshots will be added under the [testing workflow](TESTING.md#capture-interface-screenshots).
