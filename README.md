# HUD3

Native Android navigation HUD.

## Behavior
- The HUD is shown only inside the app's own HudActivity.
- No overlay windows are created over the launcher, maps, or other apps.
- Navigation text is collected through Android Accessibility and notification access after the user enables them.
- GPS speed and device heading are available in the app.
- Mirror mode and automatic screen rotation are supported.

## Limitations
Third-party navigation apps do not expose private navigation APIs to HUD3. Data availability depends on the text and notifications each app exposes through Android. Real-device validation is required for Balad and Neshan.

## Build
GitHub Actions creates a versioned debug APK for each push.