# Deino

Aplikasi pendamping ibadah untuk Gen Z dan Gen Alpha, dibangun dengan Compose Multiplatform (Android + iOS).

## Struktur modul

| Modul | Isi |
|---|---|
| `androidApp` | Titik masuk Android (Application, MainActivity) |
| `composeApp` | UI root bersama, navigasi, inisialisasi Koin, framework iOS `ComposeApp` |
| `iosApp` | Proyek Xcode (dibuka di Mac) |
| `core:common` | `AppResult`/`AppError`, dispatcher |
| `core:designsystem` | Tema Material 3 dari token Figma, font Nunito + Amiri, komponen (tombol 3D) |
| `core:network` | Ktor client myQuran v3, penanganan 429/offline |
| `core:database` | Room 3 (KMP): surah + ayat (Arab & terjemah) |
| `core:datastore` | Preferensi (tema, dst) |
| `feature:*` | Satu modul per fitur, layer domain/data/presentation sebagai package |
| `build-logic` | Convention plugin `deino.*` |

Aturan: fitur boleh bergantung ke `core:*`, tidak ke fitur lain. Navigasi antar fitur diatur di `composeApp`.

## Convention plugin

- `deino.kmp.library` modul KMP tanpa UI
- `deino.kmp.compose` modul KMP + Compose
- `deino.feature` modul fitur (Compose + ViewModel + Navigation + Koin)
- `deino.room` Room 3 + KSP untuk semua target
- `deino.android.application` modul aplikasi Android

## Menjalankan

```
./gradlew :androidApp:installDebug
```

iOS: buka `iosApp/iosApp.xcodeproj` di Xcode (butuh Mac).

## Lisensi font

Nunito dan Amiri berlisensi SIL Open Font License, lihat `core/designsystem/licenses/`.
