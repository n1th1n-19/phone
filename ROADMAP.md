# Roadmap

Folder layout for the whole suite:

```
~/Documents/daystack-apps/
├── commons/         shared library (theme, views, dialogs, swipe helper, prefs)
├── phone/           ← this repo (pilot)
├── phone-testers/   AI tester workflow and briefs (public repo)
├── messages/
├── contacts/
├── notes/
├── gallery/
├── files/
└── calendar/
```

Each phase ends with an exit check. Commits stay small, one topic each.

## Docs phases

| Phase | Work | Exit check |
|-------|------|-----------|
| D1 Fix docs ✅ | Token hex order, contrast, blur claim, in-call gaps, edit/long-press conflict, favorites model, type rules, grep scope, GPL notice, no-attribution hook | Contrast numbers in DESIGN verified; links resolve |
| D2 Design system v2 ✅ | Nothing flavor layer, Mono accent, Doto + Space Mono, Recents default, empty and permission states, responsive rules, call detail, Sounds | DESIGN.md complete |
| D3 Edge cases and features ✅ | [EDGE_CASES.md](EDGE_CASES.md), [FEATURES.md](FEATURES.md), research, credits | Every row has a fix and a status |

## Tooling phase

**T0 Test tooling setup ✅.** JDK 21 in `~/.local/jdks`, public `phone-testers` repo from the mobile-agent-testers template, `setup.sh`, Phone builds and is tested in CI with fake seeded data. See [TESTING.md](TESTING.md). The local emulator crashes on this machine, so CI screenshots are the way to see the app.

## Build phases

**P0 Setup ✅**
- JDK 21 and Android SDK (`platforms;android-36`, build-tools, platform-tools, system images for API 26, 31, 34, 36) in `~/Android/Sdk`.
- Create `commons/` repo (docs + upstream remote `FossifyOrg/commons`). Merge upstream into `phone/` and `commons/`.
- Composite build: `includeBuild("../commons")` with explicit dependency substitution and a clear error if the folder is missing.
- Audit: min SDK, product flavors and applicationId suffix, permissions, merged manifest (no `INTERNET`).
- Exit: stock Fossify Phone runs from local source; TESTING.md commands corrected.

**P1 Rebrand ✅**
- `tools/rebrand.sh`, rename in `commons` then `phone` per [REBRAND.md](REBRAND.md), strings in all locales, About credit row, icons, remove `.github` and `fastlane`, decide the MissingTranslation approach.
- Exit: scoped grep clean, installs beside Fossify, calls work.

**P2 Commons restyle (in progress)**
Done: tokens, Inter default font, font licenses, Mono default accent, round keypad, tabs Recents/Contacts/Keypad (no Favorites), large collapsing title. Next: keypad suggestions as cards, touch targets and accessible names, settings screens restyle, switch, alerts, sheets, swipe helper.
- Tokens (alpha-first hex), Inter + Doto + Space Mono, icon set, large-title header, grouped rows, switch, alerts, sheets, action sheets, edit mode, `DsSwipeCallHelper`, `DsPrefs`, token contrast test.
- Exit: every Fossify-derived screen looks restyled; contrast test passes.

**P3 Phone core**
- Bottom tabs with **Recents as default**, intent routing activity, default-dialer and permission flows, empty states.
- Keypad: smart dial, dual SIM, emergency and service-code safety.
- Exit: navigation, keypad, role and permission-denied checks pass.

**P4 Recents, Contacts, Favorites**
- Grouping and number normalization, call detail ⓘ, swipe (edge dead zone, options), contact sections, contact sheet, favorites default number.
- Exit: list, swipe, RTL and TalkBack checks pass; 1000+ contacts smooth.

**P5 Calls**
- In-call and incoming screens: proximity, lock screen, call notification, audio routes, hold/swap/merge, quick replies, Remind me.
- Exit: call checklist passes on a real phone with Bluetooth and a second call.

**P6 Sounds and groups**
- Per-contact and per-group ringtone and notification tone, reconcile job, notification channels, quiet hours.
- Exit: sounds edge cases pass on two device brands.

**P7 Tier-1 features**
- Block list upgrades, launcher shortcuts, Recents search, call notes and tags, customization menu ([FEATURES.md](FEATURES.md)).
- Exit: each feature's checks pass.

**P8 Hardening and release (0.1.0 released 2026-11-29)**
- Full edge matrix (API 26/31/34/36, font 2.0, RTL, gesture and 3-button nav, tablet), baseline profile, cold start < 1s, release signing key outside the repo, release checklist, a week as the daily phone.
- Exit: [TESTING.md](TESTING.md) checklist passes.

**P9 Tier 2, then next apps**
- Backup/restore, retention, stats, auto behaviors, private recents, widgets. Then the suite below.

## Release checklist

- Public source repo reachable before any APK is shared (GPL-3.0).
- Licence texts in `third_party/` and the in-app Licenses row.
- Signed with the release key; key never committed.
- Scoped Fossify grep clean; no `INTERNET` permission.

## Next apps

Each gets its own repo, docs and plan, reusing commons:
1. **Messages**: conversation list + bubbles; swipe helper and shared tone field reused.
2. **Contacts**: mostly shared with Phone's contacts screens.
3. **Notes**: list + editor, quickest.
4. **Gallery**: Years/Months/All grid, Albums tab.
5. **Files**: Browse/Recents tabs, iOS Files layout.
6. **Calendar**: month/day views, the biggest.
