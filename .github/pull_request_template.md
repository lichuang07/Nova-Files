## What and why

<!-- What user-visible problem does this solve? Link the issue if there is one. -->

## How

<!-- The approach, and anything a reviewer should look at first. -->

## Testing

- Device / Android version:
- Build: `assembleDebug` / installed from CI
- Steps I tried:

## Screenshots

<!-- For anything visual, a before/after pair or a short recording. Delete this section if not applicable. -->

## Checklist

- [ ] `./gradlew :app:assembleDebug` succeeds (or `:app:compileDebugKotlin` for a Kotlin-only change).
- [ ] New user-visible text is in both `values` and `values-zh-rCN`.
- [ ] No build output, keystore, `local.properties` or APK is included.
- [ ] `CHANGELOG.md` has an entry under `[Unreleased]` for behaviour changes.
- [ ] The namespace, native library name and vault keys are untouched.
