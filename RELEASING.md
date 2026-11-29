# Releasing

Releases are built from a `v*` tag by [release.yml](.github/workflows/release.yml).

## One-time: signing key

The release key is created once and never committed. The same key must sign every release, or phones refuse the update.

```sh
keytool -genkeypair -keystore daystack-release.jks -storetype PKCS12 -alias daystack \
  -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=daystack"
base64 -w0 daystack-release.jks | gh secret set SIGNING_STORE_BASE64 -R n1th1n-19/phone
printf '%s' daystack | gh secret set SIGNING_KEY_ALIAS -R n1th1n-19/phone
gh secret set SIGNING_STORE_PASSWORD -R n1th1n-19/phone    # paste the store password
gh secret set SIGNING_KEY_PASSWORD -R n1th1n-19/phone      # same value for a PKCS12 store
```

Back the `.jks` file and its password up somewhere private. Without the secrets the workflow still runs and keeps an unsigned APK as an artifact.

## Release history

- **0.1.0**: built and signed on the maintainer's machine with the key above, then published with `gh release create`. The workflow was run without secrets, so it kept an unsigned APK as an artifact. Set the secrets once to let CI sign and publish.
- **0.2.0**: same flow as 0.1.0 (signed locally, published with `gh release create`).
- **0.2.1**: hotfix for the black screen in 0.2.0, same flow.
- **0.2.2**: swipe overlay instead of a sliding card.
- **0.3.0**: rearrangeable in-call buttons, spring swipe, new incoming call screen.
- **0.3.1**: call notification redesign with a Silence button.

## Each release

1. Set `VERSION_NAME` and `VERSION_CODE` in `gradle.properties` (the code must go up every release).
2. Write `release-notes/vX.Y.Z.md`.
3. Update `COMMONS_REF` to the commons commit to build against, and tag commons with the same version.
4. `git tag vX.Y.Z && git push origin vX.Y.Z`.

## GPL

Anyone who receives the APK is entitled to the source. Phone and commons are public; `COMMONS_REF` pins the exact commons commit, so the tag plus that commit reproduce the release.

## Checks before tagging

- `./gradlew assembleRelease` builds (R8 and resource shrinking are on).
- The release APK was exercised on an emulator (the AI testers can do this with a throwaway key).
- `grep -rIin fossify . --exclude-dir=.git --exclude-dir=build --exclude-dir=.gradle --exclude-dir=tools --exclude='*.md'` prints only the allowed credit lines.
- `aapt2 dump permissions` shows no `INTERNET`.
