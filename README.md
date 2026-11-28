# daystack Phone

<img src="docs/app-icon.png" alt="daystack Phone app icon" width="96" align="right">

An Android dialer with a calm, modern look: a Home screen with search, filters and favourites, and a pill-key keypad.

Part of **daystack apps**, a suite of privacy-friendly Android apps (Phone, Messages, Contacts, Notes, Gallery, Files, Calendar) that share one design system.

> **Status:** early release (0.1.0). The app builds and runs; many planned features are still open, see [ROADMAP.md](ROADMAP.md) and [FEATURES.md](FEATURES.md).

## What it is

- **Home**: search, filter chips (All, Missed, Contacts, Unknown), favourites row, call history as cards grouped by day
- **Keypad**: suggested contacts, pill keys, green Call button
- **Contacts** open from "View contacts"
- Monochrome look with Inter, light and dark; Material You available as an accent
- No ads, no trackers, no internet permission

Planned: swipe actions, per-contact ringtones, quick replies, reminders and more. See [FEATURES.md](FEATURES.md).

## Build

Needs JDK 21 and the Android SDK. The shared library lives next to this repo:

```sh
git clone https://github.com/n1th1n-19/commons ../commons
./gradlew assembleDebug        # app/build/outputs/apk/debug/
```

Releases are built from tags, see [RELEASING.md](RELEASING.md).

## Docs

| File | What's in it |
|------|-------------|
| [DESIGN.md](DESIGN.md) | Design system and screen specs |
| [RESEARCH.md](RESEARCH.md) | Research on Fossify, iOS, One UI and Material You |
| [EDGE_CASES.md](EDGE_CASES.md) | Edge cases found in the plan, with fixes |
| [FEATURES.md](FEATURES.md) | Features, settings and what is not planned |
| [REBRAND.md](REBRAND.md) | How the Fossify fork gets renamed to daystack |
| [ROADMAP.md](ROADMAP.md) | Phases and app order |
| [TESTING.md](TESTING.md) | How each build gets tested |
| [CLAUDE.md](CLAUDE.md) | Rules for AI coding agents working in this repo |
| [RELEASING.md](RELEASING.md) | How releases are built and signed |
| [CREDITS.md](CREDITS.md) | Credits and license |

## Credits

daystack Phone is a fork of [Fossify Phone](https://github.com/FossifyOrg/Phone) by the Fossify team, licensed under GPL-3.0. See [CREDITS.md](CREDITS.md).

## License

[GPL-3.0](LICENSE)
