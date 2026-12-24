# Behavior and limits

The plugin has no JavaScript module, action, setting or permission. plugin.xml
registers it with `onload`, so Cordova creates it when the app starts.

## Android

- Android 13 (API 33) and later: the system stores no picture of the app for the
  recent apps screen.
- All supported versions: a plain view in the theme's `colorBackground` covers the
  window while it has no focus. This is needed because recents opened from inside
  the app shows the live window, not a stored picture.
- In split screen the cover is not used, so the app stays readable while the user
  types in the other app.

## iOS

A plain window covers the app from `UIScene.willDeactivateNotification` until
`UIScene.didActivateNotification`. The app must use the scene life cycle, as
cordova-ios 8 does.

## What the user notices

The app is also covered while a system surface has the focus: notification shade,
Control Center, permission dialogs, an incoming call. On Android this includes
native dialogs that other plugins open.

## Limits

- Screenshots and screen recording are not blocked.
- The app is not locked; whoever opens it sees its last page.
- Android: the cover is drawn after the focus is lost. When recents opens from inside
  the app, the page can stay visible for the first frames of the opening animation
  (about 60 ms on an Android 17 emulator).
- The system keyboard can stay visible above the cover on iOS.
- In Android split screen the live window stays visible in recents.

[Developer guide](../DEVELOPMENT.md) · [Security policy](../SECURITY.md) ·
[README](../README.md)
