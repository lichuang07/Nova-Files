# Changelog

All notable changes to Nova Files are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/spec/v2.0.0.html): the version code is
`major * 10000 + minor * 100 + patch`, so `6.16.0` is `61600`.

## [Unreleased]

Nothing yet.

## [6.16.1] — 2026-12-13

### Added

- Settings → About now has a **Links** group with a GitHub entry that opens
  <https://github.com/lichuang07/Nova-Files> in the browser.

### Changed

- Maintenance: Kotlin 2.5.0, kotlinx-serialization 1.13.0, markdown-renderer 0.46.0,
  memchr 2.8.4, and md-5 / sha1 / sha2 0.11. The md-5 / sha1 / sha2 bumps had to land
  together: they share the `digest` trait, and digest 0.11 no longer implements
  `std::io::Write` for hashers, so `digest_file` feeds the buffer by hand. Checksums are
  byte-for-byte identical to the previous implementation.
- CI now also runs `:app:checkDebugAarMetadata`, so a dependency that demands a newer AGP
  or compileSdk fails the pull request instead of the release build.

### Reverted

- The androidx batch (composeBom 2026.12, material3 1.6.0-alpha02, biometric 1.4,
  fragment 1.9.1, appcompat 1.8, datastore 1.3) needs AGP 9.4 and compileSdk 37.2.
  Revisit it together with a build-tools upgrade.

### Notes

- Apart from the About link, no user-facing behaviour changes: the rest of this build exists
  so the published APK matches the current source tree after the dependency work above.

## [6.16.0] — 2026-12-13

### Removed

- Dual-pane browsing, entirely. The setting, the second pane, the cross-pane
  "copy/move to the other pane" buttons, "swap panes" and the "refresh both panes"
  menu entry are gone; the browser is single-pane again. Saved action layouts that
  still mention the removed actions decode without errors and simply skip them.
- Clipboard-only selection actions ("copy to clipboard" / "cut to clipboard") are no
  longer listed separately — in a single pane, Copy and Move already write the clipboard.

### Changed

- Neighbour-tab preview now appears only on wide screens (`screenWidthDp >= 600`).
  On phones a swipe moves the current tab over a plain background instead of showing a
  sliver of unreadable neighbour content. The neighbour stays composed, so it becomes
  the current tab without rebuilding the list.
- Russian and Persian settings wording now matches the app: the bottom bar is called
  "paste bar" («Панель вставки» / «نوار چسباندن»), the section is "buttons and menus",
  and the note explains that the bar only appears after copying or cutting files.

### Fixed

- The top-bar menu said "Refresh both panes" in a single-pane app; it now says "Refresh".

## [6.15.0] — 2026-12-13

### Added

- `Haptics` is now a real global switch: turning off "haptics" in Appearance actually
  silences drag, snap and long-press feedback. Before, the preference was stored but
  never read.

### Changed

- Settings wording matches the current interface: "Toolbar and menus" became
  "Buttons and menus", and the "bottom bar" tab is now "paste bar", with a note that the
  bar appears only after copying or cutting files.

### Removed

- About 60 unused strings left behind by the removed donation page and the old drawer
  "places" section.

## [6.14.1] — 2026-12-13

### Changed

- Dropped the migration from the old `.strata/recycle` folder. The recycle bin lives at
  `.nova/recycle` only; no compatibility code remains.

## [6.14.0] — 2026-12-13

### Changed

- Removed every remaining user-visible occurrence of the upstream name: the Wi-Fi share
  page title, the example file name in the appearance preview, settings backup file names
  and format, the default FTP user name, the Termux shell name, and the recycle bin folder.

### Compatibility

- Settings backups in the old `strata-settings` format are still accepted, and old backup
  files are still listed on the restore screen.

## [6.13.0] — 2026-12-13

### Fixed

- Opening the drawer on the home tab and dragging back could leave the pager stuck between
  two tabs. A gesture now commits to either the drawer or the pager on its first movement,
  and both end paths snap the content back.
- Starting a drag while the drawer's snap animation was still running fought over the
  progress value; gesture input now always wins.

## [6.12.0] — 2026-12-13

### Fixed

- Tabs flashed when swiping between them. Three causes: the home screen restarted its
  fade-in from fully transparent on every composition, the active tab id arrived one frame
  behind the pane data, and neighbouring tabs were only composed once a drag began.

### Changed

- The tab area is now three resident pages (home plus the current tab and its neighbours)
  positioned with `graphicsLayer`, instead of swapping content by key. Switching a tab
  changes parameters only, so lists, thumbnails and scroll positions survive.
- Sub-screens (settings, viewers, APK details) render in a layer above the tabs, leaving
  the tabs alive underneath.
- Volume enumeration moved to `Dispatchers.IO`; it used to block the first frame.

## [6.11.0] — 2026-12-13

### Added

- Drag between tabs with both pages following the finger, including a read-only preview of
  the neighbour and a shared scroll memory per tab.

## [6.0.0] – [6.10.0] — 2026-12

Internal iterations that shaped the current interface. Highlights:

- Office document preview (`.docx`, `.xlsx`, `.pptx`) via Docxion, which required Kotlin 2.4.0.
- Removable volumes (USB drives, SD cards) get their own tab and their own card on the home
  screen; the internal storage card routes to the analyser or the file browser depending on
  where it is tapped.
- Home screen reads a cache first and refreshes in the background; the whole-device category
  counts replace the old per-folder shortcut filters.
- Fixed storage size being multiplied by the block size, which pushed the home screen into
  petabytes.
- Replaced the wavy indeterminate indicators with standard progress indicators, removed the
  donation page, and reworked motion timings.

## [5.0.0] – [5.9.0] — 2026-11

Interface rebuild on top of Strata:

- One global tab bar shared by the home screen and the file browser; the home screen became a
  peer tab on the far left.
- ViewPager-style horizontal switching bound to the whole content area, plus a drag-following
  drawer on the home tab.
- The top bar collapsed into a single row (menu, tabs, search, more), with a one-line path
  breadcrumb, grid as the default view, and a long-press menu that opens immediately.
- The bottom bar became contextual: it appears only when something is selected or the
  clipboard holds files.
- Recycle bin, batch rename, archive creation and a customisable action layout were kept and
  re-grouped.

## [4.0.0] — 2026-11

Full visual rework: light theme with a blue/teal palette, softer corners, static storage
gauge, flat empty-state art, and a one-time appearance migration for existing installs.

## [2.0.0] – [3.0.0] — 2026-10

- v3.0 restored the classic ES/RS interaction model: drawer navigation, path breadcrumbs,
  multiple tabs, list/grid switching and a contextual bottom bar.
- v2.x flattened the "nebula" look into solid surfaces and enlarged list rows.

## [1.0.0] — 2026-10

First build: a rebranded Strata with an independent package name (`com.nova.files`), a new
icon and name, intended as a cleaner alternative to ad-supported file managers.

[Unreleased]: ../../compare/v6.16.0...HEAD
[6.16.0]: ../../compare/v6.15.0...v6.16.0
[6.15.0]: ../../compare/v6.14.1...v6.15.0
[6.14.1]: ../../compare/v6.14.0...v6.14.1
[6.14.0]: ../../compare/v6.13.0...v6.14.0
[6.13.0]: ../../compare/v6.12.0...v6.13.0
[6.12.0]: ../../compare/v6.11.0...v6.12.0
[6.11.0]: ../../compare/v6.10.0...v6.11.0
