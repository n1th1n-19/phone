# Edge cases

Found by reading every doc in this repo and checking each claim against Android behavior. Each row has the case, the fix, and a status:

- **fixed in docs**: the doc was wrong and is now corrected.
- **spec**: the fix is written into [DESIGN.md](DESIGN.md) or [FEATURES.md](FEATURES.md); code must follow it.
- **build**: decide or verify while building; the phase that owns it is named.

Contrast numbers are WCAG ratios computed from the token values.

## 1. Bugs that were in the docs

| Case | Fix | Status |
|------|-----|--------|
| 8-digit colors were written `RRGGBBAA` (iOS/CSS). Android reads `AARRGGBB`, so `#7676801F` would be an olive at 46% alpha instead of a 12% grey. | All tokens rewritten alpha-first, with a note in DESIGN §2. | fixed in docs |
| iOS blue `#007AFF` text is 4.02:1 on white, 3.6:1 on grouped grey. | Mono default accent; blue text uses `#0066CC` (5.57). | fixed in docs |
| Red `#FF3B30` text is 3.55:1 (missed calls). | `ds_red` is `#D71921` (5.18 on card, 4.65 on grouped). | fixed in docs |
| White glyph on green `#34C759` is 2.22:1. | Call button `#1F7F36` (5.06). Dark mode uses a black glyph on `#30D158`. | fixed in docs |
| iOS secondary label (60% alpha) is 3.4:1. | Light secondary label alpha raised to 80% (5.97). | fixed in docs |
| "Frosted" bars via `RenderEffect`: that blurs the view itself, not what is behind it. Text scrolling under an 80% bar also drops below 4.5:1. | Bars are 94% opaque. Window blur only for sheets and dialogs, when the system allows it. | fixed in docs |
| In-call grid had no hold, swap, merge or audio routes. | Specified in DESIGN §4.6. | fixed in docs |
| Long-press meant both "action sheet" and multi-select. Edit-mode swipe-left clashed with message swipe. | Long-press = action sheet; multi-select only in Edit; swipe is off in Edit. | fixed in docs |
| Favorites rows showed a per-number label, but Android favorites are starred contacts. | Rows show the default number; ⓘ chooses it. | fixed in docs |
| Fixed line heights and −0.02em tracking break at 200% scale and in joined scripts. Inter lacks CJK, Arabic, Hebrew, Indic, Thai. | `sp` line heights, tracking for Latin/Greek/Cyrillic only, system font fallback. | fixed in docs |
| The "no Fossify" grep matched these docs, so it could never pass. | Scoped command in CLAUDE.md and REBRAND.md. | fixed in docs |
| GPL-3.0 §5 needs a dated modification notice. Font licences must ship. | Added to CREDITS.md. | fixed in docs |
| Rule against AI attribution existed but was easy to override from tool defaults. | CLAUDE.md rule 1 widened; `.githooks/commit-msg` rejects it. | fixed in docs |
| TESTING named the wrong tool (`mobile-agent-testers` is the real, plural name) and had no way to test calls. | TESTING.md rewritten. | fixed in docs |

## 2. Calls and telecom

| Case | Fix | Status |
|------|-----|--------|
| App is not the default phone app: no incoming-call UI, block list fails. | Banner and "Set as default" button (DESIGN §3.8). After repeated denials Android stops prompting, so open the default-apps settings screen. | spec |
| Emergency numbers typed on the keypad. | Never blocked, never replaced by a suggestion, never behind a confirmation. Work with no SIM. Never in the block list. | spec |
| `*#06#` and other service codes. | Pass as typed; encode `#` in the `tel:` URI. | spec |
| Dual SIM with no default calling SIM. | Remember last SIM per contact; otherwise SIM picker sheet. Recents rows show the SIM label. | spec |
| No SIM at all (Wi-Fi tablet). | Call button disabled except for emergency numbers. | spec |
| Long-press 1 with no voicemail number, or no phone-state permission. | Alert "Voicemail is not set up" with a settings button. | spec |
| Call placed from the ear with the screen on: cheek hits End. | Hold the proximity wake lock; screen off near the ear unless speaker/Bluetooth. | spec, P5 |
| Incoming call while phone is in use vs locked. | In use: heads-up call notification. Locked: full-screen call screen over lock. Option to hide name/photo on the lock screen. | spec, P5 |
| "Message" decline needs a default SMS app that supports respond-via-message. | Hide the action when it cannot work. | spec, P5 |
| "Remind me" had no definition and exact alarms need a permission. | Inexact scheduling with a "Call back" notification action; survives reboot. | spec, FEATURES T1-5 |
| Unknown, private or withheld caller (null number). | Shown as "Unknown"; no swipe, no add-to-contacts, no crash. | spec |
| Very long name or number on the call screen. | Two lines, ellipsis; numbers are always left to right. | spec |
| Bluetooth or headset connects or drops mid-call. | Audio button follows the current route and shows the picker when more than one exists. | spec, P5 |
| Second incoming call, conference, remote hangup. | Swap/merge/hold grid, participants row, "Call ended" for 1.5 s. | spec, P5 |
| Dial intents arrive while the app is on another tab. | They override the default tab for that launch (DESIGN §4.1). An exported routing activity keeps `DIAL`, `tel:`, `CALL_BUTTON`, call-log and `voicemail:` working after the dialpad becomes a tab. | spec, P3 |
| Block list used while not the default dialer. | Check `BlockedNumberContract.canCurrentUserBlockNumbers`; show the default-app banner instead. | build, P7 |

## 3. Swipe and gestures

| Case | Fix | Status |
|------|-----|--------|
| Gesture navigation: an edge swipe is Back. | No swipe starts within ~24dp of a screen edge. | spec |
| Alphabet index on the right edge vs swipe-left. | The index owns the right 24dp. | spec |
| Tab paging vs row swipes. | No horizontal tab paging. | spec |
| Contact with several numbers. | Default number; with none, a picker sheet. | spec |
| Message swipe on a device with no SMS app, or Android 11 package visibility hiding it. | `<queries>` for `smsto`, `tel`, `mailto`; short message when nothing handles it. | spec |
| RTL layouts. | Swipe sides mirror: start edge = call. Chevrons and push/pop mirror. | spec |
| Pocket or bag touches placing a call. | 40% threshold + haptic; second pointer cancels; optional confirm before swipe-call. | spec |
| Reduced motion (animator scale 0). | Snap, no springs. | spec |
| No ripple makes focus invisible for keyboard and switch users. | Row drawables have a focused state. | spec |
| TalkBack users cannot swipe. | Custom actions "Call" and "Message", and the long-press sheet. | spec |

## 4. Recents

| Case | Fix | Status |
|------|-----|--------|
| What counts as a repeat call? | Consecutive entries, same normalized number, same type. Time = latest. Delete removes the group. | spec |
| `+1 555 0123` and `555 0123` are the same person. | Normalize (libphonenumber or `PhoneNumberUtils.compare`) for grouping and contact match. | build, P4 |
| Call types beyond in/out/missed: rejected, blocked, voicemail, answered elsewhere, video, Wi-Fi. | Icons and labels for each. | spec |
| Time labels in 12/24-hour locales, midnight rollover, time zone change. | Use the user's format; refresh at midnight and on time zone change. | spec |
| Huge call logs (some OEMs cap near 500, others hold 10,000+). | Paged query, diffing, off the main thread. | build, P4 |
| ⓘ had no destination. | Call detail sheet (DESIGN §4.3a). | spec |
| No call-log, contacts or call permission. | Per-list permission state with "Allow" or "Open settings". | spec |
| First launch has no history and Recents is the default tab. | Empty state with "Open keypad"; permission and default-app prompts appear here first. | spec |

## 5. Layout, text and accessibility

| Case | Fix | Status |
|------|-----|--------|
| List shorter than the screen never scrolls, so the header never collapses. | Header stays expanded, list sits directly beneath. Search focus collapses the header. | spec |
| Edge-to-edge is forced on Android 15+. | Insets on header, tab bar, keypad. | spec, P2 |
| Landscape keypad: 4×78dp + gaps is 360dp, more than the screen height. | Circles shrink to ~56dp; no scrolling. | spec |
| Tablets, foldables, split screen. | 600dp content width; list+detail at 840dp; state survives resize mid-call. | spec |
| 270dp alert at 200% font. | Grows and stacks buttons; scrolls in landscape. | spec |
| Switch is 31dp tall. | 48dp touch area, announced as a switch. | spec |
| Keypad digits, tab labels, number field at 200% scale overflow fixed boxes. | Scaling capped at 1.3× for fixed chrome. | spec |
| Process death loses the typed number. | Restore number, tab, header, search text. | spec |
| Contacts in non-Latin alphabets. | ICU `AlphabeticIndex` per locale, "#" for others. | spec |
| "My card" absent or needs a different permission. | Row hidden when there is no profile. | build, P4 |
| Contact has no photo, email or video. | Initials avatar; actions disabled, not hidden. | spec |
| 1000+ contacts. | Async photos, in-memory T9 index, no per-row effects. | build, P4/P8 |
| Sheet grabber is not usable with TalkBack. | Expand/collapse as accessibility actions. | spec |
| Fossify's custom color pickers fight fixed tokens. | Removed. | spec |

## 6. Nothing-style layer

| Case | Fix | Status |
|------|-----|--------|
| Nothing's fonts (Ndot, NType, Lettera) are proprietary. | Use Doto and Space Mono (both OFL). | spec |
| Dot-matrix text is hard to read small; Nothing itself backed off using it for body text. | `DisplayDot` only at 28sp and up, never body. Setting to turn it off. | spec |
| Doto has Latin glyphs only. | Non-Latin text falls back to Inter or system font. | spec |
| Three font families cost size and start-up time. | Static Inter subsets; Doto and Space Mono loaded only where used. Measure at P8. | build |
| Mono accent has no hue, so "interactive = color" fails. | Semibold interactive text; filled glyph and bolder label for selected tab. | spec |
| Red used as decoration would blur "missed/delete/end". | Rule: red is never decorative. | spec |
| "Nothing" is a trademark. | Name appears only in docs and credits, never in the UI. No logos or glyph art. | spec |

## 7. Sounds (per contact and group)

| Case | Fix | Status |
|------|-----|--------|
| Contact is in several groups. | User-ordered groups; UI shows which one wins. | spec |
| Members added or removed, contacts merged or split, sync resets fields. | Reconcile job keyed by contact lookup key; runs on contact changes and at app start; safe to run repeatedly. | build, P6 |
| User set a tone by hand, then a group tone is applied. | Never overwrite a manual tone. Store who set each tone; restore the previous tone when a contact leaves a group. | spec |
| Tone picked from a file the system cannot read later (SD card, deleted, revoked). | Accept only system media-store tones; copy user files into the ringtone store. Missing tone shows a message and clears. | spec |
| "Silent" for one contact: an empty field means "default". | Use a bundled silent tone entry; test on two device brands. | build, P6 |
| Phone is on silent, vibrate or Do Not Disturb. | Custom tone obeys; hint text says so. We do not take over ringing, so we do not reimplement ringer rules. | spec |
| Missed-call notification sound lives on the channel and cannot change after creation. | One channel per distinct tone, lazily created, max 10, then default. Respect user edits to a channel. | spec |
| No permission to write contacts. | Rows disabled with explanation and settings link. | spec |
| Unsaved number. | Offer "Create contact" before setting a tone. | spec |
| Work profile or second user. | Tones apply to the current user's contacts only. | spec |
| Reinstall loses the group mapping table. | Existing tones are kept as contact-level tones. | spec |
| Messages text tone belongs to another app. | Shared field and a signature-protected provider in `commons`; Phone shows the row only if Messages is installed. | spec, later |
| Read-only accounts (Google) may refuse writes. | Writes target the aggregate contact; verify on a device. If it fails, keep a local mapping and warn. | build, P6 |

## 8. Build, rebrand, legal

| Case | Fix | Status |
|------|-----|--------|
| Gradle composite build needs `../commons` to exist. | Fail with a clear message if missing; explicit dependency substitution for `org.daystack:commons`; pin commons by tag in CI. | build, P0 |
| Upstream merge conflicts and Fossify CI files with signing secrets. | See REBRAND.md "Merge pitfalls". | spec |
| New strings exist only in English; `MissingTranslation` fails release builds. | Lint exception or drop other locales. | build, P1 |
| Upstream patches no longer apply after rename. | `tools/rebrand.sh` converts them. | spec |
| Both Fossify Phone and daystack Phone installed. | Renamed authorities, channels, prefs; the dial intent chooser shows both; only one can hold the dialer role. | build, P1 |
| Launcher label "Phone" equals the stock dialer. | Distinct icon; label stays "Phone". | build, P1 |
| `RenderEffect`, dynamic color need API 31; predictive back API 33+. | Fallbacks per feature; confirm min SDK in P0. | build, P0 |
| "No internet permission" can regress with an upstream merge. | Check the merged manifest every merge. | build |
| Activity aliases for icon variants can close the app, and the dial filters must not move. | Dial/view filters stay on the real activity; apply the change on next close. | spec |
| Release signing key. | Never committed; same key for updates. | build, P8 |
| Debug builds may use an applicationId suffix, which breaks `am start` in TESTING. | Check flavors at P0 and fix the command. | build, P0 |

## 9. Testing with mobile-agent-testers

| Case | Fix |
|------|-----|
| CI emulators have no SIM, audio, proximity, Bluetooth, carrier. | Briefs check state (logs, `content query`, `dumpsys telecom`), not sound. A short "device only" list is tested by hand. |
| Permission and default-app prompts block agents. | Briefs pre-grant (`pm grant`, role command). One separate persona tests the first-run prompts. |
| Free runners need a public repo; run inputs are public. | No secrets in inputs; debug builds only; GPL needs public source anyway. |
| Screenshots go to the model provider. | Fake contacts and call log only. |
| Composite build needs `commons` next to the app. | Custom build command clones commons at a pinned tag. |
| Agents swipe with `adb input swipe`. | Briefs give coordinates inside the row, away from edges. |
| Non-English personas will report English-only strings. | Use English personas plus the RTL persona until translations exist. |
| Agent runs are not deterministic. | Re-run once; keep reproducible bugs; turn them into replay traces and unit tests. |
| Cost. | Cheap model for sweeps, stronger one for flows; at most ~6 phones per routine run. |
