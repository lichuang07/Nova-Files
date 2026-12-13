# Security Policy

## Supported versions

Only the latest release receives security fixes. If you are on an older build, please update
before reporting — the problem may already be gone.

| Version | Supported |
|---|---|
| 6.16.x | Yes |
| Older | No |

## Reporting a vulnerability

Please **do not** open a public issue for a security problem.

Use either of these private channels:

1. GitHub's [private vulnerability reporting](../../security/advisories/new) for this
   repository, or
2. Email **glichuang07@gmail.com** with `Nova Files security` in the subject.

A useful report includes:

- The version and version code (**Settings → About**).
- Device model and Android version.
- What an attacker gains, and the preconditions (a malicious archive? a crafted APK? a
  network service on a shared Wi-Fi?).
- Reproduction steps, and a proof-of-concept file if one is needed.
- Whether the issue also affects upstream [Strata](https://github.com/CluvexStudio/Strata).

Please give us a reasonable window to fix the problem before publishing details. We will
acknowledge the report, keep you informed of progress, and credit you in the release notes
unless you prefer otherwise.

## Scope

In scope:

- The app itself: file operations, archive handling, APK parsing and signing, the vault and
  app lock, network storage clients, the Wi-Fi sharing servers.
- The native Rust library and its JNI boundary.
- Anything that lets a file, an archive, an APK or a network peer escape the intended
  permissions of the app.

Out of scope:

- Attacks that require root, Shizuku, an unlocked bootloader or a modified system.
- Denial of service caused by deliberately enormous files on a device with no free space.
- Issues in third-party libraries that have no exploitable path through the app — report those
  upstream, but do tell us so we can bump the dependency.
- Social engineering, and physical access to an unlocked device.

## What the app does with your data

Nova Files has no analytics, no crash reporting and no accounts. Network features (FTP, SFTP,
SMB, WebDAV, Wi-Fi sharing) connect only to servers you configure or start yourself. Credentials
and vault keys are stored on the device, encrypted where the platform allows it.
