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

- **Alert** (confirmations): 270dp minimum width, 28dp radius (follows the two-tab layout reference), centered title (Headline) + message (Footnote), buttons separated by hairlines. Destructive button red, default button semibold. Width grows and buttons stack when text wraps (long labels, 200% font). Content scrolls in landscape.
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

**Layout reference (2026-11-29):** the user supplied two screenshots of a two-tab phone app and asked for this layout. It replaces the earlier iOS-style tabs and large title. Colors, type and icons stay the daystack tokens. Nothing here copies another app's name, icons or artwork.

### 4.1 Structure

A bottom navigation bar with two destinations: **Home** and **Keypad**. The app opens on Home. There is no Favorites tab and no Contacts tab: favourites sit at the top of Home and contacts open from "View contacts" and from search.

- Bar: surface color, 80dp plus bottom inset, hairline on top. Each item is a 24dp icon in a 64×32dp pill indicator with a label below. The selected item has a filled pill (`ds_bg_card_pressed`), a filled glyph and a medium-weight label.
- The bar shows on Home, Contacts and Keypad. Home and Keypad are separate screens with the same bar; switching has no animation so it reads as one tab bar.
- Dial intents (`ACTION_DIAL`, `tel:`) open Keypad with the number filled. The missed-call notification opens Home with the Missed filter.

### 4.2 Home

Top to bottom, all in one scrolling column:

1. **Search pill**: 56dp high, fully rounded, `ds_bg_card`. Menu icon at the start (opens settings, block list, clear history, about), hint "Search contacts". No microphone button until voice search exists.
2. **Filter chips**, one horizontal row: **All · Missed · Contacts · Unknown**. Selected chip is filled, others outlined. Spam chips are not offered because the app has no spam database.
3. **Favourites** section: title with a collapse chevron, a "View contacts" pill button at the end, and a horizontal row of circular avatars (56dp) with the name below. A small phone badge sits on each avatar; tap places a call. Hidden when there are no starred contacts.
4. **Call history** grouped by day: section headers "Today", "Yesterday", "Older". Each call is a rounded card (16dp radius, 2dp gap between cards): avatar, name with repeat count "(2)", a line with call-type icon, label and time ("Mobile · Sat, 7:53 pm"), the SIM name on a third line when dual SIM, and a call button at the end. Missed calls use `ds_red` text plus the missed icon.

Tap a card = open call detail; call button = call back. Long-press = action sheet. Search filters both favourites and history.

**Swipe on a call card.** Swiping right fills the card with green and runs the right action (default Call); swiping left fills it blue and runs the left action (default Text message). The card slides aside past 40% of its width, ticks, runs the action and springs back. Nothing is deleted. Each side can be Call, Text message, WhatsApp, Telegram or nothing (Settings, main screen). Unknown and hidden numbers do not swipe. Cards are 56dp avatar, 16dp vertical padding, 6dp gap.

### 4.3 Contacts

Opened from "View contacts" or search. Same search pill at the top, alphabetical list with a fast-scroll index, contact detail on tap. Back returns to Home.

### 4.4 Keypad

- Top: suggested contacts as rounded cards (avatar, name, label and number, call button), most relevant first; with a typed number they filter to matches.
- A rounded sheet (28dp top radius, `ds_bg_card`) holds the number field, a backspace button that appears only when the field is not empty, and the 3×4 keys.
- Keys are wide pills (28dp radius, `ds_bg_grouped` fill), digit 32sp, letters 11sp. Key 1 shows a voicemail glyph.
- **Call** is a green pill with a phone icon and the word "Call".
- Long-press 0 = "+", long-press 1 = voicemail, 2–9 speed dial. Emergency numbers and service codes are never intercepted.

### 4.5 In-call screen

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

### 4.6 Settings

- Settings are rounded cards on the grouped background: each section has a small secondary-color title above a 16dp-radius card, no full-width rules between rows. Same for About, FAQ and licenses. Sections:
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

**In-call additions.** Controls sit in a grid of four per row: mute, speaker, keypad, record, then hold, add call, note. Status (Dialing, timer, Call ended) is a pill on the card surface with the SIM badge beside it. The timer uses tabular digits. Record turns red with a stop glyph while recording, and records the microphone only (the far side only on speaker); a one-time notice explains this and the consent rules. Note opens a small text dialog, stored per number. A spam call (number marked by the user, or caller verification failed) replaces the avatar with a red shield, colours the name red and shows a red-outlined banner with Block. Unsaved numbers show "Mark as spam" under the status.

In-call control order is set in Settings > Calls > In-call button order: hold a row and drag, OK saves, Reset restores the default. The in-call screen itself never reorders. Hidden controls keep their place in the order.

Swipe release: the fill springs back to the edge with an underdamped spring (damping 0.35, low stiffness) and bounces once or twice before settling. The card itself never moves.

Incoming call: one slide track holds the red decline and green accept circles at its ends and a white knob in the middle. Dragging fills the track from the centre in the target colour (red or green), grows the target circle, fades the other and the labels. Release short of the end springs the knob back (damping 0.5). Reaching an end pops that circle, gives a haptic tick, then runs the action after 130 ms. Two pulse rings expand from the avatar while the phone rings and stop when the call starts.

Call notification: avatar left, bold name and status beside it, then full-width pill buttons below. Ringing shows a red Decline pill, a grey Silence pill (stops the ringer, keeps the call ringing) and a green Accept pill with glyph and label; an active call shows one red Hang up pill. Button colours are fixed (red #D93025, green #1E8E3E, white text) so they read on light and dark shades.
