# Features and settings

Everything works offline. The app asks for no internet permission.

Rules for every option:
- It has a default and a "Reset" in its settings group.
- It lives in one `DsPrefs` object in `commons`, so other daystack apps reuse it.
- It adds at most one row to Settings. Rare options go under an "Advanced" footer.
- Anything that touches the system has a row in [EDGE_CASES.md](EDGE_CASES.md).

## Tier 1 (build in the Phone phases)

| # | Feature | Default | Edge cases to cover |
|---|---------|---------|---------------------|
| 1 | Swipe tuning: threshold 30/40/50%, "Ask before calling on swipe" | 40%, off | Pocket calls; second finger cancels |
| 2 | Customizable swipe actions per side: Call, Message, Video, Copy number, None | Call / Message | RTL mirror; video may be missing |
| 3 | Smart dial (T9) on the keypad | on | Non-Latin names fall back to number match; index rebuilt when contacts change |
| 4 | Quick replies editor for decline-with-message | 3 templates | Needs a default SMS app that supports it |
| 5 | Remind me: 5 min, 1 hour, tomorrow, pick | off until used | Inexact scheduling, survives reboot, notification has "Call back" |
| 6 | Block list: number, prefix (`+1900*`), unknown/private, non-contacts; import/export; blocked-call log | empty | Needs default dialer; never blocks emergency numbers; show what a pattern would match before saving |
| 7 | Quiet hours per group or contact: silent, vibrate or allow | off | Defers to system Do Not Disturb; time zone; ranges that cross midnight; overlap order contact → group → global |
| 8 | Launcher shortcuts: top 4 favorites, Keypad; pin "Call <name>" | on | Launcher limits; deleted contact disables shortcut |
| 9 | Recents search and filters (name, number, SIM, type, date) | on | Large logs |
| 10 | Call notes and tags | on | Stored by normalized number so formats do not split them |
| 11 | Per-contact and per-group ringtone and notification tone | system | See DESIGN §4.4b and EDGE_CASES §7 |

## Tier 2 (after Phone works as a daily driver)

| # | Feature | Notes |
|---|---------|-------|
| 12 | Backup and restore to a file the user picks (settings, groups, tone mappings, block list, notes) | Tones are stored by title with fallback; version field; no contact data unless ticked |
| 13 | Call-log retention (30/90/365 days or keep) and CSV export | Runs under Doze; export streams |
| 14 | Talk-time stats per contact (offline) | Shown in call detail |
| 15 | Auto behaviors: auto-speaker away from ear, auto-answer on headset, flip to silence, volume key silence | All off by default; hidden if the sensor is missing; auto-answer never for unknown numbers |
| 16 | Private recents: hide chosen contacts, optional app lock | Reuse the PIN/pattern/fingerprint views in `commons`; hide names in notifications on the lock screen |
| 17 | Vibration pattern per contact or group; flash on ring | Hidden without vibrator hardware |
| 18 | Widgets: Favorites grid, speed dial | Resizing; no-permission state; dynamic color |

## Customization menu

**Appearance:** accent (Mono / iOS blue / dynamic / custom), theme, AMOLED black, dot-matrix style on/off, Inter or system font, row density, text-size multiplier (on top of system scale).

**Keypad:** style (round / dot / compact), tone set, haptic strength, button size.

**Tabs:** default tab (Recents), order, hide (at least two stay; Keypad stays unless another call entry exists).

**Contacts:** name format, sort order, show photos, account filter.

**Recents:** group repeats, SIM label, 12/24-hour override.

**In-call:** background (photo / dot grid / solid / accent), control layout, incoming style (two buttons, or swipe for pocket safety).

**App icon:** light, dark, mono, through launcher aliases. The dial intent filters and the default-dialer role stay on the real activity. The change applies when the app next closes.

## Not doing

- **Call recording.** Android gives third-party apps no supported way to record calls, and consent laws differ by country.
- **Cloud caller ID or spam lists.** They need the internet. Users keep their own block lists instead.
- **Visual voicemail.** No common Android API.
