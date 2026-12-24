# cordova-plugin-private-preview

Hides the content of your app in the system app switcher (recent apps).

## Installation

Install from the TransferChain GitHub repository:

```sh
cordova plugin add https://github.com/TransferChain/cordova-plugin-private-preview
```

This package targets Android and iOS. There is nothing to call: the protection
starts with the app and has no JavaScript API or setting. This document does not
imply an npm release is available.

## What it does

- **Android:** turns off the stored recents picture (Android 13 and later) and
  covers the window while it has no focus. The cover is not used in split screen.
- **iOS:** covers the app with a plain window while its scene is inactive.

The app is also covered while a system surface is in front of it, for example the
notification shade, Control Center or a system dialog.

The plugin does not block screenshots or screen recording, and it does not lock
the app. See [behavior and limits](docs/API.md).

## Validation status

- Android: the native host test passes. On an Android 17 (API 37) emulator, on
  2026-12-24, the instrumentation test passed and the app card was blank in recents
  opened by key, by gesture and from the home screen; the page returned with the app
  and stayed readable in split screen. Physical devices and older Android versions
  have not been tested.
- iOS: an XCTest source is available, but macOS/Xcode execution has not yet been
  completed; verified iOS behavior is not claimed.

## Documentation

- [Behavior and limits](docs/API.md)
- [Tests and verification](docs/TESTING.md)
- [Native implementation guide](DEVELOPMENT.md)

## Contributing

Read the [contribution guidelines](CONTRIBUTING.md) for development setup,
coding conventions, regression tests and pull request expectations.

## Security

Read [SECURITY.md](SECURITY.md) to report a vulnerability. Never include
production credentials or secret values in reports, screenshots or logs.

## License

[MIT](LICENSE), TransferChain AG.
