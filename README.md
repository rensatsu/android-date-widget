# Date Widget

A minimal Android 12+ home screen widget that shows today's date, e.g. `Wednesday, December 23`.

- Tap to open the calendar at today
- Per-widget settings: date format (presets or a custom pattern), text size, color, alignment
- No permissions, no background work: the date is a `TextClock` that updates itself

## Build

Requires JDK 17+ and the Android SDK.

```sh
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Then long-press the home screen → Widgets → Date Widget. To change settings later, long-press the
widget and choose the settings/reconfigure button (if your launcher supports it), or add it again.
