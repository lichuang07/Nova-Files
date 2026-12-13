# Contributing to Nova Files

Thanks for taking the time to help. This project is a fork of
[Strata](https://github.com/CluvexStudio/Strata) and is licensed under the AGPL-3.0, so
anything you contribute stays under the same licence.

## Before you start

- **Bug reports and ideas** go to the issue tracker. Search first — the answer may already be
  there. Use the issue templates; a report without device, Android version and app version is
  hard to act on.
- **Security problems** do not belong in the tracker. Follow [SECURITY.md](SECURITY.md).
- **Large changes** (a new screen, a new file-operation flow, anything touching the native
  layer) are worth discussing in an issue before you write code, so nobody duplicates work.

## Setting up

See [docs/BUILDING.md](docs/BUILDING.md). The short version:

```bash
native/fetch-pdfium.sh
native/build.sh
./gradlew :app:assembleDebug
```

## Code conventions

These follow the existing code; matching them keeps diffs small.

- **Kotlin**: 4-space indent, official Kotlin style, trailing commas in multi-line argument
  lists. Composable functions are `PascalCase`; state holders end in `State`.
- **Compose**: hoist state, keep composables free of I/O, and put blocking work on
  `Dispatchers.IO`. When a value is only read once during composition, prefer
  `rememberUpdatedState` over capturing a stale lambda.
- **Do not import `androidx.compose.foundation.layout.weight`.** Inside `RowScope`/`ColumnScope`
  the modifier is resolved as a member; an explicit import shadows it and breaks compilation.
- **Strings**: every user-visible string goes to `res/values/strings*.xml` and needs a
  Simplified Chinese translation in `res/values-zh-rCN/`. Do not hardcode text in Kotlin.
- **The `dev.cluvex.strata` namespace stays.** It is bound to the JNI symbols of the native
  library. Renaming it breaks PDF rendering, archives and the DEX tools.
- **No new user-visible upstream branding.** The app is Nova Files; see how earlier versions
  handled the Wi-Fi share page, backup file names and the terminal shell name.
- **Settings need a consumer.** A preference that is written but never read is a bug — the
  haptics switch shipped broken for several releases because of exactly that.

## Commits and pull requests

- One topic per commit. Write the message in the imperative mood, optionally prefixed:
  `feat:`, `fix:`, `refactor:`, `docs:`, `chore:`. Explain *why* in the body when the change
  is not obvious.
- Keep the diff reviewable. Reformatting a whole file makes the real change invisible.
- In the pull request, describe what changed, how you tested it, and attach a screenshot or a
  short recording for anything visual. Mention the device and Android version you tested on.
- Bump the version only when preparing a release: `strata.versionName` and
  `strata.versionCode` in `gradle.properties`, plus a `CHANGELOG.md` entry. A normal pull
  request does not touch them.

## Checklist before opening a pull request

- [ ] `./gradlew :app:assembleDebug` succeeds.
- [ ] New text exists in both `values` and `values-zh-rCN`.
- [ ] No build output, keystore, `local.properties` or APK is staged (`.gitignore` covers them).
- [ ] Behaviour changes are reflected in `CHANGELOG.md` under `[Unreleased]`.
- [ ] The change does not rename the namespace or the native library.
