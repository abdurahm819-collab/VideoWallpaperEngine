# VideoWallpaperEngine

A companion Android app and playback service for launcher-rendered video backgrounds.

The project is designed to work with the [Lawnchair fork](https://github.com/abdurahm819-collab/Lawnchair). The companion manages video selection and decoding; Lawnchair owns the visible background view and supplies its rendering Surface.

## Architecture

- **Lawnchair (host):** creates and positions a background Surface below icons, widgets, folders, and touch targets. It controls launcher visibility, touch handling, and fallback to the normal system wallpaper.
- **VideoWallpaperEngine (companion):** provides a document picker and a Binder/AIDL service that renders a selected video into the Surface supplied by Lawnchair.
- **Communication:** Android Binder IPC. Lawnchair controls the playback and Surface lifecycle.

The companion does not create a system-wide overlay or attempt to put one app window behind another.

## Current implementation

- Android application scaffold (Kotlin, Android Gradle Plugin).
- SAF video picker with persisted URI access.
- Media3/ExoPlayer playback service.
- AIDL methods for attaching/clearing the host Surface, setting the selected video URI, and enabling/disabling playback.
- Muted looping playback; playback is paused unless Lawnchair enables it and a valid Surface is attached.
- GitHub Actions workflow builds and uploads a debug APK artifact.

## Current limitations

**This is an early engine build, not yet a working home-screen wallpaper.** The matching Lawnchair branch still needs to bind to the service, create the background Surface, and manage its lifecycle. URI access across the two packages also needs end-to-end validation on a device. The current CI build has not yet been confirmed successful.

No broad storage permission is requested. Video mode must remain opt-in, and Lawnchair must fall back to the system wallpaper if the engine is unavailable or decoding fails.

## Build

Pushes to `main` and manual workflow runs trigger the **Android APK** GitHub Actions workflow. The workflow uploads `app-debug.apk` as an artifact when the build succeeds.

## Related project

- [Lawnchair fork](https://github.com/abdurahm819-collab/Lawnchair) — launcher-side Surface and lifecycle integration.
