# Test layout and verification

Paths below are relative to the plugin root.

## Android host test

`tests/native/` runs the shipped Java class against small stand-ins for the
Android and Cordova classes. It needs only a JDK (17 or later):

```sh
mkdir -p build/test
javac -d build/test $(find src/android tests/native -name '*.java')
java -cp build/test PrivatePreviewTests
```

It checks the stored picture setting, one cover per focus loss, its removal, split
screen and Android versions before 13. It does not run Android itself.

## iOS

`tests/ios/` contains an XCTest source. Add it with the plugin source to a Cordova
test host in Xcode and run it on a simulator or device. The source imports the
module `NativeCryptoPlugins`; use the name of your own module there. The test is
skipped when the host has no window scene; a skipped test is not a pass.

## Device check

Use synthetic data only.

1. Open a page with visible content.
2. Open the app switcher from inside the app. No content may be visible.
3. Go to the home screen and open the app switcher again. No content may be
   visible.
4. Return to the app. The page must be visible and usable.
5. Take a screenshot inside the app. It must still work.
6. Android: open the app in split screen and tap the other app. The page must stay
   readable.

Host tests and compilation are not proof of device behavior. Report the platform,
version and device or emulator for each result.
