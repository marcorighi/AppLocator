# AppLocator

[![DOI](https://zenodo.org/badge/DOI/10.5281/zenodo.24689799.svg)](https://doi.org/10.5281/zenodo.24689799)

Android application for finding apps and their containing folders on the Motorola Launcher3 home screen. Developed by Marco Righi (marco.righi@gmail.com).

[Italian documentation](README.it.md) · [Privacy](PRIVACY.md) · [Changes](CHANGELOG.md)

## Download and installation

**F-Droid:** [Add the AppLocator repository](https://marcorighi.github.io/AppLocator/fdroid/repo?fingerprint=6C449B44663437C81C362E208F423E56AA5E9195AC4615A79A4149562DCBB69E).

This is the developer's independent repository, not the official F-Droid catalogue.

Download the signed APK from [GitHub releases](https://github.com/marcorighi/AppLocator/releases). From version 0.0.12 onward, install the APK using Android's ordinary package installer. If sideloading, Android may require permission to install from that source and an additional confirmation for restricted accessibility settings. No root, computer, ADB or debugging is required for end-user configuration.

1. Open AppLocator and press **Aggiorna indice** (Refresh index).
2. Read the accessibility disclosure, consent if desired, and manually enable the AppLocator accessibility service in Android settings.
3. Return to AppLocator, press **Aggiorna indice**, confirm the scan and leave the screen untouched until it finishes (maximum four minutes).
4. Search the resulting index. Refresh it after changes to Home or folders. The previous index is retained if a scan fails before replacement.

Updates require a compatible signing certificate. Do not uninstall without considering local data loss. The previous version 0.0.11 uses a different acquisition mechanism; its historical instructions remain at [tag v0.0.11](https://github.com/marcorighi/AppLocator/tree/v0.0.11).

## Features and limitations

- Accent-insensitive substring and fuzzy search; filters and clear-search button.
- Short tap highlights the app or containing folder; long press offers highlighting, app launch and schematic map/details.
- User-initiated scanning opens and closes folders and scrolls the launcher through accessibility actions. It does not rearrange icons or open apps during scanning.
- Private persistent index and observed-coordinate map. The screen is temporarily kept on during scanning without changing the system timeout.
- App labels are matched to launchable activities only when unique; this is not authoritative package identification. App launch requires explicit confirmation. Unknown or ambiguous labels may lack icons or launch components; catalog-only entries may lack locations. Duplicate-package counts cover identified components only.
- Launcher accessibility nodes, language, layout, profiles and exposed scroll actions affect recognition. Refresh the index if the layout changes. Other launchers and devices are unverified. Widgets may appear in the map. Shortcuts and app pairs may not be distinguished reliably by accessibility labels.
- No advertising, payments, donations, analytics or Internet permission. The V013 interface supports English, Italian, French, German, Spanish and Portuguese. Auto follows Android when supported; two selectable language shortcuts can be configured from the menu. Launcher recognition in newly supported languages still requires real-device validation.

Beta2 was validated on Motorola Moto G57 (three pages, 25 folders, 308 app occurrences inside folders). See [VALIDATION-V012.md](VALIDATION-V012.md). Minimum API 26, compile and target API 36 do not imply compatibility across that range.

## V013 experimental validation

V013 extends the interface to six languages, with configurable
language shortcuts, extended Unicode normalization, localized
singular/plural forms and improved text contrast.

Search normalization preserves the original application labels.
The existing substring and approximate Levenshtein search
mechanisms are retained.

Beta 5 was successfully tested on Motorola Moto G57:
319 indexed app icons, 25 folders, three pages and
13 icons without a uniquely resolved component.

See [VALIDATION-V013.md](VALIDATION-V013.md).

## Build from source

JDK 17, Gradle 8.14.8, Android SDK Platform 36, Build Tools 35.0.0, Android Gradle Plugin 8.10.0. Set JAVA_HOME, ANDROID_HOME and PATH. No Gradle wrapper is bundled. Dependency resolution may require network access on the build computer.

```sh
gradle --no-daemon :app:assembleDebug
bash tests/run.sh
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. Developers may use ADB for testing, but no ADB grants are needed. A debug signing certificate cannot replace a production certificate. Release builds should use the exact Git tag in a clean clone and a separately protected signing key. Private keys are not distributed. Public tests use synthetic fixtures and do not replace device tests.

## Citation and license

[Version 0.0.13 DOI](https://doi.org/10.5281/zenodo.25012586).

Use `CITATION.cff`. [Concept DOI (all versions)](https://doi.org/10.5281/zenodo.24689799). [Version 0.0.12 DOI](https://doi.org/10.5281/zenodo.24969727). GPL-3.0-only; see `LICENSE`. Independent personal project, not affiliated with Motorola or Google; no institutional endorsement is asserted.

Copyright (C) 2026 Marco Righi.

## Scientific documentation

Righi, M. (2026). *AppLocator: Design, Implementation and Experimental Validation of an Android Application for Locating Apps within Launcher Folders* (Version 1.0). Technical Report. Zenodo. [DOI 10.5281/zenodo.24696096](https://doi.org/10.5281/zenodo.24696096). This report documents V010, not the new accessibility acquisition engine. V011 validation: [VALIDATION-V011.md](VALIDATION-V011.md). V012 beta validation: [VALIDATION-V012.md](VALIDATION-V012.md).
