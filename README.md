
# BiljartScorekeeper — kompletní Android projekt

## Jak rychle získat APK (bez Android Studia)
1. Nahraj obsah této složky do **GitHub** repozitáře.
2. Otevři záložku **Actions** → workflow **Android CI (assembleDebug)** → **Run workflow**.
3. Po doběhnutí stáhni artefakt **app-debug-apk** → `app-debug.apk` (půjde ihned nainstalovat).

## Lokální build (Android Studio / CLI)
- Android Studio: **Build → Build APK(s)**
- CLI (Linux/Mac/WSL): `./gradlew :app:assembleDebug`
  - APK najdeš v `app/build/outputs/apk/debug/app-debug.apk`

> Debug APK je automaticky podepsané debug certifikátem — lze hned instalovat na libovolný telefon s Androidem 8.0+.

## Poznámky
- Min SDK 26, Target 35, Kotlin 1.9.24, AGP 8.5.2, Gradle 8.7.
- Compose BOM 2024.10.01.
