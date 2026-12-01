# Dane osobowe

Prosta aplikacja na Androida do zapisywania danych osób: można dodać osobę, wyświetlić listę i usunąć wybrany wpis. Dane są trzymane lokalnie w bazie SQLite.
Technologie: Kotlin, Jetpack Compose (Material 3), Navigation Compose, SQLiteOpenHelper. Minimalna wersja to Android 8.0 (API 26).
Budowanie: `./gradlew assembleDebug`
Instalacja na telefonie lub emulatorze: `adb install -r app/build/outputs/apk/debug/app-debug.apk`
