# Contributing to cordova-plugin-private-preview

Contributions to this standalone Cordova plugin are welcome: bug reports,
documentation improvements, focused fixes and reproducible platform tests.

## Before you start

Read [the README](README.md), [behavior and limits](docs/API.md),
[development guide](DEVELOPMENT.md) and [test setup](docs/TESTING.md). Discuss
behavior changes, new platforms and new dependencies in an issue before
implementation. Small fixes can be proposed directly as a pull request.

Report vulnerabilities through [SECURITY.md](SECURITY.md), not a public bug
report containing exploit details.

## Bug reports

Include the plugin version or commit, Cordova/platform versions, OS and device or
emulator, reproduction steps, expected behavior and actual behavior. Use a minimal
test host and synthetic data; screenshots must not show private content.

## Local development

1. Fork and clone the plugin repository, then create a focused branch.
2. Use Linux or macOS for Android/host development and macOS with Xcode for iOS.
3. Install your local checkout in a disposable Cordova test host. From that
   host's root, for example:

   ```sh
   cordova plugin add /absolute/path/to/cordova-plugin-private-preview
   ```

4. Refresh the installed plugin copy after source changes and rebuild the affected
   platform. Confirm the test host is using your edited source.

Keep generated platforms, node_modules, build outputs, logs and local credentials
out of pull requests.

## Implementation conventions

- Keep the plugin free of settings and JavaScript unless a need has been agreed.
- Keep plugin.xml synchronized with source changes.
- Do not block screenshots, and do not read, store or log app content.
- Keep the Android split-screen exception and the iOS scene handling covered by
  tests.
- Follow the surrounding native style. Write comments in English and explain why,
  not what.
- Wrap Markdown prose at 80 columns.

## Validation and pull requests

Run the checks described in [TESTING](docs/TESTING.md) and add regression coverage
for behavior changes. In your pull request, include:

- The problem, reproduction and resulting behavior.
- Tests actually run, exact commands, platform details and results.
- Tests not run or skipped, with the reason.
- Updated documentation when the behavior changes.

Distinguish host tests, compilation, emulator/simulator execution and physical
hardware results. Contributions that cannot run both platforms should state that
limitation so maintainers can arrange the remaining checks.

Maintainers handle merge, versioning and publication. Preserve the
[MIT license](LICENSE) and contribute only material you have the right to submit.
