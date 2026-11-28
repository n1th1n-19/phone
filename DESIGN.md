# daystack design system

One design system for every daystack app. Phone is the first app to use it.

**Formula:** Apple iOS structure and look + Samsung One UI reachability and swipe gestures + Google Material You color and Android behavior + a Nothing-style flavor layer (monochrome, one red signal, dot-matrix display type).

Most of this lives in `commons` so every app gets it. App-specific screens are at the bottom. Edge cases and their fixes are in [EDGE_CASES.md](EDGE_CASES.md); optional features and settings are in [FEATURES.md](FEATURES.md).

---

## 1. Principles

1. **Thumb first.** Content and actions sit in the lower two-thirds. Top of a root screen is a tall header, not controls.
2. **Calm surfaces.** Grey grouped background, white (or dark grey) rounded cards, hairline separators. No shadows, no ripples.
3. **Text actions over floating buttons.** No FAB. Actions are "+", "Edit", "Done" in the title bar.
4. **Color means something.** Accent for interactive, green for call/on, red for destructive/end/missed, blue for message. Red is never decorative.
5. **Android where it matters.** System back, predictive back, dynamic color, default-app roles all keep working.
6. **Quiet by default, one dot of character.** The base is monochrome. Each screen gets at most one Nothing-style moment: a dot-matrix number, a dot-grid texture or a red dot badge.

## 2. Tokens

Defined in `commons/src/main/res/values/daystack_tokens.xml` (+ `values-night/`).

**Android color format is `#AARRGGBB` (alpha first).** iOS and CSS write alpha last. Every 8-digit value below is already converted. Do not paste iOS hex values into XML.

### Color (light / dark)

| Token | Light | Dark | Use |
|-------|-------|------|-----|
| `ds_bg_grouped` | `#F2F2F7` | `#000000` | Screen background behind cards |
| `ds_bg_card` | `#FFFFFF` | `#1C1C1E` | Card / row background |
| `ds_bg_card_pressed` | `#E5E5EA` | `#2C2C2E` | Row pressed highlight |
| `ds_bg_field` | `#1F767680` | `#3D767680` | Search field, keypad buttons |
| `ds_label` | `#000000` | `#FFFFFF` | Primary text |
| `ds_label_secondary` | `#CC3C3C43` | `#99EBEBF5` | Subtitles, timestamps, placeholders |
| `ds_label_tertiary` | `#4D3C3C43` | `#4DEBEBF5` | Decoration only: chevrons, disabled glyphs. Never text. |
| `ds_separator` | `#4A3C3C43` | `#99545458` | Hairlines (0.5dp) |
| `ds_accent` | Mono: `#000000`, blue: `#007AFF`, or dynamic | Mono: `#FFFFFF`, blue: `#0A84FF`, or dynamic | Fills, selected tab glyph, toggles |
| `ds_accent_text` | Mono: `#000000`, blue: `#0066CC`, or dynamic | Mono: `#FFFFFF`, blue: `#0A84FF`, or dynamic | Accent-colored text (Edit, links) |
| `ds_green` | `#1F7F36` | `#30D158` | Call button, switch on, swipe-to-call |
| `ds_on_green` | `#FFFFFF` | `#000000` | Glyph on green |
| `ds_red` | `#D71921` | `#FF453A` | End call, delete, missed calls (fill and text), red dot badge |
| `ds_blue_msg` | `#007AFF` | `#0A84FF` | Swipe-to-message background (white glyph, graphic contrast) |

Measured contrast (WCAG): `ds_label_secondary` on card 5.97 and on grouped 5.59; red text on card 5.18, on grouped 4.65; white on green 5.06; black on dark green 10.39; blue text `#0066CC` on card 5.57, on grouped 4.99. Dark: red 4.99 on card, `#0A84FF` 4.66 on card. White on dark red is 3.41, fine for a glyph (needs 3:1), not for text.

**Accent:** default is **Mono** (accent = label color). The user can pick iOS blue, "system" (Material You `primary`) or a custom color. When the accent is dynamic or custom, `ds_accent_text` must reach 4.5:1 on `ds_bg_card`; if it does not, fall back to the blue text value. Green/red never change. Because Mono accent has no hue, interactive text (Edit, Done, links) is semibold, and selected state is shown by a filled glyph plus a bolder label, never by color alone.

A unit test in `commons` computes the contrast of every text/background pair above and fails below 4.5 (text) or 3 (graphics).

### Type

Three families, each with one job:

| Family | License | Job |
|--------|---------|-----|
| **Inter** | OFL 1.1 | Everything by default |
| **Doto** (dot-matrix) | OFL 1.1 | Display moments only |
| **Space Mono** | OFL 1.1 | Small uppercase labels |

Nothing's own Ndot, NType and Lettera fonts are proprietary and are not used. Apple fonts are not used either.

| Style | Family | Size | Weight | Line | Use |
|-------|--------|-----:|--------|-----:|-----|
| `LargeTitle` | Inter | 34sp | Bold | 41sp | Root screen header |
| `Title2` | Inter | 22sp | Bold | 28sp | In-call name, section heroes |
| `Headline` | Inter | 17sp | SemiBold | 22sp | Inline nav title, row title emphasis |
| `Body` | Inter | 17sp | Regular | 22sp | Row title |
| `Subhead` | Inter | 15sp | Regular | 20sp | Row subtitle |
| `Footnote` | Inter | 13sp | Regular | 18sp | Timestamps, footers |
| `Caption` | Inter | 11sp | Medium | 13sp | Tab bar labels, keypad letters |
| `KeypadDigit` | Inter | 36sp | Regular | 40sp | Keypad digits |
| `DisplayDot` | Doto | 28sp and up | Regular | 1.2× | Keypad number field, call timer, missed-call count, optional large title |
| `LabelMono` | Space Mono | 11sp | Regular, UPPERCASE, +0.08em | 14sp | Section headers, call-type labels |

Rules:
- Sizes and line heights are in `sp`, so both scale with the system font size. Never use fixed `dp` line heights.
- Letter-spacing −0.02em on `LargeTitle` and `Title2` for Latin, Greek and Cyrillic only. No tracking changes for Arabic, Indic, Thai, CJK.
- Inter has no CJK, Arabic, Hebrew, Indic or Thai glyphs, and Doto covers Latin only. Missing glyphs fall back to the system font. Names and numbers always use Inter or the system font, never Doto, when they contain non-Latin characters.
- `DisplayDot` is never body text and never below 28sp. Turn it off with the "Dot-matrix style" setting and it becomes Inter.
- Timer, timestamps and keypad use tabular figures (`fontFeatureSettings="tnum"`) so text does not jitter.
- Scaling is capped at 1.3× for fixed-size chrome: keypad digits, tab bar labels, number field. Content text follows the full system scale.
- Ship Inter as static Regular, Medium, SemiBold, Bold, Latin plus Cyrillic/Greek subset. Bundle the OFL texts (see [CREDITS.md](CREDITS.md)).

### Shape and spacing

- Card radius **12dp**. Alert radius **14dp**. Sheet top radius **12dp**. Search field radius **10dp**. Buttons: full pill.
- Screen side margin **16dp**. Row min height **44dp** (single line) / **60dp** (two line). Row inner padding 16dp horizontal.
- Separator inset: starts at text start (after avatar), 0.5dp.
- Section gap **24dp**, header 13sp secondary text 6dp above card.
- Touch target min **44dp** (48dp for switches and icon-only buttons).
- Content max width **600dp**, centered, on wide screens. See 3.9.

### Icons

- **Material Symbols Rounded, FILL = 1**, weight 400, grade 0, 24dp. Imported as vector drawables, prefix `ic_ds_`.
- Tab bar icons filled when selected, same filled glyph tinted secondary when not.
- No SF Symbols, no Nothing glyph artwork.

### Motion

- Spring: damping ratio 0.85, stiffness ~400 (`SpringForce.STIFFNESS_MEDIUM` area) for sheets, tab switches and swipe snap-back.
- Snappy: 150–250ms cubic-bezier, no overshoot, for toggles, keypad presses and the dot timer. This is the Nothing-style "percussive" feel.
- Push/pop: horizontal slide 300ms, mirrored in RTL. Predictive back stays enabled (`enableOnBackInvokedCallback`).
- Press: background shifts to `ds_bg_card_pressed`, no ripple. A visible focus state is kept for keyboard, D-pad and switch access.
- Respect "remove animations": when the animator duration scale is 0, springs and slides become instant.

### Bars and blur

- Tab bar and collapsed toolbar: `ds_bg_card` at **94% alpha**, hairline on the edge touching content. This keeps text contrast above 4.5:1 while content scrolls beneath.
- `RenderEffect` blurs a view's own pixels, not what is behind it, so it cannot make a frosted bar. Real backdrop blur is optional and used only for sheets and dialogs through window blur (API 31+, `WindowManager.isCrossWindowBlurEnabled()` true, battery saver off). Everything else stays solid.

### Dot texture

- A dot-grid texture (4dp pitch, `ds_label_tertiary`) may fill one zone per screen: the in-call background, empty states, the keypad number field. It is a drawable in `commons`, not an image per screen. Off when "Dot-matrix style" is off.

## 3. Components (in `commons`)

### 3.1 Large-title header (One UI + iOS)

```
┌──────────────────────────────┐
│                     Edit  +  │  ← action row (text/icon buttons, accent)
│                              │
│                              │  ← empty space, header ≈ 35–40% of screen
│ Recents                      │  ← LargeTitle
│ 3 missed calls               │  ← optional Subhead subtitle
│ ┌──────────────────────────┐ │
│ │ 🔍 Search                │ │  ← rounded search field
│ └──────────────────────────┘ │
├──────────────────────────────┤
│  content…                    │
```

- On scroll the header collapses; the title fades into a centered `Headline` inline title in a bar.
- Header expands back when the list returns to top. Snap to fully open/closed.
- Landscape and short screens: header height drops to iOS size (no One UI empty space).
- When the search field gains focus or the keyboard opens, the header collapses at once so results have room.
- If the list is shorter than the screen, the header stays expanded and the list sits directly under it. No scroll, no collapse, no dead space above content.
- Implemented by restyling `MyAppBarLayout` + `MySearchMenu`.

### 3.2 Inset-grouped list

- Rows inside a 12dp card, 16dp side margins.
- Drawables: `ds_row_single`, `ds_row_top`, `ds_row_middle`, `ds_row_bottom` (corner radii by position). Each has pressed and focused states.
- Optional leading avatar (40dp circle) or icon in rounded square (29dp, 7dp radius, colored).
- Trailing: chevron `›` (tertiary), `ⓘ` info button (accent), value text (secondary) or switch.
- Section headers use `LabelMono`.

### 3.3 Bottom tab bar

- 49dp + bottom inset, 94% opaque background, top hairline.
- Icon 24dp above `Caption` label. Selected = accent, filled glyph, bolder label; others = `ds_label_secondary`.
- Re-tapping the selected tab scrolls to top (Keypad: nothing; Contacts with a detail sheet open: closes the sheet first).
- Tabs do not page horizontally. Horizontal swipes belong to rows.
- Edge-to-edge: the bar sits above the gesture or 3-button navigation inset.

### 3.4 Switch

- iOS pill: 51×31dp track, 27dp white thumb with soft shadow. On = `ds_green`, off = `ds_bg_field`.
- 48dp touch area, announced as a switch with on/off state.
- Restyle `MyMaterialSwitch`.

### 3.5 Alerts and sheets

- **Alert** (confirmations): 270dp minimum width, 14dp radius, centered title (Headline) + message (Footnote), buttons separated by hairlines. Destructive button red, default button semibold. Width grows and buttons stack when text wraps (long labels, 200% font). Content scrolls in landscape.
- **Sheet** (pickers, options, forms): bottom sheet, 12dp top radius, 36×5dp grabber, medium + large detents. The grabber exposes expand/collapse as accessibility actions. On wide screens a sheet is centered at 600dp max.
- **Action sheet** (long-press menus): stacked rounded group + separate "Cancel" card.
- Restyle `MaterialAlertDialog.App` and Fossify's dialog helpers.

### 3.6 Edit mode

- "Edit" in header → rows show red ⊖ on the leading edge; tap reveals red "Delete" on trailing edge. "Done" exits. Favorites also show drag handles for reorder.
- In edit mode, swipe-to-call/message is off; swipe-left reveals Delete.
- This is the only way to multi-select. Long-press opens the action sheet (3.5), not selection.
- Replaces Fossify's checkbox action mode visually; selection logic stays.

### 3.7 Swipe actions (One UI)

```
 ← swipe left                     swipe right →
┌─────────────────────┬──────┐  ┌──────┬─────────────────────┐
│ John Appleseed      │ 💬   │  │ 📞   │ John Appleseed      │
│ mobile              │ blue │  │green │ mobile              │
└─────────────────────┴──────┘  └──────┴─────────────────────┘
```

- Default: swipe **right → call**, swipe **left → message**. Each side can be changed in settings (Call, Message, Video, Copy number, None). In RTL layouts the sides mirror (start edge = call).
- Colored background and filled icon reveal under the row. Icon scales up at the trigger threshold (default 40% of row width, setting 30/40/50%) with a haptic tick.
- Release past threshold → action fires, row springs back. Release before → springs back, nothing happens.
- Optional "Ask before calling on swipe" shows a confirmation alert first. Off by default.
- A swipe never starts inside the system gesture inset (about 24dp from each screen edge), so edge swipes remain Back and predictive back. The Contacts alphabet index owns the right 24dp. A second finger down cancels the swipe.
- Message opens the default SMS app (`ACTION_SENDTO`, `smsto:<number>`). The manifest declares `<queries>` for `smsto`, `tel` and `mailto`. If no app handles it (a tablet), show a short message instead of failing.
- Row with several numbers: the default number is used; with no default, a number picker sheet opens. Row with no number (unknown or private caller): no swipe.
- Built on `ItemTouchHelper` as a shared helper in `commons` (`DsSwipeCallHelper`) so Contacts and Messages can reuse it. One helper per list; drag and swipe flags switch with edit mode.
- Setting: "Swipe to call or send messages" (default on). When off, no swipe at all.
- Always available without swiping: long-press action sheet, and TalkBack custom actions "Call" and "Message".

### 3.8 Empty and permission states

One pattern for every list: centered `Title2` line, `Subhead` secondary explanation, one pill button, optional dot texture behind.

| Situation | Text | Button |
|-----------|------|--------|
| Recents empty | "No recent calls" | "Open keypad" |
| Favorites empty | "No favorites yet" | "Add favorite" |
| Contacts empty | "No contacts" | "New contact" |
| Search no result | "No results for “…”" | none |
| Permission denied once | what the permission does | "Allow" (system prompt) |
| Permission denied permanently | same | "Open settings" |
| Not the default phone app | "Set daystack Phone as your phone app to take calls" | "Set as default" |

"Set as default" uses the dialer role request. If the system stops showing the prompt after repeated denials, the button opens the default-apps settings screen instead.

### 3.9 Responsive rules

- Compact phones (320dp wide, 480dp high) and landscape: header drops to compact height, keypad circles shrink to fit (78dp → down to 56dp), nothing scrolls on the keypad.
- Wide screens (tablets, foldables, split screen): content is centered at 600dp max; at 840dp and above Recents/Contacts show list and detail side by side.
- Window resize or rotation mid-call keeps the in-call screen state.
- Edge-to-edge insets are applied to the header, tab bar and keypad. Nothing sits under a navigation bar.
- State survives process death: typed number, current tab, header position, search text.

## 4. Phone screens

### 4.1 Structure

Bottom tabs, in order: **Favorites · Recents · Contacts · Keypad**.

**The app always opens on Recents.** Settings → General → Default tab can change this (Recents, Favorites, Contacts, Keypad or Last used); Recents is preselected. These entry points override the default for that launch only:

- dial intents (`ACTION_DIAL`, `tel:` links, `ACTION_CALL_BUTTON`) → Keypad with the number filled
- missed-call notification → Recents, Missed filter
- opening the call log (`content://call_log/calls`) → Recents
- `voicemail:` → Keypad, call placed to voicemail number

Replaces Fossify's top ViewPager tabs and FAB dialpad. An exported activity that handles dial and view intents stays and routes to the main screen.

### 4.2 Favorites

- Header: "Favorites", actions "Edit" (left) and "+" (right).
- Favorites are starred contacts. Rows: avatar, name (Body), label of the default number (Subhead secondary, e.g. "mobile"), trailing ⓘ.
- Tap row = call the default number. A contact with several numbers and no default opens a number picker. ⓘ opens the contact and lets the user choose the default number.
- Swipe = call/message. Edit = reorder handles + remove.

### 4.3 Recents

- Header: "Recents", subtitle "N missed calls" when > 0. Segmented control under title: **All | Missed**.
- Rows: name or number (red if missed), call-type icon + label (`LabelMono`: "mobile", "outgoing"), trailing time and ⓘ.
- Time: today as a clock time in the user's 12/24-hour format, then "Yesterday", weekday, date. Refreshes at midnight and on time zone change.
- Grouping: consecutive entries with the same normalized number and the same type (incoming, outgoing, missed) form one row "(3)". Row time is the latest call. Deleting a group deletes all of its entries.
- Numbers are compared in normalized form, so `+1 555 0123` and `555 0123` match.
- Types shown: incoming, outgoing, missed, rejected, blocked, voicemail, answered elsewhere. Dual SIM shows the SIM label.
- Tap = call back. Swipe = call/message. Edit → delete rows, "Clear" all with confirmation alert.
- Search by name or number. Filters: type, SIM, date.
- Missed count may use `DisplayDot`.

### 4.3a Call detail (ⓘ)

- Sheet with name or number, quick actions (call, message, video if available), then grouped rows: the list of calls in the group with time, type and duration; "Add to contacts" for unknown numbers; "Block this caller"; "Share number"; notes.
- Unknown or private number: no call/message actions, no add-to-contacts.

### 4.4 Contacts

- Header: "Contacts", "+" action, search field.
- "My card" row at top when the device has a profile. Hidden otherwise.
- Alphabet section headers (sticky) built from the locale's alphabet (ICU `AlphabeticIndex`), plus "#"; fast-scroll index on the right edge.
- Tap → contact detail sheet (big avatar, initials when there is no photo, name, quick action row: message / call / video / mail as round tinted buttons, then grouped number/email rows). Buttons for unavailable actions (no email, no video) are disabled, not hidden.
- Swipe = call/message.
- Respects the account filter. Hidden contacts stay hidden.

### 4.4a Groups

- Contacts → "Groups". A list of groups, "+" to create, tap to edit members. Groups use the system contact groups so other apps see them. A contact can be in several groups; groups have a user-set order used for sound rules.

### 4.4b Sounds

- Contact detail and group detail have grouped rows **Ringtone** and **Notification** (value is the tone name, chevron). Tap opens the system tone picker (includes Default and Silent).
- Precedence: contact tone → group tone (first group in the user's order) → app default (Settings → Sounds) → system default. A row that is overridden shows "Overridden by contact" or "From group <name>".
- Ringtone is stored in the contact's own ringtone field, so the system plays it and Do Not Disturb, silent mode, volume and Bluetooth all work normally. A short hint says it plays only when the ringer is on.
- Notification tone applies to the missed-call notification. Each distinct tone gets its own notification channel, created on first use, capped at 10; more than that uses the default channel.
- A tone that no longer exists shows "Tone unavailable, using default" and the field is cleared.
- Without permission to write contacts the rows are disabled with an explanation.
- Details and edge cases: [EDGE_CASES.md](EDGE_CASES.md) section "Sounds".

### 4.5 Keypad

```
          +1 555 0123        ⌫
     ┌───┐   ┌───┐   ┌───┐
     │ 1 │   │ 2 │   │ 3 │
     │   │   │ABC│   │DEF│
     └───┘   └───┘   └───┘
      …4 GHI  5 JKL  6 MNO
      …7 PQRS 8 TUV  9 WXYZ
      …  *     0 +     #
              ( 📞 )
```

- 3×4 grid of **78dp circles**, `ds_bg_field` fill, digit `KeypadDigit`, letters `Caption` spaced.
- Spacing 24dp horizontal, 16dp vertical, grid centered, sits low on screen. On short screens and landscape the circles shrink (3.9).
- Press: fill lightens/darkens + DTMF tone (setting) + haptic. Both follow the system "dial pad tones" and touch-feedback settings.
- Long-press 0 = "+". Long-press 1 = voicemail; if no voicemail number is set, show an alert that says so with a settings button. Long-press 2–9 = speed dial (Fossify feature, kept).
- Number field on top in `DisplayDot` (turns into Inter for non-Latin or when the dot style is off), auto-formatted by the user's country, shrinks as it grows; backspace appears only when non-empty (long-press clears). Numbers always read left to right.
- Smart dial: digits match contact names (T9) and numbers; best match appears under the number ("John Appleseed — mobile").
- Emergency numbers are never blocked, swapped for a suggestion, or confirmed. USSD and service codes (`*#06#`, `*123#`) are sent as typed, with `#` encoded.
- **Call button:** 78dp `ds_green` circle, `ds_on_green` filled phone icon. Dual-SIM: remember the last SIM used per contact; with no default calling SIM, a SIM picker sheet opens. With no SIM only emergency numbers can be called.

### 4.6 In-call screen

- Background: darkened contact photo, or dark gradient from accent when no photo, or dot-grid texture (setting).
- Top: name (`Title2`, white, two lines then ellipsis), number or label (Subhead, white 70%), timer in `DisplayDot`. "Unknown" for hidden numbers.
- Control grid 3×2, 72dp circles, translucent white. One call: **mute · keypad · audio / add call · video (hidden if unsupported) · contacts**. Active state = solid white with dark icon.
- **Audio** is speaker when only speaker and earpiece exist. When a Bluetooth or wired route exists it opens a route picker (earpiece, speaker, Bluetooth device, wired headset) and the icon shows the current route.
- Two calls: grid becomes **swap · merge · hold** plus the same mute/keypad/audio; the held call shows as a small bar at the top. A conference shows a participants row.
- Emergency call: hold and add call are hidden.
- Remote hang-up shows "Call ended" for about 1.5 seconds before closing.
- Bottom: **end call** 72dp `ds_red` circle.
- The screen turns off near the ear (proximity), unless speaker or Bluetooth is active.
- Incoming: name + number label, red decline (left), green accept (right), plus "Remind me" and "Message" small actions (hidden when the device cannot send them). No slide-to-answer. When the phone is in use a heads-up notification appears; when locked, the full-screen call screen shows over the lock screen. Option to hide name and photo on the lock screen.

### 4.7 Settings

- iOS-style inset-grouped settings:
  - **General:** default tab, swipe actions, tab order, contact name format.
  - **Appearance:** theme (system/light/dark), accent (Mono / iOS blue / dynamic / custom), dot-matrix style on/off, AMOLED black, row density.
  - **Sounds:** default ringtone and notification tone, dial pad tones, vibration, haptic strength.
  - **Calls:** block list, speed dial, quick replies, SIM defaults, confirm before swipe-calling.
  - **About:** version, link to GitHub repo, "Based on Fossify. Open source, GPL-3.0" row, licenses row.
- Fossify's custom color pickers (text, background, primary) are removed. They fight the fixed tokens.
- Every option has a default and a "Reset" in its group footer. Full list: [FEATURES.md](FEATURES.md).

## 5. Accessibility

- All text in `sp`; layouts tolerate 200% font scale (headers wrap, rows grow, chrome capped at 1.3×).
- Contrast ≥ 4.5:1 for text and ≥ 3:1 for glyphs and borders, in both modes, measured on the real background, not the nominal one. Checked by a unit test (section 2).
- Color is never the only signal: missed calls also have an icon and label; switches differ by thumb position; selected tab has a filled glyph.
- Swipe actions also reachable via long-press menu and TalkBack custom actions ("Call", "Message").
- Content descriptions on every icon-only button; rows expose name, number label and type as one readable string.
- Focus is visible for keyboard, D-pad and switch access even though ripples are off.
- Reduced motion is honored.

## 6. Out of scope (for now)

- Voicemail tab (Android has no common visual voicemail API).
- Contact posters / custom in-call backgrounds beyond the three in 4.6.
- Call recording.
- Cloud caller ID or spam databases (no internet permission).
- Widgets: planned later, see [FEATURES.md](FEATURES.md).
