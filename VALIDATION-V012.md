# AppLocator V012 — experimental validation

## Scope

Evidence collected on 7 December 2026 on a Motorola Moto G57 with Motorola Launcher3. The experimental builds used separate Android application IDs from V011. The release candidate restores `org.applocator`; production signing, clean installation, upgrade and final reproducibility have not yet been verified at this stage.

## Results

| Experiment | Pages | Folders read / detected | Dock folders | App occurrences inside folders | Elapsed from AUTO START to AUTO END |
|---|---:|---:|---:|---:|---:|
| Probe rev004 | 3 | 25/25 | 4 | 308 | 81.878 s |
| Integrated beta1 | 3 | 25/25 | 4 | 308 | 84.222 s |
| Integrated beta2 | 3 | 25/25 | 4 | 308 | Not computed (start not supplied) |

Probe rev004 and beta1 counts agree with the known three-page, 25-folder structure. Beta2 log ends with `AUTO SCREEN_LOCK released` and `AUTO END PASS ... pages=3 folders=25 folders_read=25 dock_folders=4 folder_apps=308`. The system timeout before and after the beta2 experiment was 60000 ms. A reported beta1 navigation error from page 2 to Joplin on page 1 was resolved in beta2 according to the device tester. The beta1 tester reported correct map visualization. Beta1 generated a private JSON index (approximately 46 KiB). The full item-by-item correspondence with V011 has not been independently established; 308 is a count of occurrences, not unique installed packages. A successful end state indicates completion of the exposed scroll actions, not proof that all possible launcher layouts are covered.

## Automated tests

Beta2 audit on Ipazia: JDK Temurin 17.0.21.1+2, Gradle 8.14.8. `DumpTest`, `SearchTest`, `MapTest`, `BoundsTest`, `PageNavigationTest` (9 assertions) all PASS; SHA256 source integrity PASS. These tests are synthetic and do not substitute for Android UI tests. The legacy dump parser tests remain for regression; the V012 runtime acquisition no longer invokes dumpsys.

## Limitations

Accessibility acquisition returns visible labels and coordinates, not authoritative package identifiers. Catalog associations are made only on unique label matches, with explicit confirmation before launch. Other devices, languages, profiles and launchers have not been independently validated. The screen wake-lock API is deprecated and may behave differently on other Android versions. The existing technical report DOI 10.5281/zenodo.24696096 describes V010, not V012. No personal index or device dump is published.
