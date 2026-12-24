# Test layout and verification

Paths below are relative to the plugin root.

## JavaScript registration test

With Node.js and Mocha available in your development toolchain, run from the
plugin root:

```sh
pnpm exec mocha --no-config tests/js/registration.test.js
```

It checks that plugin.xml, package.json and the native sources name the same
classes, and that both platforms start the plugin with the app.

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

## Android instrumentation test

`tests/android/` looks at the real screen. It fills the app with a marker color and
takes screenshots. The marker must be gone within one second and stay away in recents
opened from the app or from the home screen, and behind the notification shade. The
content must return afterwards. It also checks the size and removal of the cover.

Add the folder to the `androidTest` source set of a Cordova test host that has the
AndroidX test runner and JUnit. The test opens recents and restarts the app, so the
device must be unlocked and not in use. It does not cover split screen.

The start page of the app must load and hide its splash screen, because the window has
no focus before that. If the app loads its page from a development server, start that
server first.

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
