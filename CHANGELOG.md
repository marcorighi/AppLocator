# Changelog

## 0.0.13 (V013)

- Six interface languages: Italian, English, French,
  German, Spanish and Portuguese.
- Automatic language selection and two configurable shortcuts.
- Localized help, privacy information and application menu.
- Extended Unicode search normalization without modifying labels.
- Localized singular/plural forms.
- Improved system bar and secondary text contrast.
- Correct Android-incompatible regular expression flag.
- Additional folder parser and Unicode regression tests.
- Improved scan failure diagnostics.
- Preserve the V012 index format and accessibility consent.
- No advertising, payments, donations, analytics or Internet permission.
- Beta 5 validated on Motorola Moto G57.

## 0.0.12 (V012)

- Replace DUMP-based acquisition with user-initiated accessibility scanning.
- Remove DUMP and PACKAGE_USAGE_STATS permissions; no end-user ADB configuration.
- Scan Home, dock and multi-page folders; store a private persistent index.
- Use observed coordinates for the schematic map and verified page navigation for highlighting.
- Resolve components conservatively by unique label; confirm app launch.
- Keep screen on temporarily during a scan with bounded WAKE_LOCK.
- Beta2 validated on Motorola Moto G57; see VALIDATION-V012.md.

## 0.0.11 (V011) — 2026-12-04

- Updated compile and target SDK to Android API 36.
- Improved system bar and display cutout handling.
- Added explicit accessibility disclosure and consent.
- Updated privacy documentation.
- Passed automated regression and ten functional tests.
- Verified same-host reproducibility of unsigned APK and AAB.
- Preserved the original production signing certificate.
- Published signed APK on GitHub and source archive on Zenodo.
- Version DOI: https://doi.org/10.5281/zenodo.24830614.


## 0.0.10 (V010) — first public source release

- V003: accent-insensitive and fuzzy search.
- V004: schematic home and dock map.
- V005–V006: optional live highlight; shortened duration.
- V007: larger and more spaced icon/name rows.
- V008: launcher icon, auto-refresh on resume, 1667 ms nominal highlight.
- V009: direct highlighting on tap; action menu on long press.
- V010: clear-search X button, preserving filter and layout.
- Publication preparation: bilingual documentation, synthetic regression tests, citation metadata and privacy guidance. Android sources and build configuration remain unchanged from V010.
