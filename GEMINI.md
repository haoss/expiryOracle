# Expiry Oracle — Project Rules

## Build & Environment
- Always run Gradle with `JAVA_HOME=C:\Users\Haoss\.jdks\jbr-21.0.11` (Gradle 8.11.1 fails on Android Studio's default JDK 25).
- Verify changes with `.\gradlew.bat testDebugUnitTest assembleDebug` (and `bundleRelease` before Play Store uploads).
- Never commit `expiry-oracle-upload.jks`, `keystore.properties`, `local.properties`, or `/design/`.

## Architecture & Product Invariants
- Use manual DI via `AppContainer` and `ViewModelProvider.Factory`; do not introduce Hilt, Koin, or a global Service Locator.
- Keep `android.permission.CAMERA` as the only dangerous permission (`DEFAULT_BACK_CAMERA`, no flash). Never add `INTERNET`, `VIBRATE`, or media/storage permissions.
- Process camera frames strictly in RAM (`PrivacyManager`), calling `recycle()` / `close()` in `finally`. Never persist photos or scan results.
- Entertainment-only satire: never display lifespan in years or make medical claims; keep results framed as fictional indices (`Oracle Confidence Index`).
- Keep UI strings localized across EN (`values`), RU (`values-ru`), and UK (`values-uk`).
