# Date Widget

A minimal Android 12+ home screen widget that shows today's date, e.g. `Wednesday, December 23`.

- Tap to open the calendar at today
- Per-widget settings: date format (presets or a custom pattern), font, text size, color, alignment
- No permissions, no background work: the date is a `TextClock` that updates itself

## Fonts

Bundled from Google Fonts, all with Latin and Cyrillic: Inter, IBM Plex Sans, Google Sans,
Source Sans, Playfair Display. They are under the SIL Open Font License; the
license texts are in `app/src/main/assets/licenses`.

To add one: put the TTF in `res/font`, copy a `widget_date_<font>` layout pair, and add an entry to
`WidgetFont`, its label to `strings.xml`, and its license to the assets.

## Build

Requires JDK 17+ and the Android SDK.

```sh
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Then long-press the home screen → Widgets → Date Widget. To change settings later, long-press the
widget and choose the settings/reconfigure button (if your launcher supports it), or add it again.

## Nightly builds

Every push builds a signed release APK and attaches it to the workflow run. Pushes to the default
branch also replace the APK in the `nightly` prerelease.

### Release signing

CI needs a signing key, which you create once:

```sh
keytool -genkeypair -keystore release.keystore -storetype PKCS12 -alias date-widget \
  -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Date Widget"
```

Then add two repository secrets under Settings → Secrets and variables → Actions:

- `KEYSTORE_BASE64`: the file as base64 (`base64 -w0 release.keystore`, or in PowerShell
  `[Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\release.keystore")) | Set-Clipboard`)
- `KEYSTORE_PASSWORD`: the password you entered

Back the keystore up and never commit it. If it is lost, new builds can't update installed ones.
