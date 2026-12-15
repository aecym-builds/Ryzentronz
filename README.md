# Ryzentronz

Class timetable app + home-screen widget for II-BHMS (KKC Homoeopathic Medical College & Hospital).

## Features
- **App** (offline WebView): Week grid + Day list timeline, day selector (today highlighted), current class highlighted with a NOW tag. Tapping a day shows that day's timetable.
- **Home-screen widget**: shows the current time (system `TextClock`, always accurate with no wake-ups) and the current class / next class. Leisure and custom messages are widget-only; the widget word refreshes exactly at each class/leisure boundary via a one-shot alarm.
- Teacher-gender gradients: female pink→red, male blue→cyan, clinicals/camp/library/seminar neutral.
- Egg button (🥚) in the app plays a bundled video.

## Schedule
Classes Mon–Sat, 9:30 AM–4:30 PM core hours (see `src/com/example/classtimetable/Schedule.java` — single source of truth). Break 11:30–11:45 AM, lunch 12:45–1:30 PM.

Widget-only custom slots: పాణి పీలో 11:30–11:44 AM and dieting aa?? 12:45–1:28 PM (Mon–Sat).

## Build
Offline build with the local Android SDK (aapt2, javac, d8, zipalign, apksigner) — no Gradle/Maven:

```bash
bash build.sh   # produces Ryzentronz.apk (signed with ./debug.jks, generated once and reused)
```

- minSdk 21 (Android 5.0+), targetSdk 30
- Package: `com.example.classtimetable`
