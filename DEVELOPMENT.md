# Private preview developer guide

This Cordova plugin keeps app content out of the system app switcher. It has no
JavaScript API, setting, permission or external dependency. Both platforms
register it with `onload`, so it starts with the app.

## Android

`PrivatePreview` does two things, because the recent apps screen has two sources:

1. **Stored picture.** `Activity.setRecentsScreenshotEnabled(false)` (API 33)
   stops the system from keeping a picture. Older versions do not have this
   method, so the call is guarded.
2. **Live window.** When the user opens recents from inside the app, the system
   shows the running window. The activity stays resumed; only the window focus is
   lost. A window focus listener therefore adds a plain view on top of the decor
   view and removes it when the focus returns.

The cover is not added when `isInMultiWindowMode()` is true. Otherwise the app
would be blank while the user types in the other half of the screen.

`FLAG_SECURE` is not used, because it would also block the user's own screenshots
and screen sharing.

## iOS

iOS has no switch for the picture; the system takes it itself. The plugin opens a
plain window above the app on `UIScene.willDeactivateNotification` and removes it
on `UIScene.didActivateNotification`. A separate window is used because alerts and
an in-app browser do not live in the main view. The keyboard belongs to the system
and can stay above the cover.

## Life cycle

The Android listener belongs to the window and ends with the activity. The iOS
observers are removed in `deinit`. All work runs on the main thread. No content is
read, stored or logged.

## Validation

See [TESTING](docs/TESTING.md) for the host test, the XCTest source and the device
check. An app that installs the plugin must be rebuilt; a web reload cannot add
native code.
