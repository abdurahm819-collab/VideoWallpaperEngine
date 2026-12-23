# Lawnchair integration contract

This repository now contains the first Android service implementation. It is not a complete wallpaper product until the matching Lawnchair host is implemented.

## Service API

- Package: `com.abdurahman.videowallpaperengine`
- Service: `com.abdurahman.videowallpaperengine.VideoPlaybackService`
- AIDL: `com.abdurahman.videowallpaperengine.IVideoWallpaperEngine`

The host binds explicitly and calls:
1. `setVideoUri(uri.toString())` after selecting a video and ensuring the engine can read it.
2. `attachSurface(surface)` when its background surface becomes valid.
3. `setPlaybackEnabled(true)` only while the launcher is visible and video mode is enabled.
4. `setPlaybackEnabled(false)` when the launcher is hidden.
5. `clearSurface()` before releasing or replacing the Surface.

The engine loops the selected item and forces audio volume to zero. It never creates a system-wide overlay or wallpaper window. Lawnchair owns the background view, z-order, touch behavior, and Surface lifecycle.

## URI permissions

The companion app has its own document picker and persists the selected URI permission. During launcher integration, the launcher must pass a URI grant that the engine process can read. Test this after process restart and reboot. Do not add broad storage permissions.

## Service access

The exported Binder service currently checks that the calling UID includes the `app.lawnchair` package namespace. Confirm the fork's final application ID before integration and adjust the allowlist if needed.

## Remaining work

- Integrate the AIDL client and background Surface into the Lawnchair fork.
- Pass URI access safely to this engine package.
- Add service reconnect and Surface lifecycle handling plus a system-wallpaper fallback.
- Build and test both APKs on Android 15, including low-memory and screen-off cases.
