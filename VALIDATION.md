# Validation record

Original V010 source archive SHA-256: `5101e3a101fbdd09a1b01c2932aab3b8214681d2bee770f1d34914efa510dcf3`.

On 30 November 2026 the author rebuilt V010 on Manjaro Linux with JDK 17, Gradle 8.9 and SDK 35. Build succeeded (32 tasks); warnings concerned SDK XML version and deprecated APIs. The local debug APK signature was verified. Original DumpTest, SearchTest and MapTest passed on the private reference dump. The private fixture and device-specific expectations are not included. Earlier hands-on validation used a Motorola Moto G57; other device configurations remain untested. These observations do not constitute independent validation, formal security certification or bit-for-bit reproducible builds.

Public synthetic fixture tests are executed using `bash tests/run.sh`; they are independent of any Android SDK or personal device. The Android application sources, resources and Gradle configuration have not been changed for publication.
