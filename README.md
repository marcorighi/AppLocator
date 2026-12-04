# AppLocator

[![DOI](https://zenodo.org/badge/DOI/10.5281/zenodo.24689799.svg)](https://doi.org/10.5281/zenodo.24689799)

An Android application for finding apps and their containing folders on the Motorola Launcher3 home screen. Developed by Marco Righi (marco.righi@cnr.it).

[Italian documentation](README.it.md) · [Privacy](PRIVACY.md) · [Changes](CHANGELOG.md)


## Download and installation

[Download AppLocator v0.0.11 APK](https://github.com/marcorighi/AppLocator/releases/download/v0.0.11/AppLocator-v0.0.11.apk)

The signed production APK is free and open source.
No compilation or root access is required.
Installation and all 10 functional tests passed
on Motorola Moto G57 running Android 17
on 3 December 2026.

Install Android Platform Tools (ADB) on a trusted
computer, download the APK and enable USB debugging
or wireless debugging on a trusted network.

```sh
adb devices
adb install AppLocator-v0.0.11.apk
adb shell pm grant org.applocator android.permission.DUMP
adb shell pm grant org.applocator android.permission.PACKAGE_USAGE_STATS
adb shell appops set org.applocator GET_USAGE_STATS allow
```

Open AppLocator on the phone.
For live highlighting, manually enable its
accessibility service. Android may require
permission to allow restricted settings.

Disable debugging after configuration.

For existing installations, use `adb install -r`
only when the signing certificates are compatible.
Replacing a debug build requires uninstalling it
first, which deletes its local settings and data.

Checksums and signing certificate information:
[GitHub release](https://github.com/marcorighi/AppLocator/releases/tag/v0.0.11).


## Features

- Search by app name, package or location; accent-insensitive matching and one-edit fuzzy title matching for queries of at least four characters.
- Automatic index refresh when the activity resumes; manual refresh and filters for placement, duplicates and unlocated apps.
- Short tap highlights the app or its containing folder on the actual home screen; long press offers highlighting, explicit app launch and schematic map/details.
- Optional accessibility service for a temporary, non-interactive highlight; no icon rearrangement or synthetic gestures.
- No advertising, analytics or network permission. The UI is currently in Italian.

## Compatibility and limitations

V011 (Android versionName `0.0.11`, versionCode `11`) was built and used on a Motorola Moto G57. Other phones, launcher implementations and Android releases have not been validated. The manifest declares Android API 26–36 as minimum/target respectively; this is not a claim of compatibility across that range. The parser depends on Motorola Launcher3 (`com.motorola.launcher3`) dump format and the live highlight depends on its accessibility node labels and IDs. App shortcuts, widgets and app pairs are not indexed as apps; widget positions may appear in the schematic map. Multiple launcher models are rejected. App launching is restricted to known personal-profile components. Catalog-only entries may lack locations; identical packages across profiles are not fully distinguished in the catalog. The home page can be navigated automatically via exposed accessibility scroll actions, or manually if unavailable.

## Build from source

Prerequisites: JDK 17, Gradle 8.14.8, Android SDK Platform 36, Build Tools 35.0.0, Android Gradle Plugin 8.10.0 (declared in the project). Set `JAVA_HOME`, `ANDROID_HOME` and `PATH` for your installation. No Gradle wrapper is bundled. Dependency resolution may require Internet access on the build computer.

```sh
gradle --no-daemon :app:assembleDebug
```

The local debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. For development only; a public binary should be separately signed with a release key. Private signing keys are not supplied.

## Install and grant permissions

Enable USB debugging and connect your own Android device to a trusted computer. Authorize ADB on the phone.

```sh
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pm grant org.applocator android.permission.DUMP
adb shell pm grant org.applocator android.permission.PACKAGE_USAGE_STATS
adb shell appops set org.applocator GET_USAGE_STATS allow
adb shell am start -n org.applocator/.MainActivity
```

If updating an existing installation, the APK must be signed with a compatible certificate. Do not uninstall without considering the loss of local data and settings. The grants may fail on some Android variants; no root or Shizuku is required on the tested setup. For the optional live highlight, manually enable AppLocator in Android accessibility settings and repeat your request. Android may require additional confirmation for sideloaded apps. Disable the service and USB debugging when not needed. See [privacy and permissions](PRIVACY.md).

## Reproducible tests

```sh
bash tests/run.sh
```

The public tests run against a fictional fixture, not a dump from a real phone. They cover placement, duplicates, catalog-only entries, search ranking, schematic map selection, widgets and malformed/multiple models. They do not test Android UI, permission grants or the actual accessibility overlay. Original V010 regression tests passed on the private reference dump; that dump and its device-specific tests are not distributed. See `VALIDATION.md`.

## Citation and license

Use `CITATION.cff` to cite this software. Version 0.0.11 DOI: https://doi.org/10.5281/zenodo.24830614. All versions: https://doi.org/10.5281/zenodo.24689799. Licensed under GPL-3.0-only; see `LICENSE`. This project is not affiliated with Motorola or Google. No institutional endorsement is asserted.

Copyright (C) 2026 Marco Righi.

## Scientific documentation

Righi, M. (2026). *AppLocator: Design, Implementation and Experimental Validation of an Android Application for Locating Apps within Launcher Folders* (Version 1.0).
Technical Report. Zenodo.

DOI: [10.5281/zenodo.24696096](https://doi.org/10.5281/zenodo.24696096)

The report documents the architecture, algorithms,
experimental validation and limitations of AppLocator v0.0.10.


## Version 0.0.11 validation

- Target and compile SDK: Android API 36.
- Minimum SDK: Android API 26.
- Ten functional tests passed on Motorola Moto G57.
- Automated regression tests passed.
- Two separate builds on the same host produced byte-identical unsigned APK and AAB files.
- Final signed APK verified byte for byte after installation.
- Accessibility disclosure and consent acceptance/refusal tested.

See [VALIDATION-V011.md](VALIDATION-V011.md).

The original technical report describes version 0.0.10.
