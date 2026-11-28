# Testing

Three layers: unit tests for logic, AI testers on emulators for flows and layout, a real phone for what emulators cannot do.

## 1. Unit tests and lint (local, every change)

```sh
./gradlew test lint
```

JVM tests cover: recents grouping, number normalization, swipe threshold and edge dead zone, date labels, sound reconcile rules, T9 matching, and **token contrast** (every text/background pair in [DESIGN.md](DESIGN.md) must reach 4.5:1, glyphs 3:1).

## 2. AI testers: mobile-agent-testers

Tool: [pierridotite/mobile-agent-testers](https://github.com/pierridotite/mobile-agent-testers) (MIT). A GitHub Actions workflow that starts Android emulators, one Claude agent per "persona" (language, font size, dark mode, RTL, tablet, reduced motion...), and returns reports with screenshots. iOS is not used.

### One-time setup

1. JDK 21 and Android SDK on this machine (see CLAUDE.md "Build and test"). Env: `JAVA_HOME`, `ANDROID_HOME=~/Android/Sdk`, `platform-tools` and `cmdline-tools/latest/bin` on `PATH`.
2. Create the testers repo from the template. It must be **public** so GitHub's runners are free:
   ```sh
   gh repo create n1th1n-19/phone-testers --public --template pierridotite/mobile-agent-testers --clone
   cd phone-testers && ./setup.sh
   ```
   `setup.sh` makes a key pair in `~/.mobile-agent-testers/` (private key stays here), sets `ARTIFACT_PASSPHRASE`, and asks for a Claude token (`claude setup-token`) or API key. Paste it yourself; it is stored as a repo secret.
3. Optional Claude Code plugin: `/plugin marketplace add pierridotite/mobile-agent-testers`, then `/plugin install mobile-agent-testers@mobile-agent-testers`.
4. Smoke test on the tool's demo app: `gh workflow run agent-testers.yml -f ios_personas=none -f android_personas=anna,malik`, then `bash scripts/collect.sh <run id>` and read `runs/<id>/SUMMARY.md`.

### Running it on Phone

Phone builds against `../commons`, so the build command clones commons next to it at a pinned tag. Exact command is filled in at the first build (ROADMAP P0):

```sh
gh workflow run agent-testers.yml \
  -f source_repo=n1th1n-19/phone -f app_id=org.daystack.phone.debug \
  -f android_personas=anna,layla,malik -f ios_personas=none \
  -f brief=briefs/phone-recents.md \
  -f android_build='<clone commons; ./gradlew assembleDebug>' -f apk_path='<path to apk>'
bash scripts/collect.sh <run id>
```

The debug build's applicationId is `org.daystack.phone.debug`, so pass that as `app_id`.

### Briefs (kept in the testers repo, `briefs/`)

`phone-keypad.md`, `phone-recents.md`, `phone-swipe.md`, `phone-contacts-sounds.md`, `phone-incall.md`, `phone-rtl-font.md`. Each starts with the same preparation, using **fake data only** (screenshots go to the model provider):

```sh
adb shell pm grant org.daystack.phone android.permission.READ_CONTACTS   # and the other runtime permissions
adb shell cmd role add-role-holder android.app.role.DIALER org.daystack.phone
# seed fake contacts and call log with `adb shell content insert`
adb emu gsm call 5551234        # incoming call;  adb emu gsm cancel 5551234 to end
```

### Persona map

| Persona | Checks |
|---------|--------|
| `anna` (font 1.3) | Large text, clipping |
| `malik` (dark) | Dark mode, fast tapping |
| `layla` (Arabic, RTL) | Mirroring, swipe sides, number direction |
| 200% font persona | Keypad, tab bar, alerts at largest size |
| tablet persona | Two-pane, max width |
| reduced motion, high contrast | No springs, contrast |

Use English-language personas until translations exist; language personas will report untranslated strings.

### Cost and flakiness

About $0.15–0.55 per phone. Use the cheaper model for sweeps, the stronger one for flow briefs, and keep routine runs to about 6 phones. An agent run is not deterministic: re-run once, keep what reproduces, then turn it into a unit test or a replay trace (`replay_path`, `replay_traces`) so it is checked for free next time.

## 3. Real phone (what emulators cannot do)

Set as default phone app (role `ROLE_DIALER`). Install with `adb install -r <apk>`.

- [ ] Real outgoing and incoming calls, call waiting, add call, merge, hold
- [ ] Screen turns off at the ear, back on away from it
- [ ] Bluetooth and wired headset: route picker, connect/disconnect mid-call
- [ ] Full-screen incoming call on a locked phone; heads-up when in use
- [ ] Custom ringtone for a contact and for a group is audible; silent mode and Do Not Disturb still win
- [ ] Dual SIM picker and per-contact SIM memory
- [ ] Voicemail long-press with and without a number set
- [ ] Emergency number is never intercepted (use a test number the carrier supports, or inspect the dial intent)
- [ ] Cold start under ~1s; contacts list smooth with 1000+ contacts

Manual fallback:

```sh
adb shell am start -n org.daystack.phone.debug/org.daystack.phone.activities.MainActivity
adb exec-out screencap -p > shot.png
adb shell input swipe 200 800 800 800 300    # inside a row, away from screen edges
adb logcat -s AndroidRuntime
```

## 4. Checklist

### Rebrand
- [ ] Launcher shows "Phone" with daystack icon
- [ ] About shows daystack name, repo link, Fossify credit row, Licenses row
- [ ] No "Fossify" text anywhere in the UI (all tabs, settings, dialogs)
- [ ] Installs alongside stock Fossify Phone without conflict
- [ ] Scoped grep from CLAUDE.md prints nothing; merged manifest has no INTERNET

### Navigation
- [ ] Cold start opens on Home (call history)
- [ ] Dial intents open Keypad with the number; missed-call notification opens Home with the Missed chip
- [ ] Home and Keypad switch with no animation; selected pill and bold label correct; re-tap Home scrolls to top
- [ ] View contacts opens the contact list; Back returns to Home
- [ ] Filter chips All, Missed, Contacts, Unknown change the list; favourites row shows starred contacts
- [ ] Large header collapses on scroll, expands at top; short lists stay expanded
- [ ] System back and predictive back behave

### Keypad
- [ ] Digits, `*`, `#`, long-press 0 → `+`, long-press 2–9 speed dial
- [ ] Backspace + long-press clear; number direction stays left to right in RTL
- [ ] Smart dial suggestion appears
- [ ] Green button places call (single SIM and dual SIM picker)
- [ ] Service code with `#` is sent intact

### Recents / Contacts / Favorites
- [ ] Swipe right → call; swipe left → SMS app opens with number
- [ ] Short swipe → springs back; swipe from the screen edge does Back, not a swipe action
- [ ] Rows without number don't swipe; multi-number contact without default shows picker
- [ ] Setting off → swipe disabled; "Ask before calling" shows alert
- [ ] Edit mode: delete, reorder (Favorites), Clear all with confirmation; swipe off in Edit
- [ ] All / Missed filter; grouped "(3)" rows; ⓘ opens call detail
- [ ] Empty and permission-denied states for each list

### Sounds
- [ ] Contact tone, group tone, precedence label, removal from group restores old tone
- [ ] Deleted tone file → "Tone unavailable", falls back
- [ ] Missed-call notification uses the tone's channel

### Calls
- [ ] Outgoing: timer, mute, audio route, keypad DTMF, end
- [ ] Incoming: accept, decline, message reply, Remind me
- [ ] Call waiting: swap / merge / hold; remote hangup shows "Call ended"

### Appearance
- [ ] Light and dark; Mono, blue and dynamic accents
- [ ] Dynamic color on: accent follows wallpaper and text stays ≥ 4.5:1
- [ ] Dot-matrix style off → Inter everywhere
- [ ] 200% font size: nothing clipped; chrome capped at 1.3×
- [ ] RTL mirrored; reduced motion has no springs
- [ ] TalkBack: swipe actions available as custom actions; sheet grabber expands

### Performance
- [ ] Cold start under ~1s on a mid phone
- [ ] Contacts list scrolls smoothly with 1000+ contacts
