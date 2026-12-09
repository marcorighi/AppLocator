# AppLocator V013 validation record

## Experimental configuration

- Device: Motorola Moto G57.
- Operating system: Android 17.
- Launcher: Motorola Launcher3.
- Validation date: 2026-12-09.
- Release candidate: V013 beta 5.

## Observed indexing results

| Metric | Beta 4 | Beta 5 |
|---|---:|---:|
| Indexed app icons | 319 | 319 |
| Folders | 25 | 25 |
| Home pages | 3 | 3 |
| Icons without a unique component | 13 | 13 |

These are observed icon occurrences, not necessarily
distinct installed applications.

The author reported successful functional testing
of beta 4 and beta 5 on the reference device.

## Defect discovered in beta 3

During the first scan, FolderLabels initialization failed
with ExceptionInInitializerError, caused by:

    IllegalArgumentException:
    UNICODE_CHARACTER_CLASS flag not supported

The error occurred in FolderLabels.java, line 10.
The JVM regression tests did not detect the Android
runtime incompatibility.

Beta 4 removed the unsupported flag and introduced
explicit Unicode character classes and additional tests.
Real-device indexing was subsequently successful.

## Unicode normalization

Beta 5 extends the comparison key with Unicode decomposition,
diacritic removal and selected mappings including sharp S,
OE and AE ligatures, stroked O and stroked L.

Original labels remain unchanged. The existing approximate
substring search based on Levenshtein distance is retained.

## Accessibility

The main screen was visually tested on the reference device.
A preliminary screenshot-based contrast review was performed.

This is not a comprehensive WCAG conformity assessment
or independent accessibility certification.

## Limitations

Validation concerns one physical device and its launcher.
Synthetic multilingual tests do not establish compatibility
with all launcher languages, Android versions or devices.

The 13 unresolved icons demonstrate that unique component
identification is not guaranteed.

The production-signed upgrade from V012 to V013 and
release build reproducibility require separate validation.

No private launcher dump, index or user screenshot
is included in this validation record.
