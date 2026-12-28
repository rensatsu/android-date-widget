# Date Widget

A minimal Android 12+ home screen widget that shows today's date, e.g. `Wednesday, December 23`.

- Tap to open the calendar at today
- Per-widget settings: date format (presets or a custom pattern), font, text size, color, alignment
- No permissions. With a system font the date is a `TextClock` that updates itself; with a bundled
  font it is an image, redrawn once a day (within about 10 minutes after midnight)

## Fonts

Bundled from Google Fonts, all with Latin and Cyrillic: IBM Plex Sans, Google Sans,
Source Sans, Jost, Nunito Sans. They are under the SIL Open Font License; the
license texts are in `app/src/main/assets/licenses`.

"System casual" uses Android's built-in `casual` family (Coming Soon on stock Android), which has no
Cyrillic: those letters fall back to the default font.

Launchers can't load fonts from another app, so the widget draws these into an image. Custom patterns
that include a time are limited to the system fonts, because the image can't tick.

To add one: put the TTF in `res/font`, and add an entry to `WidgetFont`, its label to `strings.xml`,
and its license to the assets. If a variable font does not default to weight 400, wrap it in a font
family XML like `nunito_sans.xml`.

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
branch also replace the APK in the `nightly` prerelease and publish it to
[Tansu](https://tansu.rensatsu.com/apps/android-date-widget).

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

## License

[MIT](LICENSE), except the bundled fonts, which are under the SIL Open Font License (see [Fonts](#fonts)).
