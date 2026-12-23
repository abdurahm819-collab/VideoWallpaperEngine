# VideoWallpaperEngine

A companion Android app/service for launcher-rendered video backgrounds.

The project is designed to work with the [Lawnchair](https://github.com/abdurahm819-collab/Lawnchair) fork. It handles video selection and playback while Lawnchair owns the on-screen background view.

## Intended architecture

- **Lawnchair (host):** creates and positions a rendering surface behind icons and widgets. It remains responsible for touch handling, launcher layout, and showing the normal system wallpaper when video mode is disabled.
- **VideoWallpaperEngine (companion):** manages the selected video and playback. It exposes a small Binder/AIDL interface to the launcher and renders decoded frames into a Surface supplied by Lawnchair.
- **Communication:** Android Binder IPC. The launcher controls when playback starts, pauses, and releases its rendering surface.

This avoids trying to place one app's Android window behind another app's window. The companion does not create a system-wide overlay.

## Requirements and constraints

- Video is muted by default; no audio focus is requested.
- Playback is limited to the launcher being visible.
- The feature is opt-in and disabled until the user selects a video.
- Use Android's Storage Access Framework rather than broad storage permissions.
- On playback or decoding failure, Lawnchair should fall back to the normal system wallpaper.
- The rendering surface must remain below launcher icons, widgets, folders, and touch targets.

## Development status

**Planning / repository bootstrap.** No Android application code or working playback implementation has been added yet.

Planned milestones:

1. Define the Binder/AIDL contract and URI permission flow.
2. Create the Android companion service and video picker.
3. Implement muted, looping playback into a host-provided Surface.
4. Add the matching background surface and lifecycle integration to Lawnchair.
5. Test on real devices, including Android 15 and low-memory hardware.

## Related project

- [Lawnchair fork](https://github.com/abdurahm819-collab/Lawnchair) — launcher-side integration.
