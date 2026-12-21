# HUD3

Independent Android navigation HUD inspired by the configurable dashboard approach of Navier HUD 3.

## Current foundation

- Native Android/Kotlin project.
- GPS speed and device heading.
- Separate HUD activity with Android system navigation controls preserved.
- Optional transparent floating HUD panel over the active map app.
- Full-display mirror mode.
- Persian and English text layout support.
- User-enabled accessibility and notification capture for Google Maps, Balad, and Neshan.
- GitHub Actions debug APK build.

## First-time setup

1. Grant location permission.
2. Allow the floating HUD display permission if you want the panel over the map.
3. Enable HUD3 under Android Accessibility settings.
4. Optionally enable notification access for map navigation alerts.
5. Open Balad, Neshan, or Google Maps and start navigation.

The floating panel is hosted by the enabled accessibility service so the map app can remain in the foreground while HUD3 reads its visible navigation elements.

## Navigation data limitations

HUD3 does not access private internal APIs of third-party navigation apps. Navigation text is collected only through Android accessibility and notification mechanisms after the user explicitly enables those permissions. Availability and wording vary by app version, device, locale, and visible navigation state. The current parser is an initial implementation and must be validated against real Balad and Neshan navigation screens before claiming complete compatibility.

## Build

GitHub Actions builds a debug APK on pushes to `main` and supports manual workflow dispatch. The artifact is named `HUD3-debug-apk`.
