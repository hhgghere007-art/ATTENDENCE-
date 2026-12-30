# Prime Math Academy

Teacher-only academic management for Android: students, classes, daily and monthly attendance, fees and payments, PDF reports and encrypted backups. All data is stored offline on the device in a local Room database.

## Build

The debug APK is built by GitHub Actions (`.github/workflows/build.yml`) and uploaded as the `PRIME-MATH-ACADEMY-debug` artifact. Locally: `./gradlew testDebugUnitTest assembleDebug` with JDK 17 and the Android SDK.

## Identity

- Display name, launcher icon, splash, PDF masthead and backup file names use **Prime Math Academy**.
- Launcher icon: a geometric "P" mark with a gold point on Deep Navy (`#101B2D`), defined in `res/drawable/ic_foreground.xml`.
- The Android package ID stays `com.nexora.teacher` so existing installs upgrade in place and keep their data. See the migration note below.

## Design system

Design tokens live in `ui/design/PmaTokens.kt`: the palette for the Warm Ivory light theme and the Midnight dark theme, a type scale with Bengali line-height adjustment, and a 4dp spacing scale. Shared components are in `ui/design/PmaComponents.kt`. Colours are never hard-coded in screens.

## Languages

English and বাংলা, via `res/values` and `res/values-bn`. The language is switched in Settings.

## Migration note

Changing `applicationId` would install a separate app with its own empty database. To move a device to a new package ID, create an encrypted backup first and restore it in the new app.

## Data

- Room database `teacher.db`, schema version 1 (unchanged).
- Backup format is unchanged (`NXT1` AES-GCM/PBKDF2 container), so older backups still restore.
