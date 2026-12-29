# Changelog

## 1.0.1 (versionCode 2)

### Fixed
- Apps tab: tapping **Window** opened apps full screen on phones with freeform windows turned on in Developer options. The app now asks Android for a floating window directly, and falls back in a fixed order if Android refuses.
- Setup tab: the freeform row said "Not needed on this phone" on phones that did not report the freeform feature. It now checks the two Developer options settings and says "Can't verify" when it cannot tell.
- Split: when Android refused the split command, the message was unclear. It now says to open an app first, then tap Split. A separate message says when the split-screen helper is off.

### Added
- Launch results are now reported honestly: a floating window was requested, a window size was set, the app was placed next to the current app, or the launch failed. The app cannot see whether an app really floated, so it does not claim it did.
- **Test freeform** button in Setup. It opens a small built-in test window and reports what Android did with it. This is the only window the app can check.
- ADB card in Setup with copy buttons for the two one-time commands (freeform windows and resizable apps).
- Long-press an app's name in the Apps tab to copy an ADB command that opens that app in a floating window.
- Unit tests for launch order and messages, ADB command building and escaping, split messages, and the new freeform states.

### Changed
- The freeform row in Setup now has three states: Turned on, To do, and Can't verify. The old "Not needed on this phone" state is gone.
- README updated for 1.0.1, with the ADB steps and the limits of what the app can check.

### Not changed
- Permissions are the same as 1.0.0. No new permissions were added.
- No new libraries.

## 1.0.0 (versionCode 1)
- First version: app windows, split screen through the helper, floating mini tools (calculator, notes, browser, timer and stopwatch), Setup checklist, and Settings.
