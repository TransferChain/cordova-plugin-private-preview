# Security policy

## Reporting a vulnerability

Do not post credentials, private data or exploitable details in a public issue.
Use the repository's private security advisory reporting when enabled. If no
private channel is configured, ask the maintainers for one without including
vulnerability details. A dedicated security contact and response SLA have not yet
been declared.

Include the plugin version, operating system, device or emulator, a minimal
synthetic reproduction, expected and actual behavior, and impact. Screenshots of
the app switcher must show synthetic data only.

## Scope and expectations

Relevant issues include app content that stays visible in the app switcher, a
cover that appears too late or is removed too early, and a cover that blocks the
app after it becomes active again.

The plugin reduces what other people can see on the device. It is not an access
control: it does not lock the app, block screenshots or protect against a
compromised device. See [behavior and limits](docs/API.md#limits).

Only tested platform/version combinations should be advertised as verified. There
is no declared long-term support matrix or guaranteed response time. Before
release, maintainers must run the relevant platform tests and configure a private
vulnerability reporting channel.
