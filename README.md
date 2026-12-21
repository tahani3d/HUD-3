# HUD3

Independent Android navigation HUD inspired by the configurable dashboard approach of Navier HUD 3.

## Current foundation

- Native Android/Kotlin project.
- GPS speed and device heading.
- Separate HUD activity that keeps Android system navigation controls available.
- Full-display mirror mode.
- Opt-in accessibility and notification capture for Google Maps, Balad, and Neshan.
- GitHub Actions debug APK build.

## Navigation data limitations

HUD3 does not access private internal APIs of third-party navigation apps. Navigation text is collected only through Android accessibility and notification mechanisms after the user explicitly enables those permissions. Availability and wording vary by app version, device, locale, and visible navigation state. The parser is an initial foundation and must be validated against real Balad and Neshan navigation screens before claiming complete compatibility.

## Build

Run `gradle assembleDebug`. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

Every push to `main` and manual workflow dispatch builds and uploads the debug APK as a GitHub Actions artifact.
